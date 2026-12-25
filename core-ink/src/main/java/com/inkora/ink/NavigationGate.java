package com.inkora.ink;

/** Bounds navigation state to a single generation; stale work can't attach to a new screen. */
public final class NavigationGate {
    private long generation; private boolean busy;
    public long begin(){if(busy)return -1;busy=true;return ++generation;}
    public boolean complete(long token){if(token!=generation||!busy)return false;busy=false;return true;}
    public void cancel(){generation++;busy=false;}
    public boolean busy(){return busy;}
}
