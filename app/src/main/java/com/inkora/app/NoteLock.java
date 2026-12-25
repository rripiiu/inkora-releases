package com.inkora.app;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.provider.Settings;
import android.widget.Toast;
import java.util.HashSet;
import java.util.Set;

/** App-level privacy gate using the user's Android screen credential. */
final class NoteLock {
    static final int AUTH=2940;
    final MainActivity a;
    final Set<String> authorized=new HashSet<>();
    private Runnable pending;
    NoteLock(MainActivity a){this.a=a;}
    boolean locked(String id){return a.prefs.getBoolean("note.lock."+id,false);}
    boolean requiresUnlock(String id){return locked(id)&&!authorized.contains(id);}
    void access(String id,Runnable action){
        if(!requiresUnlock(id)){action.run();return;}
        authenticate(()->{authorized.add(id);action.run();});
    }
    void toggle(Notebook n){
        boolean enable=!locked(n.id);
        authenticate(()->{
            a.prefs.edit().putBoolean("note.lock."+n.id,enable).apply();
            authorized.remove(n.id);
            if(a.book!=null&&a.book.id.equals(n.id)&&enable)a.library();
            else a.fillLibrary();
        });
    }
    void authenticate(Runnable action){
        if(pending!=null)return;
        KeyguardManager manager=a.getSystemService(KeyguardManager.class);
        Intent intent=manager==null||!manager.isDeviceSecure()?null:
            manager.createConfirmDeviceCredentialIntent(a.tr("INKORA note lock","قفل مستند INKORA"),
                a.tr("Confirm your device screen lock","أكّد قفل شاشة الجهاز"));
        if(intent==null){
            Toast.makeText(a,a.tr("Set a device screen lock in Settings first","أضف قفل شاشة للجهاز في الإعدادات أولاً"),Toast.LENGTH_LONG).show();
            return;
        }
        pending=action;
        try{a.startActivityForResult(intent,AUTH);}
        catch(RuntimeException ex){pending=null;a.error(ex);}
    }
    void result(int result){
        Runnable action=pending;pending=null;
        if(result==Activity.RESULT_OK&&action!=null)action.run();
    }
    void settings(){
        a.dialog().setTitle(a.tr("Note lock","قفل المستند"))
            .setMessage(a.tr("Locked notes require your Android screen credential. The lock hides content inside INKORA; files and backups are not encrypted.",
                "تتطلب المستندات المقفلة تأكيد قفل شاشة أندرويد. يخفي القفل المحتوى داخل INKORA؛ الملفات والنسخ الاحتياطية غير مشفّرة."))
            .setPositiveButton(a.tr("Device security settings","إعدادات أمان الجهاز"),(d,w)->{
                try{a.startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));}catch(RuntimeException ex){a.error(ex);}
            }).setNegativeButton(a.tr("Done","تم"),null).show();
    }
}
