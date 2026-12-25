package com.inkora.app;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.util.concurrent.*;

/** Independent renderer per request; stale results are disposed, not displayed. */
final class PdfPreviewRenderer {
    interface Callback {void ready(Bitmap b,int width,int height,Exception error);}
    private final ThreadPoolExecutor worker=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(1));
    private final Handler main=new Handler(Looper.getMainLooper());
    private Future<?> pending;
    private int generation;
    void render(File file,int page,Callback callback){int token=++generation;if(pending!=null){pending.cancel(false);worker.purge();}pending=worker.submit(()->{Bitmap b=null;int w=0,h=0;Exception failure=null;try(PdfRenderer r=new PdfRenderer(ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY));PdfRenderer.Page p=r.openPage(page)){w=p.getWidth();h=p.getHeight();float scale=Math.min(2f,1800f/Math.max(w,h));b=Bitmap.createBitmap(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);p.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);}catch(Exception|OutOfMemoryError e){failure=e instanceof Exception?(Exception)e:new java.io.IOException("Not enough memory to display PDF",e);}final Bitmap result=b;final int width=w,height=h;final Exception error=failure;main.post(()->{if(token!=generation){if(result!=null)result.recycle();return;}callback.ready(result,width,height,error);});});}
    void cancel(){generation++;if(pending!=null){pending.cancel(false);worker.purge();}pending=null;}
    void close(){cancel();worker.shutdown();}
}
