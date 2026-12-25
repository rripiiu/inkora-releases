package com.inkora.ink;

/** Version 3 profiles, independent of legacy PenDynamics. */
public final class FluidBrush {
    private FluidBrush(){}
    public static boolean pressure(int id){return PenDynamics.pressure(id)||id>=18;}
    public static boolean tilt(int id){return id==8||id==9||id==18||id==19||id==20;}
    public static float width(int id,float p,float speed,float angle,float nib,float phase,float tilt,boolean enabled){
        p=enabled?Math.max(.05f,Math.min(1,p)):1;speed=Math.max(0,Math.min(1,speed));float end=Math.min(1,Math.min(phase,1-phase)*10);float side=(float)Math.abs(Math.sin(angle-nib));float shade=Math.max(0,Math.min(1,tilt));
        switch(id){
            case 0:return (.85f+.15f*p)*(1-.06f*speed);
            case 1:return .72f;
            case 4:return (.18f+.82f*p)*(.38f+.62f*side)*(.48f+.52f*end)*(1-.12f*speed);
            case 5:return (.10f+.90f*p)*(.14f+.86f*end)*(1-.23f*speed);
            case 6:return (1.08f+.12f*p)*(1-.02f*speed);
            case 7:return 1;
            case 8:return (.42f+.58f*p)*(1+1.35f*shade);
            case 9:return .52f+.12f*p+.16f*shade;
            case 10:case 11:return (.12f+.88f*side)*(.8f+.2f*p);
            case 12:return 1;
            case 13:return .65f+.35f*p;
            case 18:return (.52f+.48f*p)*(1+.35f*shade);
            case 19:return (.40f+.60f*p)*(1+.45f*shade);
            case 20:return (.60f+.40f*p)*(1+.28f*shade);
            default:return PenDynamics.width(id,p,speed,angle,nib,phase,enabled);
        }
    }
    public static float density(int id){switch(id){case 0:return .92f;case 4:return 1;case 6:return 1;case 8:return .34f;case 9:return .54f;case 12:return .76f;case 13:return .82f;case 18:return .25f;case 19:return .38f;case 20:return .57f;default:return 1;}}
}
