package com.inkora.ink;
import java.util.*;
public final class FolderPathsTest {
    static void yes(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args){
        yes(FolderPaths.contains("Uni/Math","Uni/Math/Notes"));yes(!FolderPaths.contains("Uni/Math","Uni/Mathematics"));
        yes(FolderPaths.relocate("Uni/Math","Archive/Math","Uni/Math/Notes").equals("Archive/Math/Notes"));
        yes(FolderPaths.relocate("","Archive/Old","Lecture").equals("Archive/Old/Lecture"));
        yes(FolderPaths.ancestors(Arrays.asList("A/B/C","A/D")).equals(new TreeSet<>(Arrays.asList("A","A/B","A/B/C","A/D"))));
        yes(!FolderPaths.validName("../x"));yes(!FolderPaths.validName(".."));yes(FolderPaths.validName("رياضيات"));System.out.println("FolderPathsTest passed");
    }
}
