package com.inkora.ink;
public final class SelectionMath {
    private SelectionMath(){}
    public static double distance(double px,double py,double ax,double ay,double bx,double by){double dx=bx-ax,dy=by-ay,l=dx*dx+dy*dy,t=l==0?0:Math.max(0,Math.min(1,((px-ax)*dx+(py-ay)*dy)/l));return Math.hypot(px-ax-t*dx,py-ay-t*dy);}
    private static double cross(double ax,double ay,double bx,double by,double cx,double cy){return(bx-ax)*(cy-ay)-(by-ay)*(cx-ax);}
    public static boolean crosses(double ax,double ay,double bx,double by,double cx,double cy,double dx,double dy,double radius){double a=cross(ax,ay,bx,by,cx,cy),b=cross(ax,ay,bx,by,dx,dy),c=cross(cx,cy,dx,dy,ax,ay),d=cross(cx,cy,dx,dy,bx,by);if(a*b<0&&c*d<0)return true;return Math.min(Math.min(distance(ax,ay,cx,cy,dx,dy),distance(bx,by,cx,cy,dx,dy)),Math.min(distance(cx,cy,ax,ay,bx,by),distance(dx,dy,ax,ay,bx,by)))<=radius;}
}
