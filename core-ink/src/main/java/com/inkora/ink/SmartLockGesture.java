package com.inkora.ink;

/** One completed gesture, one command. A hold is committed on release so a later drag cannot toggle the lock. */
public final class SmartLockGesture {
    public static final int NONE=0,TAP=1,HOLD=2,DRAG=3;
    private final float slop;private final long holdTime;private float x,y;private long time;private boolean active,drag;
    public SmartLockGesture(float slop,long holdTime){this.slop=slop;this.holdTime=holdTime;}
    public void down(float x,float y,long time){this.x=x;this.y=y;this.time=time;active=true;drag=false;}
    public boolean move(float x,float y){if(active&&Math.hypot(x-this.x,y-this.y)>slop)drag=true;return active&&drag;}
    public int up(float x,float y,long now){if(!active)return NONE;move(x,y);active=false;return drag?DRAG:now-time>=holdTime?HOLD:TAP;}
    public void cancel(){active=false;drag=false;}
}
