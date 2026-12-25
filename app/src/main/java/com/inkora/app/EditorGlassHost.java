package com.inkora.app;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;
import android.view.View;
import android.widget.FrameLayout;
import java.util.ArrayList;

/** Shares the document display list between the editor and the floating glass tiles. */
final class EditorGlassHost extends FrameLayout {
    private final MainActivity activity;
    final View content;
    final GlassMode mode;
    private final ArrayList<EditorGlass> overlays=new ArrayList<>(2);
    private Scene scene;
    private boolean dirty=true,unsupported;
    int revision;

    EditorGlassHost(MainActivity activity,View content){
        super(activity);
        this.activity=activity;
        this.content=content;
        mode=!activity.design.dark||UiPerformance.high(activity)
                ||activity.prefs.getBoolean(GlassMode.REDUCE_TRANSPARENCY,false)
                ?GlassMode.SOLID
                :GlassMode.forDevice(activity.prefs.getString(GlassMode.PREFERENCE,null),
                    android.os.Build.VERSION.SDK_INT);
        addView(content,new LayoutParams(-1,-1));
    }

    void register(EditorGlass glass){
        if(mode==GlassMode.SOLID)return;
        overlays.add(glass);
        dirty=true;
        invalidate();
    }

    void unregister(EditorGlass glass){
        if(!overlays.remove(glass))return;
        // Release at the next traversal after the document can draw directly.
        // A surface may unregister while reporting a GPU failure during drawing.
        if(overlays.isEmpty())invalidate();
    }

    @Override public void onDescendantInvalidated(View child,View target){
        super.onDescendantInvalidated(child,target);
        if(!unsupported&&(child==content||target==content)&&!overlays.isEmpty()){
            dirty=true;
            // The overlay display lists reference the document, so refresh them on the same draw traversal.
            invalidate();
        }
    }

    @Override protected void dispatchDraw(Canvas canvas){
        if(overlays.isEmpty()&&scene==null){super.dispatchDraw(canvas);return;}
        boolean visible=false;
        if(!inputInProgress()&&!unsupported&&getWidth()>0&&getHeight()>0&&canvas.isHardwareAccelerated()&&content.isShown()){
            for(EditorGlass overlay:overlays){
                if(overlay.visible())visible=true;
                else overlay.discardTile();
            }
        }
        if(visible){
            if(scene==null)scene=new Scene();
            if(dirty||scene.node.getWidth()!=getWidth()||scene.node.getHeight()!=getHeight()){
                try{record();}
                catch(RuntimeException|LinkageError unavailable){
                    unsupported=true;
                    discardScene();
                    for(EditorGlass overlay:overlays)overlay.discardTile();
                }
                for(EditorGlass overlay:overlays)if(overlay.visible())overlay.owner.invalidate();
            }
        }else if(scene!=null){
            discardScene();
            for(EditorGlass overlay:overlays){
                overlay.discardTile();
                if(overlay.visible())overlay.owner.invalidate();
            }
        }
        super.dispatchDraw(canvas);
    }

    private boolean inputInProgress(){
        SplitWorkspace workspace=activity.workspace;
        return workspace!=null&&(busy(workspace.left)||busy(workspace.right));
    }

    private static boolean busy(DocumentPane pane){
        return pane!=null&&pane.ink.inputInProgress();
    }

    private void record(){
        scene.node.setPosition(0,0,getWidth(),getHeight());
        RecordingCanvas canvas=scene.node.beginRecording();
        android.os.Trace.beginSection("INKORA glass source");
        try{
            canvas.drawColor(activity.design.bg);
            super.drawChild(canvas,content,getDrawingTime());
        }finally{
            scene.node.endRecording();
            android.os.Trace.endSection();
        }
        dirty=false;
        revision++;
    }

    @Override protected boolean drawChild(Canvas canvas,View child,long drawingTime){
        if(child!=content||scene==null||!canvas.isHardwareAccelerated()){
            return super.drawChild(canvas,child,drawingTime);
        }
        // The root has no legacy View animation. Its recorded children still own their
        // normal display lists, which retain their individual transforms and paint.
        canvas.drawRenderNode(scene.node);
        return false;
    }

    RenderNode backdrop(){return scene==null?null:scene.node;}

    private void discardScene(){
        if(scene==null)return;
        scene.node.discardDisplayList();
        scene=null;
        dirty=true;
    }

    @Override protected void onDetachedFromWindow(){
        for(EditorGlass overlay:overlays)overlay.discardTile();
        discardScene();
        super.onDetachedFromWindow();
    }

    private static final class Scene {
        final RenderNode node=new RenderNode("INKORA document backdrop");
    }
}
