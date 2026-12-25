package com.inkora.app;

public final class IconRegistryTest {
    private static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args){
        String en=IconRegistry.label("ZoomIn","Zoom in");
        String ar=IconRegistry.label("ZoomIn","تكبير");
        check("ZoomIn".equals(IconRegistry.semantic(en)));
        check("ZoomIn".equals(IconRegistry.semantic(ar)));
        check(IconRegistry.semantic(new String("Zoom in"))==null);
        String same=IconRegistry.label("ZoomOut","Zoom in");
        check(same.equals(en)&&same!=en&&"ZoomOut".equals(IconRegistry.semantic(same)));
        check(IconRegistry.label("ZoomIn","Zoom in")==en);
        check(!IconRegistry.vector("undo").equals(IconRegistry.vector("redo")));
        check(!IconRegistry.vector("fountain").equals(IconRegistry.vector("ballpoint")));
        check("Ellipsis".equals(IconRegistry.vector("more")));
        check(IconRegistry.destructive("TrashPermanent"));
        System.out.println("IconRegistryTest PASS: semantic identity, bilingual parity, no label inference, distinct actions, destructive state");
    }
}
