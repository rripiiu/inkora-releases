package com.inkora.app;

/** Page-local geometry; offsets use actual PDF dimensions, not bitmap dimensions. */
final class PdfPageStrip {
    final int[] widths,heights;
    final double[] horizontal,vertical;
    final double gap;
    PdfPageStrip(int[] widths,int[] heights,double gap){
        if(widths.length==0||widths.length!=heights.length)throw new IllegalArgumentException("Invalid PDF pages");
        this.widths=widths.clone();this.heights=heights.clone();this.gap=gap;
        horizontal=new double[widths.length+1];vertical=new double[heights.length+1];
        for(int i=0;i<widths.length;i++){if(widths[i]<=0||heights[i]<=0)throw new IllegalArgumentException("Invalid PDF page size");horizontal[i+1]=horizontal[i]+widths[i]+gap;vertical[i+1]=vertical[i]+heights[i]+gap;}
    }
    int count(){return widths.length;}
    double offset(int page,boolean horizontalFlow){return (horizontalFlow?horizontal:vertical)[page];}
    double span(int page,boolean h){return h?widths[page]:heights[page];}
    double total(boolean h){return offset(count(),h)-gap;}
    int slot(double position,boolean h){double[] offsets=h?horizontal:vertical;int lo=0,hi=count()-1;while(lo<hi){int mid=(lo+hi+1)>>>1;if(offsets[mid]<=position)lo=mid;else hi=mid-1;}return lo;}
    int hit(double position,boolean h){int p=slot(position,h);return position>=offset(p,h)&&position<=offset(p,h)+span(p,h)?p:-1;}
    double low(int anchor,boolean h,double scale,double extent,double margin){return Math.min(margin+offset(anchor,h)*scale,extent-margin-(total(h)-offset(anchor,h))*scale);}
}
