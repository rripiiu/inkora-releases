package com.inkora.app;
import java.util.*;
import org.json.*;

/** Search entries are tied to exact committed geometry and a stable page ID. */
final class RecognizedInk {
    final String text; final long[] fingerprints; final float x,y;
    RecognizedInk(String text,long[] f,float x,float y){this.text=text;fingerprints=f;this.x=x;this.y=y;}
    static String normalize(String s){return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("[\\p{M}ـ]","");}
    static long fingerprint(Notebook.Stroke s){long h=1469598103934665603L;for(Notebook.Sample q:s.points){h=(h^Float.floatToIntBits(q.x))*1099511628211L;h=(h^Float.floatToIntBits(q.y))*1099511628211L;}for(Notebook.EraseMark m:s.eraseMarks){h=(h^Float.floatToIntBits(m.ax))*1099511628211L;h=(h^Float.floatToIntBits(m.ay))*1099511628211L;h=(h^Float.floatToIntBits(m.bx))*1099511628211L;h=(h^Float.floatToIntBits(m.by))*1099511628211L;h=(h^Float.floatToIntBits(m.radius))*1099511628211L;}return h;}
    boolean valid(Notebook n,String key){int p=n.pageIndex(key);if(p<0)return false;HashSet<Long> live=new HashSet<>();for(Notebook.Stroke s:n.pages.get(p))live.add(fingerprint(s));for(long f:fingerprints)if(!live.contains(f))return false;return fingerprints.length>0;}
    JSONObject json()throws JSONException{JSONArray a=new JSONArray();for(long f:fingerprints)a.put(f);return new JSONObject().put("text",text).put("f",a).put("x",x).put("y",y);}
    static RecognizedInk read(JSONObject j)throws JSONException{JSONArray a=j.getJSONArray("f");long[] f=new long[a.length()];for(int i=0;i<f.length;i++)f[i]=a.getLong(i);return new RecognizedInk(j.getString("text"),f,(float)j.getDouble("x"),(float)j.getDouble("y"));}
}
