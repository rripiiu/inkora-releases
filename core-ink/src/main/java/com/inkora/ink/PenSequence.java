package com.inkora.ink;

/** Pointer ownership independent of pointer-array position and of Android's action index. */
public final class PenSequence {
    public enum Action { DOWN, CONTACT, MOVE, LIFT, CANCEL }
    public enum Route { PASS, START, MOVE, END, CANCEL, DROP }
    private int owner=-1;
    private int rejected;

    public int owner(){return owner;}
    public int rejected(){return rejected;}
    public void reset(){owner=-1;rejected=0;}

    public Route route(Action action,int changed,int styluses,int contacts,int palms){
        if(action==Action.DOWN)reset();
        if(action==Action.CANCEL){
            boolean writing=owner>=0;
            reset();
            return writing?Route.CANCEL:Route.PASS;
        }
        rejected|=palms;
        if(owner>=0){
            int bit=1<<owner;
            rejected|=contacts&~bit;
            if((styluses&bit)==0){
                // Keep remaining contacts quarantined until they are lifted.
                rejected|=contacts;
                if(action==Action.LIFT)rejected&=~(1<<changed);
                owner=-1;
                return Route.CANCEL;
            }
            if(action==Action.LIFT&&changed==owner){
                owner=-1;
                return Route.END;
            }
            if(action==Action.LIFT)rejected&=~(1<<changed);
            return action==Action.MOVE?Route.MOVE:Route.DROP;
        }
        if((action==Action.DOWN||action==Action.CONTACT)&&(styluses&(1<<changed))!=0&&
                (rejected&(1<<changed))==0){
            owner=changed;
            rejected|=contacts&~(1<<owner);
            return Route.START;
        }
        return Route.PASS;
    }

    public void lifted(int id){rejected&=~(1<<id);}
}
