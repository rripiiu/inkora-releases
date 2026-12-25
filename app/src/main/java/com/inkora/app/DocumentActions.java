package com.inkora.app;

import android.app.Dialog;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import java.io.*;
import java.util.*;

/** Direct library actions; exports do not navigate into an editor. */
final class DocumentActions {
    static void show(MainActivity a,Notebook n){show(a,n,null);}
    static void show(MainActivity a,Notebook n,android.view.View anchor){
        if(n.trashed){a.bookMenu(n);return;}
        if(a.noteLock.locked(n.id)){
            FluidMenus.show(a,anchor,n.title,new String[]{a.tr("Open locked note","فتح مستند مقفل"),a.tr("Remove note lock","إزالة قفل المستند")},i->{
                if(i==0)a.open(n);else a.noteLock.toggle(n);
            });
            return;
        }
        boolean pinned=a.prefs.getBoolean("pin."+n.id,false);
        String[] options={IconRegistry.label("OpenDocument",a.tr("Open","فتح")),pinned?IconRegistry.label("PinOff",a.tr("Unpin","إلغاء التثبيت")):IconRegistry.label("Pin",a.tr("Pin","تثبيت")),IconRegistry.label("FilePenLine",a.tr("Rename","إعادة تسمية")),IconRegistry.label("FolderInput",a.tr("Move to folder","نقل إلى مجلد")),IconRegistry.label("CopyPlus",a.tr("Duplicate","تكرار")),n.favorite?IconRegistry.label("StarOff",a.tr("Remove favorite","إزالة من المفضلة")):IconRegistry.label("Star",a.tr("Add favorite","إضافة إلى المفضلة")),IconRegistry.label("Share2",a.tr("Share PDF","مشاركة PDF")),IconRegistry.label("FileUp",a.tr("Export PDF","تصدير PDF")),IconRegistry.label("FileArchive",a.tr("Export editable archive","تصدير أرشيف قابل للتحرير")),IconRegistry.label("SplitTwo",a.tr("Open in Split View","فتح في عرض مقسّم")),IconRegistry.label("SquareCheck",a.tr("Select document","تحديد المستند")),IconRegistry.label("Trash2",a.tr("Move to Trash","نقل إلى المحذوفات"))};if(n.pdf.isEmpty()){options=Arrays.copyOf(options,13);options[12]=IconRegistry.label("BookImage",a.tr("Notebook cover","غلاف الدفتر"));}int lock=options.length;options=Arrays.copyOf(options,lock+1);options[lock]=IconRegistry.label("Lock",a.tr("Lock document","قفل المستند"));FluidMenus.show(a,anchor,n.title,options,i->{
            if(i==lock){a.noteLock.toggle(n);return;}switch(i){case 0:a.open(n);break;case 1:a.prefs.edit().putBoolean("pin."+n.id,!pinned).apply();a.fillLibrary();break;
            case 2:EditText name=HigControls.field(a,a.design);name.setText(n.title);name.setSingleLine(true);a.dialog().setTitle(IconRegistry.label("FilePenLine",a.tr("Rename document","إعادة تسمية المستند"))).setView(name).setPositiveButton(IconRegistry.label("Save",a.tr("Save","حفظ")),(d,k)->{String s=name.getText().toString().trim();if(!s.isEmpty())mutate(a,n.id,b->b.title=s);}).setNegativeButton(IconRegistry.label("X",a.tr("Cancel","إلغاء")),null).show();break;
            case 3:FolderNavigation.choose(a,d->FolderNavigation.move(a,Collections.singleton(n.id),Collections.emptySet(),d));break;
            case 4:a.duplicate(n);break;case 5:mutate(a,n.id,b->b.favorite=!b.favorite);break;
            case 6:a.loadDocument(n.id,b->export(a,b,null,false,true));break;
            case 7:case 8:a.pendingLibraryExport=n.id;Intent pick=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType(i==7?"application/pdf":"application/zip").putExtra(Intent.EXTRA_TITLE,n.title+(i==7?".pdf":".inkora"));a.startActivityForResult(pick,i==7?35:36);break;
            case 9:SplitPicker.show(a,n);break;
            case 10:if(!a.section.equals("folders"))a.selectSection("folders");
                if(a.foldersWorkspace!=null&&(!a.projectId.equals(n.project)||!a.folderPath.equals(n.folder)))a.foldersWorkspace.reveal(n);
                a.folderSelection.active=true;FolderNavigation.toggleDocument(a,n);break;
            case 11:mutate(a,n.id,b->b.trashed=true);break;case 12:CoverStudio.options(a,n);break;}
        });
    }
    interface Change{void apply(Notebook n);}
    static void mutate(MainActivity a,String id,Change change){FolderNavigation.run(a,()->{Notebook n=TrashOperations.load(a,id);if(n.trashed)throw new IOException("Document is in Trash");change.apply(n);n.save(a.directory);},()->{});}
    static void shareSelected(MainActivity a,Set<String> ids){
        if(ids.size()==1){a.loadDocument(ids.iterator().next(),n->export(a,n,null,false,true));return;}
        Dialog busy=a.dialog().setTitle(a.tr("Preparing documents…","إعداد المستندات…")).setView(HigControls.progress(a)).show();
        a.autosave.afterWrites(()->{
            ArrayList<Uri> results=new ArrayList<>();
            try{
                File dir=new File(a.getCacheDir(),"shared-export");
                if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create export directory");
                for(String id:ids){
                    if(a.noteLock.locked(id))continue;
                    Notebook n=TrashOperations.load(a,id);
                    if(n.trashed)continue;
                    File file=new File(dir,UUID.randomUUID()+".pdf");
                    try(OutputStream out=new FileOutputStream(file)){
                        InkView renderer=new InkView(a,n,()->{});PdfExport.write(out,a.directory,n,renderer,false,false);
                    }
                    results.add(Uri.parse("content://com.inkora.app.shared/"+file.getName()));
                }
                a.runOnUiThread(()->{
                    busy.dismiss();if(a.isDestroyed()||results.isEmpty())return;
                    Intent send=new Intent(Intent.ACTION_SEND_MULTIPLE).setType("application/pdf")
                        .putParcelableArrayListExtra(Intent.EXTRA_STREAM,results).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    ClipData uris=ClipData.newRawUri("INKORA",results.get(0));
                    for(int i=1;i<results.size();i++)uris.addItem(new ClipData.Item(results.get(i)));
                    send.setClipData(uris);a.startActivity(Intent.createChooser(send,a.tr("Share documents","مشاركة المستندات")));
                });
            }catch(Exception|OutOfMemoryError error){a.runOnUiThread(()->{busy.dismiss();a.error(new IOException("Share failed",error));});}
        });
    }
    static void export(MainActivity a,Notebook n,Uri uri,boolean archive,boolean share){
        if(a.noteLock.locked(n.id)){Toast.makeText(a,a.tr("Remove the note lock before exporting","أزل قفل المستند قبل التصدير"),Toast.LENGTH_SHORT).show();return;}
        final InkView renderer=new InkView(a,n,()->{});renderer.dark=a.design.dark;renderer.amoled=a.prefs.getInt("mode",0)==3;
        Dialog busy=a.dialog().setTitle(a.tr("Preparing document…","إعداد المستند…")).setView(HigControls.progress(a)).show();busy.setCancelable(false);
        a.autosave.afterWrites(()->{Exception failure=null;File shared=null;try{
            if(share){File dir=new File(a.getCacheDir(),"shared-export");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create export directory");File[] old=dir.listFiles();if(old!=null)for(File f:old)if(f.lastModified()<System.currentTimeMillis()-24L*60*60*1000)f.delete();shared=new File(dir,UUID.randomUUID()+".pdf");try(OutputStream out=new FileOutputStream(shared)){PdfExport.write(out,a.directory,n,renderer,false,false);}}
            else if(archive)a.exportArchive(uri,n);else try(OutputStream out=a.getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException("No output stream");PdfExport.write(out,a.directory,n,renderer,false,false);}
        }catch(Exception|OutOfMemoryError e){failure=new IOException("Export failed",e);if(shared!=null)shared.delete();}Exception result=failure;File file=shared;a.runOnUiThread(()->{if(a.isDestroyed())return;busy.dismiss();if(result!=null){a.error(result);return;}if(share&&file!=null){Uri u=Uri.parse("content://com.inkora.app.shared/"+file.getName());Intent send=new Intent(Intent.ACTION_SEND).setType("application/pdf").putExtra(Intent.EXTRA_STREAM,u).putExtra(Intent.EXTRA_SUBJECT,n.title);send.setClipData(ClipData.newRawUri(n.title,u));send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.startActivity(Intent.createChooser(send,IconRegistry.label("Share2",a.tr("Share document","مشاركة المستند"))));}else Toast.makeText(a,a.tr("Exported","تم التصدير"),Toast.LENGTH_SHORT).show();});});
    }
}
