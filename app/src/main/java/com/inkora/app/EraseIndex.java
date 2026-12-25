package com.inkora.app;
import android.graphics.RectF;
import java.util.*;
import com.inkora.ink.SpatialGrid;
/** Stable slots and lazy segment indexes. Only touched strokes get point-level indexes. */
final class EraseIndex {
 static final class Chunk{final int slot,start,end;Chunk(int slot,int start,int end){this.slot=slot;this.start=start;this.end=end;}}
 final SpatialGrid<Integer> strokes=new SpatialGrid<>(96);final ArrayList<Notebook.Stroke> original;
 private final LinkedHashMap<Integer,SpatialGrid<Chunk>> chunks=new LinkedHashMap<>(32,.75f,true);
 EraseIndex(InkView view,ArrayList<Notebook.Stroke> source){original=source;for(int i=0;i<source.size();i++){RectF b=view.strokeBounds(source.get(i));strokes.add(b.left,b.top,b.right,b.bottom,i);}}
 SpatialGrid<Chunk> index(int slot){SpatialGrid<Chunk> g=chunks.get(slot);if(g!=null)return g;g=new SpatialGrid<>(64);Notebook.Stroke s=original.get(slot);int n=s.points.size(),step=Math.max(16,(n+2047)/2048);for(int k=0;k<n;k+=step){int start=Math.max(0,k-1),end=Math.min(n,k+step);float l=Float.MAX_VALUE,t=l,r=-l,b=-l;for(int j=start;j<end;j++){Notebook.Sample p=s.points.get(j);l=Math.min(l,p.x);t=Math.min(t,p.y);r=Math.max(r,p.x);b=Math.max(b,p.y);}float pad=Math.max(2,s.size*2);g.add(l-pad,t-pad,r+pad,b+pad,new Chunk(slot,start,end));}chunks.put(slot,g);while(chunks.size()>64)chunks.remove(chunks.keySet().iterator().next());return g;}
 ArrayList<Chunk> query(RectF r){ArrayList<Chunk> found=new ArrayList<>();for(int slot:slots(r))found.addAll(index(slot).query(r.left,r.top,r.right,r.bottom));return found;}
 TreeSet<Integer> slots(RectF r){return new TreeSet<>(strokes.query(r.left,r.top,r.right,r.bottom));}
}
