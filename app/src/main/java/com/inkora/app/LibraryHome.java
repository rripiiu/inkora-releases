package com.inkora.app;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

final class LibraryHome {
    static String type(MainActivity a,Notebook n){
        return n.presentation()?"PPTX":!n.pdf.isEmpty()?"PDF":n.infinite?a.tr("Canvas","لوحة"):a.tr("Notebook","دفتر");
    }
    static String glyph(Notebook n){
        return n.presentation()?"PresentationImport":!n.pdf.isEmpty()?"pdf":n.infinite?"Infinity":"book";
    }
    static String pageName(MainActivity a,Notebook n,int page){
        if(n.infinite)return a.tr("Canvas","لوحة");
        if(n.presentation()){
            int slide=n.slideAt(page);
            return slide<0?a.tr("Notes page ","صفحة ملاحظات ")+(page+1):a.tr("Slide ","شريحة ")+(slide+1);
        }
        return a.tr("Page ","صفحة ")+(page+1);
    }
    static void render(MainActivity a,ArrayList<Notebook> notes){
        notes.removeIf(n->a.prefs.getLong("opened."+n.id,0)==0&&!n.id.equals(a.prefs.getString("lastNotebook","")));
        notes.sort(Comparator.comparingLong((Notebook n)->a.prefs.getLong("opened."+n.id,0)).reversed());
        String id=a.prefs.getString("lastNotebook","");
        Notebook last=null;
        for(Notebook note:notes)if(note.id.equals(id)){last=note;break;}
        if(last==null&&!notes.isEmpty())last=notes.get(0);
        if(last==null){
            LinearLayout empty=a.vertical();a.pad(empty,16);
            empty.setBackground(Design.rounded(a.design.surface,a.design.border,a.dp(12)));
            empty.addView(a.heading(a.tr("Start with a notebook","ابدأ بدفتر"),20));
            empty.addView(a.muted(a.tr("Create a notebook or import a document.","أنشئ دفترًا أو استورد مستندًا."),14));
            a.space(empty,12);
            empty.addView(a.primaryButton(a.tr("New notebook","دفتر جديد"),a::newBook),
                new LinearLayout.LayoutParams(-2,-2));
            a.libraryItems.addView(empty);return;
        }
        Notebook resume=last;
        int page=Math.min(last.pages.size()-1,last.viewport.state().page());
        android.content.res.Configuration config=a.getResources().getConfiguration();
        boolean stacked=config.screenWidthDp<300||config.fontScale>=1.5f&&config.screenWidthDp<440;
        LinearLayout card=stacked?a.vertical():a.horizontal();card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Design.interactive(a.design.surface,a.design.border,a.dp(12),a.design.accent));
        a.pad(card,16);
        LinearLayout text=a.vertical();text.setPaddingRelative(0,0,stacked?0:a.dp(12),0);
        TextView title=a.heading(last.title,24);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);text.addView(title);
        String progress=pageName(a,last,page);
        if(!last.infinite&&(!last.presentation()||last.slideAt(page)>=0))
            progress+=a.tr(" of "," من ")+(last.presentation()?last.slideCount():last.pages.size());
        text.addView(a.muted(progress,15));a.space(text,10);
        text.addView(a.primaryButton(a.tr("Continue","متابعة"),()->a.open(resume)),new LinearLayout.LayoutParams(-2,-2));
        card.addView(text,stacked?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));
        boolean wide=a.getResources().getConfiguration().screenWidthDp>=640;
        LinearLayout.LayoutParams preview=stacked?HigControls.spaced(a,-1,a.dp(76),true)
            :new LinearLayout.LayoutParams(a.dp(wide?160:92),a.dp(wide?110:76));
        card.addView(new LibraryPagePreview(a,last,page,240),preview);
        card.setOnClickListener(v->a.open(resume));a.libraryItems.addView(card);
        notes.remove(resume);
        if(notes.isEmpty())return;
        a.space(a.libraryItems,20);
        boolean covers=a.prefs.getBoolean("home.recent.covers",false);
        LinearLayout header=a.horizontal();header.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading=a.heading(a.tr("Recent files","الملفات الأخيرة"),20);
        header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        Design.Icon display=a.icon(covers?"LayoutList":"LayoutGrid",
            covers?a.tr("Show recent files as a list","اعرض الملفات الأخيرة كقائمة"):
                a.tr("Show recent files as covers","اعرض الملفات الأخيرة كأغلفة"),()->{
                    a.prefs.edit().putBoolean("home.recent.covers",!covers).apply();
                    a.fillLibrary();
                });
        display.setBackground(Design.interactive(a.design.secondary,a.design.border,a.dp(12),a.design.accent));
        header.addView(display);
        a.libraryItems.addView(header);
        List<Notebook> recent=notes.subList(0,Math.min(3,notes.size()));
        if(covers)renderCovers(a,recent);else renderRows(a,recent);
    }
    private static void renderRows(MainActivity a,List<Notebook> notes){
        for(Notebook n:notes){
            LinearLayout row=a.horizontal();row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(a.dp(56));row.setBackground(Design.interactive(a.design.surface,a.design.border,a.dp(12),a.design.accent));
            row.setPaddingRelative(a.dp(6),a.dp(5),a.dp(12),a.dp(5));
            Design.Icon icon=new Design.Icon(a,glyph(n),a.design.muted);
            icon.setFocusable(false);row.addView(icon,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));
            LinearLayout caption=a.vertical();
            TextView name=a.label(n.title,15);name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);
            caption.addView(name);TextView type=a.muted(type(a,n),12);type.setPadding(0,a.dp(2),0,0);caption.addView(type);
            row.addView(caption,new LinearLayout.LayoutParams(0,-2,1));
            row.setOnClickListener(v->a.open(n));a.libraryItems.addView(row,HigControls.spaced(a,-1,-2,true));
        }
    }
    private static void renderCovers(MainActivity a,List<Notebook> notes){
        android.content.res.Configuration c=a.getResources().getConfiguration();
        int columns=FluidLayout.coverColumns(c.screenWidthDp,c.fontScale,notes.size());
        LinearLayout row=null;
        for(int i=0;i<notes.size();i++){
            if(i%columns==0){
                row=a.horizontal();row.setGravity(Gravity.CENTER_HORIZONTAL|Gravity.TOP);
                a.libraryItems.addView(row,HigControls.spaced(a,-1,-2,true));
            }
            Notebook note=notes.get(i);
            LinearLayout card=a.vertical();card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setBackground(Design.interactive(a.design.bg,0,a.dp(12),a.design.accent));
            card.setPadding(a.dp(6),a.dp(4),a.dp(6),a.dp(8));
            View art=a.new Cover(note);art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            card.addView(art,new LinearLayout.LayoutParams(-1,a.dp(c.screenWidthDp>=640?156:132)));
            TextView name=a.label(note.title,14);name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);card.addView(name);
            TextView type=a.muted(type(a,note),12);type.setGravity(Gravity.CENTER);
            type.setPadding(0,a.dp(3),0,0);card.addView(type);
            card.setContentDescription(note.title+" · "+type.getText());card.setFocusable(true);card.setOnClickListener(v->a.open(note));
            LinearLayout.LayoutParams lp=c.screenWidthDp>=640
                ?new LinearLayout.LayoutParams(a.dp(176),-2):new LinearLayout.LayoutParams(0,-2,1);
            lp.setMarginEnd(a.dp(i%columns==columns-1?0:FluidLayout.GAP));
            row.addView(card,lp);
            if(i==notes.size()-1&&c.screenWidthDp<640)
                for(int j=i%columns+1;j<columns;j++)row.addView(new View(a),new LinearLayout.LayoutParams(0,0,1));
        }
    }
}
