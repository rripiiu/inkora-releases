package com.inkora.ink;

/** Independent instrument dynamics; old strokes never use these profiles. */
public final class PenDynamics {
    public static boolean pressure(int id){return id==0||id==4||id==5||id==6||id==8||id==9||id==10||id==11||id==13;}
    public static float width(int id,float p,float velocity,float direction,float nibAngle,float phase,boolean hasPressure){
        p=hasPressure?Math.max(.05f,Math.min(1,p)):1;float speed=Math.max(0,Math.min(1,velocity));float ends=Math.min(1,Math.min(phase,1-phase)*12);switch(id){
            case 0:return (.70f+.30f*p)*(1-.12f*speed);
            case 1:return .92f;
            case 2:return 1;
            case 4:return (.22f+.78f*p)*(1-.20f*speed)*(.70f+.30f*ends);
            case 5:return (.12f+.88f*p)*(1-.25f*speed)*(.18f+.82f*ends);
            case 6:return (.85f+.15f*p)*(1-.04f*speed);
            case 7:return .99f;
            case 8:return (.35f+.65f*p)*(1-.12f*speed);
            case 9:return (.83f+.17f*p);
            case 10:case 11:return (.16f+.84f*(float)Math.abs(Math.sin(direction-nibAngle)))*(.76f+.24f*p);
            case 12:return .98f;
            case 13:return (.62f+.38f*p)*(1-.08f*speed);
            case 14:return .8f;
            case 15:return 1;
            case 16:return 1;
            default:return 1;
        }
    }
    public static float density(int id){switch(id){case 8:return .64f;case 9:return .83f;case 4:return .97f;case 0:return .91f;case 5:return .93f;case 12:return .88f;case 13:return .82f;default:return 1;}}
}
