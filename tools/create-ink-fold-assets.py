"""Package the approved Ink Fold raster into Android launcher layers."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageOps
root=Path(__file__).resolve().parents[1]
res=root/'app/src/main/res'
source=root.parent/'upload/file_00000000cb2082079853c3417cca1b78.png'
im=Image.open(source).convert('RGBA')
assert im.size==(1254,1254)
out=res/'drawable-nodpi';out.mkdir(exist_ok=True)
# Retain the original approved artwork for legacy launchers and store presentation.
im.resize((512,512),Image.Resampling.LANCZOS).save(root/'INK-FOLD-STORE-512.png')
im.save(root/'INK-FOLD-REFERENCE.png')
im.resize((192,192),Image.Resampling.LANCZOS).save(out/'ink_fold_legacy.png')
# The central paper/nib silhouette is isolated from the surrounding rounded tile.
# Coordinates are traced from the supplied image; original material pixels stay intact.
pts=[]
def move(x,y):pts.append((x,y))
def curve(x1,y1,x2,y2,x3,y3):
    x0,y0=pts[-1]
    for i in range(1,65):
        t=i/64;u=1-t
        pts.append((u**3*x0+3*u*u*t*x1+3*u*t*t*x2+t**3*x3,u**3*y0+3*u*u*t*y1+3*u*t*t*y2+t**3*y3))
move(255,815);curve(255,715,255,620,255,536);curve(252,445,300,414,371,378)
curve(500,308,639,241,702,210);curve(757,180,799,207,838,232)
curve(921,283,965,312,968,399);curve(969,546,968,694,968,845)
curve(964,905,941,944,912,968);move(889,991);move(835,1028)
curve(788,1069,750,1095,696,1094);curve(663,1093,633,1078,599,1062)
curve(514,1022,427,982,336,940);curve(282,913,255,873,255,815)
mask=Image.new('L',im.size,0);ImageDraw.Draw(mask).polygon(pts,fill=255)
mark=im.copy();mark.putalpha(mask);mark=mark.crop((250,192,975,1099))
size=512;target=306
mark.thumbnail((target,target),Image.Resampling.LANCZOS)
fg=Image.new('RGBA',(size,size));fg.alpha_composite(mark,((size-mark.width)//2,(size-mark.height)//2));fg.save(out/'ink_fold_foreground.png')
# Monochrome themed icon uses the visible folded paper and the light nib detail,
# with dark portions becoming negative space.
lum=ImageOps.grayscale(mark);mono_alpha=lum.point(lambda v:0 if v<65 else min(255,(v-65)*5))
from PIL import ImageChops
mono_alpha=ImageChops.multiply(mono_alpha,mark.getchannel('A'))
mono=Image.new('RGBA',mark.size,(255,255,255,0));mono.putalpha(mono_alpha)
m=Image.new('RGBA',(size,size));m.alpha_composite(mono,((size-mono.width)//2,(size-mono.height)//2));m.save(out/'ink_fold_mono.png')
