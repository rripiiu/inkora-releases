package com.inkora.ink;
/** Physical print dimensions are independent from legacy logical ink coordinates. */
public final class PaperSize {
    private PaperSize(){}
    public static int logical(float mm){validate(mm);return Math.round(mm*800/210);}
    public static int points(float mm){validate(mm);return Math.round(mm*72/25.4f);}
    private static void validate(float mm){if(!Float.isFinite(mm)||mm<50||mm>800)throw new IllegalArgumentException("50–800 mm");}
}
