package com.inkora.ink;
public final class QuickSettings {
    private QuickSettings(){}
    public static String colorKey(String notebook,boolean local,boolean highlight,int slot){if(slot<0||slot>2)throw new IllegalArgumentException("slot");return "quick.color."+(local?notebook:"global")+"."+(highlight?"highlight":"pen")+"."+slot;}
    public static String widthKey(int pen,int slot){if(slot<0||slot>2)throw new IllegalArgumentException("slot");return "quick.width."+pen+"."+slot;}
    public static int withColor(int current,int rgb){return (current&0xff000000)|(rgb&0xffffff);}
    public static float defaultWidth(int pen,int slot){return (pen==2?new float[]{10,23,36}:pen==3?new float[]{8,16,32}:new float[]{2,4,8})[slot];}
    public static int defaultColor(boolean highlight,int slot){return (highlight?new int[]{0xffffdf35,0xff65db80,0xffff79bc}:new int[]{0xff17171c,0xffd43b40,0xffe69c2d})[slot];}
}
