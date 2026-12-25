package com.inkora.ink;
public final class ImageGeometryTest {
    static void eq(double a,double b){if(Math.abs(a-b)>1e-7)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){
        double[] p=ImageGeometry.local(10,20,10,10,90);eq(p[0],10);eq(p[1],0);
        for(double aspect:new double[]{1,4.0/3,3.0/4,16.0/9,9.0/16}){double[] r=ImageGeometry.cropRatio(aspect,4000,3000);eq((r[2]-r[0])*4000/((r[3]-r[1])*3000),aspect);if(r[0]<0||r[1]<0||r[2]>1||r[3]>1)throw new AssertionError("Crop not bounded");}
        double[] size=ImageGeometry.resized(400,200,1,1,-100,-50,true);eq(size[0],300);eq(size[1],150);
        size=ImageGeometry.resized(400,200,0,1,0,100,true);eq(size[0],600);eq(size[1],300);
        size=ImageGeometry.resized(400,200,1,1,100,100,false);eq(size[0],500);eq(size[1],300);
        System.out.println("ImageGeometryTest passed");
    }
}
