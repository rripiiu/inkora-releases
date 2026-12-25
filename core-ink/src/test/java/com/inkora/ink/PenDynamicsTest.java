package com.inkora.ink;
import java.util.*;
public final class PenDynamicsTest {
 public static void main(String[] args){Set<String> signatures=new HashSet<>();for(int id:new int[]{0,1,2,4,5,6,7,8,9,10,11,12}){String sig=""+PenDynamics.density(id);for(float p:new float[]{.2f,.9f})for(float phase:new float[]{.05f,.5f})sig+=":"+PenDynamics.width(id,p,.3f,.4f,id==11?-.75f:.75f,phase,true);if(!signatures.add(sig))throw new AssertionError("duplicate profile "+id);if(!Float.isFinite(PenDynamics.width(id,.5f,.2f,0,0,.5f,false)))throw new AssertionError("invalid");}System.out.println("PASS: 12 distinct width/density signatures");}
}
