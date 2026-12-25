package com.inkora.ink;
/** Returns the interval of a segment inside an eraser circle, or null. */
public final class EraseMath {
    private EraseMath(){}
    public static double[] inside(double ax,double ay,double bx,double by,double cx,double cy,double radius){
        double dx=bx-ax,dy=by-ay,x=ax-cx,y=ay-cy,a=dx*dx+dy*dy,b=2*(x*dx+y*dy),c=x*x+y*y-radius*radius;
        if(a<1e-12)return c<=0?new double[]{0,1}:null;
        double disc=b*b-4*a*c;if(disc<0)return null;
        double lo=Math.max(0,(-b-Math.sqrt(disc))/(2*a)),hi=Math.min(1,(-b+Math.sqrt(disc))/(2*a));
        return hi>lo?new double[]{lo,hi}:null;
    }
}
