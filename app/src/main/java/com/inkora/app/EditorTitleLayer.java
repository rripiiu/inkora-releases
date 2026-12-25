package com.inkora.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Trace;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.LinearLayout;

/** The document title scrolls above the page in one independently drawn bubble. */
final class EditorTitleLayer extends ViewGroup {
    private final View back,more;
    private final EditorGlass glass;
    final EditorStrip title;private final LinearLayout counter;
    private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint border=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int button,expandedRadius,compactRadius,feather;
    private int expanded,compact;
    private float open=1f,left,width,radius,titleRoom;
    private boolean rtl;
    private boolean controlsInteractive=true;

    EditorTitleLayer(MainActivity a,View back,TextView title,View more,LinearLayout counter){
        super(a);
        glass=new EditorGlass(a,this);
        this.back=back;
        this.title=new EditorStrip(a);
        this.more=more;
        this.counter=counter;
        button=a.dp(48);
        expandedRadius=a.dp(12);
        compactRadius=a.dp(24);
        feather=a.dp(18);
        fill.setColor(a.design.floating);
        border.setColor(a.design.border);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(1f);
        for(View child:new View[]{back,this.title,more,counter})addView(child,new LayoutParams(-1,-1));
        setClickable(true);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void size(int expanded,int compact){
        if(this.expanded==expanded&&this.compact==compact)return;
        this.expanded=expanded;
        this.compact=compact;
        requestLayout();
    }

    void frame(float value){
        if(open==value)return;
        open=value;
        updateDrawing();
    }

    void interactive(boolean enabled){
        if(controlsInteractive==enabled)return;
        controlsInteractive=enabled;
        setControlInteractive(back,enabled);
        setControlInteractive(title,enabled);
        setControlInteractive(more,enabled);
    }

    private static void setControlInteractive(View control,boolean enabled){
        control.setImportantForAccessibility(enabled?View.IMPORTANT_FOR_ACCESSIBILITY_AUTO:
            View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        control.setClickable(enabled);
        control.setFocusable(enabled);
    }

    @Override protected void onMeasure(int w,int h){
        int lane=MeasureSpec.getSize(w);
        int height=MeasureSpec.getSize(h);
        setMeasuredDimension(lane,height);
        int full=Math.min(expanded,lane);
        int capsule=Math.min(compact,lane);
        back.measure(exact(button),exact(height));
        more.measure(exact(button),exact(height));
        title.measure(exact(Math.max(0,full-capsule-2*button)),exact(height));
        counter.measure(exact(capsule),exact(height));
    }

    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        Trace.beginSection("INKORA title layout");
        try{
            for(int i=0;i<getChildCount();i++){
                View child=getChildAt(i);
                child.layout(0,0,child.getMeasuredWidth(),getHeight());
            }
            updateDrawing();
        }finally{Trace.endSection();}
    }

    private static int exact(int size){
        return MeasureSpec.makeMeasureSpec(size,MeasureSpec.EXACTLY);
    }

    private void updateDrawing(){
        int lane=getWidth();
        int capsule=counter.getWidth();
        if(capsule<=0||lane<capsule)return;
        int full=Math.min(expanded,lane);
        rtl=getLayoutDirection()==View.LAYOUT_DIRECTION_RTL;
        left=HeaderBubbleMotion.left(lane,capsule,open);
        width=HeaderBubbleMotion.width(full,capsule,open);
        radius=HeaderBubbleMotion.radius(expandedRadius,compactRadius,open);

        float center=HeaderBubbleMotion.counterX(width,capsule,button,rtl,open);
        counter.setTranslationX(left+center-capsule*.5f);
        float reveal=Math.max(0,Math.min(1,1-open/.43f));
        counter.setAlpha(open==1f?1f:reveal);
        boolean pageAction=open==1f||open<.15f;
        counter.setImportantForAccessibility(pageAction?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        back.setTranslationX(left+(rtl?width-button:0));
        more.setTranslationX(left+(rtl?0:width-button));
        float buttons=HeaderBubbleMotion.buttonAlpha(open,width,center,capsule,button);
        back.setAlpha(buttons);
        more.setAlpha(buttons);

        titleRoom=HeaderBubbleMotion.titleRoom(width,center,capsule,button,rtl);
        title.setTranslationX(left+(rtl?width-button-title.getWidth():button));
        title.setAlpha(HeaderBubbleMotion.controlsAlpha(open)*Math.min(1f,titleRoom/feather));
        invalidate();
    }

    @Override protected void dispatchDraw(Canvas canvas){
        if(width<=0)return;
        Trace.beginSection("INKORA title draw");
        try{
            float right=left+width;
            int height=getHeight();
            if(!glass.paint(canvas,left,0,right,height,radius)){
                canvas.drawRoundRect(left,0,right,height,radius,radius,fill);
                if(border.getColor()!=0){
                    canvas.drawRoundRect(left+.5f,.5f,right-.5f,height-.5f,radius-.5f,radius-.5f,border);
                }
            }

            long time=getDrawingTime();
            if(back.getAlpha()>0f){
                drawChild(canvas,back,time);
                drawChild(canvas,more,time);
            }
            if(title.getAlpha()>0f)drawTitle(canvas,time,height);
            if(counter.getAlpha()>0f)drawChild(canvas,counter,time);
        }finally{Trace.endSection();}
    }

    private void drawTitle(Canvas canvas,long time,int height){
        int titleWidth=title.getWidth();
        if(titleWidth<=0)return;
        float maskAmount=Math.max(0,Math.min(1f,(titleWidth-titleRoom)/feather));
        if(maskAmount==0f){
            drawChild(canvas,title,time);
            return;
        }
        // Feather only the moving edge of the name. The counter and toolbar never enter this layer.
        float start=title.getTranslationX();
        float end=start+titleWidth;
        float fadeWidth=Math.min(titleRoom,feather*maskAmount);
        float edge=rtl?end-titleRoom:start+titleRoom;
        float layerLeft=rtl?edge:start;
        float layerRight=rtl?end:edge;
        int save=canvas.save();
        canvas.clipRect(layerLeft,0,layerRight,height);
        drawChild(canvas,title,time);
        canvas.restoreToCount(save);
    }

    void closeGlass(){glass.close();}

    int[] bubbleBounds(){
        int x=Math.round(getX());
        int y=Math.round(getY());
        return new int[]{x+(int)Math.floor(left),y,x+(int)Math.ceil(left+width),y+getHeight()};
    }

    boolean containsOnScreen(float x,float y){
        if(!isShown())return false;
        int[] origin=new int[2];
        getLocationOnScreen(origin);
        return containsLocal(x-origin[0],y-origin[1]);
    }

    private boolean containsLocal(float x,float y){
        float height=getHeight();
        float right=left+width;
        if(x<left||x>=right||y<0||y>=height)return false;
        float r=Math.min(radius,Math.min(width,height)*.5f);
        float dx=x-Math.max(left+r,Math.min(right-r,x));
        float dy=y-Math.max(r,Math.min(height-r,y));
        return dx*dx+dy*dy<=r*r;
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event){
        return !controlsInteractive&&open>=.15f;
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event){
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN&&!containsLocal(event.getX(),event.getY())){
            return false;
        }
        return super.dispatchTouchEvent(event);
    }
}
