package com.inkora.app;

import java.util.*;

/** Relative replay timeline. Legacy input has an explicit approximate duration. */
final class ReplayTimeline {
    static final class Entry {final Notebook.Stroke stroke;final long start,end;Entry(Notebook.Stroke s,long a,long b){stroke=s;start=a;end=b;}}
    final ArrayList<Entry> entries=new ArrayList<>();final IdentityHashMap<Notebook.Stroke,Entry> byStroke=new IdentityHashMap<>();final long duration;final boolean approximate;
    ReplayTimeline(List<Notebook.Stroke> strokes){long cursor=0,previous=0;boolean legacy=false;for(Notebook.Stroke s:strokes){if(s.points.isEmpty())continue;long span=s.points.get(s.points.size()-1).time-s.points.get(0).time;boolean reliable=s.recordedAt>0&&span>=0&&span<=600000&&s.points.get(0).time>0;legacy|=!reliable;long length=reliable?Math.max(40,span):Math.max(120,Math.min(1800,s.points.size()*14L));if(previous>0&&s.recordedAt>previous)cursor+=Math.max(0,Math.min(2000,s.recordedAt-previous-length));Entry e=new Entry(s,cursor,cursor+length);entries.add(e);byStroke.put(s,e);cursor=e.end;previous=s.recordedAt;}duration=Math.max(1,cursor);approximate=legacy;}
    Notebook.Stroke at(Notebook.Stroke stroke,long time){Entry e=byStroke.get(stroke);if(e==null||time>=e.end)return stroke;if(time<e.start)return null;int n=stroke.points.size();int count=Math.max(1,Math.min(n,(int)Math.ceil(n*(time-e.start)/(double)Math.max(1,e.end-e.start))));if(stroke.recordedAt>0&&stroke.points.get(0).time>0&&stroke.points.get(n-1).time>stroke.points.get(0).time){long target=stroke.points.get(0).time+(long)((stroke.points.get(n-1).time-stroke.points.get(0).time)*(time-e.start)/(double)(e.end-e.start));count=1;while(count<n&&stroke.points.get(count).time<=target)count++;}Notebook.Stroke partial=stroke.emptyCopy();partial.shape=stroke.shape;partial.points.addAll(stroke.points.subList(0,count));partial.eraseMarks.addAll(stroke.eraseMarks);return partial;}
}
