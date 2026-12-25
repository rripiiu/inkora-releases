package com.inkora.app;

import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.os.*;
import android.util.LruCache;
import android.view.View;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;

/** Bounded real first-page previews. No document editor is kept alive by a cache entry. */
final class ThumbnailStore {
    private final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>(4*1024*1024){protected int sizeOf(String k,Bitmap b){return b.getAllocationByteCount();}};
    private final Map<String,ArrayList<WeakReference<View>>> pending=new HashMap<>();private final LinkedHashSet<String> failed=new LinkedHashSet<>();private final Handler main=new Handler(Looper.getMainLooper());
    private final ThreadPoolExecutor worker=new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(12));boolean closed;int generation;
    interface Render{Bitmap render()throws Exception;}
    Bitmap request(String key,View target,Render render){Bitmap old=cache.get(key);if(old!=null||closed||failed.contains(key))return old;ArrayList<WeakReference<View>> waiting=pending.get(key);if(waiting!=null){for(WeakReference<View> ref:waiting)if(ref.get()==target)return null;if(waiting.size()<24)waiting.add(new WeakReference<>(target));return null;}if(pending.size()>=12){target.postInvalidateDelayed(250);return null;}waiting=new ArrayList<>();waiting.add(new WeakReference<>(target));pending.put(key,waiting);int token=generation;try{worker.execute(()->{Bitmap bitmap=null;try{bitmap=render.render();}catch(Exception|OutOfMemoryError ignored){}Bitmap result=bitmap;main.post(()->{if(token!=generation){if(result!=null)result.recycle();return;}ArrayList<WeakReference<View>> views=pending.remove(key);if(closed){if(result!=null)result.recycle();return;}if(result!=null)cache.put(key,result);else{failed.add(key);while(failed.size()>128)failed.remove(failed.iterator().next());}if(views!=null)for(WeakReference<View> ref:views){View v=ref.get();if(v!=null&&v.isAttachedToWindow())v.invalidate();}});});}catch(RejectedExecutionException e){pending.remove(key);}return null;}
    Bitmap get(File f,View target){return pdfPage(f,0,target);}
    Bitmap pdfPage(File f,int page,View target){String key="pdf:"+f.getName()+":"+f.lastModified()+":"+page;return request(key,target,()->{try(PdfRenderer r=new PdfRenderer(ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY));PdfRenderer.Page p=r.openPage(page)){float scale=210f/Math.max(p.getWidth(),p.getHeight());Bitmap bitmap=Bitmap.createBitmap(Math.max(1,(int)(p.getWidth()*scale)),Math.max(1,(int)(p.getHeight()*scale)),Bitmap.Config.ARGB_8888);bitmap.eraseColor(Color.WHITE);p.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);return bitmap;}});}
    Bitmap notebook(MainActivity a,Notebook summary,View target){String key="note:"+summary.id+":"+summary.modifiedAt+":"+a.design.dark+":"+a.prefs.getInt("mode",0);Bitmap cached=cache.get(key);if(cached!=null)return cached;if(closed||failed.contains(key))return null;if(pending.containsKey(key))return request(key,target,()->null);if(pending.size()>=12){target.postInvalidateDelayed(250);return null;}
        // Construct on the UI thread, then render only immutable first-page data on the worker;
        // the exact approved stroke rendering methods are reused (as in export).
        InkView renderer=new InkView(a,summary,()->{});renderer.dark=a.design.dark;renderer.amoled=a.prefs.getInt("mode",0)==3;renderer.drawingPage=0;
        File dir=a.directory;
        return request(key,target,()->{File db=PageStore.file(dir,summary.id);Notebook n=db.isFile()?Notebook.decode(PageStore.readFirst(db)):Notebook.load(new File(dir,summary.id+".json"));float scale=210f/Math.max(n.paperWidth,n.paperHeight);Bitmap b=Bitmap.createBitmap(Math.max(1,Math.round(n.paperWidth*scale)),Math.max(1,Math.round(n.paperHeight*scale)),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.scale(scale,scale);PaperTemplates.draw(c,n.paperWidth,n.paperHeight,n.template,renderer.paperColor());ArrayList<ImageObject> images=n.images.get(0);if(images!=null)for(ImageObject o:images){Bitmap image=ImageStore.decode(dir,o.asset,256);if(image!=null)try{o.draw(c,image,new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG));o.drawInk(c,renderer,image);}finally{image.recycle();}}HighlighterLayer.committed(renderer,c,n.pages.get(0),0);ArrayList<TextObject> texts=n.texts.get(0);if(texts!=null)for(TextObject t:texts)t.draw(c,renderer.displayInk(t.color));renderer.professional.clear();renderer.eraseMasks.clear();return b;});
    }
    Bitmap documentPage(MainActivity a,Notebook summary,int page,View target,int cap){
        String key="page:"+summary.id+":"+summary.modifiedAt+":"+summary.pageId(page)+":"+page
            +":"+cap+":"+a.design.dark+":"+a.prefs.getInt("mode",0)+":"+a.arabic;
        Bitmap ready=cache.get(key);
        if(ready!=null||closed||failed.contains(key))return ready;
        if(pending.containsKey(key))return request(key,target,()->null);
        InkView renderer=new InkView(a,summary,()->{});
        renderer.dark=a.design.dark;
        renderer.amoled=a.prefs.getInt("mode",0)==3;
        renderer.drawingPage=page;
        File dir=a.directory;
        return request(key,target,()->{
            int width=summary.paperWidth,height=summary.paperHeight;
            Bitmap bitmap;
            if(summary.pdf.isEmpty()||(summary.presentation()&&summary.slideAt(page)<0)){
                bitmap=pageBitmap(width,height,cap);
                Canvas paper=new Canvas(bitmap);
                paper.scale(bitmap.getWidth()/(float)width,bitmap.getHeight()/(float)height);
                PaperTemplates.draw(paper,width,height,summary.templateFor(page),renderer.paperColor());
            }else{
                File file=new File(dir,summary.pdf);
                try(PdfRenderer pdf=new PdfRenderer(ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY));
                        PdfRenderer.Page sheet=pdf.openPage(summary.presentation()?summary.slideAt(page):page)){
                    width=sheet.getWidth();height=sheet.getHeight();
                    bitmap=pageBitmap(width,height,cap);bitmap.eraseColor(Color.WHITE);
                    sheet.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                }
                ColorFilter filter=renderer.pdfFilter();
                if(filter!=null){
                    Bitmap colored=pageBitmap(width,height,cap);
                    Paint tint=new Paint(Paint.FILTER_BITMAP_FLAG);tint.setColorFilter(filter);
                    new Canvas(colored).drawBitmap(bitmap,0,0,tint);
                    bitmap.recycle();bitmap=colored;
                }
            }
            Canvas canvas=new Canvas(bitmap);
            canvas.scale(bitmap.getWidth()/(float)width,bitmap.getHeight()/(float)height);
            File database=PageStore.file(dir,summary.id);
            org.json.JSONArray strokes,images,text;
            if(database.isFile()){
                org.json.JSONObject data=PageStore.preview(database,page);
                strokes=data.getJSONArray("ink");images=data.optJSONArray("imageObjects");text=data.optJSONArray("textObjects");
            }else{
                Notebook legacy=Notebook.load(new File(dir,summary.id+".json"));
                strokes=Notebook.pageJson(legacy.pages.get(page));images=new org.json.JSONArray();text=new org.json.JSONArray();
                for(ImageObject object:legacy.imagePage(page))images.put(object.json());
                for(TextObject object:legacy.textPage(page))text.put(object.json());
            }
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
            if(images!=null)for(int i=0;i<images.length();i++){
                ImageObject object=ImageObject.read(images.getJSONObject(i));
                Bitmap asset=ImageStore.decode(dir,object.asset,cap);
                try{object.draw(canvas,asset,paint);object.drawInk(canvas,renderer,asset);}
                finally{if(asset!=null)asset.recycle();}
            }
            HighlighterLayer.committed(renderer,canvas,Notebook.decodePage(strokes),page);
            if(text!=null)for(int i=0;i<text.length();i++){
                TextObject object=TextObject.read(text.getJSONObject(i));
                object.draw(canvas,renderer.displayInk(object.color));
            }
            StudyObject.draw(canvas,summary,page,paint,a.arabic);
            return bitmap;
        });
    }
    private static Bitmap pageBitmap(int width,int height,int cap){
        float scale=cap/(float)Math.max(width,height);
        return Bitmap.createBitmap(Math.max(1,Math.round(width*scale)),Math.max(1,Math.round(height*scale)),Bitmap.Config.ARGB_8888);
    }
    void cancelPending(){generation++;worker.getQueue().clear();pending.clear();}
    void budget(int mib){if(cache.maxSize()!=mib*1024*1024)cache.resize(mib*1024*1024);}
    void trim(){cache.evictAll();failed.clear();}
    void close(){closed=true;worker.shutdownNow();cache.evictAll();pending.clear();failed.clear();}
}
