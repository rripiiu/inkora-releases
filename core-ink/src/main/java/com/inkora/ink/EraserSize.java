package com.inkora.ink;
public final class EraserSize{private EraserSize(){}public static float radius(float diameter,float density,float zoom,boolean screen,float pressure){return Math.max(.1f,Math.max(4,Math.min(160,diameter))*.5f*(screen?density/Math.max(.25f,zoom):1)*Math.max(.35f,Math.min(1,pressure)));}}
