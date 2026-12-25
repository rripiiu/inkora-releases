package com.inkora.app;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

/** The whole panel edits the pen that opened it, including its submenus. */
final class PenQuickPanel {
    private final MainActivity a;
    private PenTarget target;
    private Runnable refresh;
    private PenQuickPanel(MainActivity a,PenTarget target){this.a=a;this.target=target;}

    static void show(MainActivity a) { show(a, a.penTarget()); }

    static void show(MainActivity a, PenTarget target) {
        if(a.ink!=null)new PenQuickPanel(a,target).open();
    }

    private void open(){
        PenProfile pen = target.profile();
        int instrument = pen.brush;
        if (instrument == 3) { EraserSettings.show(a); return; }
        if (a.penPopup != null) a.penPopup.dismiss();

        LinearLayout form = a.vertical();
        a.pad(form, 12);

        LinearLayout header = a.horizontal();
        String title = a.tr("Pen Studio", "استوديو الأقلام");
        if (target.slot >= 0) title += " · " + (target.slot == 0
                ? a.tr("Pen 1", "القلم الأول") : a.tr("Pen 2", "القلم الثاني"));
        header.addView(a.heading(IconRegistry.label("PenTool", title), 19),
                new LinearLayout.LayoutParams(0,-2,1));

        TextView favorite = a.button(a.prefs.getBoolean("favorite."+instrument,false) ? "★" : "☆", () -> {});
        favorite.setContentDescription(a.tr("Toggle favorite", "تبديل المفضلة"));
        favorite.setOnClickListener(view -> {
            String favoriteKey="favorite."+target.profile().brush;
            boolean enabled = !a.prefs.getBoolean(favoriteKey,false);
            a.prefs.edit().putBoolean(favoriteKey,enabled).apply();
            favorite.setText(enabled ? "★" : "☆");
            a.refreshFavorites();
        });
        header.addView(favorite, new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));
        form.addView(header);

        ScrollView scroll = new ScrollView(a);
        scroll.addView(form);
        int w = Math.min(a.dp(410), a.getResources().getDisplayMetrics().widthPixels-a.dp(16));
        int h = Math.min(a.dp(560), a.getResources().getDisplayMetrics().heightPixels-a.dp(80));
        PopupWindow popup = new PopupWindow(scroll,w,h,true);
        a.penPopup = popup;

        HorizontalScrollView strip = new HorizontalScrollView(a);
        strip.setHorizontalScrollBarEnabled(false);
        BrushIndicator penRow = new BrushIndicator(a,strip);
        strip.addView(penRow);
        String[] names = a.penNames();
        View[] cards=new View[names.length];
        PenPreview[] samples=new PenPreview[names.length];
        Design.Icon[] nibs=new Design.Icon[names.length];
        for (int j = 0; j < names.length; j++) {
            if (j == 3) continue;
            final int brush = j;

            LinearLayout card = a.vertical();
            card.setGravity(Gravity.CENTER);
            cards[j]=card;
            card.setFocusable(true);
            card.setBackground(Design.interactive(a.design.secondary,0, a.dp(10), a.design.accent));
            Design.Icon nib = new Design.Icon(a,a.toolIcons.get(j).kind,a.design.text);
            nibs[j]=nib;
            nib.setFocusable(false);
            nib.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            nib.glyphScale = 1.2f;
            nib.inkColor = target.preview(j).color;
            card.addView(nib,new LinearLayout.LayoutParams(a.dp(46),a.dp(46)));
            TextView label = a.label(names[j],11);
            label.setMaxLines(2);
            label.setGravity(Gravity.CENTER);
            label.setMinLines(2);
            card.addView(label,new LinearLayout.LayoutParams(-1,-2));
            samples[j]=new PenPreview(a,target,j);
            card.addView(samples[j],new LinearLayout.LayoutParams(-1,a.dp(34)));
            LinearLayout.LayoutParams cardLayout = new LinearLayout.LayoutParams(a.dp(88),-2);
            cardLayout.setMarginEnd(a.dp(5));
            penRow.addView(card,cardLayout);
            card.setOnClickListener(v -> {
                if(target.profile().brush==brush)return;
                target=target.choose(brush);
                refresh.run();
                penRow.select(card,true);
            });
        }
        form.addView(strip);
        a.space(form,8);
        PenPreview preview = new PenPreview(a,target,instrument);
        form.addView(preview,new LinearLayout.LayoutParams(-1,a.dp(56)));
        a.space(form,8);

        form.addView(a.muted(IconRegistry.label("Thickness",a.tr("Stroke thickness","سماكة الخط")),13));
        LinearLayout widths = a.horizontal();
        form.addView(widths);
        QuickSlot[] slots = new QuickSlot[3];
        LinearLayout widthLabel = a.horizontal();
        widthLabel.addView(a.label(a.tr("Width","السماكة"),13),new LinearLayout.LayoutParams(0,a.dp(24),1));
        TextView widthValue = a.muted("",13);
        widthLabel.addView(widthValue);
        form.addView(widthLabel);
        HigControls.Slider widthSlider = new HigControls.Slider(a,a.design);
        widthSlider.setMax(79);
        Runnable renderWidth = () -> {
            float width = target.profile().width;
            widthValue.setText(String.format(Locale.US,"%.1f",width));
            widthSlider.valueHint=widthValue.getText().toString();
            widthSlider.setProgress(Math.max(0,Math.min(79,Math.round(width)-1)));
            for (QuickSlot slot : slots) {
                slot.chosen = Math.abs(slot.width-width)<.01f;
                slot.invalidate();
            }
            preview.invalidate();
        };
        for (int j = 0; j < slots.length; j++) {
            final int index = j;
            QuickSlot slot = new QuickSlot(a,a.design,false);
            slots[j] = slot;
            slot.width = a.quickWidth(target,j);
            slot.setContentDescription(a.tr("Thickness ","السماكة ")+slot.width);
            slot.setOnClickListener(v -> { target.edit(p -> p.width = slot.width); renderWidth.run(); });
            slot.setOnLongClickListener(v -> { popup.dismiss(); a.widthEditor(target,index); return true; });
            widths.addView(slot,new LinearLayout.LayoutParams(0,-2,1));
        }
        renderWidth.run();
        onProgress(widthSlider,n -> {
            target.edit(p -> p.width = n+1);
            renderWidth.run();
        });
        form.addView(widthSlider,new LinearLayout.LayoutParams(-1,a.dp(64)));

        LinearLayout opacity = a.horizontal();
        opacity.addView(a.label(IconRegistry.label("Blend",a.tr("Opacity","الشفافية")),14),
                new LinearLayout.LayoutParams(0,a.dp(32),1));
        TextView opacityValue = a.muted("",13);
        opacity.addView(opacityValue);
        form.addView(opacity);
        HigControls.Slider slider = new HigControls.Slider(a,a.design);
        slider.setMax(100);
        slider.setContentDescription(a.tr("Ink opacity","شفافية الحبر"));
        Runnable renderOpacity = () -> {
            int color = target.profile().color;
            int percent = Math.round(Color.alpha(color)*100/255f);
            slider.setProgress(percent);
            slider.gradient(color&0xffffff,color|0xff000000);
            opacityValue.setText(percent+"%");
            slider.valueHint=opacityValue.getText().toString();
            preview.invalidate();
        };
        renderOpacity.run();
        onProgress(slider,n -> {
            target.edit(p -> p.color = (p.color&0xffffff)|(Math.max(1,Math.round(n*255/100f))<<24));
            renderOpacity.run();
        });
        form.addView(slider,new LinearLayout.LayoutParams(-1,a.dp(64)));

        LinearLayout colors = a.horizontal();
        QuickSlot[] swatches = new QuickSlot[3];
        for (int j = 0; j < swatches.length; j++) {
            final int index = j;
            QuickSlot swatch = new QuickSlot(a,a.design,true);
            swatches[j] = swatch;
            swatch.color = a.quickColor(j,instrument);
            swatch.chosen = (swatch.color&0xffffff)==(pen.color&0xffffff);
            swatch.setContentDescription(a.tr("Pinned color ","اللون المثبت ")+(j+1));
            swatch.setOnClickListener(v -> {
                target.edit(p -> p.color = com.inkora.ink.QuickSettings.withColor(p.color,swatch.color));
                for (QuickSlot chip : swatches) { chip.chosen = chip.color == swatch.color; chip.invalidate(); }
                renderOpacity.run();
            });
            swatch.setOnLongClickListener(v -> { popup.dismiss(); a.colorPanel(target,index); return true; });
            colors.addView(swatch,new LinearLayout.LayoutParams(0,-2,1));
        }
        colors.addView(a.icon("palette",a.tr("Custom color","لون مخصص"),
                () -> { popup.dismiss(); a.colorPanel(target,-1); }));
        form.addView(colors);

        LinearLayout actions = new HigControls.ActionRow(a);
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0,-2,1);
        left.setMarginEnd(a.dp(12));
        actions.addView(a.button(a.tr("Presets","الإعدادات المحفوظة"),
                () -> { popup.dismiss(); a.presetMenu(target); }),left);
        actions.addView(a.button(a.tr("Advanced","متقدم"),
                () -> { popup.dismiss(); a.advancedPenPanel(target); }),new LinearLayout.LayoutParams(0,-2,1));
        form.addView(actions);
        a.space(form,16);
        form.addView(a.button(a.tr("Reset pen settings","إعادة ضبط القلم"),
                () -> a.dialog().setTitle(a.tr("Reset this pen?","إعادة ضبط هذا القلم؟"))
                        .setNegativeButton(a.tr("Cancel","إلغاء"),null)
                        .setPositiveButton(a.tr("Reset","إعادة ضبط"),(d,which) -> {
                            target.reset();
                            refresh.run();
                        }).show()));

        refresh=()->{
            PenProfile current=target.profile();
            favorite.setText(a.prefs.getBoolean("favorite."+current.brush,false)?"★":"☆");
            preview.showPen(target,current.brush);
            for(int j=0;j<cards.length;j++){
                if(cards[j]==null)continue;
                cards[j].setSelected(j==current.brush);
                nibs[j].tint=j==current.brush?a.design.accent:a.design.text;
                nibs[j].inkColor=target.preview(j).color;
                nibs[j].invalidate();
                samples[j].showPen(target,j);
            }
            for(int j=0;j<slots.length;j++){
                slots[j].width=a.quickWidth(target,j);
                slots[j].setContentDescription(a.tr("Thickness ","السماكة ")+slots[j].width);
                swatches[j].color=a.quickColor(j,current.brush);
                swatches[j].chosen=(swatches[j].color&0xffffff)==(current.color&0xffffff);
                swatches[j].invalidate();
            }
            renderWidth.run();
            renderOpacity.run();
        };
        refresh.run();
        strip.post(()->{if(popup.isShowing())penRow.select(cards[target.profile().brush],false);});
        popup.setOnDismissListener(()->{
            penRow.cancel();
            if(a.penPopup==popup)a.penPopup=null;
        });
        popup.setAnimationStyle(0);
        a.palmGuard.protect(popup);
        if (android.os.Build.VERSION.SDK_INT>=29) popup.setTouchModal(false);
        popup.setBackgroundDrawable(Design.popup(a.design,a.dp(18)));
        popup.setElevation(UiPerformance.high(a)?0:a.dp(5));
        popup.setOutsideTouchable(true);
        View anchor = a.toolIcons.get(instrument);
        if (a.floatingTools != null) a.floatingTools.showBeside(popup,target.slot);
        else if (anchor.isShown()) popup.showAsDropDown(anchor,0,a.dp(4),Gravity.START);
        else popup.showAtLocation(a.root,Gravity.CENTER,0,0);
        if(a.floatingTools==null)UiPerformance.anchored(a,scroll,anchor);
    }

    private static void tracking(SeekBar bar,boolean value){
        if(bar instanceof HigControls.Slider){
            ((HigControls.Slider)bar).trackingValue=value;
            bar.invalidate();
        }
    }
    static void onProgress(SeekBar bar, java.util.function.IntConsumer change) {
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onStartTrackingTouch(SeekBar s) {tracking(s,true);}
            public void onStopTrackingTouch(SeekBar s) {tracking(s,false);}
            public void onProgressChanged(SeekBar s,int value,boolean user) {
                if (user) change.accept(value);
            }
        });
    }
}
