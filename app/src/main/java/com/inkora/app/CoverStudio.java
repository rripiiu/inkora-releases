package com.inkora.app;

import android.graphics.*;
import android.os.*;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;

/** Static original cover assets with bounded asynchronous decoding. */
final class CoverStudio {
    static final int FIRST=7,COUNT=36,PAGE=-1,PHOTO=-2;
    final MainActivity a;final Handler main=new Handler(Looper.getMainLooper());
    final LruCache<Integer,Bitmap> cache=new LruCache<Integer,Bitmap>(6*1024*1024){protected int sizeOf(Integer k,Bitmap b){return b.getAllocationByteCount();}};
    final Map<Integer,ArrayList<WeakReference<View>>> pending=new HashMap<>();final ExecutorService worker=Executors.newSingleThreadExecutor();boolean closed;
    CoverStudio(MainActivity a){this.a=a;}
    Bitmap get(int style,View target){if(style<FIRST||(style>=FIRST+COUNT&&(style<100||style>=110))||closed)return null;int key=style*2+(target.getWidth()>(style>=100?150:a.dp(220))?1:0);Bitmap cached=cache.get(key);if(cached!=null)return cached;ArrayList<WeakReference<View>> wait=pending.get(key);if(wait!=null){for(WeakReference<View> w:wait)if(w.get()==target)return null;if(wait.size()<16)wait.add(new WeakReference<>(target));return null;}if(pending.size()>=12){target.postInvalidateDelayed(180);return null;}
        int res=style>=100?1:a.getResources().getIdentifier(String.format(Locale.US,"midnight_cover_%02d",style-FIRST+1),"drawable",a.getPackageName());if(res==0)return null;ArrayList<WeakReference<View>> refs=new ArrayList<>();refs.add(new WeakReference<>(target));pending.put(key,refs);
        worker.execute(()->{Bitmap b=null;try{BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=key%2==0?2:1;if(style>=100){
                o.inSampleSize=key%2==1&&UiPerformance.high(a)?2:1;
                try(java.io.InputStream in=a.getAssets().open("textures/"+(key%2==0?"mini":"weave")+(style-100)+".webp")){b=BitmapFactory.decodeStream(in,null,o);}
                catch(java.io.IOException e){android.util.Log.w("INKORA","Cover texture",e);}
            }else b=BitmapFactory.decodeResource(a.getResources(),res,o);}catch(RuntimeException|OutOfMemoryError ignored){}Bitmap image=b;main.post(()->{ArrayList<WeakReference<View>> viewers=pending.remove(key);if(closed){if(image!=null)image.recycle();return;}if(image!=null)cache.put(key,image);if(viewers!=null)for(WeakReference<View> ref:viewers){View v=ref.get();if(v!=null&&v.isAttachedToWindow())v.invalidate();}});});return null;
    }
    void trim(){cache.evictAll();}
    void close(){closed=true;worker.shutdownNow();cache.evictAll();pending.clear();}
    static int base(int style,int fallback){if(style<FIRST)return fallback;int[] palette={0xff182c49,0xff562e3b,0xff213d36,0xff34363e,0xffe6d9c3,0xff48617a,0xff17283e,0xff44252c,0xff193b34,0xff2a2940,0xff26354e,0xff352d39,0xff2a463d,0xff23314c,0xff513643,0xff21363d,0xff473d32,0xff224053,0xffc1c8c6,0xffb9c8dc,0xffd8c2a2,0xff6e8895,0xffd5cbb8,0xff27384a,0xffa3a79c,0xffc2b6a8,0xff4f6e7a,0xff374d57,0xffb5a38d,0xff6d7770,0xff5b4148,0xff273a50,0xff8e9aab,0xffd1c6b3,0xff38504a,0xff948c82};int i=style-FIRST;return i>=0&&i<palette.length?palette[i]:fallback;}
    static void gallery(MainActivity a,java.util.function.IntConsumer chosen){
        android.app.Dialog d=new android.app.Dialog(a);d.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout outer=a.vertical();a.pad(outer,16);outer.setBackground(Design.popup(a.design,a.dp(16)));LinearLayout top=a.horizontal();top.addView(a.heading(a.localized(R.string.minimal_notebook_covers_178),22),new LinearLayout.LayoutParams(0,a.dp(48),1));top.addView(a.icon("close",IconRegistry.label("X",a.localized(R.string.minimal_close_59)),()->d.dismiss()));outer.addView(top);
        ScrollView scroll=new ScrollView(a);LinearLayout content=a.vertical();scroll.addView(content);outer.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        String[] groups={a.localized(R.string.minimal_classic_179),"Midnight",a.localized(R.string.minimal_editorial_180),a.localized(R.string.minimal_textile_181)};int[] sizes={6,12,10,8};int at=0;
        for(int g=0;g<groups.length;g++){content.addView(a.heading(groups[g],17));int cols=a.expanded()?4:3;LinearLayout row=null;for(int j=0;j<sizes[g];j++){if(j%cols==0){row=a.horizontal();content.addView(row);}final int style=FIRST+at++;View swatch=new View(a){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);protected void onDraw(Canvas c){RectF r=new RectF(a.dp(4),a.dp(4),getWidth()-a.dp(4),getHeight()-a.dp(4));p.setColor(base(style,a.design.sidebar));c.drawRoundRect(r,a.dp(7),a.dp(7),p);Bitmap b=a.coverStudio.get(style,this);if(b!=null)c.drawBitmap(b,null,r,p);}};swatch.setContentDescription(groups[g]+" "+(j+1));swatch.setOnClickListener(v->{d.dismiss();chosen.accept(style);});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,a.dp(138),1);lp.setMargins(a.dp(4),a.dp(4),a.dp(4),a.dp(4));row.addView(swatch,lp);}if(row!=null&&sizes[g]%cols!=0)for(int j=sizes[g]%cols;j<cols;j++)row.addView(new View(a),new LinearLayout.LayoutParams(0,1,1));a.space(content,12);}
        content.addView(a.button(a.localized(R.string.minimal_solid_custom_color_182),()->{d.dismiss();chosen.accept(0);}));a.space(content,8);content.addView(a.button(a.localized(R.string.minimal_no_cover_first_page_183),()->{d.dismiss();chosen.accept(PAGE);}));
        d.setContentView(outer);d.show();d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);d.getWindow().setLayout(Math.min(a.dp(680),a.getResources().getDisplayMetrics().widthPixels-a.dp(24)),Math.min(a.dp(650),a.getResources().getDisplayMetrics().heightPixels-a.dp(64)));
    }
    static void options(MainActivity a,Notebook n){a.menu(IconRegistry.label("BookImage",a.localized(R.string.minimal_notebook_cover_184)),new String[]{a.localized(R.string.minimal_choose_cover_185),IconRegistry.label("Palette",a.localized(R.string.minimal_custom_color_4)),a.localized(R.string.minimal_custom_image_186),a.localized(R.string.minimal_show_hide_cover_title_187),a.localized(R.string.minimal_first_page_preview_188),a.localized(R.string.minimal_cover_studio_189)},i->{if(i==5)BoundCover.choose(a,n);else if(i==0)gallery(a,s->DocumentActions.mutate(a,n.id,b->{b.coverStyle=s;b.cover=base(s,b.cover);}));else if(i==1)LibraryColorPicker.show(a,a.localized(R.string.minimal_cover_color_190),n.cover,c->DocumentActions.mutate(a,n.id,b->{b.coverStyle=0;b.cover=c;}));else if(i==2){a.pendingCover=n.id;android.content.Intent in=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(android.content.Intent.CATEGORY_OPENABLE);a.startActivityForResult(in,37);}else if(i==3){String key="cover.title."+n.id;a.prefs.edit().putBoolean(key,!a.prefs.getBoolean(key,n.coverStyle>0&&n.coverStyle<13)).apply();a.fillLibrary();}else DocumentActions.mutate(a,n.id,b->b.coverStyle=PAGE);});}
}
