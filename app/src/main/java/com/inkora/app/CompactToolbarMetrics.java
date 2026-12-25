package com.inkora.app;

/** Space shared by the scroll viewport and the fixed history and collapse controls. */
final class CompactToolbarMetrics {
    final int extent,scroll,cell;
    final boolean scrollFixedExtras;

    CompactToolbarMetrics(int available,int padding,int preferredCell,int count) {
        int content=Math.max(0,available-padding);
        // In a restricted pane, the handle and tool center can join the scrolling tools.
        scrollFixedExtras=content<6*preferredCell;
        int fixed=scrollFixedExtras?3:5;
        cell=Math.min(preferredCell,content/(fixed+1));
        extent=Math.min(available,padding+(count+5)*cell);
        scroll=Math.max(0,extent-padding-fixed*cell);
    }
}
