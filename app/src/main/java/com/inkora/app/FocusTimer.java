package com.inkora.app;

import android.content.SharedPreferences;
import android.os.SystemClock;
import java.text.SimpleDateFormat;
import java.util.*;

/** Persisted timer; no background countdown job. UI observes an elapsed-time deadline. */
final class FocusTimer {
    static final int IDLE=0,RUNNING=1,PAUSED=2,COMPLETED=3;
    final SharedPreferences p;final java.util.function.LongSupplier wall,elapsed;
    FocusTimer(SharedPreferences p){this(p,System::currentTimeMillis,SystemClock::elapsedRealtime);}
    FocusTimer(SharedPreferences p,java.util.function.LongSupplier wall,java.util.function.LongSupplier elapsed){this.p=p;this.wall=wall;this.elapsed=elapsed;if(p.contains("study.focusEnd")){long end=p.getLong("study.focusEnd",0);if(end>0)p.edit().putInt("focus.state",RUNNING).putLong("focus.wallEnd",end).putLong("focus.elapsedEnd",elapsed.getAsLong()+end-wall.getAsLong()).apply();p.edit().remove("study.focusEnd").apply();}}
    int duration(){return p.getInt("focus.duration",25);}
    int state(){complete();return p.getInt("focus.state",IDLE);}
    long remaining(){int state=p.getInt("focus.state",IDLE);if(state==RUNNING){long civil=p.getLong("focus.wallEnd",0)-wall.getAsLong(),mono=p.getLong("focus.elapsedEnd",0)-elapsed.getAsLong();return Math.max(0,Math.abs(civil-mono)>60000L?civil:mono);}if(state==PAUSED)return p.getLong("focus.remaining",0);return state==COMPLETED?0:duration()*60000L;}
    void duration(int min){if(state()==IDLE||state()==COMPLETED)p.edit().putInt("focus.duration",min).putInt("focus.state",IDLE).apply();}
    void start(){int state=state();if(state==RUNNING)return;long ms=state==PAUSED?remaining():duration()*60000L;p.edit().putInt("focus.state",RUNNING).putLong("focus.wallEnd",wall.getAsLong()+ms).putLong("focus.elapsedEnd",elapsed.getAsLong()+ms).apply();}
    void pause(){if(state()!=RUNNING)return;long ms=remaining();if(ms>0)p.edit().putInt("focus.state",PAUSED).putLong("focus.remaining",ms).apply();else complete();}
    void reset(){complete();finish(IDLE).apply();}
    SharedPreferences.Editor finish(int state){
        SharedPreferences.Editor e=p.edit().putInt("focus.state",state).remove("focus.remaining");
        if(p.contains("focus.beforeBreak"))e.putInt("focus.duration",p.getInt("focus.beforeBreak",25)).remove("focus.beforeBreak");
        return e;
    }
    void stop(){
        if(state()!=RUNNING&&state()!=PAUSED)return;
        record(day(wall.getAsLong()),duration()-(int)((remaining()+59999)/60000),IDLE);
    }
    void record(String d,int minutes,int end){
        SharedPreferences.Editor e=finish(end);
        if(minutes>0&&!p.contains("focus.beforeBreak")){
            String count="study.focus.completed."+d,min="study.focus.minutes."+d;
            int old=p.getInt(count,0);
            e.putInt(count,old+1).putInt(min,p.getInt(min,old*25)+minutes);
            String subject=p.getString("focus.subject","");
            if(!subject.isEmpty())e.putInt("minutes."+subject,p.getInt("minutes."+subject,0)+minutes);
        }
        e.apply();
    }
    static String day(long t){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date(t));}
    void complete(){if(p.getInt("focus.state",IDLE)==RUNNING&&remaining()==0)record(day(p.getLong("focus.wallEnd",wall.getAsLong())),duration(),COMPLETED);}
    int sessions(){return p.getInt("study.focus.completed."+day(wall.getAsLong()),0);}
    int minutes(){return p.getInt("study.focus.minutes."+day(wall.getAsLong()),sessions()*25);}
}
