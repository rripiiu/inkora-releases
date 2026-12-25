package com.inkora.ink;

/** Local three-point smoothing, preserving endpoints and sharp corners. */
public final class StrokeMath {
    private StrokeMath(){}
    public static float smooth(float prev,float center,float next,float amount,float corner){
        float w=Math.max(0,Math.min(1,amount))*Math.max(0,Math.min(1,corner))*.28f;
        return center+w*(prev+next-2*center);
    }
    public static float corner(float ax,float ay,float bx,float by,float cx,float cy){
        float ux=bx-ax,uy=by-ay,vx=cx-bx,vy=cy-by;
        double length=Math.hypot(ux,uy)*Math.hypot(vx,vy);
        return length<.00001?0:(float)Math.max(0,(ux*vx+uy*vy)/length);
    }
    public static float pressure(float value,float sensitivity){
        return (float)Math.pow(Math.max(.05f,Math.min(1,value)),Math.max(.25f,Math.min(3,sensitivity)));
    }
}
