package com.inkora.ink;
public final class SideDockGeometryTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        for(int width=160;width<=1600;width+=17)for(int x=8;x+48<width;x+=13){int[] p=SideDockGeometry.place(8,20,width-8,800,x,120,48,8,270,590,120);if(p==null)continue;check(p[0]>=8&&p[0]+p[2]<=width-8);check(p[0]+p[2]+8<=x||p[0]>=x+48+8);check(p[1]>=20&&p[1]+p[3]<=800);check(p[2]>=120&&p[2]<=270);}
        check(SideDockGeometry.place(0,0,100,100,30,0,48,8,270,590,120)==null);
        System.out.println("SideDockGeometryTest passed");
    }
}
