package com.inkora.penslotstest;

import android.app.Activity;
import android.app.Dialog;
import android.app.Instrumentation;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.inspector.WindowInspector;
import android.widget.PopupWindow;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public final class SurfaceProbe extends Instrumentation {
    private Activity activity;
    private SharedPreferences prefs;
    private File output;
    private Class<?> notebook;
    private String phase;
    private int observedBlurTiles;
    private static final int BG=0xff111214, CARD=0xff1b1d20, TOOL=0xff25282d, DIALOG=0xff30343a;

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        phase=args.getString("phase","portrait");
        start();
    }

    @Override public void onStart() {
        Bundle result=new Bundle();
        try {
            prefs=getTargetContext().getSharedPreferences("appearance",0);
            configure("en",2,false,false);
            output=new File(getTargetContext().getFilesDir(),"surface-qa");
            output.mkdirs();
            activity=startActivitySync(new Intent().setClassName("com.inkora.app","com.inkora.app.MainActivity")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            notebook=type("Notebook");
            seed();
            boolean wide="landscape".equals(phase);
            assertEquals("orientation",wide,activity.getResources().getConfiguration().orientation==2);
            for(String language:new String[]{"en","ar"}) {
                for(boolean blur:new boolean[]{false,true}) {
                    String prefix=phase+"-"+language+(blur?"-blur":"-solid");
                    boolean capture=(!wide&&language.equals("en")&&!blur)||(wide&&language.equals("ar")&&blur);
                    editor(language,2,blur,false,4);
                    penPopup(prefix+"-black",capture);
                    editor(language,2,blur,false,2);
                    penPopup(prefix+"-white",capture);
                    System.out.println("PASS "+prefix+" black and white paper");
                }
            }
            editor(wide?"ar":"en",2,true,true,2);
            penPopup(phase+"-reduced",false);
            editor("en",1,true,false,2);
            if(!wide)penPopup("portrait-en-light-editor",true);
            library(wide?"ar":"en",2);
            System.out.println("PASS "+phase+" reduce transparency and light palette. Hardware blur tiles: "+observedBlurTiles);
            libraryAndSettings(wide?"ar":"en");
            result.putInt("hardwareBlurTiles",observedBlurTiles);
            result.putString("result","PASS "+phase+" surfaces, Arabic/English, both papers, blur/solid/reduced and light palette");
            finish(Activity.RESULT_OK,result);
        } catch(Throwable error) {
            java.io.StringWriter trace=new java.io.StringWriter();
            error.printStackTrace(new java.io.PrintWriter(trace));
            result.putString("failure",trace.toString());
            finish(Activity.RESULT_CANCELED,result);
        }
    }

    private void configure(String language,int mode,boolean blur,boolean reduced){
        prefs.edit().putInt("mode",mode).putInt("preset.bg",0).putInt("accent",0xffeac76e)
                .putString("language",language).putBoolean("grid",true).putBoolean("focus.remember",false)
                .putBoolean("immersive.horizontalPen",false).putInt("motion.mode",2)
                .putInt("performance.graphite",2).putBoolean("fluid.hint.seen",true)
                .putString("appearance.editorGlass",blur?"frosted":"solid")
                .putBoolean("appearance.reduceTransparency",reduced).commit();
    }

    private Object book(String id,String title) {
        Object book=make(notebook,new Class<?>[]{String.class,String.class},id,title);
        set(book,"template",1);
        return book;
    }

    @SuppressWarnings("unchecked")
    private void seed() {
        Object main=book("surface-qa-main","Statistics · الإحصاء");
        List<List<Object>> pages=(List<List<Object>>)get(main,"pages");
        for(int row=0;row<8;row++){
            int color=row%2==0?0xffc69946:0xff5184b6;
            Object stroke=make(type("Notebook$Stroke"),new Class<?>[]{int.class,float.class},color,2.5f);
            set(stroke,"brush",4);
            set(stroke,"engine",3);
            List<Object> points=(List<Object>)get(stroke,"points");
            for(int x=215;x<687;x+=6){
                float y=(float)(218+row*71+Math.sin((x+row*17)*.042)*13+Math.sin(x*.023)*10);
                points.add(make(type("Notebook$Sample"),new Class<?>[]{float.class,float.class,float.class},
                    (float)x,y,.65f));
            }
            pages.get(0).add(stroke);
        }
        File directory=(File)get(activity,"directory");
        for(Object sample:new Object[]{main,book("surface-qa-reading","Reading · القراءة"),
                book("surface-qa-lecture","Lecture notes · المحاضرات")}) {
            call(sample,"save",new Class<?>[]{File.class},directory);
        }
        prefs.edit().putInt("toolbar.pen.0.brush",4).putInt("toolbar.pen.0.profile.color",0xff3e73bd)
            .putFloat("toolbar.pen.0.profile.width",2).putInt("toolbar.pen.1.brush",8)
            .putInt("toolbar.pen.1.profile.color",0x99e2ae4c).putFloat("toolbar.pen.1.profile.width",5)
            .putInt("toolbar.pen.active.surface-qa-main",0).commit();
    }

    private void editor(String language,int mode,boolean blur,boolean reduced,int paper) {
        configure(language,mode,blur,reduced);
        main(()->{
            call(activity,"applyLanguage");
            File file=new File((File)get(activity,"directory"),"surface-qa-main.json");
            Object page=staticCall(notebook,"load",new Class<?>[]{File.class},file);
            set(page,"paperMode",paper);
            call(activity,"open",new Class<?>[]{notebook},page);
            Object tools=get(activity,"floatingTools");
            call(tools,"mode",new Class<?>[]{boolean.class,boolean.class},false,true);
        });
        SystemClock.sleep(550);
        main(()->{
            Object design=get(activity,"design");
            assertEquals("background",mode==2?BG:0xfff7f7f5,get(design,"background"));
            assertEquals("card",mode==2?CARD:0xffffffff,get(design,"surface"));
            assertEquals("toolbar",mode==2?TOOL:0xffffffff,get(design,"floating"));
            assertEquals("dialog",mode==2?DIALOG:0xffffffff,get(design,"dialog"));
            assertEquals("paper",paper==4?0xff000000:0xfffafaf7,call(get(activity,"ink"),"paperColor"));
            Object surface=get(activity,"surface");
            assertEquals("blur mode",mode==2&&blur&&!reduced?"FROSTED":"SOLID",get(surface,"mode").toString());
            View root=(View)get(activity,"root");
            assertEquals("layout direction",language.equals("ar")?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR,
                    root.getLayoutDirection());
            View toolbar=(View)get(get(activity,"floatingTools"),"panel");
            if(mode==2&&(!blur||reduced)){
                assertEquals("opaque toolbar",TOOL,((GradientDrawable)toolbar.getBackground()).getColor().getDefaultColor());
            }
        });
        if(mode==2&&blur&&!reduced){
            SystemClock.sleep(400);
            main(()->{
                Object glass=get(get(activity,"floatingTools"),"glass");
                if(get(glass,"tile")!=null)observedBlurTiles++;
            });
        }
    }

    private void penPopup(String name,boolean capture) {
        main(()->{
            call(activity,"penPanel");
            PopupWindow popup=(PopupWindow)get(activity,"penPopup");
            if(!popup.isShowing())throw new AssertionError("Pen Studio did not open");
            int fill=((GradientDrawable)popup.getBackground()).getColor().getDefaultColor();
            assertEquals("actual pen panel",get(get(activity,"design"),"dialog"),fill);
        });
        if(capture)screenshot(name);
        main(()->((PopupWindow)get(activity,"penPopup")).dismiss());
    }

    private void library(String language,int mode) {
        configure(language,mode,false,false);
        main(()->{
            call(activity,"applyLanguage");set(activity,"section","home");call(activity,"library");
        });
        for(int i=0;i<50;i++){
            Object value=get(activity,"libraryCache");
            if(value instanceof List && ((List<?>)value).size()>=3)return;
            SystemClock.sleep(150);
        }
        throw new AssertionError("Library did not load fixtures");
    }

    private void libraryAndSettings(String language) {
        SystemClock.sleep(400);
        screenshot(phase+"-library");
        main(()->{
            View anchor=findLabel("surface-qa-main",true);
            Object note=null;
            for(Object entry:(List<?>)get(activity,"libraryCache")){
                if("surface-qa-main".equals(get(entry,"id")))note=entry;
            }
            if(note==null)throw new AssertionError("Notebook not indexed");
            call(activity,"documentActions",new Class<?>[]{notebook,View.class},note,anchor);
            Object workspace=get(activity,"libraryWorkspace");
            PopupWindow popup=(PopupWindow)get(workspace,"popup");
            Dialog sheet=(Dialog)get(workspace,"sheet");
            if(popup==null&&sheet==null)throw new AssertionError("Document options did not open");
            View panel=popup!=null?popup.getContentView():findFill(sheet.getWindow().getDecorView(),DIALOG);
            if(panel==null)throw new AssertionError("Document options surface not found");
            assertEquals("library popup fill",DIALOG,((GradientDrawable)panel.getBackground()).getColor().getDefaultColor());
        });
        screenshot(phase+"-library-menu");
        main(()->{
            call(get(activity,"libraryWorkspace"),"closeMenu");
            set(activity,"settingsDetail",true);
            call(activity,"settings");
        });
        SystemClock.sleep(950);
        screenshot(phase+"-appearance");
        main(()->{
            String label=language.equals("ar")?"الأسطح العائمة":"Floating surfaces";
            View row=findLabel(label,false);
            if(row==null||!row.performClick())throw new AssertionError("Appearance setting not visible");
        });
        screenshot(phase+"-appearance-dialog");
    }

    private View findFill(View container,int color){
        if(container.getBackground() instanceof GradientDrawable){
            GradientDrawable background=(GradientDrawable)container.getBackground();
            if(background.getColor()!=null&&background.getColor().getDefaultColor()==color)return container;
        }
        if(container instanceof ViewGroup){
            ViewGroup group=(ViewGroup)container;
            for(int i=0;i<group.getChildCount();i++){
                View found=findFill(group.getChildAt(i),color);
                if(found!=null)return found;
            }
        }
        return null;
    }

    private View findLabel(String label,boolean title){
        List<View> roots=WindowInspector.getGlobalWindowViews();
        for(int i=roots.size()-1;i>=0;i--){
            View found=find(roots.get(i),label,title);
            if(found!=null)return found;
        }
        return null;
    }

    private View find(View view,String label,boolean title){
        if(view.isClickable()){
            String description=String.valueOf(view.getContentDescription());
            if(title?(description.contains("Statistics")&&description.length()>29):description.startsWith(label))return view;
        }
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                View item=find(group.getChildAt(i),label,title);
                if(item!=null)return item;
            }
        }
        return null;
    }

    private void screenshot(String name){
        SystemClock.sleep(500);
        Bitmap[] captured={null};
        main(()->{
            List<View> roots=WindowInspector.getGlobalWindowViews();
            View decor=activity.getWindow().getDecorView();
            int[] origin=new int[2];
            decor.getLocationOnScreen(origin);
            Bitmap bitmap=Bitmap.createBitmap(decor.getWidth(),decor.getHeight(),Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(bitmap);
            canvas.drawColor(Color.BLACK);
            for(View root:roots){
                if(!root.isShown()||root.getWidth()==0||root.getHeight()==0)continue;
                int[] at=new int[2];
                root.getLocationOnScreen(at);
                canvas.save();
                canvas.translate(at[0]-origin[0],at[1]-origin[1]);
                root.draw(canvas);
                canvas.restore();
            }
            captured[0]=bitmap;
        });
        Bitmap bitmap=captured[0];
        try(FileOutputStream stream=new FileOutputStream(new File(output,name+".png"))){
            if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,stream))throw new AssertionError("PNG encode failed");
        }catch(java.io.IOException error){throw new IllegalStateException(error);}
        finally{bitmap.recycle();}
    }

    private void main(Runnable action){
        Throwable[] failed={null};
        runOnMainSync(()->{try{action.run();}catch(Throwable error){failed[0]=error;}});
        if(failed[0]!=null)throw new AssertionError(failed[0]);
    }

    private static void assertEquals(String intent,Object expected,Object observed){
        if(!expected.equals(observed))throw new AssertionError(intent+" expected "+expected+" got "+observed);
    }

    private Class<?> type(String name){
        try{return getTargetContext().getClassLoader().loadClass("com.inkora.app."+name);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }

    private static Field field(Object object,String name)throws ReflectiveOperationException{
        Field field=object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Object get(Object object,String name){
        try{return field(object,name).get(object);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }

    private static void set(Object object,String name,Object value){
        try{field(object,name).set(object,value);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }

    private static Object call(Object object,String name){
        return call(object,name,new Class<?>[0]);
    }

    private static Object call(Object object,String name,Class<?>[] types,Object... args){
        return invoke(object.getClass(),object,name,types,args);
    }

    private static Object staticCall(Class<?> cls,String name,Class<?>[] types,Object... args){
        return invoke(cls,null,name,types,args);
    }

    private static Object invoke(Class<?> cls,Object object,String name,Class<?>[] types,Object... args){
        try{Method method=cls.getDeclaredMethod(name,types);method.setAccessible(true);return method.invoke(object,args);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }

    private static Object make(Class<?> cls,Class<?>[] argTypes,Object... args){
        try{Constructor<?> constructor=cls.getDeclaredConstructor(argTypes);constructor.setAccessible(true);return constructor.newInstance(args);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }
}
