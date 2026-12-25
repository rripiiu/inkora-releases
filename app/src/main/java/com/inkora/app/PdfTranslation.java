package com.inkora.app;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;
import java.io.File;
import java.util.concurrent.Future;

/** A translation session never modifies the document or the selection. */
final class PdfTranslation {
    private Runnable resetCopyLabel;
    private final MainActivity activity;
    private final InkView reader;
    private final int page;
    private final RectF region;
    private final EditText original;
    private final TextView result,status,primary,secondary;
    private Dialog dialog;
    private Translator translator;
    private Future<?> extraction;
    private long request;
    private boolean showingOriginal;
    private String sourceText="", translated="";
    private final int selectionGeneration;

    PdfTranslation(MainActivity activity, InkView reader, int page, RectF region,
                   String selected, boolean ocr) {
        this.activity=activity;
        this.reader=reader;
        this.page=page;
        this.region=new RectF(region);
        selectionGeneration=activity.smartSelection.selectionGeneration;
        LinearLayout body=activity.vertical();
        activity.pad(body,16);
        TextView direction=activity.label("English → العربية",14);
        direction.setTextDirection(View.TEXT_DIRECTION_LTR);
        body.addView(direction);
        activity.space(body,8);
        status=activity.muted("",14);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        body.addView(status);
        original=HigControls.field(activity,activity.design);
        if(!ocr){original.setKeyListener(null);original.setTextIsSelectable(true);}
        original.setMinLines(3);
        original.setMaxLines(7);
        original.setTextDirection(View.TEXT_DIRECTION_LTR);
        original.setGravity(Gravity.LEFT|Gravity.TOP);
        body.addView(original);
        result=activity.label("",17);
        result.setTextIsSelectable(true);
        result.setTextDirection(View.TEXT_DIRECTION_RTL);
        result.setGravity(Gravity.RIGHT|Gravity.TOP);
        body.addView(result);
        activity.space(body,12);
        LinearLayout actions=new HigControls.ActionRow(activity);
        primary=activity.primaryButton("",()->{});
        secondary=activity.button("",()->{});
        for(TextView action:new TextView[]{primary,secondary}){
            action.setMinimumHeight(activity.dp(48));
            actions.addView(action,new LinearLayout.LayoutParams(0,-2,1));
        }
        body.addView(actions);
        dialog=activity.dialog().setTitle(t("Translation","الترجمة")).setView(body)
                .setNegativeButton(t("Close","إغلاق"),null).show();
        dialog.setOnDismissListener(d->release());
        anchorDialog();
        result.setVisibility(View.GONE);
        secondary.setVisibility(View.GONE);
        original.setText(selected==null?"":selected);
        original.setVisibility(ocr?View.GONE:View.VISIBLE);
        if(ocr)extract();
        else {
            ready();
            if(activity.prefs.getBoolean("pdf.translation.en-ar.ready",false))translate();
        }
    }

    private String t(String en,String ar){return activity.tr(en,ar);}

    private void anchorDialog(){
        if(reader.getWidth()<activity.dp(680))return;
        Window window=dialog.getWindow();
        if(window==null)return;
        Rect safe=new Rect();
        reader.getWindowVisibleDisplayFrame(safe);
        int[] at=new int[2];
        reader.getLocationOnScreen(at);
        Rect pane=new Rect(at[0],at[1],at[0]+reader.getWidth(),at[1]+reader.getHeight());
        if(!safe.intersect(pane))return;
        int width=Math.min(activity.dp(440),safe.width()-activity.dp(24));
        int height=Math.min(activity.dp(480),safe.height()-activity.dp(24));
        if(width<activity.dp(320)||height<activity.dp(330))return;
        var selected=reader.viewport.toScreen(region.centerX(),region.bottom);
        WindowManager.LayoutParams attrs=window.getAttributes();
        attrs.gravity=Gravity.TOP|Gravity.LEFT;
        attrs.width=width;
        attrs.height=height;
        attrs.x=Math.max(safe.left,Math.min(safe.right-width,at[0]+(int)selected.x()-width/2));
        attrs.y=Math.max(safe.top,Math.min(safe.bottom-height,at[1]+(int)selected.y()+activity.dp(8)));
        window.setAttributes(attrs);
    }

    private void ready(){
        status.setText(t("Review the English text. First use may require a language model download.",
                "راجع النص الإنجليزي. قد يتطلب الاستخدام الأول تنزيل نموذج اللغة."));
        primary.setText(t("Translate to Arabic","ترجمة إلى العربية"));
        primary.setEnabled(true);
        primary.setOnClickListener(v->translate());
    }

    private boolean current(long token){
        return token==request&&dialog!=null&&dialog.isShowing()&&!activity.isDestroyed()
                &&activity.ink==reader&&activity.smartSelection.selectionGeneration==selectionGeneration;
    }

    private void extract(){
        long token=++request;
        status.setText(t("Extracting text…","جارٍ استخراج النص…"));
        primary.setText(t("Extracting…","جارٍ الاستخراج…"));
        primary.setEnabled(false);
        RectF clipped=new RectF(region);
        if(!clipped.intersect(0,0,reader.paperW,reader.paperH)){noText();return;}
        File file=new File(activity.directory,reader.book.pdf);
        extraction=activity.imageStore.worker.submit(()->{
            try{
                String recognized=PdfTextLayer.recognize(activity.getApplicationContext(),file,page,clipped,"eng");
                activity.runOnUiThread(()->{
                    if(!current(token))return;
                    if(recognized.trim().isEmpty()){noText();return;}
                    original.setText(recognized);
                    original.setVisibility(View.VISIBLE);
                    ready();
                });
            }catch(Exception|LinkageError|OutOfMemoryError e){
                activity.runOnUiThread(()->{
                    if(!current(token))return;
                    status.setText(t("Text extraction failed","تعذّر استخراج النص")+" — "+reason(e));
                    primary.setEnabled(true);
                    primary.setText(t("Retry extraction","أعد الاستخراج"));
                    primary.setOnClickListener(v->extract());
                });
            }
        });
    }

    private void noText(){
        status.setText(t("No text found. Select another area.","لم يُعثر على نص. حدّد منطقة أخرى."));
        primary.setEnabled(true);
        primary.setText(t("Select another area","حدّد منطقة أخرى"));
        primary.setOnClickListener(v->close());
    }

    private void translate(){
        String input=original.getText().toString().trim();
        if(input.isEmpty()){
            status.setText(t("Enter English text","أدخل النص الإنجليزي"));
            return;
        }
        long token=++request;
        InputMethodManager keyboard=activity.getSystemService(InputMethodManager.class);
        if(keyboard!=null)keyboard.hideSoftInputFromWindow(original.getWindowToken(),0);
        primary.setEnabled(false);
        original.setEnabled(false);
        status.setText(t("Preparing language model…","جارٍ تهيئة نموذج اللغة…"));
        try{
            if(translator==null)translator=Translation.getClient(new TranslatorOptions.Builder()
                    .setSourceLanguage(TranslateLanguage.ENGLISH)
                    .setTargetLanguage(TranslateLanguage.ARABIC).build());
            Translator engine=translator;
            engine.downloadModelIfNeeded(new DownloadConditions.Builder().build())
                    .addOnSuccessListener(unused->{
                        if(!current(token))return;
                        activity.prefs.edit().putBoolean("pdf.translation.en-ar.ready",true).apply();
                        status.setText(t("Translating…","جارٍ الترجمة…"));
                        translatePart(engine,token,input,0,new StringBuilder());
                    }).addOnFailureListener(error->failed(token,error));
        }catch(RuntimeException|LinkageError error){failed(token,error);}
    }

    private void translatePart(Translator engine,long token,String input,int start,StringBuilder output){
        if(!current(token))return;
        int end=Math.min(input.length(),start+2000);
        if(end<input.length()){
            int boundary=end;
            while(boundary>start+1000&&!Character.isWhitespace(input.charAt(boundary)))boundary--;
            if(boundary>start+1000)end=boundary;
            else if(Character.isLowSurrogate(input.charAt(end)))end--;
        }
        int tail=end;
        while(tail<input.length()&&Character.isWhitespace(input.charAt(tail)))tail++;
        String separator=input.substring(end,tail);
        int next=tail;
        engine.translate(input.substring(start,end)).addOnSuccessListener(value->{
            if(!current(token))return;
            if(value.trim().isEmpty()){
                failed(token,new IllegalStateException(t("Empty translation","الترجمة فارغة")));
                return;
            }
            output.append(value.trim()).append(separator);
            if(next<input.length()){
                translatePart(engine,token,input,next,output);
                return;
            }
            sourceText=input;
            translated=output.toString();
            showResult();
        }).addOnFailureListener(error->failed(token,error));
    }

    private void failed(long token,Throwable error){
        if(!current(token))return;
        original.setEnabled(true);
        primary.setEnabled(true);
        primary.setText(t("Retry translation","أعد محاولة الترجمة"));
        status.setText(t("Translation unavailable","الترجمة غير متاحة")+" — "+reason(error));
    }

    private String reason(Throwable error){
        String message=error.getLocalizedMessage();
        return message==null?error.getClass().getSimpleName():message;
    }

    private void showResult(){
        status.setText(t("Machine translation powered by Google Translate",
                "ترجمة آلية باستخدام Google Translate"));
        original.setVisibility(View.GONE);
        result.setVisibility(View.VISIBLE);
        result.setText(translated);
        primary.setEnabled(true);
        primary.setText(t("Copy translation","نسخ الترجمة"));
        primary.setOnClickListener(v->{
            ClipboardManager clipboard=activity.getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText("INKORA",translated));
            SmartSelection.Item item=new SmartSelection.Item(null,0,translated,null);
            activity.smartSelection.origin(item,reader,page);
            activity.smartSelection.remember(item);
            primary.setText(t("Copied ✓","تم النسخ ✓"));
            if(resetCopyLabel!=null)primary.removeCallbacks(resetCopyLabel);
            resetCopyLabel=()->primary.setText(t("Copy translation","نسخ الترجمة"));
            primary.postDelayed(resetCopyLabel,1400);
        });
        secondary.setVisibility(View.VISIBLE);
        secondary.setText(t("Show original text","عرض النص الأصلي"));
        secondary.setOnClickListener(v->{
            showingOriginal=!showingOriginal;
            original.setText(sourceText);
            original.setKeyListener(null);
            original.setTextIsSelectable(true);
            original.setEnabled(true);
            original.setVisibility(showingOriginal?View.VISIBLE:View.GONE);
            secondary.setText(showingOriginal?t("Hide original","إخفاء الأصل"):
                    t("Show original text","عرض النص الأصلي"));
        });
    }

    void close(){if(dialog!=null)dialog.dismiss();}

    private void release(){
        if(resetCopyLabel!=null)primary.removeCallbacks(resetCopyLabel);
        request++;
        dialog=null;
        if(extraction!=null){extraction.cancel(false);extraction=null;}
        if(translator!=null){translator.close();translator=null;}
        activity.smartSelection.translationClosed(this);
    }
}
