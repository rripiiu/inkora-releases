package com.inkora.app;
import java.util.*;
public final class RecognizedInkTest {
    public static void main(String[] args){
        Notebook n=new Notebook("test","Test");Notebook.Stroke s=new Notebook.Stroke(0xff000000,2);
        s.points.add(new Notebook.Sample(1,2,1));s.points.add(new Notebook.Sample(3,4,1));n.pages.get(0).add(s);
        String id=n.pageId(0);RecognizedInk item=new RecognizedInk("قَلَم",new long[]{RecognizedInk.fingerprint(s)},1,2);
        if(!item.valid(n,id)||!RecognizedInk.normalize(item.text).equals("قلم"))throw new AssertionError("Index");
        n.pages.get(0).clear();if(item.valid(n,id))throw new AssertionError("Deleted ink still indexed");
        n.pages.get(0).add(s);if(!item.valid(n,id))throw new AssertionError("Undo restored ink not indexed");
        Notebook.Stroke changed=s.emptyCopy();changed.points.addAll(s.points);changed.eraseMarks.add(new Notebook.EraseMark(1,2,2,3,1));n.pages.get(0).set(0,changed);
        if(item.valid(n,id))throw new AssertionError("Partial erasure not invalidated");
        System.out.println("RecognizedInkTest passed: Arabic normalization, delete/undo and eraser invalidation");
    }
}
