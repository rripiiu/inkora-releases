package com.inkora.ink;

import static com.inkora.ink.PenSequence.Action.*;
import static com.inkora.ink.PenSequence.Route.*;

public final class NavigationOwnershipTest {
    public static void main(String[] args){
        PenSequence sequence=new PenSequence();
        int pen=1<<7,palm=1<<2,other=1<<3;
        check(sequence.route(DOWN,2,0,palm,0)==PASS,"Resting contact");
        check(sequence.route(CONTACT,7,pen,palm|pen,0)==START,"Pen starts with palm already down");
        check(sequence.owner()==7&&sequence.rejected()==palm,"Tracks ID and rejects resting contact");
        check(sequence.route(CONTACT,3,pen,palm|pen|other,0)==DROP,"Palm touchdown cannot emit sample");
        check(sequence.route(PenSequence.Action.MOVE,2,pen,palm|pen|other,0)==PenSequence.Route.MOVE,"Mixed event retains pen ownership");
        check(sequence.route(LIFT,3,pen,palm|pen|other,other)==DROP,"Palm lift cannot end or sample stroke");
        check(sequence.owner()==7&&sequence.rejected()==palm,"Independent lift");
        check(sequence.route(LIFT,7,pen,palm|pen,0)==END,"Own lift ends stroke");
        check(sequence.rejected()==palm,"Palm stays rejected after pen lift");
        sequence.route(LIFT,2,0,palm,0);
        sequence.lifted(2);
        check(sequence.rejected()==0,"Palm ID reusable after lift");
        check(sequence.route(DOWN,7,pen,pen,0)==START,"Standalone stylus");
        check(sequence.route(CONTACT,3,pen,pen|other,0)==DROP,"Contact halfway through");
        check(sequence.route(LIFT,3,pen,pen|other,0)==DROP,"Lift halfway through");
        check(sequence.route(LIFT,7,pen,pen,0)==END,"Same stroke finishes");

        check(sequence.route(DOWN,7,pen,pen,0)==START,"Start before malformed lift");
        check(sequence.route(LIFT,7,0,pen|palm,0)==PenSequence.Route.CANCEL,
            "Lift reclassified as finger must cancel, never emit a final pen sample");
        check(sequence.owner()==-1&&sequence.rejected()==palm,"Remaining finger stays rejected");
        check(sequence.route(CONTACT,2,palm,palm,0)==PASS,"Same down contact cannot take over");
        check(sequence.route(DOWN,7,pen,pen,0)==START,"Fresh pen contact");
        check(sequence.route(PenSequence.Action.MOVE,7,0,pen|palm,0)==PenSequence.Route.CANCEL,
            "Owner reclassified as unknown during move cancels active preview and erase");
        check(sequence.route(DOWN,7,pen,pen,0)==START,"Fresh pen after invalid move");
        check(sequence.route(PenSequence.Action.MOVE,2,0,palm,0)==PenSequence.Route.CANCEL,
            "Missing owner cancels instead of leaving ink active");
        check(sequence.route(DOWN,2,0,palm,0)==PASS,"Fresh finger remains navigation");
        check(sequence.route(DOWN,7,pen,pen,0)==START,"Start before system cancel");
        check(sequence.route(PenSequence.Action.CANCEL,7,pen,pen|palm,0)==PenSequence.Route.CANCEL,
            "Android cancel discards gesture");
        check(sequence.owner()==-1&&sequence.rejected()==0,"System cancel releases ownership");

        Viewport viewport=new Viewport();
        viewport.pan(-70,170);
        viewport.rotate(.31);
        for(int i=0;i<300;i++){
            double x=180+i*.5,y=280-i*.3;
            Viewport.Point anchor=viewport.toDocument(x,y);
            viewport.pinch(i%2==0?1.07:.94,x,y,x+8,y-13);
            Viewport.Point destination=viewport.toScreen(anchor.x(),anchor.y());
            check(Math.abs(destination.x()-x-8)<1e-8&&Math.abs(destination.y()-y+13)<1e-8,"Moving pinch anchor");
        }
        Viewport.State before=viewport.state();
        viewport.setLocks(Viewport.ZOOM|Viewport.POSITION);
        viewport.pinch(2,150,280,130,300);
        check(before.x()==viewport.state().x()&&before.y()==viewport.state().y()&&
            before.scale()==viewport.state().scale(),"Smart Lock");
        System.out.println("NavigationOwnershipTest PASS: pen ownership, rejected contact lifetime, pinch centroid and viewport lock");
    }

    private static void check(boolean result,String message){if(!result)throw new AssertionError(message);}
}
