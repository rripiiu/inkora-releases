package com.inkora.app;

import android.content.Context;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import com.tom_roush.pdfbox.text.TextPosition;
import com.googlecode.tesseract.android.TessBaseAPI;
import java.io.*;
import java.util.*;

/** Real text-layer extraction on API 26+, independent of the OS PDF text API. */
final class PdfTextLayer {
    static final class Word {
        final String text; final RectF box; final int line;
        Word(String t,RectF r,int l){text=t;box=r;line=l;}
    }
    static final class Page {
        final ArrayList<Word> words;final int rotation;
        Page(ArrayList<Word> w,int r){words=w;rotation=r;}
        int nearest(float x,float y,boolean strict){int best=-1;double distance=Double.POSITIVE_INFINITY;for(int i=0;i<words.size();i++){RectF r=words.get(i).box;float dx=Math.max(0,Math.max(r.left-x,x-r.right)),dy=Math.max(0,Math.max(r.top-y,y-r.bottom));double d=Math.hypot(dx,dy);if(d<distance){distance=d;best=i;}}return strict&&distance>24?-1:best;}
        String range(int a,int b){if(a<0||b<0||a>=words.size()||b>=words.size())return "";StringBuilder s=new StringBuilder();int last=-1;for(int i=Math.min(a,b);i<=Math.max(a,b);i++){Word w=words.get(i);if(last>=0)s.append(last==w.line?' ':'\n');s.append(w.text);last=w.line;}return s.toString();}
        String region(RectF r){StringBuilder s=new StringBuilder();int last=-1;for(Word w:words){if(!r.contains(w.box.centerX(),w.box.centerY()))continue;if(last>=0)s.append(last==w.line?' ':'\n');s.append(w.text);last=w.line;}return s.toString();}
    }
    private final LinkedHashMap<String,Page> cache=new LinkedHashMap<>(4,.75f,true);
    synchronized Page read(Context c,File file,int page)throws IOException{
        String key=file.getAbsolutePath()+":"+file.lastModified()+":"+page;Page hit=cache.get(key);if(hit!=null)return hit;
        PDFBoxResourceLoader.init(c.getApplicationContext());
        try(PDDocument doc=PDDocument.load(file,com.tom_roush.pdfbox.io.MemoryUsageSetting.setupTempFileOnly())){
            final int rotation=doc.getPage(page).getRotation();
            ArrayList<Word> words=new ArrayList<>();
            PDFTextStripper stripper=new PDFTextStripper(){int line=0;ArrayList<Word> pending=new ArrayList<>();
                boolean lineAlreadyLogical;
                RectF glyph(TextPosition p){float x=p.getX(),y=p.getY(),w=Math.max(1,p.getWidthDirAdj()),h=Math.max(2,p.getHeight()*1.25f);double angle=Math.toRadians(rotation-p.getDir());float dx=(float)Math.cos(angle),dy=(float)Math.sin(angle);float[] xx={x,x+dx*w,x+dy*h,x+dx*w+dy*h},yy={y,y+dy*w,y-dx*h,y+dy*w-dx*h};RectF r=new RectF(xx[0],yy[0],xx[0],yy[0]);for(int i=1;i<4;i++){r.left=Math.min(r.left,xx[i]);r.top=Math.min(r.top,yy[i]);r.right=Math.max(r.right,xx[i]);r.bottom=Math.max(r.bottom,yy[i]);}return r;}
                @Override protected void writeString(String text,List<TextPosition> positions){
                    String value=text.trim();if(value.isEmpty()||positions.isEmpty())return;
                    String[] pieces=value.split("\\s+");ArrayList<RectF> boxes=new ArrayList<>();RectF current=null,whole=null;
                    for(TextPosition p:positions){RectF r=glyph(p);if(whole==null)whole=new RectF(r);else whole.union(r);String u=p.getUnicode();if(u==null||u.trim().isEmpty()){if(current!=null){boxes.add(current);current=null;}}else{if(current==null)current=new RectF(r);else current.union(r);}}
                    if(current!=null)boxes.add(current);if(whole==null)return;
                    boolean rtl=direction(value)<0;
                    if(pieces.length==1){if(words.size()+pending.size()<30000)pending.add(new Word(value,whole,line));return;}
                    // PDFBox sometimes passes a full line including literal spaces, rather than one call per word.
                    // Split at actual whitespace glyphs. Its normalized string is logical order, but positions are visual.
                    if(rtl)lineAlreadyLogical=true;
                    int total=0;for(String piece:pieces)total+=piece.codePointCount(0,piece.length());int consumed=0;
                    for(int i=0;i<pieces.length&&words.size()+pending.size()<30000;i++){RectF r;if(boxes.size()==pieces.length)r=boxes.get(rtl?pieces.length-1-i:i);else{float f0=(float)consumed/Math.max(1,total),f1=(float)(consumed+pieces[i].codePointCount(0,pieces[i].length()))/Math.max(1,total);if(rtl){float temp=f0;f0=1-f1;f1=1-temp;}if(whole.width()>=whole.height())r=new RectF(whole.left+whole.width()*f0,whole.top,whole.left+whole.width()*f1,whole.bottom);else r=new RectF(whole.left,whole.top+whole.height()*f0,whole.right,whole.top+whole.height()*f1);}consumed+=pieces[i].codePointCount(0,pieces[i].length());pending.add(new Word(pieces[i],r,line));}
                }
                void flush(){int rtl=0,ltr=0;for(Word w:pending){int d=direction(w.text);if(d<0)rtl++;if(d>0)ltr++;}if(rtl>ltr&&!lineAlreadyLogical){Collections.reverse(pending);for(int i=0;i<pending.size();){if(direction(pending.get(i).text)<0){i++;continue;}int j=i+1;while(j<pending.size()&&direction(pending.get(j).text)>=0)j++;Collections.reverse(pending.subList(i,j));i=j;}}words.addAll(pending);pending.clear();lineAlreadyLogical=false;}
                @Override protected void writeLineSeparator()throws IOException{flush();line++;}
                @Override protected void endPage(com.tom_roush.pdfbox.pdmodel.PDPage p)throws IOException{flush();super.endPage(p);}
            };
            stripper.setStartPage(page+1);stripper.setEndPage(page+1);stripper.setSortByPosition(true);stripper.getText(doc);
            Page result=new Page(words,rotation);cache.put(key,result);while(cache.size()>4)cache.remove(cache.keySet().iterator().next());return result;
        }
    }
    static int direction(String s){for(int k=0;k<s.length();){int cp=s.codePointAt(k);k+=Character.charCount(cp);byte d=Character.getDirectionality(cp);if(d==Character.DIRECTIONALITY_LEFT_TO_RIGHT)return 1;if(d==Character.DIRECTIONALITY_RIGHT_TO_LEFT||d==Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC)return -1;}return 0;}
    static String recognize(Context context,File pdf,int index,RectF region,String language)throws Exception{
        File root=new File(context.getFilesDir(),"offline-ocr"),data=new File(root,"tessdata");if(!data.isDirectory()&&!data.mkdirs())throw new IOException("OCR data directory");
        for(String lang:new String[]{"ara","eng"}){File target=new File(data,lang+".traineddata");if(!target.isFile()){File pending=new File(data,lang+".tmp");try(InputStream in=context.getAssets().open("ocr/"+lang+".traineddata");OutputStream out=new FileOutputStream(pending)){byte[] buf=new byte[65536];for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);}if(!pending.renameTo(target))throw new IOException("OCR model setup failed");}}
        float scale=com.inkora.ink.CaptureGeometry.scale(region.width(),region.height(),2048);Bitmap image=Bitmap.createBitmap(Math.max(1,Math.round(region.width()*scale)),Math.max(1,Math.round(region.height()*scale)),Bitmap.Config.ARGB_8888);
        TessBaseAPI api=null;try{image.eraseColor(Color.WHITE);try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(pdf,ParcelFileDescriptor.MODE_READ_ONLY);PdfRenderer r=new PdfRenderer(fd);PdfRenderer.Page p=r.openPage(index)){Matrix m=new Matrix();m.setScale(scale,scale);m.postTranslate(-region.left*scale,-region.top*scale);p.render(image,null,m,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);}
            api=new TessBaseAPI();if(!api.init(root.getAbsolutePath(),language,TessBaseAPI.OEM_LSTM_ONLY))throw new IOException("OCR engine initialization failed");api.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO);api.setImage(image);String result=api.getUTF8Text();return result==null?"":result.trim();
        }finally{if(api!=null)api.recycle();image.recycle();}
    }
}
