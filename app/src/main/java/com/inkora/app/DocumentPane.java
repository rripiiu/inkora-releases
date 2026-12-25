package com.inkora.app;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import com.inkora.ink.Viewport;
import java.io.File;

/** One live canvas and one independently owned PDF renderer. */
final class DocumentPane {
    final MainActivity a; final Notebook book; final InkView ink; final CanvasEyedropper eyedropper; final LinearLayout panel,header;
    final TextView caption; Design.Icon previous,next,lockControl,fitControl,overflow; final PdfPageWindow pdf; boolean measuring;
    int lastW,lastH;
    int penSlot = -1; boolean fitted,closed,initialized;  private int decoration=-1; Integer modeOverride; Viewport.State lastSessionState;
    private final Runnable persistPosition = this::persistScrollPosition;

    private void persistScrollPosition() {
        if (closed) return;
        if (ink.inputInProgress()) {
            ink.postDelayed(persistPosition, 650);
            return;
        }
        a.savePane(this, true);
        if (a.workspace != null && a.workspace.split()
                && !ink.viewport.state().equals(lastSessionState)) a.workspace.remember();
    }

    private void scrollPositionChanged() {
        if (closed) return;
        if (a.ink == ink && a.immersive != null) a.immersive.updatePage(inkPage());
        ink.removeCallbacks(persistPosition);
        ink.postDelayed(persistPosition, 650);
    }

    DocumentPane(MainActivity a,Notebook book,Viewport viewport){this.a=a;this.book=book;lastW=book.viewW;lastH=book.viewH;fitted=book.fitted;panel=a.vertical();panel.setPadding(0,0,0,0);header=a.horizontal();caption=a.heading(book.title,13);caption.setSingleLine();caption.setEllipsize(android.text.TextUtils.TruncateAt.END);header.addView(caption,new LinearLayout.LayoutParams(0,a.dp(48),1));caption.setOnClickListener(v->a.activatePane(this));previous=a.icon("back",IconRegistry.label("ChevronLeft",a.tr("Previous page","السابق")),()->{a.activatePane(this);a.navigate(inkPage()-1);});next=a.icon("next",IconRegistry.label("ChevronRight",a.tr("Next page","التالي")),()->{a.activatePane(this);a.navigate(inkPage()+1);});lockControl=a.icon("LockKeyholeOpen",a.tr("Page lock","قفل الصفحة"),()->{});a.bindPageLock(lockControl,()->a.activatePane(this));a.updatePageLockIcon(lockControl,viewport);fitControl=a.icon("fit",a.tr("Pane view","عرض اللوحة"),()->{a.activatePane(this);a.viewModes();});overflow=a.icon("more",IconRegistry.label("Ellipsis",a.tr("Pane controls","أدوات اللوحة")),()->{a.activatePane(this);a.menu(IconRegistry.label("Ellipsis",a.tr("Pane controls","أدوات اللوحة")),new String[]{IconRegistry.label("ChevronLeft",a.tr("Previous page","السابق")),IconRegistry.label("ChevronRight",a.tr("Next page","التالي")),IconRegistry.label("Lock",a.tr("Canvas locks","أقفال اللوحة")),a.tr("Page view","عرض الصفحة")},i->{if(i==0)a.navigate(inkPage()-1);else if(i==1)a.navigate(inkPage()+1);else if(i==2)a.lockModes();else a.viewModes();});});header.addView(previous);header.addView(next);header.addView(lockControl);header.addView(fitControl);header.addView(overflow);overflow.setVisibility(View.GONE);header.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{boolean compact=r-l<a.dp(330);for(View control:new View[]{previous,next,lockControl,fitControl})control.setVisibility(compact?View.GONE:View.VISIBLE);overflow.setVisibility(compact?View.VISIBLE:View.GONE);});header.setVisibility(View.GONE);ink=new InkView(a,book,viewport,()->a.paneChanged(this));ink.positionChanged=this::scrollPositionChanged;ink.radial=new RadialQuickActions(a,ink);pdf=book.pdf.isEmpty()?null:new PdfPageWindow(new File(a.directory,book.pdf),()->{if(!closed)ink.invalidate();});if(pdf!=null)pdf.budget(UiPerformance.pdfBudget(a));ink.pdfWindow=pdf;ink.pdfLoading=pdf!=null;ink.activate=()->a.activatePane(this);ink.selectionReady=()->{if(!closed&&a.ink==ink){int pending=ink.pendingToolSelection;ink.pendingToolSelection=-1;if(pending==13||pending==20)a.intelligence.recognize(pending==13);else a.showSelectionBar(ink);}};eyedropper=new CanvasEyedropper(a,ink);ink.setOnDragListener((v,e)->a.smartSelection.drop(this,e)||a.creative.drop(this,e));ink.setOnTouchListener(new View.OnTouchListener(){boolean fingerNavigation; public boolean onTouch(View v,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){ink.stopPageMotion();a.activatePane(DocumentPane.this);fingerNavigation=e.getToolType(0)==MotionEvent.TOOL_TYPE_FINGER;}if(fingerNavigation)return false;if(a.colorSampleArmed&&eyedropper.touch(e))return true;if(a.smartSelection.touch(ink,e))return true;if(a.intelligence.touch(ink,e))return true;if(a.creative.touch(ink,e))return true;if(eyedropper.touch(e))return true;if(e.getActionMasked()==MotionEvent.ACTION_DOWN||e.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN)a.hideSelectionBar();else if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL)ink.post(()->{if(!closed&&a.ink==ink)a.showSelectionBar(ink);});return false;}});ink.arabic=a.arabic;ink.accent=a.design.accent;ink.workspace=a.design.workspace;ink.dark=a.design.dark;ink.amoled=a.prefs.getInt("mode",0)==3;int layout=a.prefs.getInt("page.layout."+book.id+(a.landscapeViewport()?".landscape":".portrait"),book.pdf.isEmpty()?(a.prefs.getBoolean("continuous",true)?0:2):0);ink.pageFlow=layout!=2;ink.horizontalFlow=layout==1;ink.smartHold=a.prefs.getBoolean("smartHold",true);ink.holdDelay=a.prefs.getInt("holdDelay",500);ink.snapAngles=a.prefs.getBoolean("snapAngles",false);ink.jitterProtection=a.prefs.getBoolean("ink.jitterProtection",true);ink.setContentDescription(a.tr("Handwriting canvas","مساحة الكتابة")+": "+book.title);panel.addView(ink,new LinearLayout.LayoutParams(-1,0,1));ink.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(!closed&&(r-l!=or-ol||b-t!=ob-ot))fit(false);});}
    int inkPage(){return ink.viewport.state().page();}
    void selected(boolean active,boolean split){int style=split?(active?2:1):0;if(decoration!=style){decoration=style;header.setVisibility(View.GONE);panel.setBackground(Design.rounded(a.design.workspace,split?(active?a.design.accent:a.design.border):0,a.dp(4)));caption.setTextColor(active?a.design.accent:a.design.text);}String s=(inkPage()+1)+" / "+book.pages.size();if(!caption.getText().toString().equals(s))caption.setText(s);}
    void fit(boolean force){if(closed||ink.pdfLoading||ink.getWidth()<=0||ink.getHeight()<=0)return;int w=ink.getWidth(),h=ink.getHeight();if(book.infinite){if(!fitted&&!book.fitted){ink.infiniteBoard.home(ink);}lastW=w;lastH=h;fitted=true;return;}if(!force&&fitted){lastW=w;lastH=h;ink.invalidate();return;}boolean wide=a.landscapeViewport();String key="view.mode."+book.id+(wide?".landscape":".portrait");int mode=modeOverride!=null?modeOverride:a.prefs.getInt(key,wide?0:1);Viewport v=ink.viewport;int oldLocks=v.state().locks();if(force&&v.movementLocked()&&oldLocks!=Viewport.FULL)v.setLocks(oldLocks&~(Viewport.ZOOM|Viewport.POSITION|Viewport.HORIZONTAL|Viewport.VERTICAL));try{if(!v.isLocked(Viewport.ZOOM)&&!v.isLocked(Viewport.POSITION)){if(mode<2)v.fitLayout(ink.paperW,ink.paperH,w,h,0,mode==0,fitted&&lastW>0&&!force,lastW,lastH);else if(mode==2)v.zoom(1/v.state().scale(),w/2f,h/2f);}}finally{v.setLocks(oldLocks);}lastW=w;lastH=h;fitted=true;ink.invalidate();if(a.ink==ink)a.refresh();}
    void render(){if(closed||pdf==null)return;if(ink.pdfStrip!=null){ink.syncPdfPage();ink.invalidate();return;}if(measuring)return;measuring=true;ink.pdfLoading=true;ink.invalidate();pdf.measure((strip,error)->{measuring=false;if(closed)return;if(error!=null||strip==null||strip.count()!=book.pages.size()){ink.pdfLoading=false;a.error(error!=null?error:new java.io.IOException("PDF page count changed"));return;}ink.pdfStrip=strip;ink.syncPdfPage();ink.pdfLoading=false;ink.post(()->fit(!fitted));ink.invalidate();});}
    void close(){if(closed)return;closed=true;ink.removeCallbacks(persistPosition);eyedropper.close();if(pdf!=null)pdf.close();ink.release();ink.pdf=null;ink.pdfWindow=null;ink.pdfStrip=null;}
}
