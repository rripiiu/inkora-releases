package com.inkora.app;
import java.util.*;

public final class SmartWordEraseTest {
    static Notebook.Stroke ink(float... xy){Notebook.Stroke s=new Notebook.Stroke(0xff000000,2);s.brush=0;for(int i=0;i<xy.length;i+=2)s.points.add(new Notebook.Sample(xy[i],xy[i+1],1));return s;}
    static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    static void exact(Collection<Notebook.Stroke> actual,Notebook.Stroke... expected){check(new HashSet<>(actual).equals(new HashSet<>(Arrays.asList(expected))),"incorrect grouping: "+actual.size()+" instead of "+expected.length);}
    static Set<Notebook.Stroke> group(List<Notebook.Stroke> all,int mode,Notebook.Stroke... hits){return SmartWordErase.targets(all,Arrays.asList(hits),1,mode);}
    public static void main(String[] args){
        // Separate English letters, dotted i, cross stroke, adjacent word and line.
        Notebook.Stroke i=ink(10,20,10,39),n=ink(14,38,14,22,21,20,23,37),k=ink(27,17,27,39,34,26,27,32,34,39),dot=ink(10,12),cross=ink(26,25,33,25),next=ink(49,20,49,39,59,20),nextDot=ink(50,12),below=ink(10,58,15,78),belowDot=ink(13,51);
        List<Notebook.Stroke> all=Arrays.asList(i,n,k,dot,cross,next,nextDot,below,belowDot);
        exact(group(all,0,n),i,n,k,dot,cross);exact(group(all,0,dot),i,n,k,dot,cross);exact(group(all,1,n),n);exact(group(all,2,n),n);
        exact(group(all,0,k,next),i,n,k,dot,cross,next,nextDot);
        // Cursive / Arabic logical group: disconnected bodies and punctuation above/below.
        Notebook.Stroke a=ink(100,22,105,35,113,40,122,35),b=ink(124,22,130,35,138,39),aDot=ink(109,13),bDot=ink(133,46),diacritic=ink(128,12,132,10),neighbor=ink(159,20,167,40),unrelated=ink(152,12),lower=ink(105,61,116,80);
        List<Notebook.Stroke> arabic=Arrays.asList(a,b,aDot,bDot,diacritic,neighbor,unrelated,lower);exact(group(arabic,0,b),a,b,aDot,bDot,diacritic);
        Notebook.Stroke math=ink(80,52,110,52,140,52);exact(group(Arrays.asList(a,b,aDot,bDot,diacritic,math),0,b),a,b,aDot,bDot,diacritic);
        Notebook.Stroke shape=ink(137,25,145,35,137,40);shape.shape="triangle";exact(group(Arrays.asList(a,b,shape),0,b),a,b);
        // Undo/redo model: actual identities (including marks) removed as one set, restored exactly.
        ArrayList<Notebook.Stroke> page=new ArrayList<>(all),snapshot=new ArrayList<>(page);Set<Notebook.Stroke> targets=group(page,0,n);page.removeAll(targets);exact(page,next,nextDot,below,belowDot);page.clear();page.addAll(snapshot);check(page.equals(snapshot),"restore order");page.removeAll(targets);exact(page,next,nextDot,below,belowDot);
        List<Notebook.Sample> horizontal=ContinuousGestureTest.points(0,0,40,4,0,8,40,12,0,16,40,20,0,24,40,28),vertical=new ArrayList<>(),diagonal=new ArrayList<>();for(Notebook.Sample q:horizontal){vertical.add(new Notebook.Sample(q.y,q.x,1));diagonal.add(new Notebook.Sample((q.x-q.y)*.7071f,(q.x+q.y)*.7071f,1));}
        check(GestureGeometry.scribble(vertical,1,50),"vertical");check(GestureGeometry.scribble(diagonal,1,50),"diagonal");check(!GestureGeometry.scribble(ContinuousGestureTest.points(0,0,0,5,0,10,0,15,0,20,0,25,0,30),1,100),"normal line");
        check(SmartWordErase.mode(-1)==0&&SmartWordErase.mode(2)==2,"mode defaults");
        ArrayList<Notebook.Stroke> zoomed=new ArrayList<>();for(Notebook.Stroke old:all){Notebook.Stroke scaled=new Notebook.Stroke(old.color,old.size*2);scaled.brush=old.brush;for(Notebook.Sample p:old.points)scaled.points.add(new Notebook.Sample(p.x*2,p.y*2,p.pressure));zoomed.add(scaled);}exact(SmartWordErase.targets(zoomed,Collections.singleton(zoomed.get(1)),2,0),zoomed.get(0),zoomed.get(1),zoomed.get(2),zoomed.get(3),zoomed.get(4));
        exact(group(all,0),new Notebook.Stroke[0]);
        System.out.println("SmartWordEraseTest PASS: English and Arabic-style geometry, detached dots, fragments, adjacent lines/words, math bar, shapes, three modes, synthetic undo/redo, vertical and diagonal gestures");
    }
}
