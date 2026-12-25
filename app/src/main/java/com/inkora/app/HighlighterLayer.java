package com.inkora.app;

import android.graphics.*;
import android.os.Build;
import java.util.*;

/** Marker coverage is composed once per exact color, on the actual page backdrop. */
final class HighlighterLayer {
    static boolean marker(Notebook.Stroke s){return s.brush==2;}
    static boolean inLayer(Notebook.Stroke s,int layer){return !marker(s)&&s.behind==(layer==0);}
    static boolean darkBackdrop(InkView ink){return !ink.book.pdf.isEmpty()? !ink.originalExport&&(ink.book.pdfMode==2||ink.book.pdfMode==3):Color.luminance(ink.paperColor())<.35f;}
    static final class Entry {final Notebook.Stroke source,shown;Entry(Notebook.Stroke s,Notebook.Stroke v){source=s;shown=v;}}
    static void draw(InkView ink,Canvas c,Iterable<Notebook.Stroke> strokes,Notebook.Stroke live,int page,boolean interactive){
        draw(ink,c,strokes,live,page,interactive,darkBackdrop(ink));
    }
    static void draw(InkView ink,Canvas c,Iterable<Notebook.Stroke> strokes,Notebook.Stroke live,int page,boolean interactive,boolean dark){
        draw(ink,c,strokes,live,page,interactive,dark,0,0);
    }
    static void draw(InkView ink,Canvas c,Iterable<Notebook.Stroke> strokes,Notebook.Stroke live,int page,boolean interactive,boolean dark,float liveX,float liveY){
        LinkedHashMap<Integer,ArrayList<Entry>> groups=new LinkedHashMap<>();Rect clip=new Rect();if(!c.getClipBounds(clip))return;
        for(Notebook.Stroke s:strokes){if(!marker(s)||s.points.isEmpty())continue;Notebook.Stroke shown=s;
            if(interactive){if(!ink.samplingColor&&ink.getContext() instanceof MainActivity&&!((MainActivity)ink.getContext()).intelligence.showStroke(ink,s))continue;if(ink.replay!=null&&ink.replay.page==page){shown=ink.replay.timeline.at(s,ink.replay.time);if(shown==null)continue;}}
            if(!moving(ink,s,interactive)&&c.quickReject(bounds(ink,shown,shown!=s),Canvas.EdgeType.AA))continue;groups.computeIfAbsent(s.color,k->new ArrayList<>()).add(new Entry(s,shown));
        }
        if(live!=null&&marker(live)&&!live.points.isEmpty())groups.computeIfAbsent(live.color,k->new ArrayList<>()).add(new Entry(live,live));
        if(groups.isEmpty())return;Paint blend=new Paint(Paint.ANTI_ALIAS_FLAG);if(Build.VERSION.SDK_INT>=29)blend.setBlendMode(dark?BlendMode.SCREEN:BlendMode.MULTIPLY);else blend.setXfermode(new PorterDuffXfermode(dark?PorterDuff.Mode.LIGHTEN:PorterDuff.Mode.DARKEN));
        for(Map.Entry<Integer,ArrayList<Entry>> group:groups.entrySet()){
            int color=group.getKey();if(Color.alpha(color)==0)continue;RectF area=new RectF();
            for(Entry e:group.getValue()){
                RectF r=bounds(ink,e.shown,e.shown==live||e.shown!=e.source);
                if(e.shown==live)r.offset(liveX,liveY);
                if(moving(ink,e.source,interactive)){area.set(clip);break;}
                if(area.isEmpty())area.set(r);else area.union(r);
            }
            area.inset(-2,-2);if(!area.intersect(new RectF(clip)))continue;
            blend.setAlpha(Color.alpha(color));int save=c.saveLayer(area,blend);
            try{
                for(Entry e:group.getValue()){
                    boolean transform=moving(ink,e.source,interactive);
                    boolean offset=e.shown==live&&(liveX!=0||liveY!=0);
                    if(transform||offset)c.save();
                    if(offset)c.translate(liveX,liveY);
                    if(transform){
                        c.translate((float)ink.editDx,(float)ink.editDy);
                        c.rotate((float)Math.toDegrees(ink.editAngle),ink.editBounds.centerX(),ink.editBounds.centerY());
                        c.scale((float)ink.editScale,(float)ink.editScale,ink.editBounds.centerX(),ink.editBounds.centerY());
                    }
                    try{ink.drawMarker(c,e.shown,color|0xff000000,e.shown==live||e.shown!=e.source);}
                    finally{if(transform||offset)c.restore();}
                }
            }finally{c.restoreToCount(save);}
        }
    }
    static boolean moving(InkView ink,Notebook.Stroke s,boolean interactive){return interactive&&ink.transformPointer>=0&&ink.editOriginal!=null&&ink.editOriginal.contains(s);}
    static RectF bounds(InkView ink,Notebook.Stroke s,boolean mutable){if(!mutable)return ink.strokeBounds(s);if(s.points.isEmpty())return new RectF();Notebook.Sample first=s.points.get(0);RectF r=new RectF(first.x,first.y,first.x,first.y);for(Notebook.Sample q:s.points){r.left=Math.min(r.left,q.x);r.right=Math.max(r.right,q.x);r.top=Math.min(r.top,q.y);r.bottom=Math.max(r.bottom,q.y);}r.inset(-s.size,-s.size);return r;}
    static void committed(InkView ink,Canvas c,Iterable<Notebook.Stroke> strokes,int page){draw(ink,c,strokes,null,page,false);for(int layer=0;layer<2;layer++)for(Notebook.Stroke s:strokes)if(inLayer(s,layer)&&!c.quickReject(ink.strokeBounds(s),Canvas.EdgeType.AA))ink.drawStroke(c,s);}
    static void attached(InkView ink,Canvas c,Iterable<Notebook.Stroke> strokes,Bitmap image){draw(ink,c,strokes,null,0,false,imageDark(image,darkBackdrop(ink)));for(int layer=0;layer<2;layer++)for(Notebook.Stroke s:strokes)if(inLayer(s,layer)&&!c.quickReject(ink.strokeBounds(s),Canvas.EdgeType.AA))ink.drawStroke(c,s);}
    private static final Map<Bitmap,Boolean> imageTones=Collections.synchronizedMap(new WeakHashMap<>());
    static boolean imageDark(Bitmap bitmap,boolean fallback){if(bitmap==null||bitmap.isRecycled())return fallback;Boolean known=imageTones.get(bitmap);if(known!=null)return known;try{float total=0;int count=0;for(int x=1;x<=3;x++)for(int y=1;y<=3;y++){int p=bitmap.getPixel(Math.min(bitmap.getWidth()-1,x*bitmap.getWidth()/4),Math.min(bitmap.getHeight()-1,y*bitmap.getHeight()/4));if(Color.alpha(p)>200){total+=Color.luminance(p);count++;}}boolean dark=count==0?fallback:total/count<.35f;imageTones.put(bitmap,dark);return dark;}catch(RuntimeException ex){return fallback;}}
}
