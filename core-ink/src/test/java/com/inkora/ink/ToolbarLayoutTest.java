package com.inkora.ink;
public final class ToolbarLayoutTest {
    static void check(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args){check(ToolbarLayout.rows(9,312,48,4)==2);check(ToolbarLayout.rows(6,312,48,4)==1);check(ToolbarLayout.rows(6,280,48,4)==2);check(!ToolbarLayout.singleRow(720,9));check(ToolbarLayout.singleRow(1024,9));check(ToolbarLayout.rows(10,200,48,4)==4);System.out.println("ToolbarLayoutTest passed");}
}
