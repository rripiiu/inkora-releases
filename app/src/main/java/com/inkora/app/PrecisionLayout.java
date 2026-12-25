package com.inkora.app;

/** Atomic tool groups, with no partial rows. Dimensions in physical pixels. */
final class PrecisionLayout {
    final boolean colors,widths,history,highlight,eraser,lasso;
    final int cells;
    PrecisionLayout(int available,int cell,int padding,boolean erasing){
        int slots=Math.max(4,(available-padding)/cell);
        // History wins over optional pen controls and preset groups.
        history=slots>=6;
        eraser=slots>=7;highlight=slots>=8;lasso=slots>=9;
        colors=!erasing&&slots>=12;widths=slots>=(erasing?12:15);
        cells=4+(highlight?1:0)+(eraser?1:0)+(lasso?1:0)+(colors?3:0)+(widths?3:0)+(history?2:0);
    }
}
