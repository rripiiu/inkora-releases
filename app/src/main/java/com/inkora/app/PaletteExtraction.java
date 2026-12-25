package com.inkora.app;

import java.util.*;

/** Bounded deterministic histogram; weighted representatives, perceptual separation, no network. */
final class PaletteExtraction {
    static int distance(int a,int b){int r=(a>>16&255)-(b>>16&255),g=(a>>8&255)-(b>>8&255),v=(a&255)-(b&255);return 2*r*r+3*g*g+v*v;}
    static int[] extract(int[] pixels,int wanted){if(wanted!=5&&wanted!=8&&wanted!=12)throw new IllegalArgumentException("5, 8 or 12");int[] count=new int[4096],r=new int[4096],g=new int[4096],b=new int[4096];int step=Math.max(1,pixels.length/65536);for(int i=0;i<pixels.length;i+=step){int c=pixels[i];if((c>>>24)<128)continue;int x=c>>16&255,y=c>>8&255,z=c&255,k=(x>>4)*256+(y>>4)*16+(z>>4);count[k]++;r[k]+=x;g[k]+=y;b[k]+=z;}ArrayList<Integer> order=new ArrayList<>();for(int i=0;i<count.length;i++)if(count[i]>0)order.add(i);order.sort((a,c)->Integer.compare(count[c],count[a]));ArrayList<Integer> result=new ArrayList<>();for(int k:order){int c=0xff000000|(r[k]/count[k]<<16)|(g[k]/count[k]<<8)|b[k]/count[k];boolean near=false;for(int old:result)if(distance(c,old)<900){near=true;break;}if(!near)result.add(c);if(result.size()==wanted)break;}int[] out=new int[result.size()];for(int i=0;i<out.length;i++)out[i]=result.get(i);return out;}
}
