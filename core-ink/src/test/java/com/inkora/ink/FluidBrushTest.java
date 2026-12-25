package com.inkora.ink;
import java.util.*;
public final class FluidBrushTest {
    public static void main(String[] args){
        Set<String> signatures=new HashSet<>();int[] ids={0,1,4,5,6,7,8,9,10,11,12,13,18,19,20};
        for(int id:ids){StringBuilder s=new StringBuilder();float nib=id==11?-.75f:.75f;for(float p:new float[]{.1f,.5f,1})for(float angle:new float[]{0,.5f,1.6f})for(float phase:new float[]{.01f,.5f})for(float tilt:new float[]{0,.8f}){float width=FluidBrush.width(id,p,.3f,angle,nib,phase,tilt,true);if(!Float.isFinite(width)||width<=0||width>3)throw new AssertionError("Invalid width");s.append(Math.round(width*100)).append('/');}s.append(FluidBrush.density(id));if(!signatures.add(s.toString()))throw new AssertionError("Identical brush "+id);}
        if(FluidBrush.width(8,.5f,0,0,0,.5f,.8f,true)<=FluidBrush.width(8,.5f,0,0,0,.5f,0,true))throw new AssertionError("Pencil tilt");
        System.out.println("FluidBrushTest PASS: "+ids.length+" distinct width/density signatures, pressure, direction, tilt");
    }
}
