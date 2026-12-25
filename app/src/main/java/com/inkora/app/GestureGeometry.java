package com.inkora.app;

import java.util.List;
import com.inkora.ink.SelectionMath;

final class GestureGeometry {
    static List<Notebook.Sample> analysisPath(List<Notebook.Sample> input,float u){
        java.util.ArrayList<Notebook.Sample> path=new java.util.ArrayList<>();
        path.add(input.get(0));
        float step=Math.max(1.5f*u,length(input)/120f),pending=0;
        for(int i=1;i<input.size();i++){
            Notebook.Sample first=input.get(i-1),end=input.get(i);
            float dx=end.x-first.x,dy=end.y-first.y;
            float distance=(float)Math.hypot(dx,dy);
            if(distance==0)continue;
            float along=step-pending;
            while(along<=distance){
                float f=along/distance;
                path.add(new Notebook.Sample(first.x+dx*f,first.y+dy*f,first.pressure));
                along+=step;
            }
            pending=distance+step-along;
        }
        Notebook.Sample last=input.get(input.size()-1);
        if(distance(path.get(path.size()-1),last)>.3f*u)path.add(last);
        return path;
    }

    static boolean held(List<Notebook.Sample> raw,long release,float u,float tolerance){
        Notebook.Sample end=raw.get(raw.size()-1);
        float radius=u*(4+2*tolerance);
        int i=raw.size()-1;
        while(i>0&&distance(raw.get(i-1),end)<=radius)i--;
        return raw.get(i).time>0&&release-raw.get(i).time>=155;
    }

    static float length(List<Notebook.Sample> path){
        float sum=0;
        for(int i=1;i<path.size();i++)sum+=distance(path.get(i-1),path.get(i));
        return sum;
    }

    static float distance(Notebook.Sample a,Notebook.Sample b){
        return (float)Math.hypot(a.x-b.x,a.y-b.y);
    }

    static boolean vertical(List<Notebook.Sample> p,android.graphics.RectF b,float u,float tolerance){
        Notebook.Sample start=p.get(0),end=p.get(p.size()-1);
        return b.height()>=10*u&&b.height()<=90*u&&b.width()<=b.height()*(.42f+.18f*tolerance)
            &&Math.abs(start.y-end.y)>=b.height()*.82f&&length(p)<=distance(start,end)*1.22f;
    }

    static float xAtY(List<Notebook.Sample> path,float y){
        Notebook.Sample closest=path.get(0);
        for(int i=1;i<path.size();i++){
            Notebook.Sample a=path.get(i-1),b=path.get(i);
            if(Math.abs(b.y-y)<Math.abs(closest.y-y))closest=b;
            if(a.y!=b.y&&y>=Math.min(a.y,b.y)&&y<=Math.max(a.y,b.y))
                return a.x+(b.x-a.x)*(y-a.y)/(b.y-a.y);
        }
        return closest.x;
    }

    static boolean bridge(List<Notebook.Sample> p,android.graphics.RectF b,float u,float tolerance){
        Notebook.Sample start=p.get(0),end=p.get(p.size()-1);
        float floor=Math.max(start.y,end.y),width=b.width(),height=b.height();
        return width>=22*u&&width<=155*u&&height>=4*u&&height<width*.69f
            &&Math.abs(start.x-end.x)>=width*.80f&&Math.abs(start.y-end.y)<=height*(.53f+.2f*tolerance)
            &&b.bottom-floor>=height*.42f&&length(p)<=width*1.65f;
    }

    static boolean underline(List<Notebook.Sample> p,android.graphics.RectF b,float u,float tolerance){
        Notebook.Sample first=p.get(0),last=p.get(p.size()-1);
        return b.width()>=25*u&&b.height()<=b.width()*(.17f+.08f*tolerance)
            &&Math.abs(last.x-first.x)>=b.width()*.9f&&length(p)<=distance(first,last)*1.13f;
    }

    static boolean loop(List<Notebook.Sample> p,android.graphics.RectF b,float u,float tolerance,boolean held){
        float w=b.width(),h=b.height(),diag=(float)Math.hypot(w,h);
        if(w<25*u||h<18*u)return false;
        float gap=distance(p.get(0),p.get(p.size()-1));
        float maxGap=Math.min((held?24:13)*u,diag*((held?.23f:.12f)+.08f*tolerance));
        float length=length(p);
        return gap<=maxGap&&length>=diag*1.82f&&length<=diag*3.4f;
    }

    static boolean frame(List<Notebook.Sample> path,android.graphics.RectF b,float u){
        int edges=0,corners=0;
        for(Notebook.Sample q:path){
            float x=(q.x-b.left)/b.width(),y=(q.y-b.top)/b.height();
            if(x<.18f)edges|=1;
            if(x>.82f)edges|=2;
            if(y<.18f)edges|=4;
            if(y>.82f)edges|=8;
            if(x<.23f&&y<.23f)corners|=1;
            if(x<.23f&&y>.77f)corners|=2;
            if(x>.77f&&y<.23f)corners|=4;
            if(x>.77f&&y>.77f)corners|=8;
        }
        return edges==15&&corners==15&&distance(path.get(0),path.get(path.size()-1))<20*u;
    }

    static boolean star(List<Notebook.Sample> p,float unit){if(!closed(p,unit)||p.size()<6)return false;int n=Math.min(40,p.size()),cross=0;for(int i=1;i<n;i++){Notebook.Sample a=p.get((i-1)*(p.size()-1)/(n-1)),b=p.get(i*(p.size()-1)/(n-1));for(int j=i+2;j<n;j++){if(i==1&&j==n-1)continue;Notebook.Sample c=p.get((j-1)*(p.size()-1)/(n-1)),d=p.get(j*(p.size()-1)/(n-1));if(proper(a,b,c,d)&&++cross>=4)return true;}}return false;}
    private static double side(Notebook.Sample a,Notebook.Sample b,Notebook.Sample c){return (b.x-a.x)*(c.y-a.y)-(b.y-a.y)*(c.x-a.x);}
    private static boolean proper(Notebook.Sample a,Notebook.Sample b,Notebook.Sample c,Notebook.Sample d){return side(a,b,c)*side(a,b,d)<0&&side(c,d,a)*side(c,d,b)<0;}
    static boolean flashMark(List<Notebook.Sample> path,android.graphics.RectF b,float u){
        boolean upperTip=false,middleTip=false,stem=false;
        for(Notebook.Sample q:path){
            float x=(q.x-b.left)/b.width(),y=(q.y-b.top)/b.height();
            upperTip|=x>.65f&&y<.26f;
            middleTip|=x>.47f&&y>.28f&&y<.69f;
            stem|=x<.26f&&y>.80f;
            if(x>.33f&&y>.72f)return false;
        }
        return upperTip&&middleTip&&stem&&length(path)<4.2f*(b.width()+b.height());
    }
    static boolean crossMark(List<Notebook.Sample> p,android.graphics.RectF b,float u){boolean left=false,right=false,top=false,bottom=false;for(Notebook.Sample q:p){if(Math.abs(q.y-b.centerY())<Math.max(3*u,b.height()*.19f)){left|=q.x<b.left+b.width()*.2;right|=q.x>b.right-b.width()*.2;}if(Math.abs(q.x-b.centerX())<Math.max(3*u,b.width()*.19f)){top|=q.y<b.top+b.height()*.2;bottom|=q.y>b.bottom-b.height()*.2;}if(Math.abs(q.x-b.centerX())>Math.max(3*u,b.width()*.19f)&&Math.abs(q.y-b.centerY())>Math.max(3*u,b.height()*.19f))return false;}return left&&right&&top&&bottom;}
    static boolean scribble(List<Notebook.Sample> p,float unit,int sensitivity){
        if(p.size()<7)return false;float l=Float.MAX_VALUE,r=-l,t=l,b=-l;double length=0;int[] turns=new int[4],sign=new int[4];float[] anchor=new float[4];Notebook.Sample start=p.get(0);anchor[0]=start.x;anchor[1]=start.y;anchor[2]=(start.x+start.y)*.70710678f;anchor[3]=(start.x-start.y)*.70710678f;
        for(int i=0;i<p.size();i++){Notebook.Sample q=p.get(i);l=Math.min(l,q.x);r=Math.max(r,q.x);t=Math.min(t,q.y);b=Math.max(b,q.y);if(i>0){Notebook.Sample z=p.get(i-1);length+=Math.hypot(q.x-z.x,q.y-z.y);}for(int axis=0;axis<4;axis++){float projected=axis==0?q.x:axis==1?q.y:axis==2?(q.x+q.y)*.70710678f:(q.x-q.y)*.70710678f;float delta=projected-anchor[axis];if(Math.abs(delta)>=unit*5){int next=delta>0?1:-1;if(sign[axis]!=0&&sign[axis]!=next)turns[axis]++;sign[axis]=next;anchor[axis]=projected;}}}
        double diag=Math.hypot(r-l,b-t);int reversals=Math.max(Math.max(turns[0],turns[1]),Math.max(turns[2],turns[3]));return diag>=24*unit&&Math.min(r-l,b-t)>=5*unit&&reversals>=4&&length>diag*(3.2-.35*Math.max(0,Math.min(100,sensitivity))/100d);
    }
    static boolean intersects(List<Notebook.Sample> a,List<Notebook.Sample> b,float radius){for(int i=1;i<a.size();i++){Notebook.Sample x=a.get(i-1),y=a.get(i);for(int j=0;j<b.size();j++){Notebook.Sample u=b.get(Math.max(0,j-1)),v=b.get(j);if(SelectionMath.crosses(x.x,x.y,y.x,y.y,u.x,u.y,v.x,v.y,radius))return true;}}return false;}
    static boolean closed(List<Notebook.Sample> p,float unit){Notebook.Sample a=p.get(0),b=p.get(p.size()-1);return Math.hypot(a.x-b.x,a.y-b.y)<12*unit;}
    static boolean encloses(List<Notebook.Sample> p,List<Notebook.Sample> ink){if(ink.isEmpty())return false;for(Notebook.Sample q:ink){boolean in=false;for(int i=0,j=p.size()-1;i<p.size();j=i++){Notebook.Sample a=p.get(i),b=p.get(j);if((a.y>q.y)!=(b.y>q.y)&&q.x<(b.x-a.x)*(q.y-a.y)/(b.y-a.y)+a.x)in=!in;}if(!in)return false;}return true;}
}
