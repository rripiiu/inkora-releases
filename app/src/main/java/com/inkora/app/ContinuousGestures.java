package com.inkora.app;

import android.graphics.RectF;
import android.widget.Toast;
import com.inkora.ink.SmartShape;
import java.util.*;

/** Completed-stroke recognition. Unhandled strokes follow the ordinary commit path. */
final class ContinuousGestures {
    static boolean on(IntelligentTools t,String key,boolean fallback){return t.a.prefs.getBoolean("gesture."+key,fallback);}
    static boolean complete(InkView ink,IntelligentTools t){
        if(!t.enabled()||ink.eraser||ink.lassoMode||ink.brush==2||ink.brush==17||ink.forwardedInputScale>0||ink.imageEditor.current()!=null)return false;
        Notebook.Stroke s=ink.active;
        if(s==null||s.points.size()<2||s.points.size()>1200)return false;
        float unit=ink.dp(1)/(float)ink.viewport.state().scale();
        RectF rawBounds=bounds(s.points);
        if(rawBounds.width()<10*unit&&rawBounds.height()<10*unit)return false;
        int sensitivity=t.a.prefs.getInt("gesture.sensitivity",50);
        if(on(t,"erase",true)&&GestureGeometry.scribble(s.points,unit,sensitivity)
                &&eraseScratch(ink,t,s,new RectF(ink.strokeBounds(s)),unit))return true;
        // Use evenly spaced analysis points; ordinary ink keeps the original samples and pressure.
        if(ink.page().size()>6000)return false;
        float tolerance=Math.max(0,Math.min(100,sensitivity))/100f;
        List<Notebook.Sample> path=GestureGeometry.analysisPath(s.points,unit);
        if(path.size()<3)return false;
        RectF b=bounds(path);
        boolean held=GestureGeometry.held(s.points,ink.sampleTime,unit,tolerance);
        if(!ink.book.infinite&&ink.book.pdf.isEmpty()&&GestureLayout.apply(ink,t,path,b,unit,held,tolerance))return true;

        RectF selection=ink.continuousSelection?ink.selectionBounds():null;
        if(held&&selection!=null&&nearSelection(b,selection,unit)){
            if(on(t,"duplicate",false)&&GestureGeometry.crossMark(path,b,unit)){
                ink.editSelection(1);feedback(ink,t,"Duplicated","تم النسخ");return true;
            }
            if(on(t,"flash",false)&&GestureGeometry.flashMark(path,b,unit)){
                if(ink.practiceGesture){feedback(ink,t,"Flashcard gesture recognized","تعرّف على إيماءة بطاقة المراجعة");return true;}
                if(t.a.ink!=ink)return false;
                new StudyHub(t.a).edit(-1,ink.book.id,ink.viewport.state().page());return true;
            }
        }
        float w=b.width()/unit,h=b.height()/unit;
        if(held&&on(t,"bookmark",false)&&!ink.book.infinite&&w>=16&&h>=16&&w<72&&h<72
                &&b.left>=0&&(b.right<65*unit||b.left>ink.paperW-65*unit)&&GestureGeometry.star(path,unit)){
            int page=ink.viewport.state().page();
            if(!ink.book.bookmarked(page)){
                ink.checkpoint();ink.book.studyPage(page).add(StudyObject.bookmark());ink.finish();
                feedback(ink,t,"Page bookmarked","تمت إضافة إشارة مرجعية");
            }else feedback(ink,t,"Already bookmarked","الصفحة تحمل إشارة مرجعية");
            return true;
        }

        boolean loop=GestureGeometry.loop(path,b,unit,tolerance,held);
        boolean underline=held&&GestureGeometry.underline(path,b,unit,tolerance);
        boolean bracket=held&&on(t,"bracket",false)&&h>=29&&w>=5&&w<h*.64f;
        SmartShape.Result arrowShape=arrowShape(t,path,b,unit,held);
        if(!loop&&!underline&&!bracket&&arrowShape==null)return false;
        ArrayList<Notebook.Stroke> inside=new ArrayList<>();
        long enclosureWork=0;
        boolean inkAbove=false,inkBelow=false,overInk=false,leftInk=false,rightInk=false;
        for(Notebook.Stroke other:ink.page()){
            if(other.points.isEmpty())continue;
            RectF r=ink.strokeBounds(other);
            if(loop&&b.contains(r)){
                enclosureWork+=(long)path.size()*other.points.size();
                if(enclosureWork>250000)return false;
                if(GestureGeometry.encloses(path,other.points))inside.add(other);
            }
            if(RectF.intersects(b,r))overInk=true;
            float overlap=Math.min(r.right,b.right)-Math.max(r.left,b.left);
            if(underline&&overlap>Math.min(r.width()*.55f,b.width()*.16f)){
                if(r.bottom<=b.top&&b.top-r.bottom<26*unit)inkAbove=true;
                if(r.top>=b.bottom&&r.top-b.bottom<19*unit)inkBelow=true;
            }
            if(bracket&&Math.min(r.bottom,b.bottom)-Math.max(r.top,b.top)>2*unit){
                leftInk|=r.right<=b.left&&b.left-r.right<40*unit;
                rightInk|=r.left>=b.right&&r.left-b.right<40*unit;
            }
        }
        if(!inside.isEmpty()){
            if(held&&on(t,"highlight",false)&&GestureGeometry.frame(path,b,unit)){
                Notebook.Stroke mark=new Notebook.Stroke((s.color&0xffffff)|0x55000000,b.height());
                mark.brush=2;mark.engine=1;mark.behind=true;
                mark.points.add(new Notebook.Sample(b.left,b.centerY(),1));
                mark.points.add(new Notebook.Sample(b.right,b.centerY(),1));
                t.stamp(ink,mark);store(ink,mark);return true;
            }
            // A loose loop or one enclosing only one stroke needs a deliberate finish.
            if(on(t,"closed",true)&&(held||inside.size()>=2)){
                ink.clearSelection();ink.selectionPage=ink.page();ink.selection.addAll(inside);
                ink.continuousSelection=true;
                if(!ink.practiceGesture)t.a.showSelectionBar(ink);
                feedback(ink,t,"Selected","تم التحديد");return true;
            }
        }

        Notebook.Sample first=path.get(0),last=path.get(path.size()-1);
        if(underline&&!overInk&&!inkBelow){
            if(on(t,"double",false)&&ink.lastGestureUnderline!=null&&ink.page().contains(ink.lastGestureUnderline)
                    &&android.os.SystemClock.uptimeMillis()-ink.lastUnderlineTime<3200){
                RectF previous=ink.strokeBounds(ink.lastGestureUnderline);
                float delta=b.centerY()-previous.centerY();
                if(delta>=4*unit&&delta<=19*unit&&Math.abs(b.left-previous.left)<12*unit&&Math.abs(b.right-previous.right)<12*unit){
                    Notebook.Stroke second=s.emptyCopy();
                    second.points.add(new Notebook.Sample(previous.left,b.centerY(),1));
                    second.points.add(new Notebook.Sample(previous.right,b.centerY(),1));
                    store(ink,second);ink.lastGestureUnderline=null;return true;
                }
            }
            if(inkAbove&&(on(t,"underline",true)||on(t,"double",false))){
                Notebook.Stroke mark=s.emptyCopy();
                mark.points.add(new Notebook.Sample(first.x,b.centerY(),first.pressure));
                mark.points.add(new Notebook.Sample(last.x,b.centerY(),last.pressure));
                store(ink,mark);ink.lastGestureUnderline=mark;ink.lastUnderlineTime=android.os.SystemClock.uptimeMillis();
                return true;
            }
        }
        if(bracket&&!overInk&&Math.abs(first.y-last.y)>b.height()*.75f){
            boolean opensRight=first.x>b.left+b.width()*.56f&&last.x>b.left+b.width()*.56f&&rightInk;
            boolean opensLeft=first.x<b.right-b.width()*.56f&&last.x<b.right-b.width()*.56f&&leftInk;
            if(opensRight||opensLeft){
                float edge=opensRight?b.left:b.right,tip=opensRight?b.right:b.left;
                Notebook.Stroke mark=s.emptyCopy();
                for(float[] point:new float[][]{{tip,b.top},{edge,b.top},{edge,b.bottom},{tip,b.bottom}})
                    mark.points.add(new Notebook.Sample(point[0],point[1],first.pressure));
                store(ink,mark);return true;
            }
        }
        return arrowShape!=null&&!overInk&&inside.isEmpty()&&arrow(ink,t,s,arrowShape,unit,held);
    }

    private static boolean nearSelection(RectF mark,RectF selection,float unit){
        if(RectF.intersects(mark,selection)||mark.width()<10*unit||mark.height()<12*unit
                ||mark.width()>54*unit||mark.height()>54*unit)return false;
        RectF nearby=new RectF(selection);
        nearby.inset(-56*unit,-56*unit);
        return nearby.contains(mark);
    }

    private static SmartShape.Result arrowShape(IntelligentTools t,List<Notebook.Sample> path,RectF b,
                                                float unit,boolean held){
        if(b.width()<24*unit||b.height()<6*unit||!on(t,"arrow",true)&&
                !(held&&(on(t,"undo",false)||on(t,"redo",false))))return null;
        if(GestureGeometry.distance(path.get(0),path.get(path.size()-1))<b.width()*.42f)return null;
        ArrayList<SmartShape.Point> points=new ArrayList<>();
        for(Notebook.Sample q:path)points.add(new SmartShape.Point(q.x,q.y));
        SmartShape.Result shape=SmartShape.recognize(points,24*unit,false);
        return shape!=null&&("arrow".equals(shape.kind)||"curved arrow".equals(shape.kind))?shape:null;
    }

    private static boolean arrow(InkView ink,IntelligentTools t,Notebook.Stroke s,SmartShape.Result shape,
                                 float unit,boolean held){
        boolean curved="curved arrow".equals(shape.kind);
        if(curved){
            SmartShape.Point tail=shape.points.get(0),tip=shape.points.get(shape.points.size()-2);
            double dx=tip.x-tail.x;
            if(held&&Math.abs(dx)>unit*28&&on(t,dx<0?"undo":"redo",false)){
                if(dx<0?ink.undoHistory.has(ink.key()):ink.redoHistory.has(ink.key())){
                    if(dx<0)ink.undo();else ink.redo();
                    feedback(ink,t,dx<0?"Undo":"Redo",dx<0?"تراجع":"إعادة");return true;
                }
                return false;
            }
        }
        if(!on(t,"arrow",true))return false;
        Notebook.Stroke mark=s.emptyCopy();
        mark.rawPoints.addAll(s.points);mark.shape=shape.kind;
        for(SmartShape.Point q:shape.points)mark.points.add(new Notebook.Sample((float)q.x,(float)q.y,s.points.get(0).pressure));
        store(ink,mark);return true;
    }

    private static RectF bounds(List<Notebook.Sample> points){
        Notebook.Sample first=points.get(0);
        RectF b=new RectF(first.x,first.y,first.x,first.y);
        for(Notebook.Sample q:points){
            b.left=Math.min(b.left,q.x);b.top=Math.min(b.top,q.y);
            b.right=Math.max(b.right,q.x);b.bottom=Math.max(b.bottom,q.y);
        }
        return b;
    }

    private static void store(InkView ink,Notebook.Stroke mark){
        mark.recordedAt=System.currentTimeMillis();
        ink.checkpoint();ink.page().add(mark);ink.finish();
    }
    static int eraseMode(IntelligentTools t){return SmartWordErase.mode(t.a.prefs.getInt("gesture.eraseMode",0));}
    static boolean eraseScratch(InkView ink,IntelligentTools t,Notebook.Stroke scribble,RectF bounds,float u){
        ArrayList<Notebook.Stroke> page=ink.page();int mode=eraseMode(t);RectF search=new RectF(bounds);search.inset(-u*4,-u*4);
        RectF local=new RectF(search);if(mode==SmartWordErase.WORD)local.inset(-180*u,-65*u);
        Collection<Notebook.Stroke> nearby;
        if(ink.book.infinite){ink.infiniteBoard.update(ink);nearby=ink.infiniteBoard.grid.query(local.left,local.top,local.right,local.bottom);}
        else{EraseIndex index=new EraseIndex(ink,page);ArrayList<Notebook.Stroke> list=new ArrayList<>();for(int slot:index.slots(local))list.add(page.get(slot));nearby=list;}
        ArrayList<Notebook.Stroke> candidates=new ArrayList<>(),direct=new ArrayList<>();long work=0;
        for(Notebook.Stroke other:nearby){if(other.points.isEmpty()||!RectF.intersects(local,ink.strokeBounds(other)))continue;if(mode==SmartWordErase.WORD&&other.brush==2)continue;candidates.add(other);if(!RectF.intersects(search,ink.strokeBounds(other)))continue;work+=(long)other.points.size()*scribble.points.size();if(work>350000)return false;if(GestureGeometry.intersects(scribble.points,other.points,Math.max(u*1.5f,other.size*.45f)))direct.add(other);}
        if(direct.isEmpty())return false;
        Set<Notebook.Stroke> targets=SmartWordErase.targets(candidates,direct,u,mode);
        Runnable erase=()->{if(ink.page()!=page||!page.containsAll(targets))return;ink.checkpoint();if(mode!=SmartWordErase.PARTIAL)page.removeAll(targets);else for(Notebook.Stroke old:targets){Notebook.Stroke copy=ink.transform(old,old.color,old.size,0,0,1,0,0,0);for(int i=1;i<scribble.points.size();i++){Notebook.Sample x=scribble.points.get(i-1),y=scribble.points.get(i);copy.eraseMarks.add(new Notebook.EraseMark(x.x,x.y,y.x,y.y,3*u));}page.set(page.indexOf(old),copy);}ink.clearSelection();ink.finish();eraseFeedback(ink,t,page);};
        if(on(t,"confirm",false))t.a.dialog().setTitle(t.t("Erase selected ink?","مسح الحبر المحدد؟")).setNegativeButton(t.t("Cancel","إلغاء"),null).setPositiveButton(t.t("Erase","مسح"),(d,v)->erase.run()).show();else erase.run();return true;
    }
    static void feedback(InkView ink,IntelligentTools t,String en,String ar){if(on(t,"haptic",false))ink.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);if(ink.practiceGesture)Toast.makeText(t.a,t.t(en,ar),Toast.LENGTH_SHORT).show();else FluidFeedback.show(t.a,t.t(en,ar));}
    static void eraseFeedback(InkView ink,IntelligentTools t,ArrayList<Notebook.Stroke> page){
        if(ink.practiceGesture||t.a.ink!=ink){feedback(ink,t,"Erased · Undo","تم المسح · تراجع");return;}
        ink.dismissGestureUndo();if(on(t,"haptic",false))ink.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
        MainActivity a=t.a;FluidFeedback.dismiss(a);android.widget.TextView banner=FluidFeedback.capsule(a,t.t("Erased · Undo","تم المسح · تراجع"),()->{ink.dismissGestureUndo();if(a.ink==ink&&ink.page()==page)ink.undo();});
        android.widget.FrameLayout.LayoutParams layout=new android.widget.FrameLayout.LayoutParams(-2,a.dp(48),android.view.Gravity.BOTTOM|android.view.Gravity.CENTER_HORIZONTAL);layout.bottomMargin=a.dp(50);a.surface.addView(banner,layout);ink.gestureUndo=banner;ink.postDelayed(()->{if(ink.gestureUndo==banner)ink.dismissGestureUndo();},3000);
    }
}
