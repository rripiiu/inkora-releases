package com.inkora.app;

import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import android.widget.FrameLayout;

/** Per-pane gesture recognizer. The loupe is an overlay, never part of the sampled canvas. */
final class CanvasEyedropper {
    final MainActivity a;final InkView ink;final Bitmap patch=Bitmap.createBitmap(17,17,Bitmap.Config.ARGB_8888);final Canvas sampleCanvas=new Canvas(patch);
    final Loupe loupe;PenTarget penTarget;int pointer=-1,pin=-1,selected;float x,y,downX,downY;boolean sampling,pending,valid;long last;final Runnable hold;
    CanvasEyedropper(MainActivity a,InkView ink){this.a=a;this.ink=ink;loupe=new Loupe();hold=()->{if(pending&&a.ink==ink&&ink.isAttachedToWindow()&&eligible()&&(ink.active==null||ink.active.points.size()<=2)){pending=false;start(a.penTarget(),-1);read(true);}};}
    boolean eligible(){return !ink.pdfLoading&&!ink.eraser&&!ink.lassoMode&&ink.imageEditor.current()==null&&!ink.imageEditor.selecting&&ink.imageEditor.annotation==null&&ink.hit(x,y)>=0;}
    void start(PenTarget target,int slot){penTarget=target;pending=false;ink.removeCallbacks(hold);pin=slot;ink.imageEditor.cancelLong();ink.rollback();ink.scrollGesture=false;ink.navigating=false;ink.invalidate();sampling=true;valid=false;last=0;int size=a.dp(112);a.surface.addView(loupe,new FrameLayout.LayoutParams(size,size));loupe.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
    boolean touch(MotionEvent e){int action=e.getActionMasked(),i=e.getActionIndex();
        if(action==MotionEvent.ACTION_DOWN){cancel();pointer=e.getPointerId(i);x=downX=e.getX(i);y=downY=e.getY(i);if(a.colorSampleArmed&&a.ink==ink){a.colorSampleArmed=false;if(eligible()){start(a.colorSampleTarget,a.colorSamplePin);a.colorSampleTarget=null;read(true);return true;}a.colorSampleArmed=true;return true;}if(a.prefs.getBoolean("colorStudio.holdSample",true)&&e.getToolType(i)==MotionEvent.TOOL_TYPE_FINGER&&eligible()){pending=true;ink.postDelayed(hold,420);}return false;}
        if(action==MotionEvent.ACTION_POINTER_DOWN||action==MotionEvent.ACTION_CANCEL){boolean used=sampling;cancel();return used;}
        int k=e.findPointerIndex(pointer);if(k>=0){x=e.getX(k);y=e.getY(k);}
        if(action==MotionEvent.ACTION_MOVE){if(sampling){read(false);return true;}if(pending&&Math.hypot(x-downX,y-downY)>a.dp(5)){pending=false;ink.removeCallbacks(hold);}return false;}
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP&&e.getPointerId(i)==pointer){if(sampling){read(true);boolean apply=valid;int c=selected,slot=pin;PenTarget target=penTarget;Integer original=apply?originalInk():null;cancel();if(apply&&a.ink==ink){a.applyStudioColor(target,(c&0xffffff)|(target.profile().color&0xff000000),slot);ink.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);a.offerSampleSave(target,c,original);}return true;}cancel();}return false;
    }
    void read(boolean force){long now=SystemClock.uptimeMillis();if(!force&&now-last<45)return;last=now;if(ink.hit(x,y)<0){valid=false;return;}patch.eraseColor(Color.TRANSPARENT);sampleCanvas.save();sampleCanvas.translate(8-Math.round(x),8-Math.round(y));ink.samplingColor=true;try{ink.draw(sampleCanvas);selected=patch.getPixel(8,8);valid=true;}catch(RuntimeException e){valid=false;return;}finally{ink.samplingColor=false;sampleCanvas.restore();}
        int[] pos=new int[2],surface=new int[2];ink.getLocationOnScreen(pos);a.surface.getLocationOnScreen(surface);float cx=pos[0]-surface[0]+x,cy=pos[1]-surface[1]+y;int size=a.dp(112);loupe.setX(Math.max(0,Math.min(a.surface.getWidth()-size,cx-size/2f)));loupe.setY(Math.max(0,Math.min(a.surface.getHeight()-size,cy-size-a.dp(24))));loupe.invalidate();}
    void cancel(){penTarget=null;pending=false;ink.removeCallbacks(hold);pointer=-1;sampling=false;valid=false;if(loupe.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)loupe.getParent()).removeView(loupe);}
    /** Geometric candidate only, distinct from visible composite; no inverse blending. */
    Integer originalInk(){int page=ink.hit(x,y);if(page<0)return null;com.inkora.ink.Viewport.Point point=ink.viewport.toDocument(x,y);double px=point.x(),py=point.y();if(ink.flow()){double shift=ink.pdfStrip!=null?ink.pdfStrip.offset(page,ink.horizontalFlow)-ink.pdfStrip.offset(ink.viewport.state().page(),ink.horizontalFlow):(page-ink.viewport.state().page())*ink.stride();if(ink.horizontalFlow)px-=shift;else py-=shift;}java.util.ArrayList<Notebook.Stroke> strokes=ink.book.pages.get(page);for(int layer=1;layer>=0;layer--)for(int i=strokes.size()-1;i>=0;i--){Notebook.Stroke s=strokes.get(i);if((HighlighterLayer.marker(s)?layer!=0:s.behind!=(layer==0))||s.points.isEmpty()||!ink.strokeBounds(s).contains((float)px,(float)py))continue;boolean erased=false;for(Notebook.EraseMark mask:s.eraseMarks)if(com.inkora.ink.SelectionMath.distance(px,py,mask.ax,mask.ay,mask.bx,mask.by)<=mask.radius){erased=true;break;}if(erased)continue;for(int j=0;j<s.points.size();j++){Notebook.Sample q=s.points.get(j),p=s.points.get(Math.max(0,j-1));if(com.inkora.ink.SelectionMath.distance(px,py,p.x,p.y,q.x,q.y)<=s.size*.5)return s.color;}}return null;}
    void close(){cancel();patch.recycle();}
    final class Loupe extends View {final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final Path circle=new Path();Loupe(){super(a);setClickable(false);}
        protected void onDraw(Canvas c){float cx=getWidth()/2f,cy=getHeight()/2f,r=Math.min(cx,cy)-a.dp(5);circle.reset();circle.addCircle(cx,cy,r,Path.Direction.CW);c.save();c.clipPath(circle);p.setFilterBitmap(false);c.drawBitmap(patch,null,new RectF(cx-r,cy-r,cx+r,cy+r),p);p.setColor(selected);c.drawRect(cx-r,cy+r*.52f,cx+r,cy+r,p);c.restore();p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(a.dp(4));p.setColor(0xfff3f0e9);c.drawCircle(cx,cy,r,p);p.setStrokeWidth(a.dp(1));p.setColor(0xff111318);c.drawRect(cx-a.dp(4),cy-a.dp(4),cx+a.dp(4),cy+a.dp(4),p);p.setStyle(Paint.Style.FILL);}
    }
}
