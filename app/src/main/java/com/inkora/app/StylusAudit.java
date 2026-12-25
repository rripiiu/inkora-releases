package com.inkora.app;

import java.util.Arrays;
import java.util.Locale;

/** Diagnostic-only counters. No persistent document or hardware calibration changes. */
final class StylusAudit {
    static final int GRID=10, CELLS=100, TRACE_LIMIT=4096;
    final long[] visits=new long[CELLS],repairs=new long[CELLS];
    final Notebook.Stroke trace=new Notebook.Stroke(0,1);
    long samples,corrected,invalid,latencySum,latencyMax,latencyCount;
    int width,height; float unit=1;
    void resize(int w,int h,float density){if(w!=width||h!=height){reset();width=w;height=h;}unit=Math.max(.1f,density);}
    static int cell(float x,float y,int w,int h){if(w<=0||h<=0||!Float.isFinite(x)||!Float.isFinite(y)||x<0||y<0||x>w||y>h)return -1;return Math.min(9,(int)(y*10/h))*10+Math.min(9,(int)(x*10/w));}
    void begin(){trace.points.clear();trace.rawPoints.clear();}
    void reset(){Arrays.fill(visits,0);Arrays.fill(repairs,0);samples=corrected=invalid=latencySum=latencyMax=latencyCount=0;begin();}
    void sample(float x,float y,float pressure,long time,long arrival,boolean correction){
        int cell=cell(x,y,width,height);if(cell<0||!Float.isFinite(pressure)||time<0||(!trace.rawPoints.isEmpty()&&time<trace.rawPoints.get(trace.rawPoints.size()-1).time)){invalid++;return;}
        if(trace.points.size()>=TRACE_LIMIT){trace.points.subList(0,TRACE_LIMIT/2).clear();trace.rawPoints.subList(0,TRACE_LIMIT/2).clear();}
        Notebook.Sample p=new Notebook.Sample(x,y,pressure,time);trace.rawPoints.add(p);trace.points.add(p);samples++;visits[cell]++;
        long delay=arrival-time;if(delay>=0){latencySum+=delay;latencyMax=Math.max(latencyMax,delay);latencyCount++;}
        int n=correction?StylusJitter.repairCount(trace,unit):0;corrected+=n;
        for(int j=trace.points.size()-1-n;j<trace.points.size()-1;j++){Notebook.Sample raw=trace.rawPoints.get(j);int at=cell(raw.x,raw.y,width,height);if(at>=0)repairs[at]++;}
    }
    int covered(){int count=0;for(long n:visits)if(n>0)count++;return count;}
    double meanLatency(){return latencyCount==0?0:latencySum/(double)latencyCount;}
    String report(){StringBuilder s=new StringBuilder(String.format(Locale.US,"INKORA 0.9.8.2 stylus audit\nCanvas: %d × %d px; density %.2f\nCoverage: %d/100 cells\nSamples: %d; repaired coordinates: %d; invalid/outside: %d\nEvent timestamp to callback: mean %.2f ms; max %d ms (not display latency)\nCell row,col: samples / corrected\n",width,height,unit,covered(),samples,corrected,invalid,meanLatency(),latencyMax));for(int r=0;r<10;r++){for(int c=0;c<10;c++){int i=r*10+c;s.append(r+1).append(',').append(c+1).append(':').append(visits[i]).append('/').append(repairs[i]).append(c==9?'\n':' ');}}return s.append("Candidates are geometric heuristics, not proof of hardware failure. Untested cells are not cleared.").toString();}
}
