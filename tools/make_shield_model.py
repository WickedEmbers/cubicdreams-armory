"""Rebuilds the plate of the Wooden Shield models from the texture's silhouette.
One box per run of solid pixels, so the 3D edges follow the ragged bark outline
instead of drawing a rectangular frame around it.
Usage: python3 make_shield_model.py <assets/cubicdreams_armory dir>"""
import json, sys
from PIL import Image

A = sys.argv[1]
tex = Image.open(f'{A}/textures/item/wooden_shield_model.png').convert('RGBA')
FX, FY, W, H = 1, 1, 12, 22   # front face texels: x 1..12, y 1..22
BX = 14                       # back face starts at texel x 14 (mirrored)
SIDE_U, TOP_V = 27, 24        # 1-texel side strip column / top-bottom strip row

def solid(c, r): return tex.getpixel((FX + c, FY + r))[3] > 0

# runs per row, then merge identical runs on consecutive rows into rectangles
rects, open_ = [], {}
for r in range(H + 1):
    runs, c = set(), 0
    while r < H and c < W:
        if solid(c, r):
            s = c
            while c < W and solid(c, r): c += 1
            runs.add((s, c))
        else: c += 1
    for k in list(open_):
        if k not in runs: rects.append((*k, open_.pop(k), r))
    for k in runs: open_.setdefault(k, r)

u = lambda t: t / 4  # 64px texture -> 0..16 UV units
def plate(c0, c1, r0, r1):
    side = {'uv': [u(SIDE_U), u(FY + r0), u(SIDE_U + 1), u(FY + r1)], 'texture': '#t'}
    cap = {'uv': [u(FX + c0), u(TOP_V), u(FX + c1), u(TOP_V + 1)], 'texture': '#t'}
    return {'from': [-6 + c0, 11 - r1, 1], 'to': [-6 + c1, 11 - r0, 2], 'faces': {
        'south': {'uv': [u(FX + c0), u(FY + r0), u(FX + c1), u(FY + r1)], 'texture': '#t'},
        'north': {'uv': [u(BX + W - c1), u(FY + r0), u(BX + W - c0), u(FY + r1)], 'texture': '#t'},
        'east': side, 'west': side, 'up': cap, 'down': cap}}

for name in ('wooden_shield', 'wooden_shield_blocking'):
    p = f'{A}/models/item/{name}.json'
    m = json.load(open(p))
    handle = m['elements'][-1]  # handle stays as before
    m['elements'] = [plate(*r) for r in sorted(rects, key=lambda r: (r[2], r[0]))] + [handle]
    json.dump(m, open(p, 'w'), indent=2)
print(len(rects), 'plate boxes')
