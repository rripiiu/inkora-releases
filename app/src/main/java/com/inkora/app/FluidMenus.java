package com.inkora.app;

import android.graphics.Rect;
import android.view.*;
import android.widget.*;

/** Native anchored action list. Uses the same semantic action registry as dialogs. */
final class FluidMenus {
    static void show(MainActivity a,View anchor,String title,String[] choices,MainActivity.Choice action){
        if(a.libraryWorkspace!=null&&anchor!=null&&anchor.isAttachedToWindow()){a.libraryWorkspace.menu(anchor,title,choices,action);return;}
        ImmersiveEditor editor=a.immersive;
        boolean header=editor!=null&&editor.headerMenuAnchor(anchor);
        if(anchor==null||!anchor.isAttachedToWindow()){a.menu(title,choices,action);return;}
        if(a.penPopup!=null)a.penPopup.dismiss();Rect safe=new Rect();View host=a.surface!=null?a.surface:a.root;host.getWindowVisibleDisplayFrame(safe);
        int width=FluidLayout.bounded(a.dp(280),safe.width(),a.dp(12)),height=Math.min(a.dp((FluidLayout.ROW+FluidLayout.GAP)*choices.length+64),Math.min(safe.height()-a.dp(24),a.dp(560)));if(width<a.dp(150)||height<a.dp(100)){
            if(header)editor.holdFor(a.dialog().setTitle(title).setItems(choices,(d,i)->action.choose(i)).show());
            else a.menu(title,choices,action);
            return;
        }
        LinearLayout panel=a.vertical();panel.setBackground(Design.popup(a.design,a.dp(16)));a.pad(panel,FluidLayout.ITEM_PADDING);TextView heading=a.heading(title,15);heading.setMaxLines(2);heading.setPadding(a.dp(8),a.dp(8),a.dp(8),a.dp(8));panel.addView(heading);
        ScrollView scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);LinearLayout list=a.vertical();scroll.addView(list);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));PopupWindow pop=new PopupWindow(panel,width,height,true);pop.setBackgroundDrawable(Design.popup(a.design,a.dp(16)));pop.setOutsideTouchable(true);pop.setElevation(a.dp(3));a.penPopup=pop;a.palmGuard.protect(pop);if(android.os.Build.VERSION.SDK_INT>=29)pop.setTouchModal(true);
        for(int i=0;i<choices.length;i++){final int k=i;String semantic=IconRegistry.semantic(choices[i]);boolean destructive=IconRegistry.destructive(semantic);int tint=destructive?a.design.error:a.design.text;LinearLayout row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(a.dp(48));row.setBackground(Design.interactive(android.graphics.Color.TRANSPARENT,0,a.dp(10),a.design.accent));
            row.setPaddingRelative(a.dp(8),0,a.dp(8),0);if(semantic!=null){Design.Icon icon=new Design.Icon(a,semantic,tint);icon.setFocusable(false);icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);row.addView(icon,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));}TextView label=a.label(choices[i],14);label.setTextColor(tint);label.setPadding(a.dp(4),a.dp(8),a.dp(8),a.dp(8));row.addView(label,new LinearLayout.LayoutParams(0,-2,1));row.setFocusable(true);row.setOnClickListener(v->{pop.dismiss();action.choose(k);});if(destructive){View separator=new View(a);separator.setBackgroundColor(a.design.border);list.addView(separator,new LinearLayout.LayoutParams(-1,a.dp(1)));}list.addView(row,HigControls.spaced(a,-1,-2,i>0));}
        int[] at=new int[2],origin=new int[2],inWindow=new int[2];anchor.getLocationOnScreen(at);host.getLocationOnScreen(origin);host.getLocationInWindow(inWindow);int gap=a.dp(8);int x=FluidLayout.clamp(at[0]+anchor.getWidth()-width,safe.left+gap,safe.right-width-gap);int below=at[1]+anchor.getHeight()+gap,above=at[1]-height-gap;int y=below+height<=safe.bottom-gap?below:above>=safe.top+gap?above:FluidLayout.clamp(below,safe.top+gap,safe.bottom-height-gap);pop.showAtLocation(host,Gravity.TOP|Gravity.LEFT,x-origin[0]+inWindow[0],y-origin[1]+inWindow[1]);if(header)editor.holdFor(pop,anchor);
        else pop.setOnDismissListener(()->{
            if(a.penPopup==pop)a.penPopup=null;
            if(anchor.isAttachedToWindow())anchor.requestFocus();
        });
        UiPerformance.anchored(a,panel,anchor);
    }
}
