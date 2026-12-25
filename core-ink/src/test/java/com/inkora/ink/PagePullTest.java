package com.inkora.ink;

public final class PagePullTest {
    public static void main(String[] args) {
        double first=PagePull.resistedPosition(0,-100,0,400,96);
        double second=PagePull.resistedPosition(first,-100,0,400,96);
        check(first<0&&first>-100&&first-second<-first&&second>-96,"Progressive resistance");
        double reversed=PagePull.resistedPosition(second,100,0,400,96);
        check(Math.abs(reversed-first)<.001,"Reversing the drag reverses progress");
        check(PagePull.resistedPosition(250,-100,0,400,96)==150,"Normal scroll is unchanged");

        PagePull pull = new PagePull();
        double bottom = -1100, top = 12, threshold = 80, allowance = 108;
        double start = -880;
        double position = PagePull.position(start, -180, bottom, top, allowance);
        pull.track(position, bottom, 150);
        check(pull.distance() == 0, "Hint before reaching the bottom");
        position = PagePull.position(position, -65, bottom, top, allowance);
        pull.track(position, bottom, 260);
        check(!pull.ready(threshold), "Threshold armed too early");
        position = PagePull.position(position, -60, bottom, top, allowance);
        pull.track(position, bottom, 590);
        check(pull.ready(threshold), "Slow pull after scrolling from above");
        check(pull.release(630, threshold, true, false), "One append on release");
        check(!pull.release(700, threshold, true, false), "Duplicate append");

        pull.track(bottom-threshold+1, bottom, 0);
        check(!pull.release(1000, threshold, true, false), "Below threshold");
        pull.track(bottom-allowance, bottom, 0);
        position = PagePull.position(bottom-allowance, 60, bottom, top, allowance);
        pull.track(position, bottom, 150);
        check(!pull.ready(threshold), "Reversing disarms the hint");
        check(!pull.release(200, threshold, true, false), "Reversed pull appended");
        pull.track(bottom-allowance, bottom, 0);
        check(!pull.release(200, threshold, false, false), "Cancel, lock, pinch or rejected pointer");
        pull.track(bottom-allowance, bottom, 0);
        check(!pull.release(200, threshold, true, true), "Fast lift");
        pull.track(bottom-allowance, bottom, 50);
        check(!pull.release(51, threshold, true, false), "Flick through bottom");
        check(PagePull.position(start, -1000, bottom, top, 0)==bottom, "Wheel/pinch clamp");
        System.out.println("PagePullTest PASS: slow same-gesture pull, one release, threshold reversal, cancellation and fling rejection");
    }

    private static void check(boolean condition, String message) {
        if(!condition)throw new AssertionError(message);
    }
}
