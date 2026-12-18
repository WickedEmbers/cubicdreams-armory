# CubicDreams - Armory

*A small dream from the CubicDreams collection, by WickedEmbers. Made with AI tools, for fun, and free for the community.*

Version 0.6.1 · 2026-12-18 · Minecraft 1.21.1 · NeoForge 21.1.266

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
3. Copy `cubicdreams_armory-1.21.1-0.6.1.jar` into that `mods` folder.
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

## Changelog
- **0.6.1 (2026-12-18):** wrap-up review before playtesting. The ghillie suit now hides **players only**; before, a mob that picked up ghillie pieces was hidden too (for example from iron golems), which was never intended. Every recipe (all 13) now unlocks in the vanilla recipe book when you hold its material, through recipe advancements, like vanilla armour. Removed the deprecated `bus = MOD` from `ClientSetup` (NeoForge picks the mod bus by itself; checked in FancyModLoader 4.0.45), so the build has no warnings. Tests 14 → 18 (new: mobs are not hidden, stacks with sneaking 0.1 × 0.8 = 0.08, enchanting on the new sets, recipe unlocks); the visibility tests now use a mock player. No stat, recipe, texture or ID changes. Rejected: a world-wide config file (the mod still writes none), hiding already-chasing mobs (known limit), testing inside the full ATM10 pack here (covered by an in-game test instead).
- **0.6.0 (2026-12-17):** two new sets, designed on paper first. **Bone armour:** 2/4/3/1 = 10 armour, between leather and chainmail (meant to be better than leather), leather durability 55/80/75/65, normal shapes in bones, repaired with bones, turtle equip sound. **Ghillie suit:** 1 armour per piece, 48 durability, recipes of leaves with a stick in the gap; hides you from mobs: 20% per piece and 90% for the full set, through NeoForge's `LivingVisibilityEvent` (new class `GhillieVisibility`). Leafy, ragged textures; `make_textures.py` now draws all three sets (wood output unchanged, checked by checksum) and `make_mockup.py` takes the set name. Rejected: a brittle copper/iron set (still costs iron; Everything Is Copper already has copper armour), ghillie "sound" reduction (ordinary mobs don't hear), 3D leaf tufts (needs a custom armour model), a lantern helmet (needs a dynamic-lights mod; shelved). Wood items unchanged. 14 automated tests pass (7 new: stats, repair, visibility per piece, a zombie missing a hidden target at 4 blocks, recipes, tags).
- **0.5.2 (2026-12-11):** small polish after a review. The wood armour pieces and the Wooden Shield burn in a furnace for 300 ticks each, like a log (NeoForge data map `neoforge:furnace_fuels`). No stat, recipe or ID changes. 7 automated tests pass (new: fuel check).
- **0.5.1 (2026-12-11):** fix from an in-game test: the shield showed a brown rectangular frame around its ragged outline. Cause: the plate was one 12×22 box, and the box's solid side faces drew a rectangle around the see-through corners. The plate is now 10 boxes that follow the texture's silhouette (generated by the new `tools/make_shield_model.py`), so its 3D edges follow the bark outline. Rejected: dropping the side faces (paper-thin from the side), a flat 2D item (no proper blocking pose). Nothing else changed; item IDs, stats and recipes are the same as 0.5.0. 6 automated tests pass.
- **0.5.0 (2026-12-10):** redesign, designed on paper first, replacing the quick builds 0.1.0–0.4.0. One set only (the light/planks tier was dropped). Name "Wood" like the vanilla sets (Wooden Helmet and so on; Barkwood, Woodbark, Bark, Log, Light/Heavy Wood rejected). Jagged bark look. Armour like leather (7) with 48 durability per piece; Wooden Shield with 84 durability (1/4 of vanilla), recipe 8 logs around 1 plank. Normal rules for everything: enchanting including Unbreaking and Mending, repair with logs (armour) and planks (shield), vanilla shield wear. Rejected: partial blocking (players would find it unfair), a "1 durability per block" shield rule (it would outlast vanilla shields against big hits), blocking Unbreaking/Mending and anvil repair (no special rules, to keep it predictable). Item IDs reset to `wooden_*` and the armour material to `wood`; items from 0.4.0 test worlds disappear. 6 automated tests pass.
- **0.4.0 (2026-12-10):** renamed the tiers **Light Wood** (planks) and **Heavy Wood** (logs). Item IDs changed with them (`light_wood_*`, `heavy_wood_*`; armour materials `light_wood`, `heavy_wood`), which is safe because only test worlds have the old IDs; items from 0.3.0 disappear from those worlds. Shields halved: Light 30 uses, Heavy 60 (very low durability is intended). Armour durability unchanged (already low). Helmet texture now leaves the face open (the 0.3.0 one covered the whole face). Added `tools/make_mockup.py` for a flat front-view preview. 6 automated tests pass.
- **0.3.0 (2026-12-10):** redesign: two tiers. **Wooden** (planks, really weak): 4 armour (1/1/1/1), durability multiplier 3 (33/48/45/39), shield 60. **Reinforced Wooden** (logs, just below leather): 6 armour (1/2/2/1), multiplier 4 (44/64/60/52), shield 120. All recipes use the normal armour shapes with planks or logs only (no string); shields use the vanilla shield shape with wood in place of the iron. Second armour material `cubicdreams_armory:reinforced_wood`, new textures for both looks. Names: "Wooden" and "Reinforced Wooden". 0.2.0 (logs-only, 6 armour, one tier) was superseded the same day and shouldn't be used. 6 automated tests pass.
- **0.2.0 (2026-12-10):** recipes are logs only, in the normal armour shapes (no string), and armour is now below leather: 6 in total (helmet 1, chest 2, legs 2, boots 1) instead of 9. Durability unchanged (already below leather). Shield: logs only, in the vanilla shield shape (6 logs). Noted trade-off: a full set costs 24 logs; planks would be cheaper, but logs were chosen. 6 automated tests pass.
- **0.1.0 (2026-12-10):** first version: wood armour (9 armour points in total, durability multiplier 4, enchantability 15, repaired with planks) and a wooden shield (vanilla shield behaviour, 120 durability). Defaults: one generic wood look rather than one per wood type, recipes from any log plus string, and no optional fuel or fire behaviour. The shield is a JSON item model with the vanilla shield's shape and display positions, plus a client-side `blocking` property (vanilla registers that only for its own shield). The vanilla shield renderer with banner support was rejected as more work for no gain on a wooden shield. 6 automated tests pass on a headless NeoForge 21.1.266 server. Visuals (armour on the player, shield model) are not yet checked in-game.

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

---

This mod was dreamed up and shaped by me, first for my own world and the friends I play with. It's a passion project, and I want to share it with the world in the hope that someone finds some joy in it.

I made it with AI tools, which did much of the heavy lifting: most of the code, textures and texts come from them. The direction and the play-testing are mine, and so are most of the ideas.

This mod is made purely for entertainment. If you recognize your own work in here, please tell me in an [issue on GitHub](https://github.com/WickedEmbers/cubicdreams-armory/issues), and I'll credit or remove it.

Free and open under LGPL 3.0: use it, change it, carry it on, and keep it open for others.

– WickedEmbers

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
