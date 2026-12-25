package com.inkora.ink;

/** Compact radial hit geometry in dp, independent of Android. */
public final class RadialLayout {
    public final float[] x,y; public final float diameter,cx,cy,ox,oy;
    public RadialLayout(float w,float h,float touchX,float touchY,int count,float preferred,boolean left){
        count=Math.max(3,Math.min(8,count));ox=touchX;oy=touchY;
        diameter=Math.max(12,Math.min(preferred,Math.min(w,h)/(count>6?4.3f:3.7f)));
        float radius=(float)((diameter+3)/(2*Math.sin(Math.PI/count)));float extent=radius+diameter/2+2;
        cx=Math.max(extent,Math.min(w-extent,touchX));cy=Math.max(extent,Math.min(h-extent,touchY));
        x=new float[count];y=new float[count];for(int i=0;i<count;i++){double a=-Math.PI/2+(left?-1:1)*2*Math.PI*i/count;x[i]=cx+(float)Math.cos(a)*radius;y[i]=cy+(float)Math.sin(a)*radius;}
    }
    public int hit(float px,float py){if(Math.hypot(px-ox,py-oy)<Math.max(10,diameter*.32)||Math.hypot(px-cx,py-cy)<diameter*.42)return -1;double d=diameter*.64;int best=-1;for(int i=0;i<x.length;i++){double a=Math.hypot(px-x[i],py-y[i]);if(a<d){d=a;best=i;}}return best;}
    public static boolean stationary(float x,float y,float sourceX,float sourceY){return Math.hypot(x-sourceX,y-sourceY)<=5;}
}
