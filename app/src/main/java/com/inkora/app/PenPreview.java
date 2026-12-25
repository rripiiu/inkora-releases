package com.inkora.app;
import android.graphics.*;
import android.view.View;

/** The preview is rendered by the same versioned engine used on document pages. */
final class PenPreview extends View {
    final MainActivity a;int instrument;PenTarget target;final ProfessionalInk painter=new ProfessionalInk();
    PenPreview(MainActivity a,PenTarget target,int instrument){super(a);this.a=a;this.target=target;this.instrument=instrument;}
    void showPen(PenTarget next,int brush){target=next;instrument=brush;invalidate();}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        if(instrument==3)return;
        PenProfile pen=target.preview(instrument);
        int sample=pen.color;
        c.drawColor(Color.luminance(sample|0xff000000)<.22?0xfff2f2f3:0xff26272b);
        Notebook.Stroke s=new Notebook.Stroke(sample,Math.max(1,Math.min(a.dp(14),pen.width*a.getResources().getDisplayMetrics().density*.55f)));
        pen.stylePreview(s);
        for(int i=0;i<=40;i++){float f=i/40f,x=a.dp(7)+(getWidth()-a.dp(14))*f,y=getHeight()/2f+(float)Math.sin(f*Math.PI*3)*getHeight()*.20f;s.points.add(new Notebook.Sample(x,y,.14f+.86f*(float)Math.sin(f*Math.PI),i*8));}painter.draw(c,s,sample,true);}
    @Override protected void onDetachedFromWindow(){painter.clear();super.onDetachedFromWindow();}
}
