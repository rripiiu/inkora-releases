package com.inkora.app;
public final class PdfTextDirectionTest {
    public static void main(String[] args){
        if(PdfTextLayer.direction("Hello world")!=1||PdfTextLayer.direction("123 العربية")!=-1||PdfTextLayer.direction(" 123 + ")!=0||PdfTextLayer.direction("مرحبا INKORA")!=-1||PdfTextLayer.direction("INKORA العربية")!=1)throw new AssertionError();
        System.out.println("PdfTextDirectionTest passed");
    }
}
