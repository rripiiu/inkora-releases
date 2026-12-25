package com.inkora.app;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

/** The selection frame uses the same coordinates as the scrollable brush cards. */
final class BrushIndicator extends LinearLayout {
    private final MainActivity activity;
    private final HorizontalScrollView scroll;
    private final Paint outline=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF frame=new RectF();
    private ValueAnimator motion;

    BrushIndicator(MainActivity activity,HorizontalScrollView scroll){
        super(activity);
        this.activity=activity;this.scroll=scroll;
        outline.setColor(activity.design.accent);
        outline.setStrokeWidth(activity.dp(2));
        outline.setStyle(Paint.Style.STROKE);
    }

    void select(View item,boolean animate){
        cancel();
        float inset=outline.getStrokeWidth()/2;
        RectF end=new RectF(item.getLeft()+inset,item.getTop()+inset,
                item.getRight()-inset,item.getBottom()-inset);
        int startScroll=scroll.getScrollX();
        int viewport=scroll.getWidth();
        int endScroll=Math.max(0,Math.min(Math.max(0,getWidth()-viewport),
                Math.max(item.getRight()-viewport,Math.min(startScroll,item.getLeft()))));
        if(!animate||frame.isEmpty()||!UiPerformance.motion(activity)){
            frame.set(end);scroll.scrollTo(endScroll,0);invalidate();return;
        }
        RectF start=new RectF(frame);
        motion=ValueAnimator.ofFloat(0,1);
        motion.setDuration((long)Math.max(150,Math.min(230,150+
                Math.abs(end.left-start.left)/activity.dp(88)*25)));
        motion.setInterpolator(new DecelerateInterpolator());
        motion.addUpdateListener(value->{
            float t=(float)value.getAnimatedValue();
            frame.set(lerp(start.left,end.left,t),lerp(start.top,end.top,t),
                    lerp(start.right,end.right,t),lerp(start.bottom,end.bottom,t));
            if(startScroll!=endScroll)scroll.scrollTo(Math.round(lerp(startScroll,endScroll,t)),0);
            invalidate();
        });
        motion.start();
    }

    private static float lerp(float start,float end,float fraction){return start+(end-start)*fraction;}

    @Override protected void dispatchDraw(Canvas canvas){
        super.dispatchDraw(canvas);
        if(!frame.isEmpty())canvas.drawRoundRect(frame,activity.dp(9),activity.dp(9),outline);
    }

    void cancel(){if(motion!=null){motion.cancel();motion=null;}}
}
