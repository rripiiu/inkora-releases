package com.inkora.ink;
public final class NavigationGateTest {
    public static void main(String[] args){NavigationGate g=new NavigationGate();for(int i=0;i<10000;i++){long old=g.begin();if(g.begin()!=-1)throw new AssertionError("duplicate");g.cancel();long current=g.begin();if(g.complete(old)||!g.complete(current)||g.busy())throw new AssertionError("stale");}System.out.println("PASS: 10,000 synthetic navigation/back cycles; duplicate and stale completion rejected");}
}
