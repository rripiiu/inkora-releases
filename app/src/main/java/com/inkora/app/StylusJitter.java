package com.inkora.app;

/** Repairs only short lateral excursions that return to an established direction.
 * All distances are in screen dp, independent of document zoom. No predicted samples. */
final class StylusJitter {
    private StylusJitter(){}
    static int excursion(float[] x,float[] y,long[] time,int n,float unit){
        if(n<5||!Float.isFinite(unit)||unit<=0)return 0;
        int end=n-1;
        for(int count=1;count<=3;count++){
            int anchor=end-count-1;if(anchor<2)break;
            if(time[end]<time[anchor]||time[end]-time[anchor]>90)continue;
            float ax=x[anchor],ay=y[anchor],dx=ax-x[anchor-2],dy=ay-y[anchor-2];
            double len=Math.hypot(dx,dy);if(len<2*unit)continue;
            double ux=dx/len,uy=dy/len;
            double midAlong=(x[anchor-1]-x[anchor-2])*ux+(y[anchor-1]-y[anchor-2])*uy;
            double midSide=Math.abs((x[anchor-1]-x[anchor-2])*(-uy)+(y[anchor-1]-y[anchor-2])*ux);
            if(midAlong<0||midAlong>len||midSide>.65*unit+.12*len)continue;
            double along=(x[end]-ax)*ux+(y[end]-ay)*uy,side=(x[end]-ax)*(-uy)+(y[end]-ay)*ux;
            if(along<1.5*unit||along>38*unit||Math.abs(side)>1.5*unit+.14*along)continue;
            boolean valid=true;double sign=0,previous=-unit;
            for(int k=anchor+1;k<end;k++){
                double progress=(x[k]-ax)*ux+(y[k]-ay)*uy;
                double deviation=(x[k]-ax)*(-uy)+(y[k]-ay)*ux-side*progress/along;
                if(progress<previous-unit||progress<-unit||progress>along+unit||Math.abs(deviation)<1.6*unit||Math.abs(deviation)>28*unit||sign!=0&&Math.signum(deviation)!=sign){valid=false;break;}
                sign=Math.signum(deviation);previous=progress;
            }
            if(valid)return count;
        }
        // A single abnormal jump may travel along the writing direction, not only sideways.
        // Require a stable incoming segment and a return within the normal sample cadence.
        if(n>=5){
            int a=end-2,o=end-1;
            long dt=time[end]-time[a];
            float dx=x[a]-x[a-2],dy=y[a]-y[a-2];
            double len=Math.hypot(dx,dy);
            if(dt>0&&dt<=70&&time[o]>time[a]&&time[o]<=time[end]&&len>=2*unit){
                double ux=dx/len,uy=dy/len;
                double mid=(x[a-1]-x[a-2])*ux+(y[a-1]-y[a-2])*uy;
                double midSide=Math.abs((x[a-1]-x[a-2])*(-uy)+(y[a-1]-y[a-2])*ux);
                double along=(x[end]-x[a])*ux+(y[end]-y[a])*uy,side=(x[end]-x[a])*(-uy)+(y[end]-y[a])*ux;
                double progress=(x[o]-x[a])*ux+(y[o]-y[a])*uy;
                double jump=Math.hypot(x[o]-x[a],y[o]-y[a]),back=Math.hypot(x[o]-x[end],y[o]-y[end]);
                if(mid>=0&&mid<=len&&midSide<=.65*unit+.12*len&&along>=1.5*unit&&along<=38*unit&&Math.abs(side)<=1.5*unit+.14*along
                    &&(progress<-Math.max(8*unit,2*len)||progress>along+Math.max(8*unit,2*len))
                    &&Math.min(jump,back)>Math.max(10*unit,2*len)&&Math.max(jump,back)<=80*unit)return 1;
            }
        }
        return 0;
    }
    static boolean repair(Notebook.Stroke stroke,float unit){return repairCount(stroke,unit)>0;}
    static int repairCount(Notebook.Stroke stroke,float unit){
        int size=stroke.points.size(),n=Math.min(7,size);if(n<5)return 0;
        // The bounded window is reused per input thread to avoid per-sample allocation.
        Window w=WINDOW.get();
        for(int i=0;i<n;i++){Notebook.Sample p=stroke.points.get(size-n+i);w.x[i]=p.x;w.y[i]=p.y;w.time[i]=p.time;}
        int count=excursion(w.x,w.y,w.time,n,unit);if(count==0)return 0;
        int end=size-1,anchor=end-count-1;
        Notebook.Sample a=stroke.points.get(anchor),b=stroke.points.get(end);
        float dx=b.x-a.x,dy=b.y-a.y,l2=dx*dx+dy*dy;if(l2<=0)return 0;
        for(int i=anchor+1;i<end;i++){Notebook.Sample p=stroke.points.get(i);float t=((p.x-a.x)*dx+(p.y-a.y)*dy)/l2;if(t<0||t>1)t=b.time>a.time?(float)(p.time-a.time)/(b.time-a.time):(float)(i-anchor)/(end-anchor);t=Math.max(0,Math.min(1,t));stroke.points.set(i,new Notebook.Sample(a.x+dx*t,a.y+dy*t,p.pressure,p.time));}
        return count;
    }
    private static final class Window{final float[] x=new float[7],y=new float[7];final long[] time=new long[7];}
    private static final ThreadLocal<Window> WINDOW=ThreadLocal.withInitial(Window::new);
}
