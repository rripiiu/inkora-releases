"""Explicit action synonyms found during the source audit (not runtime matching)."""
from pathlib import Path
import csv, re

root = Path(__file__).resolve().parents[1]
groups = {
 'FilePenLine': ['Rename document','Edit details'], 'FolderCog':['Rename folder','Folder details'],
 'FolderInput':['Move folder','Move to','Move selected','Destination folder','Browse folders'],
 'FileUp':['Export document','Export canvas','All content PDF','Current page PDF','Selected or visible region PDF'],
 'ImageUp':['All content PNG','Selected or visible region PNG'], 'FileDown':['Import palettes'],
 'ArchiveRestore':['Restore selected','Restore all','Restore folder','Restore workspace'],
 'TrashPermanent':['Empty Trash','Delete permanently?','Delete folder permanently?'], 'Trash2':['Delete selected','Move folder to trash'],
 'X':['Cancel crop','Cancel selection','Close creation menu'], 'Crop':['Reset crop','Nondestructive crop'],
 'DatabaseBackup':['Back up workspace','Back up all palettes'], 'Copy':['Copy result','Copy report','Copy to custom collection'],
 'ClipboardPaste':['Paste copied link','Paste copied reference'], 'SmartReference':['Capture editable region','Open source note'],
 'Share2':['Share document','Share palette'], 'Star':['Favorite','Favorite / unfavorite','Toggle favorite','Favorite pen','Save current to favorites'],
 'Pin':['Pin color','Pin to slot','Pin first three colors'], 'PinOff':['Unpin toolbar tool'],
 'ToolbarOrder':['Finish reorder','Reorder visible tools','Reorder colors (drag)'], 'ToolbarPosition':['Move toolbar','Toolbar at bottom'],
 'ToolbarCompact':['Expanded toolbar','Expand writing tools; drag to move','Expand tools or drag'], 'ToolbarVisibility':['Toggle sidebar'],
 'SmartGestures':['Enter Gesture Mode','Gesture settings','Exit Gesture Mode'], 'QuickRadial':['Customize shortcuts','Creative tool shortcut','Creative toolbar shortcut'],
 'Eye':['Reveal page','Reveal document','Show complete ink','Show cover title','Show favorite pens'], 'EyeOff':['Conceal page','Conceal document'],
 'FlashcardAdd':['New flashcard'], 'Flashcard':['Flashcard','Flashcard decks'], 'StudyTape':['Reveal / conceal','Tape style'], 'TapeReview':['Review now'],
 'Calculator':['Calculate','Scientific calculator'], 'History':['Calculation history','Clear history'], 'ChartSpline':['Insert graph','Function graph'],
 'SquareRadical':['Math Studio'], 'InkReplay':['Replay synchronized ink'], 'LectureReplay':['Lecture recording'], 'Mic':['Record','Name recording'],
 'Play':['Continue','Continue studying','Pause or resume'], 'FastForward':['Rewind or fast forward'], 'Timer':['Start next session'],
 'Lasso':['Lasso','Select ink','Selection'], 'Eraser':['Eraser','Eraser settings','Erase'], 'EraserHighlighter':['Highlighter only'], 'EraserWhole':['Whole stroke','Stroke eraser'],
 'RotateCw':['Rotate','Rotate 90°'], 'MoveHorizontal':['Flip H'], 'MoveVertical':['Flip V'], 'ArrowUp':['Move up'], 'ArrowDown':['Move down'],
 'Lock':['Lock','Lock canvas','Canvas locks'], 'LockOpen':['Unlock','Unlock aspect ratio'], 'Proportions':['Aspect ratio'],
 'OpenTwo':['Open beside','Open beside current document','Open beside on left','Open beside on right'], 'SplitTwo':['Restore previous split'],
 'TabStack':['Open tabs'], 'PageNavigation':['Page navigator'], 'ChevronLeft':['Previous page','Back to projects'], 'ChevronRight':['Next page'],
 'PageScroll':['Continuous pages'], 'FileSliders':['PDF appearance','Notebook appearance','Paper tone'],
 'Magnification':[], 'Minimize2':['Exit full screen'], 'InputMode':['Stylus & touch','Normal input mode','Finger drawing','Touch scroll mode'],
 'Pipette':['Finger hold eyedropper','Extract from image','Sample'], 'Palette':['Edit color','Document palette','Palettes'],
 'Save':['Save color','Save color to palette','Save sampled color','Save to palette'], 'RefreshCw':['Reset pen settings'],
 'HandwritingSearch':['Save to handwriting search','Search recognized ink','Handwriting matches'], 'ScanText':['Handwriting','Arabic handwriting'],
 'Search':['Search documents or folders','Search elements','Search notebooks','Search your library'], 'FolderSearch':['Select folder'],
 'Languages':['App language','Left to right','Right to left','Right-to-left'], 'Gauge':['Performance profile','Hardware diagnostics'],
 'PenTool':['Change instrument','Active pen'], 'Thickness':['Thickness','Stroke thickness','Quick thickness'], 'PinnedColors':['Quick colors','Pinned color '],
 'NotebookText':['Notebook'], 'Infinity':['New Infinite Canvas','Board'], 'Type':['Text box','Text editor'],
 'GraduationCap':['Open Study Hub'], 'Ellipsis':['Document options','Folder options','Library options','Trash options','Selection options','Pane controls','Options','Project options','More'],
}
mapping = {label: vector for vector, labels in groups.items() for label in labels}
vectors = {p.stem[6:] for p in (root/'app/src/main/res/drawable').glob('fluid_*.xml')}
assert all(v.lower() in vectors for v in mapping.values())
pattern = re.compile(r'(?:(?:a|this)\.)?(?:tr|t)\("([^"\\]*)","([^"\\]*)"\)')
counts=0
for p in (root/'app/src/main/java/com/inkora/app').glob('*.java'):
    s=p.read_text()
    def tag(m):
        global counts
        if re.search(r'IconRegistry\.label\("[A-Za-z0-9]+",$',s[max(0,m.start()-80):m.start()]): return m.group()
        v=mapping.get(m[1]);
        if not v:return m.group()
        counts+=1
        return f'IconRegistry.label("{v}",{m.group()})'
    new=pattern.sub(tag,s)
    if new!=s:p.write_text(new)
p=root/'ICON-INVENTORY-0.9.14.csv'
with p.open() as f: rows=list(csv.DictReader(f))
for row in rows:
    if row['Assignment'].startswith('unmapped') and row['English or key'] in mapping:
        row['Vector ID']=mapping[row['English or key']];row['Assignment']='explicit audit refinement'
with p.open('w',newline='') as f:
    w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
print('Additional explicitly tagged source sites:',counts)
