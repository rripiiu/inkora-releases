package com.inkora.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FolderDragOrderTest {
    public static void main(String[] args) {
        List<String> ids = new ArrayList<>(Arrays.asList("chapter.pdf", "hidden", "notes", "lecture.pptx"));
        check(FolderDragOrder.reorder(ids, "lecture.pptx", "chapter.pdf", true));
        check(ids.equals(Arrays.asList("lecture.pptx", "chapter.pdf", "hidden", "notes")));
        check(FolderDragOrder.reorder(ids, "chapter.pdf", "notes", false));
        check(ids.equals(Arrays.asList("lecture.pptx", "hidden", "notes", "chapter.pdf")));
        List<String> saved = new ArrayList<>(ids);
        check(!FolderDragOrder.reorder(ids, "chapter.pdf", "notes", false));
        check(!FolderDragOrder.reorder(ids, "chapter.pdf", "chapter.pdf", true));
        check(!FolderDragOrder.reorder(ids, "chapter.pdf", "missing", true));
        check(ids.equals(saved));

        check(FolderDragOrder.target(false, true, false, false, .2f) == FolderDragOrder.Drop.BEFORE);
        check(FolderDragOrder.target(false, true, false, false, .8f) == FolderDragOrder.Drop.AFTER);
        check(FolderDragOrder.target(false, true, true, true, .2f) == FolderDragOrder.Drop.BEFORE);
        check(FolderDragOrder.target(false, true, true, true, .8f) == FolderDragOrder.Drop.AFTER);
        check(FolderDragOrder.target(false, true, true, true, .5f) == FolderDragOrder.Drop.INTO);
        check(FolderDragOrder.target(false, false, true, true, .5f) == FolderDragOrder.Drop.INTO);
        check(FolderDragOrder.target(false, false, true, true, .1f) == FolderDragOrder.Drop.NONE);
        check(FolderDragOrder.target(false, false, false, false, .5f) == FolderDragOrder.Drop.NONE);
        check(FolderDragOrder.target(true, true, true, false, .5f) == FolderDragOrder.Drop.NONE);
        check(FolderDragOrder.target(false, true, true, false, .5f) == FolderDragOrder.Drop.NONE);

        check(!FolderDragOrder.canEnter("", "Statistics", "", "Statistics"));
        check(!FolderDragOrder.canEnter("", "Statistics", "", "Statistics/Assignments"));
        check(FolderDragOrder.canEnter("", "Statistics", "", "Statistics 2"));
        check(FolderDragOrder.canEnter("one", "", "two", ""));
        check(!FolderDragOrder.canEnter("one", "", "one", "History"));
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Folder drag ordering or target classification");
    }
}
