package com.inkora.app;

import java.util.function.Consumer;

/** A studio action keeps the address it was opened with across tool and pane switches. */
final class PenTarget {
    final MainActivity activity;
    final int slot;
    private final int brush;
    private final InkView source;

    PenTarget(MainActivity activity, int slot) {
        this(activity, slot, activity.activeTool, activity.ink);
    }

    private PenTarget(MainActivity activity, int slot, int brush, InkView source) {
        this.activity = activity;
        this.slot = slot;
        this.brush = brush;
        this.source = source;
    }

    private boolean active() {
        return activity.ink != null && activity.activePenSlot() == slot &&
                (slot >= 0 || activity.ink == source && activity.activeTool == brush);
    }

    PenProfile profile() {
        if (slot >= 0) return PenProfile.toolbar(activity.prefs, slot);
        if (active()) return PenProfile.capture(source);
        return PenProfile.read(activity.prefs, "pen." + brush + ".", brush);
    }

    PenProfile preview(int instrument) {
        PenProfile pen = profile();
        if (slot >= 0) pen.brush = instrument;
        else if (pen.brush != instrument)
            return PenProfile.read(activity.prefs, "pen." + instrument + ".", instrument);
        return pen;
    }

    void edit(Consumer<PenProfile> change) {
        PenProfile pen = profile();
        change.accept(pen);
        save(pen);
    }

    void save(PenProfile pen) {
        if (slot < 0 && active() && pen.smartHold != activity.ink.smartHold) {
            activity.prefs.edit().putBoolean("smartHold",pen.smartHold).apply();
        }
        if (!active()) {
            pen.save(activity.prefs,slot);
            activity.refreshInkIcons();
            return;
        }
        if (activity.activeTool != pen.brush) {
            pen.save(activity.prefs,slot);
            activity.selectTool(pen.brush,slot);
        } else {
            pen.apply(activity.ink);
        }
        activity.captureEditorSettings();
    }

    PenTarget choose(int instrument) {
        if (slot >= 0) {
            if (PenProfile.isPen(instrument)) edit(pen -> pen.brush = instrument);
            return this;
        }
        if (active() && brush != instrument) {
            activity.persistPen();
            activity.selectTool(instrument);
            activity.captureEditorSettings();
        }
        return new PenTarget(activity, slot, instrument, source);
    }

    void reset() {
        save(PenProfile.defaults(profile().brush, true));
    }
}
