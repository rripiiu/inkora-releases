package com.inkora.ink;

public final class PageLockModesTest {
    public static void main(String[] args) {
        Viewport viewport = new Viewport();
        viewport.pan(14, 28);
        viewport.zoom(1.75, 90, 100);
        viewport.setLocks(Viewport.FULL);
        Viewport.State locked = viewport.state();
        viewport.pan(100, 120);
        viewport.pinch(2.0, 90, 100, 110, 120);
        viewport.rotate(Math.PI / 2);
        if (viewport.navigate(1, 3) || !locked.equals(viewport.state())) {
            throw new AssertionError("Full lock changed the visible page");
        }

        viewport.setLocks(Viewport.ZOOM);
        Viewport.State zoomOnly = viewport.state();
        if (zoomOnly.x() != locked.x() || zoomOnly.y() != locked.y()
                || zoomOnly.scale() != locked.scale()) {
            throw new AssertionError("Switching mode moved the page");
        }
        viewport.pan(0, 40);
        viewport.pinch(2.0, 90, 100, 90, 100);
        if (!viewport.navigate(1, 3) || viewport.state().scale() != locked.scale()
                || viewport.state().y() != locked.y() + 40) {
            throw new AssertionError("Zoom-only lock should allow movement and navigation");
        }
        System.out.println("PageLockModesTest passed");
    }
}
