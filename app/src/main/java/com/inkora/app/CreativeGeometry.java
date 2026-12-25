package com.inkora.app;

import com.inkora.ink.Viewport;

/** Mapping from magnified panel pixels to original canvas coordinates. */
final class CreativeGeometry {
    static float[] zoomMatrix(Viewport viewport,float x,float y,float zoomScale){if(!Float.isFinite(zoomScale)||zoomScale<=0)throw new IllegalArgumentException("Invalid magnification");Viewport.State v=viewport.state();double cs=Math.cos(v.angle()),sn=Math.sin(v.angle()),s=v.scale()/zoomScale;Viewport.Point origin=viewport.toScreen(x,y);return new float[]{(float)(s*cs),(float)(-s*sn),(float)origin.x(),(float)(s*sn),(float)(s*cs),(float)origin.y(),0,0,1};}
}
