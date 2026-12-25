package com.inkora.app;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import com.inkora.ink.FolderPaths;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The main library, backed by the catalog, folder repository and existing editor routes. */
final class LibraryWorkspace {
    private final MainActivity a;
    private final Design colors;
    private final android.content.res.Resources strings;
    private final FrameLayout page;
    private final Rows rows = new Rows();
    private ListView list;
    private LinearLayout navigation, preview;
    private TextView empty;
    private View sort;
    private TextView emptyAction;
    private int tracks=1, tileWidth,gap,browseIndex=-1,priorFirst,priorOffset;
    private boolean searching,small;
    private LinearLayout bottom,crumbHost;
    private Dashboard dashboard;
    private SettingsScreen settings;
    private boolean grid(){return a.prefs.getBoolean("grid",true);}
    private int pad(){return width<dp(600)?dp(16):dp(24);}
    private void changeView(boolean grid){
        remember();a.libraryFirst*=tracks;
        a.prefs.edit().putBoolean("grid",grid).apply();a.grid=grid;
        a.libraryPreviewOpen=false;
        build();a.libraryFirst/=tracks;
        if(list!=null)list.setSelectionFromTop(a.libraryFirst,a.libraryOffset);
        appear(columns);
    }
    private void toggleRail(){
        remember();a.prefs.edit().putBoolean("rail.expanded",small).apply();build();appear(navigation);
    }
    private void find(boolean open){
        if(open){remember();priorFirst=a.libraryFirst;priorOffset=a.libraryOffset;}
        else{a.query="";a.libraryFirst=priorFirst;a.libraryOffset=priorOffset;hideKeyboard();}
        searching=open;build();
        if(open){EditText field=a.libraryInput;field.requestFocus();field.post(()->a.getSystemService(InputMethodManager.class).showSoftInput(field,0));}
        if(open&&a.libraryInput!=null){
            EditText field=a.libraryInput;
            if(UiPerformance.motion(a)){
                field.setScaleX(.86f);
                field.post(()->{
                    field.setPivotX(a.arabic?0:field.getWidth());
                    field.animate().scaleX(1).setDuration(150).start();
                });
            }
        }
    }

    private FrameLayout layer;
    private View previewAnchor, navAnchor;
    private PopupWindow popup;
    private Dialog sheet;
    private int width, panes;
    private boolean showingNavigation, restored;
    private Notebook selected;
    private String previewKey = "";
    private final Runnable rebuild = this::rebuildIfCurrent;

    private void rebuildIfCurrent() {
        if (a.libraryWorkspace == this) build();
    }

    LibraryWorkspace(MainActivity activity) {
        a = activity;
        colors = a.design;
        android.content.res.Configuration config = new android.content.res.Configuration(a.getResources().getConfiguration());
        config.setLocale(java.util.Locale.forLanguageTag(a.arabic ? "ar" : "en"));
        strings = a.createConfigurationContext(config).getResources();
        page = new FrameLayout(a);
        page.setBackgroundColor(colors.background);
        a.root.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));
        page.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l == 0 || a.libraryWorkspace != this) return;
            if (width != r - l) {
                remember();
                width = r - l;
                page.removeCallbacks(rebuild);
                page.post(rebuild);
            } else if (b - t != ob - ot) {
                closeMenu();
            }
        });
    }

    private int dp(float value) { return a.dp(value); }
    private String str(int res, Object... args) { return strings.getString(res, args); }
    private boolean scoped() { return a.libraryFolderMode || !a.projectId.isEmpty() || !a.folderPath.isEmpty(); }

    private boolean folders(){return !a.inSettings&&a.section.equals("folders");}
    private boolean auxiliary(){ return a.inSettings || a.studyVisible || folders(); }
    private LinearLayout columns,layout;
    private int rail,listWidth;
    private Design.Icon sectionGlyph;

    // Only swap the detail area while navigating between top-level sections.
    void updateDashboard(){if(dashboard!=null)dashboard.render();}
    void go(String next) {
        if (isCurrent(next)) return;
        a.navigation.cancel();
        a.pendingLoad=null;
        a.openingDocument=false;
        FolderNavigation.clearSelection(a);
        closeMenu();
        dismissLayer(null);
        hideKeyboard();
        remember();
        if(a.libraryInput!=null)a.libraryInput.removeCallbacks(a.librarySearchTask);
        a.libraryInput=null;
        a.foldersWorkspace=null;
        searching=false;
        if(list!=null)list.setAdapter(null);
        list=null; preview=null; previewKey=""; selected=null;
        a.libraryPreviewOpen=false;
        a.destinations.clear();
        if(next.equals("settings")){
            if(!a.inSettings)a.settingsDetail=false;

            a.inSettings=true;
        }else{
            a.inSettings=false;
            if(!next.equals(a.section)){
                a.storeLocation();
                a.section=next;
                a.restoreLocation();
            }
        }
        a.studyVisible=!a.inSettings && a.section.equals("study");
        layout.removeViewAt(0);
        layout.addView(header(rail,listWidth),0,new LinearLayout.LayoutParams(-1,-2));
        int keep=panes>=2?1:0;
        columns.removeViews(keep,columns.getChildCount()-keep);
        renderNavigation();
        populate();
        renderBottom();
        appear(columns.getChildAt(keep));
    }

    private boolean isCurrent(String next){
        if(next.equals("settings"))return a.inSettings;
        return !a.inSettings&&a.section.equals(next);
    }

    private void build() {
        closeMenu();
        if(list!=null){list.setAdapter(null);list=null;}
        if(!a.prefs.contains("rail.expanded"))
            a.prefs.edit().putBoolean("rail.expanded",a.prefs.getBoolean("rail."+grid(),!grid())).apply();
        if (a.libraryInput != null) a.libraryInput.removeCallbacks(a.librarySearchTask);
        page.removeAllViews();
        layer = null;
        navigation = null;
        preview = null;
        previewKey = "";
        int inner = width;
        float scale = a.getResources().getConfiguration().fontScale;
        small=width>=dp(600)&&!a.prefs.getBoolean("rail.expanded",a.prefs.getBoolean("rail."+grid(),!grid()));
        int preferred=a.prefs.getInt("rail.width",Math.round(inner*.21f/a.getResources().getDisplayMetrics().density));
        rail=small?dp(FluidLayout.RAIL_COMPACT):dp(Math.max(200,Math.min(240,preferred)));
        int remaining=inner-rail-dp(8);
        listWidth=Math.max(dp(300),Math.min(Math.round(remaining*.50f),remaining-dp(320)));
        panes=!grid()&&remaining>=dp(620)&&(scale<1.45f||listWidth>=dp(322))
            ?3:width>=dp(600)?2:1;
        a.foldersWorkspace=null;
        bottom=null;
        layout = a.vertical();
        layout.setFocusableInTouchMode(true);
        page.addView(layout, new FrameLayout.LayoutParams(-1, -1));
        layout.addView(header(rail, listWidth), new LinearLayout.LayoutParams(-1, -2));
        
        columns = a.horizontal();
        
        columns.setGravity(Gravity.TOP);
        layout.addView(columns, new LinearLayout.LayoutParams(-1, 0, 1));
        if (panes >= 2) columns.addView(navigation(), new LinearLayout.LayoutParams(rail, -1));
        populate();
        if(panes==1){
            bottom=a.horizontal();
            if(width<dp(248)){
                HorizontalScrollView strip=new HorizontalScrollView(a);
                strip.setHorizontalScrollBarEnabled(false);
                strip.addView(bottom,new FrameLayout.LayoutParams(dp(248),-2));
                layout.addView(strip,new LinearLayout.LayoutParams(-1,-2));
            }else layout.addView(bottom,new LinearLayout.LayoutParams(-1,-2));
            renderBottom();
        }
    }

    private void renderBottom() {
        if(bottom==null)return;
        bottom.removeAllViews();
        bottom.setBackgroundColor(colors.panel);
        bottom.setPaddingRelative(dp(4),dp(4),dp(4),dp(4));
        int[] names={R.string.library_library,R.string.library_folders,R.string.library_favorites,
            R.string.library_study,R.string.library_settings};
        String[] icons={"book","folder","star","study","settings"};
        String[] sections={"home","folders","favorites","study","settings"};
        boolean labels=width>=dp(315)&&a.getResources().getConfiguration().fontScale<1.35f;
        for(int i=0;i<names.length;i++){
            final String destination=sections[i];
            boolean selected=isCurrent(destination);
            String description=str(names[i]);
            LinearLayout item=a.vertical();
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(56));
            item.setBackground(Design.interactive(selected?colors.accentSoft:Color.TRANSPARENT,0,dp(10),colors.accent));
            item.setSelected(selected);
            item.setFocusable(true);
            item.setContentDescription(description);
            item.setTooltipText(description);
            item.addView(glyph(icons[i],selected?colors.accent:colors.text),new LinearLayout.LayoutParams(dp(24),dp(24)));
            if(labels){
                TextView caption=text(description,11,selected?colors.accent:colors.muted,selected);
                caption.setGravity(Gravity.CENTER);
                caption.setMaxLines(2);
                caption.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                item.addView(caption);
            }
            item.setOnClickListener(v->{if(destination.equals("home")&&isCurrent("home")&&scoped())
                chooseFolder("","",false);else go(destination);});
            bottom.addView(item,new LinearLayout.LayoutParams(0,-2,1));
        }
    }

    private void populate(){
        settings=null;dashboard=null;crumbHost=null;
        if(folders()){
            FrameLayout host=new FrameLayout(a);
            LinearLayout content=a.vertical();
            content.setPaddingRelative(pad(),0,pad(),dp(88));
            host.addView(content,new FrameLayout.LayoutParams(-1,-1));
            columns.addView(host,new LinearLayout.LayoutParams(0,-1,1));
            EditText field=HigControls.field(a,colors);
            field.setSingleLine(true);
            field.setHint(str(R.string.library_search));
            field.setText(a.query);
            field.addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int start,int count,int after){}
                public void onTextChanged(CharSequence s,int start,int before,int count){
                    a.query=s.toString();field.removeCallbacks(a.librarySearchTask);field.postDelayed(a.librarySearchTask,180);
                }
                public void afterTextChanged(Editable e){}
            });
            a.libraryInput=field;
            a.foldersWorkspace=new FoldersWorkspace(a,content,field,true,
                Math.round((width-(panes==1?0:rail))/a.getResources().getDisplayMetrics().density));
            a.foldersWorkspace.render();
            addFab(host);
            return;
        }
        if (auxiliary()) {
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            if(panes>=2)lp.setMarginStart(dp(8));
            if(a.inSettings){
                LinearLayout host=panel();
                columns.addView(host,lp);
                settings=new SettingsScreen(a,null);settings.inside(host);
            } else {
                FrameLayout host=new FrameLayout(a);
                
                ScrollView scroll=new ScrollView(a);
                LinearLayout content=a.vertical();
                content.setPadding(pad(),dp(8),pad(),dp(100));
                dashboard=new Dashboard(a,content);dashboard.render();
                scroll.addView(content);
                host.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
                addFab(host);
                columns.addView(host,lp);
            }
            if(showingNavigation && panes==1)showNavigation();
            return;
        }
        LinearLayout.LayoutParams docs = panes == 3 && !a.librarySelected.isEmpty()
            ? new LinearLayout.LayoutParams(listWidth, -1)
            : new LinearLayout.LayoutParams(0, -1, 1);

        columns.addView(notebooks(), docs);
        if (panes == 3) {
            preview = panel();
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
            p.setMarginStart(dp(8));
            columns.addView(preview, p);
        }
        layout.requestFocus();
        restored = false;
        refresh();
        if (showingNavigation && panes == 1) showNavigation();
    }

    private View header(int rail, int listWidth) {
        LinearLayout bar=a.horizontal();bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(dp(panes==1?56:64));
        bar.setPaddingRelative(panes==1?pad():0,dp(8),pad(),dp(8));
        if(panes>=2){
            View handle=icon((small!=a.arabic)?"next":"back",a.localized(R.string.minimal_toggle_sidebar_64),colors.text,this::toggleRail);
            if(!small)handle.setOnTouchListener(new View.OnTouchListener(){
                float start;boolean dragged;
                public boolean onTouch(View v,android.view.MotionEvent e){
                    if(e.getActionMasked()==0){start=e.getRawX();dragged=false;}
                    float dx=e.getRawX()-start;
                    if(Math.abs(dx)>dp(10))dragged=true;
                    if(e.getActionMasked()==1&&dragged){
                        a.prefs.edit().putInt("rail.width",Math.round((rail+(a.arabic?-dx:dx))/a.getResources().getDisplayMetrics().density)).apply();
                        v.setPressed(false);remember();build();return true;
                    }
                    return false;
                }
            });
            LinearLayout.LayoutParams slot=new LinearLayout.LayoutParams(dp(52),dp(52));
            slot.setMarginStart(dp(8));slot.setMarginEnd(rail+pad()-dp(60));
            bar.addView(handle,slot);
        }

        if(panes==1&&!folders()){
            navAnchor=icon(a.arabic?"PanelRightOpen":"PanelLeftOpen",str(R.string.library_folders),colors.text,this::showNavigation);
            bar.addView(navAnchor,cell());
        }
        String title=str(a.inSettings?R.string.library_settings:a.studyVisible?R.string.library_study:a.section.equals("favorites")?R.string.library_favorites:folders()?R.string.library_folders:R.string.library_notebooks);
        a.libraryTitle=text(title,panes==1?24:28,colors.text,true);
        if(!auxiliary()&&(searching||!a.query.isEmpty()&&width-(panes==1?0:rail)<dp(680))){
            searching=true;
            bar.addView(search(),new LinearLayout.LayoutParams(0,dp(48),1));
            bar.addView(icon("close",str(R.string.library_back),colors.text,()->find(false)),cell());return bar;
        }
        LinearLayout tools=a.horizontal();
        if(folders()){
            tools.addView(icon("search",str(R.string.library_search),colors.text,()->{if(a.foldersWorkspace!=null)a.foldersWorkspace.search();}),cell());
            tools.addView(icon("FilePenLine",a.tr("Edit","تحرير"),colors.text,()->{if(a.foldersWorkspace!=null)a.foldersWorkspace.toggleEditing();}),cell());
            Design.Icon more=icon("more",a.tr("Folder options","خيارات المجلدات"),colors.text,()->{});
            more.setOnClickListener(v->{if(a.foldersWorkspace!=null)a.foldersWorkspace.options(v);});
            tools.addView(more,cell());
        }else if(a.studyVisible){
            tools.addView(a.button(a.localized(R.string.minimal_insights_58),()->dashboard.insights()));
        }else if(a.inSettings){
            tools.addView(icon("search",str(R.string.library_search),colors.text,()->settings.search()),cell());
        }else{
            if(width-(panes==1?0:rail)>=dp(680))tools.addView(search(),new LinearLayout.LayoutParams(dp(220),dp(48)));
            else tools.addView(icon("search",str(R.string.library_search),colors.text,()->find(true)),cell());
            sort=icon("ListFilter",str(R.string.library_sort),colors.text,()->a.documentSort(sort));
            tools.addView(sort,cell());
            for(boolean g:new boolean[]{true,false}){
                View b=icon(g?"grid":"list",g?a.localized(R.string.minimal_grid_65):a.localized(R.string.minimal_list_66),g==grid()?colors.accent:colors.text,()->changeView(g));
                b.setSelected(g==grid());tools.addView(b,cell());
            }
        }
        for(int i=1;i<tools.getChildCount();i++)((LinearLayout.LayoutParams)tools.getChildAt(i).getLayoutParams()).setMarginStart(dp(8));
        bar.addView(a.libraryTitle,new LinearLayout.LayoutParams(0,-2,1));
        if(!auxiliary()&&width-(panes==1?0:rail)<dp(530)){
            LinearLayout stack=a.vertical();stack.addView(bar);
            tools.setGravity(Gravity.END);tools.setPaddingRelative(pad(),0,pad(),0);stack.addView(tools);return stack;
        }
        bar.addView(tools);return bar;
    }

    private View search() {
        LinearLayout field = a.horizontal();
        field.setBackground(Design.interactive(colors.search,0,dp(12),colors.accent));
        field.setPaddingRelative(dp(12), 0, 0, 0);
        field.addView(glyph("search", colors.searchText), new LinearLayout.LayoutParams(dp(24), dp(24)));
        EditText input = new EditText(a);
        a.libraryInput = input;
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setTextColor(colors.searchText);
        input.setHintTextColor(colors.hint);
        input.setTextSize(14);
        input.setSingleLine(true);
        input.setHint(str(R.string.library_search));
        input.setPaddingRelative(dp(8), 0, 0, 0);
        input.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        input.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        input.setText(a.query);
        input.setOnFocusChangeListener((v,focused)->field.setBackground(Design.rounded(colors.search,focused?colors.accent:0,dp(12))));
        field.addView(input, new LinearLayout.LayoutParams(0, -1, 1));
        View clear = icon("close", str(R.string.library_clear), colors.searchText, () -> input.setText(""));
        clear.setVisibility(a.query.isEmpty() ? View.GONE : View.VISIBLE);
        field.addView(clear, cell());
        input.setOnEditorActionListener((v, id, event) -> {
            hideKeyboard();
            list.requestFocus();
            return true;
        });
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                a.query = s.toString();
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
                a.libraryFirst = a.libraryOffset = 0;
                a.libraryPreviewOpen = false;
                input.removeCallbacks(a.librarySearchTask);
                input.postDelayed(a.librarySearchTask, 150);
            }
            public void afterTextChanged(Editable e) {}
        });
        return field;
    }

    private View navigation() {
        ScrollView scroll = new ScrollView(a);
        
        scroll.setFillViewport(true);
        navigation = a.vertical();
        navigation.setPadding(dp(8),0,dp(8),dp(12));
        scroll.addView(navigation);
        renderNavigation();
        if(panes==1)return scroll;
        LinearLayout wrap=a.horizontal();
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        if(!small){
            TextView local=text("◉   "+a.localized(R.string.minimal_local_only_67),14,colors.muted,false);
            a.pad(local,16);wrap.addView(local);
        }
        return wrap;
    }

    private void renderNavigation() {
        if (navigation == null) return;
        navigation.removeAllViews();
        nav(R.string.library_library,"book",!auxiliary() && a.section.equals("home")&&!scoped(),()->{
            if(auxiliary()||!a.section.equals("home"))go("home");
            if(scoped())chooseFolder("","",false);
            else dismissLayer(navAnchor);
        });
        nav(R.string.library_folders,"folder",folders()||!auxiliary()&&scoped(),()->go("folders"));
        nav(R.string.library_favorites,"star",!auxiliary()&&a.section.equals("favorites"),()->go("favorites"));
        nav(R.string.library_study,"study",a.studyVisible,()->go("study"));
        nav(R.string.library_settings,"settings",a.inSettings,()->go("settings"));
        if(small)return;
        a.space(navigation, 6);
        divider(navigation, colors.divider);
        a.space(navigation, 12);
        Map<String, List<String>> groups = new LinkedHashMap<>();
        groups.put("", new ArrayList<>(FolderNavigation.paths(a, "", a.libraryCache)));
        for (Projects.Project p : a.projects.list(false)) {
            if (!FolderNavigation.hidden(a, p.id))
                groups.put(p.id, new ArrayList<>(FolderNavigation.paths(a, p.id, a.libraryCache)));
        }
        for (Map.Entry<String, List<String>> group : groups.entrySet()) {
            String project = group.getKey();
            Projects.Project record = a.projects.get(project);
            boolean root = project.isEmpty();
            if (!root && record == null) continue;
            folderRow(project, "", root ? str(R.string.library_notebooks) : record.name, 0, !group.getValue().isEmpty());
            if (!expanded(project, "")) continue;
            Map<String, List<String>> children = new LinkedHashMap<>();
            for (String path : group.getValue())
                children.computeIfAbsent(FolderPaths.parent(path), key -> new ArrayList<>()).add(path);
            renderChildren(project, "", 1, children);
        }
        if (scoped()) {
            a.space(navigation, 8);
            nav(R.string.library_manage_folders, "FolderCog", false, () -> {
                a.prefs.edit().putString("browser.project", a.projectId).putString("browser.folder", a.folderPath).apply();
                a.selectSection("folders");
            });
        }
    }

    private void renderChildren(String project, String parent, int depth, Map<String, List<String>> children) {
        List<String> paths = children.get(parent);
        if (paths == null) return;
        paths.sort(java.util.Comparator.comparingInt((String p)->a.prefs.getBoolean(FolderNavigation.pin(project,p),false)?0:1)
            .thenComparingInt(p->{int rank=a.prefs.getInt(FolderNavigation.rank(project,p),0);return rank==0?Integer.MAX_VALUE:rank;}));
        for (String path : paths) {
            folderRow(project, path, (a.prefs.getBoolean(FolderNavigation.pin(project,path),false)?"◆ ":"")+FolderPaths.name(path), depth, children.containsKey(path));
            if (expanded(project, path)) renderChildren(project, path, depth + 1, children);
        }
    }

    private boolean expanded(String project, String path) {
        if (a.libraryExpanded.contains("!" + project + ":" + path)) return false;
        return project.isEmpty() && path.isEmpty() || a.libraryExpanded.contains(project + ":" + path)
            || a.projectId.equals(project) && FolderPaths.contains(path, a.folderPath) && !path.equals(a.folderPath);
    }

    private void folderRow(String project, String path, String name, int depth, boolean children) {
        LinearLayout row = a.horizontal();
        row.setPaddingRelative(dp(12 * Math.min(depth, panes == 1 ? 4 : 2)), 0, 0, 0);
        boolean active = !auxiliary() && a.section.equals("home") && a.projectId.equals(project) && a.folderPath.equals(path);
        FolderNavigation.Destination dest = new FolderNavigation.Destination(project, path,
            FolderNavigation.label(a, project, path));
        boolean compactBranch = children && depth > 0 && panes != 1 && width < dp(1100);
        LinearLayout target = actionRow(name, compactBranch ? null : FolderNavigation.glyph(a, dest), active, 8,
            () -> chooseFolder(project, path, true));
        if(target.getChildAt(0) instanceof Design.Icon)((Design.Icon)target.getChildAt(0)).tint=FolderNavigation.color(a,dest);
        if (depth > 0) target.setContentDescription(str(R.string.library_folder_level, name, depth));
        if (!path.isEmpty() || !project.isEmpty())
            target.setOnLongClickListener(v -> { FolderNavigation.options(a, dest, target); return true; });
        row.addView(target, new LinearLayout.LayoutParams(0, -2, 1));
        if (children) {
            boolean open = expanded(project, path);
            Design.Icon toggle = icon(open ? "next" : a.arabic ? "back" : "next",
                str(open ? R.string.library_collapse : R.string.library_expand, name), colors.text, () -> {
                    String key = project + ":" + path;
                    a.libraryExpanded.remove(open ? key : "!" + key);
                    a.libraryExpanded.add(open ? "!" + key : key);
                    renderNavigation();
                });
            if (open) toggle.setRotation(90);
            LinearLayout.LayoutParams slot = cell();
            slot.setMarginStart(dp(8));
            row.addView(toggle, slot);
        }
        spacedRow(navigation, row, 4);
    }

    private void chooseFolder(String project, String path, boolean folderMode) {
        if (auxiliary()||!a.section.equals("home")) go("home");
        LibraryWorkspace current = a.libraryWorkspace;
        if (current == null) return;
        a.libraryFolderMode = folderMode;
        a.projectId = project;
        a.folderPath = path;
        a.libraryPreviewOpen = false;
        a.libraryFirst = a.libraryOffset = 0;
        if (a.libraryInput != null) a.libraryInput.setText("");
        current.dismissLayer(current.navAnchor);
        current.refresh();
        if (current.list != null) current.list.setSelection(0);
    }

    private FrameLayout notebooks() {
        FrameLayout stack = new FrameLayout(a);
        LinearLayout column=a.vertical();
        column.setPadding(pad(),dp(16),pad(),0);
        stack.addView(column,new FrameLayout.LayoutParams(-1,-1));
        int usable=width-(panes==1?0:rail)-2*pad();
        gap=dp(panes==1?12:24);
        tracks=grid()?Math.max(1,Math.min(panes==1?2:width<dp(990)?3:4,(usable+gap)/(dp(panes==1?125:150)+gap))):1;
        tileWidth=Math.min(dp(220),(usable-gap*(tracks-1))/tracks);
        crumbHost=a.vertical();
        column.addView(crumbHost,new LinearLayout.LayoutParams(-1,-2));
        FrameLayout body = new FrameLayout(a);
        column.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        list = new ListView(a);
        list.setBackgroundColor(Color.TRANSPARENT);
        list.setDivider(new ColorDrawable(Color.TRANSPARENT));
        list.setDividerHeight(grid()?dp(panes==1?16:24):dp(8));
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setItemsCanFocus(true);
        list.setFocusableInTouchMode(true);
        FrameLayout.LayoutParams scrollBounds=new FrameLayout.LayoutParams(-1,-1);
        scrollBounds.bottomMargin=dp(88);
        list.setClipToPadding(true);
        list.setAdapter(rows);
        body.addView(list, scrollBounds);
        LinearLayout emptyState=a.vertical();
        emptyState.setGravity(Gravity.CENTER);
        a.pad(emptyState,16);
        empty=text("",16,colors.muted,false);
        empty.setGravity(Gravity.CENTER);
        emptyState.addView(empty);
        a.space(emptyState,12);
        emptyAction=a.button("",()->{if(!a.query.isEmpty())find(false);else a.newBook();});
        emptyState.addView(emptyAction);
        FrameLayout.LayoutParams emptyBounds=new FrameLayout.LayoutParams(-1,-1);
        emptyBounds.bottomMargin=dp(88);
        body.addView(emptyState,emptyBounds);
        list.setEmptyView(emptyState);
        addFab(stack);
        return stack;
    }

    private void addFab(FrameLayout stack) {
        Design.Icon add = icon("plus", str(R.string.library_create), colors.onButton, () -> {});
        add.setBackground(Design.interactive(colors.button, colors.buttonEdge, dp(28), colors.onButton));
        add.glyphScale = .86f;
        add.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
            if(a.studyVisible){dashboard.add();return;}
            if(popup!=null||sheet!=null){closeMenu();return;}
            creation(add);
            if(popup==null&&sheet==null)return;
            if(UiPerformance.motion(a)){v.setScaleX(.96f);v.setScaleY(.96f);v.animate().rotation(45).scaleX(1).scaleY(1).setDuration(160).start();}
            else v.setRotation(45);
        });
        add.setOnLongClickListener(v->{if(a.studyVisible){dashboard.add();return true;}
            int k=a.prefs.getInt("fab.hold",4);
            if(k==4)v.performClick();else a.creationAction(new int[]{0,4,2,6}[k]);return true;
        });
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(dp(56), dp(56), Gravity.RIGHT | Gravity.BOTTOM);
        place.rightMargin = place.bottomMargin = dp(panes==1?16:20);
        stack.addView(add, place);
    }

    void refresh() {
        if(folders()&&a.foldersWorkspace!=null){a.foldersWorkspace.render();return;}
        if (list == null) {renderNavigation();return;}
        emptyAction.setVisibility(a.libraryReady||!a.loadingLibrary?View.VISIBLE:View.GONE);
        emptyAction.setText(a.query.isEmpty()?str(R.string.library_new_note):a.tr("Clear search","مسح البحث"));
        if(crumbHost!=null){
            crumbHost.removeAllViews();
            if(scoped()&&a.query.isEmpty()){
                String place=FolderNavigation.label(a,a.projectId,a.folderPath);
                TextView path=text(place,14,colors.muted,false);
                path.setMaxLines(2);
                path.setEllipsize(TextUtils.TruncateAt.END);
                path.setContentDescription(place);
                crumbHost.addView(path);
                a.space(crumbHost,12);
            }
        }
        a.libraryTitle.setText(a.section.equals("favorites")?str(R.string.library_favorites):!a.folderPath.isEmpty()?FolderPaths.name(a.folderPath):str(R.string.library_notebooks));
        empty.setText(str(!a.libraryReady && a.loadingLibrary ? R.string.library_loading
            : !a.query.isEmpty() ? R.string.library_no_results
            : a.section.equals("favorites") ? R.string.library_empty_favorites
            : scoped() ? R.string.library_empty_folder : R.string.library_empty));
        List<Notebook> result = a.books();
        if (scoped() && a.section.equals("home")) {
            result.removeIf(n -> !n.project.equals(a.projectId)
                || (a.query.isEmpty() ? !n.folder.equals(a.folderPath) : !FolderPaths.contains(a.folderPath, n.folder)));
        }
        selected = null;
        for (Notebook n : result) if (n.id.equals(a.librarySelected)) { selected = n; break; }
        if (selected == null && a.libraryReady) {
            a.librarySelected = "";
            if (a.libraryPreviewOpen && !showingNavigation) dismissLayer(previewAnchor);
        }
        rows.notes = result;
        rows.notifyDataSetChanged();
        if (!restored && !result.isEmpty()) {
            restored = true;
            list.setSelectionFromTop(Math.min(a.libraryFirst, rows.getCount()-1), a.libraryOffset);
        }
        renderNavigation();
        if (panes < 3 && a.libraryPreviewOpen && selected != null && layer == null) showPreview();
        else renderPreview();
    }

    private void select(Notebook n, View anchor) {
        hideKeyboard();
        a.librarySelected = n.id;
        selected = n; browseIndex=-1;
        previewAnchor = anchor;
        if (!grid()&&panes == 3) {
            renderPreview();
            appear(preview);
        } else showPreview();
        for (int i = 0; i < list.getChildCount(); i++) {
            if (list.getChildAt(i) instanceof NotebookRow)
                ((NotebookRow) list.getChildAt(i)).highlight();
        }
    }

    private void showPreview() {
        if (layer != null) dismissLayer(null);
        a.libraryPreviewOpen = true;
        preview = panel();
        openLayer(preview, false);
        renderPreview();
    }

    private View coverFor(Notebook note) {
        if (!a.noteLock.requiresUnlock(note.id)) return a.new Cover(note);
        Design.Icon lock = glyph("lock", colors.muted);
        lock.glyphScale = 1f;
        lock.setBackground(Design.rounded(colors.search, colors.border, dp(6)));
        return lock;
    }

    private void renderPreview() {
        if (preview == null) return;
        View docs=columns.getChildAt(columns.getChildCount()-2);
        if(!grid()&&panes==3&&docs!=null){
            preview.setVisibility(selected==null?View.GONE:View.VISIBLE);
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)docs.getLayoutParams();
            lp.width=selected==null?0:listWidth;lp.weight=selected==null?1:0;docs.setLayoutParams(lp);
        }
        Notebook n = selected;
        boolean locked = n != null && a.noteLock.requiresUnlock(n.id);
        String key = n == null ? "empty" : n.id + ":" + n.modifiedAt + ":" + locked + ":" + n.title;
        if (key.equals(previewKey)) return;
        previewKey = key;
        preview.removeAllViews();
        if (panes < 3) {
            View close = icon(a.arabic ? "next" : "back", str(R.string.library_back), colors.text,
                () -> dismissLayer(previewAnchor));
            preview.addView(close, cell());
        }
        if (n == null) {
            TextView prompt = text(str(R.string.library_choose_preview), 14, colors.muted, false);
            prompt.setGravity(Gravity.CENTER);
            preview.addView(prompt, new LinearLayout.LayoutParams(-1, 0, 1));
            return;
        }
        ScrollView titleScroll = new ScrollView(a);
        titleScroll.setVerticalScrollBarEnabled(false);
        LinearLayout title = a.horizontal();
        title.addView(coverFor(n), new LinearLayout.LayoutParams(dp(36), dp(48)));
        TextView name = text(n.title, 16, colors.text, true);
        name.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        LinearLayout.LayoutParams label = new LinearLayout.LayoutParams(0, -2, 1);
        label.setMarginStart(dp(8));
        title.addView(name, label);
        titleScroll.addView(title);
        preview.addView(titleScroll, new LinearLayout.LayoutParams(-1, dp(60)));
        a.space(preview, 12);
        int last = n.viewport.state().page();
        int index=Math.max(0,Math.min(n.pages.size()-1,browseIndex<0?last:browseIndex));
        FrameLayout sheet = new FrameLayout(a);
        a.rounded(sheet, colors.panel, colors.border, 8);
        if (locked) {
            TextView status = text(str(R.string.library_locked), 14, colors.muted, false);
            status.setGravity(Gravity.CENTER);
            sheet.addView(status, new FrameLayout.LayoutParams(-1, -1));
        } else {
            LibraryPagePreview thumb = new LibraryPagePreview(a,n,index,UiPerformance.high(a)?540:880,true);
            sheet.addView(thumb, new FrameLayout.LayoutParams(-1, -1));
        }
        preview.addView(sheet, new LinearLayout.LayoutParams(-1, 0, 1));
        a.space(preview, 12);
        if(!locked){
            LinearLayout paging=a.horizontal();paging.setGravity(Gravity.CENTER);
            View prev=icon(a.arabic?"next":"back",a.localized(R.string.minimal_previous_page_68),colors.text,()->flip(index-1));
            View next=icon(a.arabic?"back":"next",a.localized(R.string.minimal_next_page_69),colors.text,()->flip(index+1));
            prev.setEnabled(index>0);next.setEnabled(index+1<n.pages.size());
            paging.addView(prev,cell());TextView number=text((index+1)+" / "+n.pages.size(),14,colors.text,false);
            number.setTextDirection(View.TEXT_DIRECTION_LTR);number.setGravity(Gravity.CENTER);
            paging.addView(number,new LinearLayout.LayoutParams(0,-2,1));paging.addView(next,cell());
            paging.addView(icon("close",str(R.string.library_back),colors.text,()->{
                if(layer!=null)dismissLayer(previewAnchor);else{a.librarySelected="";refresh();}
            }),cell());
            preview.addView(paging);
            sheet.setOnTouchListener(new View.OnTouchListener(){float start;
                public boolean onTouch(View v,android.view.MotionEvent e){
                    if(e.getActionMasked()==0)start=e.getX();
                    if(e.getActionMasked()==1&&Math.abs(start-e.getX())>dp(48))flip(index+((start>e.getX())!=a.arabic?1:-1));return true;
                }});
        }
        LinearLayout open=a.horizontal();
        open.setGravity(Gravity.CENTER);
        open.setMinimumHeight(dp(48));
        open.setPadding(dp(12),dp(8),dp(12),dp(8));
        open.setFocusable(true);
        open.setBackground(Design.interactive(colors.button,colors.buttonEdge,dp(12),colors.onButton));
        open.addView(glyph("OpenDocument",colors.onButton),new LinearLayout.LayoutParams(dp(22),dp(22)));
        TextView caption=text(str(R.string.library_open),14,colors.onButton,true);
        caption.setPaddingRelative(dp(8),0,0,0);
        open.addView(caption,new LinearLayout.LayoutParams(-2,-2));
        open.setOnClickListener(v->{if(locked||browseIndex<0)a.open(n);else a.loadDocument(n.id,b->{a.open(b);if(a.book==b)a.navigate(index);});});
        preview.addView(open, new LinearLayout.LayoutParams(-1, -2));
    }

    private void flip(int i){if(selected==null||i<0||i>=selected.pages.size())return;browseIndex=i;previewKey="";renderPreview();}
    private void showNavigation() {
        hideKeyboard();
        if (layer != null) dismissLayer(null);
        showingNavigation = true;
        LinearLayout content = panel();
        content.addView(icon(a.arabic ? "next" : "back", str(R.string.library_back), colors.text,
            () -> dismissLayer(navAnchor)), cell());
        content.addView(navigation(), new LinearLayout.LayoutParams(-1, 0, 1));
        openLayer(content, true);
    }

    private void openLayer(View content, boolean fromStart) {
        layer = new FrameLayout(a);
        layer.setBackgroundColor(panes == 1 ? colors.background : 0x66000000);
        layer.setOnClickListener(v -> dismissLayer(fromStart ? navAnchor : previewAnchor));
        layer.setFocusableInTouchMode(true);
        ((View) page.getChildAt(0)).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        int max = panes == 1 ? -1 : Math.min(dp(430), width - dp(48));
        FrameLayout.LayoutParams frame = new FrameLayout.LayoutParams(max, -1, fromStart ? Gravity.START : Gravity.END);
        if (panes == 1) frame.setMargins(dp(12), dp(12), dp(12), dp(12));
        layer.addView(content, frame);
        content.setClickable(true);
        appear(content);
        page.addView(layer, new FrameLayout.LayoutParams(-1, -1));
        layer.requestFocus();
    }

    private void dismissLayer(View target) {
        if (layer == null) return;
        page.removeView(layer);
        layer = null;
        page.getChildAt(0).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        if (showingNavigation) navigation = null;
        else { preview = null; previewKey = ""; }
        showingNavigation = false;
        a.libraryPreviewOpen = false;
        if (target != null && target.isShown()) target.requestFocus();
        else if (list != null) list.requestFocus();
    }

    boolean back() {
        if (popup != null || sheet != null) { closeMenu(); return true; }
        if (layer != null) {
            dismissLayer(showingNavigation ? navAnchor : previewAnchor);
            return true;
        }
        if(folders()){if(a.foldersWorkspace!=null&&a.foldersWorkspace.back())return true;go("home");return true;}
        if(a.studyVisible||(!a.inSettings&&a.section.equals("favorites"))){go("home");return true;}
        if(a.inSettings)return settings!=null&&settings.backToIndex();
        if(searching){find(false);return true;}
        if (!a.query.isEmpty()) {
            if(a.libraryInput!=null)a.libraryInput.setText("");else a.query="";
            hideKeyboard();
            list.requestFocus();
            refresh();
            return true;
        }
        if (a.section.equals("home") && scoped()) {
            chooseFolder(a.folderPath.isEmpty() ? "" : a.projectId, FolderPaths.parent(a.folderPath), !a.folderPath.isEmpty() || !a.projectId.isEmpty());
            return true;
        }
        return false;
    }

    void remember() {
        if (list == null || list.getChildCount() == 0) return;
        a.libraryFirst = list.getFirstVisiblePosition();
        a.libraryOffset = list.getChildAt(0).getTop();
    }

    void close() {
        page.removeCallbacks(rebuild);
        remember();
        closeMenu();
        if(list!=null)list.setAdapter(null);
    }

    private void hideKeyboard() {
        InputMethodManager keyboard = a.getSystemService(InputMethodManager.class);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(page.getWindowToken(), 0);
    }

    private void creation(View anchor) {
        creation(anchor, false);
    }

    private void creation(View anchor, boolean additional) {
        int[] labels = {R.string.library_new_note, R.string.library_quick, R.string.library_import_pdf,
            R.string.library_import_image, R.string.library_new_folder, R.string.library_import_note,
            R.string.library_split, R.string.library_infinite, R.string.library_import_slides};
        String[] glyphs = {"BookPlus", "NotebookPen", "FileDown", "ImageDown", "FolderPlus",
            "BookDown", "OpenTwo", "Infinity", "PresentationImport"};
        ArrayList<Integer> ids = new ArrayList<>();
        ArrayList<String> choices = new ArrayList<>();
        int[] order = additional ? new int[]{1,3,5,7,8} : new int[]{0,4,2,6};
        for (int i : order) {
            ids.add(i);
            choices.add(IconRegistry.label(glyphs[i],i==6?str(R.string.split_title):str(labels[i])));
        }
        String more = a.tr("More actions", "إجراءات إضافية");
        if (!additional) choices.add(IconRegistry.label("More", more));
        menu(anchor, additional ? more : str(R.string.library_create), choices.toArray(new String[0]), i -> {
            if (i == ids.size()) {
                creation(anchor, true);
                anchor.setRotation(45);
            } else {
                a.creationAction(ids.get(i));
            }
        }, true);
    }

    void menu(View anchor, String title, String[] choices, MainActivity.Choice action) {
        menu(anchor, title, choices, action, false);
    }

    private void menu(View anchor, String title, String[] choices, MainActivity.Choice action, boolean preferAbove) {
        closeMenu();
        Rect visible = new Rect();
        Rect safe = new Rect();
        page.getWindowVisibleDisplayFrame(visible);
        int[] origin = new int[2];
        page.getLocationOnScreen(origin);
        safe.set(origin[0], origin[1], origin[0] + page.getWidth(), origin[1] + page.getHeight());
        if (!safe.intersect(visible)) return;
        safe.inset(dp(16), dp(16));
        int maxWidth = Math.min(safe.width(), dp(280));
        LinearLayout content = a.vertical();
        a.pad(content, 8);
        content.setLayoutDirection(a.arabic ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        content.setBackground(Design.popup(colors,dp(Design.POPUP)));
        if (android.os.Build.VERSION.SDK_INT >= 28) content.setAccessibilityPaneTitle(title);
        LinearLayout actions = a.vertical();
        ScrollView scrolling = new ScrollView(a);
        scrolling.addView(actions);
        content.addView(scrolling, new LinearLayout.LayoutParams(-1, -2));
        for (int i = 0; i < choices.length; i++) {
            int index = i;
            String name = choices[i];
            String symbol = IconRegistry.semantic(name);
            LinearLayout row = actionRow(name, symbol, false, 8, () -> {
                closeMenu();
                action.choose(index);
            });
            row.setMinimumHeight(dp(52));spacedRow(actions,row,4);
        }
        if (maxWidth <= 0 || safe.height() <= 0) return;
        content.measure(View.MeasureSpec.makeMeasureSpec(maxWidth, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int[] position = new int[2];
        anchor.getLocationOnScreen(position);
        int above = position[1] - dp(12) - safe.top;
        int below = safe.bottom - position[1] - anchor.getHeight() - dp(8);
        int desired = content.getMeasuredHeight();
        if (Math.max(above, below) < dp(144) || (preferAbove && above < desired)) {
            Dialog dialog = new Dialog(a);
            sheet = dialog;
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            android.graphics.drawable.GradientDrawable surface = Design.popup(colors, 0);
            float radius = dp(24);
            surface.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
            content.setBackground(surface);
            content.setPadding(dp(16), dp(8), dp(16), dp(8));
            scrolling.getLayoutParams().height = Math.min(Math.max(1, safe.height() - dp(16)), desired);
            dialog.setContentView(content);
            dialog.setOnDismissListener(d -> { if (sheet == dialog) sheet = null; restoreFocus(anchor); });
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(Math.min(safe.width(), dp(520)), -2);
                window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            }
        } else {
            boolean top = preferAbove ? above >= dp(144) : desired > below && above > below;
            int height = Math.min(desired, top ? above : below);
            scrolling.getLayoutParams().height = Math.max(1, height - dp(16));
            PopupWindow menu = new PopupWindow(content, maxWidth, height, true);
            popup = menu;
            menu.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            menu.setOutsideTouchable(true);
            menu.setElevation(dp(3));
            menu.setAnimationStyle(0);
            menu.setOnDismissListener(() -> { if (popup == menu) popup = null; restoreFocus(anchor); });
            int x = Math.min(safe.right - maxWidth, Math.max(safe.left, position[0] + anchor.getWidth() - maxWidth));
            int y = top ? position[1] - dp(12) - height : position[1] + anchor.getHeight() + dp(8);
            int[] inWindow = new int[2];
            page.getLocationInWindow(inWindow);
            menu.showAtLocation(page, Gravity.TOP | Gravity.LEFT, x - origin[0] + inWindow[0], y - origin[1] + inWindow[1]);
            UiPerformance.anchored(a,content,anchor);
            return;
        }
        if (preferAbove && UiPerformance.motion(a)) {
            content.setTranslationY(dp(8));
            content.setAlpha(.65f);
            content.animate().translationY(0).alpha(1).setDuration(FluidLayout.POPOVER).start();
        } else appear(content);
    }

    private void appear(View view) {
        if (!UiPerformance.motion(a)) return;
        view.animate().cancel();
        view.setAlpha(.65f);
        view.animate().alpha(1).setDuration(UiPerformance.duration(a, 150)).start();
    }

    private void restoreFocus(View anchor) {
        if(anchor.getRotation()!=0||anchor instanceof Design.Icon&&"plus".equals(((Design.Icon)anchor).kind)){anchor.animate().cancel();anchor.setRotation(0);anchor.setScaleX(1);anchor.setScaleY(1);}
        if (anchor.isAttachedToWindow()&&anchor.isShown()) anchor.requestFocus();
    }

    private void closeMenu() {
        if (popup != null) popup.dismiss();
        if (sheet != null) sheet.dismiss();
    }

    private void nav(int title, String icon, boolean selected, Runnable run) {
        if(!small){spacedRow(navigation,actionRow(str(title),icon,selected,10,run),8);return;}
        FrameLayout slot=new FrameLayout(a);
        Design.Icon button=icon(icon,str(title),selected?colors.accent:colors.text,run);
        button.setTooltipText(str(title));button.setSelected(selected);button.glyphScale=.94f;
        slot.addView(button,new FrameLayout.LayoutParams(dp(52),dp(52),Gravity.CENTER));
        if(selected){
            View mark=new View(a);mark.setBackground(Design.rounded(colors.accent,0,dp(2)));
            slot.addView(mark,new FrameLayout.LayoutParams(dp(3),dp(32),Gravity.START|Gravity.CENTER_VERTICAL));
            appear(mark);
        }
        spacedRow(navigation,slot,12);
    }

    private LinearLayout panel() {
        LinearLayout panel = a.vertical();
        a.pad(panel, 12);
        panel.setBackgroundColor(colors.panel);
        return panel;
    }

    private TextView text(String value, int sp, int color, boolean medium) {
        TextView label = a.label(value, sp);
        label.setTextColor(color);
        if (medium) label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return label;
    }

    private TextView labelAction(String label, int background, int tint, int radius, Runnable run) {
        TextView target = text(label, 14, tint, true);
        target.setMinimumHeight(dp(48));
        target.setMinWidth(dp(48));
        target.setPadding(dp(8), dp(4), dp(8), dp(4));
        target.setBackground(Design.interactive(background, 0, dp(radius), tint));
        target.setFocusable(true);
        target.setOnClickListener(v -> run.run());
        return target;
    }

    private LinearLayout actionRow(String label, String symbol, boolean active, int radius, Runnable run) {
        LinearLayout row = a.horizontal();
        row.setMinimumHeight(dp(48));
        row.setPaddingRelative(dp(8), dp(4), dp(8), dp(4));
        row.setBackground(Design.interactive(active ? colors.selected : Color.TRANSPARENT, 0, dp(radius), colors.accent));
        row.setSelected(active);
        if (symbol != null) row.addView(glyph(symbol, active?colors.accent:colors.text), new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView title = text(label, 15, active?colors.accent:colors.text, active);
        title.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, -2, 1);
        if (symbol != null) place.setMarginStart(dp(12));
        row.addView(title, place);
        row.setFocusable(true);
        row.setOnClickListener(v -> run.run());
        return row;
    }

    private Design.Icon glyph(String kind, int color) {
        Design.Icon glyph = new Design.Icon(a, kind, color);
        glyph.glyphScale = 1.8f;
        glyph.setFocusable(false);
        glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return glyph;
    }

    private Design.Icon icon(String kind, String description, int tint, Runnable action) {
        Design.Icon glyph = new Design.Icon(a, kind, tint);
        glyph.setLayoutParams(cell());
        glyph.setBackground(Design.interactive(Color.TRANSPARENT, 0, dp(8), tint));
        glyph.setContentDescription(description);
        glyph.setTooltipText(description);
        glyph.setFocusable(true);
        glyph.setOnClickListener(v -> action.run());
        return glyph;
    }

    private LinearLayout.LayoutParams cell() { return new LinearLayout.LayoutParams(dp(48), dp(48)); }

    private void spacedRow(LinearLayout container, View row, int spacing) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(spacing);
        container.addView(row, p);
    }

    private void divider(LinearLayout container, int tint) {
        View line = new View(a);
        line.setBackgroundColor(tint);
        container.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));
    }

    private final class Rows extends BaseAdapter {
        List<Notebook> notes = new ArrayList<>();
        public int getCount() { return (notes.size()+tracks-1)/tracks; }
        public Notebook getItem(int index) { return notes.get(index*tracks); }
        public long getItemId(int index) { return index; }
        public View getView(int index, View reused, ViewGroup parent) {
            if(grid()){
                LinearLayout line=reused instanceof LinearLayout?(LinearLayout)reused:a.horizontal();
                line.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);
                if(line.getChildCount()!=tracks){
                    line.removeAllViews();
                    for(int i=0;i<tracks;i++){
                        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(tileWidth,-2);
                        if(i>0)lp.setMarginStart(gap);
                        line.addView(new Tile(),lp);
                    }
                }
                for(int i=0;i<tracks;i++){
                    int pos=index*tracks+i;Tile t=(Tile)line.getChildAt(i);
                    t.setVisibility(pos<notes.size()?View.VISIBLE:View.INVISIBLE);
                    if(pos<notes.size())t.bind(notes.get(pos));
                }
                return line;
            }
            NotebookRow row = reused instanceof NotebookRow ? (NotebookRow) reused : new NotebookRow();
            row.bind(getItem(index));
            return row;
        }
    }

    private final class Tile extends LinearLayout{
        Notebook item;final FrameLayout image=new FrameLayout(a);final TextView name=text("",16,colors.text,true);
        final Design.Icon dots=icon("more","",colors.muted,()->a.documentActions(item));
        Tile(){
            super(a);setOrientation(VERTICAL);
            int inset=colors.dark?dp(8):0;
            if(colors.dark){
                setPadding(inset,inset,inset,inset);
                setBackground(Design.rounded(colors.surface,0,dp(12)));
            }
            addView(image,new LayoutParams(-1,Math.round((tileWidth-2*inset)*7f/5)));
            image.setOnClickListener(v->a.open(item));
            image.setOnLongClickListener(v->{a.documentActions(item,v);return true;});
            LinearLayout info=a.horizontal();info.setGravity(Gravity.CENTER_VERTICAL);a.space(this,12);addView(info);
            name.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);name.setMinHeight(dp(48));name.setGravity(Gravity.CENTER_VERTICAL);
            name.setOnClickListener(v->a.open(item));name.setOnLongClickListener(v->{select(item,image);return true;});
            info.addView(name,new LayoutParams(0,-2,1));info.addView(dots,cell());dots.setOnClickListener(v->a.documentActions(item,dots));
        }
        void bind(Notebook n){
            item=n;name.setText(n.title);dots.setContentDescription(str(R.string.library_more,n.title));dots.setTooltipText(dots.getContentDescription());
            image.removeAllViews();image.addView(coverFor(n),new FrameLayout.LayoutParams(-1,-1));image.setContentDescription(n.title);
        }
    }
    private final class NotebookRow extends LinearLayout {
        private final LinearLayout target;
        private final FrameLayout cover;
        private final TextView title;
        private final TextView favoriteMark=text("",16,colors.accent,false);
        private boolean favoriteShown;
        private final TextView meta=text("",13,colors.muted,false);
        private final android.widget.ProgressBar read=new android.widget.ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
        private final Design.Icon more;
        private Notebook note;

        NotebookRow() {
            super(a);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(dp(80));
            setPaddingRelative(dp(8),dp(8),dp(4),dp(8));
            target = a.horizontal();
            android.graphics.drawable.StateListDrawable background = new android.graphics.drawable.StateListDrawable();
            background.addState(new int[]{android.R.attr.state_activated}, Design.rounded(colors.selected,0,dp(12)));
            background.addState(new int[0], Design.rounded(colors.dark?colors.surface:Color.TRANSPARENT,0,dp(12)));
            setBackground(background);
            target.setBackground(Design.interactive(Color.TRANSPARENT, 0, dp(8), colors.text));
            target.setMinimumHeight(dp(64));
            target.setFocusable(true);
            target.setOnClickListener(v -> select(note, target));
            cover = new FrameLayout(a);
            cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            target.addView(cover, new LinearLayout.LayoutParams(dp(48), dp(64)));
            title = text("", 16, colors.text, true);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
            LinearLayout.LayoutParams label = new LinearLayout.LayoutParams(0, -2, 1);
            label.setMarginStart(dp(12));
            LinearLayout info=a.vertical();
            LinearLayout nameRow=a.horizontal();
            nameRow.addView(title,new LinearLayout.LayoutParams(0,-2,1));
            favoriteMark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            nameRow.addView(favoriteMark,new LinearLayout.LayoutParams(dp(24),-2));
            info.addView(nameRow);a.space(info,4);info.addView(meta);
            read.setProgressTintList(android.content.res.ColorStateList.valueOf(colors.accent));info.addView(read,new LayoutParams(-1,dp(4)));
            target.addView(info,label);
            addView(target, new LinearLayout.LayoutParams(0, -2, 1));
            more = icon("more", "", colors.text, () -> {});
            more.setRotation(90);
            more.setOnClickListener(v -> a.documentActions(note, more));
            LinearLayout.LayoutParams slot = cell();
            slot.setMarginStart(dp(8));
            addView(more, slot);
        }

        void bind(Notebook n) {
            if (note != n || (cover.getChildAt(0) instanceof Design.Icon) != a.noteLock.requiresUnlock(n.id)) {
                boolean animateFavorite=note!=null&&note.id.equals(n.id)&&favoriteShown!=n.favorite
                        &&UiPerformance.motion(a);
                favoriteShown=n.favorite;
                note = n;
                title.setText(n.title+(a.prefs.getBoolean("pin."+n.id,false)?"  ◆":""));
                favoriteMark.animate().cancel();
                favoriteMark.setAlpha(1);
                favoriteMark.setScaleX(1);favoriteMark.setScaleY(1);
                favoriteMark.setText(n.favorite?"★":animateFavorite?"☆":"");
                favoriteMark.setVisibility(n.favorite||animateFavorite?VISIBLE:INVISIBLE);
                if(animateFavorite){
                    favoriteMark.setAlpha(.5f);
                    favoriteMark.setScaleX(.8f);favoriteMark.setScaleY(.8f);
                    favoriteMark.animate().alpha(1).scaleX(1).scaleY(1).setDuration(135)
                            .withEndAction(()->{if(!favoriteShown)favoriteMark.setVisibility(INVISIBLE);}).start();
                }
                meta.setText(n.pages.size()+a.tr(" pages"," صفحات")+(n.modifiedAt>0?"  ·  "+android.text.format.DateUtils.getRelativeTimeSpanString(n.modifiedAt):""));
                read.setVisibility(!n.pdf.isEmpty()&&a.prefs.contains("opened."+n.id)&&!a.noteLock.locked(n.id)?VISIBLE:GONE);
                read.setMax(n.pages.size());read.setProgress(n.viewport.state().page()+1);
                target.setContentDescription(a.noteLock.requiresUnlock(n.id)
                    ? n.title + " · " + str(R.string.library_locked) : n.title);
                more.setContentDescription(str(R.string.library_more, n.title));
                more.setTooltipText(more.getContentDescription());
                cover.removeAllViews();
                cover.addView(coverFor(n), new FrameLayout.LayoutParams(-1, -1));
            }
            highlight();
        }

        void highlight() {
            boolean chosen = note.id.equals(a.librarySelected);
            title.setTextColor(chosen?colors.accent:colors.text);target.setSelected(chosen);
            setActivated(chosen);
        }
    }

}
