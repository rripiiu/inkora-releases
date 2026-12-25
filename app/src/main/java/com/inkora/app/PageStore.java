package com.inkora.app;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import org.json.*;
import java.io.*;
import java.util.*;

/** Transactional per-document page store. Legacy JSON is retained as migration evidence. */
final class PageStore {
    static final class PageIndex {final long[] ids;java.lang.ref.WeakReference<ArrayList<Notebook.Stroke>> snapshot;PageIndex(long[] ids,ArrayList<Notebook.Stroke> page){this.ids=ids;snapshot=new java.lang.ref.WeakReference<>(page);}}
    private static final LinkedHashMap<String,ArrayList<PageIndex>> recent=new LinkedHashMap<>(4,.75f,true);
    static boolean changed(ArrayList<PageIndex> old,ArrayList<ArrayList<Notebook.Stroke>> pages,int index){if(old==null||index>=old.size())return true;PageIndex a=old.get(index);ArrayList<Notebook.Stroke> b=pages.get(index);if(a.snapshot.get()==b)return false;if(a.ids.length!=b.size())return true;for(int i=0;i<b.size();i++)if(a.ids[i]!=b.get(i).runtimeId)return true;return false;}
    static File file(File dir,String id){if(!id.matches("[A-Za-z0-9_-]{1,100}"))throw new IllegalArgumentException("Invalid notebook identity");return new File(dir,id+".pages.sqlite");}
    static synchronized void forget(File dir,String id){recent.remove(file(dir,id).getAbsolutePath());}
    static synchronized void save(File dir,Notebook n)throws Exception{
        File f=file(dir,n.id);String key=f.getAbsolutePath();ArrayList<PageIndex> old=f.exists()?recent.get(key):null;
        try(SQLiteDatabase db=SQLiteDatabase.openOrCreateDatabase(f,null)){
            db.execSQL("CREATE TABLE IF NOT EXISTS metadata (id INTEGER PRIMARY KEY CHECK(id=1), json TEXT NOT NULL)");
            db.execSQL("CREATE TABLE IF NOT EXISTS pages (idx INTEGER PRIMARY KEY, json TEXT NOT NULL)");
            db.beginTransaction();try{
                ContentValues meta=new ContentValues();meta.put("id",1);meta.put("json",n.metadata().toString());if(db.replaceOrThrow("metadata",null,meta)<0)throw new IOException("Metadata write failed");
                for(int i=0;i<n.pages.size();i++){if(!changed(old,n.pages,i))continue;ContentValues page=new ContentValues();page.put("idx",i);page.put("json",Notebook.pageJson(n.pages.get(i)).toString());db.replaceOrThrow("pages",null,page);}
                db.delete("pages","idx>=?",new String[]{Integer.toString(n.pages.size())});db.setTransactionSuccessful();
            }finally{db.endTransaction();}
        }catch(Exception e){recent.remove(key);throw e;}
        long total=0;for(ArrayList<Notebook.Stroke> page:n.pages)total+=page.size();if(total<=125000){ArrayList<PageIndex> saved=new ArrayList<>();for(int j=0;j<n.pages.size();j++){ArrayList<Notebook.Stroke> page=n.pages.get(j);if(!changed(old,n.pages,j)){PageIndex index=old.get(j);if(index.snapshot.get()!=page)index.snapshot=new java.lang.ref.WeakReference<>(n.frozenSnapshot?page:null);saved.add(index);}else{long[] ids=new long[page.size()];for(int i=0;i<ids.length;i++)ids[i]=page.get(i).runtimeId;saved.add(new PageIndex(ids,n.frozenSnapshot?page:null));}}recent.put(key,saved);while(recent.size()>2)recent.remove(recent.keySet().iterator().next());}else recent.remove(key);
    }
    static synchronized JSONObject read(File file)throws Exception{return read(file,false);}
    static synchronized JSONObject read(File file,boolean summary)throws Exception{return read(file,summary,false);}
    static synchronized JSONObject readFirst(File file)throws Exception{return read(file,false,true);}
    private static JSONObject metadata(SQLiteDatabase db)throws Exception{
        int metaLength;try(Cursor c=db.rawQuery("SELECT length(json) FROM metadata WHERE id=1",null)){if(!c.moveToFirst())return null;metaLength=c.getInt(0);}StringBuilder meta=new StringBuilder(metaLength);for(int at=1;at<=metaLength;at+=120000){try(Cursor c=db.rawQuery("SELECT substr(json,?,120000) FROM metadata WHERE id=1",new String[]{Integer.toString(at)})){if(!c.moveToFirst())throw new IOException("Missing metadata chunk");meta.append(c.getString(0));}}return new JSONObject(meta.toString());
    }
    /** The browser requests only the selected page's vector row. */
    static synchronized JSONObject preview(File file,int page)throws Exception{
        try(SQLiteDatabase db=SQLiteDatabase.openDatabase(file.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY)){
            int size;
            String[] index={Integer.toString(page)};
            try(Cursor cursor=db.rawQuery("SELECT length(json) FROM pages WHERE idx=?",index)){
                if(!cursor.moveToFirst())throw new IOException("Missing preview page");
                size=cursor.getInt(0);
            }
            StringBuilder data=new StringBuilder(size);
            for(int at=1;at<=size;at+=120000){
                try(Cursor cursor=db.rawQuery("SELECT substr(json,?,120000) FROM pages WHERE idx=?",
                        new String[]{Integer.toString(at),index[0]})){
                    if(!cursor.moveToFirst())throw new IOException("Missing preview data");
                    data.append(cursor.getString(0));
                }
            }
            JSONObject meta=metadata(db), result=new JSONObject();
            result.put("ink",new JSONArray(data.toString()));
            for(String field:new String[]{"imageObjects","textObjects"}){
                JSONObject entries=meta.optJSONObject(field);
                if(entries!=null&&entries.has(index[0]))result.put(field,entries.getJSONArray(index[0]));
            }
            return result;
        }
    }
    private static JSONObject read(File file,boolean summary,boolean first)throws Exception{
        try(SQLiteDatabase db=SQLiteDatabase.openDatabase(file.getAbsolutePath(),null,SQLiteDatabase.OPEN_READWRITE)){
            try(Cursor exists=db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='metadata'",null)){if(!exists.moveToFirst())return null;}
            JSONObject j=metadata(db);if(first)for(String field:new String[]{"imageObjects","textObjects"}){JSONObject all=j.optJSONObject(field);if(all!=null){JSONObject one=new JSONObject();if(all.has("0"))one.put("0",all.get("0"));j.put(field,one);}}
            JSONArray pages=new JSONArray();if(summary){j.remove("imageObjects");try(Cursor c=db.rawQuery("SELECT count(*) FROM pages",null)){if(c.moveToFirst())for(int i=0;i<c.getInt(0);i++)pages.put(new JSONArray());}if(pages.length()==0)throw new IOException("Empty page store");return j.put("pages",pages);}try(Cursor c=db.rawQuery(first?"SELECT idx,length(json) FROM pages WHERE idx=0":"SELECT idx,length(json) FROM pages ORDER BY idx",null)){while(c.moveToNext()){int idx=c.getInt(0),length=c.getInt(1);if(idx!=pages.length())throw new IOException("Missing page row");StringBuilder data=new StringBuilder(length);for(int at=1;at<=length;at+=120000){try(Cursor chunk=db.rawQuery("SELECT substr(json,?,120000) FROM pages WHERE idx=?",new String[]{Integer.toString(at),Integer.toString(idx)})){if(!chunk.moveToFirst())throw new IOException("Missing page chunk");data.append(chunk.getString(0));}}pages.put(new JSONArray(data.toString()));}}
            if(pages.length()==0)throw new IOException("Empty page store");return j.put("pages",pages);
        }
    }
}
