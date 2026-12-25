package com.inkora.app;

public final class GlassModeTest {
    public static void main(String[] args){
        for(int api:new int[]{26,28,29,30})for(String value:new String[]{null,"LIQUID","FROSTED","SOLID"}){
            check(GlassMode.forDevice(value,api)==GlassMode.SOLID,"Pre-31 falls back to solid");
        }
        for(int api:new int[]{31,32,33,36}){
            check(GlassMode.forDevice(null,api)==GlassMode.FROSTED,"Frosted is the supported default");
            check(GlassMode.forDevice("future",api)==GlassMode.FROSTED,"Safe default for unrecognized setting");
            check(GlassMode.forDevice("SOLID",api)==GlassMode.SOLID,"Solid remains opt-in");
            check(GlassMode.forDevice("LIQUID",api)==GlassMode.LIQUID,"Liquid selection retained");
            check(GlassMode.LIQUID.refracts(api)==(api>=33),"Refraction only from Android 13");
            check(!GlassMode.FROSTED.refracts(api),"Frosted never refracts");
        }
        check(GlassMode.LIQUID.scale==.33f&&GlassMode.LIQUID.blurDp==8,"Liquid defaults");
        check(GlassMode.FROSTED.scale==.25f&&GlassMode.FROSTED.blurDp==16,"Frosted defaults");
        check(GlassMode.SOLID.scale==0f,"Solid does not sample");
        System.out.println("GlassModeTest PASS: capability fallback, persisted choices, reference sampling");
    }

    private static void check(boolean value,String description){
        if(!value)throw new AssertionError(description);
    }
}
