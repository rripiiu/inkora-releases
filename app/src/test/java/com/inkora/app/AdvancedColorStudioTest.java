package com.inkora.app;

import java.util.*;

public final class AdvancedColorStudioTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    public static void main(String[] args){
        Random random=new Random(902);
        for(int i=0;i<10000;i++){int c=random.nextInt();check(ColorPalettes.parse(ColorPalettes.hex(c))==c,"ARGB roundtrip");}
        check(ColorPalettes.parse("#012345")==0xff012345,"RGB exact");
        for(String bad:new String[]{"#123","#GG0000","red","#123456789","123456"}){boolean rejected=false;try{ColorPalettes.parse(bad);}catch(IllegalArgumentException e){rejected=true;}check(rejected,"invalid HEX accepted");}
        ArrayList<ColorPalettes.Palette> all=ColorPalettes.builtins();check(all.size()==14,"collection count");HashSet<String> ids=new HashSet<>();for(ColorPalettes.Palette p:all){check(ids.add(p.id)&&p.colors.size()==8&&p.builtin,"builtin structure");ColorPalettes.Palette copy=p.copy("Copy","document");check(!copy.builtin&&copy.owner.equals("document")&&!copy.id.equals(p.id),"palette duplication");copy.colors.get(0).argb=0;check(p.colors.get(0).argb!=0,"copy mutates original");}
        int[] source={0xff000000,0xffffffff,0xffff0000,0xff00ff00,0xff0000ff,0xffffff00,0xff00ffff,0xffff00ff,0xff804000,0xff008080,0xff808080,0xff800080};
        int[] pixels=new int[256*256];for(int i=0;i<pixels.length;i++)pixels[i]=source[i%source.length];
        for(int count:new int[]{5,8,12}){int[] out=PaletteExtraction.extract(pixels,count);check(out.length==count,"number of colors");for(int i=0;i<out.length;i++)for(int j=0;j<i;j++)check(PaletteExtraction.distance(out[i],out[j])>=900,"duplicates");}
        Arrays.fill(pixels,0xff123456);int[] flat=PaletteExtraction.extract(pixels,12);check(flat.length==1&&flat[0]==0xff123456,"monochrome exact");
        Arrays.fill(pixels,0x00123456);check(PaletteExtraction.extract(pixels,5).length==0,"transparent pixels ignored");
        System.out.println("AdvancedColorStudioTest PASS: 10,000 exact ARGB values, 14 collections, independent copies, 5/8/12 extraction and duplicate removal");
    }
}
