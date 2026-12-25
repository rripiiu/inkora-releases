package com.inkora.app;
import java.util.*;
public final class ContinuousGestureTest {
    static List<Notebook.Sample> points(float... xy){List<Notebook.Sample> p=new ArrayList<>();for(int i=0;i<xy.length;i+=2)p.add(new Notebook.Sample(xy[i],xy[i+1],1));return p;}
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        List<Notebook.Sample> scratch=points(0,0,40,4,0,8,40,12,0,16,40,20,0,24,40,28);
        check(GestureGeometry.scribble(scratch,1,50));
        check(!GestureGeometry.scribble(points(0,0,2,3,4,1,6,7,8,3,10,9,12,5),1,100));
        check(!GestureGeometry.scribble(points(0,0,10,0,20,0,30,0,40,0,50,0,60,0),1,100));
        check(GestureGeometry.intersects(scratch,points(18,-1,18,30),1));
        check(!GestureGeometry.intersects(scratch,points(50,0,50,30),1));
        List<Notebook.Sample> circle=points(0,0,40,0,40,40,0,40,0,0);
        check(GestureGeometry.encloses(circle,points(10,10,20,20)));check(!GestureGeometry.encloses(circle,points(10,10,50,50)));
        List<Notebook.Sample> scaled=new ArrayList<>();for(Notebook.Sample q:scratch)scaled.add(new Notebook.Sample(q.x*2,q.y*2,1));check(GestureGeometry.scribble(scaled,2,50));
        check(ToolCenter.DEFAULT[1]==19);
        List<Notebook.Sample> star=points(20,0,32,38,0,15,40,15,8,38,20,0);
        check(GestureGeometry.star(star,1));check(!GestureGeometry.star(circle,1));
        System.out.println("ContinuousGestureTest PASS: scribble, ordinary marks, intersections, enclosure, scale invariance, radial default");
    }
}
