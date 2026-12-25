package com.inkora.ink;
public final class FloatingToolbarBoundsTest {
    static void eq(float a,float b){if(Math.abs(a-b)>.001)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){
        eq(FloatingToolbarBounds.place(.5f,8,832,56),392);eq(FloatingToolbarBounds.place(1,8,352,500),8);
        eq(FloatingToolbarBounds.fraction(392,8,832,56),.5f);
        eq(FloatingToolbarBounds.avoidDivider(380,56,8,832,414,426),358);
        eq(FloatingToolbarBounds.avoidDivider(410,56,8,832,414,426),426);
        for(int w:new int[]{360,600,840,1200})for(int extent:new int[]{56,320,520}){float x=FloatingToolbarBounds.place(.97f,8,w-8,extent);if(x<8||x>Math.max(8,w-8-extent))throw new AssertionError();}
        System.out.println("FloatingToolbarBoundsTest passed");
    }
}
