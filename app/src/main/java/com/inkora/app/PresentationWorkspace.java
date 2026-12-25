package com.inkora.app;

import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.net.Uri;
import java.io.*;
import java.util.*;

/** Presentation import and independent notes pages, using the existing annotation store. */
final class PresentationWorkspace {
    static Notebook importFile(MainActivity a,Uri uri,String project,String folder)throws Exception{
        String title="Presentation.pptx";
        try(android.database.Cursor c=a.getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst()&&c.getString(0)!=null)title=c.getString(0);}catch(Exception ignored){}
        Notebook n=new Notebook(UUID.randomUUID().toString(),title);n.project=project;n.folder=folder;n.pptx=n.id+".pptx";n.pdf=n.id+".pdf";
        File original=new File(a.directory,n.pptx),derived=new File(a.directory,n.pdf);
        boolean ok=false;
        try{
            try(InputStream in=a.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(original)){if(in==null)throw new IOException("No presentation stream");a.copyBounded(in,out,256L*1024*1024);}
            try(PresentationFile deck=new PresentationFile(original)){n.paperWidth=deck.width;n.paperHeight=deck.height;n.exportWidth=deck.width;n.exportHeight=deck.height;n.pages.clear();for(int i=0;i<deck.slides.size();i++){n.pages.add(new ArrayList<>());n.slideMap.add(i);n.noteTemplates.add(0);}deck.write(derived,n.slideMap,n.noteTemplates);}
            try(PdfRenderer r=new PdfRenderer(ParcelFileDescriptor.open(derived,ParcelFileDescriptor.MODE_READ_ONLY))){if(r.getPageCount()!=n.pages.size())throw new IOException("Invalid slide cache");}
            n.save(a.directory);ok=true;return n;
        }catch(OutOfMemoryError e){throw new IOException("Presentation exceeds available rendering memory",e);}finally{if(!ok){derived.delete();original.delete();}}
    }
    static void menu(MainActivity a){
        if(a.book==null||!a.book.presentation())return;
        if(a.workspace!=null&&a.workspace.split()){android.widget.Toast.makeText(a,a.tr("Close Split View before reorganizing slides","أغلق العرض المقسّم لتنظيم الشرائح"),android.widget.Toast.LENGTH_SHORT).show();return;}
        int p=a.book.viewport.state().page();boolean notes=a.book.slideAt(p)<0;
        String[] options=notes?new String[]{a.tr("Insert notes page after this page","إضافة صفحة ملاحظات بعد هذه الصفحة"),a.tr("Move notes page earlier","نقل صفحة الملاحظات للأعلى"),a.tr("Move notes page later","نقل صفحة الملاحظات للأسفل"),a.tr("Remove notes page","حذف صفحة الملاحظات")}:new String[]{a.tr("Insert notes page after slide","إضافة صفحة ملاحظات بعد الشريحة")};
        a.menu(a.tr("Lecture notes","ملاحظات المحاضرة"),options,i->{if(i==0)a.menu(a.tr("Paper template","قالب الورق"),a.templates(),template->change(a,p,0,template));else if(i==1||i==2)change(a,p,i,0);else a.dialog().setTitle(a.tr("Remove notes page?","حذف صفحة الملاحظات؟")).setMessage(a.tr("The original slide will not be changed.","لن تتغير الشريحة الأصلية.")).setNegativeButton(a.tr("Cancel","إلغاء"),null).setPositiveButton(a.tr("Remove","حذف"),(d,w)->change(a,p,3,0)).show();});
    }
    static <T> void remap(Map<Integer,T> map,int p,int q,int mode){Map<Integer,T> copy=new HashMap<>(map);map.clear();for(Map.Entry<Integer,T> e:copy.entrySet()){int i=e.getKey();if(mode==0)map.put(i>=q?i+1:i,e.getValue());else if(mode==3){if(i!=p)map.put(i>p?i-1:i,e.getValue());}else map.put(i==p?q:i==q?p:i,e.getValue());}}
    static void change(MainActivity a,int p,int mode,int template){
        a.ink.rollback();a.captureEditorSettings();Notebook n=a.book.snapshot();int q=mode==0?p+1:mode==1?p-1:mode==2?p+1:p;
        if(p<0||p>=n.pages.size()||mode!=0&&n.slideAt(p)>=0||q<0||q>n.pages.size()||mode==2&&q==n.pages.size())return;
        if(mode==0){n.pages.add(q,new ArrayList<>());n.slideMap.add(q,-1);n.noteTemplates.add(q,template);}
        else if(mode==3){n.pages.remove(p);n.slideMap.remove(p);n.noteTemplates.remove(p);q=Math.min(p,n.pages.size()-1);}
        else{Collections.swap(n.pages,p,q);Collections.swap(n.slideMap,p,q);Collections.swap(n.noteTemplates,p,q);}
        remap(n.texts,p,q,mode);remap(n.images,p,q,mode);remap(n.pagePaper,p,q,mode);n.pruneStudy();n.viewport.navigateExplicit(q,n.pages.size());
        a.save();a.runDiskJob(a.tr("Updating presentation…","جار تحديث العرض…"),()->{File target=new File(a.directory,n.pdf),temp=File.createTempFile("slides-",".pdf",a.directory),previous=File.createTempFile("slides-old-",".pdf",a.directory);
            try{try(PresentationFile deck=new PresentationFile(new File(a.directory,n.pptx))){deck.write(temp,n.slideMap,n.noteTemplates);}
                java.nio.file.Files.copy(target.toPath(),previous.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                java.nio.file.Files.move(temp.toPath(),target.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                try{n.save(a.directory);}catch(Exception e){java.nio.file.Files.move(previous.toPath(),target.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);throw e;}
                return n;
            }finally{temp.delete();previous.delete();}
        },true);
    }
}
