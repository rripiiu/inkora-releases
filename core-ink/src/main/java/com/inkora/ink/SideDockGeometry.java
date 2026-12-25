package com.inkora.ink;

/** Non-overlapping placement in the available pane; dimensions are physical pixels. */
public final class SideDockGeometry {
    private SideDockGeometry(){}
    public static int[] place(int l,int t,int r,int b,int barLeft,int barTop,int barWidth,int gap,int desiredWidth,int desiredHeight,int minimumWidth){
        int left=Math.max(0,barLeft-l-gap),right=Math.max(0,r-barLeft-barWidth-gap);
        boolean rightSide=right>left;int available=rightSide?right:left;
        if(available<minimumWidth||b<=t)return null;
        int width=Math.min(desiredWidth,available),height=Math.min(desiredHeight,b-t);
        int x=rightSide?barLeft+barWidth+gap:barLeft-width-gap;
        int y=Math.max(t,Math.min(barTop,b-height));
        return new int[]{x,y,width,height};
    }
}
