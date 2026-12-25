package com.inkora.app;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.animation.ValueAnimator;
import android.view.View;

/** One tile per visible capsule. There is no blur on a glyph, its hit area, or the canvas itself. */
final class EditorGlass {
    final View owner;
    private final MainActivity activity;
    private final EditorGlassHost host;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadow=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip=new Path();
    private final RectF bounds=new RectF();
    private final Matrix rimMatrix=new Matrix();
    private Tile tile;
    private ValueAnimator cornerMotion;
    private float backgroundCorner;
    private boolean closed,failed;

    EditorGlass(MainActivity activity,View owner){
        this.activity=activity;
        this.owner=owner;
        host=activity.surface;
        shadow.setColor(0x12000000);
        shadow.setShadowLayer(activity.dp(5),0,activity.dp(2),0x42000000);
        host.register(this);
    }

    boolean visible(){
        return !closed&&!failed&&owner.isAttachedToWindow()&&owner.isShown()
            &&owner.getWindowVisibility()==View.VISIBLE&&owner.getWidth()>0&&owner.getHeight()>0;
    }

    void moved(){
        if(host.mode!=GlassMode.SOLID&&!failed)owner.invalidate();
    }

    boolean paint(Canvas canvas,float left,float top,float right,float bottom,float corner){
        if(host.mode==GlassMode.SOLID||failed||!canvas.isHardwareAccelerated()||right<=left||bottom<=top)return false;
        RenderNode scene=host.backdrop();
        if(scene==null)return false;
        float w=right-left,h=bottom-top;
        float radius=Math.min(corner,Math.min(w,h)*.5f);
        float x=owner.getX()+left,y=owner.getY()+top;
        try{
            if(tile==null)tile=new Tile(host.mode,owner.getResources().getDisplayMetrics().density);
            tile.prepare(scene,host.revision,x,y,w,h,radius,activity.design.bg);
        }catch(RuntimeException|LinkageError exception){
            // OEM shader or GPU incompatibility falls back to this surface's existing solid fill.
            failed=true;
            discardTile();
            host.unregister(this);
            return false;
        }

        canvas.drawRoundRect(left,top,right,bottom,radius,radius,shadow);
        bounds.set(left,top,right,bottom);
        clip.rewind();
        clip.addRoundRect(bounds,radius,radius,Path.Direction.CW);
        int save=canvas.save();
        canvas.clipPath(clip);
        tile.draw(canvas,left,top);
        paint.setColor((activity.design.floating&0xffffff)|0xf8000000);
        canvas.drawRect(bounds,paint);
        canvas.restoreToCount(save);

        paint.setColor(activity.design.border);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1);
        canvas.drawRoundRect(left+.5f,top+.5f,right-.5f,bottom-.5f,
                Math.max(0,radius-.5f),Math.max(0,radius-.5f),paint);
        paint.setStyle(Paint.Style.FILL);
        return true;
    }

    Drawable background(int corner, long duration){
        if(host.mode==GlassMode.SOLID)return Design.floating(activity.design,corner);
        if(cornerMotion!=null)cornerMotion.cancel();
        if(backgroundCorner==0||duration<=0){
            backgroundCorner=corner;
        }else if(backgroundCorner!=corner){
            cornerMotion=ValueAnimator.ofFloat(backgroundCorner,corner);
            cornerMotion.setDuration(duration);
            cornerMotion.addUpdateListener(frame->{
                backgroundCorner=(float)frame.getAnimatedValue();
                owner.invalidate();
            });
            cornerMotion.start();
        }
        return new Drawable(){
            private final Drawable solid=Design.floating(activity.design,corner);
            @Override public void draw(Canvas canvas){
                Rect r=getBounds();
                if(!paint(canvas,r.left,r.top,r.right,r.bottom,backgroundCorner)){
                    solid.setBounds(r);
                    solid.draw(canvas);
                }
            }
            @Override public void setAlpha(int alpha){solid.setAlpha(alpha);}
            @Override public void setColorFilter(ColorFilter filter){solid.setColorFilter(filter);}
            @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        };
    }

    void discardTile(){
        if(tile==null)return;
        tile.node.discardDisplayList();
        tile=null;
    }

    void close(){
        closed=true;
        if(cornerMotion!=null)cornerMotion.cancel();
        host.unregister(this);
        discardTile();
    }

    private static final class Tile {
        final RenderNode node=new RenderNode("INKORA glass tile");
        final RenderEffect blur;
        final float scale;
        final int padding;
        int lastRevision=-1;
        float lastX,lastY,lastWidth,lastHeight,lastRadius;

        Tile(GlassMode mode,float density){
            scale=mode.scale;
            float sampleBlur=mode.blurDp*density*scale;
            blur=RenderEffect.createBlurEffect(sampleBlur,sampleBlur,Shader.TileMode.CLAMP);
            padding=(int)Math.ceil(sampleBlur*2+8*density*scale);
            node.setRenderEffect(blur);
        }

        void prepare(RenderNode source,int revision,float x,float y,float w,float h,float radius,int base){
            boolean shape=w!=lastWidth||h!=lastHeight||radius!=lastRadius;
            if(!shape&&revision==lastRevision&&x==lastX&&y==lastY)return;
            int width=(int)Math.ceil(w*scale)+2*padding,height=(int)Math.ceil(h*scale)+2*padding;
            node.setPosition(0,0,width,height);
            RecordingCanvas sample=node.beginRecording();
            android.os.Trace.beginSection("INKORA glass tile");
            try{
                sample.drawColor(base);
                sample.translate(padding-x*scale,padding-y*scale);
                sample.scale(scale,scale);
                sample.drawRenderNode(source);
            }finally{
                node.endRecording();
                android.os.Trace.endSection();
            }
            lastX=x;lastY=y;lastWidth=w;lastHeight=h;lastRadius=radius;lastRevision=revision;
        }

        void draw(Canvas canvas,float x,float y){
            int save=canvas.save();
            canvas.translate(x-padding/scale,y-padding/scale);
            canvas.scale(1f/scale,1f/scale);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(save);
        }
    }

}
