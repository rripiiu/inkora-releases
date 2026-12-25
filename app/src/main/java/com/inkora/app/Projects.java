package com.inkora.app;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.*;

/** Persistent project metadata; notebook manifests reference stable project IDs. */
final class Projects extends SQLiteOpenHelper {
    static final class Project {String id,name,description; int color; boolean trashed,favorite;}
    private final Map<String,Project> cachedProjects=new HashMap<>();
    private final Map<String,TreeSet<String>> cachedFolders=new HashMap<>();
    private boolean ready;
    private static Project copy(Project p){Project v=new Project();v.id=p.id;v.name=p.name;v.description=p.description;v.color=p.color;v.trashed=p.trashed;v.favorite=p.favorite;return v;}
    /** Warm on the ordered storage worker; library reads never open SQLite. */
    synchronized void warm(){if(ready)return;cachedProjects.clear();cachedFolders.clear();SQLiteDatabase db=getReadableDatabase();
        try(Cursor c=db.query("projects",null,null,null,null,null,null)){while(c.moveToNext()){Project p=new Project();p.id=c.getString(0);p.name=c.getString(1);p.description=c.getString(2);p.color=c.getInt(3);p.trashed=c.getInt(4)!=0;p.favorite=c.getInt(5)!=0;cachedProjects.put(p.id,p);}}
        try(Cursor c=db.query("folders",new String[]{"project_id","path"},null,null,null,null,null)){while(c.moveToNext())cachedFolders.computeIfAbsent(c.getString(0),k->new TreeSet<>()).add(c.getString(1));}ready=true;}
    Projects(Context c){super(c,"projects.db",null,1);}
    public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE projects (id TEXT PRIMARY KEY, name TEXT NOT NULL, description TEXT NOT NULL DEFAULT '', color INTEGER NOT NULL, trashed INTEGER NOT NULL DEFAULT 0, favorite INTEGER NOT NULL DEFAULT 0)");db.execSQL("CREATE TABLE folders(project_id TEXT NOT NULL, path TEXT NOT NULL, PRIMARY KEY(project_id,path), FOREIGN KEY(project_id) REFERENCES projects(id))");}
    public void onUpgrade(SQLiteDatabase db,int old,int next){throw new IllegalStateException("Unsupported project migration");}
    synchronized ArrayList<Project> list(boolean trash){ArrayList<Project> out=new ArrayList<>();for(Project p:cachedProjects.values())if(p.trashed==trash)out.add(copy(p));out.sort(Comparator.comparing((Project p)->!p.favorite).thenComparing(p->p.name.toLowerCase(Locale.ROOT)));return out;}
    synchronized Project get(String id){Project p=cachedProjects.get(id);return p==null?null:copy(p);}
    synchronized ArrayList<String> folders(String id){TreeSet<String> values=cachedFolders.get(id);return values==null?new ArrayList<>():new ArrayList<>(values);}
    synchronized void addFolder(String project,String path){warm();ContentValues v=new ContentValues();v.put("project_id",project);v.put("path",path);getWritableDatabase().insertWithOnConflict("folders",null,v,SQLiteDatabase.CONFLICT_IGNORE);cachedFolders.computeIfAbsent(project,k->new TreeSet<>()).add(path);}
    synchronized void removeFolderPath(String project,String path){warm();getWritableDatabase().delete("folders","project_id=? AND path=?",new String[]{project,path});TreeSet<String> values=cachedFolders.get(project);if(values!=null)values.remove(path);}
    synchronized void deleteSubtree(String project,String path){
        if(project.isEmpty()&&path.isEmpty())throw new IllegalArgumentException("Cannot delete root");
        warm();SQLiteDatabase db=getWritableDatabase();ArrayList<String> targets=new ArrayList<>();
        for(String p:folders(project))if(com.inkora.ink.FolderPaths.contains(path,p))targets.add(p);
        db.beginTransaction();try{for(String p:targets)db.delete("folders","project_id=? AND path=?",new String[]{project,p});if(path.isEmpty())db.delete("projects","id=?",new String[]{project});db.setTransactionSuccessful();}finally{db.endTransaction();}
        TreeSet<String> values=cachedFolders.get(project);if(values!=null)values.removeAll(targets);if(path.isEmpty()){cachedFolders.remove(project);cachedProjects.remove(project);}
    }
    synchronized void put(Project p){warm();ContentValues v=new ContentValues();v.put("id",p.id);v.put("name",p.name);v.put("description",p.description);v.put("color",p.color);v.put("trashed",p.trashed?1:0);v.put("favorite",p.favorite?1:0);getWritableDatabase().insertWithOnConflict("projects",null,v,SQLiteDatabase.CONFLICT_REPLACE);cachedProjects.put(p.id,copy(p));}
}
