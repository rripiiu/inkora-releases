package com.inkora.ink;
/** Deterministic local spaced repetition schedule. */
public final class ReviewSchedule {
 public static final long DAY=86400000L;
 private ReviewSchedule(){}
 public static int interval(int previous,boolean knew){return knew?Math.min(60,Math.max(1,previous*2)):0;}
 public static long due(long now,int previous,boolean knew){return now+(knew?interval(previous,true)*DAY:10*60*1000L);}
}
