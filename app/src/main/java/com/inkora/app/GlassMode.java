package com.inkora.app;

enum GlassMode {
    FROSTED(.25f,8), SOLID(0,0);

    static final String PREFERENCE="appearance.editorGlass";
    static final String REDUCE_TRANSPARENCY="appearance.reduceTransparency";
    final float scale,blurDp;

    GlassMode(float scale,float blurDp){
        this.scale=scale;
        this.blurDp=blurDp;
    }

    static GlassMode forDevice(String value,int sdk){
        if(sdk<31||value==null)return SOLID;
        return "frosted".equalsIgnoreCase(value)||"liquid".equalsIgnoreCase(value)?FROSTED:SOLID;
    }

}
