package com.inkora.app;

import com.inkora.ink.PageFlow;
import com.inkora.ink.Viewport;
import java.util.ArrayList;

public final class ContinuousStrokeTest {
    public static void main(String[] args) {
        verticalBatch();
        reverseAndHorizontal();
        multipleCrossings();
        System.out.println("ContinuousStrokeTest PASS: two axes, both directions, matching pressure and coordinates, exact seam, grouped edit, snapshot");
    }

    private static void verticalBatch() {
        Notebook book = new Notebook("seam-test", "Cross-sheet stroke");
        book.pages.add(new ArrayList<>());
        Notebook.Stroke original = path(sample(180,1050,.25f,100),sample(320,1150,.75f,300));
        original.brush=4;original.engine=3;
        original.smoothing=.73f;original.nibAngle=.9f;original.tilt=.7f;
        ArrayList<ContinuousStroke.Part> parts = ContinuousStroke.split(original,0,2,1100,false);
        check(parts.size()==2,"Part count");
        Notebook.Stroke first=parts.get(0).stroke,second=parts.get(1).stroke;
        seam(last(first),second.points.get(0),false,1100,250,.5f,200);
        check(first.phaseEnd==second.phaseStart&&first.phaseEnd==.5f,"Taper phase");
        check(first.brush==4&&second.brush==4&&first.engine==3&&second.engine==3&&
            first.size==original.size&&second.color==original.color&&second.smoothing==original.smoothing&&
            second.nibAngle==original.nibAngle&&second.tilt==original.tilt,"Brush attributes");
        Notebook.Stroke unrelated=path(sample(12,12,.5f,5));
        book.pages.get(1).add(unrelated);
        Notebook before=book.snapshot();
        ArrayList<ContinuousStroke.Edit> batch=ContinuousStroke.append(book,parts);
        check(book.pages.get(0).size()==1&&book.pages.get(1).size()==2,"Commit all sheets");
        check(before.pages.get(0).isEmpty()&&before.pages.get(1).size()==1,"Previous snapshot unchanged");
        Notebook persisted=book.snapshotPage(book.pages.get(0),true);
        ContinuousStroke.apply(book,batch,true);
        check(book.pages.get(0).isEmpty()&&book.pages.get(1).size()==1&&book.pages.get(1).get(0)==unrelated,"One batch undo");
        ContinuousStroke.apply(book,batch,false);
        ContinuousStroke.apply(book,batch,false);
        check(book.pages.get(0).get(0)==first&&book.pages.get(1).get(1)==second&&book.pages.get(1).size()==2,"One batch redo");
        seam(last(persisted.pages.get(0).get(0)),persisted.pages.get(1).get(1).points.get(0),
            false,1100,250,.5f,200);
        Viewport viewport=Viewport.restore(new Viewport.State(2.3,32,-900,0,0,0));
        double edge=viewport.toScreen(250,1100).y();
        check(viewport.rebasePage(1,2,1100),"Rebase");
        check(Math.abs(viewport.toScreen(250,0).y()-edge)<0.001,"Same seam at zoom");
        check(PageFlow.pageAt(1100,0,2,1100,0)==1&&PageFlow.pageAt(1099.999,0,2,1100,0)==0,"No hit-testing gap");
    }

    private static void reverseAndHorizontal() {
        Notebook.Stroke reverse=path(sample(320,50,.75f,100),sample(180,-50,.25f,300));
        ArrayList<ContinuousStroke.Part> parts=ContinuousStroke.split(reverse,1,2,1100,false);
        check(parts.get(0).page==1&&parts.get(1).page==0,"Reverse sheet order");
        seam(parts.get(1).stroke.points.get(0),last(parts.get(0).stroke),false,1100,250,.5f,200);
        Notebook.Stroke horizontal=path(sample(750,180,.25f,100),sample(850,320,.75f,300));
        parts=ContinuousStroke.split(horizontal,0,2,800,true);
        seam(last(parts.get(0).stroke),parts.get(1).stroke.points.get(0),true,800,250,.5f,200);
    }

    private static void multipleCrossings() {
        Notebook.Stroke longStroke=path(sample(10,100,.2f,1),sample(25,2300,.7f,500),
            sample(50,2200,.7f,530),sample(50,1900,.7f,570));
        ArrayList<ContinuousStroke.Part> parts=ContinuousStroke.split(longStroke,0,3,1100,false);
        check(parts.size()==4,"Multiple skipped / revisited sheets");
        for(ContinuousStroke.Part part:parts){
            check(part.stroke.points.size()>1,"No isolated seam dot");
            for(Notebook.Sample sample:part.stroke.points)check(sample.y>=0&&sample.y<=1100,"Sheet-local bounds");
        }
        parts=ContinuousStroke.split(path(sample(15,1050,.5f,0),sample(20,1100,.5f,50),
            sample(22,1080,.5f,70)),0,2,1100,false);
        check(parts.size()==1&&parts.get(0).page==0,"Touch and reverse on the seam");
    }

    private static Notebook.Stroke path(Notebook.Sample... points){
        Notebook.Stroke stroke=new Notebook.Stroke(0xff124cdd,5);
        java.util.Collections.addAll(stroke.points,points);
        return stroke;
    }

    private static Notebook.Sample sample(float x,float y,float p,long time){return new Notebook.Sample(x,y,p,time);}
    private static Notebook.Sample last(Notebook.Stroke stroke){return stroke.points.get(stroke.points.size()-1);}
    private static void seam(Notebook.Sample first,Notebook.Sample second,boolean horizontal,
                             float extent,float cross,float pressure,long time){
        check((horizontal?first.x:first.y)==extent&&(horizontal?second.x:second.y)==0,"Both taps meet the boundary");
        check((horizontal?first.y:first.x)==cross&&(horizontal?second.y:second.x)==cross,"Matched seam coordinate");
        check(first.pressure==pressure&&second.pressure==pressure&&first.time==time&&second.time==time,"Interpolated pressure and time");
    }

    private static void check(boolean result,String message){if(!result)throw new AssertionError(message);}
}
