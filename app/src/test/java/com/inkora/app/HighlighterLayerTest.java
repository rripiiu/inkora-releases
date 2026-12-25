package com.inkora.app;

/** JVM checks for marker routing and the reference compositing equations. Native Canvas
 * pixel verification requires an Android runtime. */
public final class HighlighterLayerTest {
    static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    static int blend(int backdrop,int marker,int opacity,boolean dark){double a=opacity/255.0;double mixed=dark?255-(255-backdrop)*(255-marker)/255.0:backdrop*marker/255.0;return (int)Math.round(backdrop*(1-a)+mixed*a);}
    public static void main(String[] args){
        for(boolean behind:new boolean[]{false,true}){Notebook.Stroke marker=new Notebook.Stroke(0x66ffff00,20);marker.brush=2;marker.behind=behind;check(HighlighterLayer.marker(marker),"old/new marker detection");check(!HighlighterLayer.inLayer(marker,0)&&!HighlighterLayer.inLayer(marker,1),"no ordinary cache duplication");Notebook.Stroke pen=new Notebook.Stroke(0xff000000,4);pen.brush=0;pen.behind=behind;check(HighlighterLayer.inLayer(pen,behind?0:1),"normal layer unchanged");}
        for(int marker=0;marker<=255;marker++)for(int opacity=0;opacity<=255;opacity++){check(blend(0,marker,opacity,false)==0,"black remains black");check(blend(255,marker,opacity,true)==255,"white remains white");check(blend(255,marker,opacity,false)>=marker,"light paper tint");check(blend(0,marker,opacity,true)<=marker,"dark paper tint");}
        check(blend(255,0,102,false)==153,"yellow channel tint");check(blend(0,255,102,true)==102,"dark paper tint");
        System.out.println("HighlighterLayerTest PASS: layer routing + 65,536 color/opacity combinations for reference multiply/screen equations (not Android pixel rendering)");
    }
}
