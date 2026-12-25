package com.inkora.ink;
/** Eraser footprint: distance to a swept capsule, exact in document coordinates. */
public final class SweepMath {
    private SweepMath(){}
    public static boolean contains(double x,double y,double ax,double ay,double bx,double by,double radius){return SelectionMath.distance(x,y,ax,ay,bx,by)<=radius;}
    public static boolean intersects(double ax,double ay,double bx,double by,double cx,double cy,double dx,double dy,double combinedRadius){return SelectionMath.crosses(ax,ay,bx,by,cx,cy,dx,dy,combinedRadius);}
    /** A convex capsule contains another capsule if both endpoints fit its eroded interior. */
    public static boolean covers(double ax,double ay,double bx,double by,double radius,double cx,double cy,double dx,double dy,double innerRadius){double margin=radius-innerRadius;return margin>=0&&contains(cx,cy,ax,ay,bx,by,margin)&&contains(dx,dy,ax,ay,bx,by,margin);}
}
