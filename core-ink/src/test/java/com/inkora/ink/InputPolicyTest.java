package com.inkora.ink;
public final class InputPolicyTest {
    public static void main(String[] args){
        for(int type=0;type<10;type++){
            if(InputPolicy.canInk(type)!=(type==2||type==4))throw new AssertionError("Strict input "+type);
        }
        System.out.println("PASS: strict input denies finger, mouse, unknown; stylus and eraser accepted");
    }
}
