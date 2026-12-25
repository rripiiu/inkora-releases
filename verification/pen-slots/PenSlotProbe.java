package com.inkora.penslotstest;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;

/** Run against a disposable installation. The second phase must start in a fresh process. */
public final class PenSlotProbe extends Instrumentation {
    private static final int BLUE = 0xff2455b8;
    private static final int GOLD = 0x99eab308;
    private static final int PURPLE = 0x888b5cf6;
    private static final int PINK = 0xcced5174;
    private Activity activity;
    private View ink;
    private boolean reopen;

    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        reopen = "reopen".equals(arguments.getString("phase"));
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            SharedPreferences prefs = getTargetContext().getSharedPreferences("appearance",0);
            if (!reopen) seedLegacy(prefs);
            activity = startActivitySync(new Intent().setClassName("com.inkora.app","com.inkora.app.MainActivity")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            openBook();
            if (reopen) verifyReopen();
            else verifyAndConfigure();
            result.putString("result", "PASS " + (reopen ? "process restart" : "switching and targeted edits"));
            finish(Activity.RESULT_OK,result);
        } catch (Throwable error) {
            java.io.StringWriter trace = new java.io.StringWriter();
            error.printStackTrace(new java.io.PrintWriter(trace));
            result.putString("failure", trace.toString());
            finish(Activity.RESULT_CANCELED,result);
        }
    }

    private void seedLegacy(SharedPreferences prefs) {
        prefs.edit().putBoolean("onboarded",true).putString("language","en")
                .putInt("toolbar.pen.0.brush",4).putInt("toolbar.pen.1.brush",8)
                .remove("toolbar.pen.0.profile.color").remove("toolbar.pen.1.profile.color")
                .putInt("toolbar.pen.0.4.color",BLUE).putFloat("toolbar.pen.0.4.width",2)
                .putFloat("toolbar.pen.0.4.smooth",.61f).putBoolean("toolbar.pen.0.4.tilt",false)
                .putInt("toolbar.pen.1.8.color",GOLD).putFloat("toolbar.pen.1.8.width",5)
                .putFloat("toolbar.pen.1.8.smooth",.25f).putFloat("toolbar.pen.1.8.sensitivity",2f)
                .remove("toolbar.pen.active.pen-slot-verification").commit();
    }

    private void openBook() throws Exception {
        Class<?> cls = getTargetContext().getClassLoader().loadClass("com.inkora.app.Notebook");
        var constructor = cls.getDeclaredConstructor(String.class,String.class);
        constructor.setAccessible(true);
        Object book = constructor.newInstance("pen-slot-verification","Pen slot verification");
        onMain(() -> call(activity,"open",new Class<?>[]{cls},book));
        for (int i=0; i<90; i++) {
            ink = (View) get(activity,"ink");
            if (ink!=null && ink.getWidth()>0 && ink.getHeight()>0 && get(activity,"floatingTools")!=null) return;
            SystemClock.sleep(350);
        }
        throw new AssertionError("Editor did not open");
    }

    private void verifyAndConfigure() {
        for(int i=0;i<3;i++) {
            tapSlot(0); checkInk(0,4,BLUE,2); drawAndCheck(4,BLUE,2);
            tapSlot(1); checkInk(1,8,GOLD,5); drawAndCheck(8,GOLD,5);
        }
        onMain(() -> {
            assertEq("first slot smoothing",.61f,get(profile(0),"smoothing"));
            assertEq("first slot tilt",false,get(profile(0),"tilt"));
            assertEq("second slot sensitivity",2f,get(profile(1),"sensitivity"));
            View swatch = ((View[])get(get(activity,"floatingTools"),"colors"))[0];
            swatch.performClick();
            assertEq("quick color kept opacity",GOLD>>>24,(int)get(ink,"color")>>>24);
            call(activity,"applyQuickWidth",new Class<?>[]{int.class},2);
            assertEq("quick width reached stroke settings",get(ink,"width"),get(profile(1),"width"));
            assertEq("quick color did not touch first slot",BLUE,get(profile(0),"color"));
            assertEq("quick width did not touch first slot",2f,get(profile(0),"width"));
        });
        tapSlot(1);
        onMain(() -> {
            PopupWindow popup = (PopupWindow)get(activity,"penPopup");
            if (popup==null || !popup.isShowing()) throw new AssertionError("Pen Studio did not open");
            call(activity,"selectTool",new Class<?>[]{int.class},2);
            clickText(popup.getContentView(),"Fineliner");
            assertEq("Studio retained active highlighter",2,get(activity,"activeTool"));
            assertEq("Studio wrote second slot",1,get(profile(1),"brush"));
            assertEq("Studio kept first slot type",4,get(profile(0),"brush"));
            ((PopupWindow)get(activity,"penPopup")).dismiss();
        });
        SharedPreferences prefs = getTargetContext().getSharedPreferences("appearance",0);
        onMain(() -> {
            edit(1, pen -> {set(pen,"color",PURPLE);set(pen,"width",5f);});
            edit(0, pen -> {set(pen,"brush",8);set(pen,"color",PINK);set(pen,"width",2f);});
            call(target(1),"reset",new Class<?>[0]);
            assertEq("reset second preserved first",PINK,get(profile(0),"color"));
            assertEq("reset second changed its width",2f,get(profile(1),"width"));
            edit(1, pen -> {set(pen,"brush",8);set(pen,"color",PURPLE);set(pen,"width",5f);set(pen,"tilt",false);});
        });
        tapSlot(0); checkInk(0,8,PINK,2); drawAndCheck(8,PINK,2);
        tapSlot(1); checkInk(1,8,PURPLE,5); drawAndCheck(8,PURPLE,5);
        if (!prefs.edit().commit()) throw new AssertionError("Saving preferences failed");
    }

    private void verifyReopen() {
        checkInk(1,8,PURPLE,5);
        onMain(() -> assertEq("second slot tilt after restart",false,get(profile(1),"tilt")));
        drawAndCheck(8,PURPLE,5);
        tapSlot(0); checkInk(0,8,PINK,2); drawAndCheck(8,PINK,2);
        tapSlot(1); checkInk(1,8,PURPLE,5); drawAndCheck(8,PURPLE,5);
    }

    private void tapSlot(int slot) {
        onMain(() -> {
            View button = (View)get(get(activity,"floatingTools"),slot==0?"active":"secondPen");
            if (!button.performClick()) throw new AssertionError("Toolbar pen did not handle click");
        });
    }

    private void checkInk(int slot,int brush,int color,float width) {
        onMain(() -> {
            assertEq("active slot",slot,call(activity,"activePenSlot",new Class<?>[0]));
            assertEq("active brush",brush,get(ink,"brush"));
            assertEq("active ARGB",color,get(ink,"color"));
            assertEq("active width",width,get(ink,"width"));
            Object floating = get(activity,"floatingTools");
            if (!((View)get(floating,slot==0?"active":"secondPen")).isSelected()
                    || ((View)get(floating,slot==0?"secondPen":"active")).isSelected()) {
                throw new AssertionError("Incorrect selected toolbar button");
            }
            for (int i=0;i<2;i++) {
                Object icon=get(floating,i==0?"active":"secondPen");
                assertEq("icon type",get(profile(i),"brush"),get(icon,"nib"));
                assertEq("icon color",get(profile(i),"color"),get(icon,"inkColor"));
            }
        });
    }

    private void drawAndCheck(int brush,int color,float width) {
        onMain(() -> {
            float x=ink.getWidth()*.45f, y=ink.getHeight()*.44f;
            int page=(int)call(ink,"hit",new Class<?>[]{float.class,float.class},x,y);
            if(page<0) throw new AssertionError("Test position outside page");
            List<?> pages=(List<?>)get(get(ink,"book"),"pages");
            List<?> strokes=(List<?>)pages.get(page);
            int before=strokes.size();
            MotionEvent.PointerProperties stylus=new MotionEvent.PointerProperties();
            stylus.id=0;stylus.toolType=MotionEvent.TOOL_TYPE_STYLUS;
            long time=SystemClock.uptimeMillis();
            for(int i=0;i<7;i++){
                MotionEvent.PointerCoords point=new MotionEvent.PointerCoords();
                point.x=x+i*4;point.y=y+(i%2)*2;point.pressure=.6f;point.size=.1f;
                int action=i==0?MotionEvent.ACTION_DOWN:i==6?MotionEvent.ACTION_UP:MotionEvent.ACTION_MOVE;
                MotionEvent event=MotionEvent.obtain(time,time+i*12,action,1,
                        new MotionEvent.PointerProperties[]{stylus},new MotionEvent.PointerCoords[]{point},
                        0,0,1,1,0,0,InputDevice.SOURCE_STYLUS,0);
                ink.dispatchTouchEvent(event);
                event.recycle();
            }
            assertEq("stroke was stored",before+1,strokes.size());
            Object stroke=strokes.get(before);
            assertEq("stroke brush",brush,get(stroke,"brush"));
            assertEq("stroke ARGB including opacity",color,get(stroke,"color"));
            assertEq("stroke width",width,get(stroke,"size"));
        });
    }

    private Object target(int slot){return call(activity,"toolbarPenTarget",new Class<?>[]{int.class},slot);}
    private Object profile(int slot){return call(target(slot),"profile",new Class<?>[0]);}
    private void edit(int slot,Consumer<Object> action){call(target(slot),"edit",new Class<?>[]{Consumer.class},action);}

    private static void clickText(View view,String label) {
        View found=findText(view,label);
        for(View candidate=found;candidate!=null;candidate=candidate.getParent() instanceof View?(View)candidate.getParent():null){
            if(candidate.isClickable() && candidate.performClick())return;
        }
        throw new AssertionError("Button not found "+label);
    }

    private static View findText(View view,String label) {
        if(view instanceof TextView && ((TextView)view).getText().toString().contains(label))return view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                View found=findText(group.getChildAt(i),label);
                if(found!=null)return found;
            }
        }
        return null;
    }

    private void onMain(Runnable action) {
        Throwable[] error=new Throwable[1];
        runOnMainSync(() -> {try{action.run();}catch(Throwable failure){error[0]=failure;}});
        if(error[0]!=null)throw new AssertionError(error[0]);
    }

    private static void assertEq(String name,Object expected,Object actual) {
        if (!expected.equals(actual)) throw new AssertionError(name+" expected "+expected+" got "+actual);
    }

    private static Field field(Object value,String name) throws ReflectiveOperationException{
        Field field=value.getClass().getDeclaredField(name);field.setAccessible(true);return field;
    }

    private static Object get(Object value,String name) {
        try{return field(value,name).get(value);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }

    private static void set(Object value,String name,Object next) {
        try{field(value,name).set(value,next);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }

    private static Object call(Object value,String name,Class<?>[] types,Object... args) {
        try{
            Method method=value.getClass().getDeclaredMethod(name,types);method.setAccessible(true);
            return method.invoke(value,args);
        }catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }
}
