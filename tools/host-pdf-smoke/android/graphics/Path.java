package android.graphics;
public class Path {
 public Path(){} public Path(Path p){}
 public void moveTo(float x,float y){} public void lineTo(float x,float y){} public void close(){}
 public void cubicTo(float a,float b,float c,float d,float e,float f){}
 public void quadTo(float a,float b,float c,float d){}
 public void reset(){} public void set(Path p){} public void computeBounds(RectF r,boolean exact){}
 public boolean isEmpty(){return false;}
}
