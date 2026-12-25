package com.inkora.ink;

/** Tool IDs match Android MotionEvent constants; unknown input fails closed. */
public final class InputPolicy {
    public static final int FINGER=1, STYLUS=2, MOUSE=3, ERASER=4;
    private InputPolicy(){}
    public static boolean canInk(int tool){return tool==STYLUS||tool==ERASER;}
}
