package com.inkora.app;

import java.util.*;

/** Local document-space grouping. No language model, rasterization, or global dot cleanup. */
final class SmartWordErase {
    static final int WORD=0, STROKE=1, PARTIAL=2;
    static int mode(int value){return value>=WORD&&value<=PARTIAL?value:WORD;}
    static final class Box {
        final Notebook.Stroke stroke; final float l,t,r,b;
        Box(Notebook.Stroke s){stroke=s;float x=Float.MAX_VALUE,y=x,xx=-x,yy=-x;for(Notebook.Sample p:s.points){x=Math.min(x,p.x);y=Math.min(y,p.y);xx=Math.max(xx,p.x);yy=Math.max(yy,p.y);}float pad=Math.max(.3f,s.size*.25f);l=x-pad;t=y-pad;r=xx+pad;b=yy+pad;}
        float h(){return b-t;} float w(){return r-l;} float cy(){return (t+b)/2;} float cx(){return (l+r)/2;}
    }
    static float gap(float a,float b,float c,float d){return Math.max(0,Math.max(a,c)-Math.min(b,d));}
    static boolean mark(Box x,float h){return x.h()<h*.34f&&x.w()<h*.95f;}
    static boolean bar(Box x,float h){return x.w()>h*2.8f&&x.h()<h*.27f;}
    static boolean body(Box x,float h){return x.h()>=h*.34f&&x.h()<=h*2.5f&&!bar(x,h);}
    static boolean sameLine(Box a,Box x,float h){return Math.abs(a.cy()-x.cy())<=h*.58f&&Math.min(a.b,x.b)-Math.max(a.t,x.t)>=-h*.06f;}
    static float height(List<Box> boxes,Set<Notebook.Stroke> hits,float u){ArrayList<Float> heights=new ArrayList<>(),local=new ArrayList<>();for(Box b:boxes)if(b.h()>=5*u&&b.h()<=100*u){local.add(b.h());if(hits.contains(b.stroke))heights.add(b.h());}if(local.isEmpty())return 14*u;Collections.sort(local);float base=local.get(local.size()/2);if(heights.isEmpty())return Math.max(8*u,base);Collections.sort(heights);return Math.max(8*u,Math.max(base*.7f,heights.get(heights.size()/2)));}
    /** Return only actual stroke identities. Each direct hit can seed a word; detached marks
     * are assigned to the closest compatible body, never expanded as bridges between words. */
    static LinkedHashSet<Notebook.Stroke> targets(Collection<Notebook.Stroke> nearby,Collection<Notebook.Stroke> direct,float u,int mode){
        LinkedHashSet<Notebook.Stroke> out=new LinkedHashSet<>(direct);if(mode!=WORD||nearby.size()>480||direct.isEmpty())return out;
        ArrayList<Box> boxes=new ArrayList<>();for(Notebook.Stroke s:nearby)if(!s.points.isEmpty()&&s.brush!=2&&s.shape.isEmpty())boxes.add(new Box(s));
        float h=height(boxes,out,u);float join=Math.max(2*u,h*.28f);
        IdentityHashMap<Box,Box> owners=new IdentityHashMap<>();
        for(Box m:boxes)if(mark(m,h)){Box best=null;float score=Float.MAX_VALUE,second=Float.MAX_VALUE;
            for(Box x:boxes)if(body(x,h)){float gx=gap(m.l,m.r,x.l,x.r),gy=gap(m.t,m.b,x.t,x.b);if(gx>h*.12f||gy>h*.55f||Math.abs(m.cy()-x.cy())>h*1.18f)continue;
                float cost=gx*3+gy+Math.abs(m.cx()-Math.max(x.l,Math.min(x.r,m.cx())))*2;
                if(cost<score){second=score;score=cost;best=x;}else second=Math.min(second,cost);
            }
            // Prefer preservation if two distinct lines compete for a detached dot.
            if(best!=null){boolean ambiguous=false;if(second-score<h*.12f)for(Box x:boxes)if(x!=best&&body(x,h)&&!sameLine(best,x,h)&&gap(m.l,m.r,x.l,x.r)<h*.12f&&gap(m.t,m.b,x.t,x.b)<h*.55f){ambiguous=true;break;}if(!ambiguous)owners.put(m,best);}
        }
        ArrayList<Box> seeds=new ArrayList<>();for(Box b:boxes)if(out.contains(b.stroke)){if(body(b,h))seeds.add(b);else if(owners.containsKey(b))seeds.add(owners.get(b));}
        HashSet<Box> expanded=new HashSet<>();
        for(Box seed:seeds){if(expanded.contains(seed))continue;LinkedHashSet<Box> group=new LinkedHashSet<>();group.add(seed);ArrayDeque<Box> pending=new ArrayDeque<>();pending.add(seed);
            while(!pending.isEmpty()){Box y=pending.removeFirst();for(Box x:boxes){if(group.contains(x)||!body(x,h)||!sameLine(seed,x,h))continue;float space=gap(x.l,x.r,y.l,y.r);if(space>join||!sameLine(y,x,h))continue;long tx=x.stroke.recordedAt,ty=y.stroke.recordedAt;if(space>2*u&&tx>0&&ty>0&&Math.abs(tx-ty)>15000)continue;group.add(x);pending.add(x);}}
            expanded.addAll(group);
            for(Box x:group)out.add(x.stroke);
        }
        for(Map.Entry<Box,Box> entry:owners.entrySet())if(out.contains(entry.getValue().stroke))out.add(entry.getKey().stroke);
        return out;
    }
}
