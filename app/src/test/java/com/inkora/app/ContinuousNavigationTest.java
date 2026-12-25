package com.inkora.app;

import com.inkora.ink.PageFlow;
import com.inkora.ink.PagePull;
import com.inkora.ink.Viewport;

public final class ContinuousNavigationTest {
    private static final double WIDTH = 1280, HEIGHT = 800, PAPER_WIDTH = 800,
        PAPER_HEIGHT = 1100, MARGIN = 12;

    public static void main(String[] args) {
        double fit = (HEIGHT - 2*MARGIN)/PAPER_HEIGHT;
        PdfPageStrip strip = new PdfPageStrip(new int[]{800, 640, 900, 700, 810, 700, 800, 600},
            new int[]{1100, 900, 1400, 1024, 1100, 1000, 800, 1300}, 44);
        System.out.println("zoom,baseline_travel_px,updated_travel_px,pdf_pptx_travel_px");
        for (double zoom : new double[]{1, fit, .25}) {
            Viewport view = Viewport.restore(new Viewport.State(zoom, 0, -50, 0, 10, 0));
            double high = MARGIN + 10*PAPER_HEIGHT*zoom;
            double low = PageFlow.bottomLimit(10, 24, zoom, PAPER_HEIGHT, 0, HEIGHT, MARGIN);
            double legacyLow = Math.min(MARGIN, HEIGHT - MARGIN - PAPER_HEIGHT*zoom) - 13*PAPER_HEIGHT*zoom;
            double start = view.state().y();
            double before = PagePull.position(start, -200, legacyLow, high, 0)-start;
            view.pan(0, PageFlow.pan(start, -200, low, high)-start);
            double after = view.state().y()-start;
            double pdf = PageFlow.pan(-50, -200, strip.low(2, false, zoom, HEIGHT, MARGIN),
                MARGIN+strip.offset(2, false)*zoom)+50;
            equal(-200, before);
            equal(-200, after);
            equal(-200, pdf);
            double x = (WIDTH-PAPER_WIDTH*zoom)/2;
            equal(x+10, PageFlow.crossAxis(x, 10, PAPER_WIDTH*zoom, WIDTH));
            equal(WIDTH-PAPER_WIDTH*zoom, PageFlow.crossAxis(x, WIDTH, PAPER_WIDTH*zoom, WIDTH));
            System.out.printf(java.util.Locale.ROOT, "%.3f,%.0f,%.0f,%.0f%n",
                zoom, -before, -after, -pdf);
        }

        // At minimum zoom the last sheet can still sit at the top margin.
        // Only a deliberate direct drag may go past that notebook endpoint.
        double low = PageFlow.bottomLimit(0, 24, .25, PAPER_HEIGHT, 0, HEIGHT, MARGIN);
        equal(MARGIN, low + 23*PAPER_HEIGHT*.25);
        equal(low, PageFlow.pan(low+120, -800, low, MARGIN));
        equal(low-108, PageFlow.pan(low+120, -800, low-108, MARGIN));
        equal(low-20, PageFlow.pan(low-45, 25, low, MARGIN));
        equal(low-45, PageFlow.pan(low-45, -25, low, MARGIN));

        Viewport pinch = Viewport.restore(new Viewport.State(1, 40, -100, 0, 0, 0));
        Viewport.Point doc = pinch.toDocument(380, 400);
        pinch.pinch(.25, 380, 400, 400, 420);
        Viewport.Point screen = pinch.toScreen(doc.x(), doc.y());
        equal(400, screen.x());
        equal(420, screen.y());
        double origin = pinch.state().y();
        double handoff = PageFlow.pan(origin, -40, low, MARGIN);
        equal(-40, handoff-origin);
        pinch.setLocks(Viewport.FULL);
        pinch.pan(0, handoff-origin);
        equal(origin, pinch.state().y());

        if (NotebookPagePreviews.resolution(275) != 384 ||
            NotebookPagePreviews.resolution(600) != 704 ||
            NotebookPagePreviews.resolution(800) != 0) {
            throw new AssertionError("Incorrect preview tier");
        }
    }

    private static void equal(double expected,double actual) {
        if (Math.abs(expected-actual)>1e-6)
            throw new AssertionError("Expected "+expected+", got "+actual);
    }
}
