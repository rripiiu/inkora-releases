package com.inkora.app;
import android.view.*;
import android.widget.*;
import android.graphics.*;
final class EditorStrip extends LinearLayout {
 final MainActivity a;
 final LinearLayout tabs;
 final TextView state;
 final View[] commands;
 final Runnable hideState;
 void saving(int value){
    state.removeCallbacks(hideState);
    state.setText(value==0?a.localized(R.string.minimal_saving_70):value==1?a.localized(R.string.minimal_saved_71):a.localized(R.string.minimal_save_failed_72));
    state.setVisibility(VISIBLE);
    if(value==1)state.postDelayed(hideState,1200);
 }
 EditorStrip(MainActivity activity){
    super(activity);a=activity;setGravity(Gravity.CENTER_VERTICAL);setOrientation(HORIZONTAL);
    HorizontalScrollView scroll=new HorizontalScrollView(a);scroll.setHorizontalScrollBarEnabled(false);
    tabs=a.horizontal();scroll.addView(tabs);
    addView(scroll,new LayoutParams(0,-1,1));
    state=a.muted("",12);state.setVisibility(GONE);state.setMaxWidth(a.dp(86));state.setMaxLines(2);
    hideState=()->state.setVisibility(GONE);
    addView(state,new LayoutParams(-2,-2));
    commands=new View[]{a.editorUndo,a.editorRedo,a.editorSplitIcon,
        a.icon("Maximize",a.localized(R.string.minimal_focus_mode_73),a::toggleFullScreen)};
    for(View command:commands)addView(command,cell());
    refresh();
 }
 @Override protected void onMeasure(int width,int height){
    int room=View.MeasureSpec.getSize(width);
    for(int i=0;i<commands.length;i++){
        int min=i<2?244:352;
        int visibility=room>=a.dp(min)?VISIBLE:GONE;
        if(commands[i].getVisibility()!=visibility)commands[i].setVisibility(visibility);
    }
    super.onMeasure(width,height);
 }
 LayoutParams cell(){return new LayoutParams(a.dp(48),a.dp(48));}
 void refresh(){
    tabs.removeAllViews();
    if(a.book==null)return;
    for(String id:a.openTabIds()){
        boolean on=id.equals(a.book.id);
        String title=on?a.book.title:a.prefs.getString("tab.title."+id,a.localized(R.string.minimal_document_74));
        int color=on?a.book.cover:a.prefs.getInt("tab.cover."+id,a.design.muted);
        LinearLayout tab=a.horizontal();tab.setGravity(Gravity.CENTER_VERTICAL);tab.setSelected(on);
        tab.setBackground(Design.interactive(on?a.design.secondary:a.design.subtle,0,a.dp(9),a.design.accent));
        tab.setPaddingRelative(a.dp(10),0,0,0);
        View dot=new View(a);dot.setBackground(Design.rounded(color,a.design.muted,a.dp(5)));
        tab.addView(dot,new LayoutParams(a.dp(10),a.dp(10)));
        TextView label=a.label(title,15);label.setTextDirection(TEXT_DIRECTION_FIRST_STRONG);label.setSingleLine();label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setMaxWidth(a.dp(174));label.setPaddingRelative(a.dp(8),0,0,0);
        tab.addView(label,new LayoutParams(-2,-1));
        tab.setOnClickListener(v->{if(on)a.immersive.toggleDocuments();else a.switchTab(id);});
        tab.addView(a.icon("close",a.tr("Close ","إغلاق ")+title,()->a.closeTab(id)),cell());
        FrameLayout frame=new FrameLayout(a);frame.addView(tab,new FrameLayout.LayoutParams(-2,-1));
        if(on){
            View mark=new View(a);mark.setBackgroundColor(a.design.accent);
            frame.addView(mark,new FrameLayout.LayoutParams(-1,a.dp(2),Gravity.BOTTOM));
            frame.post(()->frame.requestRectangleOnScreen(new Rect(0,0,frame.getWidth(),frame.getHeight()),true));
        }
        LayoutParams lp=new LayoutParams(-2,-1);lp.setMarginEnd(a.dp(8));tabs.addView(frame,lp);
    }
 }
}
