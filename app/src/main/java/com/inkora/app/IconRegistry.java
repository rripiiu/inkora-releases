package com.inkora.app;
import android.content.Context;
import android.graphics.drawable.Drawable;
import java.util.*;
/** Stable IDs supplied by the calling action, never inferred from translated words. */
final class IconRegistry {
    private static final Map<String,String> aliases=new HashMap<>();
    private static final Map<String,String> labels=new HashMap<>();
    private static final IdentityHashMap<String,String> semantics=new IdentityHashMap<>();
    private static final Map<String,Integer> resources=new HashMap<>();
    static {
        aliases.put("copy","Copy");
        aliases.put("paste","ClipboardPaste");
        aliases.put("rotate","RotateCw");
        aliases.put("eyedropper","Pipette");
        aliases.put("mic","Mic");
        aliases.put("infinite","Infinity");
        aliases.put("gesture","SmartGestures");
        aliases.put("math","SquareRadical");
        aliases.put("recognize","ScanText");
        aliases.put("ballpoint","PenBall");
        aliases.put("fountain","PenFountain");
        aliases.put("gel","PenGel");
        aliases.put("fine","PenFine");
        aliases.put("technical","PenTechnical");
        aliases.put("graphite","PenGraphite");
        aliases.put("mechanical","PenMechanical");
        aliases.put("brush","PenBrush");
        aliases.put("calligraphy","PenCalligraphy");
        aliases.put("reed","PenArabic");
        aliases.put("marker","PenMarker");
        aliases.put("felt","PenFelt");
        aliases.put("neon","PenNeon");
        aliases.put("dashed","PenDashed");
        aliases.put("dotted","PenDotted");
        aliases.put("watercolor","Droplets");
        aliases.put("charcoal","PenCharcoal");
        aliases.put("chalk","PenChalk");
        aliases.put("laser","PenLaser");
        aliases.put("shape","Shapes");
        aliases.put("study","GraduationCap");
        aliases.put("camera","Camera");
        aliases.put("clipboard","ClipboardPaste");
        aliases.put("image","ImagePlus");
        aliases.put("text","Type");
        aliases.put("lasso","Lasso");
        aliases.put("palette","Palette");
        aliases.put("tools","ToolCenter");
        aliases.put("grip","GripVertical");
        aliases.put("collapse","ChevronsDown");
        aliases.put("folderSolid","Folder");
        aliases.put("home","House");
        aliases.put("book","NotebookText");
        aliases.put("pdf","FileText");
        aliases.put("tabClose","X");
        aliases.put("play","Play");
        aliases.put("pause","Pause");
        aliases.put("stop","Square");
        aliases.put("reset","ListRestart");
        aliases.put("close","X");
        aliases.put("check","Check");
        aliases.put("folder","Folder");
        aliases.put("star","Star");
        aliases.put("clock","Timer");
        aliases.put("search","Search");
        aliases.put("plus","Plus");
        aliases.put("download","FileDown");
        aliases.put("width","Thickness");
        aliases.put("more","Ellipsis");
        aliases.put("back","ChevronLeft");
        aliases.put("next","ChevronRight");
        aliases.put("lock","Lock");
        aliases.put("unlock","LockOpen");
        aliases.put("pen","PenTool");
        aliases.put("pencil","PenGraphite");
        aliases.put("highlight","Highlighter");
        aliases.put("eraser","Eraser");
        aliases.put("undo","UndoArc");
        aliases.put("redo","RedoArc");
        aliases.put("split","SplitTwo");
        aliases.put("grid","LayoutGrid");
        aliases.put("list","LayoutList");
        aliases.put("share","Share2");
        aliases.put("tape","StudyTape");
        aliases.put("reference","SmartReference");
        aliases.put("elements","ElementsStudio");
        aliases.put("link","Link");
        aliases.put("trash","Trash2");
        aliases.put("settings","Settings");
        aliases.put("fit","FitPage");
        aliases.put("calculator","Calculator");
        aliases.put("paper","FileSliders");
        aliases.put("sun","Sun");
    }
    static synchronized String label(String id,String text){String key=id+"\u0000"+text;String token=labels.get(key);if(token==null){token=new String(text);labels.put(key,token);semantics.put(token,id);}return token;}
    static synchronized String semantic(String label){return semantics.get(label);}
    static String vector(String key){String mapped=aliases.get(key);return mapped==null?key:mapped;}
    static Drawable drawable(Context c,String key){if(key==null)return null;String id=vector(key);Integer resource=resources.get(id);if(resource==null){resource=c.getResources().getIdentifier("fluid_"+id.toLowerCase(Locale.ROOT),"drawable",c.getPackageName());resources.put(id,resource);}return resource==0?null:c.getDrawable(resource).mutate();}
    static boolean destructive(String id){return "Trash2".equals(id)||"TrashPermanent".equals(id)||"FileX".equals(id);}
}
