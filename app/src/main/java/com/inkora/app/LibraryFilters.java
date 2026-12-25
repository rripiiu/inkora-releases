package com.inkora.app;
import android.view.*;
import android.widget.*;
import java.util.*;
/** Compact filter row; independent of navigation and folder membership. */
final class LibraryFilters {
    static int selected(MainActivity a){return Math.max(0,Math.min(4,a.prefs.getInt("library.filter",0)));}
    static void show(MainActivity a){HorizontalScrollView scroll=new HorizontalScrollView(a);scroll.setHorizontalScrollBarEnabled(false);LinearLayout row=a.horizontal();scroll.addView(row);String[] labels={a.tr("All","الكل"),a.tr("Notebooks","الدفاتر"),a.tr("PDFs","ملفات PDF"),IconRegistry.label("Infinity",a.tr("Infinite Canvas","لوحات لا نهائية")),IconRegistry.label("Star",a.tr("Favorites","المفضلة"))};for(int i=0;i<labels.length;i++){int id=i;TextView chip=a.label(labels[i],13);boolean selected=id==selected(a);chip.setGravity(Gravity.CENTER);chip.setPadding(a.dp(14),0,a.dp(14),0);chip.setTextColor(selected?a.design.accentText:a.design.text);chip.setBackground(Design.interactive(selected?a.design.accent:a.design.secondary,0,a.dp(20),a.design.accent));chip.setSelected(selected);chip.setOnClickListener(v->{a.prefs.edit().putInt("library.filter",id).apply();a.fillLibrary();});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,a.dp(44));p.setMarginEnd(a.dp(8));row.addView(chip,p);}a.libraryItems.addView(scroll);a.space(a.libraryItems,12);}
    static void apply(MainActivity a,ArrayList<Notebook> docs){int f=selected(a);docs.removeIf(n->f==1&&(!n.pdf.isEmpty()||n.infinite)||f==2&&n.pdf.isEmpty()||f==3&&!n.infinite||f==4&&!n.favorite);}
}
