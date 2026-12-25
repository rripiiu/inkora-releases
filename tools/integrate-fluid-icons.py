"""Deterministic conversion of approved icon archive and semantic source assignments."""
import csv, io, re, zipfile, pathlib, collections, xml.etree.ElementTree as ET
root=pathlib.Path(__file__).resolve().parents[1]
archive=root.parent/'upload/INKORA-Icon-System-Concept.zip'
z=zipfile.ZipFile(archive)
res=root/'app/src/main/res/drawable'
src=root/'app/src/main/java/com/inkora/app'
prefix='inkora_icon_review_final/'
mapping=list(csv.DictReader(io.StringIO(z.read(prefix+'ICON-MAPPING.csv').decode('utf-8-sig'))))
def rid(s):return 'fluid_'+s.lower()
A='{http://schemas.android.com/apk/res/android}'
ET.register_namespace('android',A[1:-1])
def element(tag,attrs):return ET.Element(tag,{A+k:str(v) for k,v in attrs.items()})
def convert(node,parent,style):
    st=dict(style);st.update(node.attrib);tag=node.tag.split('}')[-1]
    transform=node.get('transform')
    if transform:
        if transform=='translate(24 0) scale(-1 1)':group=element('group',{'translateX':24,'scaleX':-1})
        elif transform=='rotate(-14 11.5 12)':group=element('group',{'rotation':-14,'pivotX':11.5,'pivotY':12})
        else:raise ValueError(transform)
        parent.append(group);parent=group
    if tag in ('svg','g'):
        for child in node:convert(child,parent,st)
        return
    f=lambda k,default=0:float(node.get(k,default))
    if tag=='path':d=node.get('d')
    elif tag=='line':d=f'M{f("x1")} {f("y1")}L{f("x2")} {f("y2")}'
    elif tag in ('circle','ellipse'):
        x,y=f('cx'),f('cy');rx=f('r') if tag=='circle' else f('rx');ry=rx if tag=='circle' else f('ry')
        d=f'M{x-rx} {y}a{rx} {ry} 0 1 0 {2*rx} 0a{rx} {ry} 0 1 0 {-2*rx} 0Z'
    elif tag=='rect':
        x,y,w,h=f('x'),f('y'),f('width'),f('height');rx=min(f('rx'),w/2);ry=min(f('ry',rx),h/2)
        if rx and ry:d=f'M{x+rx} {y}H{x+w-rx}Q{x+w} {y} {x+w} {y+ry}V{y+h-ry}Q{x+w} {y+h} {x+w-rx} {y+h}H{x+rx}Q{x} {y+h} {x} {y+h-ry}V{y+ry}Q{x} {y} {x+rx} {y}Z'
        else:d=f'M{x} {y}H{x+w}V{y+h}H{x}Z'
    else:raise ValueError(tag)
    attrs={'pathData':d,'fillColor':'#00000000' if st.get('fill','none')=='none' else '#FFFFFFFF'}
    if st.get('stroke','none')!='none':attrs.update(strokeColor='#FFFFFFFF',strokeWidth=st.get('stroke-width','1.65'),strokeLineCap='round',strokeLineJoin='round')
    parent.append(element('path',attrs))
vectors=set()
for name in z.namelist():
    if not name.startswith(prefix+'vectors/') or not name.endswith('.svg'):continue
    key=pathlib.Path(name).stem;vectors.add(key)
    doc=element('vector',{'width':'24dp','height':'24dp','viewportWidth':24,'viewportHeight':24})
    convert(ET.fromstring(z.read(name)),doc,{})
    (res/(rid(key)+'.xml')).write_text(ET.tostring(doc,encoding='unicode'))
assert len(vectors)==243
assert all(r['Vector ID'] in vectors for r in mapping)
(root/'FLUID-ICONS-LICENSE.txt').write_bytes(z.read(prefix+'LUCIDE-LICENSE.txt'))
(root/'ICON-MAPPING-REFERENCE.csv').write_bytes(z.read(prefix+'ICON-MAPPING.csv'))
aliases={
'copy':'Copy','paste':'ClipboardPaste','rotate':'RotateCw','eyedropper':'Pipette','mic':'Mic','infinite':'Infinity','gesture':'SmartGestures','math':'SquareRadical','recognize':'ScanText','ballpoint':'PenBall','fountain':'PenFountain','gel':'PenGel','fine':'PenFine','technical':'PenTechnical','graphite':'PenGraphite','mechanical':'PenMechanical','brush':'PenBrush','calligraphy':'PenCalligraphy','reed':'PenArabic','marker':'PenMarker','felt':'PenFelt','neon':'PenNeon','dashed':'PenDashed','dotted':'PenDotted','watercolor':'Droplets','charcoal':'PenCharcoal','chalk':'PenChalk','laser':'PenLaser','shape':'Shapes','study':'GraduationCap','camera':'Camera','clipboard':'ClipboardPaste','image':'ImagePlus','text':'Type','lasso':'Lasso','palette':'Palette','tools':'ToolCenter','grip':'GripVertical','collapse':'ChevronsDown','folderSolid':'Folder','home':'House','book':'NotebookText','pdf':'FileText','tabClose':'X','play':'Play','pause':'Pause','stop':'Square','reset':'ListRestart','close':'X','check':'Check','folder':'Folder','star':'Star','clock':'Timer','search':'Search','plus':'Plus','download':'FileDown','width':'Thickness','more':'Ellipsis','back':'ChevronLeft','next':'ChevronRight','lock':'Lock','unlock':'LockOpen','pen':'PenTool','pencil':'PenGraphite','highlight':'Highlighter','eraser':'Eraser','undo':'UndoArc','redo':'RedoArc','split':'SplitTwo','grid':'LayoutGrid','list':'LayoutList','share':'Share2','tape':'StudyTape','reference':'SmartReference','elements':'ElementsStudio','link':'Link','trash':'Trash2','settings':'Settings','fit':'FitPage','calculator':'Calculator','paper':'FileSliders','sun':'Sun'
}
assert all(v in vectors for v in aliases.values())
rows={r['Action'].casefold():r['Vector ID'] for r in mapping}
extra={'Open':'OpenDocument','Pin':'Pin','Unpin':'PinOff','Delete':'Trash2','Create flashcard from page':'FlashcardAdd','Actual size (100%)':'ActualSize','Maximize active panel':'Maximize2','Close active panel':'PanelRightClose','Horizontal / vertical split':'SplitStack','Replace first document':'FileSymlink','Replace second document':'FileSymlink','Close first document':'FileX','Close second document':'FileX','50 / 50':'SplitRatio','60 / 40':'SplitRatio','70 / 30':'SplitRatio','Toggle active panel':'Maximize2','Move earlier':'ArrowUp','Move later':'ArrowDown','Enlarge 125%':'Expand','Replay selected':'InkReplay','Convert to Text':'ScanText','Done':'Check','Cancel':'X','Apply':'Check','Save':'Save','Reset':'ListRestart','Restart':'ListRestart','Export editable archive':'FileArchive','Open in Split View':'SplitTwo','Import INKORA notebook':'BookDown','Open Split View':'OpenTwo','System':'Monitor','Balanced':'Scale','Battery Saver':'BatteryLow','High Performance':'Zap','Low Memory':'MemoryStick','Zoom':'ZoomIn','Rotation':'RotateCanvas','Rectangle':'SquareDashed','Touch: write with finger':'Hand','Touch: scroll pages':'PageScroll','Crop':'Crop','Felt tip':'PenFelt','Neon':'PenNeon','Dashed':'PenDashed','Dotted':'PenDotted','Pen library':'PenTool','More tools':'ToolCenter','Tool Center':'ToolCenter','Tools':'ToolCenter','Write':'PenTool','Insert':'Plus','Study':'GraduationCap','Edit':'SquarePen','View':'ViewOptions','Writing':'PenLine','PDF':'FileText','Motion':'MotionReduced','Rename recording':'FilePenLine','Remove recording from notebook':'Trash2','Play lecture':'LectureReplay','Record lecture':'Mic','Start':'Play','Resume':'Play','Stop':'Square','Close playback':'X','Quick note':'NotebookPen','Add text box':'TextCursorInput','+ Add text box':'TextCursorInput','Paste copied ink':'ClipboardPaste','Exit selection':'X','Smart shapes':'Shapes','Select existing image':'Images','Image options':'Images','Folder appearance':'FolderCog','Grid':'LayoutGrid','List':'LayoutList','Search':'Search','Import PDF':'FileDown','Export':'FileUp','Import':'FileDown','Select':'SquareCheck','Remove':'Trash2','Duplicate palette':'CopyPlus','Rename palette':'FilePenLine','Delete palette':'Trash2','Duplicate collection':'CopyPlus','Rename collection':'FolderCog','Delete collection':'Trash2','Open link':'ExternalLink','Copy link':'Copy','Open source':'ExternalLink','Copy text':'Copy','Insert editable text':'Type','Replace ink':'ScanText','Graph':'ChartSpline','Solve':'Equal','Insert result':'FilePlus','Minimap':'Map','Home position':'LocateFixed','Fit all content':'Scan','Sort by':'ArrowDownAZ','Sort documents':'ArrowDownAZ','Sort folders':'ArrowDownAZ','Show or hide writing tools':'ToolbarVisibility','Toolbar settings':'SlidersHorizontal','Select items':'SquareCheck','Close tab':'X','Open another document':'AppWindow'}
rows.update({k.casefold():v for k,v in extra.items()})
assert all(v in vectors for v in rows.values())
pattern=re.compile(r'(?<![\w.])(?:[\w]+\.)?(?:tr|t)\("([^"\\]*)","([^"\\]*)"\)')
inventory=[]
for file in sorted(src.glob('*.java')):
    if file.name in ('IconRegistry.java','Design.java'):continue
    s=file.read_text()
    def tagged(m):
        en,ar=m.groups();key=rows.get(en.casefold())
        inventory.append((file.name,s.count('\n',0,m.start())+1,en,ar,key or '', 'explicit' if key else 'unmapped label (may be explanatory text)'))
        return f'IconRegistry.label("{key}",{m.group()})' if key else m.group()
    changed=pattern.sub(tagged,s)
    if changed!=s:file.write_text(changed)
    for m in re.finditer(r'(?:icon\(|new Design\.Icon\([^,]+,)"([^"]+)"',s):
        k=m.group(1);inventory.append((file.name,s.count('\n',0,m.start())+1,k,'',aliases.get(k,k if k in vectors else ''),'direct icon'))
with (root/'ICON-INVENTORY-0.9.14.csv').open('w',newline='') as f:
    w=csv.writer(f);w.writerow(['Source','Original line','English or key','Arabic','Vector ID','Assignment']);w.writerows(inventory)
lines='\n'.join('        aliases.put("%s","%s");'%(k,v) for k,v in aliases.items())
(src/'IconRegistry.java').write_text('''package com.inkora.app;
import android.content.Context;
import android.graphics.drawable.Drawable;
import java.util.*;
/** Stable IDs supplied by the calling action, never inferred from translated words. */
final class IconRegistry {
    private static final Map<String,String> aliases=new HashMap<>();
    private static final Map<String,String> labels=new HashMap<>();
    private static final IdentityHashMap<String,String> semantics=new IdentityHashMap<>();
    private static final Map<String,Integer> resources=new HashMap<>();
    static {
'''+lines+'''
    }
    static synchronized String label(String id,String text){String key=id+"\\u0000"+text;String token=labels.get(key);if(token==null){token=new String(text);labels.put(key,token);semantics.put(token,id);}return token;}
    static synchronized String semantic(String label){return semantics.get(label);}
    static String vector(String key){String mapped=aliases.get(key);return mapped==null?key:mapped;}
    static Drawable drawable(Context c,String key){if(key==null)return null;String id=vector(key);Integer resource=resources.get(id);if(resource==null){resource=c.getResources().getIdentifier("fluid_"+id.toLowerCase(Locale.ROOT),"drawable",c.getPackageName());resources.put(id,resource);}return resource==0?null:c.getDrawable(resource).mutate();}
    static boolean destructive(String id){return "Trash2".equals(id)||"TrashPermanent".equals(id)||"FileX".equals(id);}
}
''')
print(f'Converted {len(vectors)} vectors; {sum(1 for r in inventory if r[5]=="explicit")} explicit labeled usages, {len(inventory)} inventory entries')
