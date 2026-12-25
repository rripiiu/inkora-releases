package com.inkora.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

/** Host-side checks of source-part parsing, relationship order, dimensions and rejection. */
public final class PresentationFileTest {
    static void check(boolean v){if(!v)throw new AssertionError();}
    static void part(ZipOutputStream z,String name,String value)throws IOException{z.putNextEntry(new ZipEntry(name));z.write(value.getBytes(StandardCharsets.UTF_8));z.closeEntry();}
    static File create(boolean hostile)throws Exception{File f=File.createTempFile("inkora-presentation-test",".pptx");try(ZipOutputStream z=new ZipOutputStream(new FileOutputStream(f))){
        part(z,"ppt/presentation.xml",(hostile?"<!DOCTYPE p:presentation [<!ENTITY x SYSTEM 'file:///invalid'>]>":"")+"<p:presentation xmlns:p='http://schemas.openxmlformats.org/presentationml/2006/main' xmlns:r='http://schemas.openxmlformats.org/officeDocument/2006/relationships'><p:sldSz cx='9144000' cy='6858000'/><p:sldIdLst><p:sldId r:id='rId2'/><p:sldId r:id='rId1'/></p:sldIdLst></p:presentation>");
        part(z,"ppt/_rels/presentation.xml.rels","<Relationships xmlns='http://schemas.openxmlformats.org/package/2006/relationships'><Relationship Id='rId1' Target='slides/slide1.xml'/><Relationship Id='rId2' Target='slides/slide2.xml'/><Relationship Id='external' TargetMode='External' Target='https://example.org/x'/></Relationships>");
        part(z,"ppt/slides/slide1.xml","<p:sld xmlns:p='http://schemas.openxmlformats.org/presentationml/2006/main'/>");
        part(z,"ppt/slides/slide2.xml","<p:sld xmlns:p='http://schemas.openxmlformats.org/presentationml/2006/main'/>");
    }return f;}
    public static void main(String[] args)throws Exception{
        File f=create(false);try(PresentationFile deck=new PresentationFile(f)){check(deck.width==720&&deck.height==540);check(deck.slides.size()==2);check(deck.slides.get(0).equals("ppt/slides/slide2.xml"));check(!deck.rels("ppt/presentation.xml").containsKey("external"));}finally{f.delete();}
        check(PresentationFile.resolve("ppt/slides/slide1.xml","../media/image1.png").equals("ppt/media/image1.png"));check(PresentationFile.resolve("ppt/slides/slide1.xml","../../../secret")==null);
        File hostile=create(true);boolean rejected=false;try(PresentationFile ignored=new PresentationFile(hostile)){}catch(IOException expected){rejected=true;}finally{hostile.delete();}check(rejected);
        System.out.println("PresentationFileTest PASS: source slide order, aspect ratio, internal relationship resolution, external relationships and unsafe XML rejection");
    }
}
