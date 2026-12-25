package android.graphics;
public class RectF {
  public float left,top,right,bottom;
  public RectF(){this(0,0,0,0);}
  public RectF(float l,float t,float r,float b){left=l;top=t;right=r;bottom=b;}
  public RectF(RectF v){this(v.left,v.top,v.right,v.bottom);}
  public boolean contains(float x,float y){return x>=left&&x<right&&y>=top&&y<bottom;}
  public float centerX(){return (left+right)/2;}
  public float centerY(){return (top+bottom)/2;}
  public float width(){return right-left;} public float height(){return bottom-top;}
  public void union(RectF a){left=Math.min(left,a.left);top=Math.min(top,a.top);right=Math.max(right,a.right);bottom=Math.max(bottom,a.bottom);}
}
