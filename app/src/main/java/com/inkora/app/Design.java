package com.inkora.app;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;

/** Original, device-independent semantic design system. */
final class Design {
    static final int MICRO=4, RELATED=8, COMPACT=12, CONTENT=16, CARD=20, SECTION=24, MAJOR=32, TOUCH=48;
    static final int RADIUS_SMALL=8,RADIUS_CONTROL=12,RADIUS_SURFACE=FluidLayout.DIALOG,ICON=FluidLayout.ICON,MOTION_SHORT=FluidLayout.PRESS,MOTION_NORMAL=FluidLayout.EXPAND; final int bg,surface,secondary,sidebar,workspace,text,muted,border,accent,accentSoft,accentText; final boolean dark;
    static final int TINY=2,THUMB=8,NAV=10,PANEL=12,POPUP=16,DIALOG=20;
    static final int DARK_BACKGROUND=0xff111214, DARK_CARD=0xff1b1d20,
        DARK_FLOATING=0xff25282d, DARK_DIALOG=0xff30343a;
    final boolean black;
    final int floating,popupEdge,controlTrack;
    final int background,panel,bar,search,searchText,hint,selected,button,onButton,
        dialog,input,elevated,subtle,divider,disabled,error,success,warning,scrim,buttonEdge,barIcon;
    Design(Context c,int mode,int chosen){
        black=mode==3;
        dark=black||mode==2||(mode==0&&(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
        int preset=c.getSharedPreferences("appearance",0).getInt("preset.bg",0);
        background=bg=black?Color.BLACK:preset!=0?preset:dark?DARK_BACKGROUND:0xfff7f7f5;
        // User theme presets tint the background. Neutral surfaces retain their readability.
        sidebar=bg;
        panel=surface=black?0xff101113:dark?DARK_CARD:Color.WHITE;
        workspace=bg;
        bar=bg;
        subtle=surface;
        elevated=surface;
        floating=dark?DARK_FLOATING:surface;
        dialog=dark?DARK_DIALOG:surface;
        input=black?0xff1b1c20:dark?0xff26272b:0xffefeeeb;
        search=input;
        secondary=input;
        controlTrack=dark?0xff7b828c:secondary;
        searchText=text=dark?0xfff4f4f5:0xff1b1c1e;
        hint=muted=black?0xffaeb1ba:dark?0xffb4b6be:0xff575b63;
        disabled=dark?0xff8e9099:0xff666870;
        border=divider=black?0xff2b2d32:dark?0xff34363b:0xffdcdeDF;
        popupEdge=dark?0xff494e56:border;
        error=dark?0xffff7777:0xffb62231;
        success=dark?0xff61dc96:0xff116639;
        warning=dark?0xffffc15b:0xff814900;
        scrim=0x66000000;
        button=chosen==0?(dark?0xff225da5:0xff215a9d):chosen|Color.BLACK;
        onButton=foreground(button);
        selected=accentSoft=blend(button,surface,.17f);
        accent=readable(button,dark?Color.WHITE:Color.BLACK,4.5,selected,secondary,input,surface,floating,dialog,subtle);
        accentText=foreground(accent);
        barIcon=readable(button,dark?Color.WHITE:Color.BLACK,3,bar);
        buttonEdge=contrast(button,surface)<3?accent:0;
    }
    int shape(Context c,int base){
        int k=c.getSharedPreferences("appearance",0).getInt("shape",1);
        return base+(k-1)*4;
    }
    static int foreground(int color){return contrast(color,Color.WHITE)>contrast(color,Color.BLACK)?Color.WHITE:Color.BLACK;}
    static int readable(int value,int toward,double ratio,int... surfaces){
        for(int surface:surfaces)for(int i=0;i<32&&contrast(value,surface)<ratio;i++)value=blend(toward,value,.1f);
        return value;
    }
    static double contrast(int a,int b){double x=Color.luminance(a),y=Color.luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
    static int blend(int a,int b,float x){return Color.rgb((int)(Color.red(a)*x+Color.red(b)*(1-x)),(int)(Color.green(a)*x+Color.green(b)*(1-x)),(int)(Color.blue(a)*x+Color.blue(b)*(1-x)));}
    static GradientDrawable rounded(int fill,int edge,float radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(radius);if(edge!=0)d.setStroke(1,edge);return d;}
    static GradientDrawable material(Design d,float radius){return rounded(d.surface,d.border,radius);}
    static GradientDrawable popup(Design d,float radius){return rounded(d.dialog,d.popupEdge,radius);}
    static GradientDrawable floating(Design d,float radius){return rounded(d.floating,d.border,radius);}
    static Drawable interactive(int fill,int edge,float radius,int accent){StateListDrawable states=new StateListDrawable();states.addState(new int[]{-android.R.attr.state_enabled},rounded(Color.alpha(fill)==0?Color.TRANSPARENT:blend(fill,0xff808080,.4f),edge,radius));states.addState(new int[]{android.R.attr.state_hovered},rounded((accent&0xffffff)|0x19000000,edge,radius));states.addState(new int[]{android.R.attr.state_focused},rounded(fill,accent,radius));states.addState(new int[]{},rounded(fill,edge,radius));return new RippleDrawable(android.content.res.ColorStateList.valueOf((accent&0xffffff)|0x33000000),states,rounded(Color.WHITE,0,radius));}
    /** Shared semantic mapping for menu actions in both interface languages. */
    static String actionIcon(String label){return IconRegistry.semantic(label);}
    static final class Icon extends View {
        int nib=-1;String kind; int tint,inkColor=0; boolean selected,gripMark; float glyphScale=1f; String loadedKind; Drawable vector; int vectorTint; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Icon(Context c,String k,int t){super(c);kind=k;tint=t;setFocusable(true);}
        void path(Canvas c,float... a){Path q=new Path();q.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=2)q.lineTo(a[i],a[i+1]);c.drawPath(q,p);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);if(nib>=0){
            c.save();c.scale(getWidth()/48f,getHeight()/48f);
            Nib.draw(c,p,nib,inkColor,((MainActivity)getContext()).design.accent,isSelected(),getLayoutDirection()==View.LAYOUT_DIRECTION_RTL);
            c.restore();return;}c.save();float s=Math.min(getWidth(),getHeight())/48f*glyphScale;c.translate(getWidth()/2f-12*s,getHeight()/2f-12*s);c.scale(s,s);p.setColor(tint);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.65f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            if(!kind.equals("folderSolid")){if(!kind.equals(loadedKind)){loadedKind=kind;vector=IconRegistry.drawable(getContext(),kind);vectorTint=0;}if(vector!=null){int color=isEnabled()?tint:(tint&0xffffff)|0x80000000;if(vectorTint!=color){vector.setTint(color);vectorTint=color;}vector.setBounds(0,0,24,24);c.save();if((kind.equals("undo")||kind.equals("redo")||kind.equals("UndoArc")||kind.equals("RedoArc"))&&getLayoutDirection()==View.LAYOUT_DIRECTION_RTL){c.translate(24,0);c.scale(-1,1);}vector.draw(c);c.restore();}}else switch(kind){
            case "copy":c.drawRoundRect(3,3,15,16,2,2,p);c.drawRoundRect(9,9,21,22,2,2,p);break;
            case "paste":c.drawRoundRect(5,5,20,22,2,2,p);c.drawRoundRect(9,2,16,7,1,1,p);path(c,9,13,16,13);path(c,9,17,16,17);break;
            case "rotate":c.drawArc(4,4,20,20,-95,285,false,p);path(c,12,2,17,4,14,9);break;
            case "eyedropper":path(c,4,20,7,14,17,4,21,8,11,18,4,20);path(c,12,7,18,13);break;
            case "mic":c.drawRoundRect(9,2,15,15,3,3,p);c.drawArc(5,5,19,19,0,180,false,p);path(c,12,19,12,22);path(c,8,22,16,22);break;
            case "infinite":{Path q=new Path();q.moveTo(12,12);q.cubicTo(8,5,3,5,3,12);q.cubicTo(3,19,9,19,12,12);q.cubicTo(15,5,21,5,21,12);q.cubicTo(21,19,15,19,12,12);c.drawPath(q,p);break;}
            case "gesture":path(c,3,17,8,5,12,17,16,5,21,12);break;
            case "math":path(c,3,5,21,5,12,12,21,19,3,19);break;
            case "recognize":path(c,3,8,3,3,8,3);path(c,16,3,21,3,21,8);path(c,21,16,21,21,16,21);path(c,8,21,3,21,3,16);path(c,7,16,12,7,17,16);path(c,9,12,15,12);break;
            case "ballpoint":path(c,9,3,15,3,15,15,12,21,9,15,9,3);c.drawCircle(12,21,1,p);c.drawLine(9,7,15,7,p);break;
            case "fountain":path(c,12,2,19,12,15,21,9,21,5,12,12,2);c.drawLine(12,3,12,14,p);c.drawCircle(12,14,1.6f,p);break;
            case "gel":c.drawRoundRect(8,2,16,15,3,3,p);path(c,8,15,12,21,16,15);c.drawLine(11,7,13,7,p);c.drawCircle(12,21,1,p);break;
            case "fine":path(c,8,3,16,3,16,14,13,17,13,22,11,22,11,17,8,14,8,3);break;
            case "technical":path(c,8,2,16,2,16,12,14,15,14,20,10,20,10,15,8,12,8,2);c.drawLine(12,20,12,23,p);c.drawLine(8,6,16,6,p);break;
            case "graphite":path(c,8,2,16,2,16,15,12,23,8,15,8,2);path(c,8,15,12,17,16,15);c.drawLine(12,3,12,14,p);break;
            case "mechanical":path(c,9,2,15,2,15,14,12,19,9,14,9,2);c.drawLine(12,19,12,23,p);path(c,15,4,19,4,19,12);c.drawLine(9,11,15,11,p);break;
            case "brush":path(c,9,2,15,2,15,12,9,12,9,2);{Path q=new Path();q.moveTo(9,12);q.cubicTo(4,19,10,22,12,23);q.cubicTo(19,18,19,15,15,12);q.close();c.drawPath(q,p);}break;
            case "calligraphy":path(c,8,2,16,2,16,13,19,19,6,22,8,13,8,2);c.drawLine(8,13,16,13,p);break;
            case "reed":path(c,9,2,15,2,15,13,18,19,7,23,9,13,9,2);path(c,9,7,15,7);path(c,9,13,15,13);break;
            case "marker":c.drawRoundRect(6,2,18,15,3,3,p);path(c,7,15,7,21,17,21,17,15);c.drawLine(6,7,18,7,p);break;
            case "felt":c.drawRoundRect(7,2,17,16,4,4,p);path(c,9,16,12,22,15,16);c.drawLine(7,9,17,9,p);break;
            case "neon":path(c,9,2,15,2,15,15,12,22,9,15,9,2);c.drawLine(3,9,6,9,p);c.drawLine(18,9,21,9,p);c.drawLine(12,1,12,5,p);break;
            case "dashed":p.setPathEffect(new DashPathEffect(new float[]{4,3},0));c.drawLine(3,12,21,12,p);p.setPathEffect(null);break;
            case "dotted":p.setStyle(Paint.Style.FILL);for(int x=4;x<=20;x+=8)c.drawCircle(x,12,2,p);break;
            case "watercolor":{Path q=new Path();q.moveTo(12,2);q.cubicTo(4,10,3,15,7,19);q.cubicTo(11,24,20,20,20,14);q.cubicTo(20,10,15,6,12,2);c.drawPath(q,p);break;}
            case "charcoal":path(c,5,4,13,2,21,17,13,21,5,4);path(c,7,8,15,5);break;
            case "chalk":c.drawRoundRect(7,3,17,21,2,2,p);path(c,7,8,17,8);break;
            case "laser":c.drawRoundRect(6,4,18,20,3,3,p);c.drawLine(10,6,14,6,p);p.setStyle(Paint.Style.FILL);c.drawCircle(12,2,1.5f,p);break;
            case "shape":c.drawCircle(7,8,4,p);path(c,13,3,22,3,22,12,13,12,13,3);path(c,4,21,9,13,14,21,4,21);break;
            case "study":path(c,2,8,12,3,22,8,12,13,2,8);path(c,6,10,6,17,12,21,18,17,18,10);break;
            case "camera":c.drawRoundRect(2,6,22,21,3,3,p);path(c,7,6,9,3,15,3,17,6);c.drawCircle(12,13.5f,4,p);break;
            case "clipboard":c.drawRoundRect(4,5,20,22,2,2,p);c.drawRoundRect(8,2,16,8,2,2,p);break;
            case "image":c.drawRoundRect(2,3,20,20,2,2,p);c.drawCircle(7,8,1.5f,p);path(c,3,17,9,11,13,15,16,12,20,16);path(c,20,16,20,23);path(c,16.5f,19.5f,23.5f,19.5f);break;
            case "text":c.drawRoundRect(3,3,21,21,4,4,p);path(c,7,8,17,8);path(c,12,8,12,17);path(c,9,17,15,17);break;
            case "lasso":p.setPathEffect(new DashPathEffect(new float[]{2,2},0));c.drawOval(3,4,21,19,p);p.setPathEffect(null);path(c,15,18,20,22);break;
            case "palette":c.drawCircle(12,12,9,p);p.setStyle(Paint.Style.FILL);for(int i=0;i<4;i++){double a=i*Math.PI/2;c.drawCircle(12+(float)Math.cos(a)*5,12+(float)Math.sin(a)*5,1.5f,p);}break;
            case "tools":path(c,5,19,5,9,9,5,13,9,13,19);path(c,16,19,16,7,20,3,20,19);path(c,3,22,22,22);break;
            case "grip":p.setStyle(Paint.Style.FILL);for(int x=9;x<=15;x+=6)for(int y=6;y<=18;y+=6)c.drawCircle(x,y,1.4f,p);break;
            case "collapse":path(c,5,9,12,16,19,9);break;
            case "folderSolid":{Path f=new Path();f.moveTo(2,8);f.lineTo(2,5);f.quadTo(2,3,4,3);f.lineTo(10,3);f.lineTo(13,7);f.lineTo(20,7);f.quadTo(22,7,22,9);f.lineTo(22,19);f.quadTo(22,21,20,21);f.lineTo(4,21);f.quadTo(2,21,2,19);f.close();p.setStyle(Paint.Style.FILL);c.drawPath(f,p);p.setColor(blend(Color.WHITE,tint,.21f));c.drawRoundRect(3,7,21,10,1,1,p);break;}
            case "home":path(c,3,11,12,3,21,11,21,21,15,21,15,15,9,15,9,21,3,21,3,11);break;
            case "book":c.drawRoundRect(4,3,21,21,3,3,p);c.drawLine(8,3,8,21,p);c.drawLine(11,8,17,8,p);break;
            case "pdf":path(c,5,3,15,3,20,8,20,21,5,21,5,3);path(c,15,3,15,8,20,8);c.drawLine(8,13,17,13,p);c.drawLine(8,17,15,17,p);break;
            case "tabClose":path(c,8,8,16,16);path(c,16,8,8,16);break;
            case "play":path(c,7,4,20,12,7,20,7,4);break;
            case "pause":c.drawLine(8,5,8,19,p);c.drawLine(16,5,16,19,p);break;
            case "stop":c.drawRect(6,6,18,18,p);break;
            case "reset":c.drawArc(4,4,20,20,-70,310,false,p);path(c,12,2,16,5,12,9);break;
            case "close":path(c,5,5,19,19);path(c,19,5,5,19);break;
            case "check":path(c,4,12,10,18,21,6);break;
            case "folder":path(c,3,7,3,5,10,5,12,8,21,8,21,20,3,20,3,7);break;
            case "star":{Path q=new Path();for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;float r=i%2==0?10:4.5f;float x=12+(float)Math.cos(a)*r,y=12+(float)Math.sin(a)*r;if(i==0)q.moveTo(x,y);else q.lineTo(x,y);}q.close();c.drawPath(q,p);break;}
            case "clock":c.drawCircle(12,12,9,p);path(c,12,7,12,12,16,14);break;
            case "search":c.drawCircle(10,10,6.5f,p);path(c,15,15,21,21);break;
            case "plus":path(c,4,12,20,12);path(c,12,4,12,20);break;
            case "download":path(c,12,3,12,15);path(c,7,10,12,15,17,10);path(c,4,15,4,21,20,21,20,15);break;
            case "width":p.setStrokeWidth(1);c.drawLine(4,5,20,5,p);p.setStrokeWidth(2.5f);c.drawLine(4,12,20,12,p);p.setStrokeWidth(4);c.drawLine(4,19,20,19,p);break;
            case "more":p.setStyle(Paint.Style.FILL);for(int i=6;i<=18;i+=6)c.drawCircle(i,12,1.6f,p);break;
            case "back":path(c,14,5,7,12,14,19);break;
            case "next":path(c,9,5,16,12,9,19);break;
            case "lock":case "unlock":c.drawRoundRect(5,10,19,21,3,3,p);c.drawArc(8,3,16,14,180,180,false,p);if(kind.equals("lock")||selected)c.drawLine(16,8,16,10,p);else c.drawLine(16,7,19,5,p);c.drawLine(12,14,12,17,p);break;
            case "pen":case "pencil":path(c,4,20,6,14,16,4,20,8,10,18,4,20);path(c,13,7,17,11);break;
            case "highlight":path(c,5,3,19,3,19,13,16,15,16,19,8,22,8,15,5,13,5,3);path(c,8,15,16,15);c.drawLine(5,8,19,8,p);break;
            case "eraser":path(c,3,14,12,4,21,13,13,21,9,21,3,14);path(c,8,9,16,17);break;
            case "undo":case "redo":if(kind.equals("redo")!=(getLayoutDirection()==View.LAYOUT_DIRECTION_RTL)){c.translate(24,0);c.scale(-1,1);}path(c,9,4,3,10,9,16);{Path q=new Path();q.moveTo(3,10);q.cubicTo(11,10,19,7,21,18);c.drawPath(q,p);}break;
            case "split":c.drawRoundRect(3,4,21,20,2,2,p);c.drawLine(12,4,12,20,p);break;
            case "grid":for(int x=3;x<=13;x+=10)for(int y=3;y<=13;y+=10)c.drawRoundRect(x,y,x+8,y+8,1,1,p);break;
            case "list":for(int y=5;y<=19;y+=7){c.drawCircle(4,y,1,p);c.drawLine(8,y,21,y,p);}break;
            case "share":c.drawRoundRect(4,9,20,22,2,2,p);path(c,12,15,12,2);path(c,8,6,12,2,16,6);break;
            case "tape":c.drawRoundRect(3,7,21,17,2,2,p);path(c,6,16,12,8,16,8,10,16);break;
            case "reference":path(c,3,9,3,3,9,3);path(c,15,3,21,3,21,9);path(c,21,15,21,21,15,21);path(c,9,21,3,21,3,15);path(c,8,12,16,12,13,9);break;
            case "elements":c.drawRoundRect(3,3,10,10,1,1,p);c.drawCircle(17,6,3.5f,p);path(c,3,21,7,13,11,21,3,21);c.drawRoundRect(14,14,21,21,1,1,p);break;
            case "link":c.drawRoundRect(3,8,13,16,4,4,p);c.drawRoundRect(11,8,21,16,4,4,p);break;
            case "trash":path(c,3,6,21,6);path(c,6,6,7,21,17,21,18,6);path(c,9,3,15,3);path(c,10,10,10,17);path(c,14,10,14,17);break;
            case "settings":c.drawCircle(12,12,4,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;c.drawLine(12+(float)Math.cos(a)*7,12+(float)Math.sin(a)*7,12+(float)Math.cos(a)*10,12+(float)Math.sin(a)*10,p);}break;
            case "fit":path(c,3,9,3,3,9,3);path(c,15,3,21,3,21,9);path(c,21,15,21,21,15,21);path(c,9,21,3,21,3,15);break;
            case "calculator":c.drawRoundRect(5,2,19,22,2,2,p);c.drawRect(8,5,16,9,p);for(int x=8;x<=16;x+=4)for(int y=13;y<=19;y+=3)c.drawCircle(x,y,.7f,p);break;
            case "paper":c.drawRoundRect(5,3,19,21,2,2,p);for(int y=8;y<=16;y+=4)c.drawLine(8,y,16,y,p);break;
            case "sun":c.drawCircle(12,12,5,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;c.drawLine(12+(float)Math.cos(a)*8,12+(float)Math.sin(a)*8,12+(float)Math.cos(a)*10,12+(float)Math.sin(a)*10,p);}break;
            default:break;
            }if(inkColor!=0){p.setStyle(Paint.Style.FILL);p.setColor(inkColor|0xff000000);c.drawCircle(21,22,3,p);p.setColor(tint);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.7f);c.drawCircle(21,22,3,p);}if(gripMark){p.setStyle(Paint.Style.FILL);p.setColor(0xff8b929d);for(int x=8;x<=16;x+=4)c.drawCircle(x,-5,1,p);}c.restore();}
    }
}
