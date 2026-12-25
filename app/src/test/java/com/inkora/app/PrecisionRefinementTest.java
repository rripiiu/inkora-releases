package com.inkora.app;
import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.*;

public final class PrecisionRefinementTest {
    static void check(boolean v,String message){if(!v)throw new AssertionError(message);}
    static SharedPreferences prefs(){
        Map<String,Object> data=new HashMap<>();
        return (SharedPreferences)Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),new Class[]{SharedPreferences.class},(p,m,a)->{
            switch(m.getName()){
                case "contains":return data.containsKey(a[0]);
                case "getInt":case "getLong":return data.getOrDefault(a[0],a[1]);
                case "edit":return Proxy.newProxyInstance(SharedPreferences.Editor.class.getClassLoader(),new Class[]{SharedPreferences.Editor.class},(e,method,args)->{
                    switch(method.getName()){
                        case "putInt":case "putLong":data.put((String)args[0],args[1]);return e;
                        case "remove":data.remove(args[0]);return e;
                        case "apply":return null;
                        default:throw new UnsupportedOperationException(method.getName());
                    }
                });
                default:throw new UnsupportedOperationException(m.getName());
            }
        });
    }
    public static void main(String[] args){
        for(int width:new int[]{320,360,600,840,1280})for(boolean erasing:new boolean[]{false,true}){
            PrecisionLayout plan=new PrecisionLayout(width-16,48,4,erasing);
            check(plan.cells*48+4<=width-16,"Toolbar exceeds available width "+width);
            check(!erasing||!plan.colors,"Eraser colors");
            check(plan.history,"Quick history must remain visible at "+width);
        }
        long[] clock={1_800_000_000_000L,10000};SharedPreferences p=prefs();FocusTimer timer=new FocusTimer(p,()->clock[0],()->clock[1]);
        check(timer.state()==FocusTimer.IDLE&&timer.remaining()==1500000,"Idle");
        timer.duration(15);timer.start();clock[0]+=12345;clock[1]+=12345;timer.pause();long remain=timer.remaining();
        check(remain==900000-12345&&timer.state()==FocusTimer.PAUSED,"Pause");
        clock[0]+=50000;clock[1]+=50000;timer=new FocusTimer(p,()->clock[0],()->clock[1]);check(timer.remaining()==remain,"Paused persistence");
        timer.start();timer.start();clock[0]+=remain;clock[1]+=remain;check(timer.state()==FocusTimer.COMPLETED,"Completion");check(timer.sessions()==1&&timer.minutes()==15,"Statistics");timer.state();check(timer.sessions()==1,"No duplicates");
        timer.start();timer.pause();timer.reset();check(timer.state()==FocusTimer.IDLE&&timer.sessions()==1,"Incomplete session not counted");
        SharedPreferences legacy=prefs();legacy.edit().putLong("study.focusEnd",clock[0]+50000).apply();
        FocusTimer migrated=new FocusTimer(legacy,()->clock[0],()->clock[1]);
        check(migrated.state()==FocusTimer.RUNNING&&migrated.remaining()==50000&&!legacy.contains("study.focusEnd"),"Legacy timer migration");
        System.out.println("PrecisionRefinementTest PASS: adaptive groups, pause/resume, persisted state, idempotent completion");
    }
}
