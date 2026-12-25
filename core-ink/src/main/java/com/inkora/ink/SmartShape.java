package com.inkora.ink;

import java.util.*;

/** Conservative offline single-stroke geometry recognition. Coordinates are document units. */
public final class SmartShape {
    public static final class Point {public final double x,y;public Point(double x,double y){this.x=x;this.y=y;}}
    public static final class Result {public final String kind;public final List<Point> points;Result(String k,List<Point> p){kind=k;points=p;}}
    private static double distance(Point a,Point b){return Math.hypot(a.x-b.x,a.y-b.y);}
    private static double segment(Point p,Point a,Point b){double x=b.x-a.x,y=b.y-a.y,d=x*x+y*y,t=d==0?0:Math.max(0,Math.min(1,((p.x-a.x)*x+(p.y-a.y)*y)/d));return Math.hypot(p.x-a.x-t*x,p.y-a.y-t*y);}
    private static void simplify(List<Point> p,int a,int b,double tolerance,boolean[] keep){if(b<=a+1)return;double max=0;int at=-1;for(int i=a+1;i<b;i++){double d=segment(p.get(i),p.get(a),p.get(b));if(d>max){max=d;at=i;}}if(max>tolerance&&at>=0){keep[at]=true;simplify(p,a,at,tolerance,keep);simplify(p,at,b,tolerance,keep);}}
    private static List<Point> simplified(List<Point> p,double tol){boolean[] keep=new boolean[p.size()];keep[0]=keep[p.size()-1]=true;simplify(p,0,p.size()-1,tol,keep);List<Point> out=new ArrayList<>();for(int i=0;i<p.size();i++)if(keep[i])out.add(p.get(i));return out;}
    public static Result recognize(List<Point> input,double minSize,boolean snap){
        if(input.size()<4)return null;List<Point> p=new ArrayList<>();for(Point q:input)if(p.isEmpty()||distance(p.get(p.size()-1),q)>.3)p.add(q);if(p.size()<4)return null;
        // Bound recursion and work for very long input traces.
        if(p.size()>512){List<Point> sampled=new ArrayList<>();for(int i=0;i<512;i++)sampled.add(p.get(i*(p.size()-1)/511));p=sampled;}
        Point a=p.get(0),b=p.get(p.size()-1);double length=0,minX=a.x,maxX=a.x,minY=a.y,maxY=a.y;
        for(int i=0;i<p.size();i++){Point q=p.get(i);minX=Math.min(minX,q.x);maxX=Math.max(maxX,q.x);minY=Math.min(minY,q.y);maxY=Math.max(maxY,q.y);if(i>0)length+=distance(p.get(i-1),q);}
        double w=maxX-minX,h=maxY-minY,diag=Math.hypot(w,h),end=distance(a,b);if(diag<minSize||length<minSize)return null;
        if(end>minSize&&length/end<1.27){double max=0;for(Point q:p)max=Math.max(max,segment(q,a,b));if(max<Math.max(2,end*.12)){double angle=Math.atan2(b.y-a.y,b.x-a.x),step=Math.PI/12,near=Math.round(angle/step)*step;if(snap||Math.abs(Math.sin(angle))<.10||Math.abs(Math.cos(angle))<.10){if(!snap)near=Math.round(angle/(Math.PI/2))*(Math.PI/2);b=new Point(a.x+end*Math.cos(near),a.y+end*Math.sin(near));}return new Result("line",Arrays.asList(a,b));}}
        if(end>diag*.21){
            List<Point> open=simplified(p,diag*.045);int k=open.size();
            // A single-stroke arrow: shaft to tip, first wing, back to tip, second wing.
            if(k>=5&&k<=20){Point tip=open.get(k-4),wing1=open.get(k-3),tipAgain=open.get(k-2),wing2=open.get(k-1);double shaft=distance(a,tip),wingLength=(distance(tip,wing1)+distance(tip,wing2))/2;
                if(shaft>minSize&&distance(tip,tipAgain)<diag*.09&&wingLength>shaft*.07&&wingLength<shaft*.48){double dx=(tip.x-a.x)/shaft,dy=(tip.y-a.y)/shaft;double dot1=(wing1.x-tip.x)*dx+(wing1.y-tip.y)*dy,dot2=(wing2.x-tip.x)*dx+(wing2.y-tip.y)*dy,cross1=(wing1.x-tip.x)*dy-(wing1.y-tip.y)*dx,cross2=(wing2.x-tip.x)*dy-(wing2.y-tip.y)*dx;if(dot1<0&&dot2<0&&cross1*cross2<0){List<Point> arrow=new ArrayList<>(open.subList(0,k-3));double back=wingLength*.85,side=wingLength*.55;arrow.add(new Point(tip.x-dx*back-dy*side,tip.y-dy*back+dx*side));arrow.add(tip);arrow.add(new Point(tip.x-dx*back+dy*side,tip.y-dy*back-dx*side));return new Result(k==5?"arrow":"curved arrow",arrow);}}}
            return null;
        }
        if(w<minSize*.5||h<minSize*.5||length<diag*1.9||length>diag*4.7)return null;
        double cx=(minX+maxX)/2,cy=(minY+maxY)/2,rx=w/2,ry=h/2,err=0,turn=0;double lastAngle=0;
        for(int i=0;i<p.size();i++){Point q=p.get(i);double x=(q.x-cx)/rx,y=(q.y-cy)/ry;err+=Math.abs(Math.hypot(x,y)-1);double angle=Math.atan2(y,x);if(i>0){double d=angle-lastAngle;while(d>Math.PI)d-=2*Math.PI;while(d< -Math.PI)d+=2*Math.PI;turn+=d;}lastAngle=angle;}
        if(err/p.size()<.115&&Math.abs(turn)>4.7&&Math.abs(turn)<7.5){boolean circle=Math.abs(w-h)/Math.max(w,h)<.16;if(circle)rx=ry=(rx+ry)/2;List<Point> out=new ArrayList<>();for(int i=0;i<=96;i++){double t=2*Math.PI*i/96;out.add(new Point(cx+rx*Math.cos(t),cy+ry*Math.sin(t)));}return new Result(circle?"circle":"ellipse",out);}
        List<Point> closed=new ArrayList<>(p);closed.add(a);List<Point> corners=simplified(closed,diag*.065);if(corners.size()<4||corners.size()>11)return null;corners=new ArrayList<>(corners.subList(0,corners.size()-1));
        // Remove a redundant sampled start point, which is often on a straight side.
        boolean changed=true;while(changed&&corners.size()>3){changed=false;for(int i=0;i<corners.size();i++){Point prev=corners.get((i+corners.size()-1)%corners.size()),q=corners.get(i),next=corners.get((i+1)%corners.size());if(segment(q,prev,next)<diag*.045){corners.remove(i);changed=true;break;}}}
        int count=corners.size();if(count<3||count>10)return null;double perimeter=0;for(int i=0;i<count;i++)perimeter+=distance(corners.get(i),corners.get((i+1)%count));if(length/perimeter>1.3)return null;
        String kind=count==3?"triangle":count==4?"quadrilateral":count==5?"pentagon":count==6?"hexagon":count==10?"star / polygon":"polygon";
        if(count==4){boolean aligned=true;for(Point q:corners)if(Math.min(Math.abs(q.x-minX),Math.abs(q.x-maxX))>w*.16||Math.min(Math.abs(q.y-minY),Math.abs(q.y-maxY))>h*.16)aligned=false;if(aligned){boolean square=Math.abs(w-h)/Math.max(w,h)<.17;if(square){double side=(w+h)/2;minX=cx-side/2;maxX=cx+side/2;minY=cy-side/2;maxY=cy+side/2;}corners=Arrays.asList(new Point(minX,minY),new Point(maxX,minY),new Point(maxX,maxY),new Point(minX,maxY));kind=square?"square":"rectangle";}}
        List<Point> out=new ArrayList<>(corners);out.add(corners.get(0));return new Result(kind,out);
    }
}
