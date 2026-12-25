package com.inkora.app;

import android.graphics.*;
import org.json.*;
import java.util.*;

/** Immutable image state; original bytes are content-addressed, never rewritten by edits. */
final class ImageObject {
    final String id,asset;
    final int sw,sh;
    final float x,y,w,h,angle,opacity,l,t,r,b;
    final boolean locked,ratio,flipX,flipY; final ArrayList<Notebook.Stroke> ink=new ArrayList<>();
    ImageObject(String id,String asset,int sw,int sh,float x,float y,float w,float h,float angle,float opacity,float l,float t,float r,float b,boolean locked,boolean ratio,boolean flipX,boolean flipY){
        this.id=id;this.asset=asset;this.sw=sw;this.sh=sh;this.x=x;this.y=y;this.w=w;this.h=h;this.angle=angle;this.opacity=opacity;this.l=l;this.t=t;this.r=r;this.b=b;this.locked=locked;this.ratio=ratio;this.flipX=flipX;this.flipY=flipY;
    }
    static ImageObject create(ImageStore.Asset a,float x,float y,float w,float h){return new ImageObject(UUID.randomUUID().toString(),a.hash,a.width,a.height,x,y,w,h,0,1,0,0,1,1,false,true,false,false);}
    ImageObject geometry(float x,float y,float w,float h,float angle){return inherit(new ImageObject(id,asset,sw,sh,x,y,w,h,angle,opacity,l,t,r,b,locked,ratio,flipX,flipY));}
    ImageObject attributes(float alpha,boolean lock,boolean proportional,boolean fx,boolean fy){return inherit(new ImageObject(id,asset,sw,sh,x,y,w,h,angle,alpha,l,t,r,b,lock,proportional,fx,fy));}
    ImageObject crop(float l,float t,float r,float b,boolean fx,boolean fy){float nw=w*(r-l)/(this.r-this.l),nh=h*(b-t)/(this.b-this.t);return inherit(new ImageObject(id,asset,sw,sh,x,y,Math.max(8,nw),Math.max(8,nh),angle,opacity,l,t,r,b,locked,ratio,fx,fy));}
    ImageObject duplicate(){return inherit(new ImageObject(UUID.randomUUID().toString(),asset,sw,sh,x+20,y+20,w,h,angle,opacity,l,t,r,b,locked,ratio,flipX,flipY));}
    ImageObject inherit(ImageObject next){next.ink.addAll(ink);return next;}
    ImageObject withInk(ArrayList<Notebook.Stroke> strokes){ImageObject next=geometry(x,y,w,h,angle);next.ink.clear();next.ink.addAll(strokes);return next;}
    Matrix sourceMatrix(){Matrix m=new Matrix();m.postTranslate(-l*sw,-t*sh);m.postScale(w/((r-l)*sw),h/((b-t)*sh));m.postTranslate(-w/2,-h/2);m.postScale(flipX?-1:1,flipY?-1:1);m.postRotate(angle);m.postTranslate(x,y);return m;}
    void drawInk(Canvas c,InkView renderer,Bitmap bitmap){if(ink.isEmpty())return;c.save();c.concat(sourceMatrix());c.clipRect(l*sw,t*sh,r*sw,b*sh);HighlighterLayer.attached(renderer,c,ink,bitmap);c.restore();}
    PointF local(float px,float py){double[] p=com.inkora.ink.ImageGeometry.local(px,py,x,y,angle);return new PointF((float)p[0],(float)p[1]);}
    boolean hit(float px,float py){PointF p=local(px,py);return Math.abs(p.x)<=w/2&&Math.abs(p.y)<=h/2;}
    JSONObject json()throws JSONException{return new JSONObject().put("id",id).put("asset",asset).put("sw",sw).put("sh",sh).put("x",x).put("y",y).put("w",w).put("h",h).put("angle",angle).put("opacity",opacity).put("l",l).put("t",t).put("r",r).put("b",b).put("locked",locked).put("ratio",ratio).put("flipX",flipX).put("flipY",flipY).put("attachedInk",Notebook.pageJson(ink));}
    static ImageObject read(JSONObject j)throws JSONException{
        String asset=j.getString("asset");if(!ImageStore.valid(asset))throw new JSONException("Invalid image asset");
        float l=(float)j.getDouble("l"),t=(float)j.getDouble("t"),r=(float)j.getDouble("r"),b=(float)j.getDouble("b"),w=(float)j.getDouble("w"),h=(float)j.getDouble("h");
        if(!(l>=0&&t>=0&&r<=1&&b<=1&&r>l&&b>t&&w>0&&h>0))throw new JSONException("Invalid image geometry");
        ImageObject value=new ImageObject(j.getString("id"),asset,j.getInt("sw"),j.getInt("sh"),(float)j.getDouble("x"),(float)j.getDouble("y"),w,h,(float)j.getDouble("angle"),Math.max(0,Math.min(1,(float)j.getDouble("opacity"))),l,t,r,b,j.optBoolean("locked"),j.optBoolean("ratio",true),j.optBoolean("flipX"),j.optBoolean("flipY"));JSONArray attached=j.optJSONArray("attachedInk");if(attached!=null)value.ink.addAll(Notebook.decodePage(attached));return value;
    }
    void draw(Canvas c,Bitmap bitmap,Paint p){
        c.save();c.translate(x,y);c.rotate(angle);c.scale(flipX?-1:1,flipY?-1:1);RectF dst=new RectF(-w/2,-h/2,w/2,h/2);
        if(bitmap!=null){int bw=bitmap.getWidth(),bh=bitmap.getHeight();Rect src=new Rect((int)(l*bw),(int)(t*bh),Math.min(bw,Math.max((int)(l*bw)+1,(int)Math.ceil(r*bw))),Math.min(bh,Math.max((int)(t*bh)+1,(int)Math.ceil(b*bh))));p.setColor(Color.WHITE);p.setAlpha(Math.round(opacity*255));p.setFilterBitmap(true);c.drawBitmap(bitmap,src,dst,p);p.setAlpha(255);}
        else{p.setColor(0xffb9b9bf);c.drawRect(dst,p);}
        c.restore();
    }
}
