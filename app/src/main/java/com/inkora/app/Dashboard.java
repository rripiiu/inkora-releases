package com.inkora.app;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.content.SharedPreferences;
import java.time.*;
import java.time.temporal.WeekFields;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.json.*;

final class Dashboard {
 final MainActivity a;
 final LinearLayout root;
 final SharedPreferences pref;
 final FocusTimer clock;
 final StudyHub cards;
 final Design d;
 final Locale locale;
 LocalDate day=LocalDate.now();
 boolean all;
 Dashboard(MainActivity a,LinearLayout root){
    this.a=a;this.root=root;d=a.design;pref=a.prefs;cards=new StudyHub(a);clock=new FocusTimer(pref);
    locale=a.arabic?new Locale("ar","OM"):Locale.getDefault().getLanguage().equals("en")?Locale.getDefault():Locale.US;
 }
 String t(String en,String ar){return a.tr(en,ar);}
 int dp(float n){return a.dp(n);}
 int mins(LocalDate date){return pref.getInt("study.focus.minutes."+date,0);}
 int count(LocalDate date){return pref.getInt("study.focus.completed."+date,0);}
 JSONArray tasks(LocalDate day){try{return new JSONArray(pref.getString("tasks."+day,"[]"));}catch(Exception e){return new JSONArray();}}
 void render(){
    root.removeAllViews();clock.complete();
    boolean wide=a.getResources().getConfiguration().screenWidthDp>=850&&a.getResources().getConfiguration().fontScale<1.4;
    LocalDate first=day.with(java.time.temporal.TemporalAdjusters.previousOrSame(WeekFields.of(locale).getFirstDayOfWeek()));
    HorizontalScrollView week=new HorizontalScrollView(a);week.setHorizontalScrollBarEnabled(false);
    LinearLayout days=a.horizontal();week.addView(days);root.addView(week);
    days.addView(a.icon(a.arabic?"next":"back",a.localized(R.string.minimal_previous_week_31),()->{day=day.minusWeeks(1);render();}));
    for(int i=0;i<7;i++){
        LocalDate date=first.plusDays(i);
        boolean selected=date.equals(day);
        String shortName=date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.NARROW,locale);
        TextView cell=a.label(shortName+"\n"+date.getDayOfMonth()+((tasks(date).length()>0||count(date)>0)?" •":""),15);
        cell.setContentDescription(date.format(DateTimeFormatter.ofPattern("EEEE d MMMM",locale)));
        cell.setMinHeight(dp(56));cell.setGravity(Gravity.CENTER);cell.setSelected(selected);
        cell.setBackground(Design.interactive(selected?d.button:Color.TRANSPARENT,selected?d.buttonEdge:0,dp(12),d.accent));
        cell.setTextColor(selected?d.onButton:d.text);
        cell.setOnClickListener(v->{day=date;all=false;render();});
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(wide?64:48),-2);
        lp.setMarginStart(dp(8));days.addView(cell,lp);
        if(selected)cell.post(()->cell.requestRectangleOnScreen(new Rect(0,0,cell.getWidth(),cell.getHeight()),true));
    }
    days.addView(a.icon(a.arabic?"back":"next",a.localized(R.string.minimal_next_week_32),()->{day=day.plusWeeks(1);render();}));
    a.space(root,24);
    LinearLayout split=wide?a.horizontal():a.vertical(),left=a.vertical(),right=a.vertical();
    split.setGravity(Gravity.TOP);root.addView(split);left.setGravity(Gravity.CENTER_HORIZONTAL);
    split.addView(left,new LinearLayout.LayoutParams(wide?0:-1,-2,wide?44:0));
    LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(wide?0:-1,-2,wide?56:0);
    if(wide)rp.setMarginStart(dp(24));else rp.topMargin=dp(24);
    split.addView(right,rp);
    Ring ring=new Ring();left.addView(ring,new LinearLayout.LayoutParams(-1,dp(wide?264:212)));
    ring.setOnClickListener(v->duration());
    a.space(left,20);
    TextView play=a.primaryButton("",()->{if(clock.state()==1)clock.pause();else clock.start();render();});
    play.setMaxWidth(dp(280));play.setMinHeight(dp(52));left.addView(play,new LinearLayout.LayoutParams(-2,-2));
    TextView controls=a.button(a.localized(R.string.minimal_session_options_33),this::options);
    a.space(left,12);controls.setMaxWidth(dp(280));left.addView(controls,new LinearLayout.LayoutParams(-2,-2));
    ring.play=play;ring.update();
    JSONArray items=cards.cards();int due=0;String deck="";
    for(int i=0;i<items.length();i++){
        JSONObject card=items.optJSONObject(i);
        if(card!=null&&card.optLong("due")<=System.currentTimeMillis()){
            due++;String name=card.optString("set");if(due==1)deck=name;else if(!name.equals(deck))deck="";
        }
    }
    FrameLayout stack=new FrameLayout(a);
    for(int k=2;k>=0;k--){
        LinearLayout face=a.vertical();a.pad(face,18);
        face.setBackground(Design.interactive(Design.blend(d.accent,d.surface,d.dark?.13f+.07f*k:.1f+.05f*k),0,dp(16),d.accent));
        if(k==0){
            face.setMinimumHeight(dp(116));face.setGravity(Gravity.CENTER_VERTICAL);
            face.addView(a.heading(deck.isEmpty()?a.localized(R.string.minimal_flashcards_34):deck,20));a.space(face,8);
            face.addView(a.label(items.length()==0?a.localized(R.string.minimal_create_first_card_35):due+t(" cards due"," بطاقات مستحقة"),15));
            face.setOnClickListener(v->{if(items.length()==0)cards.edit(-1,"",0);else cards.decks();});
        }
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,k==0?-2:dp(116));lp.leftMargin=lp.rightMargin=dp(k*8);lp.topMargin=dp(k*6);stack.addView(face,lp);
    }
    right.addView(stack);a.space(right,24);
    int goal=pref.getInt("daily.goal",60);
    TextView target=a.heading((day.equals(LocalDate.now())?a.localized(R.string.minimal_today_s_goal_36):day.toString())+"     "+mins(day)+" / "+goal+t(" min"," د"),17);
    target.setMinHeight(dp(48));target.setOnClickListener(v->a.menu(a.localized(R.string.minimal_daily_goal_37),new String[]{"15","30","45","60","90","120","180"},i->{pref.edit().putInt("daily.goal",new int[]{15,30,45,60,90,120,180}[i]).apply();render();}));
    right.addView(target);right.addView(bar(mins(day),goal),new LinearLayout.LayoutParams(-1,dp(8)));
    a.space(right,12);
    if(count(day)>0)right.addView(a.muted(t("Sessions · ","الجلسات · ")+count(day),14));
    JSONArray tasks=tasks(day);
    if(tasks.length()==0)right.addView(a.actionButton(a.localized(R.string.minimal_add_task_38),this::task,2));
    for(int i=0;i<(all?tasks.length():Math.min(3,tasks.length()));i++){
        JSONObject job=tasks.optJSONObject(i);if(job==null)continue;
        CheckBox check=new CheckBox(a);check.setMinHeight(dp(54));check.setTextColor(d.text);check.setTextSize(16);
        check.setButtonTintList(android.content.res.ColorStateList.valueOf(d.accent));
        check.setText(job.optString("name")+"    "+job.optString("time"));check.setChecked(job.optBoolean("done"));
        check.setOnCheckedChangeListener((v,on)->{try{job.put("done",on);save(tasks);}catch(Exception e){a.error(e);}});
        right.addView(check);
    }
    if(tasks.length()>3)right.addView(a.button(all?a.localized(R.string.minimal_show_less_39):a.localized(R.string.minimal_view_all_40),()->{all=!all;render();}));
 }
 View bar(int value,int max){
    LinearLayout track=a.horizontal();track.setBackground(Design.rounded(d.secondary,0,dp(4)));track.setWeightSum(Math.max(1,max));
    View fill=new View(a);fill.setBackground(Design.rounded(d.accent,0,dp(4)));track.addView(fill,new LinearLayout.LayoutParams(0,-1,Math.min(max,value)));return track;
 }
 void save(JSONArray list){pref.edit().putString("tasks."+day,list.toString()).apply();}
 void task(){
    LinearLayout form=a.vertical();EditText name=HigControls.field(a,d);name.setHint(a.localized(R.string.minimal_task_name_41));form.addView(name);
    TextView time=a.button(a.localized(R.string.minimal_choose_time_42),()->{});form.addView(time);
    time.setOnClickListener(v->new android.app.TimePickerDialog(a,(p,h,m)->time.setText(String.format(locale,"%02d:%02d",h,m)),12,0,true).show());
    a.dialog().setTitle(a.tr("New task","مهمة جديدة")).setView(form).focusField().validate(()->{
        if(!name.getText().toString().trim().isEmpty())return true;
        name.setError(a.tr("Enter a task name","أدخل اسم المهمة"));name.requestFocus();return false;
    }).setPositiveButton(a.localized(R.string.minimal_add_43),(v,w)->{
        try{String title=name.getText().toString().trim();if(title.isEmpty())return;
        JSONArray data=tasks(day);data.put(new JSONObject().put("name",title).put("time",time.getText().toString().contains(":")?time.getText().toString():""));save(data);render();}catch(Exception e){a.error(e);}
    }).setNegativeButton(a.localized(R.string.minimal_cancel_26),null).show();
 }
 void duration(){
    if(clock.state()==1||clock.state()==2){options();return;}
    a.menu(a.localized(R.string.minimal_minutes_44),new String[]{"5","10","15","25","45","60"},i->{clock.duration(new int[]{5,10,15,25,45,60}[i]);render();});
 }
 void options(){
    a.menu(a.localized(R.string.minimal_session_options_33),new String[]{a.localized(R.string.minimal_stop_45),a.localized(R.string.minimal_reset_46),a.localized(R.string.minimal_duration_47),a.localized(R.string.minimal_break_5_min_48),a.localized(R.string.minimal_link_notebook_49),a.localized(R.string.minimal_focus_tools_50)},i->{
        if(i==5){cards.session();return;}
        if(i==4){
            ArrayList<Notebook> books=a.books();String[] names=new String[books.size()+1];names[0]=a.localized(R.string.minimal_no_notebook_51);
            for(int k=0;k<books.size();k++)names[k+1]=books.get(k).title;
            a.menu(a.localized(R.string.minimal_notebook_52),names,k->pref.edit().putString("focus.subject",k==0?"":books.get(k-1).id).apply());return;
        }
        if(i==0&&clock.state()!=FocusTimer.IDLE&&clock.state()!=FocusTimer.COMPLETED)clock.stop();
        if(i==1)clock.reset();
        if(i>=2&&(clock.state()==1||clock.state()==2)){FluidFeedback.show(a,a.localized(R.string.minimal_stop_the_current_session_first_53));return;}
        if(i==2){duration();return;}
        if(i==3){pref.edit().putInt("focus.beforeBreak",clock.duration()).apply();clock.duration(5);clock.start();}
        render();
    });
 }
 void add(){a.menu(a.localized(R.string.minimal_add_43),new String[]{a.localized(R.string.minimal_task_54),a.localized(R.string.minimal_flashcard_55),a.localized(R.string.minimal_focus_session_56),a.localized(R.string.minimal_decks_57)},i->{
    if(i==0)task();else if(i==1)cards.edit(-1,"",0);else if(i==2)cards.session();else cards.decks();
 });}
 void insights(){
    LinearLayout body=a.vertical();int minutes=0,sessions=0,current=0,previous=0,streak=0;
    LocalDate today=LocalDate.now();
    for(String key:pref.getAll().keySet()){
        if(key.startsWith("study.focus.minutes."))minutes+=pref.getInt(key,0);
        if(key.startsWith("study.focus.completed."))sessions+=pref.getInt(key,0);
    }
    LocalDate from=today.minusDays(count(today)>0?0:1);while(count(from.minusDays(streak))>0)streak++;
    for(int i=0;i<7;i++){current+=mins(today.minusDays(i));previous+=mins(today.minusDays(i+7));}
    body.addView(a.heading(String.format(locale,"%.1f",minutes/60.)+t(" h   ·   "," س   ·   ")+sessions+t(" sessions"," جلسات"),20));
    a.space(body,12);
    body.addView(a.label(t("Average · ","المتوسط · ")+(sessions==0?0:minutes/sessions)+t(" min   ·   Streak "," د   ·   أيام متتالية ")+streak,15));
    a.space(body,16);body.addView(a.label(t("Last 7 days / previous week · ","آخر ٧ أيام / الأسبوع السابق · ")+current+" / "+previous+t(" min"," د"),15));
    for(int i=6;i>=0;i--){LocalDate date=today.minusDays(i);LinearLayout r=a.horizontal();r.addView(a.label(date.getDayOfMonth()+"  ·  "+mins(date),14),new LinearLayout.LayoutParams(dp(90),dp(36)));r.addView(bar(mins(date),Math.max(current,1)),new LinearLayout.LayoutParams(0,dp(6),1));body.addView(r);}
    body.addView(a.label(t("Goal · ","الهدف · ")+mins(today)+" / "+pref.getInt("daily.goal",60),15));
    body.addView(a.label(t("Reviews · ","المراجعات · ")+pref.getInt("reviews",0)+t("   Correct · ","   الصحيحة · ")+pref.getInt("correct",0),15));
    for(Notebook n:a.libraryCache)if(pref.contains("minutes."+n.id)&&!a.noteLock.locked(n.id))body.addView(a.label(n.title+" · "+pref.getInt("minutes."+n.id,0),15));
    a.dialog().setTitle(a.localized(R.string.minimal_insights_58)).setView(body).setNegativeButton(a.localized(R.string.minimal_close_59),null).show();
 }
 final class Ring extends View implements Runnable{
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);TextView play;long sec;int state;
    Ring(){super(a);setFocusable(true);}
    void update(){
        state=clock.state();sec=(clock.remaining()+999)/1000;
        play.setText(state==1?a.localized(R.string.minimal_pause_60):state==2?a.localized(R.string.minimal_resume_61):a.localized(R.string.study_start));
        setContentDescription(t("Minutes · ","الدقائق · ")+sec/60);invalidate();
    }
    public void run(){if(!isShown())return;if(clock.state()!=state){render();return;}sec=(clock.remaining()+999)/1000;invalidate();if(state==1)postDelayed(this,1000);}
    protected void onWindowVisibilityChanged(int v){super.onWindowVisibilityChanged(v);removeCallbacks(this);if(v==VISIBLE)post(this);}
    protected void onDetachedFromWindow(){removeCallbacks(this);super.onDetachedFromWindow();}
    protected void onDraw(Canvas c){
        float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-dp(6);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(4));paint.setColor(d.secondary);c.drawCircle(x,y,r,paint);
        paint.setColor(d.accent);c.drawArc(x-r,y-r,x+r,y+r,-90,360*sec/(60f*clock.duration()),false,paint);
        paint.setStyle(Paint.Style.FILL);paint.setTextAlign(Paint.Align.CENTER);paint.setColor(d.text);
        paint.setTextSize(r*.46f);c.drawText(String.format(Locale.ROOT,"%02d:%02d",sec/60,sec%60),x,y+dp(4),paint);
        paint.setTextSize(dp(17));paint.setColor(d.muted);c.drawText(pref.contains("focus.beforeBreak")?a.localized(R.string.minimal_break_62):a.localized(R.string.minimal_focus_63),x,y+dp(40),paint);
    }
 }
}
