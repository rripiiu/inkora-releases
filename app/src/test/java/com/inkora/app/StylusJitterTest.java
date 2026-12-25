package com.inkora.app;

public final class StylusJitterTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    static Notebook.Stroke stroke(float scale,float[][] points){
        Notebook.Stroke s=new Notebook.Stroke(0xff000000,4);
        for(int i=0;i<points.length;i++)s.points.add(new Notebook.Sample(points[i][0]*scale,points[i][1]*scale,.5f+i*.02f,100+i*8));
        return s;
    }
    public static void main(String[] args){
        for(float unit:new float[]{.5f,1,2,3}){
            Notebook.Stroke jump=stroke(unit,new float[][]{{0,0},{0,3},{0,6},{18,9},{0,12}});
            check(StylusJitter.repair(jump,unit),"isolated lateral spike");
            check(Math.abs(jump.points.get(3).x)<.001,"spike repaired");
            check(jump.points.get(3).pressure==.5f+3*.02f&&jump.points.get(3).time==124,"metadata preserved");
            Notebook.Stroke band=stroke(unit,new float[][]{{0,0},{0,3},{0,6},{12,9},{12,12},{10,15},{0,18}});
            check(StylusJitter.repair(band,unit),"three-sample excursion");
            for(int i=3;i<=5;i++)check(Math.abs(band.points.get(i).x)<.001,"band repaired");
            Notebook.Stroke straight=stroke(unit,new float[][]{{0,0},{1,3},{2,6},{3,9},{4,12}});
            check(!StylusJitter.repair(straight,unit),"straight unchanged");
            Notebook.Stroke corner=stroke(unit,new float[][]{{0,0},{0,3},{0,6},{4,6},{8,6}});
            check(!StylusJitter.repair(corner,unit),"real corner unchanged");
            Notebook.Stroke turn=stroke(unit,new float[][]{{0,0},{0,3},{0,6},{6,8},{9,12}});
            check(!StylusJitter.repair(turn,unit),"continuous curve unchanged");
            Notebook.Stroke dot=stroke(unit,new float[][]{{1,1},{2,2},{1,3}});
            check(!StylusJitter.repair(dot,unit),"small mark unchanged");
        }
        System.out.println("StylusJitterTest PASS: spike and band repair at four scales, straight lines, curves, corners and sample metadata preserved");
    }
}
