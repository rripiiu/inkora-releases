package com.inkora.app;

import android.view.*;
import android.widget.*;

/** Short non-modal feedback. No canvas-wide touch surface. */
final class FluidFeedback {
    static TextView capsule(MainActivity a,String message,Runnable action){TextView label=a.label(message,13);label.setGravity(Gravity.CENTER);label.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));label.setMinimumHeight(a.dp(40));label.setBackground(action==null?Design.material(a.design,a.dp(24)):Design.interactive(a.design.surface,a.design.border,a.dp(24),a.design.accent));if(action!=null){label.setOnClickListener(v->action.run());label.setMinHeight(a.dp(48));}return label;}
    static void dismiss(MainActivity a){if(a.fluidNotice!=null){View v=a.fluidNotice;v.animate().cancel();if(v.getParent() instanceof ViewGroup)((ViewGroup)v.getParent()).removeView(v);a.fluidNotice=null;}}
    static void show(MainActivity a,String message){if(a.surface==null)return;dismiss(a);if(a.ink!=null&&a.ink.gestureUndo!=null)return;TextView label=capsule(a,message,null);a.fluidNotice=label;FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);p.bottomMargin=a.dp(a.writableEditor()?64:84);a.surface.addView(label,p);UiPerformance.appear(a,label);label.postDelayed(()->{if(a.fluidNotice==label)dismiss(a);},1800);}
}
