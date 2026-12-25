package com.inkora.app;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import com.inkora.ink.Viewport;
import com.inkora.ink.PageFlow;
import com.inkora.ink.PageRenderWindow;
import com.inkora.ink.SmartShape;
import java.util.*;

final class InkView extends View {
    ArrayList<ImageObject> beforeImages; final ImageEditor imageEditor=new ImageEditor(this); final Notebook book; final Viewport viewport; final InkLayerCache layers=new InkLayerCache(); final InfiniteBoard infiniteBoard=new InfiniteBoard(); RadialQuickActions radial; int pendingToolSelection=-1; Runnable activate; final Runnable changed; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    int color=0xff17171c, workspace=0xffe5e5eb; float width=4,smoothing=.45f,sensitivity=1; int brush=0; boolean pressureEnabled=true,tiltEnabled=true; boolean partialEraser=true,highlighterOnly,smartHold=true,snapAngles,squareNib=true,highlightBehind=false; int holdDelay=500; float nibAngle=.75f; long sampleTime; final ProfessionalInk professional=new ProfessionalInk(); int eraseMode=0,eraseCategories=3; float eraserWidth=64,eraseX,eraseY,eraseR,previousEraseX,previousEraseY; boolean screenEraser=true; boolean eraseCursor,eraseHasPrevious,erasePressure,pressureEraseAvailable; final WeakHashMap<Notebook.Stroke,Path> eraseMasks=new WeakHashMap<>(); boolean lassoMode,rectangleMode,selecting; Runnable selectionReady; final ArrayList<Notebook.Stroke> selection=new ArrayList<>(); final ArrayList<Notebook.Sample> lasso=new ArrayList<>(); ArrayList<Notebook.Stroke> selectionPage; boolean eraser,dark,amoled,originalExport; int exportPage=-1; ArrayList<Notebook.Stroke> before; boolean erasing; float paperW=800,paperH=1100; Bitmap pdf; boolean pdfLoading; PdfPageStrip pdfStrip; PdfPageWindow pdfWindow;
    float forwardedInputScale;boolean jitterProtection=true,samplingColor,omitStudy,replayPartial;CreativeTools.Replay replay;
    Notebook.Stroke active;
    int pointer=-1;
    boolean navigating, horizontalFlow, pageFlow=true, arabic, scrollGesture;
    boolean strokeCrossed;
    final LinkedHashMap<Integer,PageState> erasePages=new LinkedHashMap<>();
    final HashMap<Integer,EraseIndex> eraseIndexes=new HashMap<>();
    float lastX,lastY,lastSpan;
    int accent=0xff625bf6, drawingPage=-1;
    static final float GAP=44;
    final com.inkora.ink.PagePull pagePull=new com.inkora.ink.PagePull();
    int scrollPointer=-1;
    boolean fingerMoved, canPullGesture;
    final HeaderRevealGesture headerReveal=new HeaderRevealGesture();
    VelocityTracker fingerVelocity;
    android.animation.ValueAnimator pageMotion;
    android.widget.OverScroller momentum;
    int momentumPosition;
    NotebookPagePreviews previews;
    Runnable positionChanged;
    private int renderDirection = 1;

    void redrawLoadedAsset() {
        if (isAttachedToWindow()) postInvalidateOnAnimation();
    }

    boolean scrolling() {
        return scrollGesture && fingerMoved || navigating || pageMotion != null
            || momentum != null && !momentum.isFinished();
    }

    boolean inputInProgress() {
        return scrollGesture || scrolling() || editingPageContent();
    }

    private void settlePosition() {
        invalidate();
        if (positionChanged != null) positionChanged.run();
        else finish();
    }

    private void updateScrollDirection(double delta) {
        if (delta != 0) renderDirection = delta < 0 ? 1 : -1;
    }

    private void updateVisiblePageIndicator() {
        if (getContext() instanceof MainActivity && !book.infinite && !viewport.isLocked(Viewport.PAGE)) {
            MainActivity activity = (MainActivity) getContext();
            if (activity.immersive != null && activity.ink == this)
                activity.immersive.updatePage(visiblePage());
        }
    }

    private double scrollPosition(){
        Viewport.State state=viewport.state();
        return horizontalFlow?state.x():state.y();
    }

    private double topLimit(){
        Viewport.State state=viewport.state();
        double anchor=pdfStrip!=null?pdfStrip.offset(state.page(),horizontalFlow):state.page()*stride();
        return dp(12)+anchor*state.scale();
    }

    private void panOnScrollAxis(double distance){
        updateScrollDirection(distance);
        viewport.pan(horizontalFlow?distance:0,horizontalFlow?0:distance);
    }

    private boolean startMomentum(float velocity){
        if(!canScroll()||Math.abs(velocity)<ViewConfiguration.get(getContext()).getScaledMinimumFlingVelocity())
            return false;
        if(getContext() instanceof MainActivity&&!UiPerformance.motion((MainActivity)getContext()))return false;
        double current=scrollPosition(),low=bottomLimit(),high=topLimit();
        if(current<low||current>high)return false;
        int min=(int)Math.max(Integer.MIN_VALUE/2,Math.ceil(low-current));
        int max=(int)Math.min(Integer.MAX_VALUE/2,Math.floor(high-current));
        if((velocity<0&&min>=0)||(velocity>0&&max<=0))return false;
        stopPageMotion();
        if(momentum==null)momentum=new android.widget.OverScroller(getContext());
        momentumPosition=0;
        momentum.fling(0,0,0,Math.round(velocity),0,0,min,max);
        postInvalidateOnAnimation();
        return true;
    }

    @Override public void computeScroll(){
        if(momentum==null||momentum.isFinished())return;
        if(!canScroll()){
            momentum.forceFinished(true);
            finish();
            return;
        }
        if(momentum.computeScrollOffset()){
            int position=momentum.getCurrY();
            panOnScrollAxis(position-momentumPosition);
            momentumPosition=position;
            updateVisiblePageIndicator();
        }
        if(momentum.isFinished())settle(false);
        else postInvalidateOnAnimation();
    }

    static final class PageState {
        final int cost,kind,index;
        final Notebook.Stroke expected,replacement;
        final ArrayList<Notebook.Stroke> ink;
        final ArrayList<TextObject> text;
        final ArrayList<ImageObject> images;
        ArrayList<StudyObject> study;
        HashMap<String,ArrayList<StudyObject>> studyDocument;
        ArrayList<Notebook.Stroke> owner;
        final ArrayList<ContinuousStroke.Edit> group;
        ArrayList<PageState> sheets;
        PageState(ArrayList<PageState> sheets){
            this.sheets=sheets;kind=6;index=-1;expected=replacement=null;
            ink=null;text=null;images=null;group=null;
            long total=0;for(PageState entry:sheets)total+=entry.cost;
            cost=(int)Math.min(Integer.MAX_VALUE,total);
        }

        PageState(ArrayList<Notebook.Stroke> ink,ArrayList<TextObject> text,ArrayList<ImageObject> images){
            this.images=new ArrayList<>(images);this.ink=new ArrayList<>(ink);this.text=new ArrayList<>(text);
            kind=0;index=-1;expected=replacement=null;group=null;
            long weight=ink.size()+text.size()+1;
            for(Notebook.Stroke s:ink)weight+=Math.min(500,s.points.size()/8);
            cost=(int)Math.min(Integer.MAX_VALUE,weight);
        }
        PageState(int kind,int index,Notebook.Stroke expected,Notebook.Stroke replacement){
            this.kind=kind;this.index=index;this.expected=expected;this.replacement=replacement;
            ink=null;text=null;images=null;group=null;
            cost=1+(expected==null?0:expected.points.size()/8)+(replacement==null?0:replacement.points.size()/8);
        }
        PageState(ArrayList<ContinuousStroke.Edit> group, boolean remove) {
            this.group=group;kind=remove?4:5;index=-1;
            expected=replacement=null;ink=null;text=null;images=null;
            long weight=1;
            for(ContinuousStroke.Edit part:group)weight+=1+part.stroke.points.size()/8;
            cost=(int)Math.min(Integer.MAX_VALUE,weight);
        }
    }

    com.inkora.ink.BoundedHistory<PageKey,PageState> undoHistory=new com.inkora.ink.BoundedHistory<>(160000,InkView::weight),redoHistory=new com.inkora.ink.BoundedHistory<>(80000,InkView::weight);
    static final class PageKey {
        final Object owner;
        PageKey(Object owner){this.owner=owner;}
        public int hashCode(){return System.identityHashCode(owner);}
        public boolean equals(Object other){return other instanceof PageKey&&((PageKey)other).owner==owner;}
    }
    PageKey key(){return new PageKey(book.pdf.isEmpty()?book:page());}
    static int weight(PageState p){long cost=p.cost+(p.study==null?0:p.study.size()*2L);if(p.studyDocument!=null)for(ArrayList<StudyObject> list:p.studyDocument.values())cost+=list.size()*2L;return (int)Math.min(Integer.MAX_VALUE,cost);}
    ArrayList<Notebook.Stroke> page(){return book.pages.get(viewport.state().page());}
    InkView(Context c,Notebook n,Runnable changed){this(c,n,n.viewport,changed);}
    InkView(Context c,Notebook n,Viewport viewport,Runnable changed){super(c);book=n;paperW=n.paperWidth;paperH=n.paperHeight;this.viewport=viewport;this.changed=changed;setFocusable(true);}
    void release(){removeCallbacks(resumePreviews);stopPageMotion();resetFinger();if(radial!=null)radial.cancel();imageEditor.clear();rollback();if(selectionReady!=null)removeCallbacks(selectionReady);trimPreviews();layers.clear();professional.clear();boundsCache.clear();eraseMasks.clear();}
    void trimPreviews(){if(previews!=null){previews.clear();previews=null;}}
    void refreshPreviews(){if(previews!=null)previews.refresh();}
    @Override protected void onDetachedFromWindow(){dismissGestureUndo();release();super.onDetachedFromWindow();}

    PageState state(){return state(viewport.state().page());}
    PageState state(int index){
        PageState state=new PageState(book.pages.get(index),book.textPage(index),book.imagePage(index));
        state.study=new ArrayList<>(book.studyPage(index));
        return state;
    }
    PageState documentState(){return documentState(viewport.state().page());}
    PageState documentState(int index){
        PageState state=state(index);
        state.studyDocument=new HashMap<>();
        for(Map.Entry<String,ArrayList<StudyObject>> e:book.studyObjects.entrySet())
            state.studyDocument.put(e.getKey(),new ArrayList<>(e.getValue()));
        return state;
    }
    void remember(PageState previous) {
        previous.owner=page();
        undoHistory.push(key(),previous);
        redoHistory.clear(key());
    }
    void checkpointStudyDocument(){dismissGestureUndo();remember(documentState());}
    void restore(PageState s,int index){
        layers.clear();
        ArrayList<Notebook.Stroke> target=book.pages.get(index);
        target.clear();
        target.addAll(s.ink);
        ArrayList<TextObject> text=book.textPage(index);
        text.clear();
        text.addAll(s.text);
        ArrayList<ImageObject> images=book.imagePage(index);
        images.clear();
        images.addAll(s.images);
        if(s.studyDocument!=null){
            book.studyObjects.clear();
            for(Map.Entry<String,ArrayList<StudyObject>> e:s.studyDocument.entrySet())
                book.studyObjects.put(e.getKey(),new ArrayList<>(e.getValue()));
        }else if(s.study!=null){
            ArrayList<StudyObject> study=book.studyPage(index);
            study.clear();
            study.addAll(s.study);
        }
        imageEditor.clear();
    }
    void checkpoint(){dismissGestureUndo();if(book.infinite)infiniteBoard.invalidate();layers.invalidate();remember(state());}

    private int indexOfPage(ArrayList<Notebook.Stroke> owner) {
        for(int i=0;i<book.pages.size();i++)if(book.pages.get(i)==owner)return i;
        return -1;
    }
    void applyHistory(PageState state,com.inkora.ink.BoundedHistory<PageKey,PageState> inverse){
        if(state==null)return;
        if(book.infinite)infiniteBoard.invalidate();
        layers.invalidate();
        PageState next;
        if(state.sheets!=null){
            ArrayList<PageState> reverse=new ArrayList<>();
            for(PageState prior:state.sheets){
                int i=indexOfPage(prior.owner);
                if(i<0)continue;
                PageState current=state(i);current.owner=prior.owner;reverse.add(current);
                restore(prior,i);book.invalidateSnapshot(prior.owner);
            }
            next=new PageState(reverse);
        }else if(state.group!=null){
            ContinuousStroke.apply(book,state.group,state.kind==4);
            next=new PageState(state.group,state.kind==5);
        }else{
            int pageIndex=indexOfPage(state.owner);
            if(pageIndex<0)return;
            ArrayList<Notebook.Stroke> target=book.pages.get(pageIndex);
            if(state.kind==0){
                next=state.studyDocument!=null?documentState(pageIndex):state(pageIndex);
                restore(state,pageIndex);
            }else if(state.kind==2){
                int index=Math.min(target.size(),state.index);
                target.add(index,state.replacement);
                next=new PageState(1,index,state.replacement,null);
            }else{
                int index=target.indexOf(state.expected);
                if(index<0)return;
                if(state.kind==1){
                    target.remove(index);
                    next=new PageState(2,index,null,state.expected);
                }else{
                    target.set(index,state.replacement);
                    next=new PageState(3,index,state.replacement,state.expected);
                }
            }
            book.invalidateSnapshot(target);
        }
        next.owner=state.owner;
        inverse.push(key(),next);
        finish();
    }
    void undo(){dismissGestureUndo();if(replay!=null)replay.close();imageEditor.clear();rollback();clearSelection();applyHistory(undoHistory.pop(key()),redoHistory);}
    void redo(){dismissGestureUndo();if(replay!=null)replay.close();imageEditor.clear();rollback();clearSelection();applyHistory(redoHistory.pop(key()),undoHistory);}
    void resetHistory(){stopPageMotion();resetFinger();imageEditor.clear();selection.clear();selectionPage=null;cancelHold();before=null;active=null;pointer=-1;strokeCrossed=false;}
    private final Runnable resumePreviews=this::invalidate;
    boolean appendOnlyChange;
    private long previewsResumeAt;
    void finish(){dismissGestureUndo();if(appendOnlyChange){
        previewsResumeAt=android.os.SystemClock.uptimeMillis()+250;
        if(previews!=null)previews.invalidatePage(viewport.state().page());
        removeCallbacks(resumePreviews);
        postDelayed(resumePreviews,250);
    }else refreshPreviews();invalidate();changed.run();}
    void setPdf(Bitmap b,float w,float h){pdf=b;paperW=w;paperH=h;invalidate();}
    @Override protected void onDraw(Canvas c){android.os.Trace.beginSection("INKORA canvas");try{drawFrame(c);if(getContext() instanceof MainActivity&&((MainActivity)getContext()).intelligence.enabled()){paint.setColor(accent);paint.setStyle(Paint.Style.FILL);c.drawCircle(getWidth()-dp(12),dp(12),dp(4),paint);}}finally{android.os.Trace.endSection();}} void drawFrame(Canvas c){super.onDraw(c);c.drawColor(workspace);if(pdfLoading){paint.setColor(dark?0xfff5f5f7:0xff17171c);paint.setTextSize(dp(16));paint.setTextAlign(Paint.Align.CENTER);c.drawText(arabic?"جار تحميل صفحة PDF…":"Loading PDF page…",getWidth()/2f,getHeight()/2f,paint);paint.setTextAlign(Paint.Align.LEFT);return;}Viewport.State v=viewport.state();c.save();c.translate((float)v.x(),(float)v.y());c.rotate((float)Math.toDegrees(v.angle()));c.scale((float)v.scale(),(float)v.scale());if(book.infinite){infiniteBoard.draw(this,c);}else if(pdfStrip!=null){drawPdfStrip(c,v);}else if(flow()){drawNotebookFlow(c,v);}else drawPage(c);if(notebookFlow()&&eraseCursor&&!samplingColor)drawEraserCursor(c);c.restore();if(!samplingColor&&getContext() instanceof MainActivity)((MainActivity)getContext()).intelligence.draw(this,c);if(pagePull.distance()>0&&canAppendPage())drawPull(c);}
    private void drawNotebookFlow(Canvas canvas, Viewport.State state) {
        double offset = horizontalFlow ? state.x() : state.y();
        int extent = horizontalFlow ? getWidth() : getHeight();
        double pageStride = stride(), scale = state.scale();
        PageRenderWindow window = PageRenderWindow.visible(state.page(), book.pages.size(),
            offset, extent, scale, pageStride, horizontalFlow ? paperW : paperH, renderDirection);
        boolean moving = scrolling();
        double projectedEdge = Math.max(paperW, paperH) * scale;
        boolean allowPreview = !samplingColor && !originalExport && exportPage < 0
            && replay == null && getContext() instanceof MainActivity;
        boolean editing = editingPageContent();
        if (allowPreview) {
            MainActivity activity = (MainActivity) getContext();
            InkView activePane = activity.ink;
            boolean sharedEdit = activePane != null && activePane != this && activePane.book == book
                && activePane.editingPageContent();
            allowPreview = !activity.intelligence.replaying(this) && !sharedEdit;
            if (allowPreview && !editing && android.os.SystemClock.uptimeMillis()>=previewsResumeAt) {
                if (previews == null) previews = new NotebookPagePreviews(this, activity);
                boolean split = activity.workspace != null && activity.workspace.split();
                int maximum = activity.memoryPressure ? 1024 : split ? 1152 : UiPerformance.high(activity) ? 1408 : 1536;
                previews.request(window, projectedEdge, maximum);
            }
        }
        if ((!allowPreview || editing) && previews != null && !samplingColor) previews.pause();
        int baseSave = canvas.getSaveCount();
        try {
            for (int page = window.first(); page <= window.last(); page++) {
                canvas.save();
                float shift = (float) ((page - state.page()) * pageStride);
                canvas.translate(horizontalFlow ? shift : 0, horizontalFlow ? 0 : shift);
                if (canvas.quickReject(0, 0, paperW, paperH, Canvas.EdgeType.AA)) {
                    canvas.restore();
                    continue;
                }
                drawingPage = page;
                boolean changesHere = editing && (page == state.page() || strokeCrossed
                    || erasing || correction != null);
                if (allowPreview && !changesHere && previews != null
                        && previews.draw(canvas, page, projectedEdge, moving)) {
                    canvas.clipRect(0, 0, paperW, paperH);
                    drawPageOverlays(canvas, page);
                } else {
                    drawPage(canvas);
                }
                canvas.restore();
            }
        } finally {
            drawingPage = -1;
            canvas.restoreToCount(baseSave);
        }
    }
    private boolean editingPageContent(){
        return pointer>=0||transformPointer>=0||imageEditor.original!=null;
    }
    void syncPdfPage(){if(pdfStrip==null)return;int p=viewport.state().page();if(p<0||p>=pdfStrip.count())return;paperW=pdfStrip.widths[p];paperH=pdfStrip.heights[p];}
    void drawPdfStrip(Canvas canvas, Viewport.State state) {
        boolean continuous = flow(), horizontal = horizontalFlow;
        int first=state.page(), last=first, center=first;
        double base=pdfStrip.offset(state.page(),horizontal);
        Viewport.Point origin=viewport.toDocument(0,0);
        pdfVisible.set((float)origin.x(),(float)origin.y(),(float)origin.x(),(float)origin.y());
        includePdfCorner(getWidth(),0);
        includePdfCorner(0,getHeight());
        includePdfCorner(getWidth(),getHeight());
        if(continuous){
            double low=horizontal?pdfVisible.left:pdfVisible.top;
            double high=horizontal?pdfVisible.right:pdfVisible.bottom;
            first=pdfStrip.slot(base+low,horizontal);
            last=pdfStrip.slot(base+high,horizontal);
            center=pdfStrip.slot(base+(low+high)/2,horizontal);
        }
        if(!samplingColor){
            if(getContext() instanceof MainActivity){
                MainActivity a=(MainActivity)getContext();
                int total=a.memoryPressure?12:UiPerformance.high(a)?24:40;
                pdfWindow.budget(a.workspace!=null&&a.workspace.split()?total/2:total);
            }
            pdfWindow.beginFrame((float)state.scale(),getWidth(),getHeight());
            requestPdfRegion(center,base,continuous,horizontal);
            for(int distance=1;center-distance>=first||center+distance<=last;distance++){
                if(center-distance>=first)requestPdfRegion(center-distance,base,continuous,horizontal);
                if(center+distance<=last)requestPdfRegion(center+distance,base,continuous,horizontal);
            }
            pdfWindow.endFrame();
        }
        int baseSave = canvas.getSaveCount();
        try {
            for (int page = first; page <= last; page++) {
                canvas.save();
                float shift = continuous ? (float) (pdfStrip.offset(page, horizontal) - base) : 0;
                canvas.translate(horizontal ? shift : 0, horizontal ? 0 : shift);
                if (!canvas.quickReject(0, 0, pdfStrip.widths[page], pdfStrip.heights[page], Canvas.EdgeType.AA)) {
                    drawingPage = page;
                    drawPage(canvas);
                }
                canvas.restore();
            }
        } finally {
            drawingPage = -1;
            canvas.restoreToCount(baseSave);
        }
    }
    private final RectF pdfVisible=new RectF(), pdfLocalVisible=new RectF();

    private void includePdfCorner(float x,float y){
        Viewport.Point point=viewport.toDocument(x,y);
        pdfVisible.left=Math.min(pdfVisible.left,(float)point.x());
        pdfVisible.right=Math.max(pdfVisible.right,(float)point.x());
        pdfVisible.top=Math.min(pdfVisible.top,(float)point.y());
        pdfVisible.bottom=Math.max(pdfVisible.bottom,(float)point.y());
    }

    private void requestPdfRegion(int page,double base,boolean continuous,boolean horizontal){
        pdfLocalVisible.set(pdfVisible);
        float shift=continuous?(float)(pdfStrip.offset(page,horizontal)-base):0;
        pdfLocalVisible.offset(horizontal?-shift:0,horizontal?0:-shift);
        if(pdfLocalVisible.intersect(0,0,pdfStrip.widths[page],pdfStrip.heights[page]))
            pdfWindow.visible(page,pdfStrip.widths[page],pdfStrip.heights[page],pdfLocalVisible);
    }

    int paperColor(){return paperColor(exportPage>=0?exportPage:drawingPage>=0?drawingPage:viewport.state().page());}
    int paperColor(int page){if(originalExport)return book.paper;int mode=book.pagePaper.getOrDefault(page,book.paperMode);return mode==0?(amoled?0xff000000:dark?0xff202026:0xfffafaf7):mode==2?0xfffafaf7:mode==3?0xff202026:mode==4?0xff000000:book.paper;}
    void drawPaper(Canvas c,float w,float h){PaperTemplates.draw(c,w,h,book.templateFor(exportPage>=0?exportPage:drawingPage>=0?drawingPage:viewport.state().page()),paperColor());}
    void drawPage(Canvas canvas) {
        if (book.infinite) {
            Rect clip = new Rect();
            canvas.getClipBounds(clip);
            infiniteBoard.drawRegion(this, canvas, new RectF(clip));
            return;
        }
        int page = drawingPage >= 0 ? drawingPage : viewport.state().page();
        float w = pdfStrip == null ? paperW : pdfStrip.widths[page];
        float h = pdfStrip == null ? paperH : pdfStrip.heights[page];
        int save = canvas.save();
        android.os.Trace.beginSection("INKORA exact page");
        try {
            if (!canvas.clipRect(0, 0, w, h)) return;
            drawPageBackground(canvas, page, w, h);
            imageEditor.draw(canvas, page);
            drawPageInk(canvas, page);
            drawTextObjects(canvas, page);
            drawPageOverlays(canvas, page);
        } finally {
            canvas.restoreToCount(save);
            android.os.Trace.endSection();
        }
    }

    private final RectF pageBitmapBounds = new RectF();

    private void drawPageBackground(Canvas canvas, int page, float w, float h) {
        Bitmap image = pdfWindow != null ? pdfWindow.get(page) : pdf;
        if (image != null) {
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL);
            paint.setFilterBitmap(true);
            paint.setColorFilter(pdfFilter());
            pageBitmapBounds.set(0, 0, w, h);
            canvas.drawBitmap(image, null, pageBitmapBounds, paint);
            if(pdfWindow!=null)pdfWindow.drawTiles(canvas,page,paint);
            paint.setColorFilter(null);
        } else if (pdfStrip != null) {
            boolean darkPdf = book.pdfMode == 2 || book.pdfMode == 3;
            paint.setColor(darkPdf ? Color.BLACK : Color.WHITE);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setColor(darkPdf ? Color.WHITE : Color.DKGRAY);
            paint.setTextSize(13);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText((arabic ? "صفحة " : "Page ") + (page + 1), w / 2, h / 2, paint);
            paint.setTextAlign(Paint.Align.LEFT);
        } else {
            drawPaper(canvas, w, h);
        }
    }

    private void drawPageInk(Canvas canvas, int page) {
        IntelligentTools intelligence = getContext() instanceof MainActivity
            ? ((MainActivity)getContext()).intelligence : null;
        boolean lectureReplay = !samplingColor && intelligence != null && intelligence.replaying(this);
        int currentPage = viewport.state().page();
        ArrayList<Notebook.Stroke> strokes = book.pages.get(page);
        boolean cached = false;
        if (!lectureReplay && (replay == null || replay.page != page) && page == currentPage) {
            int appearance = ((31 * (31 + paperColor()) + book.pdfMode) * 31) + (book.adaptive ? 1231 : 1237);
            if (samplingColor || scrolling()) {
                cached = layers.sampleReady(strokes, appearance);
            } else {
                android.os.Trace.beginSection("INKORA active ink layer");
                try { cached = layers.prepare(this, strokes, appearance); }
                finally { android.os.Trace.endSection(); }
            }
        }
        float liveOffset = notebookFlow() ? (float)((currentPage - page) * stride()) : 0;
        Notebook.Stroke live = active != null && (page == currentPage || strokeCrossed
            || correction != null && notebookFlow()) ? (correction != null ? correction : active) : null;
        HighlighterLayer.draw(this, canvas, cached ? layers.markers : strokes, live, page, true,
            HighlighterLayer.darkBackdrop(this), horizontalFlow ? liveOffset : 0, horizontalFlow ? 0 : liveOffset);
        for (int layer = 0; layer < 2; layer++) {
            if (cached) {
                layers.draw(canvas, layer, paint);
            } else {
                for (Notebook.Stroke stroke : strokes) {
                    if (!HighlighterLayer.inLayer(stroke, layer)) continue;
                    if (lectureReplay && !intelligence.showStroke(this, stroke)) continue;
                    drawCommittedStroke(canvas, stroke, page);
                }
            }
            if (live != null && HighlighterLayer.inLayer(live, layer)) {
                canvas.save();
                canvas.translate(horizontalFlow ? liveOffset : 0, horizontalFlow ? 0 : liveOffset);
                drawStroke(canvas, live);
                canvas.restore();
            }
        }
    }

    private void drawCommittedStroke(Canvas canvas, Notebook.Stroke stroke, int page) {
        if (replay != null && replay.page == page) {
            Notebook.Stroke shown = replay.timeline.at(stroke, replay.time);
            if (shown == null) return;
            if (shown != stroke) {
                replayPartial = true;
                try { drawStroke(canvas, shown); }
                finally { replayPartial = false; }
                return;
            }
        }
        if (transformPointer >= 0 && editOriginal != null && editOriginal.contains(stroke)) {
            canvas.save();
            canvas.translate((float)editDx, (float)editDy);
            canvas.rotate((float)Math.toDegrees(editAngle), editBounds.centerX(), editBounds.centerY());
            canvas.scale((float)editScale, (float)editScale, editBounds.centerX(), editBounds.centerY());
            drawStroke(canvas, stroke);
            canvas.restore();
        } else if (!canvas.quickReject(strokeBounds(stroke), Canvas.EdgeType.AA)) {
            drawStroke(canvas, stroke);
        }
    }
    private void drawPageOverlays(Canvas c,int page){if(!omitStudy)StudyObject.draw(c,book,page,paint,arabic);if(!samplingColor&&getContext() instanceof MainActivity){CreativeTools tool=((MainActivity)getContext()).creative;if(tool!=null)tool.draw(this,c,page);((MainActivity)getContext()).smartSelection.draw(this,c,page);}if(page==viewport.state().page()){if(replay==null&&!samplingColor)drawSelection(c);if(!samplingColor)imageEditor.outline(c);if(eraseCursor&&!samplingColor&&!notebookFlow())drawEraserCursor(c);}}
    private void drawEraserCursor(Canvas c){
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth((float)(1.5/viewport.state().scale()));
        paint.setColor(accent);c.drawCircle(eraseX,eraseY,eraseR,paint);paint.setStyle(Paint.Style.FILL);
    }
    void drawTextObjects(Canvas c,int page){ArrayList<TextObject> list=book.texts.get(page);if(list!=null)for(TextObject object:list)object.draw(c,displayInk(object.color));}
    final WeakHashMap<Notebook.Stroke,RectF> boundsCache=new WeakHashMap<>();
    RectF strokeBounds(Notebook.Stroke s){RectF r=boundsCache.get(s);if(r!=null)return r;if(s.points.isEmpty())return new RectF();Notebook.Sample p=s.points.get(0);r=new RectF(p.x,p.y,p.x,p.y);for(Notebook.Sample q:s.points){r.left=Math.min(r.left,q.x);r.right=Math.max(r.right,q.x);r.top=Math.min(r.top,q.y);r.bottom=Math.max(r.bottom,q.y);}r.inset(-s.size*(s.brush==14||s.engine==3?1.5f:1),-s.size*(s.brush==14||s.engine==3?1.5f:1));boundsCache.put(s,r);return r;}
    ColorFilter pdfFilter(){if(book.pdfMode<=1)return null;ColorMatrix m=new ColorMatrix();if(book.pdfMode==5)m.setSaturation(0);else if(book.pdfMode==4)m.set(new float[]{.9f,0,0,0,20,0,.85f,0,0,14,0,0,.7f,0,5,0,0,0,1,0});else {float base=book.pdfMode==3?255:230;m.set(new float[]{-1,0,0,0,base,0,-1,0,0,base,0,0,-1,0,base,0,0,0,1,0});}return new ColorMatrixColorFilter(m);}
    int displayInk(int color){if(!book.adaptive||originalExport)return com.inkora.ink.InkColor.exact(color);boolean darkPaper=!book.pdf.isEmpty()?(book.pdfMode==2||book.pdfMode==3):Color.luminance(paperColor())<.2;int rgb=color|0xff000000;float l=Color.luminance(rgb);int out=darkPaper&&l<.24?Design.blend(Color.WHITE,rgb,.68f):!darkPaper&&l>.85?Design.blend(Color.BLACK,rgb,.72f):rgb;return (out&0xffffff)|(color&0xff000000);}
    void drawMarker(Canvas c,Notebook.Stroke s,int opaque,boolean live){if(s.eraseMarks.isEmpty()){professional.draw(c,s,opaque,live);return;}Path mask=eraseMasks.get(s);if(mask==null){mask=new Path();for(Notebook.EraseMark m:s.eraseMarks)addCapsule(mask,m);eraseMasks.put(s,mask);}c.save();try{c.clipOutPath(mask);professional.draw(c,s,opaque,live);}finally{c.restore();}}
    void drawStroke(Canvas c,Notebook.Stroke s){if(s.eraseMarks.isEmpty()){drawUnmasked(c,s);return;}Path mask=eraseMasks.get(s);if(mask==null){mask=new Path();for(Notebook.EraseMark m:s.eraseMarks)addCapsule(mask,m);eraseMasks.put(s,mask);}c.save();c.clipOutPath(mask);drawUnmasked(c,s);c.restore();}
    void addCapsule(Path p,Notebook.EraseMark m){p.setFillType(Path.FillType.WINDING);float r=Math.max(.1f,m.radius),dx=m.bx-m.ax,dy=m.by-m.ay,len=(float)Math.hypot(dx,dy);p.addCircle(m.ax,m.ay,r,Path.Direction.CW);if(len<.001)return;p.addCircle(m.bx,m.by,r,Path.Direction.CW);float nx=-dy/len*r,ny=dx/len*r;p.moveTo(m.ax-nx,m.ay-ny);p.lineTo(m.bx-nx,m.by-ny);p.lineTo(m.bx+nx,m.by+ny);p.lineTo(m.ax+nx,m.ay+ny);p.close();}
    void drawUnmasked(Canvas c,Notebook.Stroke s){if(s.engine>=1){professional.draw(c,s,displayInk(s.color),s==active||s==correction||replayPartial);return;}if(s.brush>=0){renderBrush(c,s);return;}paint.setColor(displayInk(s.color));paint.setStyle(Paint.Style.FILL);paint.setStrokeCap(Paint.Cap.ROUND);if(s.points.isEmpty())return;if(Color.alpha(s.color)<220&&s.points.size()>1){Path path=new Path();Notebook.Sample first=s.points.get(0);path.moveTo(first.x,first.y);for(int i=1;i<s.points.size();i++){Notebook.Sample q=s.points.get(i);path.lineTo(q.x,q.y);}paint.setStrokeWidth(s.size);paint.setStrokeJoin(Paint.Join.ROUND);paint.setStyle(Paint.Style.STROKE);c.drawPath(path,paint);paint.setStyle(Paint.Style.FILL);return;}for(int i=0;i<s.points.size();i++){Notebook.Sample p=s.points.get(i);float pressure=i==0?p.pressure:(p.pressure+s.points.get(i-1).pressure)/2;float r=s.size*(.35f+.65f*pressure);if(i==0){c.drawCircle(p.x,p.y,r/2,paint);}else{Notebook.Sample prev=s.points.get(i-1);paint.setStrokeWidth(r);c.drawLine(prev.x,prev.y,p.x,p.y,paint);}}}
    void renderBrush(Canvas c,Notebook.Stroke s){int count=s.points.size();if(count==0)return;paint.setColor(displayInk(s.color));paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);boolean fixed=(!s.pressureEnabled&&s.brush!=10&&s.brush!=11)||s.brush==1||s.brush==2||s.brush==7||s.brush==9||s.brush==12||Color.alpha(s.color)<255;float px=s.points.get(0).x,py=s.points.get(0).y;Path path=new Path();path.moveTo(px,py);float lastX=px,lastY=py;for(int i=1;i<count;i++){Notebook.Sample q=s.points.get(i);float x=q.x,y=q.y;if(i<count-1){Notebook.Sample a=s.points.get(i-1),b=s.points.get(i+1);float k=com.inkora.ink.StrokeMath.corner(a.x,a.y,q.x,q.y,b.x,b.y);x=com.inkora.ink.StrokeMath.smooth(a.x,q.x,b.x,s.smoothing,k);y=com.inkora.ink.StrokeMath.smooth(a.y,q.y,b.y,s.smoothing,k);}if(fixed){if(s.smoothing>0&&i<count-1){path.quadTo(lastX,lastY,(lastX+x)/2,(lastY+y)/2);}else if(s.smoothing>0&&i==count-1){path.quadTo(lastX,lastY,x,y);}else path.lineTo(x,y);}else{float pressure=s.pressureEnabled?com.inkora.ink.StrokeMath.pressure(q.pressure,s.sensitivity):1;float factor=s.brush==4?.2f+.8f*pressure:s.brush==5?.12f+.88f*pressure:s.brush==6?.75f+.25f*pressure:s.brush==8?.3f+.7f*pressure:(s.brush==10||s.brush==11)?(.22f+.78f*(float)Math.abs(Math.sin(Math.atan2(y-lastY,x-lastX)-(s.brush==11?-.75:.75))))*(.5f+.5f*pressure):.55f+.45f*pressure;paint.setStrokeWidth(s.size*factor);c.drawLine(lastX,lastY,x,y,paint);}lastX=x;lastY=y;}if(fixed&&count>1){paint.setStrokeWidth(s.size);c.drawPath(path,paint);}if(count==1){paint.setStyle(Paint.Style.FILL);c.drawCircle(px,py,s.size/2,paint);}paint.setStyle(Paint.Style.FILL);}
    final Rect dirtyInk=new Rect(); boolean dirtySet;
    void markDirty(float x,float y){int radius=Math.max(8,(int)Math.ceil(width*viewport.state().scale()*2));int l=(int)x-radius,t=(int)y-radius,r=(int)x+radius,b=(int)y+radius;if(!dirtySet){dirtyInk.set(l,t,r,b);dirtySet=true;}else dirtyInk.union(l,t,r,b);}
    void frameInk(){if(dirtySet&&active!=null&&correction==null&&!erasing&&!selecting){postInvalidateOnAnimation(dirtyInk.left,dirtyInk.top,dirtyInk.right,dirtyInk.bottom);}else postInvalidateOnAnimation();dirtySet=false;}
    private void sample(float x,float y,float pressure,boolean erase){
        if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(pressure))return;
        Viewport.Point point=viewport.toDocument(x,y);
        float a=(float)point.x(), b=(float)point.y();
        if(!Float.isFinite(a)||!Float.isFinite(b))return;
        if(erase&&notebookFlow()){eraseSweep(a,b,pressure);return;}
        if(book.infinite){
            if(Math.abs(a)>10000000||Math.abs(b)>10000000)return;
        }else if(active!=null&&notebookFlow()){
            float along=horizontalFlow?a:b, across=horizontalFlow?b:a, extent=horizontalFlow?paperW:paperH;
            int anchor=viewport.state().page();
            if(across<0||across>(horizontalFlow?paperH:paperW)||along<-(double)anchor*extent||
                along>(double)(book.pages.size()-anchor)*extent)return;
            if(along<0||along>extent){

                strokeCrossed=true;
            }
        }else if(a<0||b<0||a>paperW||b>paperH)return;
        if(selecting){lasso.add(new Notebook.Sample(a,b,1));return;}
        if(erase){eraseSweep(a,b,pressure);return;}
        if(active==null)return;
        markDirty(x,y);
        if(correction!=null){resizeCorrection(a,b);return;}
        Notebook.Sample prev=active.points.isEmpty()?null:active.points.get(active.points.size()-1);
        if(prev!=null&&sampleTime<prev.time)return;
        if(prev==null||Math.hypot(prev.x-a,prev.y-b)>.15){
            active.points.add(new Notebook.Sample(a,b,Math.max(.05f,Math.min(1,pressure)),sampleTime));
            if(jitterProtection&&StylusJitter.repair(active,getResources().getDisplayMetrics().density/
                (forwardedInputScale>0?forwardedInputScale:(float)viewport.state().scale()))&&active.points.size()>1024)
                professional.invalidateLive();
        }
    }
    Notebook.Sample interpolate(Notebook.Sample a,Notebook.Sample b,double t){return new Notebook.Sample((float)(a.x+(b.x-a.x)*t),(float)(a.y+(b.y-a.y)*t),(float)(a.pressure+(b.pressure-a.pressure)*t));}
    boolean canErase(Notebook.Stroke s){int category=s.brush==2?2:s.brush==8||s.brush==9?4:!s.shape.isEmpty()?8:1;if(eraseMode==2)return category==2;if(eraseMode==3)return (eraseCategories&category)!=0;return true;}
    final Set<Notebook.Stroke> eraseWorking=Collections.newSetFromMap(new IdentityHashMap<Notebook.Stroke,Boolean>());
    EraseIndex eraseIndex;
    private boolean crossesSheet(Notebook.Stroke stroke){
        float extent=horizontalFlow?paperW:paperH;
        for(Notebook.Sample point:stroke.points){float s=horizontalFlow?point.x:point.y;if(s<0||s>extent)return true;}
        return false;
    }
    void eraseSweep(float x,float y,float pressure){
        if(Math.abs(x)>10000000||Math.abs(y)>10000000)return;
        float radius=com.inkora.ink.EraserSize.radius(eraserWidth,getResources().getDisplayMetrics().density,forwardedInputScale>0?forwardedInputScale:(float)viewport.state().scale(),screenEraser,erasePressure&&pressureEraseAvailable?pressure:1);float ax=eraseHasPrevious?previousEraseX:x,ay=eraseHasPrevious?previousEraseY:y;eraseX=x;eraseY=y;eraseR=radius;eraseCursor=true;if(eraseHasPrevious&&Math.hypot(x-ax,y-ay)<.3)return;previousEraseX=x;previousEraseY=y;eraseHasPrevious=true;
        int anchor=viewport.state().page();
        if(!notebookFlow()){eraseSlice(anchor,ax,ay,x,y,radius);return;}
        float extent=horizontalFlow?paperW:paperH;
        float start=horizontalFlow?ax:ay,end=horizontalFlow?x:y;
        int first=ContinuousStroke.firstTouched(anchor,book.pages.size(),extent,start,end,radius);
        int last=ContinuousStroke.lastTouched(anchor,book.pages.size(),extent,start,end,radius);
        for(int page=first;page<=last;page++){
            float offset=(page-anchor)*extent;
            eraseSlice(page,ax-(horizontalFlow?offset:0),ay-(horizontalFlow?0:offset),
                x-(horizontalFlow?offset:0),y-(horizontalFlow?0:offset),radius);
        }
    }
    private void noteErase(int page,RectF dirty){if(page==viewport.state().page())layers.noteErase(dirty);}
    private void eraseSlice(int pageIndex,float ax,float ay,float x,float y,float radius){
        ArrayList<Notebook.Stroke> page=book.pages.get(pageIndex);
        PageState prior=erasePages.get(pageIndex);
        if(prior==null){prior=state(pageIndex);prior.owner=page;erasePages.put(pageIndex,prior);}
        EraseIndex index=eraseIndexes.get(pageIndex);
        if(index==null){index=new EraseIndex(this,prior.ink);eraseIndexes.put(pageIndex,index);}
        if(pageIndex==viewport.state().page())eraseIndex=index;
        Notebook.EraseMark mark=new Notebook.EraseMark(ax,ay,x,y,radius);
        imageEditor.eraseAttached(mark,pageIndex);
        RectF sweep=new RectF(Math.min(ax,x)-radius,Math.min(ay,y)-radius,
            Math.max(ax,x)+radius,Math.max(ay,y)+radius);
        HashSet<Integer> hit=new HashSet<>();
        for(EraseIndex.Chunk chunk:index.query(sweep)){
            int slot=chunk.slot;Notebook.Stroke stroke=page.get(slot);
            if(stroke.points.isEmpty()||!canErase(stroke)||(eraseMode!=4&&hit.contains(slot)))continue;
            Notebook.Stroke original=index.original.get(slot);
            for(int j=chunk.start;j<chunk.end;j++){
                Notebook.Sample q=original.points.get(j),p=original.points.get(Math.max(0,j-1));
                if(!com.inkora.ink.SweepMath.intersects(ax,ay,x,y,p.x,p.y,q.x,q.y,radius+stroke.size))continue;
                hit.add(slot);
                if(eraseMode==1){
                    noteErase(pageIndex,strokeBounds(stroke));
                    page.set(slot,stroke.emptyCopy());break;
                }
                Notebook.Stroke next=page.get(slot);
                if(!eraseWorking.contains(next)){
                    next=stroke.emptyCopy();next.shape=stroke.shape;
                    next.points.addAll(stroke.points);next.rawPoints.addAll(stroke.rawPoints);
                    next.eraseMarks.addAll(stroke.eraseMarks);eraseWorking.add(next);page.set(slot,next);
                }
                Notebook.EraseMark applied=eraseMode==4?
                    new Notebook.EraseMark(p.x,p.y,q.x,q.y,Math.max(1,stroke.size*1.2f)):mark;
                boolean covered=false;
                for(int z=next.eraseMarks.size()-1;z>=Math.max(0,next.eraseMarks.size()-32);z--){
                    Notebook.EraseMark old=next.eraseMarks.get(z);
                    if(com.inkora.ink.SweepMath.covers(old.ax,old.ay,old.bx,old.by,old.radius,
                        applied.ax,applied.ay,applied.bx,applied.by,applied.radius)){covered=true;break;}
                }
                if(!covered){
                    next.eraseMarks.add(applied);
                    Path mask=eraseMasks.get(next);if(mask!=null)addCapsule(mask,applied);
                    noteErase(pageIndex,new RectF(Math.min(applied.ax,applied.bx)-applied.radius-2,
                        Math.min(applied.ay,applied.by)-applied.radius-2,
                        Math.max(applied.ax,applied.bx)+applied.radius+2,Math.max(applied.ay,applied.by)+applied.radius+2));
                }
                if(eraseMode!=4)break;
            }
        }
    }
    void navigationStart(MotionEvent e){navigating=true;lastX=(e.getX(0)+e.getX(1))/2;lastY=(e.getY(0)+e.getY(1))/2;lastSpan=(float)Math.hypot(e.getX(0)-e.getX(1),e.getY(0)-e.getY(1));}
    boolean eligible(MotionEvent e,int i){return com.inkora.ink.InputPolicy.canInk(e.getToolType(i));}
    View gestureUndo; void dismissGestureUndo(){if(gestureUndo!=null&&gestureUndo.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)gestureUndo.getParent()).removeView(gestureUndo);gestureUndo=null;}
    boolean continuousStylus,continuousSelection,practiceGesture; long lastUnderlineTime; Notebook.Stroke lastGestureUnderline;
    private void begin(MotionEvent e,int i){if(!eligible(e,i))return;strokeCrossed=false;continuousStylus=e.getToolType(i)==MotionEvent.TOOL_TYPE_STYLUS;pointer=e.getPointerId(i);before=null;eraseWorking.clear();eraseIndex=null;erasing=eraser||e.getToolType(i)==MotionEvent.TOOL_TYPE_ERASER;if(lassoMode&&!erasing){selecting=true;selection.clear();lasso.clear();sample(e.getX(i),e.getY(i),e.getPressure(i),false);return;}if(erasing){beforeImages=new ArrayList<>(book.imagePage(viewport.state().page()));before=new ArrayList<>(page());eraseIndex=new EraseIndex(this,before);}eraseHasPrevious=false;eraseCursor=false;pressureEraseAvailable=eligible(e,i)&&e.getDevice()!=null&&e.getDevice().getMotionRange(MotionEvent.AXIS_PRESSURE,e.getSource())!=null;active=erasing?null:new Notebook.Stroke(color,width);if(active!=null){active.brush=brush;active.engine=brush==2||brush>=14&&brush<=17?1:3;active.squareNib=squareNib;active.behind=brush==2&&highlightBehind;active.nibAngle=nibAngle;if(tiltEnabled&&com.inkora.ink.FluidBrush.tilt(brush)&&eligible(e,i)&&e.getDevice()!=null&&e.getDevice().getMotionRange(MotionEvent.AXIS_TILT,e.getSource())!=null){float tilt=e.getAxisValue(MotionEvent.AXIS_TILT,i);if(Float.isFinite(tilt))active.tilt=Math.max(0,Math.min(1.5707963f,tilt));}active.smoothing=smoothing;active.sensitivity=sensitivity;if(getContext() instanceof MainActivity)((MainActivity)getContext()).intelligence.stamp(this,active);active.pressureEnabled=pressureEnabled&&eligible(e,i)&&e.getDevice()!=null&&e.getDevice().getMotionRange(MotionEvent.AXIS_PRESSURE,e.getSource())!=null;}sampleTime=e.getEventTime();sample(e.getX(i),e.getY(i),e.getPressure(i),erasing);armHold(e.getX(i),e.getY(i));}
    void rollback(){for(PageState state:erasePages.values()){int i=indexOfPage(state.owner);if(i>=0)restore(state,i);}erasePages.clear();eraseIndexes.clear();if(beforeImages!=null){book.imagePage(viewport.state().page()).clear();book.imagePage(viewport.state().page()).addAll(beforeImages);beforeImages=null;}eraseWorking.clear();eraseIndex=null;eraseCursor=false;eraseHasPrevious=false;endTransform(true);selecting=false;lasso.clear();cancelHold();if(before!=null){if(erasing)layers.invalidate();page().clear();page().addAll(before);}before=null;active=null;strokeCrossed=false;pointer=-1;}
    void commit(){
        eraseWorking.clear();eraseIndex=null;eraseCursor=false;eraseHasPrevious=false;
        if(selecting){selecting=false;pointer=-1;before=null;finishSelection();return;}
        removeCallbacks(holdTask);
        if(active!=null&&!strokeCrossed&&continuousStylus&&getContext() instanceof MainActivity&&
            ContinuousGestures.complete(this,((MainActivity)getContext()).intelligence)){
            active=null;correction=null;recognized=null;pointer=-1;before=null;invalidate();return;
        }
        if(continuousSelection){
            clearSelection();
            if(getContext() instanceof MainActivity)((MainActivity)getContext()).hideSelectionBar();
        }
        boolean modified=false;
        if(active!=null&&active.brush!=17&&!active.points.isEmpty()){
            Notebook.Stroke stroke=correction!=null?correction:active;
            stroke.recordedAt=active.recordedAt=System.currentTimeMillis();
            stroke.lectureId=active.lectureId;stroke.lectureMs=active.lectureMs;
            if(notebookFlow()&&(strokeCrossed||crossesSheet(stroke))){
                float extent=horizontalFlow?paperW:paperH;
                ArrayList<ContinuousStroke.Edit> batch=ContinuousStroke.append(book,
                    ContinuousStroke.split(stroke,viewport.state().page(),book.pages.size(),extent,horizontalFlow));
                if(!batch.isEmpty()){
                    layers.invalidate();
                    remember(new PageState(batch,true));
                    modified=true;
                }
            }else if(imageEditor.attachStroke(stroke)){
                modified=true;
            }else{
                int index=page().size();
                page().add(stroke);
                appendOnlyChange=true;
                remember(new PageState(1,index,active,null));
                if(correction!=null)remember(new PageState(3,index,stroke,active));
                modified=true;
            }
        }else if(erasing&&!erasePages.isEmpty()){
            ArrayList<PageState> edits=new ArrayList<>();
            for(Map.Entry<Integer,PageState> entry:erasePages.entrySet()){
                int i=entry.getKey();PageState prior=entry.getValue();
                ArrayList<Notebook.Stroke> sheet=book.pages.get(i);
                if(sheet.equals(prior.ink)&&book.imagePage(i).equals(prior.images))continue;
                if(eraseMode==1)sheet.removeIf(s->s.points.isEmpty());
                book.invalidateSnapshot(sheet);edits.add(prior);
            }
            erasePages.clear();eraseIndexes.clear();
            if(!edits.isEmpty()){
                if(book.infinite)infiniteBoard.invalidate();
                layers.invalidate();remember(new PageState(edits));modified=true;
            }
        }else if(before!=null&&(!page().equals(before)||
                (beforeImages!=null&&!beforeImages.equals(book.imagePage(viewport.state().page()))))){
            if(eraseMode==1)page().removeIf(s->s.points.isEmpty());
            if(book.infinite)infiniteBoard.invalidate();
            layers.invalidate();
            remember(new PageState(before,book.textPage(viewport.state().page()),
                beforeImages==null?book.imagePage(viewport.state().page()):beforeImages));
            modified=true;
        }
        beforeImages=null;before=null;active=null;correction=null;recognized=null;pointer=-1;strokeCrossed=false;
        try{if(modified)finish();else invalidate();}finally{appendOnlyChange=false;}
    }
    int transformPointer=-1,transformMode; float transformX,transformY; double editDx,editDy,editScale=1,editAngle; RectF editBounds; ArrayList<Notebook.Stroke> editOriginal; 
    RectF selectionBounds(){ArrayList<Notebook.Stroke> chosen=selected();if(chosen.isEmpty())return null;RectF b=new RectF(strokeBounds(chosen.get(0)));for(Notebook.Stroke s:chosen)b.union(strokeBounds(s));return b;}
    boolean startTransform(MotionEvent e,int index){if((!lassoMode&&!continuousSelection)||selected().isEmpty())return false;if(continuousSelection&&(!eligible(e,index)||getContext() instanceof MainActivity&&!((MainActivity)getContext()).prefs.getBoolean("gesture.move",true)))return false;Viewport.Point p=viewport.toDocument(e.getX(index),e.getY(index));RectF b=selectionBounds();if(b==null)return false;float radius=dp(22)/(float)viewport.state().scale(),x=(float)p.x(),y=(float)p.y();int mode=Math.hypot(x-b.right,y-b.bottom)<radius?2:Math.hypot(x-b.centerX(),y-(b.top-radius*1.6))<radius?3:b.contains(x,y)?1:0;if(mode==0)return false;transformPointer=e.getPointerId(index);transformMode=mode;editBounds=b;editOriginal=selected();transformX=x;transformY=y;editDx=editDy=editAngle=0;editScale=1;return true;}
    void moveTransform(float sx,float sy){Viewport.Point p=viewport.toDocument(sx,sy);double x=p.x(),y=p.y(),cx=editBounds.centerX(),cy=editBounds.centerY();if(transformMode==1){editDx=x-transformX;editDy=y-transformY;}else if(transformMode==2){double a=Math.max(1,Math.hypot(transformX-cx,transformY-cy));editScale=Math.max(.15,Math.min(8,Math.hypot(x-cx,y-cy)/a));}else editAngle=Math.atan2(y-cy,x-cx)-Math.atan2(transformY-cy,transformX-cx);invalidate();}
    void endTransform(boolean cancel){if(transformPointer<0)return;if(!cancel&&editOriginal!=null&&selectionPage==page()&&(Math.abs(editDx)+Math.abs(editDy)+Math.abs(editScale-1)+Math.abs(editAngle)>.001)){checkpoint();ArrayList<Notebook.Stroke> next=new ArrayList<>();for(Notebook.Stroke s:editOriginal){int i=page().indexOf(s);if(i<0)continue;Notebook.Stroke t=transform(s,s.color,(float)(s.size*editScale),editBounds.centerX(),editBounds.centerY(),editScale,editAngle,editDx,editDy);page().set(i,t);next.add(t);}selection.clear();selection.addAll(next);finish();}transformPointer=-1;editOriginal=null;editBounds=null;invalidate();}
    void drawSelection(Canvas c){paint.setColor(accent);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth((float)(2/viewport.state().scale()));paint.setPathEffect(new DashPathEffect(new float[]{8,6},0));if(selecting&&lasso.size()>1){Notebook.Sample first=lasso.get(0),last=lasso.get(lasso.size()-1);if(rectangleMode)c.drawRect(Math.min(first.x,last.x),Math.min(first.y,last.y),Math.max(first.x,last.x),Math.max(first.y,last.y),paint);else{Path path=new Path();path.moveTo(first.x,first.y);for(Notebook.Sample q:lasso)path.lineTo(q.x,q.y);path.close();c.drawPath(path,paint);}}else if(selectionPage==page()){RectF b=selectionBounds();if(b!=null){c.save();if(transformPointer>=0&&editBounds!=null){c.translate((float)editDx,(float)editDy);c.rotate((float)Math.toDegrees(editAngle),editBounds.centerX(),editBounds.centerY());c.scale((float)editScale,(float)editScale,editBounds.centerX(),editBounds.centerY());}c.drawRect(b,paint);paint.setPathEffect(null);float r=dp(6)/(float)viewport.state().scale(),gap=dp(35)/(float)viewport.state().scale();c.drawLine(b.centerX(),b.top,b.centerX(),b.top-gap,paint);paint.setStyle(Paint.Style.FILL);c.drawCircle(b.right,b.bottom,r,paint);c.drawCircle(b.centerX(),b.top-gap,r,paint);c.restore();}}paint.setPathEffect(null);paint.setStyle(Paint.Style.FILL);}
    boolean containsSelection(float x,float y){if(lasso.size()<2)return false;Notebook.Sample a=lasso.get(0),b=lasso.get(lasso.size()-1);if(rectangleMode)return x>=Math.min(a.x,b.x)&&x<=Math.max(a.x,b.x)&&y>=Math.min(a.y,b.y)&&y<=Math.max(a.y,b.y);boolean inside=false;for(int i=0,j=lasso.size()-1;i<lasso.size();j=i++){a=lasso.get(i);b=lasso.get(j);if((a.y>y)!=(b.y>y)&&x<(b.x-a.x)*(y-a.y)/(b.y-a.y)+a.x)inside=!inside;}return inside;}
    boolean intersectsSelection(Notebook.Stroke stroke){if(lasso.size()<2)return false;ArrayList<Notebook.Sample> outline=new ArrayList<>();if(rectangleMode){Notebook.Sample a=lasso.get(0),b=lasso.get(lasso.size()-1);outline.add(a);outline.add(new Notebook.Sample(b.x,a.y,1));outline.add(b);outline.add(new Notebook.Sample(a.x,b.y,1));}else outline.addAll(lasso);for(int i=0;i<stroke.points.size();i++){Notebook.Sample b=stroke.points.get(i),a=stroke.points.get(Math.max(0,i-1));if(containsSelection(b.x,b.y))return true;for(int j=0;j<outline.size();j++){Notebook.Sample c=outline.get(j),d=outline.get((j+1)%outline.size());if(com.inkora.ink.SelectionMath.crosses(a.x,a.y,b.x,b.y,c.x,c.y,d.x,d.y,stroke.size/2))return true;}}return false;}
    void finishSelection(){selection.clear();selectionPage=page();for(Notebook.Stroke s:page())if(intersectsSelection(s))selection.add(s);lasso.clear();invalidate();if(!selection.isEmpty()&&selectionReady!=null)post(selectionReady);}
    ArrayList<Notebook.Stroke> selected(){return selectionPage==page()?new ArrayList<>(selection):new ArrayList<>();}
    void clearSelection(){continuousSelection=false;endTransform(true);selection.clear();selectionPage=null;invalidate();}
    Notebook.Stroke transform(Notebook.Stroke source,int color,float size,double cx,double cy,double scale,double angle,double dx,double dy){Notebook.Stroke s=new Notebook.Stroke(color,size);s.recordedAt=source.recordedAt;s.lectureId=source.lectureId;s.lectureMs=source.lectureMs;s.engine=source.engine;s.phaseStart=source.phaseStart;s.phaseEnd=source.phaseEnd;s.brush=source.brush;s.tilt=source.tilt;s.smoothing=source.smoothing;s.sensitivity=source.sensitivity;s.pressureEnabled=source.pressureEnabled;s.squareNib=source.squareNib;s.behind=source.behind;s.nibAngle=source.nibAngle+(float)angle;s.shape=source.shape;for(Notebook.Sample q:source.points)s.points.add(transformSample(q,cx,cy,scale,angle,dx,dy));for(Notebook.Sample q:source.rawPoints)s.rawPoints.add(transformSample(q,cx,cy,scale,angle,dx,dy));for(Notebook.EraseMark m:source.eraseMarks){Notebook.Sample a=transformSample(new Notebook.Sample(m.ax,m.ay,1),cx,cy,scale,angle,dx,dy),b=transformSample(new Notebook.Sample(m.bx,m.by,1),cx,cy,scale,angle,dx,dy);s.eraseMarks.add(new Notebook.EraseMark(a.x,a.y,b.x,b.y,(float)(m.radius*scale)));}return s;}
    Notebook.Sample transformSample(Notebook.Sample q,double cx,double cy,double scale,double a,double dx,double dy){double x=(q.x-cx)*scale,y=(q.y-cy)*scale;return new Notebook.Sample((float)(cx+x*Math.cos(a)-y*Math.sin(a)+dx),(float)(cy+x*Math.sin(a)+y*Math.cos(a)+dy),q.pressure,q.time);}
    void editSelection(int action){ArrayList<Notebook.Stroke> chosen=selected();if(chosen.isEmpty())return;RectF b=new RectF(strokeBounds(chosen.get(0)));for(Notebook.Stroke s:chosen)b.union(strokeBounds(s));checkpoint();ArrayList<Notebook.Stroke> page=page();if(action==0)page.removeAll(chosen);else for(Notebook.Stroke s:chosen){int i=page.indexOf(s);Notebook.Stroke next=transform(s,action==2?(color&0xffffff)|(s.color&0xff000000):s.color,action==3?width:s.size,b.centerX(),b.centerY(),action==4?1.25:1,action==5?Math.PI/2:0,action==1||action==6?25:0,action==1||action==6?25:0);if(action==1)page.add(next);else page.set(i,next);}clearSelection();finish();}
    void refineSelection(float smoothing){ArrayList<Notebook.Stroke> chosen=selected();if(chosen.isEmpty())return;checkpoint();for(Notebook.Stroke old:chosen){int i=page().indexOf(old);if(i<0)continue;Notebook.Stroke next=transform(old,old.color,old.size,0,0,1,0,0,0);next.smoothing=smoothing;next.engine=old.engine==3?3:old.engine>=2&&old.brush==8?2:1;if(next.brush<0)next.brush=0;page().set(i,next);}clearSelection();finish();}
    void opacitySelection(int alpha){ArrayList<Notebook.Stroke> chosen=selected();if(chosen.isEmpty())return;checkpoint();for(Notebook.Stroke old:chosen){int i=page().indexOf(old);if(i>=0)page().set(i,transform(old,(old.color&0xffffff)|(alpha<<24),old.size,0,0,1,0,0,0));}clearSelection();finish();}
    void pasteSelection(ArrayList<Notebook.Stroke> source){if(source.isEmpty())return;checkpoint();for(Notebook.Stroke s:source)page().add(transform(s,s.color,s.size,0,0,1,0,25,25));clearSelection();finish();}
    Notebook.Stroke correction; SmartShape.Result recognized; float holdX,holdY; double shapeCx,shapeCy,holdRadius;
    final Runnable holdTask=()->recognizeHold();
    void cancelHold(){removeCallbacks(holdTask);correction=null;recognized=null;}
    void armHold(float x,float y){removeCallbacks(holdTask);holdX=x;holdY=y;if(smartHold&&active!=null&&active.brush!=17&&!erasing)postDelayed(holdTask,holdDelay);}
    void recognizeHold(){if(active==null||pointer<0||erasing||!smartHold||correction!=null)return;ArrayList<SmartShape.Point> raw=new ArrayList<>();for(Notebook.Sample q:active.points)raw.add(new SmartShape.Point(q.x,q.y));recognized=SmartShape.recognize(raw,dp(36)/viewport.state().scale(),snapAngles);if(recognized==null)return;double minX=Double.MAX_VALUE,minY=Double.MAX_VALUE,maxX=-Double.MAX_VALUE,maxY=-Double.MAX_VALUE;for(SmartShape.Point q:recognized.points){minX=Math.min(minX,q.x);minY=Math.min(minY,q.y);maxX=Math.max(maxX,q.x);maxY=Math.max(maxY,q.y);}shapeCx=(minX+maxX)/2;shapeCy=(minY+maxY)/2;Viewport.Point hold=viewport.toDocument(holdX,holdY);holdRadius=Math.max(1,Math.hypot(hold.x()-shapeCx,hold.y()-shapeCy));resizeCorrection((float)hold.x(),(float)hold.y());performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);invalidate();}
    void resizeCorrection(float x,float y){if(recognized==null||active==null)return;Notebook.Stroke fixed=active.emptyCopy();fixed.shape=recognized.kind;fixed.rawPoints.addAll(active.points);float pressure=0;for(Notebook.Sample q:active.points)pressure+=q.pressure;pressure/=Math.max(1,active.points.size());double ratio=Math.max(.2,Math.min(5,Math.hypot(x-shapeCx,y-shapeCy)/holdRadius));for(int j=0;j<recognized.points.size();j++){SmartShape.Point q=recognized.points.get(j);double px=shapeCx+(q.x-shapeCx)*ratio,py=shapeCy+(q.y-shapeCy)*ratio;if(recognized.kind.equals("line")){SmartShape.Point start=recognized.points.get(0);if(j==0){px=start.x;py=start.y;}else{Viewport.Point hold=viewport.toDocument(holdX,holdY);double dx=q.x+(x-hold.x())-start.x,dy=q.y+(y-hold.y())-start.y;double len=Math.hypot(dx,dy),angle=Math.atan2(dy,dx);if(snapAngles)angle=Math.round(angle/(Math.PI/12))*(Math.PI/12);else if(Math.abs(Math.sin(angle))<.10||Math.abs(Math.cos(angle))<.10)angle=Math.round(angle/(Math.PI/2))*(Math.PI/2);px=start.x+len*Math.cos(angle);py=start.y+len*Math.sin(angle);}}fixed.points.add(new Notebook.Sample((float)px,(float)py,pressure));}correction=fixed;invalidate();}
    boolean flow(){return !book.infinite&&pageFlow&&(book.pdf.isEmpty()||pdfStrip!=null)&&Math.abs(viewport.state().angle())<.00001;}
    boolean canScroll(){return flow()&&!viewport.isLocked(horizontalFlow?Viewport.HORIZONTAL:Viewport.VERTICAL)&&!viewport.isLocked(Viewport.PAGE);}
    boolean notebookFlow(){return flow()&&book.pdf.isEmpty();}
    double flowGap(){return book.pdf.isEmpty()?0:GAP;}
    double stride(){return PageFlow.stride(horizontalFlow?paperW:paperH,flowGap());}
    float dp(float d){return d*getResources().getDisplayMetrics().density;}
    int hit(float x,float y){if(book.infinite)return 0;Viewport.Point q=viewport.toDocument(x,y);if(pdfStrip!=null&&flow()){boolean h=horizontalFlow;int p=pdfStrip.hit(pdfStrip.offset(viewport.state().page(),h)+(h?q.x():q.y()),h);return p>=0&&(h?q.y():q.x())>=0&&(h?q.y():q.x())<=(h?pdfStrip.heights[p]:pdfStrip.widths[p])?p:-1;}if(flow()&&horizontalFlow){if(q.y()<0||q.y()>paperH)return -1;return PageFlow.pageAt(q.x(),viewport.state().page(),book.pages.size(),paperW,flowGap());}if(q.x()<0||q.x()>paperW)return -1;return flow()?PageFlow.pageAt(q.y(),viewport.state().page(),book.pages.size(),paperH,flowGap()):q.y()>=0&&q.y()<=paperH?viewport.state().page():-1;}
    boolean focusPage(int page){int old=viewport.state().page();if(page==old)return true;double step=pdfStrip==null?stride():(pdfStrip.offset(page,horizontalFlow)-pdfStrip.offset(old,horizontalFlow))/(page-old);boolean moved=viewport.movementLocked()?viewport.rebaseForEditing(page,book.pages.size(),step,horizontalFlow):horizontalFlow?viewport.rebasePageHorizontal(page,book.pages.size(),step):viewport.rebasePage(page,book.pages.size(),step);if(moved&&pdfStrip!=null){syncPdfPage();layers.invalidate();clearSelection();}return moved;}
    double bottomLimit(){Viewport.State v=viewport.state();if(pdfStrip!=null)return pdfStrip.low(v.page(),horizontalFlow,v.scale(),horizontalFlow?getWidth():getHeight(),dp(12));return PageFlow.bottomLimit(v.page(),book.pages.size(),v.scale(),horizontalFlow?paperW:paperH,flowGap(),horizontalFlow?getWidth():getHeight(),dp(12));}
    boolean canAppendPage(){return notebookFlow()&&!practiceGesture&&canScroll();}
    float pullThreshold(){return dp(54);}

    void drag(float dx,float dy,boolean allowPull,long time){
        if(!canScroll()){
            if(!flow())viewport.pan(dx,dy);
            else if(horizontalFlow)viewport.pan(0,dy);
            else viewport.pan(dx,0);
            pagePull.reset();
            return;
        }
        Viewport.State state=viewport.state();
        double bottom=bottomLimit();

        double top=topLimit();
        double current=horizontalFlow?state.x():state.y();
        boolean pull=allowPull&&canAppendPage();
        double axisDelta=horizontalFlow?dx:dy;
        double target=pull?com.inkora.ink.PagePull.resistedPosition(current,axisDelta,bottom,top,dp(96)):
            PageFlow.pan(current,axisDelta,bottom,top);
        double cross=horizontalFlow?state.y():state.x();
        double crossDelta=horizontalFlow?dy:dx;
        double secondary=pdfStrip!=null?cross+crossDelta:PageFlow.crossAxis(cross,crossDelta,
            (horizontalFlow?paperH:paperW)*state.scale(),horizontalFlow?getHeight():getWidth());
        viewport.pan(horizontalFlow?target-current:secondary-cross,
            horizontalFlow?secondary-cross:target-current);
        updateScrollDirection(target - current);
        if(pull){
            boolean ready=pagePull.ready(pullThreshold());
            pagePull.track(scrollPosition(),bottom,time);
            if(!ready&&pagePull.ready(pullThreshold())){
                android.view.accessibility.AccessibilityManager accessibility=getContext().getSystemService(android.view.accessibility.AccessibilityManager.class);
                if(accessibility!=null&&accessibility.isTouchExplorationEnabled())
                    announceForAccessibility(arabic?"أفلت لإضافة صفحة":"Release to add a page");
            }
        }
        else pagePull.reset();
    }
    void settle(boolean add){
        pagePull.reset();
        if(!canScroll()){settlePosition();return;}
        if(add&&canAppendPage()){
            int previous=book.pages.size()-1;
            int index=book.pages.size();
            book.pages.add(new ArrayList<>());
            if(horizontalFlow?viewport.rebasePageHorizontal(index,book.pages.size(),stride()):
                    viewport.rebasePage(index,book.pages.size(),stride())){
                if(book.pagePaper.containsKey(previous))book.pagePaper.put(index,book.pagePaper.get(previous));
                book.pageTemplates.put(book.pageId(index),book.templateFor(previous));
                clearSelection();
                finish();
                animatePageAxis(dp(12));
                return;
            }
            book.pages.remove(index);
        }
        Viewport.State state=viewport.state();
        double bottom=bottomLimit();
        double current=horizontalFlow?state.x():state.y();
        double clamped=Math.max(bottom,Math.min(topLimit(),current));
        if(current!=clamped){
            if(notebookFlow()){
                animatePageAxis(clamped);
                return;
            }
            panOnScrollAxis(clamped-current);
        }
        focusVisiblePage();
        settlePosition();
    }

    private int visiblePage(){
        Viewport.State state=viewport.state();
        if(!flow())return state.page();
        double pos=((horizontalFlow?getWidth():getHeight())*.45-
            (horizontalFlow?state.x():state.y()))/state.scale();
        int visible=pdfStrip!=null?pdfStrip.slot(pdfStrip.offset(state.page(),horizontalFlow)+pos,horizontalFlow):
            PageFlow.pageAt(pos,state.page(),book.pages.size(),horizontalFlow?paperW:paperH,flowGap());
        return visible>=0?visible:state.page();
    }

    private void focusVisiblePage(){focusPage(visiblePage());}

    void stopPageMotion(){
        android.animation.ValueAnimator motion=pageMotion;
        pageMotion=null;
        if(motion!=null)motion.cancel();
        if(momentum!=null)momentum.forceFinished(true);
    }

    private void animatePageAxis(double target){
        stopPageMotion();
        double initial=scrollPosition();
        if(Math.abs(target-initial)<1||!android.animation.ValueAnimator.areAnimatorsEnabled()||
            getContext() instanceof MainActivity&&!UiPerformance.motion((MainActivity)getContext())){
            panOnScrollAxis(target-initial);
            focusVisiblePage();
            settlePosition();
            return;
        }
        android.animation.ValueAnimator motion=android.animation.ValueAnimator.ofFloat(0,1);
        pageMotion=motion;
        motion.setDuration(220);
        motion.setInterpolator(new android.view.animation.DecelerateInterpolator());
        motion.addUpdateListener(animation->{
            if(!canScroll()){stopPageMotion();finish();return;}
            double offset=initial+(target-initial)*(float)animation.getAnimatedValue();
            panOnScrollAxis(offset-scrollPosition());
            invalidate();
        });
        motion.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator animation){
                if(pageMotion!=animation)return;
                pageMotion=null;
                focusVisiblePage();
                settlePosition();
            }
        });
        motion.start();
    }
    void drawPull(Canvas canvas){
        Viewport.State state=viewport.state();
        float edge=(float)(scrollPosition()+((book.pages.size()-1-state.page())*stride()+
                (horizontalFlow?paperW:paperH))*state.scale());
        float extent=horizontalFlow?getWidth():getHeight();
        float radius=Math.min(dp(18),(extent-edge)/2-dp(2));
        if(radius<dp(4))return;
        float axis=(edge+extent)/2;
        float x=horizontalFlow?axis:getWidth()/2f;
        float y=horizontalFlow?getHeight()/2f:axis;
        float progress=(float)Math.min(1,pagePull.distance()/pullThreshold());
        float glyph=radius*.46f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(dark?0xff424248:0xffb1b0b8);
        canvas.drawCircle(x,y,radius,paint);
        paint.setColor(accent);
        canvas.drawArc(x-radius,y-radius,x+radius,y+radius,-90,360*progress,false,paint);
        paint.setAlpha(progress>=1?255:160);
        canvas.drawRoundRect(x-glyph,y-glyph*1.2f,x+glyph,y+glyph*1.2f,dp(2),dp(2),paint);
        canvas.drawLine(x-glyph*.5f,y,x+glyph*.5f,y,paint);
        canvas.drawLine(x,y-glyph*.5f,x,y+glyph*.5f,paint);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
    }

    private boolean finger(MotionEvent event,int index){return event.getToolType(index)==MotionEvent.TOOL_TYPE_FINGER;}

    private void resetFinger(){
        scrollPointer=-1;scrollGesture=false;canPullGesture=false;fingerMoved=false;navigating=false;
        headerReveal.cancel();
        pagePull.reset();
        if(fingerVelocity!=null){fingerVelocity.recycle();fingerVelocity=null;}
    }

    private void moveFinger(float x,float y,long time){
        if(!fingerMoved){
            if(Math.hypot(x-lastX,y-lastY)<ViewConfiguration.get(getContext()).getScaledTouchSlop())return;
            fingerMoved=true;
        }
        float dx=x-lastX,dy=y-lastY;
        if(getContext() instanceof MainActivity){
            MainActivity activity=(MainActivity)getContext();
            boolean horizontal=flow()&&horizontalFlow;
            Viewport.State before=viewport.state();
            drag(dx,dy,canPullGesture,time);
            ImmersiveEditor editor=activity.immersive;
            if(editor!=null&&activity.ink==this&&!book.infinite&&!viewport.isLocked(Viewport.PAGE)){
                Viewport.State after=viewport.state();
                double movement=horizontal?after.x()-before.x():after.y()-before.y();
                if(headerReveal.move((float)movement,horizontal?dy:dx,dp(28)))editor.revealForEarlierPages();
            }
        }else drag(dx,dy,canPullGesture,time);
        lastX=x;lastY=y;
    }

    private boolean canceled(MotionEvent event){
        return android.os.Build.VERSION.SDK_INT>=33&&(event.getFlags()&MotionEvent.FLAG_CANCELED)!=0;
    }

    private void startPen(MotionEvent event,int index){
        if(!eligible(event,index))return;
        if((eraser||event.getToolType(index)==MotionEvent.TOOL_TYPE_ERASER)
                &&getContext() instanceof MainActivity)
            ((MainActivity)getContext()).flushBeforeInPlaceEdit();
        if(previews!=null)previews.pause();
        if(canAppendPage()&&scrollPosition()<bottomLimit())
            panOnScrollAxis(bottomLimit()-scrollPosition());
        int page=hit(event.getX(index),event.getY(index));
        if(page>=0&&focusPage(page)){
            begin(event,index);
            if(radial!=null)radial.arm(event,index);
        }
    }
    /** Render and commit only samples from the pen that started this stroke. */
    private boolean continuePen(MotionEvent event,int action){
        if(pointer<0)return false;
        int index=event.findPointerIndex(pointer);
        boolean lift=(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP)
            &&event.getPointerId(event.getActionIndex())==pointer;
        if(action==MotionEvent.ACTION_CANCEL||index<0||!eligible(event,index)||lift&&canceled(event)){
            imageEditor.cancelLong();
            rollback();
            resetFinger();
            finish();
            return true;
        }
        if(action==MotionEvent.ACTION_MOVE){
            for(int h=0;h<event.getHistorySize();h++){
                sampleTime=event.getHistoricalEventTime(h);
                sample(event.getHistoricalX(index,h),event.getHistoricalY(index,h),
                    event.getHistoricalPressure(index,h),erasing);
            }
            sampleTime=event.getEventTime();
            sample(event.getX(index),event.getY(index),event.getPressure(index),erasing);
            if(correction==null&&Math.hypot(event.getX(index)-holdX,event.getY(index)-holdY)>dp(3))
                armHold(event.getX(index),event.getY(index));
            postInvalidateOnAnimation();
            dirtySet=false;
        }else if(lift){
            imageEditor.cancelLong();
            sampleTime=event.getEventTime();
            sample(event.getX(index),event.getY(index),event.getPressure(index),erasing);
            commit();
            resetFinger();
        }
        return true;
    }

    @Override public boolean onTouchEvent(MotionEvent e){
        android.os.Trace.beginSection(e.getActionMasked()==MotionEvent.ACTION_DOWN
                ?"INKORA input down":e.getActionMasked()==MotionEvent.ACTION_UP
                ?"INKORA input up":"INKORA input event");
        try{
            if(android.os.Build.VERSION.SDK_INT>=29&&android.os.Trace.isEnabled()
                    &&(e.getToolType(0)==MotionEvent.TOOL_TYPE_STYLUS
                    ||e.getToolType(0)==MotionEvent.TOOL_TYPE_ERASER)){
                android.os.Trace.setCounter("INKORA newest pen sample age ms",
                        android.os.SystemClock.uptimeMillis()-e.getEventTime());
            }
            return handleTouch(e);
        }
        finally{android.os.Trace.endSection();}
    }

    private boolean handleTouch(MotionEvent e){
        if(!isEnabled()||pdfLoading)return true;
        int action=e.getActionMasked(),index=e.getActionIndex();
        if(practiceGesture&&getParent()!=null){
            if(action==MotionEvent.ACTION_DOWN&&eligible(e,index))getParent().requestDisallowInterceptTouchEvent(true);
            else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)
                getParent().requestDisallowInterceptTouchEvent(false);
        }
        if(action==MotionEvent.ACTION_DOWN){
            stopPageMotion();
            dismissGestureUndo();
            if(activate!=null)activate.run();
        }
        boolean fingerNavigation=scrollGesture||navigating||finger(e,0);
        if(radial!=null&&radial.touch(e))return true;
        if(action!=MotionEvent.ACTION_DOWN&&continuePen(e,action))return true;
        if(!fingerNavigation&&imageEditor.touch(e))return true;
        if(action==MotionEvent.ACTION_DOWN&&e.getToolType(index)==MotionEvent.TOOL_TYPE_STYLUS
                &&startTransform(e,index))return true;
        if(transformPointer>=0){
            int owner=e.findPointerIndex(transformPointer);
            if(action==MotionEvent.ACTION_CANCEL||owner<0||e.getToolType(owner)!=MotionEvent.TOOL_TYPE_STYLUS)
                endTransform(true);
            else if(action==MotionEvent.ACTION_MOVE)moveTransform(e.getX(owner),e.getY(owner));
            else if((action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP)&&index==owner)
                endTransform(canceled(e));
            return true;
        }
        if(action==MotionEvent.ACTION_DOWN){
            rollback();
            resetFinger();
            if(finger(e,index)){

                scrollPointer=e.getPointerId(index);
                scrollGesture=!practiceGesture;
                if(scrollGesture)headerReveal.start();
                canPullGesture=canAppendPage();
                lastX=e.getX(index);lastY=e.getY(index);
                if(canScroll()){fingerVelocity=VelocityTracker.obtain();fingerVelocity.addMovement(e);}
            }else startPen(e,index);
            invalidate();
            return true;
        }
        if(action==MotionEvent.ACTION_POINTER_DOWN){
            imageEditor.cancelLong();
            headerReveal.cancel();
            // Palm and other non-finger contacts do not enter pinch or the page-pull gate.
            if(!eligible(e,index)&&!finger(e,index))return true;
            if(scrollGesture&&pagePull.distance()>0&&canAppendPage()){
                panOnScrollAxis(bottomLimit()-scrollPosition());
                finish();
            }
            stopPageMotion();
            resetFinger();
            if(eligible(e,index))startPen(e,index);
            else if(e.getPointerCount()==2&&finger(e,0)&&finger(e,1))navigationStart(e);
            invalidate();
            return true;
        }
        if(action==MotionEvent.ACTION_MOVE){
            imageEditor.checkLong(e);
            if(navigating&&e.getPointerCount()==2&&finger(e,0)&&finger(e,1)){
                float cx=(e.getX(0)+e.getX(1))/2,cy=(e.getY(0)+e.getY(1))/2;
                float span=(float)Math.hypot(e.getX(0)-e.getX(1),e.getY(0)-e.getY(1));
                boolean pageLocked=flow()&&viewport.isLocked(Viewport.PAGE);
                if(lastSpan>0&&span>0)viewport.pinch(span/lastSpan,lastX,lastY,
                    pageLocked&&horizontalFlow?lastX:cx,pageLocked&&!horizontalFlow?lastY:cy);

                lastX=cx;lastY=cy;lastSpan=span;
                updateVisiblePageIndicator();
                postInvalidateOnAnimation();
            }else if(scrollGesture&&e.getPointerCount()==1&&finger(e,0)&&e.getPointerId(0)==scrollPointer){
                if(fingerVelocity!=null)fingerVelocity.addMovement(e);
                for(int h=0;h<e.getHistorySize();h++)
                    moveFinger(e.getHistoricalX(0,h),e.getHistoricalY(0,h),e.getHistoricalEventTime(h));
                moveFinger(e.getX(),e.getY(),e.getEventTime());
                updateVisiblePageIndicator();
                postInvalidateOnAnimation();
            }
            return true;
        }
        if(action==MotionEvent.ACTION_POINTER_UP||action==MotionEvent.ACTION_UP){
            imageEditor.cancelLong();
            if(action==MotionEvent.ACTION_POINTER_UP&&navigating){
                // Continue with the remaining finger, without re-arming page insertion.
                navigating=false;
                if(e.getPointerCount()==2&&finger(e,1-index)){
                    int remaining=1-index;
                    scrollGesture=true;scrollPointer=e.getPointerId(remaining);
                    canPullGesture=false;fingerMoved=true;
                    lastX=e.getX(remaining);lastY=e.getY(remaining);
                    if(!canceled(e)&&canScroll()){fingerVelocity=VelocityTracker.obtain();fingerVelocity.addMovement(e);}
                }
            }
            if(action==MotionEvent.ACTION_UP){
                boolean direct=scrollGesture&&finger(e,index)&&e.getPointerId(index)==scrollPointer;
                if(direct&&!canceled(e))
                    moveFinger(e.getX(index),e.getY(index),e.getEventTime());
                boolean fling=false;float velocity=0;
                if(fingerVelocity!=null){
                    fingerVelocity.addMovement(e);
                    int maximum=ViewConfiguration.get(getContext()).getScaledMaximumFlingVelocity();
                    fingerVelocity.computeCurrentVelocity(1000,maximum);
                    velocity=horizontalFlow?fingerVelocity.getXVelocity(scrollPointer):fingerVelocity.getYVelocity(scrollPointer);
                    fling=velocity<-dp(1450);
                }
                boolean overEnd=pagePull.distance()>0;
                boolean add=pagePull.release(e.getEventTime(),pullThreshold(),
                    direct&&canPullGesture&&canAppendPage()&&!canceled(e),fling);
                boolean animate=direct&&fingerMoved&&!canceled(e)&&!add&&!overEnd&&startMomentum(velocity);
                if((scrollGesture||navigating)&&!animate)settle(add);
                resetFinger();
                invalidate();
                performClick();
            }
            return true;
        }
        if(action==MotionEvent.ACTION_CANCEL){
            imageEditor.cancelLong();
            rollback();
            if(scrollGesture||navigating)settle(false);else finish();
            resetFinger();
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    @Override public boolean onGenericMotionEvent(MotionEvent event){
        if(event.getAction()!=MotionEvent.ACTION_SCROLL)return super.onGenericMotionEvent(event);
        stopPageMotion();
        drag(-event.getAxisValue(MotionEvent.AXIS_HSCROLL)*48,
            -event.getAxisValue(MotionEvent.AXIS_VSCROLL)*48,false,event.getEventTime());
        settle(false);
        return true;
    }
}
