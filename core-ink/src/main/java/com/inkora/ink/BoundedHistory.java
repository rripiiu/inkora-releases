package com.inkora.ink;

import java.util.*;

/** Weighted, access-ordered history across all pages, including undo/redo. */
public final class BoundedHistory<K,V> {
    private final int max; private int weight;
    private final java.util.function.ToIntFunction<V> weigh;
    private final LinkedHashMap<K,ArrayDeque<V>> entries=new LinkedHashMap<>(16,.75f,true);
    public BoundedHistory(int max,java.util.function.ToIntFunction<V> weigh){this.max=max;this.weigh=weigh;}
    public void push(K k,V v){int w=Math.max(1,weigh.applyAsInt(v));if(w>max){clear(k);return;}ArrayDeque<V> q=entries.computeIfAbsent(k,x->new ArrayDeque<>());q.push(v);weight+=w;while(q.size()>50){weight-=Math.max(1,weigh.applyAsInt(q.removeLast()));}while(weight>max){Map.Entry<K,ArrayDeque<V>> e=entries.entrySet().iterator().next();ArrayDeque<V> a=e.getValue();weight-=Math.max(1,weigh.applyAsInt(a.removeLast()));if(a.isEmpty())entries.remove(e.getKey());}}
    public V pop(K k){ArrayDeque<V> q=entries.get(k);if(q==null||q.isEmpty())return null;V v=q.pop();weight-=Math.max(1,weigh.applyAsInt(v));if(q.isEmpty())entries.remove(k);return v;}
    public boolean has(K key){return entries.containsKey(key);}
    public void clear(K k){ArrayDeque<V> q=entries.remove(k);if(q!=null)for(V v:q)weight-=Math.max(1,weigh.applyAsInt(v));}
    public void clear(){entries.clear();weight=0;}
    public int weight(){return weight;} public int keys(){return entries.size();}
}
