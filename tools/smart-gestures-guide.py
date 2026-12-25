from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor
from reportlab.lib.pagesizes import A4
from pathlib import Path

out=Path(__file__).resolve().parents[2]/'SMART-GESTURES-GUIDE.pdf'
c=canvas.Canvas(str(out),pagesize=A4)
W,H=A4
def head(page,title,subtitle):
    c.setFillColor(HexColor('#08090B'));c.rect(0,0,W,H,fill=1,stroke=0)
    c.setFillColor(HexColor('#55C6F5'));c.setFont('Helvetica-Bold',12);c.drawString(40,H-42,'INKORA  /  0.9.15')
    c.setFillColor(HexColor('#F5F5F7'));c.setFont('Helvetica-Bold',25);c.drawString(40,H-78,title)
    c.setFillColor(HexColor('#A1A7B0'));c.setFont('Helvetica',11);c.drawString(40,H-100,subtitle)
    c.drawString(40,27,'SMART INK & CONTINUOUS GESTURES');c.drawRightString(W-40,27,str(page))
def row(y,name,description,tag):
    c.setFillColor(HexColor('#17191E'));c.roundRect(40,y-58,W-80,59,10,fill=1,stroke=0)
    c.setFillColor(HexColor('#F5F5F7'));c.setFont('Helvetica-Bold',13);c.drawString(52,y-17,name)
    c.setFillColor(HexColor('#55C6F5'));c.setFont('Helvetica',9);c.drawRightString(W-52,y-17,tag)
    c.setFillColor(HexColor('#A1A7B0'));c.setFont('Helvetica',10);c.drawString(52,y-36,description)
head(1,'Write naturally. Edit with your pen.','Enable once; use the same pen and settings throughout your notes.')
rows=[('Enable / disable','Hold still for 600 ms, drag to Smart Gestures, release.','RADIAL'),('Scribble to Erase','Scratch back and forth across existing ink; tap Undo if needed.','DEFAULT'),('Circle to Select','Draw a large closed oval around ink; hold at the endpoint.','DEFAULT'),('Smart Move','Drag inside the selected ink; write outside to clear selection.','DEFAULT'),('Smart Underline','Draw beneath existing ink and hold at the endpoint.','DEFAULT'),('Smart Arrow','Draw shaft, wing, retrace to tip, second wing; hold.','DEFAULT'),('Frame to Highlight','Enable in Studio, frame ink and hold at the endpoint.','OPT-IN'),('Gesture Studio','Settings > Stylus > Gesture Studio; use Practice before real notes.','SETTINGS')]
for i,(n,d,t) in enumerate(rows):row(H-130-i*74,n,d,t)
c.showPage();head(2,'Advanced gestures','Enable these individually. Intentional endpoint holds are required.')
rows=[('Insert Space','Vertical mark in a gap between words; direction inferred from ink order.','OPT-IN'),('Join Words','Draw a U-shaped connecting mark beneath adjacent groups.','OPT-IN'),('Insert Line','Vertical mark between lines; shifts following ink only if safe.','OPT-IN'),('Smart Bracket','Draw a narrow bracket alongside nearby writing; hold.','OPT-IN'),('Gesture Undo / Redo','Held curved arrow left / right; enable carefully to avoid ambiguity.','OPT-IN'),('Quick Bookmark','Draw a small five-point star near a page margin; hold.','OPT-IN'),('Quick Duplicate / Flashcard','Select ink, draw a continuous cross or F just outside it; hold.','OPT-IN'),('Double Underline','After a held underline, draw and hold a nearby parallel underline.','OPT-IN')]
for i,(n,d,t) in enumerate(rows):row(H-130-i*74,n,d,t)
c.showPage();head(3,'Safety and verification','Use the live practice canvas to learn the gesture patterns.')
rows=[('Ordinary ink','Unrecognized gestures stay as ink; use Undo if an action is unintended.','SAFETY'),('Persistence','The master switch stays on until you switch it off.','STATE'),('PDF and boards','Spacing and line rearrangement are restricted to ordinary notebooks.','SCOPE'),('Direction','Spacing depends on recorded ink order, not your interface language.','LIMIT'),('Animated previews','Choose an example in Gesture Studio and play its native animation.','STUDIO'),('Device testing','Synthetic tests and signed build verified; device testing is pending.','QA'),('Before upgrading','Back up notebooks and install over 0.9.14, without uninstalling.','UPGRADE')]
for i,(n,d,t) in enumerate(rows):row(H-130-i*74,n,d,t)
c.save()
