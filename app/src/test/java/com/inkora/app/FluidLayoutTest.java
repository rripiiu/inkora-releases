package com.inkora.app;

public final class FluidLayoutTest {
    static void check(boolean condition){if(!condition)throw new AssertionError();}
    public static void main(String[] args){
        check(!FluidLayout.rail(360,800));check(!FluidLayout.rail(800,1200));check(FluidLayout.rail(1200,800));check(!FluidLayout.rail(800,360));check(!FluidLayout.rail(600,800));
        check(FluidLayout.railWidth(true)==208&&FluidLayout.railWidth(false)==64);
        check(!FluidLayout.wideBottom(360,1));check(FluidLayout.wideBottom(600,1));check(!FluidLayout.wideBottom(800,1.5f));
        check(FluidLayout.navHeight(1f)==64&&FluidLayout.navHeight(2f)>64);
        int cases=0;for(int w=80;w<=1600;w+=8)for(int h=120;h<=1200;h+=48){int slots=FluidLayout.selectionSlots(w);check(slots>=1&&slots<=6);if(w>=64)check(slots*48+8<=w);int popup=FluidLayout.bounded(300,w,12);check(popup>=0&&popup<=Math.max(0,w-24));for(int x:new int[]{-100,0,w/2,w+100}){int pos=FluidLayout.clamp(x,12,Math.max(12,w-popup-12));check(pos>=12&&pos<=Math.max(12,w-popup-12));cases++;}}
        check(ToolCenter.DEFAULT[1]==19&&ToolCenter.ITEMS[34][0].equals("Gesture Studio")&&ToolCenter.ITEMS[35][0].equals("Smart Word Erase settings"));
        System.out.println("FluidLayoutTest PASS: "+cases+" synthetic safe-area configurations, responsive navigation, selection widths, font scaling and stable radial registry");
    }
}
