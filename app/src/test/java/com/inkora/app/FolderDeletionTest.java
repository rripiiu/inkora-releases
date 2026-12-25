package com.inkora.app;

/** Scope matching must never include siblings, other namespaces, or the workspace root. */
public final class FolderDeletionTest {
    static Notebook note(String project,String path){Notebook n=new Notebook("test","Test");n.project=project;n.folder=path;return n;}
    static void check(boolean condition,String name){if(!condition)throw new AssertionError(name);}
    public static void main(String[] args){
        FolderNavigation.Destination target=new FolderNavigation.Destination("","Math","Math");
        check(FolderDeletion.matches(target,note("","Math")),"exact folder");
        check(FolderDeletion.matches(target,note("","Math/Week 1/Notes")),"nested child");
        Notebook trashed=note("","Math/Week 2");trashed.trashed=true;
        check(FolderDeletion.matches(target,trashed),"trashed child");
        check(!FolderDeletion.matches(target,note("","Maths")),"similar prefix");
        check(!FolderDeletion.matches(target,note("","Other/Math")),"unrelated path");
        check(!FolderDeletion.matches(target,note("legacy","Math")),"other namespace");
        check(!FolderDeletion.matches(new FolderNavigation.Destination("","","Root"),note("","Math")),"protected root");
        FolderNavigation.Destination legacy=new FolderNavigation.Destination("legacy","","Legacy");
        check(FolderDeletion.matches(legacy,note("legacy","A/B")),"legacy subtree");
        check(!FolderDeletion.matches(legacy,note("other","A/B")),"legacy separation");
        System.out.println("FolderDeletionTest PASS: exact folder, descendants, trashed items, unrelated paths and root protection");
    }
}
