package com.inkora.app;

import com.inkora.ink.Viewport;

public final class PdfPageStripTest {
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    public static void main(String[] args){
        PdfPageStrip strip=new PdfPageStrip(new int[]{600,800,400},new int[]{800,600,1200},44);
        check(strip.offset(1,false)==844&&strip.offset(2,false)==1488,"vertical mixed sizes");
        check(strip.offset(1,true)==644&&strip.offset(2,true)==1488,"horizontal mixed sizes");
        check(strip.hit(820,false)==-1&&strip.hit(845,false)==1,"gap and second page");
        check(strip.hit(1400,true)==1&&strip.hit(1450,true)==-1,"horizontal gap");
        check(strip.hit(2688,false)==2&&strip.hit(2700,false)==-1,"last page bounds");
        check(strip.low(0,false,1,800,12)==-1900,"vertical end clamp");
        check(strip.low(2,false,1,800,12)==-412,"rebased end clamp");
        for(boolean h:new boolean[]{false,true}){
            Viewport v=new Viewport();v.pan(25,30);
            for(int p=1;p<3;p++){int old=v.state().page();double delta=strip.offset(p,h)-strip.offset(old,h);Viewport.Point before=v.toScreen(h?delta+15:15,h?20:delta+20);
                boolean changed=h?v.rebasePageHorizontal(p,3,delta/(p-old)):v.rebasePage(p,3,delta/(p-old));
                Viewport.Point after=v.toScreen(15,20);check(changed&&Math.abs(before.x()-after.x())<.0001&&Math.abs(before.y()-after.y())<.0001,"annotation coordinates preserved");}
        }
        System.out.println("PdfPageStripTest PASS: mixed-size vertical/horizontal offsets, gap hit testing, end clamps, annotation coordinates");
    }
}
