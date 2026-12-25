package com.inkora.app;

/** Separates a resize from a nearby double tap without relying on a particular split axis. */
final class DividerGesture {
    final float slop, tapDistance; final long timeout;
    float startX,startY,lastX,lastY; long last=-1; boolean drag;
    DividerGesture(float slop,float tapDistance,long timeout){this.slop=slop;this.tapDistance=tapDistance;this.timeout=timeout;}
    void down(float x,float y){startX=x;startY=y;drag=false;}
    boolean move(float x,float y){if(Math.hypot(x-startX,y-startY)>slop){drag=true;last=-1;}return drag;}
    boolean up(float x,float y,long t){if(move(x,y))return false;boolean swap=last>=0&&t-last<=timeout&&Math.hypot(x-lastX,y-lastY)<=tapDistance;last=swap?-1:t;lastX=x;lastY=y;return swap;}
    void cancel(){last=-1;drag=false;}
}
