package com.inkora.ink;
/** Pure chrome geometry; not part of stroke rendering or input. */
public final class ToolbarLayout {
    private ToolbarLayout(){}
    public static boolean wrap(int used,int child,int gap,int available){return used>0&&used+gap+child>available;}
    public static boolean singleRow(int screenDp,int instruments){return screenDp>=instruments*52+330;}
    public static int rows(int controls,int available,int target,int gap){if(controls<=0)return 0;int rows=1,used=0;for(int i=0;i<controls;i++){if(wrap(used,target,gap,available)){rows++;used=0;}used+=(used==0?0:gap)+target;}return rows;}
}
