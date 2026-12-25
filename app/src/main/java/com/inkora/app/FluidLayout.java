package com.inkora.app;

/** Android-independent layout and motion tokens. Values in dp/sp/ms. */
final class FluidLayout {
    static final int ICON=24,COMPACT_ICON=20,TOUCH=48,TOOLBAR=60,TAB=44,NAV=64,RAIL_COMPACT=72,RAIL_EXPANDED=208,FAB=56,ROW=48,FIELD=48,GAP=8,INSET=12,DIALOG=20;
    static final int PILL_PADDING=8, TOOL_PADDING=6, ITEM_PADDING=8;
    static final int PRESS=90,EXPAND=160,POPOVER=170,SHEET=180;
    static boolean rail(int width,int height){return width>=720&&height>=480&&width>height;}
    static int navHeight(float font){return Math.max(NAV,Math.round(NAV+Math.max(0,font-1)*32));}
    static int coverColumns(int width,float font,int count){
        int minimum=font>=1.45f?150:124;
        return Math.max(1,Math.min(Math.min(count,3),(width-24)/(minimum+GAP)));
    }
    static int railWidth(boolean expanded){return expanded?RAIL_EXPANDED:RAIL_COMPACT;}
    static boolean wideBottom(int width,float font){return width>=520&&font<=1.3f;}
    static int headerCell(int width){return TOUCH;}
    static int bounded(int desired,int available,int inset){return Math.max(0,Math.min(desired,available-2*inset));}
    static int clamp(int value,int low,int high){return Math.max(low,Math.min(Math.max(low,high),value));}
    static int selectionSlots(int paneWidth){return Math.max(1,Math.min(6,(paneWidth-16)/TOUCH));}
}
