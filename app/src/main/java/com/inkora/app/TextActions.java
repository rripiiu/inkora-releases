package com.inkora.app;

import android.content.Intent;
import android.net.Uri;
import android.util.Patterns;
import android.view.View;
import java.util.regex.Pattern;
import com.inkora.ink.StudyIntelligence;

/** Explicit, screen-only actions for selected or recognized text. */
final class TextActions {
    private static final Pattern PHONE=Pattern.compile("\\+?[0-9][0-9 ()-]{5,22}[0-9]");
    private static final Pattern EQUATION=Pattern.compile("[0-9 .()+*/^=xX−×÷-]{3,100}");
    static View icon(MainActivity a,String value){
        if(value==null||!a.prefs.getBoolean("text.actionIcons",true))return null;
        String text=value.trim();
        if(text.length()>300)return null;
        if(Patterns.EMAIL_ADDRESS.matcher(text).matches())
            return a.icon("Mail",a.tr("Email draft","مسودة بريد"),()->open(a,new Intent(Intent.ACTION_SENDTO,Uri.fromParts("mailto",text,null))));
        if(PHONE.matcher(text).matches()&&text.replaceAll("\\D","").length()>=7)
            return a.icon("Phone",a.tr("Open dialer","فتح الاتصال"),()->open(a,new Intent(Intent.ACTION_DIAL,Uri.fromParts("tel",text,null))));
        if(Patterns.WEB_URL.matcher(text).matches()){
            Uri url=Uri.parse(text.contains("://")?text:"https://"+text);
            if(url.getHost()!=null&&("http".equalsIgnoreCase(url.getScheme())||"https".equalsIgnoreCase(url.getScheme())))
                return a.icon("Link",a.tr("Open link","فتح الرابط"),()->open(a,new Intent(Intent.ACTION_VIEW,url)));
        }
        if(EQUATION.matcher(text).matches()&&text.matches(".*[+*/^=−×÷-].*")){
            try{
                String answer=StudyIntelligence.solve(text.replace('−','-').replace('×','*').replace('÷','/'));
                return a.icon("Equal",a.tr("Show result","عرض الناتج"),()->a.dialog()
                    .setTitle(a.tr("Result","الناتج")).setMessage(answer).setPositiveButton(a.tr("Done","تم"),null).show());
            }catch(RuntimeException ignored){}
        }
        return null;
    }
    static void open(MainActivity a,Intent intent){
        try{a.startActivity(intent);}catch(android.content.ActivityNotFoundException ex){
            FluidFeedback.show(a,a.tr("No app can open this action","لا يوجد تطبيق لهذا الإجراء"));
        }
    }
}
