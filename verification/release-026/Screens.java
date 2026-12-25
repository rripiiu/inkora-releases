package com.inkora.qa;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.view.inspector.WindowInspector;
import android.widget.*;
import android.graphics.*;
import java.util.*;
import java.io.*;
public class Screens extends Instrumentation {
 Activity a;
 String series;
 File dir;
 public void onCreate(Bundle b){super.onCreate(b);series=b.getString("series","");start();}
 public void onStart(){
  try{
   dir=new File(getTargetContext().getFilesDir(),"checks");dir.mkdirs();
   a=startActivitySync(new Intent().setClassName("com.inkora.app","com.inkora.app.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   log("START");
   sleep(3800);
   for(String s:series.split(";")) {
     log(s);
     try{
       if(s.startsWith("="))type(s.substring(1));
       else if(s.equals("!valid"))errorVisible();
       else if(s.startsWith("@"))header(Float.parseFloat(s.substring(1)));
       else if(s.equals("^"))runOnMainSync(()->a.onBackPressed());
       else if(s.startsWith("+"))save(s.substring(1));
       else if(s.startsWith("~"))sleep(Integer.parseInt(s.substring(1)));
       else if(s.startsWith("%"))mode(s.substring(1));
       else if(s.equals("docs")){
         runOnMainSync(()->{List<View> roots=WindowInspector.getGlobalWindowViews();View v=roots.get(roots.size()-1);ListView l=list(v);if(l!=null){for(int k=0;k<l.getCount();k++)if(l.getAdapter().isEnabled(k)&&l.getAdapter().getItem(k).getClass().getSimpleName().equals("Notebook")){l.performItemClick(l.getChildAt(k),k,l.getItemIdAtPosition(k));return;}}log("MISS doc");});
       }
       else if(s.equals("!")){for(int i=0;i<10;i++){for(String label:new String[]{"Favorites","Study","Settings","Study","Library"})click(label);log("cycle "+i);}}
       else if(s.equals("-"))runOnMainSync(()->{List<View> roots=WindowInspector.getGlobalWindowViews();View v=roots.get(roots.size()-1);v.dispatchKeyEvent(new KeyEvent(0,4));v.dispatchKeyEvent(new KeyEvent(1,4));});
       else if(!s.equals("-"))click(s);
     }catch(Throwable e){log(e.toString());}
     sleep(400);
   }
   log("END");finish(0,new Bundle());
  }catch(Throwable e){log(e.toString());finish(1,new Bundle());}
 }
 EditText firstField(View view){
  if(!view.isShown())return null;
  if(view instanceof EditText)return (EditText)view;
  if(view instanceof ViewGroup){
    ViewGroup group=(ViewGroup)view;
    for(int i=0;i<group.getChildCount();i++){EditText child=firstField(group.getChildAt(i));if(child!=null)return child;}
  }
  return null;
 }
 EditText field(){
  List<View> roots=WindowInspector.getGlobalWindowViews();
  for(int i=roots.size()-1;i>=0;i--){EditText field=firstField(roots.get(i));if(field!=null)return field;}
  return null;
 }
 void type(String value){runOnMainSync(()->{EditText edit=field();if(edit==null){log("MISS field");return;}edit.setText(value);});}
 void errorVisible(){runOnMainSync(()->{EditText edit=field();log(edit!=null&&edit.getError()!=null?"PASS inline validation":"FAIL inline validation");});}
 void header(float value){runOnMainSync(()->{
  try{
    java.lang.reflect.Field ref=a.getClass().getDeclaredField("immersive");ref.setAccessible(true);
    Object editor=ref.get(a);
    if(editor==null){log("MISS editor");return;}
    java.lang.reflect.Field layer=editor.getClass().getDeclaredField("titleLayer");layer.setAccessible(true);
    Object title=layer.get(editor);
    java.lang.reflect.Method cancel=editor.getClass().getDeclaredMethod("cancelHeaderMotion");cancel.setAccessible(true);cancel.invoke(editor);
    java.lang.reflect.Method frame=title.getClass().getDeclaredMethod("frame",float.class);frame.setAccessible(true);frame.invoke(title,value);
    log("PASS sampled motion "+value);
  }catch(Exception ex){log("FAIL motion "+ex);}
 });}
 void mode(String value){a.getSharedPreferences("appearance",0).edit().putString("language",value.substring(0,2)).putInt("mode",value.charAt(2)-48).putBoolean("grid",true).commit();
   runOnMainSync(()->{try{java.lang.reflect.Field section=a.getClass().getDeclaredField("section");section.setAccessible(true);section.set(a,"home");for(String name:new String[]{"applyLanguage","library"}){java.lang.reflect.Method m=a.getClass().getDeclaredMethod(name);m.setAccessible(true);m.invoke(a);}}catch(Exception ex){log(ex.toString());}});
   sleep(1600);
 }
 void log(String s){try(FileWriter f=new FileWriter(new File(dir,"log"),true)){f.write(s+"\n");}catch(Throwable ignored){}}
 void sleep(long ms){SystemClock.sleep(ms);}
 ListView list(View v){
   if(v instanceof ListView)return (ListView)v;
   if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){ListView w=list(g.getChildAt(i));if(w!=null)return w;}}
   return null;
 }
 View find(View v,String text){
  if(!v.isShown())return null;
  if(text.equals("Options")&&String.valueOf(v.getContentDescription()).startsWith("Options for "))return v;
  if(v.isClickable()&&(text.equals(v.getContentDescription())||
      v instanceof TextView&&text.contentEquals(((TextView)v).getText())))return v;
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View w=find(g.getChildAt(i),text);if(w!=null)return w;}}
  if(v instanceof TextView&&text.contentEquals(((TextView)v).getText()))return v;
  return null;
 }
 void click(String s){
  runOnMainSync(()->{
   try{
    List<View> roots=WindowInspector.getGlobalWindowViews();
    for(int i=roots.size()-1;i>=0;i--){
     View v=roots.get(i);
     if(s.contains(",")){
       String[] xy=s.split(",");int[] p=new int[2];v.getLocationOnScreen(p);
       long t=SystemClock.uptimeMillis();
       for(int k=0;k<2;k++){MotionEvent e=MotionEvent.obtain(t,t+40*k,k,Integer.parseInt(xy[0])-p[0],Integer.parseInt(xy[1])-p[1],0);v.dispatchTouchEvent(e);e.recycle();}return;
     }
     View b=find(v,s);if(b==null)continue;
     while(!b.isClickable()&&b.getParent() instanceof View)b=(View)b.getParent();
     if(b.isClickable()&&b.performClick())return;
    }log("MISS "+s);
   }catch(Throwable e){log(e.toString());}
  });
 }
 void save(String name)throws Exception{
  sleep(950);
  Bitmap[] img=new Bitmap[1];
  runOnMainSync(()->{
   try{
    View decor=a.getWindow().getDecorView();
    img[0]=Bitmap.createBitmap(decor.getWidth(),decor.getHeight(),Bitmap.Config.ARGB_8888);
    Canvas c=new Canvas(img[0]);int[] origin=new int[2];decor.getLocationOnScreen(origin);
    for(View v:WindowInspector.getGlobalWindowViews()){
     if(!v.isShown())continue;
     int[] pos=new int[2];v.getLocationOnScreen(pos);c.save();c.translate(pos[0]-origin[0],pos[1]-origin[1]);v.draw(c);c.restore();
    }
   }catch(Throwable e){log(e.toString());}
  });
  Bitmap b=img[0];
  try(FileOutputStream out=new FileOutputStream(new File(dir,name+".jpg"))){b.compress(Bitmap.CompressFormat.JPEG,95,out);}
  b.recycle();
 }
}
