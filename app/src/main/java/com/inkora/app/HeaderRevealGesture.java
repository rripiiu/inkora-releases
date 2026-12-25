package com.inkora.app;

/** One reveal per intentional, single-finger drag toward earlier content. */
final class HeaderRevealGesture {
    static final long VISIBLE_MS=5000;
    private boolean armed;
    private float along,across;

    void start(){armed=true;along=across=0;}
    void cancel(){armed=false;along=across=0;}

    boolean move(float traveled,float cross,float threshold){
        if(!armed)return false;
        if(traveled<0){along=across=0;return false;}
        if(traveled==0)return false;
        along+=traveled;across+=Math.abs(cross);
        if(along<threshold||along<across*1.2f)return false;
        cancel();
        return true;
    }
}
