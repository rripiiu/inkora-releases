package com.inkora.app;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import com.inkora.ink.FolderPaths;
import java.util.*;
import org.json.JSONArray;

/** Linked notebook, section and page lists with a single read-only page preview. */
final class FoldersWorkspace {
    private static final int FOLDER=0,NOTE=1,SECTION=2,PAGE=3;
    private final MainActivity a;
    private final LinearLayout chrome,body,crumb,selectionActions;
    private final View search;
    private final FrameLayout host;
    private final ListView[] lists=new ListView[3];
    private final int[] first=new int[3],offset=new int[3];
    private final ArrayList<Row> library=new ArrayList<>();
    private final ArrayList<View> extraTargets=new ArrayList<>();
    private final int[] screen=new int[2],rowScreen=new int[2];
    private final Rect hitRect=new Rect();
    private Notebook note;
    private String selectedNote,selectedSection,selectedPage,location;
    private int step;
    private Row drag;
    private View origin,target;
    private FolderDragOrder.Drop drop=FolderDragOrder.Drop.NONE;
    private float x,y;
    private boolean inside,searchOpen,saving,deferred;
    boolean editing;
    private final boolean wide;
    private final Design.Icon edit;
    private final TextView dropHint;

    private static final class Row {
        final int kind;
        final String id,title,detail,glyph;
        final Object value;
        Row(int kind,String id,String title,String detail,String glyph,Object value){
            this.kind=kind;this.id=id;this.title=title;this.detail=detail;this.glyph=glyph;this.value=value;
        }
    }

    FoldersWorkspace(MainActivity a,LinearLayout parent,View search){
        this(a,parent,search,false,a.getResources().getConfiguration().screenWidthDp);
    }

    FoldersWorkspace(MainActivity a,LinearLayout parent,View search,boolean embedded,int availableDp){
        this.a=a;this.search=search;
        android.content.res.Configuration c=a.getResources().getConfiguration();
        wide=availableDp>=900&&c.fontScale<1.45f;
        selectedNote=a.prefs.getString("browser.note","");
        selectedSection=a.prefs.getString("browser.section",NotebookSections.DEFAULT);
        selectedPage=a.prefs.getString("browser.page","");
        step=Math.min(3,Math.max(0,a.prefs.getInt("browser.step",0)));
        chrome=a.horizontal();chrome.setGravity(Gravity.CENTER_VERTICAL);
        Design.Icon folderGlyph=new Design.Icon(a,"folder",a.design.text);
        folderGlyph.setFocusable(false);
        folderGlyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chrome.addView(folderGlyph,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));
        TextView folderTitle=a.heading(t("Folders","المجلدات"),26);
        if(!embedded)a.libraryTitle=folderTitle;
        chrome.addView(folderTitle,new LinearLayout.LayoutParams(0,-2,1));
        chrome.addView(a.icon("search",t("Search","بحث"),this::search));
        edit=a.icon("FilePenLine",t("Edit","تحرير"),this::toggleEditing);
        chrome.addView(edit);
        Design.Icon more=a.icon("more",t("Folder options","خيارات المجلدات"),()->{});
        more.setOnClickListener(v->options(v));
        chrome.addView(more);
        if(!embedded)parent.addView(chrome);
        parent.addView(search,new LinearLayout.LayoutParams(-1,-2));search.setVisibility(View.GONE);
        crumb=a.horizontal();crumb.setGravity(Gravity.CENTER_VERTICAL);
        HorizontalScrollView crumbs=new HorizontalScrollView(a);crumbs.setHorizontalScrollBarEnabled(false);
        crumbs.addView(crumb);parent.addView(crumbs,new LinearLayout.LayoutParams(-1,-2));
        selectionActions=a.vertical();parent.addView(selectionActions);
        host=new FrameLayout(a);parent.addView(host,new LinearLayout.LayoutParams(-1,0,1));
        body=a.horizontal();host.addView(body,new FrameLayout.LayoutParams(-1,-1));
        dropHint=a.label("",13);dropHint.setGravity(Gravity.CENTER);
        dropHint.setPadding(a.dp(12),a.dp(5),a.dp(12),a.dp(5));dropHint.setTextColor(a.design.accentText);
        dropHint.setBackground(Design.rounded(a.design.accent,0,a.dp(16)));
        FrameLayout.LayoutParams feedback=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        feedback.topMargin=a.dp(4);host.addView(dropHint,feedback);dropHint.setVisibility(View.GONE);
        host.setOnDragListener((view,event)->drag(event));
    }

    private String t(String en,String ar){return a.tr(en,ar);}
    private boolean editable(){return note!=null&&note.pdf.isEmpty()&&!note.infinite
        &&!a.noteLock.requiresUnlock(note.id);}

    boolean back(){
        if(drag!=null){origin.cancelDragAndDrop();return true;}
        if(editing){editing=false;render();return true;}
        if(searchOpen){search();return true;}
        if(!wide&&step>0){step--;remember();render();return true;}
        if(!a.folderPath.isEmpty()){
            folder(new FolderNavigation.Destination(a.projectId,FolderPaths.parent(a.folderPath),""));
            return true;
        }
        if(!a.projectId.isEmpty()){folder(new FolderNavigation.Destination("","",""));return true;}
        return false;
    }
    void toggleEditing(){editing=!editing;render();}
    void search(){
        searchOpen=!searchOpen;
        search.setVisibility(searchOpen?View.VISIBLE:View.GONE);
        android.view.inputmethod.InputMethodManager keyboard=a.getSystemService(android.view.inputmethod.InputMethodManager.class);
        if(searchOpen){if(!wide){step=0;render();}a.libraryInput.requestFocus();keyboard.showSoftInput(a.libraryInput,0);}
        else{a.libraryInput.setText("");a.query="";keyboard.hideSoftInputFromWindow(a.libraryInput.getWindowToken(),0);a.libraryInput.clearFocus();render();}
    }

    private void remember(){
        a.prefs.edit().putString("browser.project",a.projectId).putString("browser.folder",a.folderPath)
            .putString("browser.note",selectedNote).putString("browser.section",selectedSection)
            .putString("browser.page",selectedPage).putInt("browser.step",step).apply();
    }
    void reveal(Notebook document){
        a.projectId=document.project;a.folderPath=document.folder;a.query="";
        selectedNote=document.id;selectedPage=document.pageId(Math.min(document.pages.size()-1,document.viewport.state().page()));
        selectedSection=document.sections.section(selectedPage);step=0;remember();render();
    }
    private void folder(FolderNavigation.Destination d){
        a.projectId=d.project;a.folderPath=d.path;a.query="";
        if(searchOpen)search();
        selectedNote="";selectedPage="";selectedSection=NotebookSections.DEFAULT;step=0;
        remember();render();
    }
    static String folderId(String project,String path){return project+":"+path;}
    private String key(String kind){return LibraryArrangement.key(kind,a.projectId,a.folderPath);}

    private void gather(){
        library.clear();
        boolean searching=!a.query.isEmpty();
        List<FolderNavigation.Destination> dirs=new ArrayList<>();
        for(String path:FolderNavigation.paths(a,a.projectId,a.libraryCache))
            if(FolderPaths.parent(path).equals(a.folderPath))dirs.add(new FolderNavigation.Destination(a.projectId,path,FolderPaths.name(path)));
        if(a.projectId.isEmpty()&&a.folderPath.isEmpty())for(Projects.Project project:a.projects.list(false))
            if(!FolderNavigation.hidden(a,project.id))dirs.add(new FolderNavigation.Destination(project.id,"",project.name));
        dirs.sort(Comparator.comparing(d->d.label,String.CASE_INSENSITIVE_ORDER));
        ArrayList<String> order=LibraryArrangement.load(a,key("folders"));
        Set<String> ids=new HashSet<>();
        for(FolderNavigation.Destination d:dirs)ids.add(folderId(d.project,d.path));
        order.replaceAll(value->ids.contains(value)?value:folderId(a.projectId,value));
        LibraryArrangement.sort(dirs,order,d->folderId(d.project,d.path));
        for(FolderNavigation.Destination d:dirs){
            if(searching&&!d.label.toLowerCase(Locale.ROOT).contains(a.query.toLowerCase(Locale.ROOT)))continue;
            library.add(new Row(FOLDER,folderId(d.project,d.path),d.label,"","folder",d));
        }
        for(Notebook n:a.books()){
            if(!searching&&!n.folder.equals(a.folderPath))continue;
            library.add(new Row(NOTE,n.id,n.title,LibraryHome.type(a,n),LibraryHome.glyph(n),n));
        }
    }
    private void selected(){
        note=null;
        for(Row row:library)if(row.kind==NOTE&&row.id.equals(selectedNote)){note=(Notebook)row.value;break;}
        if(note==null)return;
        if(a.noteLock.requiresUnlock(note.id))return;
        int page=note.pageIndex(selectedPage);
        if(!note.sections.names.containsKey(selectedSection))selectedSection=NotebookSections.DEFAULT;
        if(page<0||!note.sections.section(selectedPage).equals(selectedSection)){
            selectedPage="";
            for(Row row:pages()){selectedPage=row.id;break;}
        }
    }
    private void breadcrumb(){
        crumb.removeAllViews();
        if(!wide&&step>0)crumb.addView(a.icon(a.arabic?"next":"back",t("Back","رجوع"),()->{step--;remember();render();}));
        addCrumb(t("Folders","المجلدات"),()->folder(new FolderNavigation.Destination("","","")));
        Projects.Project project=a.projects.get(a.projectId);
        if(project!=null)addCrumb(project.name,()->folder(new FolderNavigation.Destination(project.id,"",project.name)));
        String path="";
        for(String part:a.folderPath.split("/"))if(!part.isEmpty()){
            path=FolderPaths.join(path,part);String destination=path;
            addCrumb(part,()->folder(new FolderNavigation.Destination(a.projectId,destination,part)));
        }
        if(note!=null)addCrumb(note.title,()->{step=1;remember();render();});
        HorizontalScrollView scroll=(HorizontalScrollView)crumb.getParent();
        scroll.post(()->scroll.scrollTo(a.arabic?0:crumb.getWidth(),0));
    }
    private void addCrumb(String label,Runnable action){
        if(crumb.getChildCount()>0){
            TextView separator=a.muted("/",13);crumb.addView(separator);
        }
        TextView button=a.label(label,14);button.setGravity(Gravity.CENTER_VERTICAL);
        button.setMaxWidth(a.dp(220));button.setSingleLine();button.setEllipsize(TextUtils.TruncateAt.END);
        button.setPadding(a.dp(8),0,a.dp(8),0);button.setMinHeight(a.dp(48));button.setOnClickListener(v->action.run());
        crumb.addView(button);
    }
    private void capture(){
        for(int i=0;i<lists.length;i++)if(lists[i]!=null){
            first[i]=lists[i].getFirstVisiblePosition();
            offset[i]=lists[i].getChildCount()==0?0:lists[i].getChildAt(0).getTop();
        }
    }

    void render(){
        if(drag!=null||saving){deferred=true;return;}
        capture();
        String path=folderId(a.projectId,a.folderPath);
        if(!path.equals(location)){first[0]=offset[0]=0;location=path;}
        gather();selected();
        int currentStep=note==null?0:step;
        selectionActions.removeAllViews();
        if(FolderNavigation.selecting(a)){
            LinearLayout previous=a.libraryItems;a.libraryItems=selectionActions;
            FolderNavigation.selectedBar(a);a.libraryItems=previous;
        }
        edit.kind=editing?"check":"FilePenLine";edit.tint=editing?a.design.accent:a.design.text;
        edit.setContentDescription(editing?t("Done","تم"):t("Edit","تحرير"));edit.invalidate();
        breadcrumb();
        body.removeAllViews();Arrays.fill(lists,null);extraTargets.clear();
        if(wide){
            body.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout columns=a.horizontal();columns.setBackground(Design.rounded(a.design.surface,a.design.border,a.dp(12)));
            body.addView(columns,new LinearLayout.LayoutParams(0,-1,3.25f));
            column(columns,0,t("Notebooks","الدفاتر"),library,selectedNote,true);
            column(columns,1,t("Sections","الأقسام"),sections(),selectedSection,true);
            column(columns,2,t("Pages","الصفحات"),pages(),selectedPage,true);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,2.35f);p.setMarginStart(a.dp(10));
            body.addView(preview(),p);
        }else{
            body.setOrientation(LinearLayout.VERTICAL);
            if(currentStep==3){body.addView(preview(),new LinearLayout.LayoutParams(-1,0,1));}
            else{
                if(currentStep==2&&editing&&editable()&&note.sections.names.size()>1)destinations();
                if(currentStep==2&&portraitPreview()){
                    LinearLayout spread=a.horizontal();body.addView(spread,new LinearLayout.LayoutParams(-1,0,1));
                    column(spread,2,t("Pages","الصفحات"),pages(),selectedPage,true);
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1.35f);lp.setMarginStart(a.dp(12));
                    spread.addView(preview(),lp);
                }else column(body,currentStep,currentStep==0?t("Notebooks","الدفاتر"):currentStep==1?t("Sections","الأقسام"):t("Pages","الصفحات"),
                    currentStep==0?library:currentStep==1?sections():pages(),
                    currentStep==0?selectedNote:currentStep==1?selectedSection:selectedPage,false);
            }
        }
    }
    private ArrayList<Row> sections(){
        ArrayList<Row> result=new ArrayList<>();
        if(note==null||a.noteLock.requiresUnlock(note.id))return result;
        for(Map.Entry<String,String> entry:note.sections.names.entrySet())
            result.add(new Row(SECTION,entry.getKey(),sectionName(entry.getKey()),"","Bookmark",null));
        return result;
    }
    private String sectionName(String id){
        String title=note.sections.names.get(id);
        if(title!=null&&!title.isEmpty())return title;
        return note.presentation()?t("Slides","الشرائح"):!note.pdf.isEmpty()?t("Document","المستند"):t("General","عام");
    }
    private ArrayList<Row> pages(){
        ArrayList<Row> result=new ArrayList<>();
        if(note==null||a.noteLock.requiresUnlock(note.id))return result;
        for(int i=0;i<note.pages.size();i++){
            String id=note.pageId(i);
            if(!note.sections.section(id).equals(selectedSection))continue;
            result.add(new Row(PAGE,id,LibraryHome.pageName(a,note,i),"","FileText",i));
        }
        return result;
    }
    private void column(LinearLayout parent,int index,String title,List<Row> data,String current,boolean sideBySide){
        LinearLayout box=a.vertical();
        if(sideBySide){
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            parent.addView(box,lp);
        }else parent.addView(box,new LinearLayout.LayoutParams(-1,0,1));
        if(sideBySide&&parent.getChildCount()>1){
            View border=new View(a);border.setBackgroundColor(a.design.border);
            parent.addView(border,parent.getChildCount()-1,new LinearLayout.LayoutParams(a.dp(1),-1));
        }
        TextView header=a.heading(title,15);header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(a.dp(10),0,a.dp(4),0);
        box.addView(header,new LinearLayout.LayoutParams(-1,a.dp(44)));
        if(data.isEmpty()){
            TextView empty=a.muted(index==0?t("No documents here","لا توجد مستندات هنا")
                :index==1?t("Select a document","اختر مستندًا"):t("No pages here","لا توجد صفحات هنا"),13);
            empty.setPadding(a.dp(10),a.dp(8),a.dp(8),0);box.addView(empty);return;
        }
        ListView list=new ListView(a);lists[index]=list;
        list.setDivider(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        list.setDividerHeight(a.dp(FluidLayout.GAP));
        list.setClipToPadding(true);list.setPadding(a.dp(6),a.dp(4),a.dp(6),a.dp(4));
        List<Row> rows=new ArrayList<>(data);
        list.setAdapter(new BaseAdapter(){
            public int getCount(){return rows.size();}
            public Row getItem(int position){return rows.get(position);}
            public long getItemId(int position){return position;}
            public View getView(int position,View previous,ViewGroup parent){
                Row value=getItem(position);
                return row(value,current.equals(value.id)&&value.kind!=FOLDER,sideBySide);
            }
        });
        box.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        list.setSelectionFromTop(Math.min(first[index],data.size()-1),offset[index]);
    }
    private View row(Row item,boolean active,boolean dense){
        LinearLayout row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setTag(item);
        row.setMinimumHeight(a.dp(56));
        active=active||item.kind==NOTE&&a.folderSelection.documents.contains(item.id)
            ||item.kind==FOLDER&&a.folderSelection.folders.contains(item.value);
        row.setBackground(Design.interactive(active?a.design.accentSoft:a.design.surface,a.design.border,a.dp(10),a.design.accent));
        row.setPaddingRelative(a.dp(dense?3:8),a.dp(4),a.dp(dense?3:8),a.dp(4));
        row.setSelected(active);row.setContentDescription(item.title+(item.detail.isEmpty()?"":" · "+item.detail));
        Design.Icon glyph=new Design.Icon(a,item.glyph,active?a.design.accent:a.design.muted);
        glyph.glyphScale=dense?1.3f:1;glyph.setFocusable(false);
        row.addView(glyph,new LinearLayout.LayoutParams(a.dp(dense?36:48),a.dp(48)));
        LinearLayout labels=a.vertical();
        TextView title=a.label(item.title,14);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);labels.addView(title);
        if(!item.detail.isEmpty()){TextView detail=a.muted(item.detail,11);detail.setSingleLine();labels.addView(detail,HigControls.spaced(a,-1,-2,false));detail.setPadding(0,a.dp(2),0,0);}
        row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        if(editing&&!FolderNavigation.selecting(a)&&a.query.isEmpty()&&(item.kind<=NOTE||editable())){
            Design.Icon handle=a.icon("grip",t("Drag to arrange","اسحب للترتيب"),()->{});
            row.addView(handle,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));
            attachDrag(handle,row,item);
        }
        row.setOnClickListener(v->choose(item));
        row.setOnLongClickListener(v->{
            if(item.kind==NOTE)a.documentActions((Notebook)item.value,row);
            else if(item.kind==FOLDER)FolderNavigation.options(a,(FolderNavigation.Destination)item.value,row);
            else return false;return true;
        });
        if(item==drag)row.setAlpha(.45f);
        return row;
    }
    private boolean portraitPreview(){return !wide&&a.getResources().getConfiguration().screenWidthDp>=600;}
    private void choose(Row item){
        if(FolderNavigation.selecting(a)){
            if(item.kind==NOTE){FolderNavigation.toggleDocument(a,(Notebook)item.value);return;}
            if(item.kind==FOLDER){FolderNavigation.toggleFolder(a,(FolderNavigation.Destination)item.value);return;}
        }
        if(item.kind==FOLDER){folder((FolderNavigation.Destination)item.value);return;}
        if(item.kind==NOTE){
            Notebook chosen=(Notebook)item.value;
            if(a.noteLock.requiresUnlock(chosen.id)){a.noteLock.access(chosen.id,()->choose(item));return;}
            if(!selectedNote.equals(item.id)){
                selectedNote=item.id;
                selectedPage=chosen.pageId(Math.min(chosen.pages.size()-1,chosen.viewport.state().page()));
                selectedSection=chosen.sections.section(selectedPage);
                lists[1]=lists[2]=null;
                first[1]=first[2]=offset[1]=offset[2]=0;
            }
            step=1;
        }else if(item.kind==SECTION){
            if(!selectedSection.equals(item.id)){selectedSection=item.id;selectedPage="";}
            if(note!=null&&(selectedPage.isEmpty()||!note.sections.section(selectedPage).equals(selectedSection))){
                for(Row page:pages()){selectedPage=page.id;break;}
            }
            lists[2]=null;
            first[2]=offset[2]=0;step=2;
        }else{selectedPage=item.id;step=portraitPreview()?2:3;}
        remember();render();
    }
    private View preview(){
        LinearLayout pane=a.vertical();
        int page=note==null||!note.sections.section(selectedPage).equals(selectedSection)?-1:note.pageIndex(selectedPage);
        if(page<0||a.noteLock.requiresUnlock(note.id)){
            TextView empty=a.muted(t("Select a page to preview","اختر صفحة لمعاينتها"),14);
            empty.setGravity(Gravity.CENTER);
            pane.setBackground(Design.rounded(a.design.surface,a.design.border,a.dp(12)));
            pane.addView(empty,new LinearLayout.LayoutParams(-1,0,1));
        }else{
            pane.addView(new LibraryPagePreview(a,note,page,560),new LinearLayout.LayoutParams(-1,0,1));
            String doc=note.id,id=selectedPage;
            TextView open=a.primaryButton(t("Open in editor","فتح في المحرر"),()->a.loadDocument(doc,n->{
                int index=n.pageIndex(id);
                a.open(n);
                if(a.book==n&&index>=0)a.navigate(index);
            }));
            LinearLayout.LayoutParams lp=HigControls.spaced(a,-1,-2,true);pane.addView(open,lp);
        }
        return pane;
    }

    private void destinations(){
        HorizontalScrollView scroll=new HorizontalScrollView(a);
        LinearLayout row=a.horizontal();scroll.addView(row);
        for(Row section:sections())if(!section.id.equals(selectedSection)){
            TextView item=a.button(section.title,()->choose(section));item.setTag(section);
            row.addView(item,new LinearLayout.LayoutParams(-2,a.dp(48)));extraTargets.add(item);
        }
        body.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
    }

    void options(View anchor){
        List<String> labels=new ArrayList<>();
        List<Runnable> actions=new ArrayList<>();
        labels.add(t("Favorites","المفضلة"));actions.add(()->a.selectSection("favorites"));
        labels.add(t("Trash","المحذوفات"));actions.add(()->a.selectSection("trash"));
        labels.add(t("Sort documents","ترتيب المستندات"));actions.add(a::documentSort);
        labels.add(t("Select multiple","تحديد متعدد"));actions.add(()->{a.folderSelection.active=true;render();});
        if(note!=null){Notebook target=note;labels.add(t("Document options","خيارات المستند"));actions.add(()->a.documentActions(target,anchor));}
        if(editable()){
            labels.add(t("New section","قسم جديد"));actions.add(this::newSection);
            labels.add(t("New page in section","صفحة جديدة في القسم"));actions.add(this::newPage);
            if(!selectedSection.equals(NotebookSections.DEFAULT)){
                labels.add(t("Rename section","إعادة تسمية القسم"));actions.add(()->editSection(selectedSection));
            }
        }
        if(!a.projectId.isEmpty()||!a.folderPath.isEmpty()){
            labels.add(t("Current folder options","خيارات المجلد الحالي"));actions.add(()->FolderNavigation.options(a,
                new FolderNavigation.Destination(a.projectId,a.folderPath,FolderNavigation.label(a,a.projectId,a.folderPath)),anchor));
        }
        FluidMenus.show(a,anchor,t("Folders","المجلدات"),labels.toArray(new String[0]),i->actions.get(i).run());
    }
    private void newSection(){editSection(null);}
    private void newPage(){
        if(!editable())return;
        String doc=note.id,section=selectedSection;
        a.templateGallery(t("New page template","قالب الصفحة الجديدة"),a.templates(),template->{
            final String[] page={""};
            change(doc,book->{
                if(!book.sections.names.containsKey(section))return false;
                int added=book.pages.size();book.pages.add(new ArrayList<>());
                page[0]=book.pageId(added);book.pageTemplates.put(page[0],template);
                book.sections.movePage(book,page[0],section,null,false);
                return true;
            },()->{selectedSection=section;selectedPage=page[0];step=portraitPreview()?2:3;remember();});
        });
    }
    private void editSection(String existing){
        if(!editable())return;
        String doc=note.id;
        EditText field=HigControls.field(a,a.design);field.setSingleLine();
        if(existing!=null)field.setText(sectionName(existing));
        a.dialog().setTitle(existing==null?t("New section","قسم جديد"):t("Rename section","إعادة تسمية القسم"))
            .setView(field).setNegativeButton(t("Cancel","إلغاء"),null)
            .setPositiveButton(t("Save","حفظ"),(d,w)->{
                String name=field.getText().toString().trim();
                if(name.isEmpty())return;
                String id=existing==null?UUID.randomUUID().toString():existing;
                change(doc,full->{full.sections.names.put(id,name);return true;},()->{
                    selectedSection=id;if(existing==null)selectedPage="";step=2;remember();
                });
            }).show();
    }

    private interface Edit {boolean apply(Notebook book);}
    private void change(String doc,Edit operation,Runnable success){
        if(saving)return;
        saving=true;
        a.autosave.afterWrites(()->{
            Exception failure=null;Notebook updated=null;
            try{
                Notebook full=TrashOperations.load(a,doc);
                List<String> previous=NotebookSections.pageOrder(full);
                if(!full.trashed&&full.pdf.isEmpty()&&!full.infinite&&operation.apply(full)){
                    new StudyHub(a).preserveSources(doc,previous);
                    full.save(a.directory);
                    updated=Notebook.loadSummary(PageStore.file(a.directory,doc));
                    updated.modifiedAt=PageStore.file(a.directory,doc).lastModified();
                }
            }catch(Exception e){failure=e;}
            Notebook result=updated;Exception error=failure;
            a.runOnUiThread(()->{
                saving=false;
                if(a.isDestroyed())return;
                if(error!=null)a.error(error);
                if(result!=null){
                    for(int i=0;i<a.libraryCache.size();i++)if(a.libraryCache.get(i).id.equals(doc)){
                        a.libraryCache.set(i,result);break;
                    }
                    if(a.foldersWorkspace==this){success.run();render();}
                    a.refreshLibraryAsync();
                }else if(deferred&&a.foldersWorkspace==this)render();
                deferred=false;
            });
        });
    }

    private void attachDrag(View handle,View row,Row item){
        handle.setOnLongClickListener(v->start(row,item));
        handle.setOnTouchListener(new View.OnTouchListener(){
            float startX,startY;
            final int slop=ViewConfiguration.get(a).getScaledTouchSlop();
            @Override public boolean onTouch(View v,MotionEvent e){
                switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN:
                        startX=e.getRawX();startY=e.getRawY();v.getParent().requestDisallowInterceptTouchEvent(true);break;
                    case MotionEvent.ACTION_MOVE:
                        if(Math.hypot(startX-e.getRawX(),startY-e.getRawY())>slop&&start(row,item)){
                            v.cancelLongPress();return true;
                        }break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.getParent().requestDisallowInterceptTouchEvent(false);break;
                    default:break;
                }return false;
            }
        });
    }
    private boolean start(View view,Row row){
        if(drag!=null||saving||!editing)return false;
        drag=row;origin=view;
        if(!view.startDragAndDrop(null,new View.DragShadowBuilder(view),row,0)){drag=null;origin=null;return false;}
        origin.setAlpha(.45f);origin.setForeground(new Mark(FolderDragOrder.Drop.NONE));return true;
    }
    private boolean drag(DragEvent e){
        if(drag==null||e.getLocalState()!=drag)return false;
        switch(e.getAction()){
            case DragEvent.ACTION_DRAG_LOCATION:
                x=e.getX();y=e.getY();inside=true;findTarget();
                host.removeCallbacks(scrollEdge);host.postOnAnimation(scrollEdge);break;
            case DragEvent.ACTION_DRAG_EXITED:
                inside=false;host.removeCallbacks(scrollEdge);highlight(null,FolderDragOrder.Drop.NONE);break;
            case DragEvent.ACTION_DROP:
                x=e.getX();y=e.getY();findTarget();return commit();
            case DragEvent.ACTION_DRAG_ENDED:
                inside=false;host.removeCallbacks(scrollEdge);highlight(null,FolderDragOrder.Drop.NONE);
                origin.setAlpha(1f);origin.setForeground(null);origin=null;drag=null;
                if(!saving){deferred=false;render();}break;
            default:break;
        }
        return true;
    }
    private final Runnable scrollEdge=new Runnable(){
        public void run(){
            if(!inside||drag==null)return;
            host.getLocationOnScreen(screen);
            int px=screen[0]+(int)x,py=screen[1]+(int)y;
            for(ListView list:lists)if(list!=null&&contains(list,px,py)){
                int local=py-rowScreen[1],edge=a.dp(48),dy=0;
                if(local<edge)dy=-Math.max(1,(edge-local)/5);
                else if(local>list.getHeight()-edge)dy=Math.max(1,(local-list.getHeight()+edge)/5);
                if(dy!=0&&list.canScrollVertically(Integer.signum(dy))){
                    list.scrollListBy(dy);findTarget();host.postOnAnimation(this);
                }
                return;
            }
        }
    };
    private boolean contains(View view,int px,int py){
        if(!view.getGlobalVisibleRect(hitRect))return false;
        view.getLocationOnScreen(rowScreen);
        return px>=rowScreen[0]&&px<rowScreen[0]+view.getWidth()&&py>=rowScreen[1]&&py<rowScreen[1]+view.getHeight();
    }
    private void findTarget(){
        host.getLocationOnScreen(screen);
        int px=screen[0]+(int)x,py=screen[1]+(int)y;
        for(View extra:extraTargets)if(contains(extra,px,py)&&classify(extra,.5f))return;
        for(ListView list:lists)if(list!=null&&contains(list,px,py)){
            for(int i=0;i<list.getChildCount();i++){
                View row=list.getChildAt(i);
                row.getLocationOnScreen(rowScreen);
                int gap=a.dp(FluidLayout.GAP)/2;
                if(px>=rowScreen[0]&&px<rowScreen[0]+row.getWidth()
                    &&py>=rowScreen[1]-gap&&py<rowScreen[1]+row.getHeight()+gap
                    &&classify(row,(py-rowScreen[1])/(float)row.getHeight()))return;
            }break;
        }
        highlight(null,FolderDragOrder.Drop.NONE);
    }
    private boolean classify(View view,float position){
        Row row=(Row)view.getTag();
        boolean folder=row.kind==FOLDER&&(drag.kind==NOTE||drag.kind==FOLDER);
        boolean section=row.kind==SECTION&&drag.kind==PAGE;
        boolean enter=section&&!row.id.equals(selectedSection);
        if(folder){
            FolderNavigation.Destination d=(FolderNavigation.Destination)row.value;
            enter=drag.kind==NOTE||FolderDragOrder.canEnter(((FolderNavigation.Destination)drag.value).project,
                ((FolderNavigation.Destination)drag.value).path,d.project,d.path);
        }
        boolean same=drag.kind==row.kind&&drag.id.equals(row.id);
        FolderDragOrder.Drop match=FolderDragOrder.target(same,drag.kind==row.kind,folder||section,enter,position);
        highlight(match==FolderDragOrder.Drop.NONE?null:view,match);
        return true;
    }
    private void highlight(View next,FolderDragOrder.Drop mode){
        if(target==next&&drop==mode)return;
        if(target!=null&&target!=origin)target.setForeground(null);
        target=next;drop=mode;if(target!=null)target.setForeground(new Mark(mode));
        if(mode==FolderDragOrder.Drop.INTO){
            Row row=(Row)next.getTag();dropHint.setText(t("Drop into ","أفلت داخل ")+row.title);
            dropHint.setVisibility(View.VISIBLE);
        }else dropHint.setVisibility(View.GONE);
    }
    private boolean commit(){
        if(target==null||drop==FolderDragOrder.Drop.NONE)return false;
        Row from=drag,to=(Row)target.getTag();
        boolean before=drop==FolderDragOrder.Drop.BEFORE;
        if(drop==FolderDragOrder.Drop.INTO&&to.kind==FOLDER){
            FolderNavigation.Destination dest=(FolderNavigation.Destination)to.value;
            FolderNavigation.move(a,from.kind==NOTE?Collections.singleton(from.id):Collections.emptySet(),
                from.kind==FOLDER?Collections.singleton((FolderNavigation.Destination)from.value):Collections.emptySet(),dest,()->{
                    if(a.foldersWorkspace!=this)return;
                    if(from.kind==NOTE&&selectedNote.equals(from.id)){
                        a.projectId=dest.project;a.folderPath=dest.path;remember();
                    }
                });return true;
        }
        if(from.kind<=NOTE){
            ArrayList<String> ids=new ArrayList<>();for(Row row:library)if(row.kind==from.kind)ids.add(row.id);
            if(!FolderDragOrder.reorder(ids,from.id,to.id,before))return false;
            a.prefs.edit().putString(key(from.kind==FOLDER?"folders":"docs"),new JSONArray(ids).toString())
                .putBoolean(key("manual"),true).apply();deferred=true;return true;
        }
        if(!editable())return false;
        String section=selectedSection,selected=selectedPage;
        if(from.kind==SECTION){change(note.id,n->n.sections.reorder(from.id,to.id,before),()->{});return true;}
        boolean into=drop==FolderDragOrder.Drop.INTO;
        change(note.id,n->n.sections.movePage(n,from.id,into?to.id:section,into?null:to.id,before),()->{
            if(into&&selected.equals(from.id))selectedSection=to.id;
            remember();
        });
        return true;
    }
    private final class Mark extends Drawable{
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final FolderDragOrder.Drop mode;
        Mark(FolderDragOrder.Drop mode){this.mode=mode;}
        public void draw(Canvas canvas){
            Rect r=getBounds();paint.setColor(a.design.accent);
            if(mode==FolderDragOrder.Drop.BEFORE||mode==FolderDragOrder.Drop.AFTER){
                float y=mode==FolderDragOrder.Drop.BEFORE?a.dp(1):r.bottom-a.dp(3);
                canvas.drawRect(a.dp(3),y,r.right-a.dp(3),y+a.dp(2),paint);return;
            }
            if(mode==FolderDragOrder.Drop.INTO){
                paint.setColor((a.design.accent&0xffffff)|0x35000000);
                canvas.drawRoundRect(0,0,r.right,r.bottom,a.dp(9),a.dp(9),paint);
            }else paint.setPathEffect(new DashPathEffect(new float[]{a.dp(4),a.dp(4)},0));
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(a.dp(2));paint.setColor(a.design.accent);
            canvas.drawRoundRect(1,1,r.right-1,r.bottom-1,a.dp(9),a.dp(9),paint);
            paint.setStyle(Paint.Style.FILL);
        }
        public void setAlpha(int alpha){paint.setAlpha(alpha);}
        public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
