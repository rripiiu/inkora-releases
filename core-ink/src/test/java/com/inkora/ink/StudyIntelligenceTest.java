package com.inkora.ink;
import java.util.*;
public final class StudyIntelligenceTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(StudyIntelligence.solve("2x+6=16").contains("x = 5"));
        check(StudyIntelligence.solve("x^2-5*x+6=0").contains("3 or 2"));
        check(StudyIntelligence.solve("1/4+2^3").startsWith("8.25"));
        check(StudyIntelligence.solve("12.5% * 80").startsWith("10"));
        check(StudyIntelligence.solve("x=x").contains("All real"));
        boolean rejected=false;try{StudyIntelligence.solve("x^3=1");}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        check(StudyIntelligence.recognize(StudyIntelligence.parse("0,0 20,0 6,20"),true).equals("7"));
        check(StudyIntelligence.recognize(StudyIntelligence.parse("5,0 5,10;0,5 10,5"),true).equals("+"));
        check(StudyIntelligence.recognize(StudyIntelligence.parse("4,2 7,0 7,10;0,14 14,14;2,18 4,16 9,16 12,19 10,21 2,26 12,26"),true).equals("(1)/(2)"));
        check(StudyIntelligence.recognize(StudyIntelligence.parse("0,10 0,0 10,10 10,0"),false).equals("N"));
        check(StudyIntelligence.gesture(Arrays.asList(new float[]{0,0},new float[]{10,0},new float[]{20,1},new float[]{30,1},new float[]{40,1}),.5)==StudyIntelligence.Gesture.UNDERLINE);
        check(StudyIntelligence.gesture(Arrays.asList(new float[]{0,0},new float[]{50,0},new float[]{50,40},new float[]{0,40},new float[]{0,0}),.5)==StudyIntelligence.Gesture.CLOSED);
        check(StudyIntelligence.gesture(Arrays.asList(new float[]{0,0},new float[]{50,10},new float[]{0,20},new float[]{50,30},new float[]{0,40},new float[]{50,42}),.5)==StudyIntelligence.Gesture.SCRIBBLE);
        List<List<float[]>> sample=StudyIntelligence.parse("0,0 10,10 20,0");
        check("نموذج".equals(StudyIntelligence.matchTrained(sample,Collections.singletonMap(StudyIntelligence.signature(sample),"نموذج"))));
        System.out.println("StudyIntelligenceTest passed");
    }
}
