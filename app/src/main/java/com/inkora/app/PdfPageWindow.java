package com.inkora.app;

import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.os.*;
import java.io.File;
import java.util.*;
import java.util.concurrent.*;

/** A display cache scoped to one document and pane. All keys describe raster pixels. */
final class PdfPageWindow {
    private static final int TILE=512, QUANTUM=64, QUIET_MS=100;
    private record Key(int page,int scale,int x,int y,int width,int height) {
        boolean whole(){return x<0;}
        long bytes(){return 4L*width*height;}
        float density(){return scale/(float)QUANTUM;}
    }
    private final File file;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final LinkedHashMap<Key,Bitmap> cache=new LinkedHashMap<>();
    private final Set<Key> failed=new HashSet<>();
    private final LinkedHashSet<Key> wanted=new LinkedHashSet<>();
    private final LinkedHashSet<Key> collecting=new LinkedHashSet<>();
    private final RectF destination=new RectF();
    private boolean delayed;
    private final Runnable dispatch=()->{delayed=false;next();};
    private final Runnable redraw;
    private volatile boolean closed;
    private boolean busy;
    private long bytes, plannedBytes, byteBudget=24L<<20;
    private int generation;
    private float requestedScale;
    private PdfRenderer renderer;

    PdfPageWindow(File file,Runnable redraw){this.file=file;this.redraw=redraw;}

    void budget(int mb){
        long next=Math.max(4L<<20,(long)mb<<20);
        if(next==byteBudget)return;
        byteBudget=next;
        trim();
    }

    void trimMemory(){
        generation++;
        wanted.clear();
        failed.clear();
        cache.clear();
        bytes=0;
        main.removeCallbacks(dispatch);
        delayed=false;
    }
    interface Ready {void ready(PdfPageStrip strip,Exception failure);}
    void measure(Ready callback){
        worker.execute(()->{PdfPageStrip strip=null;Exception failure=null;
            try(PdfRenderer r=new PdfRenderer(ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY))){
                int count=r.getPageCount();int[] w=new int[count],h=new int[count];for(int i=0;i<count;i++){if(closed||Thread.currentThread().isInterrupted())return;try(PdfRenderer.Page p=r.openPage(i)){w[i]=p.getWidth();h[i]=p.getHeight();}}
                strip=new PdfPageStrip(w,h,InkView.GAP);
            }catch(Exception e){failure=e;}
            PdfPageStrip result=strip;Exception error=failure;main.post(()->{if(!closed)callback.ready(result,error);});
        });
    }

    void beginFrame(float scale,int viewportWidth,int viewportHeight){
        collecting.clear();
        plannedBytes=0;
        // Leave room for full-page fallbacks and partially visible edge tiles.
        double available=byteBudget*.45;
        double pixels=Math.max(1,4d*viewportWidth*viewportHeight);
        requestedScale=(float)(scale*Math.min(1,Math.sqrt(available/pixels)));
    }

    void visible(int page,int width,int height,RectF visible){
        int scale=Math.max(1,(int)Math.ceil(requestedScale*QUANTUM));
        Key full=fullPage(page,width,height,scale);
        if(full.width<=2048&&full.height<=2048&&full.bytes()<=Math.min(4L<<20,byteBudget/3)){
            add(full);
            return;
        }
        if(get(page)==null){
            int fallback=Math.max(1,Math.min(scale,640*QUANTUM/Math.max(width,height)));
            add(fullPage(page,width,height,fallback));
        }else{
            // Pin the existing fallback while tiles are arriving.
            for(Key key:cache.keySet())if(key.page==page&&key.whole())add(key);
        }
        float density=full.density();
        int left=Math.max(0,(int)Math.floor(visible.left*density/TILE)*TILE);
        int top=Math.max(0,(int)Math.floor(visible.top*density/TILE)*TILE);
        int right=Math.min(full.width,(int)Math.ceil(visible.right*density));
        int bottom=Math.min(full.height,(int)Math.ceil(visible.bottom*density));
        for(int y=top;y<bottom;y+=TILE)
            for(int x=left;x<right;x+=TILE)
                add(new Key(page,scale,x,y,Math.min(TILE,full.width-x),Math.min(TILE,full.height-y)));
    }

    private static Key fullPage(int page,int width,int height,int scale){
        double density=scale/(double)QUANTUM;
        return new Key(page,scale,-1,-1,(int)Math.ceil(width*density),(int)Math.ceil(height*density));
    }

    private void add(Key key){
        if(plannedBytes+key.bytes()>byteBudget||!collecting.add(key))return;
        plannedBytes+=key.bytes();
    }

    void endFrame(){
        if(closed||wanted.equals(collecting))return;
        wanted.clear();
        wanted.addAll(collecting);
        failed.retainAll(wanted);
        main.removeCallbacks(dispatch);
        delayed=false;
        if(cache.isEmpty()&&!busy)next();
        else{delayed=true;main.postDelayed(dispatch,QUIET_MS); }
    }

    Bitmap get(int page){
        Bitmap latest=null;
        for(Map.Entry<Key,Bitmap> entry:cache.entrySet()){
            Key key=entry.getKey();
            if(key.page==page&&key.whole())latest=entry.getValue();
        }
        return latest;
    }

    void drawTiles(Canvas canvas,int page,Paint paint){
        for(Map.Entry<Key,Bitmap> entry:cache.entrySet()){
            Key key=entry.getKey();
            if(key.page!=page||key.whole()||!wanted.contains(key))continue;
            float density=key.density();
            destination.set(key.x/density,key.y/density,
                    (key.x+key.width)/density,(key.y+key.height)/density);
            canvas.drawBitmap(entry.getValue(),null,destination,paint);
        }
    }

    private void next(){
        if(closed||busy)return;
        for(Key key:wanted){
            if(cache.containsKey(key)||failed.contains(key))continue;
            busy=true;
            int requestGeneration=generation;
            worker.execute(()->render(key,requestGeneration));
            return;
        }
    }

    private void render(Key key,int requestGeneration){
        Bitmap image=null;
        try{
            if(renderer==null)renderer=new PdfRenderer(ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY));
            try(PdfRenderer.Page page=renderer.openPage(key.page)){
                image=Bitmap.createBitmap(key.width,key.height,Bitmap.Config.ARGB_8888);
                image.eraseColor(Color.WHITE);
                Matrix transform=new Matrix();
                if(key.whole())transform.setScale(key.width/(float)page.getWidth(),key.height/(float)page.getHeight());
                else{
                    transform.setScale(key.density(),key.density());
                    transform.postTranslate(-key.x,-key.y);
                }
                page.render(image,null,transform,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            }
        }catch(Exception|OutOfMemoryError failure){
            if(image!=null)image.recycle();
            image=null;
        }
        Bitmap result=image;
        main.post(()->complete(key,requestGeneration,result));
    }

    private void complete(Key key,int requestGeneration,Bitmap image){
        busy=false;
        if(closed||requestGeneration!=generation||!wanted.contains(key)){
            if(image!=null)image.recycle();
            if(!closed&&!delayed)next();
            return;
        }
        if(image==null)failed.add(key);
        else{
            if(key.whole()){
                Iterator<Map.Entry<Key,Bitmap>> iterator=cache.entrySet().iterator();
                while(iterator.hasNext()){
                    Map.Entry<Key,Bitmap> entry=iterator.next();
                    if(entry.getKey().page==key.page&&entry.getKey().whole()){
                        bytes-=entry.getValue().getAllocationByteCount();
                        iterator.remove();
                    }
                }
            }
            cache.put(key,image);
            bytes+=image.getAllocationByteCount();
            trim();
            redraw.run();
        }
        if(!delayed)next();
    }

    private void trim(){
        while(bytes>byteBudget&&!cache.isEmpty()){
            Key victim=null;
            for(Key key:cache.keySet())if(!wanted.contains(key)){victim=key;break;}
            if(victim==null)victim=cache.keySet().iterator().next();
            bytes-=cache.remove(victim).getAllocationByteCount();
        }
    }

    void close(){
        if(closed)return;
        closed=true;
        trimMemory();
        worker.execute(()->{if(renderer!=null){renderer.close();renderer=null;}});
        worker.shutdown();
    }
}
