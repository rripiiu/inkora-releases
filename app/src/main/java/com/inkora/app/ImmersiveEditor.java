package com.inkora.app;

import android.app.Dialog;

import android.graphics.*;
import android.view.*;
import android.widget.*;
import com.inkora.ink.*;
import java.io.File;
import java.util.*;

/** All editor chrome lives on the surface, never in the weighted document layout. */
final class ImmersiveEditor {
    final MainActivity a;final FrameLayout surface;final LinearLayout nav;final Design.Icon collapsed,switcher,navLock;
    final TextView status,documentTitle,pageIndicator;
    final EditorTitleLayer titleLayer;
    private PopupWindow headerPopup;
    private Dialog headerDialog;
    private android.animation.ValueAnimator headerMotion;
    private float headerFraction=1f;
    private boolean headerOpen=true,shownCanvas;
    private final Runnable placeHeaderAfterLayout=this::placeHeaderInHost;
    private int shownPage=-1,shownPageCount=-1;
    private final Runnable collapseHeader=()->setHeaderOpen(false);final View.OnLayoutChangeListener geometry;final View host;
    View documents,title,restore,pagePanel;boolean expanded,closed,dragging;float fx,fy;String lastDocument="";
    Integer lastLock;final IdentityHashMap<View,Integer> focusStates=new IdentityHashMap<>();
    int navWidth,navHeight;final int edge;
    ImmersiveEditor(MainActivity a){
        this.a=a;surface=a.surface;host=a.workspace.host;edge=a.dp(8);
        a.editorUndo=button("UndoArc",t("Undo","تراجع"),()->a.ink.undo());a.editorRedo=button("RedoArc",t("Redo","إعادة"),()->a.ink.redo());
        a.editorLectureIcon=button("Mic",t("Audio recording","التسجيل الصوتي"),()->a.intelligence.lectureMenu());
        a.editorSplitIcon=button("SplitTwo",t("Split View","العرض المقسّم"),()->a.splitMenu());
        switcher=button("TabStack",t("Documents","المستندات"),this::toggleDocuments);
        Design.Icon back=button(a.arabic?"next":"back",t("Back to library","العودة إلى المكتبة"),a::library);
        documentTitle=a.heading(a.book.title,16);documentTitle.setSingleLine();
        documentTitle.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);documentTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        documentTitle.setOnClickListener(v->toggleDocuments());
        pageIndicator=a.muted("",13);pageIndicator.setGravity(Gravity.CENTER);
        pageIndicator.setTextColor(a.design.text);pageIndicator.setSingleLine(true);
        pageIndicator.setTypeface(Typeface.MONOSPACE);pageIndicator.setTextDirection(View.TEXT_DIRECTION_LTR);
        pageIndicator.setOnClickListener(v->a.pages());
        Design.Icon more=button("Ellipsis",t("More options","خيارات إضافية"),()->{});
        more.setOnClickListener(v->FluidMenus.show(a,more,t("Editor","المحرر"),new String[]{
            t("Split View","العرض المقسّم"),t("Export PDF","تصدير PDF"),t("Full screen","ملء الشاشة"),
            t("Editor settings and tools","إعدادات وأدوات المحرر")
        },i->{switch(i){case 0:a.splitMenu();break;case 1:a.exportPicker();break;
            case 2:a.toggleFullScreen();break;default:a.editorMenu(more);}}));
        navLock=button("LockKeyholeOpen",t("Page lock","قفل الصفحة"),()->{});
        a.lock=navLock;
        a.bindPageLock(navLock,()->{});
        LinearLayout pageControls=a.horizontal();
        pageControls.addView(pageIndicator,new LinearLayout.LayoutParams(0,-1,1));
        pageControls.addView(navLock,cell());
        titleLayer=new EditorTitleLayer(a,back,documentTitle,more,pageControls);
        titleLayer.setLayoutDirection(a.arabic?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        surface.addView(titleLayer,new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,a.dp(48),Gravity.TOP|Gravity.LEFT));
        nav=a.horizontal();nav.setGravity(Gravity.CENTER_VERTICAL);nav.setBackground(Design.floating(a.design,a.dp(24)));nav.setElevation(a.dp(3));nav.setClickable(true);a.editorControls=nav;
        collapsed=button("ChevronDown",t("Expand navigation","توسيع التنقل"),()->setExpanded(true));gesture(collapsed,true,false);
        status=a.muted("",12);status.setGravity(Gravity.CENTER);status.setSingleLine(true);status.setContentDescription(t("Page and zoom; drag navigation","الصفحة والتكبير؛ اسحب شريط التنقل"));a.status=status;gesture(status,false,true);
        float[] defaults=defaultPosition(a);boolean remember=a.prefs.getBoolean("immersive.remember",true);fx=remember?a.prefs.getFloat("immersive.x",defaults[0]):defaults[0];fy=remember?a.prefs.getFloat("immersive.y",defaults[1]):defaults[1];
        surface.addView(nav,new FrameLayout.LayoutParams(a.dp(48),a.dp(48),Gravity.TOP|Gravity.LEFT));buildNavigation();
        armHeader();
        geometry=(v,l,t,r,b,ol,ot,or,ob)->{if(!closed)place();};host.addOnLayoutChangeListener(geometry);surface.addOnLayoutChangeListener(geometry);refresh();surface.post(this::place);
    }
    static float[] defaultPosition(MainActivity a){int p=Math.max(0,Math.min(3,a.prefs.getInt("immersive.corner",a.prefs.getBoolean("leftHanded",false)?1:0)));return new float[]{(p&1)==0?0:1,p<2?0:1};}
    String t(String e,String ar){return a.tr(e,ar);}
    Design.Icon button(String glyph,String name,Runnable action){Design.Icon icon=a.icon(glyph,IconRegistry.label(glyph,name),action);icon.glyphScale=.9f;icon.setBackground(Design.interactive(android.graphics.Color.TRANSPARENT,0,a.dp(24),a.design.accent));return icon;}
    LinearLayout.LayoutParams cell(){return new LinearLayout.LayoutParams(a.dp(48),a.dp(48));}
    void buildNavigation(){
        if(status.getParent() instanceof ViewGroup)((ViewGroup)status.getParent()).removeView(status);
        nav.removeAllViews();if(!expanded){nav.addView(collapsed,cell());navWidth=a.dp(48);}
        else{LinearLayout row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.addView(button(a.arabic?"ChevronRight":"ChevronLeft",t("Previous page","الصفحة السابقة"),()->a.navigate(a.ink.viewport.state().page()-1)),cell());
            row.addView(status,new LinearLayout.LayoutParams(a.dp(104),a.dp(48)));
            row.addView(button("FitWidth",t("Page view","عرض الصفحة"),a::viewModes),cell());
            row.addView(button(a.arabic?"ChevronLeft":"ChevronRight",t("Next page","الصفحة التالية"),()->a.navigate(a.ink.viewport.state().page()+1)),cell());
            HorizontalScrollView sc=new HorizontalScrollView(a);sc.setHorizontalScrollBarEnabled(false);sc.addView(row);nav.addView(sc,new LinearLayout.LayoutParams(0,a.dp(48),1));
            nav.addView(button("ChevronsDown",t("Collapse navigation","تصغير التنقل"),()->setExpanded(false)),cell());navWidth=a.dp(296);}
        navHeight=a.dp(48);lastLock=null;refresh();place();
    }
    void setExpanded(boolean value){if(closed||expanded==value)return;expanded=value;buildNavigation();if(UiPerformance.motion(a)){nav.animate().cancel();nav.setAlpha(.72f);nav.animate().alpha(1).setDuration(UiPerformance.duration(a,140)).start();}}
    void refresh(){if(closed||a.ink==null)return;Viewport.State v=a.ink.viewport.state();String next=(a.book.infinite?t("Canvas","لوحة"):(a.book.presentation()?(a.book.slideAt(v.page())<0?t("Notes","ملاحظات"):(a.book.slideAt(v.page())+1)+" / "+a.book.slideCount()):(v.page()+1)+" / "+a.book.pages.size()))+"  ·  "+Math.round(v.scale()*100)+"%";if(!status.getText().toString().equals(next))status.setText(next);
        if(!documentTitle.getText().toString().equals(a.book.title))documentTitle.setText(a.book.title);
        updatePage(v.page());
        if(lastLock==null||lastLock!=v.locks()){
            lastLock=v.locks();
            a.updatePageLockIcon(navLock,a.ink.viewport);
        }
        a.refreshHeaderHistory();
    }
    void updatePage(int index){
        if(closed||a.book==null||index<0||index>=a.book.pages.size())return;
        if(shownPage!=index||shownPageCount!=a.book.pages.size()||shownCanvas!=a.book.infinite){
            shownPage=index;shownPageCount=a.book.pages.size();shownCanvas=a.book.infinite;
            String page=shownCanvas?t("Canvas","لوحة"):(index+1)+" / "+shownPageCount;
            pageIndicator.setText(page);
            pageIndicator.setContentDescription(t("Page ","صفحة ")+page);
        }
    }
    private boolean headerBusy(){
        return headerPopup!=null||headerDialog!=null||documents!=null||pagePanel!=null;
    }
    private void armHeader(){
        surface.removeCallbacks(collapseHeader);
        if(!closed&&!a.fullScreen&&a.book!=null&&!a.book.infinite&&headerOpen&&headerMotion==null&&headerFraction==1f&&!headerBusy())
            surface.postDelayed(collapseHeader,HeaderRevealGesture.VISIBLE_MS);
    }
    private void cancelHeaderMotion(){
        if(headerMotion!=null){android.animation.ValueAnimator motion=headerMotion;headerMotion=null;motion.cancel();}
    }
    void revealForEarlierPages(){
        if(!headerOpen&&!closed&&!a.fullScreen)setHeaderOpen(true);
    }
    private void setHeaderOpen(boolean open){
        if(closed||a.book==null||a.fullScreen||!open&&(headerBusy()||a.book.infinite))return;
        surface.removeCallbacks(collapseHeader);
        float end=open?1f:0f;
        if(headerOpen==open&&(headerMotion!=null||headerFraction==end)){
            if(open)armHeader();
            return;
        }
        headerOpen=open;cancelHeaderMotion();
        titleLayer.interactive(false);
        if(!UiPerformance.motion(a)||headerFraction==end){finishHeader(end);return;}
        android.animation.ValueAnimator animation=android.animation.ValueAnimator.ofFloat(headerFraction,end);
        headerMotion=animation;
        animation.setDuration(HeaderBubbleMotion.remainingDuration(headerFraction,end));
        animation.setInterpolator(HeaderBubbleMotion::ease);
        animation.addUpdateListener(value->{headerFraction=(float)value.getAnimatedValue();titleLayer.frame(headerFraction);});
        animation.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator value){
                if(headerMotion==animation){headerMotion=null;finishHeader(end);}
            }
        });
        animation.start();
    }
    private void finishHeader(float end){
        headerFraction=end;
        titleLayer.frame(end);
        titleLayer.interactive(headerOpen);
        if(headerOpen)armHeader();
    }
    private void placeHeaderInHost(){
        if(!closed&&host.getWidth()>0)placeHeader(area(host));
    }
    private void placeHeader(Rect bounds){
        // Opening asynchronously can place the overlay during the host's layout pass.
        // Set its width after that pass so the overlay is measured against valid bounds.
        if(surface.isInLayout()){
            surface.removeCallbacks(placeHeaderAfterLayout);
            surface.post(placeHeaderAfterLayout);
            return;
        }
        int available=bounds.width();
        if(available<=0)return;
        int digits=Math.max(1,String.valueOf(a.book==null?1:a.book.pages.size()).length());
        float sample=pageIndicator.getPaint().measureText("0")*digits*2+pageIndicator.getPaint().measureText(" / ");
        int compact=Math.min(available,Math.max(a.dp(114),(int)Math.ceil(sample)+a.dp(68)));
        int travel=Math.min(a.dp(72),available/4);
        int expandedWidth=available<a.dp(550)?available:
            Math.max(a.dp(510),Math.min(a.dp(760),Math.round(available*.63f)));
        int width=Math.max(compact,HeaderBubbleMotion.expandedWidth(available,expandedWidth,
            a.dp(760),travel));
        ViewGroup.LayoutParams params=titleLayer.getLayoutParams();
        if(params.width!=available){params.width=available;titleLayer.setLayoutParams(params);}
        if(titleLayer.getX()!=bounds.left||titleLayer.getY()!=bounds.top){
            titleLayer.setX(bounds.left);titleLayer.setY(bounds.top);
            if(a.surface.mode!=GlassMode.SOLID)titleLayer.invalidate();
        }
        titleLayer.size(width,compact);titleLayer.frame(headerFraction);
    }
    boolean headerMenuAnchor(View anchor){
        for(View view=anchor;view!=null;view=view.getParent() instanceof View?(View)view.getParent():null)
            if(view==titleLayer)return true;
        return false;
    }
    void holdFor(PopupWindow popup,View anchor){
        headerPopup=popup;surface.removeCallbacks(collapseHeader);
        popup.setOnDismissListener(()->{
            if(a.penPopup==popup)a.penPopup=null;
            if(headerPopup==popup){headerPopup=null;armHeader();}
            if(anchor.isAttachedToWindow())anchor.requestFocus();
        });
    }
    void holdFor(Dialog dialog){
        headerDialog=dialog;surface.removeCallbacks(collapseHeader);
        dialog.setOnDismissListener(d->{if(headerDialog==dialog){headerDialog=null;armHeader();}});
    }
    Rect area(View v){int[] at=new int[2],root=new int[2];v.getLocationOnScreen(at);surface.getLocationOnScreen(root);int x=at[0]-root[0],y=at[1]-root[1];return new Rect(x+edge,y+edge,x+v.getWidth()-edge,y+v.getHeight()-edge);}
    int[] rect(View view){
        int x=Math.round(view.getX()),y=Math.round(view.getY());
        return new int[]{x,y,x+view.getWidth(),y+view.getHeight()};
    }
    Rect activeArea(){Rect r=area(a.ink==null?host:a.ink);if(r.width()<a.dp(90)||r.height()<a.dp(90))r=area(host);return r;}
    void place(){
        if(closed||host.getWidth()<=0||host.getHeight()<=0)return;Rect bounds=area(host);if(bounds.width()<=0||bounds.height()<=0)return;
        placeHeader(bounds);
        if(dragging)return;Rect pane=activeArea();int width=Math.min(navWidth,pane.width());if(expanded&&width<a.dp(220)){pane=bounds;width=Math.min(navWidth,pane.width());}if(width<=0)return;
        FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)nav.getLayoutParams();if(p.width!=width||p.height!=navHeight){p.width=width;p.height=navHeight;nav.setLayoutParams(p);}
        ArrayList<int[]> obstacles=new ArrayList<>();if(!a.fullScreen)obstacles.add(new int[]{bounds.left,bounds.top,bounds.right,bounds.top+a.dp(48)});
        if(a.floatingTools!=null&&a.floatingTools.panel.getVisibility()==View.VISIBLE)obstacles.add(rect(a.floatingTools.panel));if(a.smartSelection.dock.showing()&&a.smartSelection.dock.panel.isShown())obstacles.add(rect(a.smartSelection.dock.panel));
        int[] pos=ImmersiveGeometry.place(pane.left,pane.top,pane.right,pane.bottom,width,navHeight,fx,fy,edge,obstacles.toArray(new int[0][]));nav.setX(pos[0]);nav.setY(pos[1]);
        if(documents!=null)positionDocuments();if(pagePanel!=null)positionPages();if(title!=null)positionTitle();if(restore!=null){restore.setX(bounds.left);restore.setY(bounds.top);}
    }
    void gesture(View v,boolean lockGesture,boolean moveOnly){v.setOnTouchListener(new View.OnTouchListener(){final SmartLockGesture g=new SmartLockGesture(ViewConfiguration.get(a).getScaledTouchSlop(),ViewConfiguration.getLongPressTimeout());float sx,sy,x,y;int pointer=-1;public boolean onTouch(View view,MotionEvent e){int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){pointer=e.getPointerId(0);sx=e.getRawX();sy=e.getRawY();x=nav.getX();y=nav.getY();g.down(sx,sy,e.getEventTime());if(view.getParent()!=null)view.getParent().requestDisallowInterceptTouchEvent(true);return true;}if(action==MotionEvent.ACTION_POINTER_DOWN||action==MotionEvent.ACTION_CANCEL){g.cancel();pointer=-1;dragging=false;if(view.getParent()!=null)view.getParent().requestDisallowInterceptTouchEvent(false);place();return true;}if(pointer<0)return true;if(action==MotionEvent.ACTION_MOVE&&g.move(e.getRawX(),e.getRawY())){dragging=true;Rect r=activeArea();if(expanded&&nav.getWidth()>r.width())r=area(host);nav.setX(ImmersiveGeometry.clamp(x+e.getRawX()-sx,r.left,r.right-nav.getWidth()));nav.setY(ImmersiveGeometry.clamp(y+e.getRawY()-sy,r.top,r.bottom-navHeight));return true;}if(action==MotionEvent.ACTION_UP){int result=g.up(e.getRawX(),e.getRawY(),e.getEventTime());pointer=-1;dragging=false;if(view.getParent()!=null)view.getParent().requestDisallowInterceptTouchEvent(false);if(result==SmartLockGesture.DRAG){Rect r=activeArea();if(expanded&&nav.getWidth()>r.width())r=area(host);fx=ImmersiveGeometry.snap(ImmersiveGeometry.fraction(nav.getX(),r.left,r.right,nav.getWidth()));fy=ImmersiveGeometry.snap(ImmersiveGeometry.fraction(nav.getY(),r.top,r.bottom,navHeight));if(a.prefs.getBoolean("immersive.remember",true))a.prefs.edit().putFloat("immersive.x",fx).putFloat("immersive.y",fy).apply();place();}else if(lockGesture&&result==SmartLockGesture.TAP)view.performClick();return true;}return true;}});}
    void writing(){if(closed)return;if(a.prefs.getBoolean("immersive.autoCollapse",true))setExpanded(false);dismissDocuments();if(!pagesPinned)dismissPages();dismissTitle();if(a.smartSelection.source==null)a.smartSelection.removeBubble();if(a.penPopup!=null&&a.penPopup.isShowing())a.penPopup.dismiss();if(a.smartSelection.dock.showing()&&!a.smartSelection.dock.pinned)a.smartSelection.dock.close();}
    void documentChanged(){if(a.book==null)return;titleLayer.title.refresh();String id=a.book.id;if(!lastDocument.equals(id)){presentationMode=false;lastDocument=id;shownPage=-1;updatePage(a.ink.viewport.state().page());dismissDocuments();dismissPages();setHeaderOpen(true);}else if(documents!=null)showDocuments();}
    void showTitle(){dismissTitle();TextView label=a.label(a.book.title,13);label.setGravity(Gravity.CENTER);label.setSingleLine(true);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setPadding(a.dp(12),0,a.dp(12),0);label.setBackground(Design.popup(a.design,a.dp(18)));title=label;surface.addView(label,new FrameLayout.LayoutParams(Math.min(a.dp(260),Math.max(a.dp(120),host.getWidth()/2)),a.dp(36)));positionTitle();if(UiPerformance.motion(a)){label.setAlpha(.4f);label.animate().alpha(1).setDuration(140).start();}label.postDelayed(()->{if(title==label)dismissTitle();},2000);}
    void positionTitle(){if(title==null)return;Rect r=area(host);if(r.width()<=0)return;int width=Math.min(a.dp(260),r.width());ViewGroup.LayoutParams lp=title.getLayoutParams();if(lp.width!=width){lp.width=width;title.setLayoutParams(lp);}int[] pos=ImmersiveGeometry.place(r.left,r.top,r.right,r.bottom,width,a.dp(36),.5f,0,edge,new int[][]{titleLayer.bubbleBounds(),rect(nav)});title.setX(pos[0]);title.setY(pos[1]);}
    void dismissTitle(){if(title!=null)surface.removeView(title);title=null;}
    void toggleDocuments(){dismissPages();if(documents!=null)dismissDocuments();else showDocuments();}
    void showDocuments(){dismissDocuments();dismissPages();dismissTitle();if(a.smartSelection.dock.showing()&&!a.smartSelection.dock.pinned)a.smartSelection.dock.close();LinearLayout panel=a.vertical();panel.setPadding(edge,edge,edge,edge);panel.setBackground(Design.popup(a.design,a.dp(20)));panel.setElevation(a.dp(6));panel.setClickable(true);TextView header=a.heading(t("Documents","المستندات"),17);panel.addView(header,new LinearLayout.LayoutParams(-1,a.dp(40)));
        ScrollView scroll=new ScrollView(a);LinearLayout rows=a.vertical();scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        for(String id:a.openTabIds()){final boolean active=a.book!=null&&id.equals(a.book.id);Notebook doc=null;if(a.workspace!=null){if(a.workspace.left.book.id.equals(id))doc=a.workspace.left.book;else if(a.workspace.right!=null&&a.workspace.right.book.id.equals(id))doc=a.workspace.right.book;}if(doc==null)for(Notebook n:a.libraryCache)if(n.id.equals(id)){doc=n;break;}final Notebook preview=doc;
            LinearLayout row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(a.dp(4),a.dp(2),a.dp(4),a.dp(2));row.setBackground(Design.interactive(active?a.design.accentSoft:a.design.secondary,active?a.design.accent:a.design.border,a.dp(12),a.design.accent));
            View thumb=new View(a){final Paint paint=new Paint(3);protected void onDraw(Canvas c){Bitmap b=preview==null||a.noteLock.locked(id)?null:preview.pdf.isEmpty()?a.thumbnails.notebook(a,preview,this):a.thumbnails.get(new File(a.directory,preview.pdf),this);paint.setColor(a.design.surface);c.drawRoundRect(0,0,getWidth(),getHeight(),a.dp(4),a.dp(4),paint);if(b!=null){float s=Math.min((float)getWidth()/b.getWidth(),(float)getHeight()/b.getHeight());float w=b.getWidth()*s,h=b.getHeight()*s;c.drawBitmap(b,null,new RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2),paint);}else{paint.setColor(a.design.muted);paint.setTextSize(a.dp(10));c.drawText(a.prefs.getBoolean("tab.pdf."+id,false)?"PDF":"INK",a.dp(4),getHeight()/2f,paint);}}};row.addView(thumb,new LinearLayout.LayoutParams(a.dp(42),a.dp(48)));
            LinearLayout text=a.vertical();text.setPadding(edge,0,0,0);String name=active?a.book.title:a.prefs.getString("tab.title."+id,t("Document","مستند"));TextView label=a.label(name,13);label.setMaxLines(2);label.setEllipsize(android.text.TextUtils.TruncateAt.END);text.addView(label);int count=preview!=null?preview.pages.size():a.prefs.getInt("tab.pages."+id,0);String type=a.prefs.getBoolean("tab.pptx."+id,false)?"PPTX":a.prefs.getBoolean("tab.pdf."+id,false)?"PDF":a.prefs.getBoolean("tab.infinite."+id,false)?t("Canvas","لوحة"):t("Notebook","دفتر");text.addView(a.muted(type+(count>0?" · "+count+" "+t("pages","صفحات"):"")+(active?" · ✓":""),11));row.addView(text,new LinearLayout.LayoutParams(0,-2,1));Design.Icon close=button("X",t("Close document","إغلاق المستند")+" "+name,()->{dismissDocuments();a.closeTab(id);});row.addView(close,cell());row.setOnClickListener(v->{dismissDocuments();a.switchTab(id);});row.setOnLongClickListener(v->{ArrayList<String> tabs=a.openTabIds();int p=tabs.indexOf(id);if(p>0){Collections.swap(tabs,p,p-1);a.prefs.edit().putString("document.tabs",String.join(",",tabs)).apply();showDocuments();}return true;});LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=a.dp(6);rows.addView(row,rp);}
        panel.addView(a.button(t("Open another document","فتح مستند آخر"),()->{dismissDocuments();a.library();}));documents=panel;surface.removeCallbacks(collapseHeader);Rect r=area(host);int width=Math.max(1,Math.min(a.dp(340),r.width()));int height=Math.min(Math.max(a.dp(180),a.dp(118)+a.openTabIds().size()*a.dp(58)),Math.max(1,r.height()-a.dp(58)));surface.addView(panel,new FrameLayout.LayoutParams(width,height));positionDocuments();if(UiPerformance.motion(a)){panel.setAlpha(.65f);panel.animate().alpha(1).setDuration(140).start();}}
    void positionDocuments(){if(documents==null)return;Rect r=area(host);if(r.width()<=0||r.height()<=0)return;ViewGroup.LayoutParams p=documents.getLayoutParams();int w=Math.min(a.dp(340),r.width()),h=Math.min(p.height,Math.max(1,r.height()-a.dp(56)));if(p.width!=w||p.height!=h){p.width=w;p.height=h;documents.setLayoutParams(p);}ArrayList<int[]> obs=new ArrayList<>();obs.add(titleLayer.bubbleBounds());obs.add(rect(nav));if(a.floatingTools!=null&&a.floatingTools.panel.isShown())obs.add(rect(a.floatingTools.panel));int[] pos=ImmersiveGeometry.place(r.left,r.top,r.right,r.bottom,w,h,1,0,edge,obs.toArray(new int[0][]));documents.setX(pos[0]);documents.setY(pos[1]);}
    void dismissDocuments(){if(documents!=null){surface.removeView(documents);documents=null;armHeader();}}
    boolean presentationMode; boolean pagesPinned,pageEditing; void dismissPages(){if(pagePanel!=null){surface.removeView(pagePanel);pagePanel=null;armHeader();}}
    void showPages(){
        if(a.book==null||a.ink==null||a.book.infinite)return;dismissPages();dismissDocuments();dismissTitle();final Notebook book=a.book;final InkView ink=a.ink;
        if(!PageArrangement.allowed(a))pageEditing=false;
        LinearLayout box=a.vertical();box.setPadding(edge,edge,edge,edge);box.setBackground(Design.popup(a.design,a.dp(20)));box.setElevation(a.dp(6));box.setClickable(true);
        LinearLayout header=a.horizontal();header.setGravity(Gravity.CENTER_VERTICAL);header.addView(a.heading(book.presentation()?t("Slides","الشرائح")+" ("+book.slideCount()+")":t("Pages","الصفحات"),17),new LinearLayout.LayoutParams(0,a.dp(48),1));header.addView(button(pagesPinned?"PinOff":"Pin",t("Pin navigator","تثبيت المتصفح"),()->{pagesPinned=!pagesPinned;showPages();}),cell());header.addView(button("X",t("Close pages","إغلاق الصفحات"),()->{pagesPinned=false;dismissPages();}),cell());box.addView(header);
        if(book.presentation())box.addView(a.button(t("Lecture notes","ملاحظات المحاضرة"),()->{dismissPages();a.presentationNotes();}));
        if(PageArrangement.allowed(a)){
            LinearLayout actions=a.horizontal();
            actions.addView(a.button(pageEditing?t("Done","تم"):t("Edit","تحرير"),()->{pageEditing=!pageEditing;showPages();}),new LinearLayout.LayoutParams(0,-2,1));
            actions.addView(a.button(t("+ Page","+ صفحة"),()->PageArrangement.templates(a,true,this::showPages)),new LinearLayout.LayoutParams(0,-2,1));
            actions.addView(a.button(t("Template","قالب"),()->PageArrangement.templates(a,false,this::showPages)),new LinearLayout.LayoutParams(0,-2,1));
            for(int i=1;i<actions.getChildCount();i++){
                LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)actions.getChildAt(i).getLayoutParams();
                lp.setMarginStart(a.dp(FluidLayout.GAP));
            }
            box.addView(actions,HigControls.spaced(a,-1,-2,true));
        }
        ListView list=new ListView(a);list.setDivider(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));list.setDividerHeight(a.dp(FluidLayout.GAP));list.setAdapter(new BaseAdapter(){public int getCount(){return book.pages.size();}public Object getItem(int i){return i;}public long getItemId(int i){return i;}public View getView(int p,View old,ViewGroup parent){LinearLayout row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(edge,a.dp(4),edge,a.dp(4));row.setBackground(Design.rounded(p==ink.viewport.state().page()?a.design.accentSoft:a.design.secondary,a.design.border,a.dp(12)));
            View thumb=new View(a){final Paint paint=new Paint(3);protected void onDraw(Canvas c){if(!book.pdf.isEmpty()){Bitmap b=a.thumbnails.pdfPage(new File(a.directory,book.pdf),p,this);if(b!=null){float scale=Math.min((float)getWidth()/b.getWidth(),(float)getHeight()/b.getHeight());float w=b.getWidth()*scale,h=b.getHeight()*scale;c.drawBitmap(b,null,new RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2),paint);}return;}float scale=Math.min((float)getWidth()/book.paperWidth,(float)getHeight()/book.paperHeight);c.save();c.scale(scale,scale);int previous=ink.drawingPage;ink.drawingPage=p;try{ink.drawPaper(c,book.paperWidth,book.paperHeight);HighlighterLayer.committed(ink,c,book.pages.get(p),p);ink.drawTextObjects(c,p);}finally{ink.drawingPage=previous;c.restore();}}};row.addView(thumb,new LinearLayout.LayoutParams(a.dp(54),a.dp(70)));TextView label=a.label((p==ink.viewport.state().page()?"✓  ":"")+(book.presentation()?(book.slideAt(p)<0?t("Notes","ملاحظات"):t("Slide ","شريحة ")+(book.slideAt(p)+1)):t("Page ","صفحة ")+(p+1))+(book.bookmarked(p)?t(" · Bookmark"," · إشارة"):""),14);label.setPadding(edge,0,0,0);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));if(pageEditing&&PageArrangement.allowed(a)){
                String scope="page:"+book.id;
                TextView grip=a.button("≡",()->PageArrangement.actions(a,p,ImmersiveEditor.this::showPages));
                grip.setContentDescription(t("Reorder page","إعادة ترتيب الصفحة"));
                row.addView(grip,new LinearLayout.LayoutParams(a.dp(44),a.dp(48)));
                LibraryArrangement.grip(a,grip,scope,book.pageId(p));
                LibraryArrangement.target(row,scope,id->PageArrangement.move(a,book.pageIndex(id),p,ImmersiveEditor.this::showPages));
            }
            return row;}});
        list.setOnItemClickListener((parent,v,p,id)->{if(pageEditing){PageArrangement.actions(a,p,this::showPages);return;}if(!pagesPinned)dismissPages();if(a.ink==ink){a.navigate(p);if(pagesPinned)showPages();}});box.addView(list,new LinearLayout.LayoutParams(-1,0,1));pagePanel=box;surface.removeCallbacks(collapseHeader);Rect r=area(host);surface.addView(box,new FrameLayout.LayoutParams(Math.min(a.dp(280),r.width()),Math.min(a.dp(500),Math.max(a.dp(160),r.height()-a.dp(64)))));positionPages();list.setSelection(ink.viewport.state().page());
    }
    void positionPages(){if(pagePanel==null)return;Rect r=area(host);ViewGroup.LayoutParams p=pagePanel.getLayoutParams();int width=Math.min(p.width,r.width()),height=Math.min(p.height,r.height());int[] pos=ImmersiveGeometry.place(r.left,r.top,r.right,r.bottom,width,height,a.book!=null&&a.book.presentation()?1f:ImmersiveGeometry.fraction(nav.getX(),r.left,r.right,width),fy,edge,new int[][]{titleLayer.bubbleBounds(),rect(nav)});pagePanel.setX(pos[0]);pagePanel.setY(pos[1]);}
    void outside(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&pagePanel!=null&&!pagesPinned&&!contains(pagePanel,e.getRawX(),e.getRawY()))dismissPages();if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&documents!=null&&!contains(documents,e.getRawX(),e.getRawY())&&!titleLayer.containsOnScreen(e.getRawX(),e.getRawY()))dismissDocuments();}
    static boolean contains(View v,float x,float y){if(v==null||!v.isShown())return false;int[] loc=new int[2];v.getLocationOnScreen(loc);return x>=loc[0]&&x<loc[0]+v.getWidth()&&y>=loc[1]&&y<loc[1]+v.getHeight();}
    void focus(boolean value){surface.removeCallbacks(collapseHeader);cancelHeaderMotion();dismissDocuments();dismissPages();dismissTitle();if(restore!=null){surface.removeView(restore);restore=null;}if(value){a.smartSelection.dock.close();a.smartSelection.clear();a.creative.close();a.hideSelectionBar();if(a.penPopup!=null)a.penPopup.dismiss();if(a.calculator!=null)a.calculator.close();for(int i=0;i<surface.getChildCount();i++){View child=surface.getChildAt(i);if(child==a.root)continue;if(!focusStates.containsKey(child))focusStates.put(child,child.getVisibility());child.setVisibility(View.GONE);}}else{for(Map.Entry<View,Integer> entry:focusStates.entrySet())if(entry.getKey().getParent()==surface)entry.getKey().setVisibility(entry.getValue());focusStates.clear();titleLayer.setVisibility(View.VISIBLE);nav.setVisibility(View.VISIBLE);setHeaderOpen(true);if(a.floatingTools!=null)a.floatingTools.panel.setVisibility(View.VISIBLE);if(UiPerformance.motion(a)){for(View child:new View[]{titleLayer,nav}){child.setAlpha(.65f);child.animate().alpha(1).setDuration(UiPerformance.duration(a,140)).start();}}}if(value){Design.Icon exit=button("Minimize2",t("Restore tools","استعادة الأدوات"),a::toggleFullScreen);exit.setBackground(Design.interactive(a.design.surface,a.design.border,a.dp(12),a.design.accent));restore=exit;surface.addView(exit,new FrameLayout.LayoutParams(a.dp(48),a.dp(48)));}place();}
    void resetPosition(){float[] d=defaultPosition(a);fx=d[0];fy=d[1];a.prefs.edit().remove("immersive.x").remove("immersive.y").apply();place();}
    void close(){if(closed)return;closed=true;surface.removeCallbacks(collapseHeader);surface.removeCallbacks(placeHeaderAfterLayout);cancelHeaderMotion();dismissDocuments();dismissPages();dismissTitle();focusStates.clear();host.removeOnLayoutChangeListener(geometry);surface.removeOnLayoutChangeListener(geometry);titleLayer.closeGlass();surface.removeView(titleLayer);surface.removeView(nav);if(restore!=null)surface.removeView(restore);}
}
