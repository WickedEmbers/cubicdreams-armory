# CubicDreams - Armory

*A small dream from the CubicDreams collection, by WickedEmbers. Made with AI tools, for fun, and free for the community.*

Version 0.2.0 · 2026-12-10 · Minecraft 1.21.1 · NeoForge 21.1.266

## Purpose
A NeoForge mod with armour and shields that fill the gaps other mods leave. It is standalone. All art is original (drawn by `tools/make_textures.py`). It has no sound files and only uses Minecraft's own sounds by name.

Adds **wood armour** (4 pieces) and a **wooden shield**: basic day-one protection made from logs, a little weaker than leather. It doesn't last long.

## How it works
| Piece | Armour (leather) | Durability (leather) | Recipe (L = any log) |
|---|---|---|---|
| Wooden Helmet | 1 (1) | 44 (55) | `LLL` / `L L` |
| Wooden Chestplate | 2 (3) | 64 (80) | `L L` / `LLL` / `LLL` |
| Wooden Leggings | 2 (2) | 60 (75) | `LLL` / `L L` / `L L` |
| Wooden Boots | 1 (1) | 52 (65) | `L L` / `L L` |
| **Full set** | **6** (7) | | 24 logs |
| Wooden Shield | blocks like the vanilla shield | 120 (vanilla 336) | `L L` / `LLL` / ` L ` (vanilla shape, logs instead of planks and iron) |

- **Any log works**, including other mods' logs (the `minecraft:logs` tag). Recipes use the normal armour shapes.
- **Repair:** planks on an anvil (any wood).
- **Enchantable:** like other armour (Protection, Unbreaking, Mending, Thorns, and so on; enchantability 15, like leather). The shield takes Unbreaking and Mending.
- **Shield:** blocks frontal damage fully, like the vanilla shield; it just wears out faster. No banner patterns. It's a 3D model shaped like the vanilla shield, with its own wood-and-string texture.
- Equip sound: Minecraft's leather armour sound. Found in the creative "Combat" tab.
- Tags: `minecraft:head_armor` / `chest_armor` / `leg_armor` / `foot_armor`, `c:armors`, `c:tools/shield`.

## Dependencies and environment
- Minecraft **1.21.1**, NeoForge **21.1.266** (same as ATM10 8.6). Later 21.1.x versions should work; not tested. No other dependencies.
- To build: Java **21** (built with OpenJDK 21.0.13), Gradle **9.2.1** (downloaded by `gradlew`), ModDevGradle **2.0.149**, Parchment mappings **2024.11.17**. Python **3** with Pillow (built with Pillow 13.0.0) only to redraw textures.
- Keep a local copy of the mod file and the source. Everything else is downloaded by Gradle from maven.neoforged.net and Maven Central.

## Setup
**Install (test instance only):**
1. Close the game.
2. Remove any older `cubicdreams_armory-*.jar`, then copy `cubicdreams_armory-1.21.1-0.2.0.jar` into the `mods` folder of a separate test instance.
3. Start the game, and use a test world.

**Undo:** delete the jar from the `mods` folder. Wood armour and shields disappear from that test world. Nothing else changes: the mod writes no config files.

**Build from source:**
```
git clone https://github.com/WickedEmbers/cubicdreams-armory && cd cubicdreams-armory
./gradlew build              # jar appears in build/libs/
./gradlew runGameTestServer  # 6 automated tests on a headless server
python3 tools/make_textures.py src/main/resources/assets/cubicdreams_armory/textures preview.png   # optional: redraw textures
```
The first build downloads about 1 GB (Minecraft, NeoForge) into `~/.gradle`. Delete `~/.gradle/caches` afterwards if you want it gone. Test runs create a `run/` folder in the project; delete it when done.

## Usage
**In-game test checklist:**
1. The game starts with no errors about `cubicdreams_armory` in the log.
2. Craft all 5 items from logs (try a modded log too). Check that JEI/EMI shows the recipes.
3. Wear the full set: the armour bar shows 3 chestplates (6 points).
4. **Looks:** check the armour on your character (F5) and the item icons. **The shield is the main thing to check:** in the inventory, in your off-hand, while blocking (right-click), and in third person (F5). Its 3D model can't be checked by the automated tests.
5. Block a zombie or a skeleton's arrows with the shield: no damage, and the shield loses durability.
6. Repair a damaged piece with planks on an anvil; enchant a piece at an enchanting table.

## Changelog
- **0.2.0 (2026-12-10):** recipes are logs only, in the normal armour shapes (no string), and armour is now below leather: 6 in total (helmet 1, chest 2, legs 2, boots 1) instead of 9. Durability unchanged (already below leather). Shield: logs only, in the vanilla shield shape (6 logs). Noted trade-off: a full set costs 24 logs; planks would be cheaper, but logs were chosen. 6 automated tests pass.
- **0.1.0 (2026-12-10):** first version: wood armour (9 armour points in total, durability multiplier 4, enchantability 15, repaired with planks) and a wooden shield (vanilla shield behaviour, 120 durability). Defaults: one generic wood look rather than one per wood type, recipes from any log plus string, and no optional fuel or fire behaviour. The shield is a JSON item model with the vanilla shield's shape and display positions, plus a client-side `blocking` property (vanilla registers that only for its own shield). The vanilla shield renderer with banner support was rejected as more work for no gain on a wooden shield. 6 automated tests pass on a headless NeoForge 21.1.266 server. Visuals (armour on the player, shield model) are not yet checked in-game.

## Technical notes
- Built against: Minecraft 1.21.1, NeoForge 21.1.266, ModDevGradle 2.0.149, Parchment 2024.11.17, Gradle 9.2.1, Java 21.
- Code: `src/main/java/cubicdreams/armory/` — `CubicDreamsArmory` (mod class, creative tab), `ModItems` (armour material `cubicdreams_armory:wood` in the ARMOR_MATERIAL registry, items), `client/ClientSetup` (blocking item property).
- Worn armour textures: `assets/cubicdreams_armory/textures/models/armor/wood_layer_1.png` / `_layer_2.png` (64×32, standard humanoid box UV layout, painted by `tools/make_textures.py`).
- Shield model: `models/item/wooden_shield.json` (+ `_blocking`). Elements: plate from [-6,-11,1] to [6,11,2], handle [-1,-3,-5] to [1,3,1]. These are the vanilla `ShieldModel` boxes converted from the item renderer's flipped space. Texture `item/wooden_shield_model.png` (64×64; UV units of 4 px). If it renders in the wrong place, the element coordinates or display transforms are the first suspects.
- Tests: `src/gametest/` (own source set, not shipped). Template `empty` is a 5×5×5 air structure.
- License: LGPL-3.0-or-later. The texts are in `COPYING.LESSER` and `COPYING`.

---

This mod was dreamed up and shaped by me, first for my own world and the friends I play with. It's a passion project, and I want to share it with the world in the hope that someone finds some joy in it.

I made it with AI tools, which did much of the heavy lifting: most of the code, textures and texts come from them. The direction and the play-testing are mine, and so are most of the ideas.

This mod is made purely for entertainment. If you recognize your own work in here, please tell me in an [issue on GitHub](https://github.com/WickedEmbers/cubicdreams-armory/issues), and I'll credit or remove it.

Free and open under LGPL 3.0: use it, change it, carry it on, and keep it open for others.

– WickedEmbers

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
