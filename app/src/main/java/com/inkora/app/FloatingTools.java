package com.inkora.app;

import android.graphics.Rect;
import android.view.*;
import android.widget.*;
import com.inkora.ink.FloatingToolbarBounds;

/** A single overlay above the document workspace; never changes pane layout or viewport. */
final class FloatingTools {
    private static final int WIDTH=52, INSET=2;
    final MainActivity a;
    final FrameLayout surface;
    final LinearLayout panel, essentials, extras, scrollContent;
    final ScrollView scroll;
    
    final Design.Icon toggle, undo, redo, active, secondPen, highlighter, eraser, lasso, creativeShortcut, toolPin;
    final QuickSlot[] colors=new QuickSlot[3];
    final View.OnLayoutChangeListener geometry;
    boolean split,expanded,closed,dragging,initialized,scrollEssentials;
    float fx,fy;
    int lastWidth=-1,lastHeight=-1;

    FloatingTools(MainActivity a){
        this.a=a;
        surface=a.surface;
        panel=a.vertical();
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setClickable(true);
        a.pad(panel,INSET);
        panel.setBackground(Design.floating(a.design,a.dp(WIDTH/2)));
        panel.setElevation(a.dp(UiPerformance.high(a)?0:2));
        essentials=a.vertical(); essentials.setGravity(Gravity.CENTER_HORIZONTAL);
        extras=a.vertical(); extras.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollContent=a.vertical(); scrollContent.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll=new ScrollView(a);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(scrollContent);
        active=tool("ballpoint",a.tr("Pen 1","القلم الأول"),()->a.selectToolbarPen(0));
        secondPen=tool("PenGraphite",a.tr("Pen 2","القلم الثاني"),()->a.selectToolbarPen(1));
        active.setOnLongClickListener(v->{openPenLibrary(0);return true;});
        secondPen.setOnLongClickListener(v->{openPenLibrary(1);return true;});
        highlighter=tool("highlight",a.tr("Highlighter","قلم التظليل"),()->choose(2));
        eraser=tool("eraser",a.tr("Eraser","الممحاة"),()->choose(3));
        for(View v:new View[]{active,secondPen,highlighter,eraser})essentials.addView(v,cell());

        for(int row=0;row<2;row++){
            LinearLayout samples=a.horizontal();
            samples.setGravity(Gravity.CENTER);
            for(int i=row*2;i<Math.min(3,row*2+2);i++){
                final int index=i;
                QuickSlot sample=new QuickSlot(a,a.design,true);
                colors[i]=sample;
                sample.visualScale=.9f;
                sample.ringOnly=true;
                sample.setOnClickListener(v->{
                    if(a.ink!=null&&a.activeTool!=3)
                        a.penTarget().edit(p->p.color=com.inkora.ink.QuickSettings.withColor(p.color,a.quickColor(index,p.brush)));
                });
                sample.setOnLongClickListener(v->{a.colorPanel(index);return true;});
                samples.addView(sample,new LinearLayout.LayoutParams(a.dp(24),a.dp(31)));
            }
            essentials.addView(samples,new LinearLayout.LayoutParams(a.dp(48),a.dp(31)));
        }

        lasso=tool("SmartSelection",a.tr("Smart Selection","التحديد الذكي"),()->{a.smartSelection.activateLast();refresh();});
        lasso.setOnLongClickListener(v->{a.smartSelection.modeMenu(lasso);return true;});
        creativeShortcut=tool("star",a.tr("Creative shortcut","اختصار إبداعي"),a::creativeShortcut);
        toolPin=tool("star",a.tr("Pinned tool","أداة مثبتة"),()->{
            int id=a.prefs.getInt("tools.pin",-1);if(id>=0)ToolCenter.invoke(a,id);
        });
        for(View v:new View[]{lasso,tool("shape",a.tr("Smart shapes","الأشكال الذكية"),a::shapeSettings),
                creativeShortcut,toolPin,tool("width",a.tr("Thickness presets","السماكات المثبتة"),()->a.quickGroup(false)),
                tool("grid",a.tr("Tool Center","مركز الأدوات"),a::moreTools)})extras.addView(v,cell());
        undo=tool("undo",a.tr("Undo","تراجع"),()->a.ink.undo());
        redo=tool("redo",a.tr("Redo","إعادة"),()->a.ink.redo());
        toggle=tool("ChevronDown","",this::toggle);
        toggle.tint=a.design.accent;
        drag(toggle,true);
        surface.addView(panel,new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT));
        geometry=(v,l,t,r,b,ol,ot,or,ob)->{if(!closed&&!dragging)position(false);};
        surface.addOnLayoutChangeListener(geometry);
        a.workspace.host.addOnLayoutChangeListener(geometry);
        panel.addOnLayoutChangeListener(geometry);
    }
    LinearLayout.LayoutParams cell(){return new LinearLayout.LayoutParams(a.dp(48),a.dp(44));}
    private Design.Icon tool(String glyph,String name,Runnable action){
        Design.Icon icon=a.icon(glyph,name,action);
        icon.glyphScale=.86f;
        return icon;
    }
    private void openPenLibrary(int slot) {
        if(a.ink==null)return;
        if(a.penPopup!=null)a.penPopup.dismiss();
        a.penLibrary(a.toolbarPenTarget(slot));
    }
    void choose(int i){if(a.ink==null)return;if(a.activeTool==i&&a.activePenSlot()<0&&!a.ink.lassoMode)a.penPanel();else{a.persistPen();a.selectTool(i);a.captureEditorSettings();}refresh();}
    private void arrange(boolean shortViewport){
        panel.removeAllViews();
        scrollContent.removeAllViews();
        scrollEssentials=shortViewport;
        if(shortViewport)scrollContent.addView(essentials);
        else panel.addView(essentials);
        if(expanded)scrollContent.addView(extras);
        if(expanded||shortViewport)panel.addView(scroll,new LinearLayout.LayoutParams(a.dp(48),0,1));
        if(expanded){panel.addView(undo,cell());panel.addView(redo,cell());}
        panel.addView(toggle,cell());
        toggle.kind=expanded?"ChevronUp":"ChevronDown";
        toggle.setContentDescription(expanded?a.tr("Collapse tools; drag to move","تصغير الأدوات؛ اسحب للتحريك"):
                a.tr("Expand tools; drag to move","توسيع الأدوات؛ اسحب للتحريك"));
        toggle.invalidate();
    }
    void mode(boolean split,boolean expanded){
        if(closed)return;
        boolean switchingPane=!initialized||this.split!=split;
        boolean changed=switchingPane||this.expanded!=expanded;
        if(switchingPane){
            this.split=split;
            fx=a.prefs.getFloat(key()+".x",a.prefs.getBoolean("leftHanded",true)?0:1);
            fy=a.prefs.getFloat(key()+".y",split?1:a.prefs.getBoolean("toolbarBottom",false)?1:0);
        }
        boolean animate=initialized&&changed&&UiPerformance.motion(a);
        this.expanded=expanded;
        initialized=true;
        if(changed){arrange(scrollEssentials);scroll.scrollTo(0,0);}
        refresh();
        if(animate){
            panel.animate().cancel();
            panel.setAlpha(.87f);
            panel.animate().alpha(1).setDuration(UiPerformance.duration(a,120)).start();
        }else if(changed){panel.animate().cancel();panel.setAlpha(1);}
    }
    String key(){return split?"midnight.splitToolbar":"midnight.toolbar";}
    void toggle(){if(split){a.toolsExpanded=!expanded;a.updateSplitChrome();}else{mode(false,!expanded);}}
    void refresh(){if(a.ink==null||a.toolIcons.isEmpty())return;int shortcut=a.prefs.getInt("creative.shortcut",0);creativeShortcut.setVisibility(shortcut==0?View.GONE:View.VISIBLE);creativeShortcut.kind=new String[]{"star","tape","reference","elements","fit","link","play","gesture","mic","math","recognize"}[Math.max(0,Math.min(10,shortcut))];creativeShortcut.setContentDescription(IconRegistry.label("QuickRadial",a.tr("Creative tool shortcut","اختصار الأداة الإبداعية")));creativeShortcut.invalidate();int pin=a.prefs.getInt("tools.pin",-1);toolPin.setVisibility(pin<0||ToolCenter.hasEditorControl(pin)||pin==shortcutTool(shortcut)?View.GONE:View.VISIBLE);if(pin>=0){toolPin.kind=ToolCenter.ITEMS[ToolCenter.clamp(pin)][2];toolPin.setContentDescription(ToolCenter.name(a,ToolCenter.clamp(pin)));toolPin.invalidate();}int index=Math.max(0,Math.min(a.toolIcons.size()-1,a.activeTool));int slot=a.activePenSlot();
        updatePenIcon(active,0);
        updatePenIcon(secondPen,1);
        highlighter.nib=2;
        highlighter.inkColor=index==2&&slot<0?a.ink.color:a.prefs.getInt("pen.2.color",0xffffcc00);
        boolean selectedLasso=a.ink.lassoMode||a.smartSelection.active(a.ink);
        setSelected(active,!selectedLasso&&slot==0);
        setSelected(secondPen,!selectedLasso&&slot==1);
        setSelected(highlighter,!selectedLasso&&slot<0&&index==2);
        setSelected(eraser,!selectedLasso&&index==3);
        setSelected(lasso,selectedLasso);
        for(int i=0;i<3;i++){
            QuickSlot sample=colors[i];
            sample.color=a.quickColor(i);
            sample.chosen=index!=3&&(sample.color&0xffffff)==(a.ink.color&0xffffff);
            sample.setSelected(sample.chosen);
            sample.setEnabled(index!=3);
            sample.setAlpha(index==3?.45f:1);
            sample.setContentDescription(a.tr("Pinned color ","اللون المثبت ")+(i+1)+String.format(" #%06X",sample.color&0xffffff));
            sample.invalidate();
        }
        history();
        position(false);
    }
    private static int shortcutTool(int preference){
        return new int[]{-1,12,16,10,26,21,25,19,14,13,20}[Math.max(0,Math.min(10,preference))];
    }
    private void updatePenIcon(Design.Icon icon,int slot) {
        PenProfile pen=PenProfile.toolbar(a.prefs,slot);
        int brush=pen.brush;
        icon.kind=a.toolIcons.get(brush).kind;
        icon.nib=brush;
        icon.inkColor=pen.color;
        icon.setContentDescription((slot==0?a.tr("Pen 1","القلم الأول"):a.tr("Pen 2","القلم الثاني"))
                +" · "+a.penNames()[brush]);
        icon.invalidate();
    }
    void history() {
        if(a.ink==null)return;
        boolean canUndo=a.ink.undoHistory.weight()>0,canRedo=a.ink.redoHistory.weight()>0;
        setHistoryEnabled(undo,canUndo);
        setHistoryEnabled(redo,canRedo);
    }
    private void setHistoryEnabled(Design.Icon icon,boolean enabled) {
        icon.setEnabled(enabled);
        icon.setAlpha(enabled?1:.38f);
    }
    void setSelected(Design.Icon v,boolean selected){
        if(v.isSelected()!=selected){
            v.setSelected(selected);
            boolean translucent=a.surface.mode!=GlassMode.SOLID;
            int fill=selected?(translucent?(a.design.accent&0xffffff)|0x26000000:a.design.accentSoft):0;
            int rim=selected&&translucent?(a.design.accent&0xffffff)|0x29000000:0;
            v.setBackground(new android.graphics.drawable.InsetDrawable(
                Design.interactive(fill,rim,a.dp(8),a.design.accent),a.dp(4)));
        }
        v.tint=selected?a.design.accent:a.design.text;
        v.invalidate();
    }
    View anchor(){
        int slot=a.activePenSlot();
        if(expanded&&a.ink.lassoMode)return lasso;
        if(slot>=0)return slot==0?active:secondPen;
        if(a.activeTool==2)return highlighter;
        return a.activeTool==3?eraser:active;
    }
    Rect bounds(){int[] host=new int[2],origin=new int[2];View area=split&&a.ink!=null?a.ink:a.workspace.host;area.getLocationOnScreen(host);surface.getLocationOnScreen(origin);int x=host[0]-origin[0],y=host[1]-origin[1];Rect r=new Rect(x,y,x+area.getWidth(),y+area.getHeight());if(r.width()<=0||r.height()<=0)return new Rect();r.inset(a.dp(8),a.dp(8));if(a.immersive!=null&&!a.fullScreen&&r.height()>a.dp(120)){int top=(int)(a.immersive.titleLayer.getY()+a.dp(56));if(top>r.top&&top<r.bottom-a.dp(52))r.top=top;}return r;}
    void position(boolean snap) {
        if(closed||surface.getWidth()<=0||a.workspace==null)return;
        Rect b=bounds();
        int width=a.dp(WIDTH),unit=a.dp(44),padding=a.dp(INSET)*2;
        if(!initialized||b.width()<width||b.height()<unit)return;
        int primary=4*unit+2*a.dp(31);
        int actionHeight=Math.min(unit,Math.max(1,(b.height()-padding)/(expanded?4:2)));
        int fixed=actionHeight*(expanded?3:1);
        int secondary=0;
        if(expanded)for(int i=0;i<extras.getChildCount();i++)
            if(extras.getChildAt(i).getVisibility()==View.VISIBLE)secondary+=unit;
        boolean shortViewport=b.height()<padding+fixed+primary+(expanded?unit:0);
        if(shortViewport!=scrollEssentials)arrange(shortViewport);
        for(View action:new View[]{toggle,undo,redo}){
            if(action.getParent()!=panel)continue;
            ViewGroup.LayoutParams params=action.getLayoutParams();
            if(params.height!=actionHeight){
                params.height=actionHeight;
                action.setLayoutParams(params);
            }
        }
        int height=Math.min(b.height(),padding+fixed+primary+secondary);
        if(width!=lastWidth||height!=lastHeight){
            lastWidth=width;lastHeight=height;
            FrameLayout.LayoutParams params=(FrameLayout.LayoutParams)panel.getLayoutParams();
            params.width=width;params.height=height;panel.setLayoutParams(params);
        }
        place(snap);
    }
    void place(boolean snap){if(closed||lastWidth<=0||lastHeight<=0)return;Rect b=bounds();if(b.width()<lastWidth||b.height()<lastHeight)return;float x=FloatingToolbarBounds.place(fx,b.left,b.right,lastWidth),y=FloatingToolbarBounds.clamp(FloatingToolbarBounds.place(fy,b.top,b.bottom,anchorHeight(b)),b.top,b.bottom-lastHeight);if(split&&a.workspace.divider!=null&&a.workspace.divider.isShown()){int[] origin=new int[2],divider=new int[2];surface.getLocationOnScreen(origin);a.workspace.divider.getLocationOnScreen(divider);int dx=divider[0]-origin[0],dy=divider[1]-origin[1];Rect d=new Rect(dx,dy,dx+a.workspace.divider.getWidth(),dy+a.workspace.divider.getHeight());if(a.workspace.host.getOrientation()==LinearLayout.HORIZONTAL)x=FloatingToolbarBounds.avoidDivider(x,lastWidth,b.left,b.right,d.left-a.dp(2),d.right+a.dp(2));else y=FloatingToolbarBounds.avoidDivider(y,lastHeight,b.top,b.bottom,d.top-a.dp(2),d.bottom+a.dp(2));}movePanel(x,y);a.smartSelection.dock.position();if(a.immersive!=null)a.immersive.place();if(snap)remember();}
    void drag(View view,boolean tap){view.setOnTouchListener(new View.OnTouchListener(){float downX,downY,startX,startY;boolean moved;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:downX=e.getRawX();downY=e.getRawY();startX=panel.getX();startY=panel.getY();moved=false;dragging=true;if(v.getParent()!=null)v.getParent().requestDisallowInterceptTouchEvent(true);return true;case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-downX,dy=e.getRawY()-downY;if(Math.hypot(dx,dy)>a.dp(7))moved=true;if(moved){Rect b=bounds();movePanel(FloatingToolbarBounds.clamp(startX+dx,b.left,b.right-lastWidth),FloatingToolbarBounds.clamp(startY+dy,b.top,b.bottom-lastHeight));a.smartSelection.dock.position();if(a.immersive!=null)a.immersive.place();}return true;case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:dragging=false;if(v.getParent()!=null)v.getParent().requestDisallowInterceptTouchEvent(false);if(moved){remember();place(false);}else if(tap&&e.getActionMasked()==MotionEvent.ACTION_UP)v.performClick();return true;default:return true;}}});}
    private void movePanel(float x,float y){
        if(panel.getX()==x&&panel.getY()==y)return;
        panel.setX(x);panel.setY(y);
    }
    private int anchorHeight(Rect bounds){return Math.min(bounds.height(),a.dp(INSET)*2+5*a.dp(44)+2*a.dp(31));}
    void remember(){Rect b=bounds();fx=FloatingToolbarBounds.fraction(panel.getX(),b.left,b.right,lastWidth);fy=FloatingToolbarBounds.fraction(panel.getY(),b.top,b.bottom,anchorHeight(b));a.prefs.edit().putFloat(key()+".x",fx).putFloat(key()+".y",fy).apply();}
    void showBeside(PopupWindow popup){showBeside(popup,-1);}
    void showBeside(PopupWindow popup,int slot){a.palmGuard.protect(popup);if(android.os.Build.VERSION.SDK_INT>=29)popup.setTouchModal(false);Rect b=new Rect();surface.getWindowVisibleDisplayFrame(b);int[] xy=new int[2];panel.getLocationOnScreen(xy);int gap=a.dp(8),left=xy[0]-b.left,right=b.right-xy[0]-panel.getWidth();int available=Math.max(left,right)-gap;if(available>=a.dp(200))popup.setWidth(Math.min(popup.getWidth(),available));int x=right>=left?xy[0]+panel.getWidth()+gap:xy[0]-popup.getWidth()-gap;View anchor=slot==0?active:slot==1?secondPen:panel;if(!anchor.isShown())anchor=panel;int[] anchorAt=new int[2];anchor.getLocationOnScreen(anchorAt);int y=Math.max(b.top,Math.min(anchorAt[1],b.bottom-popup.getHeight()));int[] win=new int[2];surface.getLocationInWindow(win);int[] screen=new int[2];surface.getLocationOnScreen(screen);popup.showAtLocation(surface,Gravity.TOP|Gravity.LEFT,Math.max(b.left,Math.min(x,b.right-popup.getWidth()))-screen[0]+win[0],y-screen[1]+win[1]);if(slot>=0){UiPerformance.anchored(a,popup.getContentView(),anchor);}}
    void close(){closed=true;panel.animate().cancel();surface.removeOnLayoutChangeListener(geometry);panel.removeOnLayoutChangeListener(geometry);if(a.workspace!=null)a.workspace.host.removeOnLayoutChangeListener(geometry);panel.removeAllViews();surface.removeView(panel);}
}
