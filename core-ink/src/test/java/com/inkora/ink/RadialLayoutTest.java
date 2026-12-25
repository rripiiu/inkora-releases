package com.inkora.ink;
public final class RadialLayoutTest {
    public static void main(String[] args){
        int cases=0;for(int w:new int[]{100,180,300,720,1280})for(int h:new int[]{100,180,360,720})for(int n=3;n<=8;n++)for(boolean left:new boolean[]{false,true})for(float fx:new float[]{0,.1f,.5f,.9f,1})for(float fy:new float[]{0,.1f,.5f,.9f,1}){RadialLayout r=new RadialLayout(w,h,w*fx,h*fy,n,42,left);for(int j=0;j<n;j++){float d=r.diameter/2;if(r.x[j]-d<-.01||r.x[j]+d>w+.01||r.y[j]-d<-.01||r.y[j]+d>h+.01)throw new AssertionError("clipping");for(int k=0;k<j;k++)if(Math.hypot(r.x[j]-r.x[k],r.y[j]-r.y[k])<r.diameter-.01)throw new AssertionError("overlap");}if(r.hit(r.ox,r.oy)!=-1||r.hit(r.cx,r.cy)!=-1)throw new AssertionError("neutral zone");cases++;}
        RadialLayout r=new RadialLayout(800,600,400,300,6,42,false);for(int i=0;i<6;i++)if(r.hit(r.x[i],r.y[i])!=i)throw new AssertionError("selection");if(RadialLayout.stationary(10,0,0,0)||!RadialLayout.stationary(3,4,0,0))throw new AssertionError("motion threshold");
        System.out.println("RadialLayoutTest PASS: "+cases+" pane/edge configurations, neutral zone, no overlap, selection, stationary tolerance");
    }
}
