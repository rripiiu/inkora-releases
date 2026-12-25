package com.inkora.app;

import android.app.Dialog;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.text.*;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import java.util.Locale;
import java.util.regex.Pattern;

/** An uncommitted HSV edit. RGB is never fed back into the wheel during a drag. */
final class AccentPicker {
    private static final Pattern HEX=Pattern.compile("#?[a-fA-F0-9]{6}");
    private final MainActivity a;
    private final Design d;
    private final Dialog dialog;
    private final float[] hsv=new float[3];
    private Wheel wheel;
    private Track saturation,brightness;
    private TextView satLabel,valueLabel,apply,error;
    private EditText hex;
    private View sample;
    private boolean updating;
    private String draft;

    AccentPicker(MainActivity activity){
        a=activity;d=a.design;
        Color.colorToHSV(d.button,hsv);
        dialog=a.guardedDialog();
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setOnDismissListener(v->{if(a.accentPicker==this)a.accentPicker=null;});
    }
    private int dp(float v){return a.dp(v);}
    private String str(int id){return a.localized(id);}
    private LinearLayout.LayoutParams half(boolean second){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        if(second)p.setMarginStart(dp(12));
        return p;
    }
    void show(){
        a.accentPicker=this;
        dialog.setCanceledOnTouchOutside(true);
        resize();
        dialog.show();
    }
    void resize(){
        if(hex!=null)draft=hex.getText().toString();
        int width=Math.min(dp(656),a.getResources().getDisplayMetrics().widthPixels-dp(48));
        boolean wide=width>=dp(600);
        int padding=dp(wide?24:16);
        int size=Math.min(dp(260),width-2*padding);
        LinearLayout panel=a.vertical();
        panel.setLayoutDirection(a.arabic?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        panel.setBackground(Design.popup(d,dp(20)));
        panel.setPadding(padding,padding,padding,padding);
        panel.addView(a.heading(str(R.string.accent_color),21));
        a.space(panel,20);
        LinearLayout body=wide?a.horizontal():a.vertical();
        body.setGravity(Gravity.CENTER);
        panel.addView(body,new LinearLayout.LayoutParams(-1,-2));
        wheel=new Wheel();
        LinearLayout.LayoutParams circle=new LinearLayout.LayoutParams(size,size);
        if(wide)circle.setMarginEnd(dp(24));else circle.bottomMargin=dp(16);
        body.addView(wheel,circle);
        LinearLayout controls=a.vertical();
        body.addView(controls,wide?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));
        LinearLayout swatches=a.horizontal();
        controls.addView(swatches);
        for(int i=0;i<2;i++){
            LinearLayout col=a.vertical();
            col.addView(a.label(str(i==0?R.string.color_current:R.string.color_new),14));
            a.space(col,6);
            sample=new View(a);
            sample.setBackground(Design.rounded(d.button,d.muted,dp(10)));
            col.addView(sample,new LinearLayout.LayoutParams(-1,dp(46)));
            swatches.addView(col,half(i>0));
        }
        a.space(controls,16);
        satLabel=a.label("",15);controls.addView(satLabel);
        saturation=new Track(1);controls.addView(saturation,new LinearLayout.LayoutParams(-1,dp(48)));
        valueLabel=a.label("",15);controls.addView(valueLabel);
        brightness=new Track(2);controls.addView(brightness,new LinearLayout.LayoutParams(-1,dp(48)));
        controls.addView(a.label("HEX",14));a.space(controls,6);
        hex=HigControls.field(a,d);
        hex.setTypeface(Typeface.MONOSPACE);
        hex.setSingleLine(true);
        hex.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        hex.setTextDirection(View.TEXT_DIRECTION_LTR);
        hex.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        hex.setContentDescription("HEX");
        hex.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        controls.addView(hex);
        error=a.label(str(R.string.color_invalid),13);error.setTextColor(d.error);
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        controls.addView(error);
        a.space(panel,20);
        LinearLayout actions=a.horizontal();panel.addView(actions);
        actions.addView(a.button(str(R.string.ui_cancel),dialog::dismiss),half(false));
        apply=a.primaryButton(str(R.string.color_apply),()->{
            dialog.dismiss();Appearance.accent(a,Color.HSVToColor(hsv));
        });
        actions.addView(apply,half(true));
        hex.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable s){
                if(updating)return;
                String input=s.toString().trim();
                boolean valid=HEX.matcher(input).matches();
                apply.setEnabled(valid);
                error.setVisibility(valid?View.GONE:View.VISIBLE);
                if(!valid)return;
                float[] next=new float[3];
                Color.colorToHSV(Color.parseColor(input.startsWith("#")?input:"#"+input),next);
                if(next[1]>0)hsv[0]=next[0];
                if(next[2]>0)hsv[1]=next[1];
                hsv[2]=next[2];
                update(false);
            }
        });
        update(true);
        if(draft!=null)hex.setText(draft);
        ScrollView scroll=new ScrollView(a){
            protected void onMeasure(int w,int h){
                int limit=(int)(a.getResources().getConfiguration().screenHeightDp*getResources().getDisplayMetrics().density*.9f);
                super.onMeasure(w,MeasureSpec.makeMeasureSpec(Math.min(limit,MeasureSpec.getSize(h)),MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(panel);scroll.setBackground(Design.popup(d,dp(20)));scroll.setClipToOutline(true);
        dialog.setContentView(scroll);
        Window window=dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        window.setLayout(width,-2);
    }
    private void update(boolean fromControls){
        updating=true;
        int color=Color.HSVToColor(hsv);
        ((android.graphics.drawable.GradientDrawable)sample.getBackground()).setColor(color);
        if(fromControls){
            hex.setText(String.format(Locale.ROOT,"#%06X",color&0xffffff));
            apply.setEnabled(true);error.setVisibility(View.GONE);
        }
        saturation.sync(satLabel);brightness.sync(valueLabel);wheel.invalidate();
        updating=false;
    }
    private final class Track extends SeekBar {
        final int channel;
        final String title;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        final float[] temp=new float[3];
        int start,end,lastWidth;
        Track(int index){
            super(a);channel=index;
            title=str(index==1?R.string.color_saturation:R.string.color_brightness);
            setContentDescription(title);setMax(100);setPadding(dp(12),0,dp(12),0);
            setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            setBackground(null);
            setOnSeekBarChangeListener(new OnSeekBarChangeListener(){
                public void onStartTrackingTouch(SeekBar s){}
                public void onStopTrackingTouch(SeekBar s){}
                public void onProgressChanged(SeekBar s,int p,boolean user){
                    if(user&&!updating){hsv[channel]=p/100f;update(true);}
                }
            });
        }
        void sync(TextView label){
            int percent=Math.round(hsv[channel]*100);
            label.setText(title+"   "+percent+"%");setProgress(percent);invalidate();
        }
        @Override protected synchronized void onDraw(Canvas c){
            float left=getPaddingLeft(),right=getWidth()-left,y=getHeight()/2f;
            System.arraycopy(hsv,0,temp,0,3);
            temp[channel]=0;int lo=Color.HSVToColor(temp);temp[channel]=1;int hi=Color.HSVToColor(temp);
            if(lo!=start||hi!=end||lastWidth!=getWidth()){
                start=lo;end=hi;lastWidth=getWidth();
                paint.setShader(new LinearGradient(left,0,right,0,lo,hi,Shader.TileMode.CLAMP));
            }
            c.drawRoundRect(left,y-dp(4),right,y+dp(4),dp(4),dp(4),paint);
            float x=left+(right-left)*hsv[channel];
            c.drawCircle(x,y,dp(11),black);c.drawCircle(x,y,dp(10),white);
        }
    }
    private static Paint solid(int color){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);return p;}
    final Paint white=solid(Color.WHITE),black=solid(Color.BLACK);
    private final class Wheel extends View {
        final Paint spectrum=solid(Color.WHITE),wash=solid(Color.WHITE),shade=solid(Color.BLACK);
        float mid,radius;
        Wheel(){
            super(a);setFocusable(true);setClickable(true);setContentDescription(str(R.string.color_hue));
        }
        protected void onSizeChanged(int w,int h,int oldW,int oldH){
            mid=Math.min(w,h)/2f;radius=Math.max(1,mid-dp(12));
            spectrum.setShader(new SweepGradient(mid,mid,new int[]{Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED},null));
            wash.setShader(new RadialGradient(mid,mid,radius,Color.WHITE,0x00ffffff,Shader.TileMode.CLAMP));
        }
        protected void onDraw(Canvas c){
            c.save();c.rotate(-90,mid,mid);c.drawCircle(mid,mid,radius,spectrum);c.restore();
            c.drawCircle(mid,mid,radius,wash);
            shade.setAlpha(Math.round((1-hsv[2])*255));c.drawCircle(mid,mid,radius,shade);
            double angle=Math.toRadians(hsv[0]-90);
            float x=mid+(float)Math.cos(angle)*hsv[1]*radius,y=mid+(float)Math.sin(angle)*hsv[1]*radius;
            c.drawCircle(x,y,dp(12),black);c.drawCircle(x,y,dp(10),white);
            shade.setColor(Color.HSVToColor(hsv));c.drawCircle(x,y,dp(7),shade);shade.setColor(Color.BLACK);
        }
        public boolean onTouchEvent(MotionEvent event){
            int action=event.getActionMasked();
            if(action==MotionEvent.ACTION_CANCEL)return true;
            if(action==MotionEvent.ACTION_DOWN)getParent().requestDisallowInterceptTouchEvent(true);
            float x=event.getX()-mid,y=event.getY()-mid;
            hsv[1]=Math.min(1,(float)Math.hypot(x,y)/radius);
            if(hsv[1]>0)hsv[0]=(float)((Math.toDegrees(Math.atan2(y,x))+450)%360);
            update(true);
            if(action==MotionEvent.ACTION_UP)performClick();
            return true;
        }
        private boolean hue(float h){hsv[0]=(h+360)%360;update(true);return true;}
        public boolean onKeyDown(int key,KeyEvent e){
            if(key==KeyEvent.KEYCODE_DPAD_LEFT)return hue(hsv[0]-1);
            if(key==KeyEvent.KEYCODE_DPAD_RIGHT)return hue(hsv[0]+1);
            return super.onKeyDown(key,e);
        }
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName(SeekBar.class.getName());
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(1,0,359,Math.min(359,hsv[0])));
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
            info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
        }
        public boolean performAccessibilityAction(int action,android.os.Bundle args){
            if(action==AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)return hue(hsv[0]+5);
            if(action==AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)return hue(hsv[0]-5);
            if(action==android.R.id.accessibilityActionSetProgress&&args!=null)return hue(args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE));
            return super.performAccessibilityAction(action,args);
        }
    }
}
