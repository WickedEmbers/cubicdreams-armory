# CubicDreams - Armory

*A small dream from the CubicDreams collection, by WickedEmbers. Made with AI tools, for fun, and free for the community.*

Version 0.4.0 · 2026-12-10 · Minecraft 1.21.1 · NeoForge 21.1.266

## Purpose
A NeoForge mod with armour and shields that fill the gaps other mods leave. It is standalone. All art is original (drawn by `tools/make_textures.py`). It has no sound files and only uses Minecraft's own sounds by name.

It adds two tiers of day-one wood armour, each with a matching shield: **Light Wood** (planks, really weak) and **Heavy Wood** (logs, just below leather). Both wear out quickly.

## How it works
| Piece | Light Wood (planks) armour / durability | Heavy Wood (logs) armour / durability | Leather, for comparison | Recipe shape (X = planks or logs) |
|---|---|---|---|---|
| Helmet | 1 / 33 | 1 / 44 | 1 / 55 | `XXX` / `X X` |
| Chestplate | 1 / 48 | 2 / 64 | 3 / 80 | `X X` / `XXX` / `XXX` |
| Leggings | 1 / 45 | 2 / 60 | 2 / 75 | `XXX` / `X X` / `X X` |
| Boots | 1 / 39 | 1 / 52 | 1 / 65 | `X X` / `X X` |
| **Full set** | **4** armour, 24 planks | **6** armour, 24 logs | 7 | |
| Shield | 30 uses | 60 uses | vanilla shield: 336 | `X X` / `XXX` / ` X ` (vanilla shield shape, wood instead of iron) |

- **Any planks / any log work**, including other mods' wood (`minecraft:planks`, `minecraft:logs`). No recipe conflicts with the same shape and ingredient were found in the ATM10 8.6 recipe scan.
- **Repair:** planks on an anvil (any wood), for both tiers.
- **Enchantable:** like other armour (Protection, Unbreaking, Mending, Thorns and so on; enchantability 15, like leather). Shields take Unbreaking and Mending.
- **Shields:** block frontal damage fully, like the vanilla shield; they just wear out faster. No banner patterns. 3D models shaped like the vanilla shield, with their own textures.
- **Looks:** Light Wood is light planks with pale binding strips; Heavy Wood is darker wood with dark bark bands. The helmet leaves the face open. `tools/make_mockup.py` draws a flat front-view preview.
- Equip sound: Minecraft's leather armour sound. Found in the creative "Combat" tab.
- Tags: `minecraft:head_armor` / `chest_armor` / `leg_armor` / `foot_armor`, `c:armors`, `c:tools/shield`.

## Dependencies and environment
- Minecraft **1.21.1**, NeoForge **21.1.266** (same as ATM10 8.6). Later 21.1.x versions should work; not tested. No other dependencies.
- To build: Java **21** (built with OpenJDK 21.0.13), Gradle **9.2.1** (downloaded by `gradlew`), ModDevGradle **2.0.149**, Parchment mappings **2024.11.17**. Python **3** with Pillow (built with Pillow 13.0.0) only to redraw textures.
- Keep a local copy of the mod file and the source. Everything else is downloaded by Gradle from maven.neoforged.net and Maven Central.

## Setup
**Install (test instance only):**
1. Close the game.
2. Remove any older `cubicdreams_armory-*.jar`, then copy `cubicdreams_armory-1.21.1-0.4.0.jar` into the `mods` folder of a separate test instance.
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
2. Craft all 10 items (try modded planks and logs too). JEI/EMI shows the recipes.
3. Wear each full set: the armour bar shows 2 chestplates (Light Wood, 4 points) and 3 chestplates (Heavy Wood, 6 points).
4. **Looks:** check the armour on your character (F5) and the item icons. **The shields are the main thing to check:** in the inventory, in your off-hand, while blocking (right-click), and in third person (F5). Their 3D model can't be checked by the automated tests.
5. Block a zombie or a skeleton's arrows with a shield: no damage, and the shield loses durability.
6. Repair a damaged piece with planks on an anvil; enchant a piece at an enchanting table.

## Changelog
- **0.4.0 (2026-12-10):** renamed the tiers **Light Wood** (planks) and **Heavy Wood** (logs). Item IDs changed with them (`light_wood_*`, `heavy_wood_*`; armour materials `light_wood`, `heavy_wood`), which is safe because only test worlds have the old IDs; items from 0.3.0 disappear from those worlds. Shields halved: Light 30 uses, Heavy 60 (very low durability is intended). Armour durability unchanged (already low). Helmet texture now leaves the face open (the 0.3.0 one covered the whole face). Added `tools/make_mockup.py` for a flat front-view preview. 6 automated tests pass.
- **0.3.0 (2026-12-10):** redesign: two tiers. **Wooden** (planks, really weak): 4 armour (1/1/1/1), durability multiplier 3 (33/48/45/39), shield 60. **Reinforced Wooden** (logs, just below leather): 6 armour (1/2/2/1), multiplier 4 (44/64/60/52), shield 120. All recipes use the normal armour shapes with planks or logs only (no string); shields use the vanilla shield shape with wood in place of the iron. Second armour material `cubicdreams_armory:reinforced_wood`, new textures for both looks. Names: "Wooden" and "Reinforced Wooden". 0.2.0 (logs-only, 6 armour, one tier) was superseded the same day and shouldn't be used. 6 automated tests pass.
- **0.2.0 (2026-12-10):** recipes are logs only, in the normal armour shapes (no string), and armour is now below leather: 6 in total (helmet 1, chest 2, legs 2, boots 1) instead of 9. Durability unchanged (already below leather). Shield: logs only, in the vanilla shield shape (6 logs). Noted trade-off: a full set costs 24 logs; planks would be cheaper, but logs were chosen. 6 automated tests pass.
- **0.1.0 (2026-12-10):** first version: wood armour (9 armour points in total, durability multiplier 4, enchantability 15, repaired with planks) and a wooden shield (vanilla shield behaviour, 120 durability). Defaults: one generic wood look rather than one per wood type, recipes from any log plus string, and no optional fuel or fire behaviour. The shield is a JSON item model with the vanilla shield's shape and display positions, plus a client-side `blocking` property (vanilla registers that only for its own shield). The vanilla shield renderer with banner support was rejected as more work for no gain on a wooden shield. 6 automated tests pass on a headless NeoForge 21.1.266 server. Visuals (armour on the player, shield model) are not yet checked in-game.

## Technical notes
- Built against: Minecraft 1.21.1, NeoForge 21.1.266, ModDevGradle 2.0.149, Parchment 2024.11.17, Gradle 9.2.1, Java 21.
- Code: `src/main/java/cubicdreams/armory/` — `CubicDreamsArmory` (mod class, creative tab), `ModItems` (armour materials `cubicdreams_armory:light_wood` and `heavy_wood` in the ARMOR_MATERIAL registry, items), `client/ClientSetup` (blocking item property).
- Worn armour textures: `assets/cubicdreams_armory/textures/models/armor/<material>_layer_1.png` / `_layer_2.png` (64×32, standard humanoid box UV layout, painted by `tools/make_textures.py`).
- Shield models: `models/item/<tier>_shield.json` (+ `_blocking`). Elements: plate from [-6,-11,1] to [6,11,2], handle [-1,-3,-5] to [1,3,1]. These are the vanilla `ShieldModel` boxes converted from the item renderer's flipped space. Textures `item/<tier>_shield_model.png` (64×64; UV units of 4 px). If it renders in the wrong place, the element coordinates or display transforms are the first suspects.
- Tests: `src/gametest/` (own source set, not shipped). Template `empty` is a 5×5×5 air structure.
- License: LGPL-3.0-or-later. The texts are in `COPYING.LESSER` and `COPYING`.

---

This mod was dreamed up and shaped by me, first for my own world and the friends I play with. It's a passion project, and I want to share it with the world in the hope that someone finds some joy in it.

I made it with AI tools, which did much of the heavy lifting: most of the code, textures and texts come from them. The direction and the play-testing are mine, and so are most of the ideas.

This mod is made purely for entertainment. If you recognize your own work in here, please tell me in an [issue on GitHub](https://github.com/WickedEmbers/cubicdreams-armory/issues), and I'll credit or remove it.

Free and open under LGPL 3.0: use it, change it, carry it on, and keep it open for others.

– WickedEmbers

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
