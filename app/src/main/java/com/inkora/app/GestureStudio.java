package com.inkora.app;

import android.widget.*;
import android.view.*;

final class GestureStudio {
    static void show(IntelligentTools t){
        MainActivity a=t.a; LinearLayout form=a.vertical();
        form.addView(a.muted(t.t("Lift after a clear spacing mark, joining arc, or arrow. Briefly hold for underlines, brackets, highlight frames, and selection shortcuts. Hold a loose selection loop while keeping it around the ink.","ارفع القلم بعد علامة مسافة واضحة أو قوس ضمّ أو سهم. ثبّت القلم قليلًا للتسطير والأقواس وإطار التظليل واختصارات التحديد. ثبّته عند نهاية دائرة تحديد غير مكتملة حول الحبر."),14));
        toggle(t,form,"enabled","Smart Gestures","إيماءات القلم الذكية",false);
        toggle(t,form,"erase","Scribble to Erase","الخربشة للمسح",true);
        form.addView(a.heading(t.t("Scribble erasing mode","وضع المسح بالخربشة"),16));
        String[] modes={t.t("Smart Word Erase (default)","مسح الكلمة الذكي (افتراضي)"),t.t("Whole Stroke Erase","مسح الخط كاملاً"),t.t("Partial Erase","المسح الجزئي")};
        RadioGroup eraseModes=new RadioGroup(a);eraseModes.setOrientation(RadioGroup.VERTICAL);int current=ContinuousGestures.eraseMode(t);
        for(int i=0;i<modes.length;i++){RadioButton option=new RadioButton(a);option.setId(View.generateViewId());option.setText(modes[i]);option.setTextColor(a.design.text);option.setButtonTintList(android.content.res.ColorStateList.valueOf(a.design.accent));option.setMinHeight(a.dp(48));eraseModes.addView(option);if(i==current)eraseModes.check(option.getId());}
        eraseModes.setOnCheckedChangeListener((group,id)->{for(int i=0;i<group.getChildCount();i++)if(group.getChildAt(i).getId()==id){a.prefs.edit().putInt("gesture.eraseMode",i).apply();break;}});form.addView(eraseModes);
        form.addView(a.muted(t.t("Smart Word removes nearby letters and associated dots. Partial retains uncovered ink.","يمسح الوضع الذكي حروف الكلمة والنقاط المرتبطة بها. يُبقي الوضع الجزئي الحبر غير المغطى."),13));
        toggle(t,form,"confirm","Confirm before erasing","التأكيد قبل المسح",false);
        toggle(t,form,"closed","Circle to Select","دائرة للتحديد",true);
        toggle(t,form,"move","Smart Move","تحريك الكتابة بالإيماءة",true);
        toggle(t,form,"arrow","Smart Arrow","السهم الذكي",true);
        toggle(t,form,"underline","Smart Underline","التسطير الذكي",true);
        toggle(t,form,"highlight","Frame to Highlight","إطار للتظليل",false);
        toggle(t,form,"space","Insert Space","إضافة مسافة",false);
        toggle(t,form,"join","Join Words","دمج المسافات",false);
        toggle(t,form,"bracket","Smart Bracket","القوس الذكي",false);
        toggle(t,form,"duplicate","Quick Duplicate (single-stroke cross)","النسخ السريع",false);
        toggle(t,form,"bookmark","Quick Bookmark (margin star)","إشارة مرجعية سريعة",false);
        toggle(t,form,"flash","Smart Flashcard (held F)","بطاقة مراجعة ذكية",false);
        toggle(t,form,"double","Double Underline","تسطير مزدوج",false);
        toggle(t,form,"line","Insert Line","إضافة سطر",false);
        toggle(t,form,"undo","Gesture Undo (curved arrow)","التراجع بالإيماءة",false);
        toggle(t,form,"redo","Gesture Redo (curved arrow)","الإعادة بالإيماءة",false);
        toggle(t,form,"haptic","Haptic feedback","استجابة اهتزازية",false);
        form.addView(a.label(t.t("Sensitivity","الحساسية"),14));
        form.addView(a.muted(t.t("Higher sensitivity accepts more endpoint wobble, slant and loop opening, and lowers the path length needed for a scribble while still requiring repeated reversals.", "تسمح الحساسية الأعلى باهتزاز وميل أكبر عند النهاية وفتحة أوسع للدائرة، وتخفّض طول المسار المطلوب للشخبطة مع بقاء شرط الاتجاهات المتعاقبة."),13));SeekBar sensitivity=new SeekBar(a);sensitivity.setMax(100);sensitivity.setProgress(a.prefs.getInt("gesture.sensitivity",50));sensitivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){if(user)a.prefs.edit().putInt("gesture.sensitivity",p).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});form.addView(sensitivity);
        form.addView(a.button(t.t("Animated gesture demonstrations","شرح الإيماءات المتحرك"),()->GesturePreview.choose(t)));
        form.addView(a.heading(t.t("Practice","التدريب"),17));
        form.addView(a.muted(t.t("Enable Smart Gestures and the gesture you want to try. Practice is separate from your documents.",
            "فعّل الإيماءات الذكية والإيماءة التي تريد تجربتها. التدريب منفصل عن مستنداتك."),13));
        Notebook sandbox=new Notebook("gesture-practice","Practice");
        sandbox.paper=0xff17191e;sandbox.paperWidth=600;sandbox.paperHeight=360;
        InkView practice=new InkView(a,sandbox,()->{});
        practice.practiceGesture=true;practice.arabic=a.arabic;practice.color=0xfff4ba58;
        practice.width=4;practice.pageFlow=false;
        practice.smartHold=a.prefs.getBoolean("smartHold",true);
        practice.holdDelay=a.prefs.getInt("holdDelay",500);
        String[] names=a.arabic?GesturePreview.AR:GesturePreview.EN;
        int[] exercise={4};
        TextView hint=a.muted("",13);
        TextView scenario=a.button(t.t("Choose a practice example","اختر مثالًا للتدريب"),()->a.menu(t.t("Choose a practice example","اختر مثالًا للتدريب"),
            names,i->{exercise[0]=i;seed(practice,i);hint.setText(instruction(t,i));}));
        Runnable reset=()->{seed(practice,exercise[0]);hint.setText(instruction(t,exercise[0]));};
        form.addView(scenario);
        form.addView(hint);
        form.addView(practice,new LinearLayout.LayoutParams(-1,a.dp(220)));
        practice.post(()->{practice.viewport.fit(600,360,practice.getWidth(),practice.getHeight(),false);reset.run();});
        form.addView(a.button(t.t("Reset practice example","إعادة مثال التدريب"),reset));
        form.addView(a.button(t.t("Restore gesture defaults","استعادة إعدادات الإيماءات"),()->{android.content.SharedPreferences.Editor e=a.prefs.edit();for(String k:new String[]{"erase","eraseMode","confirm","closed","move","arrow","underline","highlight","space","join","bracket","duplicate","bookmark","flash","double","line","undo","redo","haptic","sensitivity"})e.remove("gesture."+k);e.apply();eraseModes.check(eraseModes.getChildAt(0).getId());Toast.makeText(a,t.t("Defaults restored; reopen Studio to refresh controls","تمت الاستعادة؛ أعد فتح الاستوديو لتحديث الخيارات"),Toast.LENGTH_SHORT).show();}));
        a.dialog().setTitle(t.t("Gesture Studio","استوديو الإيماءات")).setView(form).setPositiveButton(t.t("Done","تم"),null).show();
    }
    private static String instruction(IntelligentTools t,int type){
        switch(type){
            case 4:return t.t("Draw a short, roughly vertical mark in the gap on the same line and lift.",
                "ارسم خطًا شبه عمودي في الفراغ بين الكلمتين على السطر نفسه، ثم ارفع القلم.");
            case 5:return t.t("Draw a shallow U under the two ends facing the gap and lift.",
                "ارسم قوسًا مفتوحًا لأعلى تحت طرفَي الكلمتين المتقابلين، ثم ارفع القلم.");
            case 6:return t.t("Draw a short vertical mark between the two lines of ink and lift.",
                "ارسم خطًا قصيرًا بين سطرَي الحبر ثم ارفع القلم.");
            case 2:case 15:return t.t("Briefly hold at the end of a line under the ink. For double underline, repeat just below it.",
                "ثبّت القلم قليلًا عند نهاية الخط تحت الحبر. للتسطير المزدوج كرّر أسفله مباشرة.");
            case 12:case 13:return t.t("The ink is preselected. Draw the shortcut beside it and hold briefly.",
                "الحبر محدد مسبقًا. ارسم علامة الاختصار بجواره وثبّتها قليلًا.");
            case 9:case 10:return t.t("Draw the curved arrow in the blank area and briefly hold at the tip.",
                "ارسم السهم المنحني في المساحة الفارغة وثبّت القلم قليلًا عند طرفه.");
            case 14:return t.t("Drag the preselected ink with the stylus.", "حرّك الحبر المحدد مسبقًا بالقلم.");
            case 0:return t.t("Scribble across the ink and lift.", "اشخبط فوق الحبر ثم ارفع القلم.");
            case 1:return t.t("Circle the ink. Briefly hold if the circle is loose.", "أحط الحبر بدائرة. ثبّت القلم قليلًا إذا بقيت فتحة واسعة.");
            case 3:return t.t("Frame the ink and briefly hold.", "ارسم إطارًا حول الحبر وثبّت القلم قليلًا.");
            case 8:return t.t("Draw a bracket facing the ink, then hold briefly.", "ارسم قوسًا مفتوحًا باتجاه الحبر وثبّت القلم قليلًا.");
            case 11:return t.t("Draw a star near the page edge and briefly hold.", "ارسم نجمة قرب حافة الصفحة وثبّت القلم قليلًا.");
            default:return t.t("Draw the arrow in the blank area and lift.", "ارسم السهم في المساحة الفارغة ثم ارفع القلم.");
        }
    }

    private static void seed(InkView practice,int type){
        practice.rollback();
        practice.clearSelection();
        practice.page().clear();
        practice.undoHistory.clear();
        practice.redoHistory.clear();
        practice.book.studyPage(0).clear();
        practice.lastGestureUnderline=null;
        if(type==9||type==10)practice.checkpoint();
        if(type!=7&&type!=11){
            word(practice,145,105);
            if(type==6)word(practice,145,205);
            else if(type==4||type==5||type==0)word(practice,312,105);
        }
        if(type==10){
            practice.checkpoint();
            word(practice,310,105);
            practice.undo();
        }
        if(type==12||type==13||type==14){
            practice.selectionPage=practice.page();
            practice.selection.addAll(practice.page());
            practice.continuousSelection=true;
        }
        practice.layers.invalidate();
        practice.invalidate();
    }

    private static void word(InkView view,float x,float y){
        float[][] letterPaths={{0,35,10,2,14,28,29,25},{34,33,37,16,45,11,55,32},{60,29,73,32,84,21,89,4}};
        if(view.arabic)letterPaths=new float[][]{{0,25,7,35,22,38,41,31,52,12,55,29,68,34,88,28},{23,47,25,47},{73,16,75,16}};
        for(float[] path:letterPaths){
            Notebook.Stroke stroke=new Notebook.Stroke(view.color,3.5f);
            stroke.brush=0;stroke.engine=3;
            for(int i=0;i<path.length;i+=2)stroke.points.add(new Notebook.Sample(x+path[i],y+path[i+1],1));
            view.page().add(stroke);
        }
    }

    static void toggle(IntelligentTools t,LinearLayout form,String key,String en,String ar,boolean fallback){MainActivity a=t.a;Switch s=HigControls.toggle(a,a.design);s.setText(t.t(en,ar));s.setChecked(a.prefs.getBoolean("gesture."+key,fallback));s.setOnCheckedChangeListener((v,on)->{a.prefs.edit().putBoolean("gesture."+key,on).apply();if(a.ink!=null)a.ink.invalidate();});form.addView(s);}
}
