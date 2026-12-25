package com.inkora.app;

import android.widget.Toast;
import java.util.*;
import com.inkora.ink.Viewport;

/** Native page actions shared by the thumbnail overlay and the editor options. */
final class PageArrangement {
    static boolean allowed(MainActivity a){
        return a.book!=null&&a.ink!=null&&a.book.pdf.isEmpty()&&!a.book.infinite&&
            !a.ink.viewport.isLocked(Viewport.PAGE)&&
            (a.workspace==null||!a.workspace.split()||a.workspace.other().book!=a.book);
    }
    static void actions(MainActivity a,int page,Runnable done){
        if(!allowed(a))return;
        Notebook book=a.book;
        ArrayList<String> names=new ArrayList<>();
        ArrayList<Runnable> actions=new ArrayList<>();
        if(page>0){names.add(a.tr("Move up","نقل للأعلى"));actions.add(()->move(a,page,page-1,done));}
        if(page+1<book.pages.size()){names.add(a.tr("Move down","نقل للأسفل"));actions.add(()->move(a,page,page+1,done));}
        names.add(a.tr("Duplicate","تكرار"));actions.add(()->{
            if(a.book!=book||!allowed(a))return;
            a.ink.rollback();int template=book.templateFor(page);
            book.pages.add(page+1,new ArrayList<>(book.pages.get(page)));
            book.pageTemplates.put(book.pageId(page+1),template);
            a.remapPageAppearance(page,page+1,0);a.navigate(page+1);done.run();
        });
        if(book.pages.size()>1){
            names.add(a.tr("Delete","حذف"));actions.add(()->a.dialog().setTitle(a.tr("Delete this page?","حذف هذه الصفحة؟"))
                .setNegativeButton(a.tr("Cancel","إلغاء"),null).setPositiveButton(a.tr("Delete","حذف"),(d,w)->{
                    if(a.book!=book||!allowed(a)||book.pages.size()<2)return;
                    a.ink.rollback();book.pages.remove(page);a.remapPageAppearance(page,page,2);
                    a.navigate(Math.min(page,book.pages.size()-1));done.run();
                }).show());
        }
        a.menu(a.tr("Edit page","تحرير الصفحة")+" "+(page+1),names.toArray(new String[0]),i->actions.get(i).run());
    }
    static void move(MainActivity a,int from,int to,Runnable done){
        if(!allowed(a)||from<0||to<0||from>=a.book.pages.size()||to>=a.book.pages.size()||from==to)return;
        a.ink.rollback();move(a.book,from,to);
        a.navigate(to);done.run();
    }
    static void move(Notebook book,int from,int to){
        book.pages.add(to,book.pages.remove(from));
        shift(book.texts,from,to);shift(book.images,from,to);shift(book.pagePaper,from,to);
    }
    static void reorder(Notebook book,List<String> order){
        List<String> original=NotebookSections.pageOrder(book);
        if(original.equals(order))return;
        Map<String,Integer> index=new HashMap<>();
        for(int i=0;i<original.size();i++)index.put(original.get(i),i);
        ArrayList<ArrayList<Notebook.Stroke>> pages=new ArrayList<>(book.pages);
        if(order.size()!=pages.size()||!index.keySet().equals(new HashSet<>(order)))
            throw new IllegalArgumentException("Invalid page order");
        int selected=order.indexOf(original.get(book.viewport.state().page()));
        int[] oldIndex=new int[pages.size()];
        for(int i=0;i<order.size();i++){
            oldIndex[i]=index.get(order.get(i));
            book.pages.set(i,pages.get(oldIndex[i]));
        }
        remap(book.texts,oldIndex);remap(book.images,oldIndex);remap(book.pagePaper,oldIndex);
        book.viewport.navigateExplicit(selected,pages.size());
    }
    private static <T> void remap(Map<Integer,T> values,int[] order){
        Map<Integer,T> old=new HashMap<>(values);
        values.clear();
        for(int i=0;i<order.length;i++)if(old.containsKey(order[i]))values.put(i,old.get(order[i]));
    }
    private static <T> void shift(Map<Integer,T> data,int from,int to){
        Map<Integer,T> old=new HashMap<>(data);data.clear();
        for(Map.Entry<Integer,T> entry:old.entrySet()){
            int i=entry.getKey();
            if(i==from)i=to;
            else if(from<to&&i>from&&i<=to)i--;
            else if(from>to&&i>=to&&i<from)i++;
            data.put(i,entry.getValue());
        }
    }
    static void templates(MainActivity a,boolean create,Runnable done){
        if(!allowed(a))return;
        Notebook book=a.book;
        int page=a.ink.viewport.state().page();
        a.templateGallery(create?a.tr("Template for new page","قالب الصفحة الجديدة"):
            a.tr("Template for current page","قالب الصفحة الحالية"),a.templates(),template->{
            if(a.book!=book||!allowed(a))return;
            int target=page;
            if(create){target=book.pages.size();book.pages.add(new ArrayList<>());
                if(book.pagePaper.containsKey(page))book.pagePaper.put(target,book.pagePaper.get(page));}
            book.pageTemplates.put(book.pageId(target),template);
            if(create)a.navigate(target);else a.ink.finish();
            done.run();
        });
    }
}
