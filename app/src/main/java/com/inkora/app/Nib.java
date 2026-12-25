package com.inkora.app;
import android.graphics.*;
/** Vector tips in a local 48-unit square, always inside the control. */
final class Nib {
 static void draw(Canvas c,Paint p,int type,int ink,int accent,boolean selected,boolean mirror){
    c.save();
    if(mirror){c.translate(48,0);c.scale(-1,1);}
    c.translate(selected?5:0,0);
    int dye=ink==0?0xff354f92:ink|0xff000000;
    int h=type==2||type==12?9:type==1||type==7?5:7;
    p.setStyle(Paint.Style.FILL);
    p.setShader(new LinearGradient(0,24-h,0,24+h,new int[]{Design.blend(Color.BLACK,dye,.4f),Design.blend(Color.WHITE,dye,.48f),dye,Design.blend(Color.BLACK,dye,.55f)},null,Shader.TileMode.CLAMP));
    c.drawRoundRect(1,24-h,24,24+h,2,2,p);p.setShader(null);
    p.setColor(0xffbcbec5);c.drawRect(19,24-h,22,24+h,p);
    Path tip=new Path();tip.moveTo(22,24-h+1);
    if(type==4||type==10||type==11){
        p.setColor(0xffe6c180);tip.lineTo(31,18);tip.lineTo(41,type==11?21:24);tip.lineTo(31,30);
    }else if(type==5||type==18){
        p.setColor(dye);tip.cubicTo(33,14,34,24,41,21);tip.quadTo(36,33,22,29);
    }else if(type==2||type==12||type>=19){
        p.setColor(dye);tip.lineTo(type==2?39:34,18);tip.lineTo(33,30);
    }else{
        p.setColor(type==8?0xffdcaf77:0xffbabfc4);tip.lineTo(type==9?30:36,23);tip.lineTo(type==9?30:36,25);
    }
    tip.lineTo(22,24+h-1);tip.close();c.drawPath(tip,p);
    p.setColor(0xff27262b);p.setStrokeWidth(type==4?1:2);
    if(type==4){c.drawCircle(30,24,1.6f,p);c.drawLine(30,24,41,24,p);}
    else if(type!=2&&type!=12&&type<19&&type!=5&&type!=18)c.drawLine(33,24,40,24,p);
    p.setColor(0x99ffffff);c.drawRect(4,19+type%3,6+type%5,21+type%3,p);
    if(selected){p.setColor(accent);c.drawRoundRect(-4,7,-1,41,1,1,p);}
    c.restore();
 }
}
