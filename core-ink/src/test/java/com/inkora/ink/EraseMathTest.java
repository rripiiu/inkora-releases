package com.inkora.ink;
public final class EraseMathTest {
 public static void main(String[] args){double[] a=EraseMath.inside(0,0,10,0,5,0,2);if(a==null||Math.abs(a[0]-.3)>1e-6||Math.abs(a[1]-.7)>1e-6)throw new AssertionError("crossing");if(EraseMath.inside(0,0,10,0,5,5,2)!=null)throw new AssertionError("miss");if(EraseMath.inside(5,0,5,0,5,0,2)==null)throw new AssertionError("dot");System.out.println("PASS: partial eraser segment intersection, miss, dot");}
}
