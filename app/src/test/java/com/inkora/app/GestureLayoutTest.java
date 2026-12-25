package com.inkora.app;

import android.graphics.RectF;
import com.inkora.ink.SmartShape;
import java.util.*;

public final class GestureLayoutTest {
    public static void main(String[] args){
        for(float unit:new float[]{.5f,1f,2.3f}){
            List<GestureLayout.Ink> row=Arrays.asList(ink(45,24,100,49,0,unit),
                ink(120,25,169,51,0,unit),ink(179,26,210,50,0,unit),ink(46,92,115,114,0,unit));
            GestureLayout.Edit en=plan(unit,row,false,false,95,14,99,26,105,36,111,43,114,58);
            check(en!=null&&en.kind==GestureLayout.Kind.SPACE&&en.dx==24*unit
                &&en.group.size()==2,"Slanted space at pen-up moves only the English continuation");
            GestureLayout.Edit ar=plan(unit,row,true,false,117,14,113,25,109,35,109,47,104,58);
            check(ar!=null&&ar.kind==GestureLayout.Kind.SPACE&&ar.dx==-24*unit
                &&ar.group.size()==1,"Legacy Arabic spacing follows RTL");
            check(GestureLayout.canMove(en,row,320*unit,250*unit),"In-bounds space");
            check(!GestureLayout.canMove(en,row,221*unit,250*unit),"Space rejects a move outside paper");
            List<GestureLayout.Ink> collision=new ArrayList<>(row);
            collision.add(ink(225,30,235,41,0,unit));
            check(!GestureLayout.canMove(en,collision,320*unit,250*unit),"Space rejects stationary collision");
            check(plan(unit,row,false,false,57,14,62,25,64,39,63,55)==null,"Pen stroke through a letter stays ink");
            check(plan(unit,row,false,false,103,29,104,34,104,40)==null,"Short digit in a gap needs a hold");
            List<GestureLayout.Ink> timed=Arrays.asList(ink(45,24,100,49,200,unit),ink(120,25,169,51,100,unit));
            check(plan(unit,timed,false,false,101,15,103,25,107,38,111,53).dx<0,"Writing chronology overrides app language");
            GestureLayout.Edit join=plan(unit,row,false,false,77,55,92,64,111,69,130,65,146,57);
            check(join!=null&&join.kind==GestureLayout.Kind.JOIN&&join.dx==-15*unit&&join.group.size()==1,
                "Irregular joining arc moves the nearest word");
            GestureLayout.Edit joinRtl=plan(unit,row,true,false,146,57,130,65,111,69,92,64,77,55);
            check(joinRtl!=null&&joinRtl.dx==15*unit&&joinRtl.group.size()==1,"Joining works in RTL and reverse drawing direction");
            check(plan(unit,row,false,false,42,60,49,67,61,65,73,59)==null,"Small arc under one word stays ink");
            List<GestureLayout.Ink> lines=Arrays.asList(ink(52,18,180,43,0,unit),
                ink(55,91,175,114,0,unit),ink(52,135,174,155,0,unit));
            GestureLayout.Edit line=plan(unit,lines,false,false,96,51,99,59,102,68,108,84);
            check(line!=null&&line.kind==GestureLayout.Kind.LINE&&line.group.size()==2&&line.dy==36*unit,
                "Empty gap between rows shifts the lower rows only");
            check(plan(unit,lines,false,false,96,55,100,61,101,68)==null,"Short ambiguous mark between lines stays ink");
            shapes(unit);
        }
        System.out.println("GestureLayoutTest PASS: spacing, line and join, both directions, boundaries, low/normal/high scale and contextual geometry");
    }

    private static void shapes(float u){
        List<Notebook.Sample> loop=path(u,44,10,57,14,68,25,75,35,72,49,63,61,51,66,36,66,22,62,10,54,5,39,10,27,22,17,33,11);
        check(GestureGeometry.loop(loop,bounds(loop),u,.5f,true),"Loose loop with hold");
        check(GestureGeometry.encloses(loop,path(u,28,29,35,50,46,40)),"Loop encloses existing writing");
        List<Notebook.Sample> math=path(u,10,18,47,18,22,58,44,58);
        check(!GestureGeometry.loop(math,bounds(math),u,.8f,true)
            &&!GestureGeometry.underline(math,bounds(math),u,.8f),"Equation strokes are not a loop or underline");
        List<Notebook.Sample> underline=path(u,4,28,17,29,32,31,53,31,66,33);
        check(GestureGeometry.underline(underline,bounds(underline),u,.5f),"Slanted handwritten underline candidate");
        List<Notebook.Sample> box=path(u,22,11,51,9,68,13,66,45,62,49,36,51,19,47,17,29,21,14);
        check(GestureGeometry.frame(box,bounds(box),u),"Slightly skewed frame");
        List<Notebook.Sample> arrow=path(u,5,28,21,27,37,29,63,29,85,27,72,14,86,28,73,41);
        ArrayList<SmartShape.Point> converted=new ArrayList<>();
        for(Notebook.Sample p:GestureGeometry.analysisPath(arrow,u))converted.add(new SmartShape.Point(p.x,p.y));
        SmartShape.Result result=SmartShape.recognize(converted,24*u,false);
        check(result!=null&&result.kind.contains("arrow"),"Irregular single-stroke arrow");
        List<Notebook.Sample> cross=path(u,19,2,21,20,20,38,21,20,2,19,19,20,40,21);
        check(GestureGeometry.crossMark(cross,bounds(cross),u),"Imperfect duplicate cross");
        List<Notebook.Sample> flash=path(u,9,40,8,4,17,2,31,5,10,4,9,22,17,19,25,20);
        check(GestureGeometry.flashMark(flash,bounds(flash),u),"Imperfect flashcard F");
        List<Notebook.Sample> curved=path(u,5,56,12,34,30,22,52,20,78,18,65,7,78,18,64,30);
        converted.clear();
        for(Notebook.Sample p:GestureGeometry.analysisPath(curved,u))converted.add(new SmartShape.Point(p.x,p.y));
        result=SmartShape.recognize(converted,24*u,false);
        check(result!=null&&"curved arrow".equals(result.kind),"Irregular curved history arrow");
        List<Notebook.Sample> hold=Arrays.asList(new Notebook.Sample(2*u,4*u,1,100),
            new Notebook.Sample(35*u,38*u,.7f,180),new Notebook.Sample(37*u,37*u,.6f,220));
        check(GestureGeometry.held(hold,345,u,.5f),"Hold tolerates endpoint jitter");
        check(!GestureGeometry.held(hold,226,u,.5f),"Fast lift does not count as a hold");
        check(hold.size()==3&&hold.get(2).pressure==.6f,"Analysis does not mutate raw ink");
    }

    private static GestureLayout.Edit plan(float u,List<GestureLayout.Ink> ink,boolean rtl,boolean held,float... xy){
        List<Notebook.Sample> path=GestureGeometry.analysisPath(path(u,xy),u);
        return GestureLayout.plan(path,bounds(path),ink,u,.5f,rtl,held,true,true,true);
    }

    private static GestureLayout.Ink ink(float l,float t,float r,float b,long time,float u){
        return new GestureLayout.Ink(new RectF(l*u,t*u,r*u,b*u),time);
    }

    private static List<Notebook.Sample> path(float u,float... xy){
        List<Notebook.Sample> result=new ArrayList<>();
        for(int i=0;i<xy.length;i+=2)result.add(new Notebook.Sample(xy[i]*u,xy[i+1]*u,1));
        return result;
    }

    private static RectF bounds(List<Notebook.Sample> path){
        Notebook.Sample first=path.get(0);
        RectF bounds=new RectF(first.x,first.y,first.x,first.y);
        for(Notebook.Sample p:path){
            bounds.left=Math.min(bounds.left,p.x);bounds.right=Math.max(bounds.right,p.x);
            bounds.top=Math.min(bounds.top,p.y);bounds.bottom=Math.max(bounds.bottom,p.y);
        }
        return bounds;
    }

    private static void check(boolean value,String message){
        if(!value)throw new AssertionError(message);
    }
}
