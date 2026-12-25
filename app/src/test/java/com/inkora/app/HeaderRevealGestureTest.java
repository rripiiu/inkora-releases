package com.inkora.app;

public final class HeaderRevealGestureTest {
    public static void main(String[] args){
        HeaderRevealGesture gesture=new HeaderRevealGesture();
        check(HeaderRevealGesture.VISIBLE_MS==5000,"Title interval");
        check(!gesture.move(100,0,28),"Only a direct gesture can arm a reveal");
        gesture.start();
        check(!gesture.move(14,0,28),"Touch slop is insufficient");
        check(gesture.move(14,2,28),"Previous-page drag");
        check(!gesture.move(80,0,28),"One reveal per drag");
        gesture.start();
        check(!gesture.move(0,85,28),"Locked or clamped axis");
        check(!gesture.move(-60,0,28),"Toward next pages");
        check(!gesture.move(30,40,28),"Mostly cross-axis");
        gesture.cancel();
        check(!gesture.move(50,0,28),"Pinch, cancellation, and pen input may not reveal");
        gesture.start();
        check(!gesture.move(18,0,28),"Partial previous movement");
        check(!gesture.move(-5,0,28),"Reversal resets accumulation");
        check(!gesture.move(20,0,28),"Reversal excludes old drift");
        check(gesture.move(8,0,28),"New deliberate previous movement");
        check(FluidLayout.coverColumns(320,1f,3)==2,"Compact cover columns");
        check(FluidLayout.coverColumns(320,1.65f,3)==1,"Large-font cover columns");
        check(FluidLayout.coverColumns(900,1f,3)==3,"Wide cover columns");
        check(FluidLayout.TOOLBAR==FluidLayout.TOUCH+2*FluidLayout.TOOL_PADDING,"Full toolbar target and edge padding");
    }
    private static void check(boolean result,String description){if(!result)throw new AssertionError(description);}
}
