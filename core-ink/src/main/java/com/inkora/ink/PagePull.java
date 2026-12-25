package com.inkora.ink;

/** Release gate for a direct, single-finger drag at the true bottom of a notebook. */
public final class PagePull {
    private static final long MIN_PULL_MS = 65;
    private long pullingSince = -1;
    private double distance;

    public static double position(double current, double delta, double bottom, double top,
                                  double allowance) {
        return Math.max(bottom - allowance, Math.min(top, current + delta));
    }

    /** Map the uncompressed drag to a bounded overscroll, reversibly. */
    public static double resistedPosition(double current,double delta,double end,double start,double limit) {
        if(limit<=0)return position(current,delta,end,start,0);
        double visual=Math.max(0,Math.min(limit*.99,end-current));
        double raw=visual==0?end-current:limit*visual/(limit-visual);
        raw+=-delta;
        if(raw<=0)return Math.min(start,end-raw);
        return end-limit*raw/(limit+raw);
    }

    public void track(double position, double bottom, long time) {
        distance = Math.max(0, bottom - position);
        if (distance == 0) pullingSince = -1;
        else if (pullingSince < 0) pullingSince = time;
    }

    public boolean ready(double threshold) {
        return distance >= threshold;
    }

    public boolean release(long time, double threshold, boolean eligible, boolean fling) {
        boolean append = eligible && !fling && ready(threshold) &&
                pullingSince >= 0 && time - pullingSince >= MIN_PULL_MS;
        reset();
        return append;
    }

    public double distance() { return distance; }

    public void reset() {
        distance = 0;
        pullingSince = -1;
    }
}
