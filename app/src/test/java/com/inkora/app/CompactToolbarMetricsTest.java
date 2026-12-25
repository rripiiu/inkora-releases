package com.inkora.app;

public final class CompactToolbarMetricsTest {
    public static void main(String[] args) {
        for(int density=1;density<=4;density++)for(int dp=60;dp<=1200;dp++) {
            int available=dp*density,padding=12*density,standard=48*density;
            CompactToolbarMetrics metrics=new CompactToolbarMetrics(available,padding,standard,11);
            int pinned=metrics.scrollFixedExtras?3:5;
            if(metrics.extent>available || metrics.scroll<metrics.cell ||
                metrics.scroll+pinned*metrics.cell+padding!=metrics.extent ||
                (available-padding>=4*standard && metrics.cell!=standard)) {
                throw new AssertionError("Invalid toolbar extent at "+dp+" dp");
            }
        }
        CompactToolbarMetrics ample=new CompactToolbarMetrics(1000,12,48,11);
        if(ample.scrollFixedExtras || ample.extent!=780 || ample.scroll!=528)throw new AssertionError("Full toolbar");
        CompactToolbarMetrics split=new CompactToolbarMetrics(220,12,48,11);
        if(!split.scrollFixedExtras || split.scroll!=64 || split.cell!=48)throw new AssertionError("Split toolbar");
        System.out.println("CompactToolbarMetricsTest PASS: fixed history and collapse with a bounded scroll viewport");
    }
}
