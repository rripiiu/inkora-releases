package com.inkora.app;

import com.inkora.ink.Viewport;
import java.util.*;

public final class CreativeStudyToolsTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    public static void main(String[] args){
        Notebook n=new Notebook("creative-test","Study");n.pages.add(new ArrayList<>());n.pages.add(new ArrayList<>());
        String first=n.pageId(0),second=n.pageId(1),third=n.pageId(2);check(!first.equals(second)&&!second.equals(third),"page identity");
        StudyObject o=new StudyObject("t","tape",3,4,20,10,0xffaabbcc,1,false,"","","","","",0,0,0,0);n.studyPage(1).add(o);
        Collections.swap(n.pages,0,1);check(n.pageIndex(second)==0&&n.studyPage(0).get(0)==o,"page move keeps tape");
        Notebook snap=n.snapshot();check(snap.pageIndex(second)==0&&snap.studyPage(0).get(0)==o,"snapshot identity");n.studyPage(0).set(0,o.reveal(true));check(!snap.studyPage(0).get(0).revealed,"immutable snapshot");n.pages.remove(0);n.pruneStudy();check(n.pageIndex(second)==-1&&!n.studyObjects.containsKey(second),"deleted page unavailable");
        Notebook.Stroke timed=new Notebook.Stroke(0xff123456,3);timed.recordedAt=1000;for(int i=0;i<10;i++)timed.points.add(new Notebook.Sample(i,i,.5f,100+i*10));Notebook.Stroke legacy=new Notebook.Stroke(0xff000000,2);legacy.points.add(new Notebook.Sample(2,3,1));ReplayTimeline timeline=new ReplayTimeline(Arrays.asList(timed,legacy));check(timeline.approximate,"legacy label");check(timeline.at(timed,0).points.size()==1,"initial replay");check(timeline.at(timed,45).points.size()==5,"partial timing");check(timeline.at(timed,90)==timed&&timeline.at(legacy,0)==null,"timeline order");check(timed.points.size()==10,"non-destructive");
        int cases=0;for(double scale:new double[]{.25,1,2,8})for(double angle:new double[]{0,Math.PI/2,Math.PI,Math.PI/4})for(float mag:new float[]{1.5f,2.5f,4f})for(int x=0;x<10;x++)for(int y=0;y<10;y++){Viewport v=Viewport.restore(new Viewport.State(scale,37,-81,angle,0,0));float zs=(float)scale*mag,left=75,top=132;float[] m=CreativeGeometry.zoomMatrix(v,left,top,zs);float px=x*12,py=y*8;double sx=m[0]*px+m[1]*py+m[2],sy=m[3]*px+m[4]*py+m[5];Viewport.Point out=v.toDocument(sx,sy);check(Math.abs(out.x()-(left+px/zs))<.001&&Math.abs(out.y()-(top+py/zs))<.001,"zoom mapping");cases++;}
        check(ElementsStudio.builtins().size()>=8,"original built-in elements");System.out.println("CreativeStudyToolsTest PASS: stable page IDs, immutable tape snapshot, replay timeline, "+cases+" zoom mappings, built-in vectors");
    }
}
