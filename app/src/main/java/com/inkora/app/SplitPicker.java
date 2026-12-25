package com.inkora.app;

import android.app.Dialog;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.content.Intent;
import java.util.*;
import java.util.function.Consumer;

/** Select the second document before replacing any visible screen. */
final class SplitPicker {
    static void openFromLibrary(MainActivity a){pick(a,null,first->pick(a,first,second->confirmPair(a,first,second),false,true),false,true);}
    static void confirmPair(MainActivity a,Notebook first,Notebook second){LinearLayout body=a.horizontal();for(Notebook n:new Notebook[]{first,second}){LinearLayout card=a.vertical();a.pad(card,8);card.setBackground(Design.rounded(a.design.surface,a.design.border,a.dp(12)));card.addView(a.new Cover(n),new LinearLayout.LayoutParams(-1,a.dp(150)));TextView title=a.heading(n.title,14);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);card.addView(title);card.addView(a.muted((n.pdf.isEmpty()?IconRegistry.label("NotebookText",a.tr("Notebook","دفتر")):"PDF")+" · "+n.pages.size()+a.tr(" pages"," صفحات"),12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(a.dp(3),0,a.dp(3),0);body.addView(card,p);}a.dialog().setTitle(IconRegistry.label("OpenTwo",a.tr("Open Split View","فتح عرض مقسّم"))).setView(body).setPositiveButton(IconRegistry.label("OpenTwo",a.tr("Open Split View","فتح عرض مقسّم")),(d,w)->openPair(a,first,second)).setNegativeButton(IconRegistry.label("X",a.tr("Cancel","إلغاء")),null).show();}
    static void show(MainActivity a,Notebook first){pick(a,first,n->openPair(a,first,n),true);}
    static void replacement(MainActivity a,DocumentPane target){SplitWorkspace session=a.workspace;pick(a,target.book,n->{if(a.workspace!=session||target.closed)return;if(n.summary){a.loadDocument(n.id,loaded->{if(a.workspace==session&&!target.closed)session.replace(target,loaded);});}else session.replace(target,n);},false);}
    static void pick(MainActivity a,Notebook first,Consumer<Notebook> selected,boolean pair){pick(a,first,selected,pair,false);}
    static void pick(MainActivity a,Notebook first,Consumer<Notebook> selected,boolean pair,boolean libraryPair){
        LinearLayout body=a.vertical();EditText search=HigControls.field(a,a.design);search.setHint(a.localized(R.string.split_search));
        search.setSingleLine(true);body.addView(search);a.space(body,12);
        TextView filter=a.button(a.localized(R.string.split_all),()->{});
        TextView folder=a.button(a.localized(R.string.library_folders),()->{});
        LinearLayout filters=new HigControls.ActionRow(a);
        filters.addView(filter,new LinearLayout.LayoutParams(0,-2,1));
        filters.addView(folder,new LinearLayout.LayoutParams(0,-2,1));
        body.addView(filters);a.space(body,16);
        android.content.res.Configuration config=a.getResources().getConfiguration();
        boolean stack=config.screenWidthDp<355||config.fontScale>=1.35f;
        ListView list=new ListView(a);list.setDivider(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));list.setDividerHeight(0);list.setNestedScrollingEnabled(true);list.setCacheColorHint(android.graphics.Color.TRANSPARENT);list.setSelector(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));body.addView(list,new LinearLayout.LayoutParams(-1,a.dp(Math.max(160,Math.min(360,(int)(config.screenHeightDp*.86)-(stack?372:308))))));
        Dialog[] dialog={null};int[] group={0};FolderNavigation.Destination[] selectedFolder={null};ArrayList<Object> rows=new ArrayList<>();String[] labels={a.localized(R.string.split_recent),IconRegistry.label("TabStack",a.tr("Open tabs","التبويبات المفتوحة")),a.tr("Notebooks","الدفاتر"),a.tr("PDF documents","ملفات PDF"),IconRegistry.label("Star",a.tr("Favorites","المفضلة")),IconRegistry.label("Folder",a.tr("Folders","المجلدات"))};
        BaseAdapter adapter=new BaseAdapter(){public int getCount(){return rows.size();}public Object getItem(int p){return rows.get(p);}public long getItemId(int p){return p;}public boolean isEnabled(int p){return rows.get(p) instanceof Notebook;}public View getView(int p,View old,ViewGroup parent){Object item=rows.get(p);if(item instanceof String){TextView heading=a.heading((String)item,15);heading.setPadding(0,0,0,a.dp(8));return heading;}Notebook n=(Notebook)item;LinearLayout row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);a.pad(row,12);row.setMinimumHeight(a.dp(80));row.setBackground(Design.interactive(a.design.subtle,a.design.border,a.dp(12),a.design.accent));row.addView(a.new Cover(n),new LinearLayout.LayoutParams(a.dp(48),a.dp(64)));LinearLayout info=a.vertical();info.setPaddingRelative(a.dp(12),0,0,0);TextView title=a.heading(n.title,15);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(title);a.space(info,4);info.addView(a.muted((n.pdf.isEmpty()?IconRegistry.label("NotebookText",a.tr("Notebook","دفتر")):"PDF")+" · "+n.pages.size()+a.tr(" pages"," صفحات"),13));TextView location=a.muted(FolderNavigation.label(a,n.project,n.folder),13);location.setSingleLine(true);location.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(location);row.addView(info,new LinearLayout.LayoutParams(0,-2,1));LinearLayout wrapper=a.vertical();wrapper.setPadding(0,0,0,a.dp(8));wrapper.addView(row,new LinearLayout.LayoutParams(-1,-2));return wrapper;}};list.setAdapter(adapter);
        Runnable fill=()->{
            styleFilter(a,filter,selectedFolder[0]==null,"NotebookText");
            styleFilter(a,folder,selectedFolder[0]!=null,"Folder");
            rows.clear();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);ArrayList<Notebook> notes=new ArrayList<>(a.libraryCache);if(first!=null&&!libraryPair&&notes.stream().noneMatch(n->n.id.equals(first.id)))notes.add(first);notes.sort((x,y)->Long.compare(a.prefs.getLong("opened."+y.id,0),a.prefs.getLong("opened."+x.id,0)));Set<String> tabs=new HashSet<>(a.openTabIds()),seen=new HashSet<>();for(int g=0;g<6;g++){if(group[0]!=0&&group[0]!=g+1)continue;boolean header=false;for(Notebook n:notes){Projects.Project project=a.projects.get(n.project);if((libraryPair&&first!=null&&n.id.equals(first.id))||(selectedFolder[0]!=null&&(!n.project.equals(selectedFolder[0].project)||!n.folder.equals(selectedFolder[0].path)))||n.trashed||(project!=null&&project.trashed)||!(n.title+" "+FolderNavigation.label(a,n.project,n.folder)).toLowerCase(Locale.ROOT).contains(q))continue;boolean match=g==0?a.prefs.getLong("opened."+n.id,0)>0:g==1?tabs.contains(n.id):g==2?n.pdf.isEmpty():g==3?!n.pdf.isEmpty():g==4?n.favorite:!n.folder.isEmpty()||!n.project.isEmpty();if(match&&(group[0]!=0||seen.add(n.id))){if(!header){rows.add(labels[g]);header=true;}rows.add(n);}}}if(rows.isEmpty())rows.add(a.tr("No matching documents","لا توجد مستندات مطابقة"));adapter.notifyDataSetChanged();};
        filter.setOnClickListener(v->{
            if(selectedFolder[0]!=null){
                selectedFolder[0]=null;group[0]=0;
                folder.setText(a.localized(R.string.library_folders));fill.run();return;
            }
            String[] options=new String[7];options[0]=a.localized(R.string.split_all);System.arraycopy(labels,0,options,1,6);a.menu(IconRegistry.label("ListFilter",a.tr("Filter","تصفية")),options,i->{group[0]=i;filter.setText(options[i]);fill.run();});});
        folder.setOnClickListener(v->{ArrayList<FolderNavigation.Destination> ds=FolderNavigation.destinations(a);String[] labels2=new String[ds.size()+1];labels2[0]=a.tr("All folders","جميع المجلدات");for(int i=0;i<ds.size();i++)labels2[i+1]=ds.get(i).label;a.menu(IconRegistry.label("FolderInput",a.tr("Browse folders","استعراض المجلدات")),labels2,i->{selectedFolder[0]=i==0?null:ds.get(i-1);folder.setText(i==0?IconRegistry.label("Folder",a.tr("Folders","المجلدات")):labels2[i]);group[0]=0;filter.setText(a.localized(R.string.split_all));fill.run();});});
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int count){fill.run();}public void afterTextChanged(Editable e){}});
        list.setOnItemClickListener((parent,view,pos,id)->{Object item=rows.get(pos);if(!(item instanceof Notebook))return;Notebook n=(Notebook)item;LinearLayout preview=a.vertical();preview.addView(a.new Cover(n),new LinearLayout.LayoutParams(-1,a.dp(230)));preview.addView(a.muted((n.pdf.isEmpty()?IconRegistry.label("NotebookText",a.tr("Notebook","دفتر")):"PDF")+" · "+n.pages.size()+a.tr(" pages"," صفحات"),14));a.dialog().setTitle(n.title).setView(preview).setPositiveButton(libraryPair?IconRegistry.label("SquareCheck",a.tr("Select","اختيار")):IconRegistry.label("OpenTwo",a.tr("Open beside","فتح بجانب")),(d,w)->{dialog[0].dismiss();selected.accept(n);}).setNegativeButton(IconRegistry.label("X",a.tr("Cancel","إلغاء")),null).show();});
        if(pair){a.space(body,12);LinearLayout actions=a.horizontal();actions.addView(a.button(IconRegistry.label("BookPlus",a.tr("New notebook","دفتر جديد")),()->{dialog[0].dismiss();a.pendingSplitFirst=first;a.newBook();}),new LinearLayout.LayoutParams(0,-2,1));actions.addView(new View(a),new LinearLayout.LayoutParams(a.dp(12),1));actions.addView(a.button(IconRegistry.label("FileDown",a.tr("Import PDF","استيراد PDF")),()->{dialog[0].dismiss();a.pendingSplitFirst=first;a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/pdf").addCategory(Intent.CATEGORY_OPENABLE),39);}),new LinearLayout.LayoutParams(0,-2,1));body.addView(actions);if(a.workspace!=null&&!a.workspace.split()&&a.hasSavedSplit())body.addView(a.button(IconRegistry.label("SplitTwo",a.tr("Restore previous split","استعادة العرض السابق")),()->{dialog[0].dismiss();a.restoreSplit();}));}
        String title=libraryPair&&first!=null?a.tr("Select second document","اختر المستند الثاني"):
            libraryPair||pair?a.localized(R.string.split_title):a.tr("Replace document","استبدال المستند");
        dialog[0]=a.dialog().setTitle(title).setView(body).wide()
            .setNegativeButton(a.localized(R.string.ui_cancel),null).show();
        if(a.floatingTools!=null){FloatingTools tools=a.floatingTools;tools.panel.setVisibility(View.GONE);dialog[0].setOnDismissListener(d->{if(a.floatingTools==tools&&a.writableEditor())tools.panel.setVisibility(View.VISIBLE);});}fill.run();
    }
    static void styleFilter(MainActivity a,TextView label,boolean active,String kind){
        Design d=a.design;
        if(label.getTag()!=null&&label.isSelected()==active)return;
        label.setTag(kind);label.setSelected(active);
        label.setTextColor(active?d.accent:d.text);
        label.setBackground(Design.interactive(active?d.selected:d.secondary,active?d.accent:d.border,a.dp(12),d.accent));
        android.graphics.drawable.Drawable icon=IconRegistry.drawable(a,active?"Check":kind);
        if(icon!=null){
            icon=icon.mutate();icon.setTint(active?d.accent:d.text);
            icon.setBounds(0,0,a.dp(20),a.dp(20));
            label.setCompoundDrawablesRelative(icon,null,null,null);label.setCompoundDrawablePadding(a.dp(8));
        }
    }
    static void openPair(MainActivity a,Notebook first,Notebook second){
        if(a.workspace!=null&&a.book!=null&&a.book.id.equals(first.id)&&!a.workspace.split()){add(a,second);return;}
        if(first.summary)a.loadDocument(first.id,n->{a.open(n);add(a,second);});else{a.open(first);add(a,second);}
    }
    static void add(MainActivity a,Notebook n){if(a.noteLock.requiresUnlock(n.id)){a.noteLock.access(n.id,()->add(a,n));return;}if(a.workspace==null||a.workspace.split())return;if(a.book.id.equals(n.id)){a.openSecondPage();return;}if(n.summary){a.loadDocument(n.id,loaded->add(a,loaded));return;}if(n.trashed)return;a.rememberTab(n);a.workspace.add(n,n.viewport);a.save();a.buildTabs();}
}
