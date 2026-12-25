package com.inkora.app;

import android.graphics.*;
import android.view.View;

final class LibraryPagePreview extends View {
    private final MainActivity a;
    private final Notebook note;
    private final int page,cap;
    private final MainActivity.Cover fallback;
    private final RectF imageBounds=new RectF();
    private boolean showedPlaceholder,startedHandoff;
    private long handoffStart;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);

    LibraryPagePreview(MainActivity a,Notebook note,int page,int cap){
        this(a,note,page,cap,false);
    }

    LibraryPagePreview(MainActivity a,Notebook note,int page,int cap,boolean library){
        super(a);this.a=a;this.note=note;this.page=page;this.cap=cap;
        fallback=library?a.new Cover(note):null;
        setContentDescription(library?a.localized(R.string.library_preview_label,note.title)
            :a.tr("Preview of ","معاينة ")+note.title);
        if(!library)setBackground(Design.rounded(a.design.surface,a.design.border,a.dp(12)));
        setClipToOutline(!library);
    }
    @Override protected void onDraw(Canvas canvas){
        boolean locked=a.noteLock.requiresUnlock(note.id);
        Bitmap b=locked?null:a.thumbnails.documentPage(a,note,page,this,cap);
        if(b==null&&fallback!=null&&!locked){
            showedPlaceholder=true;
            int width=Math.min(a.dp(130),getWidth()),height=Math.min(a.dp(174),getHeight());
            fallback.layout(0,0,width,height);
            int save=canvas.save();
            canvas.translate((getWidth()-width)/2f,(getHeight()-height)/2f);
            fallback.draw(canvas);
            canvas.restoreToCount(save);
            return;
        }
        if(b==null){
            paint.setColor(a.design.muted);paint.setTextSize(a.dp(13));paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(locked?a.tr("Locked","مقفل"):a.tr("Page preview","معاينة الصفحة"),
                getWidth()/2f,getHeight()/2f,paint);
            return;
        }
        float scale=Math.min(getWidth()/(float)b.getWidth(),getHeight()/(float)b.getHeight());
        float w=b.getWidth()*scale,h=b.getHeight()*scale;
        if(!startedHandoff){
            startedHandoff=true;
            if(showedPlaceholder&&UiPerformance.motion(a))
                handoffStart=android.os.SystemClock.uptimeMillis();
        }
        if(handoffStart!=0){
            int alpha=(int)Math.min(255,(android.os.SystemClock.uptimeMillis()-handoffStart)*255/130);
            paint.setAlpha(alpha);
            if(alpha<255)postInvalidateOnAnimation();
            else handoffStart=0;
        }
        imageBounds.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);
        canvas.drawBitmap(b,null,imageBounds,paint);
        paint.setAlpha(255);
    }
}
