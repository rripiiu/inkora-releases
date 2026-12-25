package com.inkora.app;

/** Screen-space geometry shared by both directions of the same title bubble. */
final class HeaderBubbleMotion {
    static final int DURATION_MS=220;
    private static final float BUTTON_CLEARANCE=.64f;
    private static final float FULL_BUTTON_CLEARANCE=.80f;

    static int expandedWidth(int available,int content,int cap,int travel){
        return Math.min(available,Math.min(cap,Math.min(content,Math.max(available-travel,available*4/5))));
    }

    static float left(int available,int compact,float open){
        return (available-compact)*(1f-open);
    }

    static float width(int expanded,int compact,float open){
        return mix(compact,expanded,open);
    }

    static float radius(float expanded,float compact,float open){
        return mix(compact,expanded,open);
    }

    static float controlsAlpha(float open){
        return smoothstep(clamp((open-.32f)/.68f));
    }

    static float buttonAlpha(float open,float width,float counterX,int counter,int button){
        float room=Math.min(counterX,width-counterX)-counter*.5f;
        float fit=clamp((room-BUTTON_CLEARANCE*button)/
            ((FULL_BUTTON_CLEARANCE-BUTTON_CLEARANCE)*button));
        return controlsAlpha(open)*smoothstep(fit);
    }

    static float counterX(float width,int counter,int button,boolean rtl,float open){
        float center=width*.5f;
        float slot=rtl?button+counter*.5f:width-button-counter*.5f;
        float x=mix(center,slot,smoothstep(clamp((open-.32f)/.68f)));
        float inset=counter*.5f+Math.min(button*FULL_BUTTON_CLEARANCE,(width-counter)*.5f);
        return Math.max(inset,Math.min(width-inset,x));
    }

    static float titleRoom(float width,float counterX,int counter,int button,boolean rtl){
        float leading=rtl?width-counterX:counterX;
        return Math.max(0,leading-counter*.5f-button);
    }

    static float ease(float progress){
        // Blend in smoothstep for a gentle start and stop without a fast middle jump.
        return mix(progress,smoothstep(progress),.5f);
    }

    static long remainingDuration(float open,float target){
        return Math.max(1,Math.round(DURATION_MS*Math.abs(target-open)));
    }

    private static float smoothstep(float progress){
        return progress*progress*(3f-2f*progress);
    }

    private static float mix(float start,float end,float progress){
        return start+(end-start)*progress;
    }

    private static float clamp(float x){
        return Math.min(1,Math.max(0,x));
    }
}
