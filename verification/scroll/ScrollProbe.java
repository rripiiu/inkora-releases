package com.inkora.scrolltest;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.view.FrameMetrics;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ScrollProbe extends Instrumentation {
    private Activity activity;
    private volatile boolean collecting;
    private final List<String> frames = new ArrayList<>();
    private final AtomicInteger dropped = new AtomicInteger();
    private File report;
    private String phase;
    private int durationMinutes;
    private Class<?> notebookType;
    private long down;
    private long event;
    private final MotionEvent.PointerProperties finger = property(MotionEvent.TOOL_TYPE_FINGER);
    private final MotionEvent.PointerProperties pen = property(MotionEvent.TOOL_TYPE_STYLUS);
    private final MotionEvent.PointerProperties eraser = property(MotionEvent.TOOL_TYPE_ERASER);
    private final MotionEvent.PointerCoords point = new MotionEvent.PointerCoords();

    @Override public void onCreate(Bundle arguments) {
        phase = arguments.getString("phase", "after");
        durationMinutes = Integer.parseInt(arguments.getString("minutes", "0"));
        super.onCreate(arguments);
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        HandlerThread thread = new HandlerThread("frame metrics");
        thread.start();
        try {
            report = new File(getTargetContext().getFilesDir(), "scroll-" + phase + ".txt");
            activity = startActivitySync(new Intent().setClassName("com.inkora.app", "com.inkora.app.MainActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            notebookType = getTargetContext().getClassLoader().loadClass("com.inkora.app.Notebook");
            activity.getWindow().addOnFrameMetricsAvailableListener((window, frame, loss) -> {
                if (!collecting || frame.getMetric(FrameMetrics.FIRST_DRAW_FRAME) != 0) return;
                String data = frame.getMetric(FrameMetrics.TOTAL_DURATION) + "," +
                    frame.getMetric(FrameMetrics.DRAW_DURATION) + "," +
                    frame.getMetric(FrameMetrics.COMMAND_ISSUE_DURATION);
                synchronized (frames) { frames.add(data); }
                dropped.addAndGet(loss);
            }, new Handler(thread.getLooper()));

            View ink = open("scrollbench.json");
            record("Editor size " + ink.getWidth() + "x" + ink.getHeight());
            reset(ink, 1.04);
            SystemClock.sleep(1200);
            scenario("normal", ink);
            reset(ink, 1.58);
            SystemClock.sleep(1200);
            scenario("zoomed", ink);
            checkPenAndHistory(ink);
            if (durationMinutes > 0) {
                long end = SystemClock.uptimeMillis()+durationMinutes*60_000L;
                int samples = 0;
                while (SystemClock.uptimeMillis()<end) {
                    stroke(ink, ink.getWidth()*.5f, ink.getHeight()*.57f, pen);
                    samples++;
                    SystemClock.sleep(500);
                }
                record("stress strokes " + samples);
                scenario("after-writing", ink);
            }
            runOnMainSync(() -> invoke(activity, "library"));
            SystemClock.sleep(2800);
            View reopened = open("scrollbench.json");
            record("reopened page " + pageIndex(reopened));
            record("END");
            result.putString("result", "completed");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable failure) {
            record("FAIL " + failure);
            result.putString("failure", failure.toString());
            finish(Activity.RESULT_CANCELED, result);
        } finally {
            thread.quitSafely();
        }
    }

    private View open(String name) throws ReflectiveOperationException {
        File file = new File(new File(activity.getFilesDir(), "notebooks"), name);
        Object book = method(notebookType, "load", File.class).invoke(null, file);
        runOnMainSync(() -> invoke(activity, "open", notebookType, book));
        for (int i = 0; i < 60; i++) {
            View ink = (View) value(activity, "ink");
            if (ink != null && ink.getWidth() > 0 && ink.getHeight() > 0) return ink;
            SystemClock.sleep(300);
        }
        throw new IllegalStateException("Editor did not lay out");
    }

    private void reset(View ink, double scale) {
        runOnMainSync(() -> {
            Object viewport = value(ink, "viewport");
            try {
                Object state = invoke(viewport, "state");
                Object start = state.getClass().getConstructor(double.class,double.class,double.class,
                    double.class,int.class,int.class).newInstance(scale,
                    (ink.getWidth() - scale * 800) * .5, -440, 0, 0, 0);
                invoke(ink, "stopPageMotion");
                invoke(viewport, "copyFrom", state.getClass(), start);
                ink.invalidate();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException(failure);
            }
        });
    }

    private void scenario(String label, View ink) {
        synchronized(frames) { frames.clear(); }
        dropped.set(0);
        collecting = true;
        swipe(ink, false, 860, 21);
        swipe(ink, false, 820, 20);
        swipe(ink, false, 140, 8);
        SystemClock.sleep(370);
        swipe(ink, false, 160, 8);
        SystemClock.sleep(510);
        swipe(ink, true, 165, 8);
        SystemClock.sleep(510);
        swipe(ink, true, 820, 20);
        swipe(ink, true, 155, 8);
        SystemClock.sleep(650);
        collecting = false;
        synchronized(frames) {
            record("SCENARIO " + label + " DROPPED " + dropped.get() + " PAGE " + pageIndex(ink));
            for (String frame : frames) record(frame);
        }
    }

    private void swipe(View ink, boolean reverse, int milliseconds, int steps) {
        float x = ink.getWidth()*.5f;
        float start = ink.getHeight()*(reverse ? .19f : .84f);
        float end = ink.getHeight()*(reverse ? .84f : .19f);
        down = event = SystemClock.uptimeMillis();
        input(ink, MotionEvent.ACTION_DOWN, x, start, finger);
        for (int i = 1; i <= steps; i++) {
            event = down + (long)milliseconds*i/steps;
            SystemClock.sleep(Math.max(0, event-SystemClock.uptimeMillis()));
            input(ink, MotionEvent.ACTION_MOVE, x, start+(end-start)*i/steps, finger);
        }
        event += 2;
        input(ink, MotionEvent.ACTION_UP, x, end, finger);
    }

    private void stroke(View ink, float x, float y, MotionEvent.PointerProperties tool) {
        down = event = SystemClock.uptimeMillis();
        input(ink, MotionEvent.ACTION_DOWN, x, y, tool);
        for(int i=1;i<=8;i++){
            event += 12;
            input(ink, MotionEvent.ACTION_MOVE, x+4*i, y+3*(i%2), tool);
        }
        event += 12;
        input(ink, MotionEvent.ACTION_UP, x+36, y, tool);
    }

    private void checkPenAndHistory(View ink) {
        reset(ink, 1.04);
        swipe(ink,false,150,8);
        float x=ink.getWidth()*.52f, y=ink.getHeight()*.49f;
        int before = strokeCount(ink);
        stroke(ink, x, y, pen);
        int after = strokeCount(ink);
        if(after != before+1) throw new AssertionError("pen count " + before + " -> " + after);
        runOnMainSync(()->invoke(ink,"undo"));
        if(strokeCount(ink)!=before) throw new AssertionError("undo did not restore count");
        runOnMainSync(()->invoke(ink,"redo"));
        if(strokeCount(ink)!=after) throw new AssertionError("redo did not restore count");
        stroke(ink,x,y,eraser);
        record("pen after fast scroll, undo and redo PASS; eraser dispatched");
    }

    private void input(View ink, int action, float x, float y, MotionEvent.PointerProperties tool) {
        point.x = x;
        point.y = y;
        point.pressure = action == MotionEvent.ACTION_UP ? 0 : .6f;
        point.size = .15f;
        MotionEvent touch = MotionEvent.obtain(down,event,action,1,new MotionEvent.PointerProperties[]{tool},
            new MotionEvent.PointerCoords[]{point},0,0,1,1,0,0,
            tool.toolType == MotionEvent.TOOL_TYPE_FINGER ? InputDevice.SOURCE_TOUCHSCREEN : InputDevice.SOURCE_STYLUS,0);
        runOnMainSync(() -> ink.dispatchTouchEvent(touch));
        touch.recycle();
    }

    private int pageIndex(View ink) {
        return (int) invoke(invoke(value(ink,"viewport"),"state"),"page");
    }

    private int strokeCount(View ink) {
        List<?> pages = (List<?>)value(value(ink,"book"),"pages");
        int count = 0;
        for(Object page:pages) count+=((List<?>)page).size();
        return count;
    }

    private static MotionEvent.PointerProperties property(int tool) {
        MotionEvent.PointerProperties result = new MotionEvent.PointerProperties();
        result.id = 0;
        result.toolType = tool;
        return result;
    }

    private static Method method(Class<?> type,String name,Class<?>... args) throws ReflectiveOperationException {
        Method result=type.getDeclaredMethod(name,args);
        result.setAccessible(true);
        return result;
    }

    private static Object value(Object target,String name) {
        try {
            Field field=target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch(ReflectiveOperationException failure){ throw new IllegalStateException(failure); }
    }

    private static Object invoke(Object target,String name) {
        try { return method(target.getClass(),name).invoke(target); }
        catch(ReflectiveOperationException failure){ throw new IllegalStateException(failure); }
    }

    private static Object invoke(Object target,String name,Class<?> type,Object value) {
        try { return method(target.getClass(),name,type).invoke(target,value); }
        catch(ReflectiveOperationException failure){ throw new IllegalStateException(failure); }
    }

    private void record(String line) {
        if(report==null) return;
        try (FileWriter out = new FileWriter(report,true)) { out.write(line+"\n"); }
        catch(java.io.IOException ignored) {}
    }
}
