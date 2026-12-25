package com.inkora.app;

import java.io.File;
import java.util.*;

/** Background metadata catalog: unchanged documents never re-decode the page store. */
final class CatalogIndex {
    static final class Entry {final long modified,length;final Notebook summary;Entry(File f,Notebook n){modified=f.lastModified();length=f.length();summary=n;n.modifiedAt=modified;n.fileSize=length+(n.pdf.isEmpty()?0:new File(f.getParentFile(),n.pdf).length())+(n.presentation()?new File(f.getParentFile(),n.pptx).length():0);}}
    private final HashMap<String,Entry> cache=new HashMap<>();
    synchronized ArrayList<Notebook> scan(File dir){ArrayList<Notebook> found=new ArrayList<>();File[] files=dir.listFiles((d,n)->n.endsWith(".pages.sqlite")||(n.endsWith(".json")&&!new File(d,n.replace(".json",".pages.sqlite")).exists()));if(files==null)return found;Arrays.sort(files,Comparator.comparingLong(File::lastModified).reversed());HashSet<String> current=new HashSet<>();for(File f:files){String k=f.getAbsolutePath();current.add(k);try{Entry e=cache.get(k);if(e==null||e.modified!=f.lastModified()||e.length!=f.length()){e=new Entry(f,Notebook.loadSummary(f));cache.put(k,e);}found.add(e.summary);}catch(Exception e){cache.remove(k);android.util.Log.w("INKORA","Notebook metadata",e);}}cache.keySet().retainAll(current);return found;}
}
