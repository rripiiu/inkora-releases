package com.inkora.app;

import android.graphics.*;
import com.inkora.ink.*;
import java.util.*;

/** Bounded vector geometry for new strokes. Legacy engine versions stay in ProfessionalInk. */
final class FluidInk {
    static final class Geometry {final Path main=new Path(),edge=new Path(),grain=new Path(),dense=new Path();}
    final LinkedHashMap<Notebook.Stroke,Geometry> cache=new LinkedHashMap<>(64,.75f,true);int samples;Notebook.Stroke lastLive;int lastLiveCount=-1;Notebook.Sample lastLivePoint;Geometry liveGeometry;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    void clear(){cache.clear();samples=0;lastLive=null;lastLivePoint=null;liveGeometry=null;lastLiveCount=-1;}
    void draw(Canvas c,Notebook.Stroke s,int color,boolean live){Geometry g;if(live){int n=s.points.size();Notebook.Sample end=n==0?null:s.points.get(n-1);if(lastLive==s&&lastLiveCount==n&&lastLivePoint==end&&!s.shape.isEmpty())g=liveGeometry;else if(lastLive==s&&lastLiveCount==n&&lastLivePoint==end&&n>0)g=liveGeometry;else{g=build(s);lastLive=s;lastLiveCount=n;lastLivePoint=end;liveGeometry=g;}}else g=cache.get(s);if(g==null){g=build(s);int weight=s.points.size();if(weight<=10000){cache.put(s,g);samples+=weight;while(samples>16000||cache.size()>128){Notebook.Stroke old=cache.keySet().iterator().next();samples-=old.points.size();cache.remove(old);}}}int alpha=Color.alpha(color),rgb=color&0xffffff;float d=FluidBrush.density(s.brush);p.setStyle(Paint.Style.FILL);
        if(s.brush==18){p.setColor(rgb|(Math.max(1,Math.round(alpha*.10f))<<24));c.drawPath(g.edge,p);}
        p.setColor(rgb|(Math.max(1,Math.round(alpha*d))<<24));c.drawPath(g.main,p);
        if(s.brush==8||s.brush==9||s.brush==13||s.brush>=18){p.setColor(rgb|(Math.max(1,Math.round(alpha*(s.brush==18?.16f:s.brush==20?.25f:.30f)))<<24));c.drawPath(g.grain,p);p.setColor(rgb|(Math.max(1,Math.round(alpha*.22f))<<24));c.drawPath(g.dense,p);}
    }
    Geometry build(Notebook.Stroke s){android.os.Trace.beginSection("INKORA Fluid path");try{return buildGeometry(s);}finally{android.os.Trace.endSection();}} Geometry buildGeometry(Notebook.Stroke s){Geometry g=new Geometry();int n=s.points.size();if(n==0)return g;int stride=Math.max(1,(n+2047)/2048);float lastX=0,lastY=0,lastR=0;boolean first=true;boolean texture=s.brush==8||s.brush==9||s.brush==13||s.brush>=18;float tilt=s.tilt<0?0:s.tilt/1.5707963f;
        for(int index=0;index<n;index=Math.min(n,index+stride)){int i=index>=n-1?n-1:index;Notebook.Sample q=s.points.get(i),a=s.points.get(Math.max(0,i-1)),b=s.points.get(Math.min(n-1,i+1));float x=q.x,y=q.y;if(i>0&&i<n-1&&s.shape.isEmpty()){float corner=StrokeMath.corner(a.x,a.y,x,y,b.x,b.y);x=StrokeMath.smooth(a.x,x,b.x,s.smoothing*.8f,corner);y=StrokeMath.smooth(a.y,y,b.y,s.smoothing*.8f,corner);}float speed=b.time>a.time?(float)Math.hypot(b.x-a.x,b.y-a.y)/(b.time-a.time)/2:0;float pressure=StrokeMath.pressure(q.pressure,s.sensitivity);float phase=s.phase(n==1?.5f:Math.min(1,i/(float)(n-1)));float r=Math.max(.15f,s.size*FluidBrush.width(s.brush,pressure,speed,(float)Math.atan2(b.y-a.y,b.x-a.x),s.nibAngle,phase,tilt,s.pressureEnabled)/2);
            if(s.brush==12){if(s.squareNib)g.main.addRect(x-r,y-r,x+r,y+r,Path.Direction.CW);else g.main.addCircle(x,y,r,Path.Direction.CW);}else g.main.addCircle(x,y,r*(texture?.75f:1),Path.Direction.CW);
            if(s.brush==18)g.edge.addCircle(x,y,r*1.25f,Path.Direction.CW);
            if(!first){float dx=x-lastX,dy=y-lastY,len=(float)Math.hypot(dx,dy);if(len>.001){float nx=-dy/len,ny=dx/len;float k=texture?.75f:1;join(g.main,lastX,lastY,x,y,nx,ny,lastR*k,r*k);if(s.brush==18)join(g.edge,lastX,lastY,x,y,nx,ny,lastR*1.25f,r*1.25f);if(texture){int steps=Math.min(24,Math.max(1,(int)(len/Math.max(.8f,r*.28f))));for(int j=0;j<steps;j++){float t=(j+.5f)/steps;int bits=(i*1103515245+j*12345)^0x6a09e667;float off=((bits>>>8&255)/127.5f-1)*r;float rr=Math.max(.12f,r*(s.brush==20?.23f:s.brush==19?.15f:.10f));float px=lastX+dx*t+nx*off,py=lastY+dy*t+ny*off;g.grain.addCircle(px,py,rr,Path.Direction.CW);if((bits&255)<pressure*180)g.dense.addCircle(px,py,rr*.8f,Path.Direction.CW);}}}}first=false;lastX=x;lastY=y;lastR=r;if(index+stride>=n&&i<n-1)index=n-1-stride;}
        return g;
    }
    static void join(Path p,float ax,float ay,float bx,float by,float nx,float ny,float ar,float br){p.moveTo(ax-nx*ar,ay-ny*ar);p.lineTo(bx-nx*br,by-ny*br);p.lineTo(bx+nx*br,by+ny*br);p.lineTo(ax+nx*ar,ay+ny*ar);p.close();}
}
