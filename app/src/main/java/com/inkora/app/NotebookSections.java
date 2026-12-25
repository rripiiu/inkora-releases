package com.inkora.app;

import java.util.*;
import org.json.*;

/** Optional section metadata. Page bodies and links continue to use the existing page IDs. */
final class NotebookSections {
    static final String DEFAULT="default";
    final LinkedHashMap<String,String> names=new LinkedHashMap<>();
    final Map<String,String> membership=new HashMap<>();

    NotebookSections(){names.put(DEFAULT,"");}
    String section(String page){
        String id=membership.get(page);
        return names.containsKey(id)?id:DEFAULT;
    }
    void copyFrom(NotebookSections source){
        names.clear();names.putAll(source.names);
        membership.clear();membership.putAll(source.membership);
    }
    void write(JSONObject document,Set<String> pages)throws JSONException{
        if(names.size()==1)return;
        JSONArray entries=new JSONArray();
        for(Map.Entry<String,String> entry:names.entrySet())
            entries.put(new JSONObject().put("id",entry.getKey()).put("name",entry.getValue()));
        JSONObject related=new JSONObject();
        for(String page:pages){
            String id=section(page);
            if(!id.equals(DEFAULT))related.put(page,id);
        }
        document.put("sections",entries).put("pageSections",related);
    }
    void read(JSONObject document,Set<String> pages){
        JSONArray entries=document.optJSONArray("sections");
        if(entries!=null){
            names.clear();
            for(int i=0;i<entries.length();i++){
                JSONObject entry=entries.optJSONObject(i);
                if(entry==null)continue;
                String id=entry.optString("id"),name=entry.optString("name");
                if(id.matches("[A-Za-z0-9_-]{1,100}")&&(id.equals(DEFAULT)||!name.trim().isEmpty()))
                    names.putIfAbsent(id,name);
            }
            names.putIfAbsent(DEFAULT,"");
        }
        JSONObject related=document.optJSONObject("pageSections");
        if(related!=null)for(String page:pages){
            String id=related.optString(page);
            if(names.containsKey(id)&&!id.equals(DEFAULT))membership.put(page,id);
        }
    }
    boolean reorder(String from,String target,boolean before){
        ArrayList<String> ids=new ArrayList<>(names.keySet());
        if(!FolderDragOrder.reorder(ids,from,target,before))return false;
        Map<String,String> old=new HashMap<>(names);
        names.clear();for(String id:ids)names.put(id,old.get(id));
        return true;
    }
    boolean movePage(Notebook book,String page,String targetSection,String anchor,boolean before){
        int from=book.pageIndex(page);
        if(from<0||!names.containsKey(targetSection)||page.equals(anchor))return false;
        if(anchor!=null&&!section(anchor).equals(targetSection))return false;
        ArrayList<String> order=pageOrder(book);
        String prior=section(page);
        order.remove(page);
        int index=anchor==null?endOf(order,targetSection):order.indexOf(anchor)+(before?0:1);
        if(index<0||index>order.size()||anchor!=null&&!order.contains(anchor))return false;
        order.add(index,page);
        if(prior.equals(targetSection)&&from==index)return false;
        if(targetSection.equals(DEFAULT))membership.remove(page);else membership.put(page,targetSection);
        PageArrangement.reorder(book,order);
        return true;
    }
    private int endOf(List<String> order,String target){
        Set<String> earlier=new HashSet<>();
        for(String id:names.keySet()){if(id.equals(target))break;earlier.add(id);}
        int tail=0,previous=0;
        for(int i=0;i<order.size();i++){
            String id=section(order.get(i));
            if(id.equals(target))tail=i+1;
            else if(earlier.contains(id))previous=i+1;
        }
        return tail==0?previous:tail;
    }
    static ArrayList<String> pageOrder(Notebook book){
        ArrayList<String> ids=new ArrayList<>();
        for(int i=0;i<book.pages.size();i++)ids.add(book.pageId(i));
        return ids;
    }
}
