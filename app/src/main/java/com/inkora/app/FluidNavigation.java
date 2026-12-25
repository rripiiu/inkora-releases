package com.inkora.app;

import android.graphics.Color;
import android.view.*;
import android.widget.*;

/** Shared native library navigation; editor never creates this component. */
final class FluidNavigation {
    static final String[] KEYS={"home","folders","study"};
    static final String[] GLYPHS={"home","folder","study"};
    static String title(MainActivity a,String key){switch(key){case "home":return a.tr("Home","الرئيسية");case "folders":return a.tr("Folders","المجلدات");case "study":return a.tr("Study","الدراسة");case "favorites":return a.tr("Favorites","المفضلة");case "trash":return a.tr("Trash","المحذوفات");case "settings":return a.tr("Settings","الإعدادات");default:return a.tr("More","المزيد");}}
    static boolean rail(MainActivity a){return false;}
    static boolean expanded(MainActivity a){return a.prefs.getBoolean("fluid.rail.expanded",true);}
    static int reserved(MainActivity a){return rail(a)?FluidLayout.railWidth(expanded(a))+24:0;}
    static void go(MainActivity a,String key){if(key.equals("study")){if(!a.studyVisible)new StudyHub(a).open();}else if(key.equals("settings")){if(!a.inSettings||a.studyVisible)a.settings();}else a.selectSection(key);}
    static boolean chosen(String active,String key){return active.equals(key)||key.equals("folders")&&(active.equals("favorites")||active.equals("trash"));}
    static void more(MainActivity a,View anchor){FluidMenus.show(a,anchor,a.tr("More","المزيد"),new String[]{IconRegistry.label("Star",title(a,"favorites")),IconRegistry.label("Trash2",title(a,"trash")),IconRegistry.label("Settings",title(a,"settings"))},i->go(a,new String[]{"favorites","trash","settings"}[i]));}
    static LinearLayout cell(MainActivity a,String key,String glyph,boolean vertical,boolean labels,String active){LinearLayout r=vertical?a.vertical():a.horizontal();r.setGravity(Gravity.CENTER);r.setMinimumHeight(a.dp(FluidLayout.TOUCH));boolean select=chosen(active,key);r.setSelected(select);r.setBackground(selection(a,select,vertical));Design.Icon icon=new Design.Icon(a,glyph,select?a.design.accent:a.design.muted);icon.glyphScale=vertical?1.5f:1;icon.setFocusable(false);icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);r.addView(icon,new LinearLayout.LayoutParams(a.dp(vertical?36:48),a.dp(vertical?32:48)));TextView label=a.label(title(a,key),vertical?12:14);label.setMaxLines(vertical?2:1);label.setGravity(vertical?Gravity.CENTER:Gravity.CENTER_VERTICAL|Gravity.START);label.setTextColor(select?a.design.accent:a.design.text);r.addView(label,new LinearLayout.LayoutParams(vertical?-1:0,vertical?-2:a.dp(48),vertical?0:1));label.setVisibility(labels?View.VISIBLE:View.GONE);r.setContentDescription(title(a,key));r.setTooltipText(title(a,key));r.setFocusable(true);r.setOnClickListener(v->{if(key.equals("more"))more(a,r);else go(a,key);});return r;}
    private static android.graphics.drawable.Drawable selection(MainActivity a,boolean active,boolean vertical){
        return new android.graphics.drawable.InsetDrawable(Design.interactive(
            active?a.design.accentSoft:Color.TRANSPARENT,0,a.dp(13),a.design.accent),a.dp(vertical?2:0),0,a.dp(vertical?2:0),0);
    }
    static void bottom(MainActivity a){if(a.book!=null&&!a.inSettings)return;String active=a.studyVisible?"study":a.inSettings?"settings":a.section;LinearLayout bar=a.horizontal();bar.setGravity(Gravity.CENTER);int pad=a.dp(FluidLayout.PILL_PADDING);bar.setPadding(pad,pad,pad,pad);bar.setBackground(Design.material(a.design,a.dp(32)));for(int k=0;k<KEYS.length;k++){
            String key=KEYS[k];LinearLayout item=cell(a,key,GLYPHS[k],true,true,active);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            lp.setMargins(a.dp(2),0,a.dp(2),0);bar.addView(item,lp);a.bottomRows.put(key,item);
        }
        int width=Math.max(a.dp(172),Math.min(a.dp(408),a.getResources().getDisplayMetrics().widthPixels-a.dp(144)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(width,a.dp(FluidLayout.navHeight(a.getResources().getConfiguration().fontScale)));
        p.gravity=Gravity.CENTER_HORIZONTAL;p.setMargins(a.dp(8),a.dp(4),a.dp(8),a.dp(8));a.root.addView(bar,p);
    }
    static void drawer(MainActivity a){
        String[] buttons=new String[KEYS.length];
        for(int i=0;i<KEYS.length;i++)buttons[i]=title(a,KEYS[i]);
        a.menu(a.tr("Library navigation","تنقّل المكتبة"),buttons,i->go(a,KEYS[i]));
    }
    static void side(MainActivity a,LinearLayout shell,String active){ScrollView scroll=new ScrollView(a);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);LinearLayout content=a.vertical();content.setPadding(a.dp(4),a.dp(8),a.dp(4),a.dp(8));content.setBackground(Design.material(a.design,a.dp(24)));scroll.addView(content);boolean open=expanded(a);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(a.dp(FluidLayout.railWidth(open)),-1);p.setMargins(0,a.dp(12),0,a.dp(12));p.setMarginStart(a.dp(12));shell.addView(scroll,p);Design.Icon toggle=a.icon(open?"PanelRightClose":"PanelRightOpen",a.tr("Expand or collapse navigation","توسيع أو طي التنقل"),()->{});content.addView(toggle,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));toggle.setOnClickListener(v->{boolean next=!expanded(a);a.prefs.edit().putBoolean("fluid.rail.expanded",next).apply();renderRail(a,content,toggle,scroll,next,a.studyVisible?"study":a.inSettings?"settings":a.section);if(a.libraryItems!=null)a.fillLibrary();});renderRail(a,content,toggle,scroll,open,active);}
    static void renderRail(MainActivity a,LinearLayout content,Design.Icon toggle,ScrollView scroll,boolean open,String active){while(content.getChildCount()>1)content.removeViewAt(1);toggle.kind=open?"PanelRightClose":"PanelRightOpen";toggle.invalidate();a.sidebarRows.clear();for(int i=0;i<KEYS.length;i++){LinearLayout item=cell(a,KEYS[i],GLYPHS[i],false,open,active);content.addView(item,new LinearLayout.LayoutParams(-1,a.dp(48)));a.space(content,4);a.sidebarRows.put(KEYS[i],item);}ViewGroup.LayoutParams p=scroll.getLayoutParams();int target=a.dp(FluidLayout.railWidth(open));Object old=scroll.getTag();if(old instanceof android.animation.ValueAnimator)((android.animation.ValueAnimator)old).cancel();if(scroll.isAttachedToWindow()&&scroll.getWidth()>0&&scroll.getWidth()!=target&&UiPerformance.motion(a)){android.animation.ValueAnimator motion=android.animation.ValueAnimator.ofInt(scroll.getWidth(),target);scroll.setTag(motion);motion.setDuration(UiPerformance.duration(a,FluidLayout.EXPAND));motion.addUpdateListener(v->{if(!scroll.isAttachedToWindow()){v.cancel();return;}p.width=(int)v.getAnimatedValue();scroll.setLayoutParams(p);});motion.start();}else{p.width=target;scroll.setLayoutParams(p);}}
    static void refresh(MainActivity a,String active){for(java.util.Map<String,LinearLayout> rows:java.util.Arrays.asList(a.sidebarRows,a.bottomRows))for(java.util.Map.Entry<String,LinearLayout> e:rows.entrySet()){boolean s=chosen(active,e.getKey());LinearLayout row=e.getValue();row.setSelected(s);row.setBackground(selection(a,s,row.getOrientation()==LinearLayout.VERTICAL));((Design.Icon)row.getChildAt(0)).tint=s?a.design.accent:a.design.muted;row.getChildAt(0).invalidate();((TextView)row.getChildAt(1)).setTextColor(s?a.design.accent:a.design.text);}}
}
