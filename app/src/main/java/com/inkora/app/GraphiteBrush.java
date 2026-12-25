package com.inkora.app;

import android.graphics.*;
import com.inkora.ink.StrokeMath;

/** Version 2 pencil only. A shared immutable alpha grain, applied in document space. */
final class GraphiteBrush {
    private static final Bitmap GRAIN=grain();
    private static Bitmap grain(){
        int side=64;int[] pixels=new int[side*side];int seed=0x194b;
        for(int i=0;i<pixels.length;i++){seed=seed*1664525+1013904223;int v=(seed>>>24)&255;int alpha=v<44?0:v<105?50:v<170?125:v<225?190:245;pixels[i]=(alpha<<24)|0xffffff;}
        return Bitmap.createBitmap(pixels,side,side,Bitmap.Config.ARGB_8888);
    }
    private static final class State {
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        int color;boolean initialized;
        State(){BitmapShader shader=new BitmapShader(GRAIN,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);Matrix m=new Matrix();m.setScale(.65f,.65f);shader.setLocalMatrix(m);paint.setShader(shader);paint.setFilterBitmap(false);}
    }
    private static final ThreadLocal<State> STATE=ThreadLocal.withInitial(State::new);
    static void draw(Canvas c,Notebook.Stroke s,Path body,Path edge,int color){
        State st=STATE.get();Paint p=st.paint;int rgb=color|0xff000000;if(!st.initialized||st.color!=rgb){p.setColorFilter(new PorterDuffColorFilter(rgb,PorterDuff.Mode.SRC_IN));st.color=rgb;st.initialized=true;}
        float pressure=.65f;if(s.pressureEnabled&&!s.points.isEmpty()){float sum=0;for(int i=0;i<s.points.size();i++)sum+=StrokeMath.pressure(s.points.get(i).pressure,s.sensitivity);pressure=sum/s.points.size();}
        int alpha=Color.alpha(color);p.setAlpha(Math.round(alpha*(.26f+.71f*pressure)));c.drawPath(body,p);p.setAlpha(Math.round(alpha*(.12f+.25f*pressure)));if(edge!=null)c.drawPath(edge,p);
    }
}
