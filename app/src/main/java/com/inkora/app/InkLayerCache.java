package com.inkora.app;

import android.graphics.*;
import java.util.*;

/** Completed ink raster layers; vector source remains authoritative. One page per pane. */
final class InkLayerCache {
    private Bitmap behind,front;
    final ArrayList<Notebook.Stroke> markers=new ArrayList<>();
    private ArrayList<Notebook.Stroke> page;
    private int count,key;private boolean dirty;private final RectF eraseDirty=new RectF();
    void noteErase(RectF region){if(eraseDirty.isEmpty())eraseDirty.set(region);else eraseDirty.union(region);}
    private float width,height,scale;
    private Notebook.Stroke last;
    void clear(){markers.clear();behind=front=null;page=null;count=0;last=null;dirty=false;eraseDirty.setEmpty();}
    void invalidate(){dirty=true;}
    boolean sampleReady(ArrayList<Notebook.Stroke> strokes,int appearance){return front!=null&&!dirty&&eraseDirty.isEmpty()&&page==strokes&&key==appearance&&count==strokes.size()&&(count==0||strokes.get(count-1)==last);}
    boolean prepare(InkView view,ArrayList<Notebook.Stroke> strokes,int appearance){
        if(view.originalExport||view.exportPage>=0||view.transformPointer>=0)return false;
        if(strokes.isEmpty()){dirty=true;return false;}
        if(width!=view.paperW||height!=view.paperH)clear();
        boolean erasing=view.erasing&&view.before!=null&&view.eraseIndex!=null;
        if(page!=strokes||key!=appearance||count>strokes.size()||(!erasing&&count>0&&strokes.get(count-1)!=last))dirty=true;
        if(front==null){width=view.paperW;height=view.paperH;float cap=view.getWidth()>1200?2000:1400;scale=Math.min(2.4f,cap/Math.max(width,height));int w=Math.max(1,(int)Math.ceil(width*scale)),h=Math.max(1,(int)Math.ceil(height*scale));try{front=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);}catch(OutOfMemoryError e){clear();return false;}page=strokes;key=appearance;}
        if(dirty){markers.clear();if(behind!=null)behind.eraseColor(Color.TRANSPARENT);front.eraseColor(Color.TRANSPARENT);count=0;last=null;dirty=false;page=strokes;key=appearance;eraseDirty.setEmpty();}
        if(erasing&&count==strokes.size()&&!eraseDirty.isEmpty()){RectF region=new RectF(eraseDirty);region.inset(-2/scale,-2/scale);for(int layer=0;layer<2;layer++){Bitmap image=layer==0?behind:front;if(image==null)continue;Canvas c=new Canvas(image);c.scale(scale,scale);c.save();c.clipRect(region);c.drawColor(Color.TRANSPARENT,PorterDuff.Mode.CLEAR);for(int i:view.eraseIndex.slots(region)){Notebook.Stroke s=strokes.get(i);if(HighlighterLayer.inLayer(s,layer)&&!s.points.isEmpty()&&RectF.intersects(view.strokeBounds(s),region))view.drawStroke(c,s);}c.restore();}markers.clear();for(Notebook.Stroke s:strokes)if(HighlighterLayer.marker(s))markers.add(s);eraseDirty.setEmpty();last=count==0?null:strokes.get(count-1);}
        if(count<strokes.size()){Canvas a=null,b=new Canvas(front);b.scale(scale,scale);for(int i=count;i<strokes.size();i++){Notebook.Stroke s=strokes.get(i);if(HighlighterLayer.marker(s)){markers.add(s);continue;}if(s.behind&&a==null){try{if(behind==null)behind=Bitmap.createBitmap(front.getWidth(),front.getHeight(),Bitmap.Config.ARGB_8888);}catch(OutOfMemoryError e){clear();return false;}a=new Canvas(behind);a.scale(scale,scale);}view.drawStroke(s.behind?a:b,s);}count=strokes.size();last=count==0?null:strokes.get(count-1);}
        return true;
    }
    void draw(Canvas c,int layer,Paint p){Bitmap bitmap=layer==0?behind:front;if(bitmap==null)return;p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);p.setFilterBitmap(true);c.drawBitmap(bitmap,null,new RectF(0,0,width,height),p);}
}
