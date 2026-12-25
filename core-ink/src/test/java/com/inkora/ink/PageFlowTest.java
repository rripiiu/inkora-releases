package com.inkora.ink;
public final class PageFlowTest {
 public static void main(String[] args){
  if(PageFlow.pageAt(1150,0,3,1100,40)!=1 || PageFlow.pageAt(1120,0,3,1100,40)!=-1 || PageFlow.pageAt(-30,1,3,1100,40)!=-1)throw new AssertionError("page hit");
  double limit=PageFlow.bottomLimit(0,3,1,1100,40,900,12);
  if(limit!=-2492||PageFlow.bottomLimit(0,3,1,1100,0,900,12)!=-2412)throw new AssertionError("geometry");
  if(PageFlow.pageAt(1100,0,3,1100,0)!=1||PageFlow.pageAt(3300,0,3,1100,0)!=2)throw new AssertionError("flush seams");
  Viewport v=new Viewport();v.zoom(1.5,0,0);v.pan(25,-900);Viewport.Point before=v.toScreen(20,1140+30);if(!v.rebasePage(1,3,1140))throw new AssertionError("rebase");Viewport.Point after=v.toScreen(20,30);if(Math.abs(before.y()-after.y())>1e-6||Math.abs(before.x()-after.x())>1e-6)throw new AssertionError("position changed");v.setLocks(Viewport.FULL);if(v.rebasePage(2,3,1140))throw new AssertionError("locked rebase");
  System.out.println("PASS: page stack, flush seams, gap hit test, end geometry");
 }
}
