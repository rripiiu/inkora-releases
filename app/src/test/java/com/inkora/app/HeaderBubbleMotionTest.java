package com.inkora.app;

public final class HeaderBubbleMotionTest {
    public static void main(String[] args){
        for(int lane:new int[]{178,304,860})for(int content:new int[]{235,620})
            for(boolean rtl:new boolean[]{false,true})checkPath(lane,content,rtl);
        check(HeaderBubbleMotion.remainingDuration(1,0)==220,"Full collapse duration");
        check(HeaderBubbleMotion.remainingDuration(0,1)==220,"Full expand duration");
        check(HeaderBubbleMotion.remainingDuration(.60f,1)==88,"Short reversal duration");
        check(HeaderBubbleMotion.controlsAlpha(.50f)>0f,"Controls retain a gradual fade through mid-flight");
        for(int hz:new int[]{60,90,120})for(boolean expand:new boolean[]{false,true})
            checkFramePacing(hz,expand);
    }

    private static void checkPath(int lane,int content,boolean rtl){
        int compact=72;
        int expanded=HeaderBubbleMotion.expandedWidth(lane,content,432,24);
        float previousLeft=-1,previousRight=-1,previousWidth=expanded+1,previousTextAlpha=1f;
        for(int step=0;step<=220;step++){
            float f=1-step/220f;
            float left=HeaderBubbleMotion.left(lane,compact,f);
            float width=HeaderBubbleMotion.width(expanded,compact,f);
            float counter=HeaderBubbleMotion.counterX(width,compact,48,rtl,f);
            check(left>=previousLeft&&left+width>=previousRight-.001f&&width<=previousWidth,
                "Both edges travel while shrinking");
            check(left>=0&&left+width<=lane+.001f&&width>=compact,"Bubble stays within the lane");
            check(counter>=compact*.5f&&counter<=width-compact*.5f,"One counter fully inside bubble");
            float titleRoom=HeaderBubbleMotion.titleRoom(width,counter,compact,48,rtl);
            float textAlpha=HeaderBubbleMotion.controlsAlpha(f)*Math.min(1f,titleRoom/18f);
            check(textAlpha<=previousTextAlpha+.0001f,"Title fades continuously with available room");
            previousTextAlpha=textAlpha;
            float buttonAlpha=HeaderBubbleMotion.buttonAlpha(f,width,counter,compact,48);
            if(buttonAlpha>0f){
                check(counter-compact*.5f>=30.7f&&width-counter-compact*.5f>=30.7f,
                    "Visible button glyphs have clearance from the counter");
            }
            if(step==0)check(buttonAlpha>.99f,"Fully open buttons are readable");
            if(step==220)check(buttonAlpha==0f&&titleRoom==0f,"Only the counter remains");
            float radius=HeaderBubbleMotion.radius(20,24,f);
            check(radius>=20&&radius<=24,"Radius follows the same progress");
            previousLeft=left;
            previousRight=left+width;
            previousWidth=width;
        }
        check(previousLeft==lane-compact&&previousWidth==compact,"Right capsule endpoint");
        check(HeaderBubbleMotion.left(lane,compact,1)==0,"Left title endpoint");
        check(HeaderBubbleMotion.controlsAlpha(1)==1&&HeaderBubbleMotion.controlsAlpha(0)==0,
            "Controls fade independently");
        check(HeaderBubbleMotion.counterX(compact,compact,48,rtl,0)==compact*.5f,
            "Centered compact counter");
        float reversal=1f-HeaderBubbleMotion.ease(.381f);
        float firstReversed=reversal+(1f-reversal)*HeaderBubbleMotion.ease(0f);
        check(firstReversed==reversal,"Reversal starts at the last rendered progress");
        float nextReversed=reversal+(1f-reversal)*HeaderBubbleMotion.ease(.13f);
        check(HeaderBubbleMotion.left(lane,compact,nextReversed)
                <HeaderBubbleMotion.left(lane,compact,reversal)
            &&HeaderBubbleMotion.width(expanded,compact,nextReversed)
                >HeaderBubbleMotion.width(expanded,compact,reversal),
            "Reversal moves left and grows");
    }

    private static void checkFramePacing(int hz,boolean expand){
        float duration=HeaderBubbleMotion.DURATION_MS;
        float previous=expand?0f:1f;
        float initialStep=0f,peakStep=0f;
        int samples=(int)Math.ceil(duration*hz/1000f);
        for(int i=1;i<=samples;i++){
            float time=Math.min(i*1000f/hz,duration)/duration;
            float fraction=HeaderBubbleMotion.ease(time);
            float current=expand?fraction:1f-fraction;
            float step=Math.abs(previous-current);
            if(i==1)initialStep=step;
            peakStep=Math.max(peakStep,step);
            check(step>0f&&step<(1000f/hz/duration)*1.26f,
                "No large jumps at evenly spaced sample times");
            if(i==samples)check(step<peakStep&&initialStep<peakStep,"Gentle start and finish");
            previous=current;
        }
        check(previous==(expand?1f:0f),"Target reached exactly");
    }

    private static void check(boolean value,String message){
        if(!value)throw new AssertionError(message);
    }
}
