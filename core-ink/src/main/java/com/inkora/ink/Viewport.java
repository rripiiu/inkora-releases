package com.inkora.ink;

/** Device-local viewport. Every navigation path must use this controller. */
public final class Viewport {
    public static final int ZOOM = 1, POSITION = 2, ROTATION = 4, PAGE = 8, FULL = 15, HORIZONTAL=16, VERTICAL=32;
    private double scale = 1, x, y, angle;
    private int page, locks;
    public static final class State {
        private final double scale,x,y,angle; private final int page,locks;
        public State(double scale,double x,double y,double angle,int page,int locks){this.scale=scale;this.x=x;this.y=y;this.angle=angle;this.page=page;this.locks=locks;}
        public double scale(){return scale;} public double x(){return x;} public double y(){return y;} public double angle(){return angle;} public int page(){return page;} public int locks(){return locks;}
        @Override public boolean equals(Object o){if(!(o instanceof State))return false;State s=(State)o;return Double.compare(scale,s.scale)==0&&Double.compare(x,s.x)==0&&Double.compare(y,s.y)==0&&Double.compare(angle,s.angle)==0&&page==s.page&&locks==s.locks;}
        @Override public int hashCode(){return java.util.Objects.hash(scale,x,y,angle,page,locks);}
    }
    public static final class Point { private final double x,y; public Point(double x,double y){this.x=x;this.y=y;} public double x(){return x;} public double y(){return y;} }
    public State state() { return new State(scale, x, y, angle, page, locks); }
    /** Explicit restored session state, not a user gesture. */
    public void copyFrom(State state){Viewport v=restore(state);scale=v.scale;x=v.x;y=v.y;angle=v.angle;page=v.page;locks=v.locks;}
    public void setLocks(int mask) { if ((mask & ~(FULL|HORIZONTAL|VERTICAL)) != 0) throw new IllegalArgumentException("Unknown lock"); locks = mask; }
    public boolean isLocked(int property) { if(property==HORIZONTAL||property==VERTICAL)return (locks&(POSITION|property))!=0;if(property==POSITION)return (locks&POSITION)!=0||(locks&(HORIZONTAL|VERTICAL))==(HORIZONTAL|VERTICAL);return (locks & property) != 0; }
    public void toggleFullLock() { setLocks(isLocked(ZOOM)&&isLocked(POSITION)&&isLocked(ROTATION)&&isLocked(PAGE) ? 0 : FULL); }
    /** Smart Lock is a viewport movement lock, not an editing or explicit navigation lock. */
    public boolean movementLocked(){return isLocked(ZOOM)&&isLocked(POSITION);}
    public void toggleMovementLock(){if(movementLocked())setLocks(locks==FULL?0:locks&~(ZOOM|POSITION|HORIZONTAL|VERTICAL));else setLocks(locks|ZOOM|POSITION);}
    public boolean navigateExplicit(int index,int pageCount){if(index<0||index>=pageCount)return false;page=index;return true;}
    public void panExplicit(double dx,double dy){if(Double.isFinite(dx)&&Double.isFinite(dy)&&Double.isFinite(x+dx)&&Double.isFinite(y+dy)){x+=dx;y+=dy;}}
    /** Re-anchor a visible adjacent page for editing without moving its screen-space pixels. */
    public boolean rebaseForEditing(int index,int pageCount,double stride,boolean horizontal){
        if(index<0||index>=pageCount||!Double.isFinite(stride))return false;
        double delta=(index-page)*stride*scale;
        if(horizontal){x+=Math.cos(angle)*delta;y+=Math.sin(angle)*delta;}
        else{x-=Math.sin(angle)*delta;y+=Math.cos(angle)*delta;}
        page=index;return true;
    }
    public void pan(double dx, double dy) {
        if (!isLocked(HORIZONTAL) && Double.isFinite(dx) && Double.isFinite(x+dx)) x+=dx;
        if (!isLocked(VERTICAL) && Double.isFinite(dy) && Double.isFinite(y+dy)) y+=dy;
    }
    public void zoom(double factor, double focusX, double focusY) {
        pinch(factor,focusX,focusY,focusX,focusY);
    }
    /** Map the previous centroid to the current centroid in one transform. */
    public void pinch(double factor,double oldX,double oldY,double newX,double newY){
        if(!Double.isFinite(factor)||factor<=0||!Double.isFinite(oldX)||!Double.isFinite(oldY)||
                !Double.isFinite(newX)||!Double.isFinite(newY))return;
        final double next=isLocked(ZOOM)?scale:Math.max(.25,Math.min(8,scale*factor));
        if (!isLocked(POSITION)) {
            double ratio = next / scale;
            double nx=newX+(x-oldX)*ratio,ny=newY+(y-oldY)*ratio;
            if (!Double.isFinite(nx) || !Double.isFinite(ny)) return;
            if(!isLocked(HORIZONTAL))x=nx;if(!isLocked(VERTICAL))y=ny;
        }
        scale = next;
    }
    public void rotate(double radians) { if (!isLocked(ROTATION) && Double.isFinite(radians)) angle = (angle + radians % (2 * Math.PI)) % (2 * Math.PI); }
    public boolean navigate(int index, int pageCount) {
        if (isLocked(PAGE) || index < 0 || index >= pageCount) return false;
        page = index; return true;
    }
    /** Change the page-relative origin while retaining the same screen-space stack. */
    public boolean rebasePage(int index,int pageCount,double stride){
        if(isLocked(PAGE)||isLocked(VERTICAL)||index<0||index>=pageCount||!Double.isFinite(stride))return false;
        double delta=(index-page)*stride*scale;
        if(!isLocked(HORIZONTAL))x-=Math.sin(angle)*delta;y+=Math.cos(angle)*delta;page=index;return true;
    }
    public boolean rebasePageHorizontal(int index,int pageCount,double stride){if(isLocked(PAGE)||isLocked(HORIZONTAL)||index<0||index>=pageCount||!Double.isFinite(stride))return false;double delta=(index-page)*stride*scale;x+=Math.cos(angle)*delta;if(!isLocked(VERTICAL))y+=Math.sin(angle)*delta;page=index;return true;}
    public void resetZoom(double focusX, double focusY) { zoom(1 / scale, focusX, focusY); }
    /** Fit the rotated page to the usable viewport, keeping its aspect ratio and readable top edge. */
    public void fitLayout(double dw,double dh,double vw,double vh,double margin,boolean widthOnly,boolean preserveAnchor,double oldW,double oldH){
        if(isLocked(ZOOM)||isLocked(POSITION)||dw<=0||dh<=0||vw<=2*margin||vh<=2*margin)return;
        Point anchor=toDocument(oldW/2,oldH/2);
        double c=Math.cos(angle),s=Math.sin(angle);
        double minX=Math.min(0,c*dw)+Math.min(0,-s*dh),minY=Math.min(0,s*dw)+Math.min(0,c*dh);
        double bw=Math.abs(c)*dw+Math.abs(s)*dh,bh=Math.abs(s)*dw+Math.abs(c)*dh;
        scale=Math.max(.25,Math.min(8,widthOnly?(vw-2*margin)/bw:Math.min((vw-2*margin)/bw,(vh-2*margin)/bh)));
        if(!isLocked(HORIZONTAL))x=(vw-bw*scale)/2-minX*scale;
        double top=bh*scale>vh-2*margin?margin:(vh-bh*scale)/2;
        if(preserveAnchor&&bh*scale>vh-2*margin){double target=vh/2-scale*(s*anchor.x()+c*anchor.y()-minY);top=Math.max(vh-margin-bh*scale,Math.min(margin,target));}
        if(!isLocked(VERTICAL))y=top-minY*scale;
    }
    public void fit(double documentWidth, double documentHeight, double viewWidth, double viewHeight, boolean widthOnly) {
        if (documentWidth <= 0 || documentHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) return;
        double a = viewWidth / documentWidth, b = viewHeight / documentHeight;
        zoom((widthOnly ? a : Math.min(a, b)) / scale, viewWidth / 2, viewHeight / 2);
    }
    public Point toDocument(double sx, double sy) {
        double dx = (sx - x) / scale, dy = (sy - y) / scale;
        double c = Math.cos(angle), s = Math.sin(angle);
        return new Point(c * dx + s * dy, -s * dx + c * dy);
    }
    public Point toScreen(double px, double py) {
        double c = Math.cos(angle), s = Math.sin(angle);
        return new Point(x + scale * (c * px - s * py), y + scale * (s * px + c * py));
    }
    /** Restore only from device-local storage, never a remote document revision. */
    public static Viewport restore(State state) {
        if (!Double.isFinite(state.scale()) || state.scale() < .25 || state.scale() > 8 || !Double.isFinite(state.x()) || !Double.isFinite(state.y()) || !Double.isFinite(state.angle()) || state.page() < 0) throw new IllegalArgumentException("Invalid viewport");
        Viewport result = new Viewport();
        result.scale = state.scale(); result.x = state.x(); result.y = state.y(); result.angle = state.angle(); result.page = state.page(); result.setLocks(state.locks());
        return result;
    }
}
