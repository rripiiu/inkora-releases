package com.inkora.app;

import com.inkora.ink.FolderPaths;
import java.io.*;
import java.util.*;
import android.widget.Toast;

/** A confirmed folder deletion is scoped to one namespace and path subtree. */
final class FolderDeletion {
    static boolean matches(FolderNavigation.Destination d,Notebook n){
        return !(d.project.isEmpty()&&d.path.isEmpty())&&d.project.equals(n.project)&&FolderPaths.contains(d.path,n.folder);
    }
    static void confirm(MainActivity a,FolderNavigation.Destination d,boolean requireTrash){
        if(d.project.isEmpty()&&d.path.isEmpty())return;
        if(!a.libraryReady||a.loadingLibrary){Toast.makeText(a,a.tr("Wait for the library to finish loading","انتظر اكتمال تحميل المكتبة"),Toast.LENGTH_SHORT).show();return;}
        Set<String> confirmed=new LinkedHashSet<>();
        for(Notebook n:a.libraryCache)if(matches(d,n))confirmed.add(n.id);
        String name=FolderNavigation.label(a,d.project,d.path);
        a.dialog().setTitle(IconRegistry.label("TrashPermanent",a.tr("Delete folder permanently?","حذف المجلد نهائياً؟")))
            .setMessage(a.tr("Folder: ","المجلد: ")+name+"\n"+a.tr("All subfolders and their ","سيُحذف كل مجلد فرعي و")+confirmed.size()+a.tr(" document(s), including deleted items, will be permanently removed from INKORA. This cannot be undone. Original imported files outside INKORA are not touched."," مستند من إنكورا نهائياً، بما فيها العناصر المحذوفة. لا يمكن التراجع عن ذلك. لن تُحذف الملفات الأصلية خارج إنكورا."))
            .setPositiveButton(IconRegistry.label("TrashPermanent",a.tr("Delete permanently","حذف نهائياً")),(dialog,k)->perform(a,d,confirmed,requireTrash))
            .setNegativeButton(IconRegistry.label("X",a.tr("Cancel","إلغاء")),null).show();
    }
    private static void perform(MainActivity a,FolderNavigation.Destination d,Set<String> confirmed,boolean requireTrash){
        FolderNavigation.run(a,()->{
            Projects.Project project=a.projects.get(d.project);
            if(!d.project.isEmpty()&&(project==null||requireTrash&&!project.trashed))throw new IOException("Folder state changed");
            // A strict manifest scan prevents deletion if a document cannot be classified.
            File[] files=a.directory.listFiles((dir,n)->n.endsWith(".pages.sqlite")||(n.endsWith(".json")&&!new File(dir,n.substring(0,n.length()-5)+".pages.sqlite").exists()));
            if(files==null)throw new IOException("Cannot read library");
            ArrayList<Notebook> all=new ArrayList<>();
            for(File f:files){Notebook n=Notebook.loadSummary(f);if(!n.id.matches("[A-Za-z0-9_-]{1,100}")||!(f.getName().equals(n.id+".json")||f.getName().equals(n.id+".pages.sqlite")))throw new IOException("Invalid document identity");all.add(n);}
            Set<String> actual=new LinkedHashSet<>();ArrayList<Notebook> targets=new ArrayList<>();
            for(Notebook n:all)if(matches(d,n)){actual.add(n.id);targets.add(n);}
            if(!actual.equals(confirmed))throw new IOException("Folder contents changed; confirm deletion again");
            Set<String> paths=FolderNavigation.paths(a,d.project,all);
            if(!d.path.isEmpty()&&!paths.contains(d.path))throw new IOException("Folder no longer exists");
            Set<String> removedPaths=new LinkedHashSet<>();for(String p:paths)if(FolderPaths.contains(d.path,p))removedPaths.add(p);removedPaths.add(d.path);
            // Validate every path before starting any file removal.
            String[] suffixes={".json.bak",".json.new",".json",".pages.sqlite-wal",".pages.sqlite-shm",".pages.sqlite-journal",".pages.sqlite"};
            Set<String> pdfs=new LinkedHashSet<>();
            for(Notebook n:targets){for(String suffix:suffixes)validate(a.directory,n.id+suffix);if(n.pdf.equals(n.id+".pdf")){boolean shared=false;for(Notebook other:all)if(!actual.contains(other.id)&&other.pdf.equals(n.pdf)){shared=true;break;}if(!shared){validate(a.directory,n.pdf);pdfs.add(n.pdf);}}}
            for(Notebook n:targets){PageStore.forget(a.directory,n.id);for(String suffix:suffixes)TrashOperations.remove(a.directory,n.id+suffix);}
            for(String pdf:pdfs)TrashOperations.remove(a.directory,pdf);
            a.projects.deleteSubtree(d.project,d.path);
            android.content.SharedPreferences.Editor edit=a.prefs.edit();
            for(String p:removedPaths)edit.remove(FolderNavigation.colorKey(d.project,p)).remove(FolderNavigation.iconKey(d.project,p));
            if(d.path.isEmpty())edit.remove(FolderNavigation.absorbed(d.project));
            for(String id:actual)edit.remove("pin."+id).remove("tab.title."+id).remove("tab.pdf."+id).remove("opened."+id);
            edit.apply();
        },()->{
            ArrayList<String> tabs=a.openTabIds();tabs.removeAll(confirmed);a.prefs.edit().putString("document.tabs",String.join(",",tabs)).apply();a.trashSelection.removeAll(confirmed);a.thumbnails.trim();
            if(a.projectId.equals(d.project)&&FolderPaths.contains(d.path,a.folderPath)){a.folderPath=FolderPaths.parent(d.path);if(d.path.isEmpty())a.projectId="";}
            a.destinations.clear();
            Toast.makeText(a,a.tr("Folder permanently deleted","تم حذف المجلد نهائياً"),Toast.LENGTH_SHORT).show();
        });
    }
    private static void validate(File dir,String name)throws IOException{
        File f=new File(dir,name).getCanonicalFile();if(!dir.getCanonicalFile().equals(f.getParentFile())||!name.equals(f.getName()))throw new IOException("Invalid local path");
    }
}
