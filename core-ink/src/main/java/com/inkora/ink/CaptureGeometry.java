package com.inkora.ink;

/** Allocation bounds and movement limits shared by capture and editable transfer. */
public final class CaptureGeometry {
    private CaptureGeometry() {}
    public static float scale(float width,float height,int maximumEdge){
        if(!Float.isFinite(width)||!Float.isFinite(height)||width<=0||height<=0)throw new IllegalArgumentException("Invalid capture");
        int edge=Math.max(512,Math.min(2048,maximumEdge));
        return (float)Math.min(3d,Math.min(edge/(double)Math.max(width,height),Math.sqrt(3000000d/((double)width*height))));
    }
    public static double clampShift(double proposed,double min,double max,double page){
        if(max-min>page)throw new IllegalArgumentException("Selection exceeds page");
        return Math.max(-min,Math.min(page-max,proposed));
    }
    public static double[] rotatedHalfExtents(double width,double height,double degrees){
        double r=Math.toRadians(degrees),c=Math.abs(Math.cos(r)),s=Math.abs(Math.sin(r));
        return new double[]{(width*c+height*s)/2,(width*s+height*c)/2};
    }
}
