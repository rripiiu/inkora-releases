package com.inkora.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Optional semantic menu glyph; never guesses an action from a translation. */
final class MenuGlyph extends View {
    final Drawable vector;
    MenuGlyph(Context c,Design d,String name){
        super(c);vector=IconRegistry.drawable(c,IconRegistry.semantic(name));
        if(vector!=null)vector.setTint(d.text);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);if(vector==null)return;
        int size=Math.min(getWidth(),getHeight())*3/5;
        int x=(getWidth()-size)/2,y=(getHeight()-size)/2;
        vector.setBounds(x,y,x+size,y+size);vector.draw(canvas);
    }
}
