package com.inkora.app;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.util.function.IntConsumer;

final class HueWheel extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG); private float hue; private final IntConsumer listener;
    HueWheel(Context c,float hue,IntConsumer listener){super(c);this.hue=hue;this.listener=listener;setContentDescription("Hue wheel");}
    void setHue(float value){hue=value;invalidate();}
    protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.78f;paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(r*.37f);paint.setShader(new SweepGradient(x,y,new int[]{Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED},null));c.drawCircle(x,y,r,paint);paint.setShader(null);paint.setStyle(Paint.Style.FILL);double a=Math.toRadians(hue);paint.setColor(Color.WHITE);c.drawCircle(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,r*.12f,paint);paint.setColor(Color.BLACK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);c.drawCircle(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,r*.12f,paint);}
    public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN||e.getActionMasked()==MotionEvent.ACTION_MOVE){hue=(float)((Math.toDegrees(Math.atan2(e.getY()-getHeight()/2f,e.getX()-getWidth()/2f))+360)%360);listener.accept(Math.round(hue));invalidate();return true;}return true;}
}
