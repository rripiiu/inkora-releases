"""Generate deterministic practice-only assets for the continuous editor benchmark."""
import hashlib
import json
import math
import random
import struct
import sys
import zlib
from pathlib import Path

out = Path(sys.argv[1])
out.mkdir(parents=True, exist_ok=True)

def png_chunk(name, data):
    return (struct.pack(">I", len(data)) + name + data
            + struct.pack(">I", zlib.crc32(name + data)))

def make_image(index):
    # Smooth background, high-frequency detail, and distinct appearance from each page.
    width, height = 1440, 960
    data = bytearray()
    for y in range(height):
        data.append(0)
        for x in range(width):
            shade = (x // 43 + y // 49 + index) % 3 * 16
            data.extend(((x // 9 + shade + index * 17) % 200 + 36,
                         (y // 7 + shade * 2) % 200 + 36,
                         (95 + (x + y) // 24 + shade) % 200 + 36))
    image = (b"\x89PNG\r\n\x1a\n"
             + png_chunk(b"IHDR", struct.pack(">2I5B", width, height, 8, 2, 0, 0, 0))
             + png_chunk(b"IDAT", zlib.compress(data, 3)) + png_chunk(b"IEND", b""))
    hash_id = hashlib.sha256(image).hexdigest()
    (out / ("image-" + hash_id + ".bin")).write_bytes(image)
    return hash_id

def stroke(points, color=0xff212846, width=2.7, brush=0, engine=3, shape=""):
    return dict(points=points, color=color, size=width, brush=brush,
                engine=engine, shape=shape, smoothing=.45)

rng = random.Random(25)
art = [make_image(i) for i in range(4)]
pages, images = [], {}
for page in range(24):
    strokes = []
    if page % 6:
        for line in range(36):
            for word in range(5):
                x = 42 + word * 142 + rng.randrange(16)
                y = 45 + line * 28
                points = [[round(x + i * 2.1, 2),
                           round(y + math.sin(i * .56) * (3 + i % 5)
                                 + math.sin(i * 1.21) * 5, 2),
                           round(.4 + .4 * math.sin(i * .22)**2, 2), i * 8]
                          for i in range(52)]
                strokes.append(stroke(points, 0xff203056 if word % 2 else 0xff231a2a))
        for line in range(6):
            y = 103 + 154 * line
            points = [[95, y, .6, 0], [653, y, .6, 200]]
            strokes.append(stroke(points, 0x78ffc52b, 16, 2, 1))
        for k in range(3):
            points = [[450 + k * 39, 335 + k * 55, .6, 0],
                      [660, 362 + k * 55, .6, 100],
                      [560 + k * 10, 435 + k * 55, .6, 200],
                      [450 + k * 39, 335 + k * 55, .6, 300]]
            strokes.append(stroke(points, 0xff007f57, 4, shape="triangle"))
    if page % 3 == 2:
        images[str(page)] = [dict(id=f"attachment-{page}", asset=art[(page // 3) % 4],
                                  sw=1440, sh=960, x=402, y=524, w=482, h=322,
                                  angle=0.0, opacity=1.0, l=0.0, t=0.0, r=1.0, b=1.0,
                                  locked=False, ratio=True)]
    pages.append(strokes)

book = dict(id="scrollbench", title="Scroll benchmark", version=2, template=2,
            paper=-1, paperMode=1, fitted=True, viewW=1280, viewH=800,
            paperWidth=800, paperHeight=1100, viewport=[1.04, 224, -440, 0, 0, 0],
            adaptive=False, pages=pages, imageObjects=images)
(out / "scrollbench.json").write_text(json.dumps(book, separators=(",", ":")), encoding="utf-8")
