package com.inkora.app;

import android.view.*;
import android.widget.*;
import com.inkora.ink.FolderPaths;
import java.util.*;
import org.json.JSONArray;

/** Device-local ordering over the existing folder and notebook identities. */
final class LibraryArrangement {
    static String key(String kind,String project,String folder){return "order."+kind+"."+project+":"+folder;}
    static ArrayList<String> load(MainActivity a,String key){
        ArrayList<String> order=new ArrayList<>();
        try{JSONArray saved=new JSONArray(a.prefs.getString(key,"[]"));
            for(int i=0;i<saved.length();i++)order.add(saved.getString(i));
        }catch(org.json.JSONException ignored){}
        return order;
    }
    static <T> void sort(List<T> values, List<String> order, java.util.function.Function<T,String> identifier){
        Map<String,Integer> rank=new HashMap<>();
        for(int i=0;i<order.size();i++)rank.put(order.get(i),i);
        values.sort(Comparator.comparingInt(value->rank.getOrDefault(identifier.apply(value),Integer.MAX_VALUE)));
    }
    static void relocate(MainActivity a, android.content.SharedPreferences.Editor edit,
                         FolderNavigation.Destination source, FolderNavigation.Destination destination,
                         List<String> paths) {
        for (String path : paths) {
            String next = FolderPaths.relocate(source.path, destination.path, path);
            String manual = key("manual", source.project, path);
            if (a.prefs.contains(manual)) {
                edit.putBoolean(key("manual", destination.project, next), a.prefs.getBoolean(manual, false))
                    .remove(manual);
            }
            String docs = key("docs", source.project, path);
            if (a.prefs.contains(docs)) {
                edit.putString(key("docs", destination.project, next), a.prefs.getString(docs, "[]"))
                    .remove(docs);
            }
            String folders = key("folders", source.project, path);
            if (a.prefs.contains(folders)) {
                List<String> children = new ArrayList<>();
                String prefix = source.project + ":";
                for (String id : load(a, folders)) {
                    String child = id.startsWith(prefix) ? id.substring(prefix.length()) : id;
                    if (!child.isEmpty() && FolderPaths.parent(child).equals(path)) {
                        children.add(destination.project + ":"
                            + FolderPaths.relocate(source.path, destination.path, child));
                    }
                }
                edit.putString(key("folders", destination.project, next), new JSONArray(children).toString())
                    .remove(folders);
            }
        }
        if (source.project.equals(destination.project)
            && FolderPaths.parent(source.path).equals(FolderPaths.parent(destination.path))) {
            String siblings = key("folders", source.project, FolderPaths.parent(source.path));
            if (a.prefs.contains(siblings)) {
                ArrayList<String> order = load(a, siblings);
                order.replaceAll(id -> id.equals(source.path) || id.equals(source.project + ":" + source.path)
                    ? destination.project + ":" + destination.path : id);
                edit.putString(siblings, new JSONArray(order).toString());
            }
        }
    }
    static final class Grip {
        final String scope,id;
        Grip(String scope,String id){this.scope=scope;this.id=id;}
    }
    static void grip(MainActivity a,View handle,String scope,String id){
        handle.setTooltipText(a.tr("Hold to reorder","اضغط مطولاً لإعادة الترتيب"));
        handle.setOnLongClickListener(v->v.startDragAndDrop(null,new View.DragShadowBuilder(v),new Grip(scope,id),0));
    }
    static void target(View row,String scope,java.util.function.Consumer<String> onDrop){
        row.setOnDragListener((view,event)->{
            if(!(event.getLocalState() instanceof Grip))return false;
            Grip grip=(Grip)event.getLocalState();
            if(!scope.equals(grip.scope))return false;
            switch(event.getAction()){
                case DragEvent.ACTION_DRAG_ENTERED:view.setAlpha(.65f);break;
                case DragEvent.ACTION_DRAG_EXITED:
                case DragEvent.ACTION_DRAG_ENDED:view.setAlpha(1);break;
                case DragEvent.ACTION_DROP:view.setAlpha(1);onDrop.accept(grip.id);break;
            }
            return true;
        });
    }
    static boolean manual(MainActivity a){return a.section.equals("folders")&&a.query.isEmpty()&&
        a.prefs.getBoolean(key("manual",a.projectId,a.folderPath),false);}

}
