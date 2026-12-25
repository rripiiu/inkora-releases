package com.inkora.app;


import android.view.*;
import com.inkora.ink.EditorPalmPolicy;
import com.inkora.ink.InputPolicy;
import com.inkora.ink.PenSequence;

/** Activity-level routing: preserve real pen samples and isolate accidental secondary contacts. */
final class EditorPalmGuard {
    final MainActivity a;long lastPen=-100000;boolean popupBlocked;
    private static final int PALM_TOOL=5;
    MotionEvent edgeDown; DocumentPane edgePane; boolean edgeConsumed, edgePresentation;
    interface Dispatch {boolean send(MotionEvent event);}
    EditorPalmGuard(MainActivity a){this.a=a;}
    boolean pen(int type){return InputPolicy.canInk(type);}
    int penBits(MotionEvent e){int bits=0;for(int i=0;i<e.getPointerCount();i++)if(pen(e.getToolType(i)))bits|=1<<e.getPointerId(i);return bits;}
    int palmBits(MotionEvent e){int bits=0;for(int i=0;i<e.getPointerCount();i++)if(e.getToolType(i)==PALM_TOOL)bits|=1<<e.getPointerId(i);return bits;}
    boolean overlay(float x,float y){if(a.workspace==null||a.surface==null)return false;
        // Only the actual pane canvas is unprotected; a direct child overlay takes priority.
        for(int i=a.surface.getChildCount()-1;i>=0;i--){
            View v=a.surface.getChildAt(i);
            if(v==a.root)continue;
            if(v instanceof EditorTitleLayer){
                if(((EditorTitleLayer)v).containsOnScreen(x,y))return true;
            }else if(ImmersiveEditor.contains(v,x,y))return true;
        }
        if(ImmersiveEditor.contains(a.workspace.left.ink,x,y))return false;
        if(a.workspace.right!=null&&ImmersiveEditor.contains(a.workspace.right.ink,x,y))return false;
        return true;
    }
    boolean reject(MotionEvent e,int index,boolean over){return e.getToolType(index)==PALM_TOOL||(!pen(e.getToolType(index))&&e.getToolType(index)==MotionEvent.TOOL_TYPE_FINGER&&EditorPalmPolicy.rejectFinger(over,penBits(e)!=0,e.getEventTime()-lastPen,e.getSize(index),a.prefs.getInt("immersive.palm",2)));}
    void hover(MotionEvent e){if(penBits(e)!=0)lastPen=e.getEventTime();}
    /** Public MotionEvent API, preserving pen coordinates, pressure, tilt, tool and historical samples. */
    MotionEvent filtered(MotionEvent e,int bits){return filtered(e,bits,-1,e.getDownTime());}
    MotionEvent filtered(MotionEvent e,int bits,int forcedAction,long downTime){
        int n=Integer.bitCount(bits),k=0;MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[n];MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[n];int[] indexes=new int[n];
        int action=e.getActionMasked(),actionId=e.getPointerId(e.getActionIndex()),newIndex=-1;
        for(int i=0;i<e.getPointerCount();i++)if((bits&(1<<e.getPointerId(i)))!=0){props[k]=new MotionEvent.PointerProperties();e.getPointerProperties(i,props[k]);coords[k]=new MotionEvent.PointerCoords();indexes[k]=i;if(props[k].id==actionId)newIndex=k;k++;}
        if(action==MotionEvent.ACTION_POINTER_DOWN||action==MotionEvent.ACTION_POINTER_UP){if(newIndex<0)action=MotionEvent.ACTION_MOVE;else if(n==1)action=action==MotionEvent.ACTION_POINTER_DOWN?MotionEvent.ACTION_DOWN:MotionEvent.ACTION_UP;else action|=newIndex<<MotionEvent.ACTION_POINTER_INDEX_SHIFT;}
        if(forcedAction>=0)action=forcedAction;
        int history=action==MotionEvent.ACTION_MOVE?e.getHistorySize():0;float dx=e.getRawX()-e.getX(),dy=e.getRawY()-e.getY();
        for(int i=0;i<n;i++){if(history>0)e.getHistoricalPointerCoords(indexes[i],0,coords[i]);else e.getPointerCoords(indexes[i],coords[i]);coords[i].x+=dx;coords[i].y+=dy;}
        MotionEvent copy=MotionEvent.obtain(downTime,history>0?e.getHistoricalEventTime(0):e.getEventTime(),action,n,props,coords,e.getMetaState(),e.getButtonState(),e.getXPrecision(),e.getYPrecision(),e.getDeviceId(),e.getEdgeFlags(),e.getSource(),e.getFlags());
        for(int h=1;h<history;h++){for(int i=0;i<n;i++){e.getHistoricalPointerCoords(indexes[i],h,coords[i]);coords[i].x+=dx;coords[i].y+=dy;}copy.addBatch(e.getHistoricalEventTime(h),coords,e.getMetaState());}
        if(history>0){for(int i=0;i<n;i++){e.getPointerCoords(indexes[i],coords[i]);coords[i].x+=dx;coords[i].y+=dy;}copy.addBatch(e.getEventTime(),coords,e.getMetaState());}
        copy.offsetLocation(-dx,-dy);return copy;
    }
    private final PenSequence penContact=new PenSequence();
    private boolean navigationDispatched;
    private long penDownTime;
    private float penX,penY;

    boolean route(MotionEvent event,Dispatch dispatch){
        if(a.workspace==null||a.inSettings||a.studyVisible){reset();return dispatch.send(event);}
        int action=event.getActionMasked(),index=event.getActionIndex(),changed=event.getPointerId(index);
        if(action!=MotionEvent.ACTION_DOWN&&action!=MotionEvent.ACTION_POINTER_DOWN&&
                action!=MotionEvent.ACTION_MOVE&&action!=MotionEvent.ACTION_POINTER_UP&&
                action!=MotionEvent.ACTION_UP&&action!=MotionEvent.ACTION_CANCEL)
            return penContact.owner()>=0||dispatch.send(event);
        int pens=penBits(event),palms=palmBits(event),contacts=0;
        for(int i=0;i<event.getPointerCount();i++)contacts|=1<<event.getPointerId(i);
        if(pens!=0)lastPen=event.getEventTime();
        if(action==MotionEvent.ACTION_DOWN){
            reset();
            DocumentPane pane=canvasAt(event.getRawX(),event.getRawY());
            if(pane!=null)pane.ink.stopPageMotion();
        }
        int owner=penContact.owner();
        PenSequence.Route route=penContact.route(penAction(action),changed,pens,contacts,palms);
        switch(route){
            case START:
                clearEdge();
                cancelNavigation(event,dispatch);
                penDownTime=event.getEventTime();
                penX=event.getX(index);penY=event.getY(index);
                if(canvasAt(event.getRawX()-event.getX()+penX,event.getRawY()-event.getY()+penY)!=null
                        &&a.immersive!=null)a.immersive.writing();
                return forwardPen(event,changed,MotionEvent.ACTION_DOWN,dispatch);
            case MOVE:
                int penIndex=event.findPointerIndex(owner);
                if(penIndex<0)return true;
                float x=event.getX(penIndex),y=event.getY(penIndex);
                boolean moved=x!=penX||y!=penY;
                for(int h=0;!moved&&h<event.getHistorySize();h++)
                    moved=event.getHistoricalX(penIndex,h)!=penX||event.getHistoricalY(penIndex,h)!=penY;
                penX=x;penY=y;
                if(event.getPointerCount()>1&&!moved)return true;
                return forwardPen(event,owner,MotionEvent.ACTION_MOVE,dispatch);
            case END:
                return forwardPen(event,owner,MotionEvent.ACTION_UP,dispatch);
            case CANCEL:
                if(action==MotionEvent.ACTION_CANCEL){
                    dispatch.send(event);
                    reset();
                }else{
                    MotionEvent cancel=MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    try{dispatch.send(cancel);}finally{cancel.recycle();}
                    clearEdge();
                    navigationDispatched=false;
                }
                return true;
            case DROP:
                // A secondary contact down/up is not a pen move.
                return true;
            default:
                break;
        }
        if(action==MotionEvent.ACTION_CANCEL){
            cancelNavigation(event,dispatch);
            reset();
            return true;
        }
        int rejected=penContact.rejected();
        int accepted=contacts&~rejected;
        if((rejected&(1<<changed))!=0&&(action==MotionEvent.ACTION_POINTER_UP||action==MotionEvent.ACTION_UP))
            penContact.lifted(changed);
        if(accepted==0){
            clearEdge();cancelNavigation(event,dispatch);return true;
        }
        if(rejected!=0){
            if(action!=MotionEvent.ACTION_MOVE&&(accepted&(1<<changed))==0)return true;
            MotionEvent copy=filtered(event,accepted);
            try{return routeNavigation(copy,dispatch);}
            finally{copy.recycle();}
        }
        return routeNavigation(event,dispatch);
    }

    private static PenSequence.Action penAction(int action){
        switch(action){
            case MotionEvent.ACTION_DOWN:return PenSequence.Action.DOWN;
            case MotionEvent.ACTION_POINTER_DOWN:return PenSequence.Action.CONTACT;
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_UP:return PenSequence.Action.LIFT;
            case MotionEvent.ACTION_CANCEL:return PenSequence.Action.CANCEL;
            default:return PenSequence.Action.MOVE;
        }
    }

    private DocumentPane canvasAt(float x,float y){
        if(overlay(x,y))return null;
        if(ImmersiveEditor.contains(a.workspace.left.ink,x,y))return a.workspace.left;
        return a.workspace.right;
    }

    private void cancelNavigation(MotionEvent event,Dispatch dispatch){
        if(!navigationDispatched)return;
        MotionEvent cancel=MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        try{dispatch.send(cancel);}
        finally{cancel.recycle();navigationDispatched=false;}
    }

    private boolean forwardPen(MotionEvent event,int id,int action,Dispatch dispatch){
        if(event.getPointerCount()==1&&event.getActionMasked()==action&&event.getDownTime()==penDownTime)
            return dispatch.send(event);
        MotionEvent sample=filtered(event,1<<id,action,penDownTime);
        try{return dispatch.send(sample);}
        finally{sample.recycle();}
    }

    private boolean routeNavigation(MotionEvent event,Dispatch dispatch){
        int action=event.getActionMasked();
        if(edgeConsumed){
            if(action==MotionEvent.ACTION_UP)clearEdge();
            return true;
        }
        if(action==MotionEvent.ACTION_DOWN&&event.getToolType(0)==MotionEvent.TOOL_TYPE_FINGER&&a.immersive!=null){
            DocumentPane pane=canvasAt(event.getRawX(),event.getRawY());
            if(pane!=null)pane.ink.stopPageMotion();
            if(pane!=null&&!pane.book.pdf.isEmpty()){
                int[] loc=new int[2];
                pane.ink.getLocationOnScreen(loc);
                edgePresentation=a.immersive.presentationMode;
                if(edgePresentation||loc[0]+pane.ink.getWidth()-event.getRawX()<=a.dp(24)){
                    edgeDown=MotionEvent.obtain(event);
                    edgePane=pane;
                    return true;
                }
            }
        }
        if(edgeDown!=null){
            float dx=event.getRawX()-edgeDown.getRawX(),dy=event.getRawY()-edgeDown.getRawY();
            if(action==MotionEvent.ACTION_MOVE&&event.getPointerCount()==1&&
                    Math.abs(dx)>a.dp(36)&&Math.abs(dx)>Math.abs(dy)*1.4f&&(edgePresentation||dx<0)){
                DocumentPane pane=edgePane;
                boolean presentation=edgePresentation;
                clearEdge();edgeConsumed=true;
                a.activatePane(pane);
                if(presentation){
                    int page=pane.ink.viewport.state().page()+(dx<0?1:-1);
                    if(!pane.ink.viewport.movementLocked()&&!pane.ink.viewport.isLocked(com.inkora.ink.Viewport.PAGE)
                            &&page>=0&&page<pane.book.pages.size())a.navigate(page);
                }else a.immersive.showPages();
                return true;
            }
            if(edgePresentation&&action==MotionEvent.ACTION_UP){clearEdge();return true;}
            if(action!=MotionEvent.ACTION_UP&&action!=MotionEvent.ACTION_POINTER_DOWN&&
                    (edgePresentation||Math.abs(dy)<=a.dp(12)&&dx<=a.dp(12)))return true;
            MotionEvent start=edgeDown;
            edgeDown=null;
            clearEdge();
            navigationDispatched=true;
            try{dispatch.send(start);}finally{start.recycle();}
        }
        if(action==MotionEvent.ACTION_DOWN)navigationDispatched=true;
        if(!navigationDispatched)return true;
        if(action==MotionEvent.ACTION_UP)navigationDispatched=false;
        return dispatch.send(event);
    }
    void protect(android.widget.PopupWindow popup){popup.setTouchInterceptor((v,e)->{int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN)popupBlocked=reject(e,0,true);if(penBits(e)!=0){lastPen=e.getEventTime();}boolean stop=popupBlocked;if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)popupBlocked=false;return stop;});}
    void clearEdge(){if(edgeDown!=null)edgeDown.recycle();edgeDown=null;edgePane=null;edgeConsumed=edgePresentation=false;}
    void reset(){clearEdge();navigationDispatched=popupBlocked=false;penContact.reset();}
}
