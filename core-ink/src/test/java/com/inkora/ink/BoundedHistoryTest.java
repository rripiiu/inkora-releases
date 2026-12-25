package com.inkora.ink;
public final class BoundedHistoryTest {
    public static void main(String[] args){BoundedHistory<Integer,Integer> h=new BoundedHistory<>(10000,x->x);for(int i=0;i<100000;i++){h.push(i%500,100+i%200);if(h.weight()>10000)throw new AssertionError();}h.push(999,500);if(h.pop(999)!=500)throw new AssertionError();h.clear();if(h.weight()!=0||h.keys()!=0)throw new AssertionError();System.out.println("PASS: 100,000 history pushes, weighted budget and eviction");}
}
