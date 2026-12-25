package com.inkora.ink;
/** Pure presentation coordinates; never reads or changes document viewport. */
public final class FloatingToolbarBounds {
    private FloatingToolbarBounds(){}
    public static float clamp(float value,float min,float max){return Math.max(min,Math.min(Math.max(min,max),value));}
    public static float place(float fraction,float start,float end,float extent){return start+clamp(fraction,0,1)*Math.max(0,end-start-extent);}
    public static float fraction(float position,float start,float end,float extent){float space=end-start-extent;return space<=0?0:clamp((position-start)/space,0,1);}
    public static float avoidDivider(float position,float extent,float start,float end,float dividerStart,float dividerEnd){
        if(position+extent<=dividerStart||position>=dividerEnd)return clamp(position,start,end-extent);
        boolean before=dividerStart-start>=extent,after=end-dividerEnd>=extent;
        if(before&&after)return Math.abs(position-(dividerStart-extent))<=Math.abs(position-dividerEnd)?dividerStart-extent:dividerEnd;
        if(before)return dividerStart-extent;if(after)return dividerEnd;return clamp(position,start,end-extent);
    }
}
