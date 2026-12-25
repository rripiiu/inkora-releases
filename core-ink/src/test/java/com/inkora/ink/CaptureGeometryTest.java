package com.inkora.ink;

public final class CaptureGeometryTest {
    static void check(boolean yes){if(!yes)throw new AssertionError();}
    public static void main(String[] args){
        check(CaptureGeometry.scale(100,50,2048)==3f);
        float s=CaptureGeometry.scale(2000,2000,2048);
        check(2000*s<=2048&&2000d*2000*s*s<=3000001);
        check(CaptureGeometry.scale(5000,100,1024)*5000<=1024.001);
        check(CaptureGeometry.clampShift(-100,20,80,100)==-20);
        check(CaptureGeometry.clampShift(100,20,80,100)==20);
        double[] ext=CaptureGeometry.rotatedHalfExtents(80,40,90);
        check(Math.abs(ext[0]-20)<.00001&&Math.abs(ext[1]-40)<.00001);
        boolean failed=false;try{CaptureGeometry.scale(0,20,1024);}catch(IllegalArgumentException expected){failed=true;}check(failed);
        failed=false;try{CaptureGeometry.clampShift(0,0,500,100);}catch(IllegalArgumentException expected){failed=true;}check(failed);
        System.out.println("CaptureGeometryTest passed");
    }
}
