package com.inkora.app;

import android.content.*;
import android.view.*;
import android.widget.*;
import com.inkora.ink.FolderPaths;
import java.util.*;

/** Unified folder browser; legacy project IDs remain compatible with existing manifests. */
final class FolderNavigation {
    static String pin(String project,String path){return "folder.pin."+project+":"+path;}
    static String rank(String project,String path){return "folder.rank."+project+":"+path;}
    static final int[] hues={0xff609bff,0xffa78bfa,0xff52c7a5,0xfff59e58,0xffe982a4,0xffeab308,0xff42b8ba,0xff92929c};
    static String colorKey(String project,String path){return "folder.color."+project+":"+path;}
    static String iconKey(String project,String path){return "folder.icon."+project+":"+path;}
    static String absorbed(String project){return "folder.absorbed."+project;}
    static boolean hidden(MainActivity a,String id){return !id.isEmpty()&&a.prefs.getBoolean(absorbed(id),false);}
    static final class Destination {
        final String project,path,label;
        Destination(String project,String path,String label){this.project=project;this.path=path;this.label=label;}
        public boolean equals(Object o){return o instanceof Destination&&project.equals(((Destination)o).project)&&path.equals(((Destination)o).path);}
        public int hashCode(){return Objects.hash(project,path);}
    }
    static final class Selection {boolean active;final Set<String> documents=new LinkedHashSet<>();final Set<Destination> folders=new LinkedHashSet<>();}
    static boolean selecting(MainActivity a){return a.folderSelection.active;}
    static void clearSelection(MainActivity a){a.folderSelection.active=false;a.folderSelection.documents.clear();a.folderSelection.folders.clear();}
    static void toggleDocument(MainActivity a,Notebook n){if(!a.folderSelection.documents.add(n.id))a.folderSelection.documents.remove(n.id);a.fillLibrary();}
    static void toggleFolder(MainActivity a,Destination d){if(!a.folderSelection.folders.add(d))a.folderSelection.folders.remove(d);a.fillLibrary();}
    static Set<String> paths(MainActivity a,String project,List<Notebook> notes){Set<String> paths=new TreeSet<>(a.projects.folders(project));for(Notebook n:notes)if(n.project.equals(project)&&!n.folder.isEmpty())paths.add(n.folder);return FolderPaths.ancestors(paths);}
    static String label(MainActivity a,String project,String path){Projects.Project p=a.projects.get(project);String root=p==null?"":p.name;if(path.isEmpty())return root.isEmpty()?a.localized(R.string.minimal_all_folders_75):root;return root.isEmpty()?path:root+" / "+path;}
    static ArrayList<Destination> destinations(MainActivity a){ArrayList<Destination> out=new ArrayList<>();out.add(new Destination("","",a.localized(R.string.minimal_root_folder_76)));for(String p:paths(a,"",a.libraryCache))out.add(new Destination("",p,p));for(Projects.Project pr:a.projects.list(false))if(!hidden(a,pr.id)){out.add(new Destination(pr.id,"",pr.name));for(String p:paths(a,pr.id,a.libraryCache))out.add(new Destination(pr.id,p,pr.name+" / "+p));}return out;}
    static void choose(MainActivity a,java.util.function.Consumer<Destination> action){choose(a,Collections.emptySet(),action);}
    static void choose(MainActivity a,Set<Destination> exclude,java.util.function.Consumer<Destination> action){ArrayList<Destination> ds=destinations(a);ds.removeIf(d->{for(Destination e:exclude)if(e.project.equals(d.project)&&FolderPaths.contains(e.path,d.path))return true;return false;});if(ds.isEmpty()){Toast.makeText(a,a.localized(R.string.minimal_no_valid_destination_77),Toast.LENGTH_SHORT).show();return;}String[] labels=new String[ds.size()];for(int i=0;i<ds.size();i++)labels[i]=ds.get(i).label;a.menu(IconRegistry.label("FolderInput",a.localized(R.string.minimal_destination_folder_78)),labels,i->action.accept(ds.get(i)));}
    static int color(MainActivity a,Destination d){Projects.Project p=d.path.isEmpty()?a.projects.get(d.project):null;return a.prefs.getInt(colorKey(d.project,d.path),p==null?(d.path.isEmpty()?a.design.accent:hues[d.path.hashCode()&7]):p.color);}
    static String glyph(MainActivity a,Destination d){return a.prefs.getString(iconKey(d.project,d.path),"folder");}
    static void options(MainActivity a,String path){options(a,new Destination(a.projectId,path,label(a,a.projectId,path)));}
    static void options(MainActivity a,Destination d){options(a,d,null);}
    static void options(MainActivity a,Destination d,View anchor){
        String[] choices={IconRegistry.label("FolderCog",a.localized(R.string.minimal_rename_folder_79)),IconRegistry.label("Palette",a.localized(R.string.minimal_folder_color_80)),IconRegistry.label("FolderCog",a.localized(R.string.minimal_folder_icon_81)),IconRegistry.label("FolderInput",a.localized(R.string.minimal_move_folder_82)),IconRegistry.label("FolderSearch",a.localized(R.string.minimal_select_folder_83)),IconRegistry.label("TrashPermanent",a.localized(R.string.minimal_delete_permanently_84))};if(d.path.isEmpty()&&!d.project.isEmpty()){choices=Arrays.copyOf(choices,7);choices[6]=IconRegistry.label("FolderCog",a.localized(R.string.minimal_folder_details_85));}String pk=pin(d.project,d.path),rk=rank(d.project,d.path);
        boolean pinned=a.prefs.getBoolean(pk,false);
        if(!d.path.isEmpty()){
            choices=Arrays.copyOf(choices,8);
            choices[6]=pinned?a.localized(R.string.minimal_unpin_86):a.localized(R.string.minimal_pin_folder_87);
            choices[7]=a.localized(R.string.minimal_folder_order_88);
        }
        FluidMenus.show(a,anchor,d.label,choices,i->{
            if(i==6&&!d.path.isEmpty()){
                a.prefs.edit().putBoolean(pk,!pinned).apply();
                if(anchor!=null)anchor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                a.fillLibrary();return;
            }
            if(i==7){
                String[] order=new String[21];order[0]=a.localized(R.string.minimal_automatic_89);
                for(int k=1;k<order.length;k++)order[k]=String.valueOf(k);
                a.menu(a.localized(R.string.minimal_folder_order_88),order,k->{a.prefs.edit().putInt(rk,k).apply();a.fillLibrary();});return;
            }
            if(i==5){FolderDeletion.confirm(a,d,false);return;}if(i==6){Projects.Project p=a.projects.get(d.project);if(p!=null)a.projectMenu(p);return;}
            if(i==1){LibraryColorPicker.show(a,IconRegistry.label("Palette",a.localized(R.string.minimal_folder_color_80)),color(a,d),c->{a.prefs.edit().putInt(colorKey(d.project,d.path),c).apply();a.fillLibrary();});return;}
            if(i==2){String[] icons={"folder","book","study","star","home","image"};a.menu(IconRegistry.label("FolderCog",a.localized(R.string.minimal_folder_icon_81)),new String[]{a.localized(R.string.minimal_folder_90),a.localized(R.string.minimal_book_91),IconRegistry.label("GraduationCap",a.localized(R.string.minimal_study_92)),a.localized(R.string.minimal_star_93),IconRegistry.label("House",a.localized(R.string.minimal_home_94)),a.localized(R.string.minimal_image_95)},k->{a.prefs.edit().putString(iconKey(d.project,d.path),icons[k]).apply();a.fillLibrary();});return;}
            if(i==3){choose(a,Collections.singleton(d),target->move(a,Collections.emptySet(),Collections.singleton(d),target));return;}
            if(i==4){if(a.libraryWorkspace!=null){a.selectSection("folders");navigate(a,new Destination(d.project,FolderPaths.parent(d.path),""));}a.folderSelection.active=true;toggleFolder(a,d);return;}
            EditText name=HigControls.field(a,a.design);name.setSingleLine();name.setText(d.path.isEmpty()?d.label:FolderPaths.name(d.path));a.dialog().setTitle(IconRegistry.label("FolderCog",a.localized(R.string.minimal_rename_folder_79))).setView(name).setPositiveButton(IconRegistry.label("FilePenLine",a.localized(R.string.minimal_rename_96)),(dialog,k)->{String value=name.getText().toString().trim();if(!FolderPaths.validName(value)){Toast.makeText(a,a.localized(R.string.minimal_invalid_folder_name_97),Toast.LENGTH_SHORT).show();return;}if(d.path.isEmpty()){Projects.Project p=a.projects.get(d.project);if(p!=null){p.name=value;a.projects.put(p);a.fillLibrary();}return;}String next=FolderPaths.join(FolderPaths.parent(d.path),value);if(!next.equals(d.path))relocate(a,d,new Destination(d.project,next,next),false);}).setNegativeButton(IconRegistry.label("X",a.localized(R.string.minimal_cancel_26)),null).show();
        });
    }
    static void rename(MainActivity a,String project,String old,String next){relocate(a,new Destination(project,old,old),new Destination(project,next,next),false);}
    static void relocate(MainActivity a,Destination old,Destination target,boolean absorb){run(a,()->{applyFolder(a,old,target);},()->{if(a.projectId.equals(old.project)&&FolderPaths.contains(old.path,a.folderPath)){a.folderPath=FolderPaths.relocate(old.path,target.path,a.folderPath);a.projectId=target.project;}});}
    interface Work{void run()throws Exception;}
    static void run(MainActivity a,Work work,Runnable done){android.app.Dialog busy=a.dialog().setTitle(a.localized(R.string.minimal_updating_folders_98)).setView(HigControls.progress(a)).show();busy.setCancelable(false);a.autosave.afterWrites(()->{Exception failure=null;try{work.run();}catch(Exception e){failure=e;}Exception result=failure;a.runOnUiThread(()->{if(a.isDestroyed())return;busy.dismiss();if(result!=null)a.error(result);else{done.run();clearSelection(a);}a.refreshLibraryAsync();});});}
    static void applyFolder(MainActivity a,Destination old,Destination next)throws Exception{
        if(old.project.equals(next.project)&&FolderPaths.contains(old.path,next.path))throw new java.io.IOException("Cannot move a folder into itself");
        ArrayList<Notebook> all=a.catalog.scan(a.directory);
        Set<String> source=paths(a,old.project,all),existing=paths(a,next.project,all);
        if(existing.contains(next.path))throw new java.io.IOException("Destination folder already exists");
        if(old.path.isEmpty()&&old.project.isEmpty())throw new java.io.IOException("Cannot move root");
        ArrayList<String> sourcePaths=new ArrayList<>();for(String p:source)if(FolderPaths.contains(old.path,p))sourcePaths.add(p);
        ArrayList<Notebook> affected=new ArrayList<>();for(Notebook n:all)if(n.project.equals(old.project)&&FolderPaths.contains(old.path,n.folder))affected.add(n);
        Set<String> added=new LinkedHashSet<>();added.add(next.path);for(String p:sourcePaths)added.add(FolderPaths.relocate(old.path,next.path,p));
        ArrayList<Notebook> written=new ArrayList<>();
        try{for(String p:added)a.projects.addFolder(next.project,p);for(Notebook summary:affected){Notebook n=TrashOperations.load(a,summary.id);n.project=next.project;n.folder=FolderPaths.relocate(old.path,next.path,summary.folder);n.save(a.directory);written.add(summary);}}
        catch(Exception failure){boolean reverted=true;for(Notebook summary:written)try{Notebook n=TrashOperations.load(a,summary.id);n.project=summary.project;n.folder=summary.folder;n.save(a.directory);}catch(Exception ignored){reverted=false;}if(reverted)for(String p:added)a.projects.removeFolderPath(next.project,p);throw failure;}
        android.content.SharedPreferences.Editor edit=a.prefs.edit();ArrayList<String> metadata=new ArrayList<>(sourcePaths);if(!metadata.contains(old.path))metadata.add(old.path);
        for(String p:metadata){String q=FolderPaths.relocate(old.path,next.path,p);if(a.prefs.contains(pin(old.project,p)))edit.remove(pin(old.project,p)).putBoolean(pin(next.project,q),a.prefs.getBoolean(pin(old.project,p),false));
            if(a.prefs.contains(rank(old.project,p)))edit.remove(rank(old.project,p)).putInt(rank(next.project,q),a.prefs.getInt(rank(old.project,p),0));
            String ck=colorKey(old.project,p),ik=iconKey(old.project,p);if(a.prefs.contains(ck))edit.putInt(colorKey(next.project,q),a.prefs.getInt(ck,a.design.accent)).remove(ck);else if(p.isEmpty()&&!old.project.isEmpty()){Projects.Project project=a.projects.get(old.project);if(project!=null)edit.putInt(colorKey(next.project,q),project.color);}if(a.prefs.contains(ik))edit.putString(iconKey(next.project,q),a.prefs.getString(ik,"folder")).remove(ik);}
        LibraryArrangement.relocate(a,edit,old,next,metadata);
        if(old.path.isEmpty())edit.putBoolean(absorbed(old.project),true);edit.apply();
        for(String p:a.projects.folders(old.project))if(FolderPaths.contains(old.path,p))a.projects.removeFolderPath(old.project,p);
    }
    static void move(MainActivity a,Set<String> docs,Set<Destination> folders,Destination target){
        move(a,docs,folders,target,()->{});
    }
    static void move(MainActivity a,Set<String> docs,Set<Destination> folders,Destination target,Runnable done){
        Set<String> ids=new LinkedHashSet<>(docs);Set<Destination> selected=new LinkedHashSet<>(folders);selected.removeIf(d->{for(Destination parent:folders)if(!d.equals(parent)&&d.project.equals(parent.project)&&FolderPaths.contains(parent.path,d.path))return true;return false;});
        for(Notebook n:a.libraryCache)for(Destination d:selected)if(n.project.equals(d.project)&&FolderPaths.contains(d.path,n.folder)){ids.remove(n.id);break;}
        run(a,()->{for(Destination d:selected){if(d.project.equals(target.project)&&FolderPaths.contains(d.path,target.path))throw new java.io.IOException("Cannot move into selected folder");}Set<String> names=new HashSet<>();Set<String> existing=paths(a,target.project,a.catalog.scan(a.directory));for(Destination d:selected){String name=d.path.isEmpty()?d.label:FolderPaths.name(d.path);String path=FolderPaths.join(target.path,name);if(d.project.equals(target.project)&&d.path.equals(path))continue;if(existing.contains(path)||!names.add(path))throw new java.io.IOException("Destination folder already exists");}
            for(Destination d:selected){String name=d.path.isEmpty()?d.label:FolderPaths.name(d.path);String path=FolderPaths.join(target.path,name);if(d.project.equals(target.project)&&d.path.equals(path))continue;applyFolder(a,d,new Destination(target.project,path,path));}
            for(String id:ids){Notebook n=TrashOperations.load(a,id);if(n.trashed)continue;n.project=target.project;n.folder=target.path;n.save(a.directory);}
        },done);
    }
    static void navigate(MainActivity a,Destination d){clearSelection(a);a.scrollPosition=0;a.projectId=d.project;a.folderPath=d.path;a.query="";if(a.libraryInput!=null)a.libraryInput.setText("");a.libraryLimit=48;a.fillLibrary();if(a.libraryScroll!=null)a.libraryScroll.scrollTo(0,0);}
    static void selectedBar(MainActivity a){LinearLayout row=a.horizontal();if(!selecting(a)){row.addView(a.muted(itemCount(a,new Destination(a.projectId,a.folderPath,""))+a.tr(" items"," عناصر"),13),new LinearLayout.LayoutParams(0,a.dp(48),1));row.addView(a.button(a.localized(R.string.minimal_edit_99),()->{a.folderSelection.active=true;a.fillLibrary();}));}else{int count=a.folderSelection.documents.size()+a.folderSelection.folders.size();row.addView(a.heading(count+a.tr(" selected"," محدد"),16),new LinearLayout.LayoutParams(0,a.dp(48),1));row.addView(a.icon("folder",IconRegistry.label("FolderInput",a.localized(R.string.minimal_move_selected_100)),()->{if(count>0)choose(a,a.folderSelection.folders,d->move(a,a.folderSelection.documents,a.folderSelection.folders,d));}));if(!a.folderSelection.documents.isEmpty()&&a.folderSelection.folders.isEmpty()){Set<String> ids=new LinkedHashSet<>(a.folderSelection.documents);if(ids.stream().noneMatch(a.noteLock::locked))row.addView(a.icon("share",a.localized(R.string.minimal_share_selected_101),()->DocumentActions.shareSelected(a,ids)));row.addView(a.icon("trash",a.localized(R.string.minimal_move_selected_to_trash_102),()->a.dialog().setTitle(a.localized(R.string.minimal_move_selected_documents_to_trash_103)).setNegativeButton(a.localized(R.string.minimal_cancel_26),null).setPositiveButton(a.localized(R.string.minimal_move_104),(d,w)->run(a,()->{for(String id:ids){Notebook n=TrashOperations.load(a,id);n.trashed=true;n.save(a.directory);}},()->clearSelection(a))).show()));}row.addView(a.icon("close",IconRegistry.label("X",a.localized(R.string.minimal_cancel_selection_105)),()->{clearSelection(a);a.fillLibrary();}));}a.libraryItems.addView(row);}
    static long itemCount(MainActivity a,Destination d){long count=0;for(Notebook n:a.libraryCache)if(!n.trashed&&n.project.equals(d.project)&&n.folder.equals(d.path))count++;for(String p:paths(a,d.project,a.libraryCache))if(FolderPaths.parent(p).equals(d.path))count++;return count;}
    static final class Payload{final Set<String> docs;final Set<Destination> folders;Payload(Set<String> docs,Set<Destination> folders){this.docs=new LinkedHashSet<>(docs);this.folders=new LinkedHashSet<>(folders);}}
    static boolean drag(MainActivity a,View v,Payload p){return v.startDragAndDrop(ClipData.newPlainText("INKORA","internal"),new View.DragShadowBuilder(v),p,0);}
    static void decorateDocument(MainActivity a,Notebook n,LinearLayout card){boolean selected=a.folderSelection.documents.contains(n.id);if(selected)a.rounded(card,a.design.accentSoft,a.design.accent,12);Design.Icon grip=a.icon(selected?"check":"more",selecting(a)?IconRegistry.label("SquareCheck",a.localized(R.string.minimal_select_document_106)):a.localized(R.string.minimal_hold_to_drag_document_107),()->{if(selecting(a))toggleDocument(a,n);else a.documentActions(n,card);});grip.setOnLongClickListener(v->drag(a,v,new Payload(selected?a.folderSelection.documents:Collections.singleton(n.id),selected?a.folderSelection.folders:Collections.emptySet())));card.addView(grip,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));}
}
