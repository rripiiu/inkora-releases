package com.inkora.app;
import java.io.File;
public class PdfHostSmoke {
 public static void main(String[] args)throws Exception{
   PdfTextLayer layer=new PdfTextLayer();
   PdfTextLayer.Page p=layer.read(new android.content.Context(),new File(args[0]),0);
   String text=p.range(0,p.words.size()-1);
   System.out.println(text);
   if(!text.contains("Smart selection copies real text.")||!text.contains("Unicode ✓")||!text.contains("مرحبا بالعالم")||p.words.size()<10)throw new AssertionError("PDF extraction");
   PdfTextLayer.Word first=p.words.get(0);if(p.nearest(first.box.centerX(),first.box.centerY(),true)!=0)throw new AssertionError("Coordinate selection");
   if(!p.range(1,3).equals("selection copies real"))throw new AssertionError("Word range");
   PdfTextLayer.Page rotated=layer.read(new android.content.Context(),new File(args[0]),1);
   if(!rotated.range(0,rotated.words.size()-1).equals("Rotated text selection"))throw new AssertionError("Rotated text");
   PdfTextLayer.Word rw=rotated.words.get(1);if(rotated.nearest(rw.box.centerX(),rw.box.centerY(),true)!=1)throw new AssertionError("Rotated hit");
   System.out.println("PDF text extraction and word bounds passed with host compatibility shims");
 }
}
