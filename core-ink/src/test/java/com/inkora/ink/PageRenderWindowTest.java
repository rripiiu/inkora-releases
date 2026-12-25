package com.inkora.ink;

public final class PageRenderWindowTest {
    public static void main(String[] args) {
        PageRenderWindow down = PageRenderWindow.visible(0, 12, -700, 700, 1, 1000, 950, 1);
        assert down.first() == 0 && down.last() == 1 && down.neighbor() == 2;
        PageRenderWindow up = PageRenderWindow.visible(0, 12, -1700, 700, 1, 1000, 950, -1);
        assert up.first() == 1 && up.last() == 2 && up.neighbor() == 0;
        assert up.wants(0) && !up.wants(3);
        PageRenderWindow rebased = PageRenderWindow.visible(2, 12, 300, 700, 1, 1000, 950, -1);
        assert up.equals(rebased);
        PageRenderWindow gap = PageRenderWindow.visible(0, 12, -960, 40, 1, 1000, 950, 1);
        assert gap.first() > gap.last() && !gap.wants(1);
        PageRenderWindow zoomed = PageRenderWindow.visible(4, 12, -1800, 700, 2, 1000, 950, 1);
        assert zoomed.first() == 4 && zoomed.last() == 5;
        assert PageRenderWindow.quality(840, 1280) == 1024;
        assert PageRenderWindow.quality(1960, 1280) == 1280;
        assert PageRenderWindow.canDisplay(1280, 1500, true);
        assert !PageRenderWindow.canDisplay(1280, 1500, false);
        assert !PageRenderWindow.canDisplay(704, 1500, true);
    }
}
