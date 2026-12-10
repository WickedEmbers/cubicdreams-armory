"""Draws all CubicDreams - Armory textures (original pixel art, "jagged bark" look):
item icons, worn-armour layers and the shield model texture.
Usage: python3 make_textures.py <assets/cubicdreams_armory/textures folder>
Icon grid key: . empty, O outline, B bark (patterned), T twine light, t twine shadow (twine is only used on the shield)."""
import os, sys
from PIL import Image

BARK = [(46, 34, 22), (70, 52, 34), (94, 72, 48), (122, 96, 64)]   # furrow, dark, mid, ridge
OUT = (30, 22, 14)
TWINE = [(196, 172, 120), (150, 130, 90)]

def h(x, y, n=0):  # small deterministic noise, so the art is the same on every run
    return ((x * 73856093) ^ (y * 19349663) ^ (n * 83492791)) & 0xff

def bark(x, y):
    """Vertical bark ridges with furrows that wander a little."""
    col = (x + (h(0, y // 3, x // 3) % 2)) % 4
    if col == 0: return BARK[0]
    if col == 3 and h(x, y) % 3: return BARK[3]
    return BARK[2] if h(x, y, 1) % 4 else BARK[1]

ICONS = {
"wooden_helmet": """
................
................
....O.O..O.O....
...OBOBOOBOBO...
..OBBBBBBBBBBO..
..OBBBBBBBBBBO..
..OBBBBBBBBBBO..
..OBBO....OBBO..
..OBO......OBO..
..OBO......OBO..
...O........O...
................
................
................
................
................
""",
"wooden_chestplate": """
................
..OOOO....OOOO..
.OBBBBOOOOOBBBBO
.OBBBBBBBBBBBBBO
.OBBBOBBBBBOBBBO
.O.O.OBBBBBO.O.O
.....OBBBBBO....
.....OBBBBBO....
.....OBBBBBO....
.....OBBBBBO....
.....OBBBBBO....
.....OBBBBBO....
.....OBOBOBO....
......O.O.O.....
................
................
""",
"wooden_leggings": """
................
................
...OOOOOOOOOO...
...OBBBBBBBBO...
...OBBBBBBBBO...
...OBBBOOBBBO...
...OBBO..OBBO...
...OBBO..OBBO...
...OBBO..OBBO...
...OBBO..OBBO...
...OBBO..OBBO...
...OBOO..OBOO...
....O......O....
................
................
................
""",
"wooden_boots": """
................
................
................
................
................
...OOOO..OOOO...
...OBBO..OBBO...
...OBBO..OBBO...
...OBBO..OBBO...
..OBBBO..OBBBO..
..OBBBO..OBBBO..
..OBOBO..OBOBO..
...O.O....O.O...
................
................
................
""",
}

def icon(g):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(g.strip("\n").split("\n")):
        assert len(row) == 16, row
        for x, ch in enumerate(row):
            c = {"O": OUT, "T": TWINE[0], "t": TWINE[1]}.get(ch) or (bark(x, y) if ch == "B" else None)
            if c: img.putpixel((x, y), c + (255,))
    return img

def box_faces(u, v, w, hh, d):
    """Minecraft box UV layout: yields (face, x0, y0, width, height)."""
    yield "top", u + d, v, w, d
    yield "bottom", u + d + w, v, w, d
    yield "right", u, v + d, d, hh
    yield "front", u + d, v + d, w, hh
    yield "left", u + d + w, v + d, d, hh
    yield "back", u + d + w + d, v + d, w, hh

def paint(img, u, v, w, hh, d, rows=None, faces=None, twine=(), jag_bottom=True):
    """Bark over a box's UV area. rows=(first, last) limits the side rows; the last row gets jagged (every other pixel left open)."""
    for face, x0, y0, fw, fh in box_faces(u, v, w, hh, d):
        if faces and face not in faces: continue
        side = face not in ("top", "bottom")
        first, last = rows if (side and rows) else (0, fh - 1)
        for yy in range(fh):
            if side and not (first <= yy <= last): continue
            for xx in range(fw):
                gx, gy = x0 + xx, y0 + yy
                if side and jag_bottom and yy == last and (xx + h(gx, gy) % 2) % 2: continue   # jagged lower edge
                c = bark(gx, gy)
                if side and yy == last: c = BARK[0]
                if side and yy in twine: c = TWINE[xx % 2]
                img.putpixel((gx, gy), c + (255,))

def armor_layers():
    l1 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    l2 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    # Layer 1: helmet (head box 8x8x8 at 0,0), chestplate (body 8x12x4 at 16,16; arms 4x12x4 at 40,16), boots (legs 4x12x4 at 0,16).
    paint(l1, 0, 0, 8, 8, 8, rows=(0, 5))
    for x in range(8, 16):                      # open face: the helmet front keeps its top 3 rows and the side rims
        for y in range(11, 14):
            if x not in (8, 15): l1.putpixel((x, y), (0, 0, 0, 0))
    paint(l1, 16, 16, 8, 12, 4, rows=(0, 10))
    paint(l1, 40, 16, 4, 12, 4, rows=(0, 5))
    paint(l1, 0, 16, 4, 12, 4, rows=(7, 11), jag_bottom=False)
    paint(l1, 0, 16, 4, 12, 4, faces=("bottom",))
    # Layer 2: leggings (body 8x12x4 at 16,16, waist rows; legs 4x12x4 at 0,16, upper rows).
    paint(l2, 16, 16, 8, 12, 4, rows=(8, 11), jag_bottom=False)
    paint(l2, 0, 16, 4, 12, 4, rows=(0, 8))
    return l1, l2

def shield_texture():
    """64x64 texture for the shield model: front (1,1)-(13,23), back (14,1)-(26,23), edges (27,1)-(28,23) and (1,24)-(13,25),
    handle (30,1)-(36,7). The front is an upright slab of rough bark with a ragged outline and two twine wraps."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for y in range(22):
        for x in range(12):
            e = ((x - 5.5) / 6.0) ** 2 + ((y - 10.5) / 11.0) ** 2
            rag = 0.12 if h(x, y, 3) % 3 == 0 else 0
            if e > 1.0 - rag: continue                     # ragged outline (transparent)
            c = BARK[0] if e > 0.8 - rag else bark(x, y)
            if y in (5, 16) and e < 0.85: c = TWINE[x % 2]
            img.putpixel((1 + x, 1 + y), c + (255,))
            img.putpixel((14 + x, 1 + y), (BARK[1] if (x + y) % 5 else BARK[0]) + (255,))   # back: plain dark wood
        img.putpixel((27, 1 + y), BARK[1] + (255,)); img.putpixel((28, 1 + y), BARK[0] + (255,))
    for x in range(12):
        img.putpixel((1 + x, 24), BARK[1] + (255,)); img.putpixel((1 + x, 25), BARK[0] + (255,))
    for y in range(6):
        for x in range(6): img.putpixel((30 + x, 1 + y), TWINE[(x + y) % 2] + (255,))
    return img

if __name__ == "__main__":
    root = sys.argv[1]
    os.makedirs(f"{root}/item", exist_ok=True); os.makedirs(f"{root}/models/armor", exist_ok=True)
    for name, g in ICONS.items(): icon(g).save(f"{root}/item/{name}.png")
    l1, l2 = armor_layers()
    l1.save(f"{root}/models/armor/wood_layer_1.png"); l2.save(f"{root}/models/armor/wood_layer_2.png")
    shield_texture().save(f"{root}/item/wooden_shield_model.png")
