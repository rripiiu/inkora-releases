package com.inkora.app;

import com.inkora.ink.SmartShape;
import com.inkora.ink.SweepMath;
import java.util.*;

public final class CrossPageEditingTest {
    public static void main(String[] args){
        checkLine(0,960,1130);
        checkLine(1,85,-170);
        check(ContinuousStroke.firstTouched(0,4,1100,1094,1098,9)==0,"Brush overlap starts on first sheet");
        check(ContinuousStroke.lastTouched(0,4,1100,1094,1098,9)==1,"Radius reaches next sheet before center");
        check(ContinuousStroke.firstTouched(2,5,1100,800,-1240,10)==0,"Fast backward sweep covers intervening sheets");
        check(ContinuousStroke.lastTouched(2,5,1100,800,-1240,10)==2,"Sweep includes starting sheet");
        check(SweepMath.intersects(45,1060,56,1140,50,1097,50,1100,8),"Starting half of seam ink erased");
        check(SweepMath.intersects(45,-40,56,40,50,0,50,3,8),"Ending half erased with the same swept capsule");

        Notebook note=new Notebook("page-layout","Fixture");
        note.pages.add(new ArrayList<>());note.pages.add(new ArrayList<>());
        String page=note.pageId(0);
        Notebook.Stroke ink=new Notebook.Stroke(0xff000000,2);
        note.pages.get(0).add(ink);
        TextObject text=new TextObject("Arabic عربي",2,3,140,14,0xff000000,false,false,false,false);
        note.textPage(0).add(text);
        note.studyPage(0).add(StudyObject.bookmark());
        note.pagePaper.put(0,3);
        note.pageTemplates.put(page,4);
        PageArrangement.move(note,0,2);
        Notebook saved=note.snapshot();
        check(saved.pageId(2).equals(page)&&saved.pages.get(2).get(0)==ink,"Stable ink/page identity");
        check(saved.bookmarked(2)&&saved.textPage(2).get(0)==text,"Bookmark and text follow reorder");
        check(saved.pagePaper.get(2)==3&&saved.templateFor(2)==4,"Paper and template follow reorder");
        System.out.println("CrossPageEditingTest PASS: recognition/split in both directions, footprint and sweep geometry, stable page metadata");
    }
    private static void checkLine(int anchor,float y0,float y1){
        ArrayList<SmartShape.Point> points=new ArrayList<>();
        for(int i=0;i<30;i++)points.add(new SmartShape.Point(170+i*1.15+Math.sin(i)*1.1,y0+(y1-y0)*i/29));
        SmartShape.Result result=SmartShape.recognize(points,36,false);
        check(result!=null&&"line".equals(result.kind),"Full path recognized as line");
        Notebook.Stroke line=new Notebook.Stroke(0xff000000,2);line.shape=result.kind;
        for(SmartShape.Point point:result.points)line.points.add(new Notebook.Sample((float)point.x,(float)point.y,.7f));
        ArrayList<ContinuousStroke.Part> parts=ContinuousStroke.split(line,anchor,2,1100,false);
        check(parts.size()==2,"Final line splits across two pages");
        Notebook.Sample finish=parts.get(0).stroke.points.get(parts.get(0).stroke.points.size()-1);
        Notebook.Sample start=parts.get(1).stroke.points.get(0);
        check(Math.abs(finish.x-start.x)<.001&&Math.abs(finish.y-start.y)==1100,"Exact seam intersection");
        check("line".equals(parts.get(0).stroke.shape)&&"line".equals(parts.get(1).stroke.shape),"Recognition metadata");
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
}
