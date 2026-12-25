package com.inkora.ink;

public final class ViewportTest {
    private static void check(boolean condition, String label) { if (!condition) throw new AssertionError(label); }
    private static void close(double a, double b) { check(Math.abs(a-b) < 1e-8, "coordinate mismatch"); }
    public static void main(String[] args) {
        Viewport v = new Viewport();
        v.zoom(1.5, 20, 40); v.pan(123, -63); v.rotate(.3); v.navigate(3, 5);
        v.toggleFullLock(); var frozen=v.state();
        v.zoom(2, 100, 100); v.pan(80, 80); v.rotate(1); v.navigate(1, 5); v.resetZoom(0,0); v.fit(100,200,600,700, false);
        check(v.state().equals(frozen), "full viewport lock");
        var p=v.toDocument(140, 75); var s=v.toScreen(p.x(), p.y()); close(s.x(),140); close(s.y(),75);
        v = Viewport.restore(v.state()); check(v.state().equals(frozen), "restore");
        v.toggleFullLock(); check(v.state().scale()==1.5 && v.state().x()==frozen.x() && v.state().y()==frozen.y(), "unlock preserves position");
        v.pan(10, 20); check(v.state().x()==frozen.x()+10, "pan restored");
        v.setLocks(Viewport.ZOOM); double zoom=v.state().scale(); v.zoom(2,0,0); check(v.state().scale()==zoom,"zoom only lock");
        v.setLocks(Viewport.POSITION); double x=v.state().x(), y=v.state().y(); v.zoom(2,200,200); v.pan(10,10); check(v.state().x()==x && v.state().y()==y && v.state().scale()==3,"position lock");
        v.setLocks(Viewport.ROTATION | Viewport.PAGE); double angle=v.state().angle(); int page=v.state().page(); v.rotate(2); v.navigate(2,5); check(angle==v.state().angle() && page==v.state().page(),"custom locks");
        v.setLocks(0); v.zoom(Double.NaN,1,1); check(Double.isFinite(v.state().scale()),"invalid scale");
        System.out.println("PASS: full lock, restore, transforms, unlock, partial locks, invalid input");
    }
}
