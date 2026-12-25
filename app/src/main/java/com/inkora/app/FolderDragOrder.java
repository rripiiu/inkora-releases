package com.inkora.app;

import com.inkora.ink.FolderPaths;
import java.util.List;

final class FolderDragOrder {
    enum Drop { NONE, BEFORE, AFTER, INTO }

    static Drop target(boolean sameItem, boolean sameKind, boolean folder,
                       boolean canEnter, float position) {
        if (sameItem) return Drop.NONE;
        if (folder && position >= .24f && position <= .76f) {
            return canEnter ? Drop.INTO : Drop.NONE;
        }
        if (!sameKind) return Drop.NONE;
        return position < .5f ? Drop.BEFORE : Drop.AFTER;
    }

    static boolean canEnter(String sourceProject, String source,
                            String destinationProject, String destination) {
        return !sourceProject.equals(destinationProject)
            || !FolderPaths.contains(source, destination);
    }

    static boolean reorder(List<String> ids, String source, String target, boolean before) {
        int from = ids.indexOf(source);
        int to = ids.indexOf(target);
        if (from < 0 || to < 0 || from == to) return false;
        int insertion = to + (before ? 0 : 1) - (from < to ? 1 : 0);
        if (insertion == from) return false;
        ids.remove(from);
        ids.add(insertion, source);
        return true;
    }
}
