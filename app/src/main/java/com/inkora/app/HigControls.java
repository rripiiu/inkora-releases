package com.inkora.app;

import android.app.Dialog;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Native semantics with INKORA's shared materials, spacing and control geometry. */
final class HigControls {
    static ProgressBar progress(MainActivity a){
        ProgressBar p=new ProgressBar(a);
        p.setIndeterminateTintList(ColorStateList.valueOf(a.design.accent));
        return p;
    }
    // Normalize adjacent native actions and fields without resizing thumbnails or custom editor canvases.
    static void spaceControls(View root){
        if(!(root instanceof LinearLayout))return;
        LinearLayout group=(LinearLayout)root;
        boolean across=group.getOrientation()==LinearLayout.HORIZONTAL;
        View last=null;
        for(int i=0;i<group.getChildCount();i++){
            View child=group.getChildAt(i);
            spaceControls(child);
            if(child.getVisibility()==View.GONE)continue;
            if(!(child instanceof EditText || child instanceof TextView&&child.isClickable())){
                last=null;continue;
            }
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)child.getLayoutParams();
            int min=dp(child.getContext(),Design.TOUCH);
            child.setMinimumHeight(Math.max(min,child.getMinimumHeight()));
            if(lp.height>0&&lp.height<=min)lp.height=-2;
            if(last!=null){
                int gap=dp(child.getContext(),Design.COMPACT);
                LinearLayout.LayoutParams before=(LinearLayout.LayoutParams)last.getLayoutParams();
                if(across){
                    lp.setMarginStart(Math.max(lp.getMarginStart(),gap-before.getMarginEnd()));
                    if(lp.width==-1||before.width==-1){
                        lp.width=before.width=0;lp.weight=before.weight=1;
                    }
                }else lp.topMargin=Math.max(lp.topMargin,gap-before.bottomMargin);
            }
            last=child;
        }
    }
    static int dp(Context c,float n){return Math.round(c.getResources().getDisplayMetrics().density*n);}
    static void textAction(TextView label,Design design,int fill,int border,int text,Runnable action){
        Context c=label.getContext();
        label.setBackground(Design.interactive(fill,fill==design.button?design.buttonEdge:border,dp(c,design.shape(c,12)),design.accent));
        // Background drawables can replace View padding. Set text insets after the background.
        label.setPaddingRelative(dp(c,16),dp(c,8),dp(c,16),dp(c,8));
        label.setMinHeight(dp(c,fill==design.button?52:FluidLayout.TOUCH));
        label.setMinWidth(dp(c,FluidLayout.TOUCH));
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(false);label.setHorizontallyScrolling(false);
        label.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},
            new int[]{design.disabled,text}));
        label.setFocusable(true);label.setOnClickListener(v->action.run());
    }
    static LinearLayout.LayoutParams spaced(Context c,int width,int height,boolean separated){
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(width,height);
        if(separated)params.topMargin=dp(c,Design.COMPACT);
        return params;
    }
    static class Slider extends SeekBar {
        final Design d;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);int gradientStart=0,gradientEnd=0;boolean gradient,trackingValue;
        String valueHint;
        Slider(Context c,Design d){super(c);this.d=d;setMinimumHeight(dp(c,48));setPadding(dp(c,14),0,dp(c,14),0);GradientDrawable thumb=Design.rounded(Color.WHITE,d.border,dp(c,12));thumb.setSize(dp(c,24),dp(c,24));setThumb(thumb);setThumbOffset(dp(c,12));setSplitTrack(false);}
        void gradient(int start,int end){gradient=true;gradientStart=start;gradientEnd=end;invalidate();}
        @Override protected synchronized void onDraw(Canvas c){float left=getPaddingLeft(),right=getWidth()-getPaddingRight(),y=getHeight()/2f,h=dp(getContext(),7),fraction=getMax()==0?0:getProgress()/(float)getMax();boolean rtl=getLayoutDirection()==LAYOUT_DIRECTION_RTL;float x=left+(right-left)*(rtl?1-fraction:fraction);p.setStyle(Paint.Style.FILL);p.setColor(d.controlTrack);c.drawRoundRect(left,y-h/2,right,y+h/2,h/2,h/2,p);if(gradient){p.setShader(new LinearGradient(left,y,right,y,rtl?gradientEnd:gradientStart,rtl?gradientStart:gradientEnd,Shader.TileMode.CLAMP));c.drawRoundRect(left,y-h/2,right,y+h/2,h/2,h/2,p);p.setShader(null);}else{p.setColor(d.accent);c.drawRoundRect(rtl?x:left,y-h/2,rtl?right:x,y+h/2,h/2,h/2,p);}float r=dp(getContext(),11);p.setColor(d.border);c.drawCircle(x,y+dp(getContext(),1),r+dp(getContext(),1),p);p.setColor(Color.WHITE);c.drawCircle(x,y,r,p);
            if(trackingValue&&valueHint!=null){
                float half=dp(getContext(),21),h2=dp(getContext(),10);
                float center=Math.max(half,Math.min(getWidth()-half,x));
                float cy=Math.max(h2,y-r-h2-dp(getContext(),3));
                p.setColor(d.floating);
                c.drawRoundRect(center-half,cy-h2,center+half,cy+h2,h2,h2,p);
                p.setColor(d.text);p.setTextSize(dp(getContext(),11));p.setTextAlign(Paint.Align.CENTER);
                c.drawText(valueHint,center,cy-(p.ascent()+p.descent())/2,p);
                p.setTextAlign(Paint.Align.LEFT);
            }
        }
    }
    static Switch toggle(Context c,Design d){Switch s=new SquashSwitch(c);s.setTextColor(d.text);s.setTextSize(15);s.setMinHeight(dp(c,48));s.setShowText(false);s.setSwitchMinWidth(dp(c,48));s.setSwitchPadding(dp(c,10));s.setSplitTrack(false);GradientDrawable thumb=((SquashSwitch)s).thumb;thumb.setColor(Color.WHITE);thumb.setCornerRadius(dp(c,11));thumb.setSize(dp(c,22),dp(c,22));s.setThumbDrawable(thumb);StateListDrawable track=new StateListDrawable();GradientDrawable on=Design.rounded(d.accent,0,dp(c,16)),off=Design.rounded(d.secondary,d.border,dp(c,16));on.setSize(dp(c,48),dp(c,28));off.setSize(dp(c,48),dp(c,28));track.addState(new int[]{android.R.attr.state_checked},on);track.addState(new int[]{},off);s.setTrackDrawable(track);s.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{d.accent,d.secondary}));s.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{d.accentText,d.muted}));return s;}
    private static final class SquashSwitch extends Switch {
        float squeeze=1;
        android.animation.ValueAnimator movement;
        final GradientDrawable thumb=new GradientDrawable(){
            @Override public void draw(Canvas canvas){
                Rect bounds=getBounds();
                int save=canvas.save();
                canvas.scale(squeeze,1+(1-squeeze)*.35f,bounds.exactCenterX(),bounds.exactCenterY());
                super.draw(canvas);
                canvas.restoreToCount(save);
            }
        };
        SquashSwitch(Context context){super(context);}
        @Override public boolean performClick(){
            boolean before=isChecked();
            boolean handled=super.performClick();
            if(before!=isChecked()&&getContext() instanceof MainActivity
                    &&UiPerformance.motion((MainActivity)getContext())){
                if(movement!=null)movement.cancel();
                movement=android.animation.ValueAnimator.ofFloat(squeeze,.84f,1);
                movement.setDuration(145);
                movement.addUpdateListener(value->{squeeze=(float)value.getAnimatedValue();invalidate();});
                movement.start();
            }else{
                jumpDrawablesToCurrentState();
            }
            return handled;
        }
        @Override protected void onDetachedFromWindow(){
            if(movement!=null)movement.cancel();
            squeeze=1;
            super.onDetachedFromWindow();
        }
    }

    static EditText field(Context c,Design d){EditText e=new EditText(c);e.setTextColor(d.text);e.setHintTextColor(d.muted);e.setTextSize(16);e.setPadding(dp(c,12),dp(c,10),dp(c,12),dp(c,10));e.setMinHeight(dp(c,48));e.setBackground(Design.interactive(d.input,d.border,dp(c,d.shape(c,12)),d.accent));
        if(c instanceof MainActivity){
            // setSingleLine resets TextView's line-based minimum, so retain a View-level touch target.
            e.setMinimumHeight(dp(c,48));
            e.setMinimumWidth(dp(c,48));
            e.setPaddingRelative(dp(c,12),dp(c,10),dp(c,12),dp(c,10));
        }
        return e;}
    static final class BoundedScroll extends ScrollView {int limit;BoundedScroll(Context c,int h){super(c);limit=h;setFillViewport(false);}protected void onMeasure(int w,int h){super.onMeasure(w,MeasureSpec.makeMeasureSpec(Math.min(limit,MeasureSpec.getSize(h)==0?limit:MeasureSpec.getSize(h)),MeasureSpec.AT_MOST));}}
    /** Dialog actions wrap as a group at large system fonts or in a narrow window. */
    static final class ActionRow extends LinearLayout {
        ActionRow(Context c) { super(c); }
        @Override protected void onMeasure(int w, int h) {
            int available = MeasureSpec.getSize(w) - getPaddingLeft() - getPaddingRight();
            boolean stack = getChildCount() > 1 && (available < dp(getContext(), 280)
                || getResources().getConfiguration().fontScale >= 1.35f);
            if (!stack && getChildCount() > 1) {
                int ideal = dp(getContext(), 12);
                for (int i=0; i<getChildCount(); i++) {
                    View child=getChildAt(i);
                    if (child instanceof TextView) {
                        TextView text=(TextView)child;
                        ideal+=(int)Math.ceil(text.getPaint().measureText(text.getText().toString()))
                            +child.getPaddingStart()+child.getPaddingEnd();
                    }
                }
                stack=ideal>available;
            }
            int orientation=stack?VERTICAL:HORIZONTAL;
            if (getOrientation()!=orientation) setOrientation(orientation);
            for (int i=0;i<getChildCount();i++) {
                LayoutParams p=(LayoutParams)getChildAt(i).getLayoutParams();
                p.width=stack?LayoutParams.MATCH_PARENT:0;
                p.height=LayoutParams.WRAP_CONTENT;
                p.weight=stack?0:1;
                p.topMargin=stack&&i>0?dp(getContext(),12):0;
                p.setMarginStart(!stack&&i>0?dp(getContext(),12):0);
            }
            super.onMeasure(w,h);
        }
    }

    static final class Builder {
        final Context c;
        final Design d;
        final boolean rtl;
        String title="",message="",positive,negative;
        View body;
        String[] rows;
        int selected=-2;
        int preferredWidth=440;
        boolean[] checked;
        boolean focusField, destructive;
        DialogInterface.OnClickListener onRow,onPositive,onNegative;
        DialogInterface.OnMultiChoiceClickListener onMulti;
        java.util.function.BooleanSupplier validation;
        Builder(Context c,Design d,boolean rtl){this.c=c;this.d=d;this.rtl=rtl;}
        Builder setTitle(CharSequence s){title=s.toString();return this;}
        Builder setMessage(CharSequence s){message=s.toString();return this;}
        Builder setView(View view){body=view;return this;}
        Builder wide(){preferredWidth=600;return this;}
        Builder focusField(){focusField=true;return this;}
        Builder destructive(){destructive=true;return this;}
        Builder validate(java.util.function.BooleanSupplier check){validation=check;return this;}
        Builder setItems(String[] s,DialogInterface.OnClickListener listener){rows=s;onRow=listener;selected=-2;return this;}
        Builder setSingleChoiceItems(String[] s,int choice,DialogInterface.OnClickListener listener){rows=s;selected=choice;onRow=listener;return this;}
        Builder setMultiChoiceItems(String[] s,boolean[] check,DialogInterface.OnMultiChoiceClickListener listener){rows=s;checked=check.clone();onMulti=listener;return this;}
        Builder setPositiveButton(CharSequence text,DialogInterface.OnClickListener listener){positive=text.toString();onPositive=listener;return this;}
        Builder setNegativeButton(CharSequence text,DialogInterface.OnClickListener listener){negative=text.toString();onNegative=listener;return this;}

        private TextView label(String value,int size,int color) {
            TextView t=new TextView(c);
            t.setText(value);t.setTextColor(color);t.setTextSize(size);
            t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            return t;
        }

        private LinearLayout column() {
            LinearLayout view=new LinearLayout(c);
            view.setOrientation(LinearLayout.VERTICAL);
            return view;
        }

        private void gap(LinearLayout group,int space) {
            group.addView(new View(c),new LinearLayout.LayoutParams(1,dp(c,space)));
        }

        Dialog show() {
            spaceControls(body);
            Dialog win=c instanceof MainActivity?((MainActivity)c).guardedDialog():new Dialog(c);
            win.requestWindowFeature(Window.FEATURE_NO_TITLE);
            LinearLayout panel=column();
            panel.setLayoutDirection(rtl?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
            panel.setBackground(Design.popup(d,dp(c,20)));
            int inset=dp(c,20);
            panel.setPadding(inset,inset,inset,inset);
            panel.setFocusableInTouchMode(true);

            if (!title.isEmpty()) {
                TextView heading=label(title,20,d.text);
                heading.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
                if (android.os.Build.VERSION.SDK_INT>=28) heading.setAccessibilityHeading(true);
                panel.addView(heading);
                if (body!=null||rows!=null||!message.isEmpty()) gap(panel,16);
            }
            LinearLayout content=column();
            if (!message.isEmpty()) {
                content.addView(label(message,15,d.muted));
                if(body!=null||rows!=null)gap(content,12);
            }
            if (body instanceof ScrollView && ((ScrollView)body).getChildCount()==1) {
                View child=((ScrollView)body).getChildAt(0);
                ((ScrollView)body).removeView(child);
                content.addView(child,new LinearLayout.LayoutParams(-1,-2));
            } else if (body!=null) {
                content.addView(body,new LinearLayout.LayoutParams(-1,-2));
            }
            if (rows!=null) for (int i=0;i<rows.length;i++) addOption(content,win,i);
            BoundedScroll scroll=new BoundedScroll(c,dp(c,Math.max(120,c.getResources().getConfiguration().screenHeightDp-132)));
            scroll.addView(content);
            panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));

            if (positive!=null||negative!=null) {
                ActionRow actions=new ActionRow(c);
                actions.setPadding(0,dp(c,16),0,0);
                if (negative!=null) addButton(actions,negative,false,()->{
                    win.dismiss();
                    if (onNegative!=null)onNegative.onClick(win,DialogInterface.BUTTON_NEGATIVE);
                });
                if (positive!=null) addButton(actions,positive,true,()->{
                    if (!win.isShowing() || validation!=null&&!validation.getAsBoolean()) return;
                    win.dismiss();
                    if (onPositive!=null)onPositive.onClick(win,DialogInterface.BUTTON_POSITIVE);
                });
                panel.addView(actions,new LinearLayout.LayoutParams(-1,-2));
            }
            win.setContentView(panel);
            panel.requestFocus();
            Window window=win.getWindow();
            if (window!=null) {
                window.setBackgroundDrawableResource(android.R.color.transparent);
                window.setGravity(Gravity.CENTER);
                window.setDimAmount(.38f);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    |(focusField?WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE:
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN));
                EditText field=focusField?firstField(body):null;
                if(field!=null)field.requestFocus();
            }
            win.show();
            if (window!=null) {
                resize(window,scroll);
                panel.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->resize(window,scroll));
                if(c instanceof MainActivity&&UiPerformance.motion((MainActivity)c)){
                    panel.setAlpha(.72f);
                    panel.setScaleX(.98f);panel.setScaleY(.98f);
                    panel.animate().alpha(1).scaleX(1).scaleY(1).setDuration(170).start();
                }
            }
            return win;
        }

        private void resize(Window window,BoundedScroll scroll) {
            android.content.res.Configuration config=c.getResources().getConfiguration();
            int width=dp(c,Math.max(1,Math.min(preferredWidth,config.screenWidthDp-32)));
            if(window.getAttributes().width!=width)window.setLayout(width,-2);
            int limit=dp(c,Math.max(120,config.screenHeightDp-132));
            if(scroll.limit!=limit){scroll.limit=limit;scroll.requestLayout();}
        }

        private static EditText firstField(View view) {
            if(view instanceof EditText)return (EditText)view;
            if(view instanceof ViewGroup) {
                ViewGroup group=(ViewGroup)view;
                for(int i=0;i<group.getChildCount();i++){
                    EditText field=firstField(group.getChildAt(i));
                    if(field!=null)return field;
                }
            }
            return null;
        }

        private void addOption(LinearLayout content,Dialog win,int index) {
            String semantic=IconRegistry.semantic(rows[index]);
            boolean danger=IconRegistry.destructive(semantic);
            LinearLayout row=new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(c,48));
            TextView text=label(rows[index],16,d.text);
            if (semantic!=null) {
                Design.Icon icon=new Design.Icon(c,semantic,danger?d.error:d.muted);
                icon.setFocusable(false);
                icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams slot=new LinearLayout.LayoutParams(dp(c,48),dp(c,48));
                slot.setMarginEnd(dp(c,4));
                row.addView(icon,slot);
            }
            row.addView(text,new LinearLayout.LayoutParams(0,-2,1));
            java.util.function.Consumer<Boolean> update=on->{
                row.setBackground(Design.interactive(on?d.accentSoft:Color.TRANSPARENT,0,dp(c,12),d.accent));
                row.setPaddingRelative(dp(c,8),dp(c,6),dp(c,12),dp(c,6));
                row.setSelected(on);
                text.setTextColor(danger?d.error:on?d.accent:d.text);
                text.setText((on?"✓  ":"")+rows[index]);
            };
            update.accept(checked!=null?checked[index]:selected==index);
            content.addView(row,spaced(c,-1,-2,index>0||body!=null));
            row.setContentDescription(rows[index]);
            text.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.setFocusable(true);
            row.setOnClickListener(v->{
                if(checked!=null){
                    checked[index]=!checked[index];
                    update.accept(checked[index]);
                    if(onMulti!=null)onMulti.onClick(win,index,checked[index]);
                }else{
                    if(!win.isShowing())return;
                    win.dismiss();
                    if(onRow!=null)onRow.onClick(win,index);
                }
            });
        }

        private void addButton(ActionRow row,String value,boolean primary,Runnable action) {
            boolean danger=primary&&(destructive||IconRegistry.destructive(IconRegistry.semantic(value)));
            int fill=danger?d.error:primary?d.button:d.secondary;
            TextView button=label(value,15,d.text);
            button.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            textAction(button,d,fill,0,primary?Design.foreground(fill):d.text,action);
            if(primary)button.setMinHeight(dp(c,52));
            row.addView(button,new LinearLayout.LayoutParams(0,-2,1));
        }
    }
}
