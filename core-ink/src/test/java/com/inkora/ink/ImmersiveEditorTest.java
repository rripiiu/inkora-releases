package com.inkora.ink;
public final class ImmersiveEditorTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void close(double a,double b){check(Math.abs(a-b)<1e-8);}
    public static void main(String[] args){
        SmartLockGesture gesture=new SmartLockGesture(8,500);
        gesture.down(20,20,0);check(gesture.up(24,24,120)==SmartLockGesture.TAP);
        gesture.down(20,20,1000);check(gesture.up(20,20,1600)==SmartLockGesture.HOLD);check(gesture.up(20,20,1700)==SmartLockGesture.NONE);
        gesture.down(20,20,2000);check(gesture.move(40,20));check(gesture.up(20,20,3000)==SmartLockGesture.DRAG);
        gesture.down(0,0,4000);gesture.cancel();check(gesture.up(0,0,5000)==SmartLockGesture.NONE);
        for(int width=300;width<=1600;width+=25)for(int height=320;height<1200;height+=43)for(float x:new float[]{0,.2f,.5f,1})for(float y:new float[]{0,.5f,1}){
            int w=Math.min(392,width-16),h=48;int[][] blockers={{width-296,8,width-8,56},{width-60,64,width-8,height-8}};
            int[] p=ImmersiveGeometry.place(8,8,width-8,height-8,w,h,x,y,8,blockers);
            check(p[0]>=8&&p[1]>=8&&p[0]+w<=width-8&&p[1]+h<=height-8);
            if(width>500)for(int[] q:blockers)check(p[0]+w<=q[0]||p[0]>=q[2]||p[1]+h<=q[1]||p[1]>=q[3]);
        }
        Viewport a=new Viewport();a.zoom(2,0,0);a.pan(40,80);a.toggleMovementLock();check(a.movementLocked());Viewport.State before=a.state();a.pan(500,500);a.zoom(2,30,30);check(before.equals(a.state()));
        check(a.navigateExplicit(3,5));check(a.state().page()==3&&a.movementLocked());a.panExplicit(0,-40);check(a.movementLocked());
        Viewport b=new Viewport();check(!b.movementLocked());double oldY=a.toScreen(0,800).y();check(a.rebaseForEditing(4,5,800,false));close(a.toScreen(0,0).y(),oldY);a.toggleMovementLock();check(!a.movementLocked());
        a.setLocks(Viewport.FULL);a.toggleMovementLock();check(a.state().locks()==0);
        check(EditorPalmPolicy.rejectFinger(true,true,1000,.02f,0));check(!EditorPalmPolicy.rejectFinger(true,false,100,.1f,2));check(!EditorPalmPolicy.rejectFinger(true,false,10000,.5f,2));check(!EditorPalmPolicy.rejectFinger(true,false,10000,.1f,2));check(!EditorPalmPolicy.rejectFinger(false,true,0,.8f,3));check(!EditorPalmPolicy.rejectFinger(true,false,10000,.8f,0));
        System.out.println("ImmersiveEditorTest passed: gesture exclusivity, bounded placement, viewport locks, adjacent writing and palm policy");
    }
}
