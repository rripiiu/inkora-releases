package com.inkora.app;

import android.content.SharedPreferences;
import com.inkora.ink.FluidBrush;

/** Stored brush settings. Color includes the user's opacity. */
final class PenProfile {
    private static final float[] WIDTHS = {4,2,23,16,5,8,5,1.5f,3,1.5f,8,9,14,6,9,4,4,5,20,12,10};
    int brush, color;
    float width, smoothing, sensitivity, nibAngle;
    boolean pressure, square, behind, tilt, smartHold;

    static boolean isPen(int brush) {
        return brush >= 0 && brush < WIDTHS.length && brush != 3;
    }

    static PenProfile defaults(int brush, boolean smartHold) {
        PenProfile pen = new PenProfile();
        pen.brush = brush;
        pen.color = brush == 2 ? 0x66ffe58a : brush == 12 ? 0xcc2455b8
                : brush == 14 ? 0xff00b8f0 : brush == 17 ? 0xffff453a : 0xff17171c;
        pen.width = WIDTHS[brush];
        pen.smoothing = .45f;
        pen.sensitivity = 1;
        pen.nibAngle = brush == 11 ? -.75f : .75f;
        pen.pressure = FluidBrush.pressure(brush);
        pen.square = true;
        pen.tilt = true;
        pen.smartHold = smartHold;
        return pen;
    }

    static PenProfile read(SharedPreferences p, String key, int brush) {
        PenProfile pen = defaults(brush, p.getBoolean("smartHold", true));
        pen.color = p.getInt(key + "color", pen.color);
        pen.width = p.getFloat(key + "width", pen.width);
        pen.smoothing = p.getFloat(key + "smooth", pen.smoothing);
        pen.sensitivity = p.getFloat(key + "sensitivity", pen.sensitivity);
        pen.nibAngle = p.getFloat(key + "nibAngle", pen.nibAngle);
        pen.pressure = p.getBoolean(key + "pressure", pen.pressure);
        pen.square = p.getBoolean(key + "square", pen.square);
        pen.behind = p.getBoolean(key + "behind", pen.behind);
        pen.tilt = p.getBoolean(key + "tilt", pen.tilt);
        pen.smartHold = p.getBoolean(key + "smartHold", pen.smartHold);
        return pen;
    }

    static PenProfile toolbar(SharedPreferences prefs, int slot) {
        String prefix = "toolbar.pen." + slot + ".";
        int defaultBrush = slot == 0 ? 0 : 8;
        int brush = prefs.getInt(prefix + "brush",
                slot == 0 ? prefs.getInt("midnight.lastPen", defaultBrush) : defaultBrush);
        if (!isPen(brush)) brush = defaultBrush;
        String profile = prefix + "profile.";
        if (prefs.contains(profile + "color")) return read(prefs, profile, brush);
        String old = prefix + brush + ".";
        PenProfile pen = read(prefs, prefs.contains(old + "color") ? old : "pen." + brush + ".", brush);
        pen.save(prefs, slot);
        return pen;
    }

    void save(SharedPreferences prefs, int slot) {
        String key = slot < 0 ? "pen." + brush + "." : "toolbar.pen." + slot + ".profile.";
        SharedPreferences.Editor edit = prefs.edit()
                .putInt(key + "color", color).putFloat(key + "width", width)
                .putFloat(key + "smooth", smoothing).putFloat(key + "sensitivity", sensitivity)
                .putFloat(key + "nibAngle", nibAngle).putBoolean(key + "pressure", pressure)
                .putBoolean(key + "square", square).putBoolean(key + "behind", behind)
                .putBoolean(key + "tilt", tilt);
        if (slot >= 0) edit.putInt("toolbar.pen." + slot + ".brush", brush)
                .putBoolean(key + "smartHold", smartHold);
        edit.apply();
    }

    static PenProfile capture(InkView ink) {
        PenProfile pen = new PenProfile();
        pen.brush = ink.brush;
        pen.color = ink.color;
        pen.width = ink.width;
        pen.smoothing = ink.smoothing;
        pen.sensitivity = ink.sensitivity;
        pen.nibAngle = ink.nibAngle;
        pen.pressure = ink.pressureEnabled;
        pen.square = ink.squareNib;
        pen.behind = ink.highlightBehind;
        pen.tilt = ink.tiltEnabled;
        pen.smartHold = ink.smartHold;
        return pen;
    }

    void apply(InkView ink) {
        ink.color = color;
        ink.width = width;
        ink.smoothing = smoothing;
        ink.sensitivity = sensitivity;
        ink.nibAngle = nibAngle;
        ink.pressureEnabled = pressure;
        ink.squareNib = square;
        ink.highlightBehind = behind;
        ink.tiltEnabled = tilt;
        ink.smartHold = smartHold;
    }

    void stylePreview(Notebook.Stroke stroke) {
        stroke.brush = brush;
        stroke.engine = brush == 2 || brush >= 14 && brush <= 17 ? 1 : 3;
        stroke.tilt = tilt ? .35f : -1;
        stroke.squareNib = square;
        stroke.nibAngle = nibAngle;
        stroke.smoothing = smoothing;
        stroke.sensitivity = sensitivity;
        stroke.pressureEnabled = pressure;
    }
}
