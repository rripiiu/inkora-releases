package com.inkora.app;

import com.inkora.ink.Viewport;

public final class FullScreenStylusAuditTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    static Notebook.Stroke replay(Viewport v,float cx,float cy,float angle,float density,int dt,float[][] path,int brush){
        Notebook.Stroke s=new Notebook.Stroke(0xff000000,4);s.brush=brush;
        double c=Math.cos(angle),q=Math.sin(angle);
        for(int i=0;i<path.length;i++){
            float x=cx+density*(float)(path[i][0]*c-path[i][1]*q),y=cy+density*(float)(path[i][0]*q+path[i][1]*c);
            Viewport.Point p=v.toDocument(x,y);s.points.add(new Notebook.Sample((float)p.x(),(float)p.y(),.2f+i*.1f,100L+i*dt));
            StylusJitter.repairCount(s,density/(float)v.state().scale());
        }return s;
    }
    public static void main(String[] args){
        float[][] lateral={{0,0},{3,0},{6,0},{9,18},{12,0}},overshoot={{0,0},{3,0},{6,0},{31,0},{12,0}},clean={{0,0},{3,0},{6,0},{6,4},{6,8}};
        int sequences=0;
        for(int orientation=0;orientation<2;orientation++)for(int split=0;split<2;split++)for(double zoom:new double[]{.25,.5,1,2,8})for(int speed:new int[]{4,12})for(int dir=0;dir<4;dir++)for(int row=0;row<10;row++)for(int col=0;col<10;col++){
            int w=orientation==0?900:1500,h=orientation==0?1500:900;if(split==1)w/=2;
            float x=(col+.5f)*w/10,y=(row+.5f)*h/10,angle=(float)(dir*Math.PI/4);
            Viewport v=Viewport.restore(new Viewport.State(zoom,37,-51,orientation==0?0:Math.PI/2,0,0));
            float density=1.5f;
            for(float[][] path:new float[][][]{lateral,overshoot,clean}){
                Notebook.Stroke s=replay(v,x,y,angle,density,speed,path,(row*10+col)%18);
                Notebook.Sample p=s.points.get(3);Viewport.Point screen=v.toScreen(p.x,p.y);
                if(path==clean){double ex=x+density*(6*Math.cos(angle)-4*Math.sin(angle)),ey=y+density*(6*Math.sin(angle)+4*Math.cos(angle));check(Math.hypot(screen.x()-ex,screen.y()-ey)<.01,"intentional corner changed");}
                else{double side=(screen.x()-x)*(-Math.sin(angle))+(screen.y()-y)*Math.cos(angle);check(Math.abs(side)<.01,"sideways spike");double along=(screen.x()-x)*Math.cos(angle)+(screen.y()-y)*Math.sin(angle);check(along>=6*density-.01&&along<=12*density+.01,"overshoot");}
                check(p.time==100+3*speed&&Math.abs(p.pressure-.5f)<.00001,"pressure/timestamp changed");sequences++;
            }
        }
        StylusAudit audit=new StylusAudit();audit.resize(1000,1000,1);
        for(int r=0;r<10;r++)for(int c=0;c<10;c++){audit.begin();for(int i=0;i<5;i++)audit.sample(c*100+20+lateral[i][0],r*100+20+lateral[i][1],.6f,100+i*8,110+i*8,true);}
        check(audit.covered()==100&&audit.corrected==100&&audit.samples==500,"100-region coverage and repairs");check(audit.meanLatency()==10&&audit.latencyMax==10,"timestamp latency");
        audit.sample(Float.NaN,50,.5f,150,160,true);check(audit.invalid==1,"invalid coordinate");
        check(StylusAudit.cell(1000,1000,1000,1000)==99,"last corner");check(StylusAudit.cell(-1,5,1000,1000)==-1,"outside");
        audit.resize(900,1500,1);check(audit.covered()==0,"new geometry resets heatmap");
        System.out.println("FullScreenStylusAuditTest PASS: "+sequences+" synthetic sequences, all 100 regions, two orientations, two pane widths, five zoom levels, four directions, two sample cadences; heatmap and latency counters");
    }
}
