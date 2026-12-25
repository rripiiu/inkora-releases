package com.inkora.app;
import android.app.ActivityManager;
import android.content.Context;
import android.animation.ValueAnimator;

/** Only chrome and non-ink resources are adapted. */
final class UiPerformance {
    private static Boolean constrained;
    private static boolean constrained(MainActivity a){if(constrained==null){ActivityManager m=(ActivityManager)a.getSystemService(Context.ACTIVITY_SERVICE);if(m==null)constrained=false;else{ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();m.getMemoryInfo(info);constrained=m.isLowRamDevice()||m.getMemoryClass()<=192||(info.totalMem>0&&info.totalMem<=4608L*1024*1024);}}return constrained;}
    static int profile(MainActivity a){return a.prefs.getInt("performance.graphite",a.prefs.getInt("performance.profile",0)==2?3:a.prefs.getInt("performance.profile",0)==1?2:0);}static boolean high(MainActivity a){int mode=profile(a);return mode==1||mode==3||mode==0&&(constrained(a)||a.memoryPressure);}static int pdfBudget(MainActivity a){return profile(a)==3?20:high(a)?32:48;}
    static boolean motion(MainActivity a){return a.prefs.getInt("motion.mode",0)==0&&profile(a)!=3&&ValueAnimator.areAnimatorsEnabled();} static long duration(MainActivity a,int ms){return a.prefs.getInt("motion.mode",0)==1||high(a)?120:ms;} static void appear(MainActivity a,android.view.View v){if(!motion(a))return;v.setAlpha(.4f);v.animate().cancel();v.setTranslationY(a.dp(4));v.animate().alpha(1).translationY(0).setDuration(duration(a,FluidLayout.POPOVER)).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
    static void anchored(MainActivity a,android.view.View view,android.view.View anchor){
        if(!motion(a))return;
        view.setAlpha(0);
        view.post(()->{
            if(!view.isAttachedToWindow())return;
            int[] source=new int[2],target=new int[2];
            anchor.getLocationOnScreen(source);view.getLocationOnScreen(target);
            view.setPivotX(Math.max(0,Math.min(view.getWidth(),source[0]+anchor.getWidth()/2f-target[0])));
            view.setPivotY(Math.max(0,Math.min(view.getHeight(),source[1]+anchor.getHeight()/2f-target[1])));
            view.setScaleX(.96f);view.setScaleY(.96f);
            view.animate().alpha(1).scaleX(1).scaleY(1).setDuration(duration(a,150))
                .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        });
    }
    static void apply(MainActivity a){boolean high=high(a);a.coverStudio.cache.resize((high?2:6)*1024*1024);a.thumbnails.budget(profile(a)==3?1:high?2:4);if(a.imageStore!=null)a.imageStore.budget(profile(a)==3?12:high?16:24);}
}
