package com.inkora.app;

import android.content.Context;
import android.view.*;
import android.widget.LinearLayout;

/** Wraps fixed-size interactive controls instead of clipping or shrinking their targets. */
final class AdaptiveToolRow extends LinearLayout {
    private final int gap;
    AdaptiveToolRow(Context c,int gap){super(c);this.gap=gap;setOrientation(HORIZONTAL);}
    @Override protected void onMeasure(int ws,int hs){
        int limit=MeasureSpec.getSize(ws);if(MeasureSpec.getMode(ws)==MeasureSpec.UNSPECIFIED)limit=Integer.MAX_VALUE/4;
        int content=Math.max(1,limit-getPaddingLeft()-getPaddingRight()),x=0,y=0,row=0,max=0;
        for(int i=0;i<getChildCount();i++){View child=getChildAt(i);if(child.getVisibility()==GONE)continue;LayoutParams p=(LayoutParams)child.getLayoutParams();int w=p.width>0?p.width:48;int h=p.height>0?p.height:48;child.measure(MeasureSpec.makeMeasureSpec(Math.min(content,w),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(h,MeasureSpec.EXACTLY));w=child.getMeasuredWidth();h=child.getMeasuredHeight();if(com.inkora.ink.ToolbarLayout.wrap(x,w,gap,content)){max=Math.max(max,x);y+=row+gap;x=0;row=0;}if(x>0)x+=gap;x+=w;row=Math.max(row,h);}
        max=Math.max(max,x);setMeasuredDimension(resolveSize(max+getPaddingLeft()+getPaddingRight(),ws),resolveSize(y+row+getPaddingTop()+getPaddingBottom(),hs));
    }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        int limit=getWidth()-getPaddingLeft()-getPaddingRight(),x=0,y=getPaddingTop(),row=0;boolean rtl=getLayoutDirection()==LAYOUT_DIRECTION_RTL;
        for(int i=0;i<getChildCount();i++){View child=getChildAt(i);if(child.getVisibility()==GONE)continue;int w=child.getMeasuredWidth(),h=child.getMeasuredHeight();if(com.inkora.ink.ToolbarLayout.wrap(x,w,gap,limit)){x=0;y+=row+gap;row=0;}if(x>0)x+=gap;int left=rtl?getWidth()-getPaddingRight()-x-w:getPaddingLeft()+x;child.layout(left,y,left+w,y+h);x+=w;row=Math.max(row,h);}
    }
}
