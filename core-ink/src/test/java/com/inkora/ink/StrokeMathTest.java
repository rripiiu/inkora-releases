package com.inkora.ink;
public final class StrokeMathTest {
    public static void main(String[] args){
        if(StrokeMath.smooth(0,5,0,0,1)!=5)throw new AssertionError("Off");
        if(StrokeMath.smooth(0,5,0,1,1)>=5)throw new AssertionError("Smoothing");
        if(StrokeMath.corner(0,0,1,0,1,1)!=0)throw new AssertionError("Corner");
        if(StrokeMath.smooth(0,5,10,1,1)!=5)throw new AssertionError("Straight line");
        if(StrokeMath.pressure(.5f,2)>=StrokeMath.pressure(.5f,1))throw new AssertionError("Pressure curve");
        System.out.println("PASS: smoothing off, jitter reduction, corner preservation, straight line, pressure curve");
    }
}
