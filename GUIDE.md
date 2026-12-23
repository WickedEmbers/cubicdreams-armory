# CubicDreams - Armory: guide

Everything about version 0.7.0, for players and for anyone who wants to build or change the mod. The short version is in the [readme](README.md), and the history is in the [changelog](CHANGELOG.md).

## Purpose
A NeoForge mod with armour and shields that fill the gaps other mods leave. It is standalone. All art is original (drawn by `tools/make_textures.py`, no emblems or designs from other games). It has no sound files and only uses Minecraft's own sounds by name.

It adds **wood armour**: a cheap day-one set made from logs, with a rough, jagged bark look. It's as protective as leather but wears out sooner. A matching **Wooden Shield** goes with it.

Since 0.6.0 it also adds **bone armour** (a step up from leather, made from bones) and a **ghillie suit** (leafy, nearly useless as armour, but mobs barely notice you in it).

## How it works
Everything follows the normal vanilla rules for armour and shields; only the numbers differ.

| Item | Armour | Durability | Leather / vanilla, for comparison | Recipe (L = any log, P = any planks) |
|---|---|---|---|---|
| Wooden Helmet | 1 | 48 | 1 / 55 | `LLL` / `L L` |
| Wooden Chestplate | 3 | 48 | 3 / 80 | `L L` / `LLL` / `LLL` |
| Wooden Leggings | 2 | 48 | 2 / 75 | `LLL` / `L L` / `L L` |
| Wooden Boots | 1 | 48 | 1 / 65 | `L L` / `L L` |
| **Full set** | **7** (same as leather) | | 7 | 24 logs |
| Wooden Shield | blocks fully, like any shield | 84 | vanilla shield: 336 | `LLL` / `LPL` / `LLL` |

- **Armour wear (vanilla rule):** each hit wears every worn piece by the damage ÷ 4, at least 1. So ordinary mob hits (up to 7 damage) cost 1 each, and each piece lasts about 48 of them; big hits wear it faster.
- **Shield wear (vanilla rule):** hits under 3 damage cost nothing; bigger hits cost 1 + the damage. A Normal-difficulty zombie hit (3) costs 4, so the shield lasts about 21 zombie blocks, against the vanilla shield's 84. In every case it lasts a quarter as long as a vanilla shield.
- **Repair** on an anvil: armour with logs, the shield with planks (the vanilla shield's rule).
- **Enchanting:** normal rules, including Unbreaking and Mending (enchantability 15, like leather).
- **Any log / any planks work**, including other mods' wood. No recipe clashes were found in the ATM10 8.6 recipe scan (Modern Industrialization's "easy chest" is 8 logs around an *empty* centre, so it doesn't clash with the shield).
- **Look:** rough, dark bark with jagged lower edges; the helmet leaves the face open. The shield is an upright slab of ragged bark bound with two twine wraps, on the vanilla shield's shape. `tools/make_mockup.py` draws a flat front-view preview.
- Equip sound: Minecraft's leather armour sound. Found in the creative "Combat" tab.
- Tags: `minecraft:head_armor` / `chest_armor` / `leg_armor` / `foot_armor`, `c:armors`, `c:tools/shield`.

### Bone armour and ghillie suit (0.6.0)
| Item | Armour | Durability | Recipe (B = bone, L = any leaves, S = stick) |
|---|---|---|---|
| Bone Helmet / Chestplate / Leggings / Boots | 2 / 4 / 3 / 1 = **10** (leather 7, chainmail 12) | 55 / 80 / 75 / 65 (same as leather) | normal armour shapes in bones; 24 bones per set |
| Ghillie Hood / Tunic / Leggings / Boots | 1 each = **4** | 48 each | hood `LLL`/`LSL`, tunic `LSL`/`LLL`/`LLL`, leggings `LLL`/`LSL`/`L L`, boots `LSL`/`L L` |

- **Ghillie hiding:** mobs notice you only within (their follow range × your visibility). Each ghillie piece cuts visibility by 20% (1–3 pieces: 0.8 / 0.6 / 0.4); the full set cuts it by 90% (0.1). It stacks with sneaking (×0.8) and mob heads (×0.5). A zombie (follow range 35) then spots you at 3.5 blocks instead of 35; skeletons, spiders and creepers (16) at the game's minimum of 2 blocks.
- **Ghillie limits:** it only hides players (a zombie that picks up ghillie pieces stays visible). It only stops mobs *starting* to target you. A mob that already chases you keeps chasing within its normal range, so hide before they see you. Mobs with their own targeting code (some modded mobs; endermen when you look at them) may ignore it. It does nothing for sound: ordinary mobs don't hear, and sneaking already hides you from the Warden and sculk sensors.
- **Recipe book (0.6.1):** every recipe unlocks in the vanilla recipe book once you hold its material (logs, bones or leaves), like vanilla armour.
- **Normal rules** for both sets: enchantability 15, all enchantments, anvil repair with bones (`c:bones`) or any leaves (`minecraft:leaves`). Equip sounds: turtle shell (bone), leather (ghillie). Neither burns as fuel. No recipe clashes in the ATM10 8.6 recipe scan.
- **Looks:** bone: pale plates with dark seams and cracks; ghillie: leaf litter with twigs and a ragged, tufted fringe; both leave the face open.

## Dependencies and environment
- Minecraft **1.21.1**, NeoForge **21.1.266** (same as ATM10 8.6). Later 21.1.x versions should work; not tested. No other dependencies.
- To build: Java **21** (built with OpenJDK 21.0.13), Gradle **9.2.1** (downloaded by `gradlew`), ModDevGradle **2.0.149**, Parchment mappings **2024.11.17**. Python **3** with Pillow (built with Pillow 13.0.0) only to redraw textures.
- Keep a local copy of the mod file and the source. Everything else is downloaded by Gradle from maven.neoforged.net and Maven Central.

## Setup
**Install (test instance only):**
1. Close the game.
2. Remove any older `cubicdreams_armory-*.jar` from the `mods` folder of a separate test instance.
3. Copy `cubicdreams_armory-1.21.1-0.7.0.jar` into that `mods` folder.
4. Start the game, and use a test world.

**Undo:** delete the jar from the `mods` folder. The wood armour and shield disappear from that test world. Nothing else changes: the mod writes no config files.

**Build from source:**
```
git clone https://github.com/WickedEmbers/cubicdreams-armory && cd cubicdreams-armory
./gradlew build              # jar appears in build/libs/
./gradlew runGameTestServer  # 18 automated tests on a headless server
python3 tools/make_textures.py src/main/resources/assets/cubicdreams_armory/textures            # optional: redraw textures
python3 tools/make_mockup.py src/main/resources/assets/cubicdreams_armory/textures preview.png [wood|bone|ghillie]  # optional: preview sheet
```
The first build downloads about 1 GB (Minecraft, NeoForge) into `~/.gradle`. Delete `~/.gradle/caches` afterwards if you want it gone. Test runs create a `run/` folder in the project; delete it when done.

## Usage
**In-game test checklist:**
1. The game starts with no errors about `cubicdreams_armory` in the log.
2. Craft all 5 items (try a modded log and modded planks too). JEI/EMI shows the recipes.
3. Wear the full set: the armour bar shows 3½ chestplates (7 points), like leather.
4. **Looks:** the armour on your character (F5) and the item icons. **The shield is the main thing to check:** in the inventory, in your off-hand, while blocking (right-click), and in third person (F5). Its 3D model can't be checked by the automated tests. Its ragged outline uses transparent pixels, which should show as see-through.
5. Block a zombie with the shield: no damage, and the shield loses about 4 durability per hit.
6. Repair a damaged chestplate with logs on an anvil; enchant a piece at an enchanting table.
7. **Bone armour (0.6.0):** craft all 4 from bones; a full set shows 5 chestplates (10 points). Check the look on your character (F5).
8. **Ghillie suit (0.6.0):** craft all 4 (try a modded leaf). Check the look (F5): leafy, with ragged edges. Hiding test at night in Survival: with no suit, walk towards a zombie and note where it turns to you; then wear the full suit, stand still or sneak, and see that it only reacts within about 3 blocks. Then try 1–3 pieces. A mob that already chases you will keep chasing; that's expected.
9. **Recipe book (0.6.1):** in a new test world, pick up a log, a bone and some leaves; the matching recipes appear in the recipe book.

## Technical notes
- 0.6.1: `GhillieVisibility` returns early unless the entity is a `Player`. Recipe unlocks: `data/cubicdreams_armory/advancement/recipes/combat/<item>.json` (trigger `inventory_changed` on the material tag). Tests B8–B11.
- 0.6.0: `ModItems` also holds materials `bone` and `ghillie`; `GhillieVisibility` (game event bus) multiplies `LivingVisibilityEvent` by 0.8/0.6/0.4/0.1 for 1–4 worn ghillie pieces (checked in NeoForge 21.1.266: `LivingEntity#getVisibilityPercent` → `CommonHooks.getEntityVisibilityMultiplier`; `TargetingConditions` uses max(range × visibility, 2); `TargetGoal#canContinueToUse` ignores visibility). Worn textures `bone_layer_*.png`, `ghillie_layer_*.png`. Tests in `BoneGhillieTests`.
- Built against: Minecraft 1.21.1, NeoForge 21.1.266, ModDevGradle 2.0.149, Parchment 2024.11.17, Gradle 9.2.1, Java 21.
- Code: `src/main/java/cubicdreams/armory/` — `CubicDreamsArmory` (mod class, creative tab), `ModItems` (armour material `cubicdreams_armory:wood` in the ARMOR_MATERIAL registry; items), `client/ClientSetup` (the `minecraft:blocking` item property for our shields; vanilla registers it only for its own shield).
- Worn armour textures: `assets/cubicdreams_armory/textures/models/armor/wood_layer_1.png` / `_layer_2.png` (64×32, standard humanoid box UV layout, painted by `tools/make_textures.py`; jagged edges are transparent pixels on the last row of each piece).
- Shield model: `models/item/wooden_shield.json` (+ `_blocking`). Elements: the plate (area [-6,-11,1] to [6,11,2]) is split into boxes that follow the opaque pixels of the texture's front face, generated by `tools/make_shield_model.py` (run it again after changing the shield's silhouette; front texels x 1–12, back x 14–25 mirrored, y 1–22); handle [-1,-3,-5] to [1,3,1]. These are the vanilla `ShieldModel` boxes converted from the item renderer's flipped space, with display transforms copied from vanilla `shield.json` / `shield_blocking.json`. Texture `item/wooden_shield_model.png` (64×64; UV units of 4 px). If it renders in the wrong place, the element coordinates or display transforms are the first suspects.
- Verified in the NeoForge 21.1.266 source: armour wear = max(1, damage / 4) per piece per hit (`LivingEntity#doHurtEquipment` → `CommonHooks.onArmorHurt`); shield wear = 0 under 3 damage, else 1 + floor(damage) (`Player#hurtCurrentlyUsedShield`); `LivingShieldBlockEvent#setShieldDamage` exists but isn't used (see changelog).
- Tests: `src/gametest/` (own source set, not shipped). Template `empty` is a 5×5×5 air structure.
- License: LGPL-3.0-or-later. The texts are in `COPYING.LESSER` and `COPYING`.
