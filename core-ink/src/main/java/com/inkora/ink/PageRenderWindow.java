package com.inkora.ink;

/** Screen-space selection for continuous pages. The returned window is independent of pan rebasing. */
public record PageRenderWindow(int first, int last, int center, int neighbor) {
    public static PageRenderWindow visible(int anchor, int count, double offset, int extent,
                                           double scale, double stride, double sheet, int direction) {
        if (count < 1 || extent <= 0 || !(scale > 0 && stride > 0 && sheet > 0)) return empty();
        // A viewport that starts in a gap does not intersect the preceding sheet.
        int first = Math.max(0, anchor + (int) Math.floor((-offset / scale - sheet) / stride) + 1);
        int last = Math.min(count - 1, anchor + (int) Math.ceil((extent - offset) / scale / stride) - 1);
        if (first > last) return empty();
        int midpoint = anchor + (int) Math.floor((extent * .5 - offset) / scale / stride);
        int center = Math.max(first, Math.min(last, midpoint));
        int near = direction < 0 ? first - 1 : last + 1;
        if (near < 0 || near >= count) near = direction < 0 ? last + 1 : first - 1;
        return new PageRenderWindow(first, last, center, near >= 0 && near < count ? near : -1);
    }

    public static PageRenderWindow empty() { return new PageRenderWindow(0, -1, 0, -1); }

    public boolean wants(int page) {
        return first <= last && ((page >= first && page <= last) || page == neighbor);
    }

    private static final int[] BUCKETS = {384, 704, 1024, 1280, 1536};

    public static int quality(double projectedLongestEdge, int maximum) {
        for (int bucket : BUCKETS) {
            if (bucket >= projectedLongestEdge || bucket >= maximum) return Math.min(bucket, maximum);
        }
        return maximum;
    }

    public static boolean canDisplay(int resolution, double projectedLongestEdge, boolean moving) {
        return resolution >= projectedLongestEdge * (moving ? .68 : 1);
    }
}
