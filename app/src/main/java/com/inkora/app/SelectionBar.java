package com.inkora.app;

import android.graphics.Rect;
import android.graphics.RectF;
import android.view.*;
import android.widget.*;
import com.inkora.ink.Viewport;
import java.util.ArrayList;

/** Non-modal contextual actions: leaves the canvas and selection handles interactive. */
final class SelectionBar {
    final MainActivity a;
    final InkView ink;
    final FrameLayout surface;
    final LinearLayout row;
    final Design.Icon cut,copy,paste,duplicate,delete,move,more;
    boolean closed;
    SelectionBar(MainActivity a,InkView ink){
        this.a=a;this.ink=ink;surface=a.surface;
        row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(a.dp(4),0,a.dp(4),0);
        row.setBackground(Design.rounded(a.design.surface,a.design.border,a.dp(24)));
        row.setElevation(a.dp(3));
        cut=action("Scissors",a.tr("Cut","قص"),()->copy(true));
        copy=action("Copy",a.tr("Copy","نسخ"),()->copy(false));
        paste=action("ClipboardPaste",a.tr("Paste","لصق"),()->paste());
        duplicate=action("CopyPlus",a.tr("Duplicate","تكرار"),()->{if(valid())ink.editSelection(1);});
        move=action("Move",a.tr("Move","تحريك"),()->{if(valid())Toast.makeText(a,a.tr("Drag inside the selection to move it","اسحب داخل التحديد لتحريكه"),Toast.LENGTH_SHORT).show();});
        delete=action("Trash2",a.tr("Delete","حذف"),()->{if(valid())ink.editSelection(0);});delete.tint=a.design.dark?0xffff6961:0xffc6292e;
        more=a.icon("more",IconRegistry.label("Ellipsis",a.tr("Selection options","خيارات التحديد")),()->overflow());
        row.addView(more,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));
        surface.addView(row,new FrameLayout.LayoutParams(-2,a.dp(48),Gravity.TOP|Gravity.LEFT));
        row.setVisibility(View.GONE);
    }
    Design.Icon action(String glyph,String title,Runnable action){Design.Icon v=a.icon(glyph,title,action);row.addView(v,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));return v;}
    void overflow(){if(!valid())return;FluidMenus.show(a,more,a.tr("Selection actions","إجراءات التحديد"),new String[]{IconRegistry.label("Copy",a.tr("Copy","نسخ")),IconRegistry.label("Scissors",a.tr("Cut","قص")),IconRegistry.label("ClipboardPaste",a.tr("Paste","لصق")),IconRegistry.label("CopyPlus",a.tr("Duplicate","تكرار")),IconRegistry.label("Move",a.tr("Move","تحريك")),IconRegistry.label("Trash2",a.tr("Delete","حذف")),IconRegistry.label("Ellipsis",a.tr("More options","خيارات إضافية"))},i->{if(!valid())return;switch(i){case 0:copy(false);break;case 1:copy(true);break;case 2:paste();break;case 3:ink.editSelection(1);break;case 4:Toast.makeText(a,a.tr("Drag inside the selection","اسحب داخل التحديد"),Toast.LENGTH_SHORT).show();break;case 5:ink.editSelection(0);break;case 6:a.selectionActions();break;}});}
    boolean valid(){return !closed&&a.ink==ink&&ink.isAttachedToWindow()&&(ink.lassoMode||ink.continuousSelection)&&!ink.selecting&&ink.transformPointer<0;}
    void refresh(){
        if(!valid()){hide();return;}
        RectF bounds=ink.selectionBounds();
        if(bounds==null&&a.inkClipboard.isEmpty()){hide();return;}
        int slots=FluidLayout.selectionSlots((int)(ink.getWidth()/a.getResources().getDisplayMetrics().density));boolean selected=bounds!=null;copy.setVisibility(selected&&slots>=2?View.VISIBLE:View.GONE);cut.setVisibility(selected&&slots>=3?View.VISIBLE:View.GONE);duplicate.setVisibility(selected&&slots>=4?View.VISIBLE:View.GONE);delete.setVisibility(selected&&slots>=5?View.VISIBLE:View.GONE);move.setVisibility(selected&&slots>=6?View.VISIBLE:View.GONE);paste.setVisibility(!selected&&slots>=2?View.VISIBLE:View.GONE);more.setVisibility(View.VISIBLE);
        paste.setEnabled(!a.inkClipboard.isEmpty());paste.setAlpha(paste.isEnabled()?1:.35f);
        row.setVisibility(View.VISIBLE);row.measure(View.MeasureSpec.UNSPECIFIED,View.MeasureSpec.UNSPECIFIED);
        int[] origin=new int[2],canvas=new int[2];surface.getLocationOnScreen(origin);ink.getLocationOnScreen(canvas);
        int ox=canvas[0]-origin[0],oy=canvas[1]-origin[1];int w=row.getMeasuredWidth(),h=a.dp(48);
        Rect visible=new Rect();if(!ink.getLocalVisibleRect(visible)){hide();return;}
        float l=Float.MAX_VALUE,t=Float.MAX_VALUE,r=-Float.MAX_VALUE,b=-Float.MAX_VALUE;
        if(bounds==null){l=r=visible.centerX();t=b=visible.top+a.dp(64);}
        else for(float x:new float[]{bounds.left,bounds.right})for(float y:new float[]{bounds.top,bounds.bottom}){Viewport.Point p=ink.viewport.toScreen(x,y);l=Math.min(l,(float)p.x());r=Math.max(r,(float)p.x());t=Math.min(t,(float)p.y());b=Math.max(b,(float)p.y());}
        if(r<visible.left||l>visible.right||b<visible.top||t>visible.bottom){hide();return;}
        float minX=ox+visible.left+a.dp(4),maxX=ox+visible.right-w-a.dp(4);
        if(maxX<minX){hide();return;}
        float x=Math.max(minX,Math.min(maxX,ox+(l+r-w)/2));
        float minY=oy+visible.top+a.dp(4),maxY=oy+visible.bottom-h-a.dp(4);
        float y=oy+t-h-a.dp(48);if(y<minY)y=oy+b+a.dp(12);
        y=Math.max(minY,Math.min(maxY,y));
        if(a.floatingTools!=null){View tool=a.floatingTools.panel;if(tool.isShown()&&x<tool.getX()+tool.getWidth()&&x+w>tool.getX()&&y<tool.getY()+tool.getHeight()&&y+h>tool.getY()){float below=tool.getY()+tool.getHeight()+a.dp(8);if(below<=maxY)y=below;else y=Math.max(minY,tool.getY()-h-a.dp(8));}}
        row.setX(x);row.setY(y);row.bringToFront();
    }
    void copy(boolean remove){
        if(!valid())return;ArrayList<Notebook.Stroke> chosen=ink.selected();if(chosen.isEmpty())return;
        a.inkClipboard.clear();for(Notebook.Stroke s:chosen)a.inkClipboard.add(ink.transform(s,s.color,s.size,0,0,1,0,0,0));
        if(!a.smartSelection.rememberInk(a.inkClipboard))return;if(remove)ink.editSelection(0);refresh();
        FluidFeedback.show(a,remove?a.tr("Cut","تم القص"):a.tr("Copied","تم النسخ"));
    }
    void paste(){if(valid())pasteInto(a,ink);}
    static void rotate(MainActivity a,InkView ink,double radians){
        RectF b=ink.selectionBounds();if(b==null)return;
        ArrayList<Notebook.Stroke> originals=ink.selected(),next=new ArrayList<>();
        ink.checkpoint();for(Notebook.Stroke s:originals){int i=ink.page().indexOf(s);if(i<0)continue;Notebook.Stroke n=ink.transform(s,s.color,s.size,b.centerX(),b.centerY(),1,radians,0,0);ink.page().set(i,n);next.add(n);}
        ink.selection.clear();ink.selection.addAll(next);ink.finish();a.showSelectionBar(ink);
    }
    static void pasteInto(MainActivity a,InkView ink){pasteInto(a,ink,null);} static void pasteInto(MainActivity a,InkView ink,Viewport.Point at){
        if(a.inkClipboard.isEmpty()){Toast.makeText(a,a.tr("Nothing copied","لا يوجد حبر منسوخ"),Toast.LENGTH_SHORT).show();return;}
        if(a.ink!=ink||!ink.isAttachedToWindow())return;
        RectF b=null;for(Notebook.Stroke s:a.inkClipboard){RectF q=ink.strokeBounds(s);if(b==null)b=new RectF(q);else b.union(q);}
        if(b==null)return;
        RectF selected=ink.selectionBounds();Viewport.Point center=at==null?ink.viewport.toDocument(ink.getWidth()/2f,ink.getHeight()/2f):at;if(at!=null)selected=null;
        double x=selected==null?center.x()-b.centerX():selected.left-b.left+25;
        double y=selected==null?center.y()-b.centerY():selected.top-b.top+25;
        if(!ink.book.infinite){x=Math.max(-b.left,Math.min(Math.max(-b.left,ink.paperW-b.right),x));y=Math.max(-b.top,Math.min(Math.max(-b.top,ink.paperH-b.bottom),y));}
        ink.checkpoint();ink.clearSelection();ink.lassoMode=true;ink.selectionPage=ink.page();
        for(Notebook.Stroke s:a.inkClipboard){Notebook.Stroke n=ink.transform(s,s.color,s.size,0,0,1,0,x,y);ink.page().add(n);ink.selection.add(n);}
        ink.finish();a.showSelectionBar(ink);if(a.floatingTools!=null)a.floatingTools.refresh();
    }
    void hide(){row.setVisibility(View.GONE);}
    void close(){closed=true;surface.removeView(row);}
}
