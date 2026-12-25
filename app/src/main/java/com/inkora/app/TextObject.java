package com.inkora.app;

import android.graphics.*;
import android.text.*;
import org.json.*;

/** Immutable editable text block in document coordinates. */
final class TextObject {
    final String text;final float x,y,width,size;final int color,alignment;final boolean bold,italic,underline,rtl;
    TextObject(String text,float x,float y,float width,float size,int color,boolean bold,boolean italic,boolean underline,boolean rtl){this(text,x,y,width,size,color,bold,italic,underline,rtl,0);} TextObject(String text,float x,float y,float width,float size,int color,boolean bold,boolean italic,boolean underline,boolean rtl,int alignment){this.alignment=Math.max(0,Math.min(2,alignment));this.text=text;this.x=x;this.y=y;this.width=width;this.size=size;this.color=color;this.bold=bold;this.italic=italic;this.underline=underline;this.rtl=rtl;}
    JSONObject json()throws JSONException{return new JSONObject().put("text",text).put("x",x).put("y",y).put("width",width).put("size",size).put("color",color).put("bold",bold).put("italic",italic).put("underline",underline).put("rtl",rtl).put("alignment",alignment);}
    static TextObject read(JSONObject j)throws JSONException{return new TextObject(j.getString("text"),(float)j.getDouble("x"),(float)j.getDouble("y"),(float)j.getDouble("width"),(float)j.getDouble("size"),j.getInt("color"),j.optBoolean("bold"),j.optBoolean("italic"),j.optBoolean("underline"),j.optBoolean("rtl"),j.optInt("alignment",0));}
    StaticLayout layout(int displayColor){TextPaint p=new TextPaint(Paint.ANTI_ALIAS_FLAG);p.setColor(displayColor);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",(bold?Typeface.BOLD:0)|(italic?Typeface.ITALIC:0)));p.setUnderlineText(underline);return StaticLayout.Builder.obtain(text,0,text.length(),p,Math.max(1,(int)width)).setTextDirection(rtl?TextDirectionHeuristics.RTL:TextDirectionHeuristics.LTR).setAlignment(alignment==1?Layout.Alignment.ALIGN_CENTER:alignment==2?Layout.Alignment.ALIGN_OPPOSITE:Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).build();}
    void draw(Canvas canvas,int displayColor){StaticLayout layout=layout(displayColor);canvas.save();canvas.translate(x,y);layout.draw(canvas);canvas.restore();}
}
