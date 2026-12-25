package com.inkora.app;

import android.graphics.Path;
import android.graphics.RectF;
import android.text.StaticLayout;
import java.util.*;
import java.util.regex.*;

/** Word geometry and original string offsets from the same layout used to draw an editable block. */
final class EditableWords {
    final TextObject object;
    final PdfTextLayer.Page page;
    final ArrayList<Integer> starts=new ArrayList<>(),ends=new ArrayList<>();
    EditableWords(TextObject object){
        this.object=object;
        StaticLayout layout=object.layout(object.color);
        ArrayList<PdfTextLayer.Word> words=new ArrayList<>();
        Matcher matcher=Pattern.compile("\\S+").matcher(object.text);
        Path path=new Path();
        while(matcher.find()){
            int line=layout.getLineForOffset(matcher.start());
            layout.getSelectionPath(matcher.start(),matcher.end(),path);
            RectF r=new RectF();path.computeBounds(r,true);r.offset(object.x,object.y);
            if(r.isEmpty())continue;
            starts.add(matcher.start());ends.add(matcher.end());
            words.add(new PdfTextLayer.Word(matcher.group(),r,line));
        }
        page=new PdfTextLayer.Page(words,0);
    }
    String range(int first,int last){return object.text.substring(starts.get(first),ends.get(last));}
    TextObject cut(int first,int last){
        String text=object.text.substring(0,starts.get(first))+object.text.substring(ends.get(last));
        return new TextObject(text,object.x,object.y,object.width,object.size,object.color,
            object.bold,object.italic,object.underline,object.rtl,object.alignment);
    }
}
