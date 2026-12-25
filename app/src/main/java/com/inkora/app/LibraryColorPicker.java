package com.inkora.app;

import android.graphics.Color;
import android.view.*;
import android.widget.*;

/** Simple visual swatches, with optional HSV controls for any opaque color. */
final class LibraryColorPicker {
    private static final int[] COLORS={
        0xff15181d,0xff424955,0xff8e99a8,0xffd6d5d1,0xfff5eee2,0xfffafafa,
        0xff663448,0xffb74c62,0xffe38495,0xffc86c36,0xffe4aa58,0xfff5d88b,
        0xff254838,0xff4d8969,0xff83b892,0xff236c72,0xff64adb0,0xffa6dad8,
        0xff243a63,0xff476db4,0xff85a9e4,0xff654f88,0xffa78bd4,0xffd7c2ef
    };
    static void show(MainActivity a,String title,int initial,MainActivity.ColorAction action){
        LinearLayout form=a.vertical();a.pad(form,8);
        final float[] hsv=new float[3];Color.colorToHSV(initial|0xff000000,hsv);
        final int[] current={initial|0xff000000};final boolean[] changing={false};
        View preview=new View(a);form.addView(preview,new LinearLayout.LayoutParams(-1,a.dp(48)));
        QuickSlot[] swatches=new QuickSlot[COLORS.length];SeekBar[] sliders=new SeekBar[3];
        Runnable refresh=()->{current[0]=Color.HSVToColor(hsv);preview.setBackground(Design.rounded(current[0],a.design.border,a.dp(10)));for(QuickSlot q:swatches)if(q!=null){q.chosen=q.color==current[0];q.invalidate();}};
        for(int i=0;i<COLORS.length;i+=6){LinearLayout row=a.horizontal();for(int j=i;j<i+6;j++){final int c=COLORS[j];QuickSlot v=new QuickSlot(a,a.design,true);v.color=c;v.setContentDescription(String.format("#%06X",c&0xffffff));swatches[j]=v;v.setOnClickListener(w->{changing[0]=true;Color.colorToHSV(c,hsv);sliders[0].setProgress(Math.round(hsv[0]));sliders[1].setProgress(Math.round(hsv[1]*100));sliders[2].setProgress(Math.round(hsv[2]*100));changing[0]=false;refresh.run();});row.addView(v,new LinearLayout.LayoutParams(0,a.dp(48),1));}form.addView(row);}
        form.addView(a.heading(a.tr("Fine tune","ضبط اللون"),14));
        String[] labels={a.tr("Hue","درجة اللون"),a.tr("Saturation","التشبع"),a.tr("Brightness","السطوع")};
        for(int i=0;i<3;i++){final int k=i;form.addView(a.muted(labels[i],13));SeekBar bar=new HigControls.Slider(a,a.design);sliders[i]=bar;bar.setMax(i==0?359:100);bar.setProgress(Math.round(hsv[i]*(i==0?1:100)));bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int value,boolean user){if(changing[0])return;hsv[k]=k==0?value:value/100f;refresh.run();}});form.addView(bar,new LinearLayout.LayoutParams(-1,a.dp(40)));}
        refresh.run();a.dialog().setTitle(title).setView(form).setPositiveButton(IconRegistry.label("Check",a.tr("Apply","تطبيق")),(d,i)->action.apply(current[0])).setNegativeButton(IconRegistry.label("X",a.tr("Cancel","إلغاء")),null).show();
    }
}
