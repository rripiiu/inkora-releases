package com.inkora.app;

import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/** Plain JVM integration check of the production timer with a memory-only preference store.
 * Run with assertions enabled, android.jar and the compiled FocusTimer on the class path.
 */
public class TimerChecks {
    static long now=1700000000000L;
    static long elapsed=80000L;
    static void advance(long ms){ now+=ms; elapsed+=ms; }
    public static void main(String[] args) {
        Map<String,Object> values=new HashMap<>(), staging=new HashMap<>();
        SharedPreferences p=(SharedPreferences)Proxy.newProxyInstance(TimerChecks.class.getClassLoader(),
            new Class[]{SharedPreferences.class,SharedPreferences.Editor.class}, (proxy,m,a)->{
                String n=m.getName();
                if(n.equals("edit"))return proxy;
                if(n.equals("apply")){staging.forEach((key,value)->{if(value==null)values.remove(key);else values.put(key,value);});staging.clear();return null;}
                if(n.equals("remove")){staging.put((String)a[0],null);return proxy;}
                if(n.equals("contains"))return values.containsKey(a[0]);
                if(n.startsWith("put")){staging.put((String)a[0],a[1]);return proxy;}
                if(n.startsWith("get"))return values.getOrDefault(a[0],a[1]);
                throw new UnsupportedOperationException(n);
            });
        FocusTimer clock=new FocusTimer(p,()->now,()->elapsed);
        clock.duration(3);clock.start();advance(20000);clock.start();
        assert clock.remaining()==160000;
        clock.pause();advance(250000);
        clock=new FocusTimer(p,()->now,()->elapsed);
        assert clock.state()==2&&clock.remaining()==160000;
        clock.start();advance(160001);clock.complete();clock.complete();
        assert clock.sessions()==1&&clock.minutes()==3;
        clock.start();advance(75000);clock.stop();
        assert clock.minutes()==4&&clock.sessions()==2;
        clock.reset();assert clock.remaining()==180000;
        p.edit().putInt("focus.beforeBreak",3).apply();
        clock.duration(1);clock.start();advance(60000);clock.complete();
        assert clock.minutes()==4&&clock.duration()==3;
        p.edit().putLong("study.focusEnd",now+17000).apply();
        clock=new FocusTimer(p,()->now,()->elapsed);
        assert clock.remaining()==17000&&!p.contains("study.focusEnd");
        System.out.println("PASS TimerChecks");
    }
}
