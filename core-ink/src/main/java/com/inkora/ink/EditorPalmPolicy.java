package com.inkora.ink;

/** Heuristic overlay protection when the hardware does not classify palms. */
public final class EditorPalmPolicy {
    private EditorPalmPolicy(){}
    public static boolean rejectFinger(boolean overlay,boolean stylusDown,long sinceStylus,float size,int sensitivity){
        // Contact size and hover alone are unreliable on many devices. A real
        // standalone finger must remain capable of operating every control.
        return overlay && stylusDown;
    }
}
