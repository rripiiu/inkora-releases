package com.inkora.ink;

/** Document/source-space geometry shared by the image editor and JVM tests. */
public final class ImageGeometry {
    private ImageGeometry(){}
    public static double[] local(double x,double y,double cx,double cy,double degrees){double a=Math.toRadians(degrees),dx=x-cx,dy=y-cy;return new double[]{dx*Math.cos(a)+dy*Math.sin(a),-dx*Math.sin(a)+dy*Math.cos(a)};}
    public static double[] cropRatio(double aspect,double sourceWidth,double sourceHeight){if(!(aspect>0&&sourceWidth>0&&sourceHeight>0))throw new IllegalArgumentException();double n=aspect*sourceHeight/sourceWidth,w=Math.min(1,n),h=Math.min(1,1/n);return new double[]{(1-w)/2,(1-h)/2,(1+w)/2,(1+h)/2};}
    public static double[] resized(double w,double h,int hx,int hy,double dx,double dy,boolean ratio){double nw=Math.max(16,w+hx*dx),nh=Math.max(16,h+hy*dy);if(ratio){double k=hx==0?nh/h:hy==0?nw/w:Math.abs(nw/w-1)>Math.abs(nh/h-1)?nw/w:nh/h;k=Math.max(k,Math.max(16/w,16/h));k=Math.min(k,Math.min(8000/w,8000/h));nw=w*k;nh=h*k;}return new double[]{Math.min(8000,nw),Math.min(8000,nh)};}
}
