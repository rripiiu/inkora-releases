package com.inkora.app;

import android.graphics.RectF;
import java.util.*;

/** Resolve a spacing edit from the mark and nearby handwriting before mutating the page. */
final class GestureLayout {
    enum Kind { SPACE, LINE, JOIN }

    static final class Ink {
        final RectF bounds;
        final long time;

        Ink(RectF bounds,long time){
            this.bounds=bounds;
            this.time=time;
        }
    }

    static final class Edit {
        final Kind kind;
        final List<Ink> group;
        final float dx,dy;

        Edit(Kind kind,List<Ink> group,float dx,float dy){
            this.kind=kind;
            this.group=group;
            this.dx=dx;
            this.dy=dy;
        }
    }

    static boolean apply(InkView ink,IntelligentTools tools,List<Notebook.Sample> path,RectF mark,
                         float unit,boolean held,float tolerance){
        boolean space=enabled(tools,"space"),line=enabled(tools,"line"),join=enabled(tools,"join");
        if(!space&&!line&&!join)return false;
        if(!GestureGeometry.vertical(path,mark,unit,tolerance)&&!GestureGeometry.bridge(path,mark,unit,tolerance))
            return false;
        ArrayList<Ink> boxes=new ArrayList<>();
        IdentityHashMap<Ink,Notebook.Stroke> originals=new IdentityHashMap<>();
        for(Notebook.Stroke stroke:ink.page()){
            if(stroke.points.isEmpty())continue;
            Ink entry=new Ink(ink.strokeBounds(stroke),stroke.recordedAt);
            boxes.add(entry);
            originals.put(entry,stroke);
        }
        Edit edit=plan(path,mark,boxes,unit,tolerance,ink.arabic,held,space,line,join);
        if(edit==null||!canMove(edit,boxes,ink.paperW,ink.paperH))return false;
        int page=ink.viewport.state().page();
        ArrayList<RectF> fixed=new ArrayList<>();
        for(TextObject text:ink.book.texts.getOrDefault(page,new ArrayList<>()))
            fixed.add(new RectF(text.x,text.y,text.x+text.width,text.y+text.layout(text.color).getHeight()));
        for(ImageObject image:ink.book.imagePage(page)){
            double angle=Math.toRadians(image.angle);
            float rx=(float)(Math.abs(Math.cos(angle))*image.w+Math.abs(Math.sin(angle))*image.h)/2;
            float ry=(float)(Math.abs(Math.sin(angle))*image.w+Math.abs(Math.cos(angle))*image.h)/2;
            fixed.add(new RectF(image.x-rx,image.y-ry,image.x+rx,image.y+ry));
        }
        for(Ink entry:edit.group){
            RectF destination=destination(entry,edit);
            for(RectF obstacle:fixed)if(overlaps(destination,obstacle))return false;
        }
        if(ink.continuousSelection)ink.clearSelection();
        ink.checkpoint();
        for(Ink entry:edit.group){
            Notebook.Stroke stroke=originals.get(entry);
            ink.page().set(ink.page().indexOf(stroke),ink.transform(stroke,stroke.color,stroke.size,0,0,1,0,edit.dx,edit.dy));
        }
        ink.finish();
        switch(edit.kind){
            case SPACE: ContinuousGestures.feedback(ink,tools,"Space inserted","تمت إضافة مسافة");break;
            case LINE: ContinuousGestures.feedback(ink,tools,"Line inserted","تمت إضافة سطر");break;
            case JOIN: ContinuousGestures.feedback(ink,tools,"Words joined","تم دمج المسافة");break;
        }
        return true;
    }

    static Edit plan(List<Notebook.Sample> path,RectF mark,List<Ink> ink,float u,float tolerance,
                     boolean rtl,boolean held,boolean space,boolean line,boolean join){
        boolean vertical=GestureGeometry.vertical(path,mark,u,tolerance);
        boolean bridge=join&&GestureGeometry.bridge(path,mark,u,tolerance);
        if(!vertical&&!bridge)return null;
        float x=mark.centerX(),y=mark.centerY();
        if(vertical)x=GestureGeometry.xAtY(path,y);
        Ink left=null,right=null,upper=null,lower=null;
        float touch=u*(2+2*tolerance);
        boolean crossesInk=false;
        for(Ink candidate:ink){
            RectF box=candidate.bounds;
            boolean alongside=bridge
                ?box.bottom<=mark.top+touch&&box.bottom>=mark.top-30*u
                :box.top<=y+touch&&box.bottom>=y-touch;
            if(alongside){
                float pathX=vertical?GestureGeometry.xAtY(path,box.centerY()):x;
                if(box.right<=pathX+touch&&box.centerX()<x&&x-box.right<115*u){
                    if(left==null||box.right>left.bounds.right)left=candidate;
                }else if(box.left>=pathX-touch&&box.centerX()>x&&box.left-x<115*u){
                    if(right==null||box.left<right.bounds.left)right=candidate;
                }else if(vertical&&box.left<x&&x<box.right)crossesInk=true;
            }
            if(vertical&&box.left<x+85*u&&box.right>x-85*u){
                if(box.bottom<=mark.top+touch&&box.bottom>=mark.top-39*u
                        &&(upper==null||box.bottom>upper.bounds.bottom))upper=candidate;
                if(box.top>=mark.bottom-touch&&box.top<=mark.bottom+44*u
                        &&(lower==null||box.top<lower.bounds.top))lower=candidate;
            }
        }
        if(left!=null&&right!=null&&sameLine(left.bounds,right.bounds,u)){
            RectF l=left.bounds,r=right.bounds;
            float gap=r.left-l.right;
            if(crossesInk||gap<5*u||gap>90*u)return null;
            if(bridge){
                float overhang=Math.min(l.right-mark.left,mark.right-r.left);
                if(overhang<2*u||mark.width()>gap+95*u||Math.abs(x-(l.right+r.left)*.5f)>gap*.45f+10*u)
                    return null;
                return sideways(Kind.JOIN,ink,left,right,u,rtl,Math.max(0,gap-5*u));
            }
            float middle=(l.right+r.left)*.5f;
            float rowHeight=Math.max(l.height(),r.height());
            boolean clearMark=Math.abs(x-middle)<=gap*.38f+touch&&mark.height()>=rowHeight*.82f;
            if(space&&Math.abs(x-middle)<=gap*.5f+touch&&(held||clearMark))
                return sideways(Kind.SPACE,ink,left,right,u,rtl,-24*u);
            return null;
        }
        if(!line||!vertical||crossesInk||left!=null||right!=null||upper==null||lower==null)return null;
        float gap=lower.bounds.top-upper.bounds.bottom;
        if(gap<mark.height()*.68f||gap>112*u||!held&&mark.height()<gap*.53f)return null;
        ArrayList<Ink> below=new ArrayList<>();
        for(Ink entry:ink){
            RectF box=entry.bounds;
            if(box.top>y)below.add(entry);
            else if(box.bottom>y+touch)return null;
        }
        return new Edit(Kind.LINE,below,0,36*u);
    }

    private static Edit sideways(Kind kind,List<Ink> ink,Ink left,Ink right,float u,boolean rtl,float distance){
        if(distance==0)return null;
        long lt=wordStart(ink,left,true,u),rt=wordStart(ink,right,false,u);
        boolean moveLeft=(lt>0&&rt>0&&lt!=rt)?rt<lt:rtl;
        RectF target=moveLeft?left.bounds:right.bounds;
        ArrayList<Ink> group=new ArrayList<>();
        for(Ink entry:ink){
            RectF box=entry.bounds;
            if(!sameLine(box,target,u))continue;
            if(moveLeft?box.right>left.bounds.right+u:box.left<right.bounds.left-u)continue;
            group.add(entry);
        }
        // Joining affects the adjacent word only. Keep dots and short gaps within that word.
        if(kind==Kind.JOIN){
            group.sort((a,b)->Float.compare(moveLeft?-a.bounds.right:a.bounds.left,moveLeft?-b.bounds.right:b.bounds.left));
            float edge=moveLeft?target.right:target.left;
            int i=0;
            for(;i<group.size();i++){
                RectF box=group.get(i).bounds;
                if((moveLeft?edge-box.right:box.left-edge)>8*u)break;
                edge=moveLeft?Math.min(edge,box.left):Math.max(edge,box.right);
            }
            group.subList(i,group.size()).clear();
        }
        return new Edit(kind,group,moveLeft?distance:-distance,0);
    }

    static boolean canMove(Edit edit,List<Ink> ink,float width,float height){
        if(edit.group.isEmpty()||edit.group.size()>400)return false;
        Set<Ink> moving=new HashSet<>(edit.group);
        for(Ink entry:edit.group){
            RectF next=destination(entry,edit);
            if(next.left<0||next.top<0||next.right>width||next.bottom>height)return false;
            for(Ink other:ink)if(!moving.contains(other)&&overlaps(next,other.bounds))return false;
        }
        return true;
    }

    private static long wordStart(List<Ink> ink,Ink anchor,boolean left,float u){
        long first=Long.MAX_VALUE;
        for(Ink entry:ink){
            RectF box=entry.bounds;
            float distance=left?anchor.bounds.right-box.right:box.left-anchor.bounds.left;
            if(entry.time>0&&distance>=-u&&distance<=34*u&&sameLine(box,anchor.bounds,u)
                &&Math.max(box.width(),box.height())>=7*u)first=Math.min(first,entry.time);
        }
        return first==Long.MAX_VALUE?0:first;
    }

    private static RectF destination(Ink ink,Edit edit){
        RectF b=ink.bounds;
        return new RectF(b.left+edit.dx,b.top+edit.dy,b.right+edit.dx,b.bottom+edit.dy);
    }

    private static boolean overlaps(RectF a,RectF b){
        return a.left<b.right&&b.left<a.right&&a.top<b.bottom&&b.top<a.bottom;
    }

    private static boolean sameLine(RectF a,RectF b,float u){
        return a.bottom>=b.top-6*u&&b.bottom>=a.top-6*u
            &&Math.abs(a.centerY()-b.centerY())<=Math.max(10*u,Math.max(a.height(),b.height())*.65f);
    }

    private static boolean enabled(IntelligentTools tools,String key){
        return ContinuousGestures.on(tools,key,false);
    }
}
