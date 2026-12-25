package com.inkora.ink;
import java.util.*;
public final class InfiniteGridTest {
    public static void main(String[] args){
        SpatialGrid<Integer> grid=new SpatialGrid<>(512);
        int n=20000;Random random=new Random(911);
        float[][] points=new float[n][2];
        for(int i=0;i<n;i++){float x=random.nextFloat()*200000-100000,y=random.nextFloat()*200000-100000;points[i][0]=x;points[i][1]=y;grid.add(x,y,x+4,y+4,i);}
        long candidates=0;
        for(int i=0;i<1000;i++){int j=random.nextInt(n);float x=points[j][0],y=points[j][1];Set<Integer> result=grid.query(x-5,y-5,x+5,y+5);if(!result.contains(j))throw new AssertionError("Missed board stroke");candidates+=result.size();}
        grid.add(-1000000,-1000000,1000000,1000000,n);
        if(!grid.query(-500000,-500000,-499999,-499999).contains(n))throw new AssertionError("Missed spanning stroke");
        if(candidates>100000)throw new AssertionError("Unbounded candidate count");
        System.out.println("InfiniteGridTest passed: 20,000 signed-coordinate entries / 1,000 queries, "+candidates+" candidates");
    }
}
