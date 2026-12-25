package com.inkora.app;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.content.SharedPreferences;
import java.util.*;

final class Appearance {
 static final int[] backgrounds={0xff000000,0xff171719,0xff101722,0xff1c1714,0xff101a16,0xff191721,0xfff5f0e6,0xfff7f8fa};
 static final int[] tones={0xffeab308,0xffc4c4c8,0xff609bff,0xffd6aa7b,0xff64c69a,0xffb59af5,0xff986b43,0xff3478f6};
 static final int[] swatches={0xffeab308,0xffff8278,0xff77ce96,0xff72a7f7,0xffb69af5,0xff47c8ba,0xffe982a4,0xffff9d52};
 final MainActivity a;final SharedPreferences p;final Design d;final LinearLayout root;
 Appearance(SettingsScreen s){a=s.a;p=a.prefs;d=a.design;root=s.detail;}
 String t(String en,String ar){return a.tr(en,ar);}
 int dp(float x){return a.dp(x);}
 void apply(int mode,int bg,int accent){p.edit().putInt("mode",mode).putInt("preset.bg",bg).putInt("accent",accent).apply();a.settings();}
 static void accent(MainActivity a,int color){
    LinkedHashSet<String> history=new LinkedHashSet<>();history.add(""+color);
    for(String h:a.prefs.getString("recent.colors","").split(","))if(!h.isEmpty()&&history.size()<8)history.add(h);
    a.prefs.edit().putString("recent.colors",String.join(",",history)).putInt("accent",color).apply();a.settings();
 }
 void render(){
    root.addView(a.heading(a.localized(R.string.minimal_theme_0),20));a.space(root,12);
    String[] names={a.localized(R.string.minimal_system_1),a.localized(R.string.minimal_light_2),a.localized(R.string.minimal_dark_3),"AMOLED"};
    int count=a.getResources().getConfiguration().screenWidthDp>=930?4:2;
    LinearLayout row=null;
    for(int i=0;i<4;i++){
        int mode=i;if(i%count==0){row=a.horizontal();root.addView(row);a.space(root,12);}
        LinearLayout card=a.vertical();boolean on=p.getInt("mode",0)==mode;
        View preview=new View(a){
            final Paint pen=new Paint(3);
            void panel(Canvas c,boolean night){
                float w=getWidth(),h=getHeight();int fg=night?0xffe9e9eb:0xff303033;
                pen.setColor(night?(mode==3?Color.BLACK:Design.DARK_BACKGROUND):0xfffbfbfc);c.drawPaint(pen);
                pen.setColor(fg);pen.setTextSize(dp(10));c.drawText("INKORA",w*.1f,h*.17f,pen);
                for(int k=0;k<5;k++)c.drawCircle(w*.105f,h*(.3f+k*.135f),dp(2),pen);
                for(int k=0;k<6;k++){
                    float x=w*(.23f+k%3*.245f),y=h*(.28f+k/3*.34f);
                    pen.setColor(swatches[new int[]{1,0,2,3,4,7}[k]]);
                    c.drawRoundRect(x,y,x+w*.165f,y+h*.265f,dp(3),dp(3),pen);
                }
            }
            protected void onMeasure(int w,int h){int x=MeasureSpec.getSize(w);setMeasuredDimension(x,Math.round(x*.85f));}
            protected void onDraw(Canvas c){
                panel(c,mode>=2);
                if(mode==0){Path triangle=new Path();triangle.moveTo(getWidth()*.76f,0);triangle.lineTo(getWidth(),0);triangle.lineTo(getWidth(),getHeight());triangle.lineTo(getWidth()*.25f,getHeight());triangle.close();c.save();c.clipPath(triangle);panel(c,true);c.restore();}
                if(on){pen.setColor(Design.readable(d.button,mode==1?Color.BLACK:Color.WHITE,3,mode==1?Color.WHITE:Color.BLACK));pen.setTextSize(dp(18));c.drawText("✓",getWidth()*.79f,getHeight()*.2f,pen);}
            }
        };
        android.graphics.drawable.GradientDrawable border=Design.rounded(0,on?d.accent:d.border,dp(12));border.setStroke(dp(on?2:1),on?d.accent:d.border);
        preview.setBackground(Design.rounded(d.surface,0,dp(12)));preview.setClipToOutline(true);preview.setForeground(border);
        card.addView(preview);a.space(card,8);
        TextView name=a.label(names[i],15);name.setGravity(Gravity.CENTER);name.setTextColor(on?d.accent:d.text);card.addView(name);
        card.setSelected(on);card.setOnClickListener(v->apply(mode,0,p.getInt("accent",0)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(i%count>0)lp.setMarginStart(dp(16));row.addView(card,lp);
    }
    a.space(root,16);root.addView(a.heading(a.localized(R.string.accent_color),20));a.space(root,12);
    HorizontalScrollView strip=new HorizontalScrollView(a);LinearLayout palette=a.horizontal();strip.addView(palette);root.addView(strip);
    for(int i=0;i<=swatches.length;i++){
        int value=i==swatches.length?0:swatches[i];boolean on=value==d.button;
        View chip=new View(a){
            final Paint paint=new Paint(3);
            protected void onDraw(Canvas c){
                float x=getWidth()/2f;
                if(on){paint.setColor(d.text);c.drawCircle(x,x,dp(22),paint);paint.setColor(d.bg);c.drawCircle(x,x,dp(21),paint);}
                if(value==0)paint.setShader(new SweepGradient(x,x,new int[]{Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED},null));
                else paint.setColor(value);
                c.drawCircle(x,x,dp(19),paint);
                if(on){paint.setColor(d.onButton);paint.setTextSize(dp(20));paint.setTextAlign(Paint.Align.CENTER);c.drawText("✓",x,x+dp(7),paint);}
            }
        };
        chip.setContentDescription(value==0?a.localized(R.string.minimal_custom_color_4):String.format(Locale.ROOT,"#%06X",value&0xffffff));chip.setSelected(on);
        chip.setOnClickListener(v->{if(value==0)new AccentPicker(a).show();else accent(a,value);});
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(48),dp(48));lp.setMarginEnd(dp(12));palette.addView(chip,lp);
    }
    a.space(root,16);a.settingRow(root,a.localized(R.string.minimal_saved_themes_5),"",this::gallery);
    String floating=t("Floating surfaces","الأسطح العائمة");
    String[] surfaces={t("Solid","معتمة"),t("Soft blur","ضبابية خفيفة")};
    int current=GlassMode.forDevice(p.getString(GlassMode.PREFERENCE,null),31)==GlassMode.FROSTED?1:0;
    a.settingRow(root,floating,surfaces[current],()->a.dialog().setTitle(floating)
        .setSingleChoiceItems(surfaces,current,(dialog,choice)->{
            p.edit().putString(GlassMode.PREFERENCE,choice==1?"frosted":"solid").apply();
            dialog.dismiss();
            a.settings();
        }).setNegativeButton(t("Cancel","إلغاء"),null).show());
    Switch transparency=HigControls.toggle(a,d);
    transparency.setText(t("Reduce transparency","تقليل الشفافية"));
    transparency.setTextColor(d.text);
    transparency.setChecked(p.getBoolean(GlassMode.REDUCE_TRANSPARENCY,false));
    transparency.setOnCheckedChangeListener((v,on)->p.edit().putBoolean(GlassMode.REDUCE_TRANSPARENCY,on).apply());
    if(d.dark){
        transparency.setPaddingRelative(dp(16),0,dp(16),0);
        transparency.setBackground(Design.interactive(d.surface,0,dp(12),d.accent));
    }
    root.addView(transparency);

    Switch reduce=HigControls.toggle(a,d);reduce.setText(a.localized(R.string.minimal_reduce_motion_6));reduce.setChecked(p.getInt("motion.mode",0)!=0);
    reduce.setOnCheckedChangeListener((v,on)->p.edit().putInt("motion.mode",on?1:0).apply());root.addView(reduce);
    String[] modes={a.localized(R.string.minimal_auto_7),a.localized(R.string.minimal_balanced_8),a.localized(R.string.minimal_lightweight_9)};
    int profile=UiPerformance.profile(a);
    String perf=a.localized(R.string.minimal_performance_mode_10);
    a.settingRow(root,perf,modes[profile==0?0:profile==2?1:2],()->a.menu(perf,modes,i->{p.edit().putInt("performance.graphite",new int[]{0,2,3}[i]).apply();a.settings();}));
    String corners=a.localized(R.string.minimal_corners_11);String[] shapes={a.localized(R.string.minimal_compact_12),a.localized(R.string.minimal_balanced_13),a.localized(R.string.minimal_rounded_14)};
    a.settingRow(root,corners,shapes[p.getInt("shape",1)],()->a.menu(corners,shapes,i->{p.edit().putInt("shape",i).apply();a.settings();}));
    String hold=a.localized(R.string.minimal_hold_add_button_15);
    String[] actions={a.localized(R.string.library_new_note),a.localized(R.string.library_new_folder),a.localized(R.string.library_import_pdf),a.localized(R.string.split_title),a.localized(R.string.minimal_quick_actions_16)};
    a.settingRow(root,hold,actions[p.getInt("fab.hold",4)],()->a.menu(hold,actions,i->{p.edit().putInt("fab.hold",i).apply();a.settings();}));
    a.settingRow(root,a.localized(R.string.minimal_all_creation_tools_17),"",a::creation);
 }
 void gallery(){
    String[] presets=a.localized(R.string.minimal_pure_amoled_graphite_midnight_espresso_fores_18).split("[|]");
    ArrayList<String> labels=new ArrayList<>(Arrays.asList(presets));
    labels.add(a.localized(R.string.minimal_save_current_theme_19));labels.add(a.localized(R.string.minimal_recent_and_favorite_colors_20));labels.add(a.localized(R.string.minimal_restore_defaults_21));
    for(String key:p.getAll().keySet())if(key.startsWith("theme.user."))labels.add(key.substring(11));
    a.menu(a.localized(R.string.minimal_theme_gallery_22),labels.toArray(new String[0]),i->{
        if(i<8)apply(i==0?3:i<6?2:1,backgrounds[i],tones[i]);
        else if(i==8)save("");
        else if(i==9)recent();
        else if(i==10)apply(0,0,0);
        else{
            String name=labels.get(i),key="theme.user."+name;
            a.menu(name,new String[]{a.localized(R.string.minimal_apply_23),a.localized(R.string.minimal_replace_with_current_and_rename_24),a.localized(R.string.minimal_delete_25)},j->{
                if(j==0){String[] data=p.getString(key,"").split(",");if(data.length==3)apply(Integer.parseInt(data[0]),Integer.parseInt(data[1]),Integer.parseInt(data[2]));}
                if(j==1)save(name);
                if(j==2)a.dialog().setTitle(name).setPositiveButton(a.localized(R.string.minimal_delete_25),(v,w)->p.edit().remove(key).apply()).setNegativeButton(a.localized(R.string.minimal_cancel_26),null).show();
            });
        }
    });
 }
 void save(String old){
    EditText field=HigControls.field(a,d);field.setText(old);
    a.dialog().setTitle(a.localized(R.string.minimal_theme_name_27)).setView(field).setPositiveButton(a.localized(R.string.minimal_save_28),(v,w)->{
        String name=field.getText().toString().trim();if(name.isEmpty())return;
        p.edit().remove("theme.user."+old).putString("theme.user."+name,p.getInt("mode",0)+","+p.getInt("preset.bg",0)+","+d.button).apply();
    }).setNegativeButton(a.localized(R.string.minimal_cancel_26),null).show();
 }
 void recent(){
    Set<String> favorites=new LinkedHashSet<>(p.getStringSet("favorite.colors",Collections.emptySet()));
    LinkedHashSet<String> all=new LinkedHashSet<>(favorites);all.add(""+d.button);all.addAll(Arrays.asList(p.getString("recent.colors","").split(",")));all.remove("");
    ArrayList<String> keys=new ArrayList<>(all);String[] labels=new String[keys.size()];
    for(int i=0;i<keys.size();i++)labels[i]=(favorites.contains(keys.get(i))?"★ ":"")+String.format(Locale.ROOT,"#%06X",Integer.parseInt(keys.get(i))&0xffffff);
    a.menu(a.localized(R.string.minimal_colors_29),labels,i->{String k=keys.get(i);a.menu(labels[i],new String[]{a.localized(R.string.minimal_apply_23),a.localized(R.string.minimal_toggle_favorite_30)},j->{
        if(j==0)accent(a,Integer.parseInt(k));else{if(!favorites.remove(k))favorites.add(k);p.edit().putStringSet("favorite.colors",favorites).apply();}
    });});
 }
}
