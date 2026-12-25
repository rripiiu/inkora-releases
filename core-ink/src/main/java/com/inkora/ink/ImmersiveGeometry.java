package com.inkora.ink;

/** Pure placement for overlay controls, independent from the document viewport. */
public final class ImmersiveGeometry {
    private ImmersiveGeometry(){}
    public static float clamp(float x,float lo,float hi){return Math.max(lo,Math.min(Math.max(lo,hi),x));}
    public static int[] place(int l,int t,int r,int b,int w,int h,float fx,float fy,int gap,int[][] obstacles){
        int maxX=Math.max(l,r-w),maxY=Math.max(t,b-h);
        int desiredX=Math.round(l+clamp(fx,0,1)*(maxX-l)),desiredY=Math.round(t+clamp(fy,0,1)*(maxY-t));
        int[] xs=new int[3+obstacles.length*2],ys=new int[3+obstacles.length*2];xs[0]=desiredX;xs[1]=l;xs[2]=maxX;ys[0]=desiredY;ys[1]=t;ys[2]=maxY;
        for(int i=0;i<obstacles.length;i++){int[] q=obstacles[i];xs[3+2*i]=q[0]-gap-w;xs[4+2*i]=q[2]+gap;ys[3+2*i]=q[1]-gap-h;ys[4+2*i]=q[3]+gap;}
        int bestX=desiredX,bestY=desiredY;long score=Long.MAX_VALUE;
        for(int xx:xs)for(int yy:ys){int x=(int)clamp(xx,l,maxX),y=(int)clamp(yy,t,maxY);long overlap=0;for(int[] q:obstacles){int iw=Math.max(0,Math.min(x+w+gap,q[2])-Math.max(x-gap,q[0])),ih=Math.max(0,Math.min(y+h+gap,q[3])-Math.max(y-gap,q[1]));overlap+=(long)iw*ih;}long dx=x-desiredX,dy=y-desiredY;long s=overlap*100000L+dx*dx+dy*dy;if(s<score){score=s;bestX=x;bestY=y;}}
        return new int[]{bestX,bestY};
    }
    public static float fraction(float x,int lo,int hi,int size){return hi-lo<=size?0:clamp((x-lo)/(hi-lo-size),0,1);}
    public static float snap(float p){return p<.08f?0:p>.92f?1:p;}
}
