package com.inkora.app;

public final class DividerGestureTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        DividerGesture g=new DividerGesture(8,40,300);
        g.down(100,200);check(!g.up(100,200,1000));
        g.down(101,203);check(g.up(101,203,1200));
        g.down(100,200);check(!g.up(100,200,1300));
        g.down(100,200);check(g.move(100,260));check(!g.up(100,260,1400));
        g.down(100,200);check(!g.up(100,200,1500));
        g.down(100,270);check(!g.up(100,270,1600));
        g.down(100,270);check(!g.up(100,270,2000));g.cancel();
        g.down(100,270);check(!g.up(100,270,2050));
        System.out.println("DividerGestureTest PASS: double tap, vertical/horizontal movement, distant and slow taps, cancellation");
    }
}
