"""Deterministic original small raster covers. No runtime textures or proprietary assets."""
from PIL import Image, ImageDraw
from pathlib import Path
import math, random

OUT = Path(__file__).resolve().parents[1] / "app/src/main/res/drawable-nodpi"
OUT.mkdir(parents=True, exist_ok=True)
W,H=360,480
palette=["#182c49","#562e3b","#213d36","#34363e","#e6d9c3","#48617a",
         "#17283e","#44252c","#193b34","#2a2940","#26354e","#352d39",
         "#2a463d","#23314c","#513643","#21363d","#473d32","#224053",
         "#c1c8c6","#b9c8dc","#d8c2a2","#6e8895","#d5cbb8","#27384a",
         "#a3a79c","#c2b6a8","#4f6e7a","#374d57","#b5a38d","#6d7770",
         "#5b4148","#273a50","#8e9aab","#d1c6b3","#38504a","#948c82"]
def rgb(s):return tuple(int(s[i:i+2],16) for i in (1,3,5))
def mix(a,b,t):return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
def line(draw,pts,fill,width=2):draw.line(pts,fill=fill,width=width,joint="curve")
for i,color in enumerate(palette):
    rnd=random.Random(9600+i);base=rgb(color);gold=(209,179,113);ivory=(229,221,203)
    img=Image.new("RGB",(W,H),base);pix=img.load()
    # Fine fabric or paper grain, baked into the asset.
    for y in range(H):
        for x in range(W):
            n=rnd.randint(-4,4)
            if i>=28:n+=((x%3==0)-(y%3==0))*2
            pix[x,y]=tuple(max(0,min(255,v+n)) for v in base)
    d=ImageDraw.Draw(img)
    d.rectangle((0,0,22,H),fill=mix(base,(0,0,0),.20));d.line((23,0,23,H),fill=mix(base,(255,255,255),.17),width=2)
    d.line((29,0,29,H),fill=mix(base,(0,0,0),.10),width=1)
    if i<6:
        # Classic clothbound editions, restrained blind embossing.
        edge=mix(base,gold,.40);d.rounded_rectangle((44,24,W-20,H-24),radius=9,outline=edge,width=1)
        d.line((122,H-85,255,H-85),fill=edge,width=2)
    elif i<18:
        theme=(i-6)%4
        if theme in (0,1):
            cx=252 if i%2==0 else 105;cy=94;rad=27
            d.ellipse((cx-rad,cy-rad,cx+rad,cy+rad),fill=gold)
            if theme==1:d.ellipse((cx-rad+13,cy-rad-8,cx+rad+13,cy+rad-8),fill=base)
            for j in range(24):
                x=rnd.randint(46,W-18);y=rnd.randint(35,250);r=rnd.choice([1,1,2]);d.line((x-r,y,x+r,y),fill=gold);d.line((x,y-r,x,y+r),fill=gold)
            for k in range(4):
                points=[(30,338+k*25),(62,319+k*16),(95,330+k*16),(150,216+k*32),(184,276+k*18),(211,250+k*24),(258,303+k*17),(305,271+k*21),(W,333+k*18)]
                line(d,points,mix(gold,base,.12*k),2 if k==0 else 1)
                if k==0:
                    line(d,[(150,216),(143,261),(160,252),(151,276),(174,265)],gold,1)
                    line(d,[(211,250),(205,283),(222,276)],gold,1)
            for j in range(7):
                x=45+j*19;top=H-rnd.randint(75,120);line(d,[(x,top),(x,H-13)],gold,1)
                for k in range(4,35,7):
                    line(d,[(x-k/2,top+k+12),(x,top+k),(x+k/2,top+k+12)],gold,1)
        elif theme==2:
            # Botanical gold branches, individually composed.
            orient=1 if i%2 else -1;origin=(W-35 if orient==1 else 42,48)
            pts=[(origin[0]-orient*j*14,origin[1]+j*18) for j in range(12)]
            line(d,pts,gold,2)
            for j,(x,y) in enumerate(pts[1:]):
                side=1 if j%2 else -1;ex=x+side*(30+j%3*7);ey=y-16
                line(d,[(x,y),(ex,ey)],gold,1)
                d.ellipse((ex-10,ey-17,ex+10,ey+8),outline=gold,width=2)
                line(d,[(ex,ey-17),(ex,ey+8)],gold,1)
            for j in range(3):
                line(d,[(30,390+j*18),(108,336+j*18),(185,405+j*10),(245,369+j*13),(W,433+j*8)],gold,1)
        else:
            # Celestial orbital plate.
            cx,cy=190,260
            for r in (43,72,106,137):d.ellipse((cx-r,cy-r,cx+r,cy+r),outline=mix(gold,base,.18),width=1)
            for k in range(13):
                angle=k*math.pi*2/13;x=cx+106*math.cos(angle);y=cy+106*math.sin(angle);d.ellipse((x-3,y-3,x+3,y+3),fill=gold)
            d.ellipse((cx-15,cy-15,cx+15,cy+15),fill=gold)
    elif i<28:
        # Editorial, architectural and abstract compositions.
        light=mix(base,ivory,.66);dark=mix(base,(20,29,44),.34);accent=mix(base,(173,132,83),.55)
        if i%3==0:
            d.polygon([(30,0),(W,0),(W,230),(30,420)],fill=light);d.polygon([(30,420),(W,230),(W,H),(30,H)],fill=dark)
            for x in range(55,350,26):line(d,[(x,260),(W-20,420)],accent,1)
        elif i%3==1:
            d.rectangle((46,265,W-20,H-20),fill=dark);d.ellipse((85,85,305,305),fill=light);d.rectangle((195,100,W-20,300),fill=accent)
        else:
            for k in range(4):
                x=45+k*66;y=100+(k%2)*46;d.rectangle((x,y,x+50,H-35),outline=light,width=2);d.line((x,y,x+50,H-35),fill=accent,width=2)
    else:
        # Textile / matte leather / textured paper, quiet accent stamp.
        border=mix(base,ivory,.24);d.rounded_rectangle((43,24,W-19,H-23),radius=11,outline=border,width=1)
        for j in range(6):d.line((70,335+j*9,290,335+j*9),fill=mix(base,ivory,.18),width=1)
    img.quantize(colors=96,method=Image.Quantize.MEDIANCUT).save(OUT/f"midnight_cover_{i+1:02d}.png",optimize=True)
