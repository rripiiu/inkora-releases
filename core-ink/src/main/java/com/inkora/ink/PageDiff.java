package com.inkora.ink;
import java.util.*;
/** Committed page lists contain immutable stroke objects; identity/list equality is sufficient. */
public final class PageDiff {
    private PageDiff(){}
    public static boolean changed(List<? extends List<?>> old,List<? extends List<?>> next,int index){return old==null||index>=old.size()||!old.get(index).equals(next.get(index));}
}
