package com.inkora.ink;

public final class AdaptiveViewportTest {
    static void near(double a,double b){if(Math.abs(a-b)>0.001)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){
        Viewport v=new Viewport();v.fitLayout(800,1100,1280,650,10,true,false,0,0);
        near(v.state().scale(),1.575);near(v.state().x(),10);near(v.state().y(),10);
        near(v.toScreen(800,1100).x(),1270);near(v.toDocument(10,10).x(),0);
        v.navigate(3,10);v.pan(0,-600);Viewport.Point anchor=v.toDocument(640,325);
        v.fitLayout(800,1100,1000,600,10,true,true,1280,650);
        near(v.toDocument(500,300).y(),anchor.y());near(v.state().page(),3);
        v.toggleFullLock();Viewport.State before=v.state();v.fitLayout(800,1100,600,1000,10,false,false,0,0);if(!before.equals(v.state()))throw new AssertionError("Lock ignored");
        v.setLocks(0);v.fitLayout(800,1100,600,1000,10,false,false,0,0);near(v.state().scale(),.725);near(v.state().x(),10);
        v.rotate(Math.PI/2);v.fitLayout(800,1100,1280,650,10,true,false,0,0);near(v.state().scale(),1260.0/1100);near(v.toScreen(0,1100).x(),10);
        System.out.println("AdaptiveViewportTest passed");
    }
}
