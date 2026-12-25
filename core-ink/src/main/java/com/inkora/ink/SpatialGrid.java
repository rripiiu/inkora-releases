package com.inkora.ink;
import java.util.*;
/** Bounded uniform grid. Huge entries go to a conservative overflow bucket. */
public final class SpatialGrid<T>{
 private final float cell;private final HashMap<Long,ArrayList<T>> cells=new HashMap<>();private final ArrayList<T> overflow=new ArrayList<>();private final ArrayList<T> all=new ArrayList<>();
 public SpatialGrid(float cell){this.cell=cell;}
 private int at(float x){return (int)Math.floor(x/cell);}private long key(int x,int y){return ((long)x<<32)|(y&0xffffffffL);}
 public void add(float l,float t,float r,float b,T item){all.add(item);int x=at(l),y=at(t),xx=at(r),yy=at(b);if((long)(xx-x+1)*(yy-y+1)>64){overflow.add(item);return;}for(int i=x;i<=xx;i++)for(int j=y;j<=yy;j++)cells.computeIfAbsent(key(i,j),k->new ArrayList<>()).add(item);}
 public Set<T> query(float l,float t,float r,float b){int x=at(l),y=at(t),xx=at(r),yy=at(b);Set<T> found=new LinkedHashSet<>();if((long)(xx-x+1)*(yy-y+1)>4096){found.addAll(all);return found;}found.addAll(overflow);for(int i=x;i<=xx;i++)for(int j=y;j<=yy;j++){ArrayList<T> entries=cells.get(key(i,j));if(entries!=null)found.addAll(entries);}return found;}
}
