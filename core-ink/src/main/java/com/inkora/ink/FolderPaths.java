package com.inkora.ink;
import java.util.*;
/** Path operations use segment boundaries, never arbitrary substring matching. */
public final class FolderPaths {
    private FolderPaths(){}
    public static boolean contains(String root,String path){return root.isEmpty()||path.equals(root)||path.startsWith(root+"/");}
    public static String name(String path){int i=path.lastIndexOf('/');return path.substring(i+1);}
    public static String parent(String path){int i=path.lastIndexOf('/');return i<0?"":path.substring(0,i);}
    public static String join(String parent,String child){return parent.isEmpty()?child:parent+"/"+child;}
    public static String relocate(String old,String next,String path){if(!contains(old,path))throw new IllegalArgumentException("Outside folder");return path.equals(old)?next:join(next,old.isEmpty()?path:path.substring(old.length()+1));}
    public static Set<String> ancestors(Collection<String> paths){Set<String> out=new TreeSet<>();for(String p:paths)while(!p.isEmpty()&&out.add(p))p=parent(p);return out;}
    public static boolean validName(String s){return s!=null&&!s.trim().isEmpty()&&!s.contains("/")&&!s.equals(".")&&!s.equals("..");}
}
