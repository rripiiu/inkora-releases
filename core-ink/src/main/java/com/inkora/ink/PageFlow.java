package com.inkora.ink;

/** Geometry for a stack of uniformly sized notebook sheets. */
public final class PageFlow {
    private PageFlow(){}
    public static double stride(double paperHeight,double gap){return paperHeight+gap;}
    public static int pageAt(double localY,int anchor,int count,double height,double gap){
        double stride=stride(height,gap); int relative=(int)Math.floor(localY/stride);
        double within=localY-relative*stride; int page=anchor+relative;
        if(gap==0&&page==count&&within==0)return count-1;
        return page>=0&&page<count&&within>=0&&within<=height?page:-1;
    }
    public static double bottomLimit(int anchor,int count,double scale,double height,double gap,double screenHeight,double margin){
        return Math.min(margin,screenHeight-margin-height*scale)-(count-1-anchor)*stride(height,gap)*scale;
    }

    /** Drag deltas and limits are all measured in screen pixels. */
    public static double pan(double current,double delta,double low,double high){
        // A pinch can leave the origin outside the resting bounds. Let the next
        // finger move it back at the same speed, without snapping on handoff.
        double minimum=Math.min(current,low),maximum=Math.max(current,high);
        return Math.max(minimum,Math.min(maximum,current+delta));
    }

    /** Keep a narrow page strip on screen even during a diagonal swipe. */
    public static double crossAxis(double current,double delta,double paper,double extent){
        if(extent<=0||paper<=0)return current+delta;
        return pan(current,delta,Math.min(0,extent-paper),Math.max(0,extent-paper));
    }
}
