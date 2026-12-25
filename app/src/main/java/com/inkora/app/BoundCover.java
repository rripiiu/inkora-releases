package com.inkora.app;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
/** Style 100..199 packs a texture and embossing plate, with the existing RGB field as dye. */
final class BoundCover {
 static final int[] dyes={0xff33485e,0xff88481f,0xff596c47,0xff662c40,0xff42444b,0xffcaba9a,0xff315657,0xff3c354b};
 static final int[] examples={0,11,42,43,94,35,66,77,88,29,4,13,41,33,95,54,78,85,26,62,56,17,30,90};
 static int tex(int style){return style<100?0:(style-100)/10%10;}
 static int plate(int style){return style<100?0:style%10;}
 static void render(MainActivity a,View target,Canvas c,RectF rect,Notebook n,Paint paint){
    int style=n.coverStyle;
    Bitmap relief=a.coverStudio.get(100+tex(style),target);
    c.save();
    c.translate(rect.left,rect.top);c.scale(rect.width()/512,rect.height()/720);
    if(a.arabic){c.translate(512,0);c.scale(-1,1);}
    if(relief!=null){
        paint.setColor(Color.WHITE);
        paint.setColorFilter(new PorterDuffColorFilter(n.cover,PorterDuff.Mode.OVERLAY));
        c.drawBitmap(relief,null,new RectF(0,0,512,720),paint);paint.setColorFilter(null);
    }
    int p=plate(style);
    if(style<100)p=Math.floorMod(n.cover,9);
    if(p!=9){
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);
        Path path=plates[p];
        c.translate(1,3);paint.setColor(0x46ffffff);c.drawPath(path,paint);
        c.translate(-1,-3);paint.setColor(0x91000000);c.drawPath(path,paint);
        paint.setStyle(Paint.Style.FILL);
    }
    c.restore();
 }
 static final Path[] plates=new Path[9];
 static{
    for(int i=0;i<9;i++)plates[i]=new Path();
    Path p=plates[0];p.moveTo(82,445);p.lineTo(456,445);
    for(int i=-3;i<=3;i++){p.moveTo(270+i*53,438);p.lineTo(270+i*53,462);}
    p.moveTo(82,440);for(int i=-188;i<=186;i+=2)p.lineTo(270+i,(float)(440-155*Math.exp(-i*i/4800.)));
    p=plates[1];p.moveTo(202,410);p.cubicTo(290,410,170,211,260,334);p.lineTo(321,418);p.cubicTo(309,295,371,286,340,319);
    p.moveTo(189,384);p.cubicTo(223,301,352,412,350,353);
    p=plates[2];p.addRect(59,0,509,573,Path.Direction.CW);p.moveTo(55,714);p.lineTo(55,410);p.quadTo(55,150,315,150);
    for(int i=0;i<4;i++){p.moveTo(316+20*i,0);p.lineTo(316+20*i,450);}
    p.moveTo(316,720);p.lineTo(316,450);p.lineTo(512,450);p.moveTo(346,721);p.quadTo(350,507,519,508);
    p=plates[3];p.moveTo(160,602);p.quadTo(200,359,361,150);
    for(int i=0;i<6;i++){int x=193+i*24,y=490-i*52,s=i%2==0?1:-1;p.moveTo(x,y);p.rCubicTo(9,-65,s*78,-80,s*90,-115);p.rCubicTo(0,62,-s*30,85,-s*90,115);}
    for(int i=0;i<12;i++){
        plates[4].moveTo(38,218+i*18);plates[4].lineTo(520,420+i*18);
        plates[5].moveTo(32,534+i*10);plates[5].cubicTo(243,656+i*10,334,370+i*10,518,487+i*10);
        plates[6].addCircle(269,360,15+i*14,Path.Direction.CW);
        plates[7].moveTo(266,330);plates[7].lineTo(266+(float)Math.cos(i*Math.PI/6)*163,330+(float)Math.sin(i*Math.PI/6)*163);
    }
    plates[8].addRoundRect(new RectF(53,26,486,694),12,12,Path.Direction.CW);plates[8].addRect(130,150,410,255,Path.Direction.CW);
 }
 static void choose(MainActivity a,Notebook n){
    Notebook sample=new Notebook(n.id,n.title);sample.cover=n.cover;sample.coverStyle=Math.max(100,n.coverStyle);
    LinearLayout body=a.vertical();MainActivity.Cover view=a.new Cover(sample);
    body.addView(view,new LinearLayout.LayoutParams(-1,a.dp(180)));
    HorizontalScrollView strip=new HorizontalScrollView(a);LinearLayout line=a.horizontal();strip.addView(line);
    for(int i=0;i<examples.length;i++){
        Notebook item=new Notebook("", "");item.coverStyle=100+examples[i];item.cover=dyes[i%8];
        View sw=a.new Cover(item);sw.setContentDescription(a.tr("Cover ","غلاف ")+(i+1));
        sw.setOnClickListener(v->{sample.cover=item.cover;sample.coverStyle=item.coverStyle;view.invalidate();});
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(a.dp(74),a.dp(104));lp.setMarginEnd(a.dp(12));line.addView(sw,lp);
    }
    a.space(body,12);body.addView(strip);
    String[] textures=a.tr("Linen|Leather|Matte paper|Kraft|Fabric|Geometric|Embossed|Hardcover|Softcover|Monochrome","كتان|جلد|ورق مطفي|ورق كرافت|نسيج|هندسي|بارز|مقوّى|مرن|أحادي").split("[|]");
    String[] styles=a.tr("Curve|Monogram|Arches|Leaves|Lines|Waves|Circles|Rays|Frame|Plain","منحنى|حروف|أقواس|أوراق|خطوط|أمواج|دوائر|أشعة|إطار|سادة").split("[|]");
    String dye=a.tr("Color","اللون"),material=a.tr("Material","الخامة"),pattern=a.tr("Pattern","النقش");
    body.addView(a.button(dye,()->LibraryColorPicker.show(a,dye,sample.cover,c->{sample.cover=c;view.invalidate();})));
    body.addView(a.button(material,()->a.menu(material,textures,i->{sample.coverStyle=100+i*10+plate(sample.coverStyle);view.invalidate();})));
    body.addView(a.button(pattern,()->a.menu(pattern,styles,i->{sample.coverStyle=100+tex(sample.coverStyle)*10+i;view.invalidate();})));
    a.dialog().setTitle(a.tr("Cover studio","تصميم الغلاف")).setView(body).setNegativeButton(a.tr("Cancel","إلغاء"),null)
        .setPositiveButton(a.tr("Apply","تطبيق"),(d,w)->DocumentActions.mutate(a,n.id,b->{b.coverStyle=sample.coverStyle;b.cover=sample.cover;})).show();
 }
}
