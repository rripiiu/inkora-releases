package com.inkora.app;
import android.app.Dialog;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import com.inkora.ink.ReviewSchedule;

/** Offline, manually authored study materials; no simulated AI. */
final class StudyHub {
 final MainActivity a; StudyHub(MainActivity a){this.a=a;}
 JSONArray cards(){try{return new JSONArray(a.prefs.getString("study.cards","[]"));}catch(Exception e){return new JSONArray();}}
 void save(JSONArray cards){a.prefs.edit().putString("study.cards",cards.toString()).apply();}
 LinearLayout card(){LinearLayout card=a.vertical();a.pad(card,14);a.rounded(card,a.design.surface,a.design.border,12);return card;}
 void open(){if(a.studyVisible&&a.libraryWorkspace!=null)a.libraryWorkspace.updateDashboard();else a.selectSection("study");}

 void render(LinearLayout target){
    boolean wide=a.getResources().getConfiguration().screenWidthDp>=800*a.getResources().getConfiguration().fontScale;
    LinearLayout row=wide?a.horizontal():a.vertical();
    target.addView(row);
    LinearLayout.LayoutParams focus=new LinearLayout.LayoutParams(wide?0:-1,-2,wide?1:0);
    focus.setMarginEnd(wide?a.dp(12):0);focus.bottomMargin=wide?0:a.dp(12);
    row.addView(action("Timer",a.localized(R.string.study_start),true,this::session),focus);
    row.addView(action("Flashcard",a.localized(R.string.study_review),false,this::decks),
        new LinearLayout.LayoutParams(wide?0:-1,-2,wide?1:0));
 }
 private View action(String glyph,String title,boolean primary,Runnable run){
    LinearLayout button=a.horizontal();button.setMinimumHeight(a.dp(76));button.setGravity(Gravity.CENTER_VERTICAL);

    button.setBackground(Design.interactive(primary?a.design.accentSoft:a.design.subtle,
        primary?a.design.accent:a.design.border,a.dp(12),a.design.accent));
    a.pad(button,16);
    Design.Icon icon=new Design.Icon(a,glyph,primary?a.design.accent:a.design.text);icon.setFocusable(false);
    icon.glyphScale=2;button.addView(icon,new LinearLayout.LayoutParams(a.dp(24),a.dp(24)));
    TextView label=a.heading(title,16);label.setPaddingRelative(a.dp(12),0,0,0);button.addView(label,new LinearLayout.LayoutParams(0,-2,1));
    button.setOnClickListener(v->run.run());return button;
 }
 void session(){
    FocusTimer clock=new FocusTimer(a.prefs);
    LinearLayout content=card();TextView stats=a.muted("",14),value=a.heading("",36);content.addView(value);
    TextView duration=a.button("",()->a.menu(a.tr("Duration","المدة"),new String[]{"15 min","25 min","45 min","60 min"},
        i->clock.duration(new int[]{15,25,45,60}[i])));
    content.addView(duration,HigControls.spaced(a,-1,-2,true));content.addView(stats,HigControls.spaced(a,-1,-2,true));
    TextView toggle=a.primaryButton("",()->{if(clock.state()==FocusTimer.RUNNING)clock.pause();else clock.start();});
    content.addView(toggle,HigControls.spaced(a,-1,-2,true));content.addView(a.button(a.tr("Reset","إعادة الضبط"),clock::reset),HigControls.spaced(a,-1,-2,true));
    content.addView(a.button(a.tr("Math Studio","استوديو الرياضيات"),()->MathStudio.show(a)),HigControls.spaced(a,-1,-2,true));
    Dialog dialog=a.dialog().setTitle(a.tr("Focus session","جلسة تركيز")).setView(content)
        .setNegativeButton(a.tr("Close","إغلاق"),null).show();
    Runnable tick=new Runnable(){public void run(){
        if(!dialog.isShowing())return;
        long seconds=(clock.remaining()+999)/1000;
        value.setText(String.format(Locale.US,"%02d:%02d",seconds/60,seconds%60));
        stats.setText(clock.minutes()+a.tr(" min · "," دقيقة · ")+clock.sessions()+a.tr(" sessions today"," جلسات اليوم"));
        toggle.setText(clock.state()==FocusTimer.RUNNING?a.tr("Pause","إيقاف مؤقت"):
            clock.state()==FocusTimer.PAUSED?a.tr("Resume","استئناف"):a.tr("Start","ابدأ"));
        duration.setEnabled(clock.state()==FocusTimer.IDLE||clock.state()==FocusTimer.COMPLETED);
        duration.setText(clock.duration()+a.tr(" min · Duration"," دقيقة · المدة"));
        value.postDelayed(this,250);
    }};
    dialog.setOnDismissListener(d->value.removeCallbacks(tick));value.post(tick);
 }
 void decks(){
    JSONArray cards=cards();Map<String,ArrayList<Integer>> decks=new LinkedHashMap<>();
    for(int i=0;i<cards.length();i++){
        JSONObject card=cards.optJSONObject(i);if(card==null)continue;
        String name=card.optString("set").trim();if(name.isEmpty())name=a.tr("General","عام");
        decks.computeIfAbsent(name,k->new ArrayList<>()).add(i);
    }
    ArrayList<String> choices=new ArrayList<>();ArrayList<Runnable> actions=new ArrayList<>();
    choices.add(a.tr("Review due cards","مراجعة البطاقات المستحقة"));actions.add(this::review);
    for(Map.Entry<String,ArrayList<Integer>> deck:decks.entrySet()){
        choices.add(deck.getKey()+" · "+deck.getValue().size());actions.add(()->deck(deck.getKey(),deck.getValue()));
    }
    choices.add(a.tr("New flashcard","بطاقة جديدة"));actions.add(()->edit(-1,null,-1));
    choices.add(a.tr("Study Tape review","مراجعة أشرطة المذاكرة"));actions.add(this::studyTape);
    a.menu(a.tr("Flashcard decks","مجموعات المراجعة"),choices.toArray(new String[0]),i->actions.get(i).run());
 }
 private void studyTape(){
    ArrayList<Notebook> notes=new ArrayList<>();
    for(Notebook n:a.libraryCache)if(!n.trashed&&n.studyObjects.values().stream()
        .anyMatch(list->list.stream().anyMatch(object->object.kind.equals("tape"))))notes.add(n);
    if(notes.isEmpty()){
        Toast.makeText(a,a.tr("Create Study Tape in a document first","أنشئ شريط مذاكرة في مستند أولاً"),Toast.LENGTH_SHORT).show();return;
    }
    a.menu(a.tr("Study Tape","شريط المذاكرة"),notes.stream().map(n->n.title).toArray(String[]::new),
        i->a.loadDocument(notes.get(i).id,n->{a.open(n);a.creative.review();}));
 }
 String day(long time){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new java.util.Date(time));}
 void deck(String title,ArrayList<Integer> ids){JSONArray all=cards();String[] names=new String[ids.size()];for(int i=0;i<ids.size();i++)names[i]=all.optJSONObject(ids.get(i)).optString("q");a.menu(title,names,i->{int index=ids.get(i);JSONObject card=all.optJSONObject(index);a.menu(title,new String[]{a.tr("Review","مراجعة"),IconRegistry.label("SquarePen",a.tr("Edit","تعديل")),IconRegistry.label("SmartReference",a.tr("Open source note","فتح الملاحظة المصدر")),IconRegistry.label("Trash2",a.tr("Delete","حذف"))},k->{if(k==0)reviewCard(index);else if(k==1)edit(index,null,-1);else if(k==2)source(card);else{JSONArray next=cards();next.remove(index);save(next);decks();}});});}
 void edit(int index,String source,int page){JSONArray all=cards();JSONObject old=index>=0?all.optJSONObject(index):null;LinearLayout form=a.vertical();EditText set=HigControls.field(a,a.design),q=HigControls.field(a,a.design),answer=HigControls.field(a,a.design);set.setHint(a.tr("Study set","مجموعة دراسة"));q.setHint(a.tr("Question","السؤال"));answer.setHint(a.tr("Answer","الإجابة"));q.setMinLines(2);answer.setMinLines(3);if(old!=null){set.setText(old.optString("set"));q.setText(old.optString("q"));answer.setText(old.optString("a"));}form.addView(q);a.space(form,12);form.addView(answer);a.space(form,12);form.addView(set);a.dialog().setTitle(IconRegistry.label("Flashcard",a.tr("Flashcard","بطاقة مراجعة"))).setView(form).focusField().validate(()->required(q,a.tr("Enter a question","أدخل السؤال"))&&required(answer,a.tr("Enter an answer","أدخل الإجابة"))).setPositiveButton(IconRegistry.label("Save",a.tr("Save","حفظ")),(d,k)->{try{if(q.getText().toString().trim().isEmpty()||answer.getText().toString().trim().isEmpty())return;JSONObject card=old==null?new JSONObject().put("due",System.currentTimeMillis()).put("interval",0):old;card.put("q",q.getText().toString()).put("a",answer.getText().toString()).put("set",set.getText().toString());if(source!=null){card.put("source",source).put("page",page);
            if(a.book!=null&&a.book.id.equals(source)&&page>=0&&page<a.book.pages.size())card.put("pageId",a.book.pageId(page));
        }if(index<0)all.put(card);else all.put(index,card);save(all);if(a.book==null)open();else Toast.makeText(a,a.tr("Card saved","تم حفظ البطاقة"),Toast.LENGTH_SHORT).show();}catch(Exception e){a.error(e);}}).setNegativeButton(IconRegistry.label("X",a.tr("Cancel","إلغاء")),null).show();}
 void review(){JSONArray all=cards();for(int i=0;i<all.length();i++)if(all.optJSONObject(i).optLong("due")<=System.currentTimeMillis()){reviewCard(i);return;}a.dialog().setTitle(a.tr("You're caught up","أنهيت المراجعة")).setMessage(a.tr("No cards are due right now.","لا توجد بطاقات مستحقة الآن.")).setPositiveButton(IconRegistry.label("Check",a.tr("Done","تم")),null).show();}
 private boolean required(EditText field,String message){
    if(!field.getText().toString().trim().isEmpty())return true;
    field.setError(message);field.requestFocus();return false;
 }
 void reviewCard(int index){
    JSONArray all=cards();JSONObject card=all.optJSONObject(index);if(card==null)return;
    LinearLayout form=a.vertical();
    form.addView(a.heading(card.optString("q"),20));
    a.space(form,16);
    TextView answer=a.label(card.optString("a"),16);
    answer.setVisibility(View.GONE);form.addView(answer);
    HigControls.ActionRow ratings=new HigControls.ActionRow(a);
    ratings.setVisibility(View.GONE);form.addView(ratings);
    final android.app.Dialog[] dialog={null};
    TextView reveal=a.primaryButton(a.tr("Reveal answer","إظهار الإجابة"),()->{});
    reveal.setOnClickListener(v->{
        reveal.setVisibility(View.GONE);
        answer.setVisibility(View.VISIBLE);
        ratings.setVisibility(View.VISIBLE);
        answer.announceForAccessibility(answer.getText());
    });
    form.addView(reveal);
    ratings.setPadding(0,a.dp(16),0,0);
    ratings.addView(a.button(a.tr("Again","إعادة"),()->{dialog[0].dismiss();rate(index,false);}),new LinearLayout.LayoutParams(0,-2,1));
    ratings.addView(a.primaryButton(a.tr("I knew it","عرفت الإجابة"),()->{dialog[0].dismiss();rate(index,true);}),new LinearLayout.LayoutParams(0,-2,1));
    String group=card.optString("set");
    dialog[0]=a.dialog().setTitle(group.isEmpty()?a.tr("Review","مراجعة"):group).setView(form)
        .setNegativeButton(a.tr("Close","إغلاق"),null).show();
 }
 void rate(int index,boolean knew){try{JSONArray all=cards();JSONObject c=all.getJSONObject(index);int old=c.optInt("interval");c.put("due",ReviewSchedule.due(System.currentTimeMillis(),old,knew)).put("interval",ReviewSchedule.interval(old,knew));save(all);a.prefs.edit().putInt("reviews",a.prefs.getInt("reviews",0)+1).putInt("correct",a.prefs.getInt("correct",0)+(knew?1:0)).apply();open();}catch(Exception e){a.error(e);}}
 void preserveSources(String document,List<String> oldOrder)throws JSONException{
    JSONArray cards=cards();boolean changed=false;
    for(int i=0;i<cards.length();i++){
        JSONObject card=cards.optJSONObject(i);
        if(card==null||!card.optString("source").equals(document)||card.has("pageId"))continue;
        int page=card.optInt("page",-1);
        if(page>=0&&page<oldOrder.size()){card.put("pageId",oldOrder.get(page));changed=true;}
    }
    if(changed)save(cards);
 }
 void source(JSONObject c){String id=c.optString("source");if(id.isEmpty()){Toast.makeText(a,a.tr("No linked notebook","لا توجد ملاحظة مرتبطة"),Toast.LENGTH_SHORT).show();return;}a.loadDocument(id,n->{if(n.trashed){Toast.makeText(a,a.tr("Notebook is in Trash","الدفتر في المحذوفات"),Toast.LENGTH_SHORT).show();return;}int page=n.pageIndex(c.optString("pageId"));a.open(n);if(a.book==n)
            a.navigate(page>=0?page:Math.max(0,Math.min(n.pages.size()-1,c.optInt("page"))));});}
}
