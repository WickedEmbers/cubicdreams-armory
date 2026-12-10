"""Draws all CubicDreams - Armory textures (original pixel art): item icons, worn-armour layers and the shield model texture.
Usage: python3 make_textures.py <assets/cubicdreams_armory/textures folder> [preview.png]"""
import os, sys
from PIL import Image

# Two looks. Light Wood (planks): light, plain planks with pale binding strips. Heavy Wood (logs): darker wood with dark bark bands.
LOOKS = {
    "light_wood": dict(O=(60, 44, 26), D=(128, 98, 60), M=(176, 140, 88), L=(204, 170, 112), H=(226, 198, 140), S=(214, 186, 132), s=(166, 132, 84),
                 alt=(188, 152, 98)),
    "heavy_wood": dict(O=(36, 24, 14), D=(86, 60, 34), M=(124, 90, 54), L=(156, 118, 72), H=(184, 146, 96), S=(70, 50, 30), s=(50, 36, 22),
                            alt=(134, 98, 60)),
}
O = D = M = L = H = S = s = ALT = None
PAL = {}

def use(look):
    global O, D, M, L, H, S, s, ALT, PAL
    c = LOOKS[look]; O, D, M, L, H, S, s, ALT = (c[k] for k in ("O", "D", "M", "L", "H", "S", "s", "alt"))
    PAL = {"O": O, "D": D, "M": M, "L": L, "H": H, "S": S, "s": s}

ICONS = {
"wooden_helmet": """
................
................
................
....OOOOOOOO....
...OHLLMMMMDO...
..OHLMMMMMMMDO..
..OLSSSSSSSSsO..
..OMDO....ODDO..
..OMO......ODO..
..OOO......OOO..
................
................
................
................
................
................
""",
"wooden_chestplate": """
................
..OOOO....OOOO..
.OHLMDOOOOOMMDO.
.OLMMMHLLMMMMDO.
.OMMDOLMMMDOMDO.
.OOOOOLSSsMOOOO.
.....OLMMMDO....
.....OLMMMDO....
.....OSSSSsO....
.....OLMMMDO....
.....OLMMMDO....
.....OMMMMDO....
.....OOOOOOO....
................
................
................
""",
"wooden_leggings": """
................
................
...OOOOOOOOOO...
...OSSSSSSSsO...
...OLMMMMMMDO...
...OLMDOODMDO...
...OLMO..OMDO...
...OLMO..OMDO...
...OSsO..OSsO...
...OLMO..OMDO...
...OLMO..OMDO...
...OMDO..OMDO...
...OOOO..OOOO...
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
...OLMO..OLMO...
...OSsO..OSsO...
...OLMO..OLMO...
..OLMMO..OLMMO..
..OHMDO..OHMDO..
..OOOOO..OOOOO..
................
................
................
................
""",
}

def grid(img, g, ox=0, oy=0):
    for y, row in enumerate(g.strip("\n").split("\n")):
        assert len(row) == 16, row
        for x, ch in enumerate(row):
            if ch != ".": img.putpixel((ox + x, oy + y), PAL[ch] + (255,))

def plank(x, y, vertical=False):
    """Wood planks 4 px wide with dark seams and a little grain."""
    a, b = (x, y) if vertical else (y, x)
    if a % 4 == 3: return D
    if (b * 7 + a * 3) % 11 == 0: return L
    return M if (a // 4) % 2 == 0 else ALT

def box_faces(u, v, w, h, d):
    """Minecraft box UV layout: yields (face, x0, y0, width, height)."""
    yield "top", u + d, v, w, d
    yield "bottom", u + d + w, v, w, d
    yield "right", u, v + d, d, h
    yield "front", u + d, v + d, w, h
    yield "left", u + d + w, v + d, d, h
    yield "back", u + d + w + d, v + d, w, h

def paint(img, u, v, w, h, d, rows=None, face_filter=None, lash=()):
    """Fill a box's UV area with planks. rows=(first,last) limits side rows (from the top of the side faces); lash = side rows with string."""
    for face, x0, y0, fw, fh in box_faces(u, v, w, h, d):
        if face_filter and face not in face_filter: continue
        for yy in range(fh):
            side = face not in ("top", "bottom")
            if side and rows and not (rows[0] <= yy <= rows[1]): continue
            for xx in range(fw):
                c = plank(xx, yy, vertical=side)
                if side and yy in lash: c = S if xx % 2 == 0 else s
                if side and rows and yy in rows: c = O if c not in (S, s) else c  # dark rim on first/last row
                img.putpixel((x0 + xx, y0 + yy), c + (255,))

def armor_layers():
    l1 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    l2 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    # Layer 1: helmet (head box 8x8x8 at 0,0), chestplate (body 8x12x4 at 16,16; arms 4x12x4 at 40,16), boots (legs 4x12x4 at 0,16, bottom rows).
    paint(l1, 0, 0, 8, 8, 8, lash=(5,))
    for x in range(8, 16):  # open face: the helmet front keeps its top 3 rows and a 1 px rim down the sides
        for y in range(11, 16):
            if x not in (8, 15) or y > 13: l1.putpixel((x, y), (0, 0, 0, 0))
    paint(l1, 16, 16, 8, 12, 4, lash=(3, 8))
    paint(l1, 40, 16, 4, 12, 4, rows=(0, 5), lash=(3,))
    paint(l1, 0, 16, 4, 12, 4, rows=(7, 11), lash=(9,))
    paint(l1, 0, 16, 4, 12, 4, face_filter=("bottom",))
    # Layer 2: leggings (body 8x12x4 at 16,16, waist rows; legs 4x12x4 at 0,16, upper rows).
    paint(l2, 16, 16, 8, 12, 4, rows=(8, 11), lash=(9,))
    paint(l2, 0, 16, 4, 12, 4, rows=(0, 8), lash=(0, 5))
    return l1, l2

def shield_texture():
    """64x64 texture for the shield model: front (1,1)-(13,23), back (14,1)-(26,23), edges (27,1)-(28,23) and (1,24)-(13,25), handle (30,1)-(36,7)."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for y in range(22):
        for x in range(12):
            border = x in (0, 11) or y in (0, 21)
            c = O if border else plank(x, y, vertical=True)
            if not border and y in (5, 16): c = S if x % 2 == 0 else s   # string lashings
            img.putpixel((1 + x, 1 + y), c + (255,))
            c2 = D if border else plank(x + 2, y, vertical=True)
            if not border and 9 <= y <= 12: c2 = D                         # cross bar on the back
            img.putpixel((14 + x, 1 + y), c2 + (255,))
        img.putpixel((27, 1 + y), D + (255,)); img.putpixel((28, 1 + y), O + (255,))
    for x in range(12):
        img.putpixel((1 + x, 24), D + (255,)); img.putpixel((1 + x, 25), O + (255,))
    for y in range(6):
        for x in range(6): img.putpixel((30 + x, 1 + y), (S if (x + y) % 3 else s) + (255,))
    return img

if __name__ == "__main__":
    root = sys.argv[1]
    os.makedirs(f"{root}/item", exist_ok=True); os.makedirs(f"{root}/models/armor", exist_ok=True)
    rows = []
    for look, prefix in (("light_wood", "light_wood"), ("heavy_wood", "heavy_wood")):
        use(look)
        icons = []
        for name, g in ICONS.items():
            img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); grid(img, g)
            img.save(f"{root}/item/{name.replace('wooden', prefix)}.png"); icons.append(img)
        l1, l2 = armor_layers()
        l1.save(f"{root}/models/armor/{look}_layer_1.png"); l2.save(f"{root}/models/armor/{look}_layer_2.png")
        sh = shield_texture(); sh.save(f"{root}/item/{prefix}_shield_model.png")
        rows.append((icons, l1, l2, sh))
    if len(sys.argv) > 2:  # preview: one row per look: icons, worn layers, shield texture; on grey, enlarged
        sheet = Image.new("RGBA", (4 * 20 + 140 + 44, 2 * 70), (139, 139, 139, 255))
        for r, (icons, l1, l2, sh) in enumerate(rows):
            y = r * 70
            for i, img in enumerate(icons): sheet.alpha_composite(img, (i * 20 + 2, y + 2))
            sheet.alpha_composite(l1, (2, y + 22)); sheet.alpha_composite(l2, (70, y + 22))
            sheet.alpha_composite(sh.crop((0, 0, 40, 28)), (140, y + 2))
        sheet.resize((sheet.width * 5, sheet.height * 5), Image.NEAREST).save(sys.argv[2])
