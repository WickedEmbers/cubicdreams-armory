"""Preview sheet (not used by the mod): the 4 icons, a flat front view of a plain figure wearing the set, and the shield front.
Usage: python3 make_mockup.py <assets/cubicdreams_armory/textures folder> <output.png> [wood|bone|ghillie]   (default: wood)
Only the wood set has a shield; the others show icons and figure."""
import sys
from PIL import Image

def front(img, u, v, w, h, d):  # front face of a box in the standard humanoid UV layout
    return img.crop((u + d, v + d, u + d + w, v + d + h))

def figure(tex, mat="wood"):
    l1 = Image.open(f"{tex}/models/armor/{mat}_layer_1.png").convert("RGBA")
    l2 = Image.open(f"{tex}/models/armor/{mat}_layer_2.png").convert("RGBA")
    fig = Image.new("RGBA", (16, 32), (0, 0, 0, 0))
    skin, shirt, pants = (198, 160, 130, 255), (70, 110, 150, 255), (60, 60, 90, 255)
    for (x, y, w, h, c) in [(4, 0, 8, 8, skin), (4, 8, 8, 12, shirt), (0, 8, 4, 12, shirt), (12, 8, 4, 12, shirt), (4, 20, 4, 12, pants), (8, 20, 4, 12, pants)]:
        fig.paste(Image.new("RGBA", (w, h), c), (x, y))
    for ex in (5, 6, 9, 10): fig.putpixel((ex, 4), (40, 40, 60, 255))
    for img, u, v, w, h, d, pos in [(l2, 16, 16, 8, 12, 4, (4, 8)), (l2, 0, 16, 4, 12, 4, (4, 20)), (l2, 0, 16, 4, 12, 4, (8, 20)),
                                    (l1, 0, 16, 4, 12, 4, (4, 20)), (l1, 0, 16, 4, 12, 4, (8, 20)),
                                    (l1, 16, 16, 8, 12, 4, (4, 8)), (l1, 40, 16, 4, 12, 4, (0, 8)), (l1, 40, 16, 4, 12, 4, (12, 8)),
                                    (l1, 0, 0, 8, 8, 8, (4, 0))]:
        fig.alpha_composite(front(img, u, v, w, h, d), pos)
    return fig

ICONS = {"wood": ["wooden_helmet", "wooden_chestplate", "wooden_leggings", "wooden_boots"],
         "bone": ["bone_helmet", "bone_chestplate", "bone_leggings", "bone_boots"],
         "ghillie": ["ghillie_hood", "ghillie_tunic", "ghillie_leggings", "ghillie_boots"]}

if __name__ == "__main__":
    tex, out = sys.argv[1], sys.argv[2]
    mat = sys.argv[3] if len(sys.argv) > 3 else "wood"
    sheet = Image.new("RGBA", (4 * 18 + 40, 36), (139, 139, 139, 255))
    for i, n in enumerate(ICONS[mat]):
        sheet.alpha_composite(Image.open(f"{tex}/item/{n}.png").convert("RGBA"), (2 + i * 18, 2))
    sheet.alpha_composite(figure(tex, mat), (76, 2))
    if mat == "wood":
        sheet.alpha_composite(Image.open(f"{tex}/item/wooden_shield_model.png").convert("RGBA").crop((1, 1, 13, 23)), (95, 8))
    sheet.resize((sheet.width * 8, sheet.height * 8), Image.NEAREST).save(out)
