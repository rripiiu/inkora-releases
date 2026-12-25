package com.inkora.ink;
import java.util.*;
/** Bounded destination history, independent from Activity/view instances. */
public final class NavigationHistory<T> {
    private final ArrayDeque<T> stack=new ArrayDeque<>();private final int max;
    public NavigationHistory(int max){this.max=max;}
    public void push(T state){if(state==null||state.equals(stack.peek()))return;stack.push(state);while(stack.size()>max)stack.removeLast();}
    public T pop(){return stack.poll();}public int size(){return stack.size();}
    public void clear(){stack.clear();}
}
