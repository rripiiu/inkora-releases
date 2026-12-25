package com.inkora.app;

import java.util.*;
import org.json.JSONObject;

public final class NotebookSectionsTest {
    public static void main(String[] args)throws Exception{
        Notebook original=new Notebook("legacy-fixture","Research");
        original.pages.add(new ArrayList<>());original.pages.add(new ArrayList<>());
        String first=original.pageId(0),moved=original.pageId(1),last=original.pageId(2);
        original.viewport.navigateExplicit(1,3);
        Notebook.Stroke stroke=new Notebook.Stroke(0xff222222,4);
        stroke.points.add(new Notebook.Sample(12,20,.8f));
        original.pages.get(1).add(stroke);
        original.textPage(1).add(new TextObject("مراجعة",8,14,150,16,0xff252525,false,false,false,true));
        original.imagePage(1).add(ImageObject.create(new ImageStore.Asset(String.join("",Collections.nCopies(64,"a")),64,64),50,80,32,32));
        original.pagePaper.put(1,3);original.pageTemplates.put(moved,4);
        original.studyPage(1).add(StudyObject.bookmark());

        boolean json=args.length>0&&args[0].equals("--json");
        Notebook note=original.snapshot();
        if(json){
            JSONObject legacy=original.archiveJson();
            check(!legacy.has("sections"),"Legacy schema remains optional");
            note=Notebook.decode(new JSONObject(legacy.toString()));
        }
        check(note.sections.section(moved).equals(NotebookSections.DEFAULT),"Legacy default section");
        note.sections.names.put("security","Security");
        note.sections.names.put("revision","مراجعة");
        check(note.sections.movePage(note,moved,"security",null,false),"Move to an empty section");
        check(note.pageId(2).equals(moved),"Move to end of preceding section");
        check(note.viewport.state().page()==2,"Saved viewport follows stable page ID");
        check(!note.sections.movePage(note,moved,"missing",null,false),"Missing parent refused");
        check(!note.sections.movePage(note,moved,"security",moved,true),"Same-page drop refused");
        check(note.sections.reorder("revision","security",true),"Reorder section");
        check(note.sections.movePage(note,last,NotebookSections.DEFAULT,first,true),"Reorder siblings");
        note=note.snapshot();
        if(json)note=Notebook.decode(new JSONObject(note.archiveJson().toString()));
        check(new ArrayList<>(note.sections.names.keySet()).equals(Arrays.asList("default","revision","security")),"Saved section order");
        check(NotebookSections.pageOrder(note).equals(Arrays.asList(last,first,moved)),"Saved page order");
        check(note.sections.section(moved).equals("security")&&note.pages.size()==3,"Exactly one moved page");
        int page=note.pageIndex(moved);
        check(note.pages.get(page).get(0).points.get(0).x==12,"Ink preserved");
        check(note.textPage(page).get(0).text.equals("مراجعة"),"Text preserved");
        check(note.imagePage(page).get(0).asset.length()==64,"Image preserved");
        check(note.pagePaper.get(page)==3&&note.templateFor(page)==4&&note.bookmarked(page),"Paper and metadata preserved");
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
}
