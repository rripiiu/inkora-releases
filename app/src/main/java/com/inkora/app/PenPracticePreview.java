package com.inkora.app;

import android.graphics.Canvas;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;

/** The pen settings sample uses the same Android tool classification as the canvas. */
final class PenPracticePreview extends View {
    private final MainActivity activity;
    private final PenTarget target;
    private final ProfessionalInk painter=new ProfessionalInk();
    private ArrayList<Notebook.Sample> samples=new ArrayList<>();
    private ArrayList<Notebook.Sample> previous;
    private int pointer=-1;

    PenPracticePreview(MainActivity activity,PenTarget target){
        super(activity);
        this.activity=activity;
        this.target=target;
    }

    @Override protected void onDraw(Canvas canvas){
        PenProfile pen=target.profile();
        Notebook.Stroke stroke=new Notebook.Stroke(pen.color,pen.width);
        pen.stylePreview(stroke);
        if(samples.isEmpty()){
            for(int i=0;i<=45;i++){
                float x=activity.dp(18)+(getWidth()-activity.dp(36))*i/45f;
                float y=getHeight()/2f+(float)Math.sin(i*.38)*activity.dp(12);
                stroke.points.add(new Notebook.Sample(x,y,.18f+.82f*i/45f));
            }
        }else stroke.points.addAll(samples);
        painter.draw(canvas,stroke,pen.color,true);
    }

    @Override protected void onDetachedFromWindow(){
        painter.clear();
        super.onDetachedFromWindow();
    }

    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getActionMasked();
        int changed=event.getActionIndex();
        if(action==MotionEvent.ACTION_DOWN){
            if(pointer>=0)finish(true);
            if(event.getToolType(changed)!=MotionEvent.TOOL_TYPE_STYLUS)return false;
            previous=samples;
            samples=new ArrayList<>();
            pointer=event.getPointerId(changed);
            getParent().requestDisallowInterceptTouchEvent(true);
            append(event,changed);
            return true;
        }
        if(pointer<0)return true;
        int index=event.findPointerIndex(pointer);
        if(action==MotionEvent.ACTION_CANCEL||index<0||
                event.getToolType(index)!=MotionEvent.TOOL_TYPE_STYLUS){
            finish(true);
        }else if(action==MotionEvent.ACTION_MOVE){
            for(int h=0;h<event.getHistorySize();h++){
                samples.add(new Notebook.Sample(event.getHistoricalX(index,h),event.getHistoricalY(index,h),
                    Math.max(.05f,event.getHistoricalPressure(index,h)),event.getHistoricalEventTime(h)));
            }
            append(event,index);
        }else if((action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP)&&index==changed){
            boolean canceled=Build.VERSION.SDK_INT>=33&&(event.getFlags()&MotionEvent.FLAG_CANCELED)!=0;
            if(!canceled)append(event,index);
            finish(canceled);
        }
        return true;
    }

    private void append(MotionEvent event,int index){
        samples.add(new Notebook.Sample(event.getX(index),event.getY(index),
            Math.max(.05f,event.getPressure(index)),event.getEventTime()));
        invalidate();
    }

    private void finish(boolean canceled){
        if(canceled)samples=previous;
        pointer=-1;
        previous=null;
        getParent().requestDisallowInterceptTouchEvent(false);
        invalidate();
    }
}
