package com.inkora.app;
import android.view.*;
import android.widget.*;

/** Shared workspace rail for non-editor tablet destinations. */
final class MidnightShell {
    static LinearLayout auxiliary(MainActivity a,String active){
        LinearLayout shell=a.horizontal();shell.setGravity(Gravity.TOP);a.root.addView(shell,new LinearLayout.LayoutParams(-1,0,1));
        if(FluidNavigation.rail(a))FluidNavigation.side(a,shell,active);
        LinearLayout body=a.vertical();body.setPadding(a.dp(16),a.dp(12),a.dp(16),a.dp(12));shell.addView(body,new LinearLayout.LayoutParams(0,-1,1));if(!FluidNavigation.rail(a))a.addBottomNavigation();return body;
    }
}
