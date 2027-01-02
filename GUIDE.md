# CubicDreams - Armory: guide

Everything about version 1.4.1, for players and for anyone who wants to build or change the mod. The short version is in the [readme](README.md), and the history is in the [changelog](CHANGELOG.md).

## Purpose
A NeoForge mod with armour and shields that fill the gaps other mods leave. It is standalone. All art is original (drawn by `tools/make_textures.py`, no emblems or designs from other games). It has no sound files and only uses Minecraft's own sounds by name.

It adds **wood armour**: a cheap day-one set made from logs, with a rough, jagged bark look. It's as protective as leather but wears out sooner. A matching **Wooden Shield** goes with it.

Since 0.6.0 it also adds **bone armour** (a step up from leather, made from bones) and a **ghillie suit** (leafy, nearly useless as armour, but mobs barely notice you in it).

## How it works
Armour points, wear, repair and enchanting follow the normal vanilla rules; only the numbers differ. What each full set does on top of that is under "What the sets do".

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
- **Tooltips:** every ghillie piece says how much it hides you (1.0.0). All pieces and the shield say what they do (1.1.0).
- **Ghillie limits:** it doesn't work on bosses and wardens (1.4.1). It only hides players (a zombie that picks up ghillie pieces stays visible). It only stops mobs *starting* to target you. A mob that already chases you keeps chasing within its normal range, so hide before they see you, or become a shrub (below). Mobs with their own targeting code (some modded mobs; endermen when you look at them) may ignore it. It does nothing for sound: ordinary mobs don't hear, and sneaking already hides you from the Warden and sculk sensors.
- **Recipe book (0.6.1):** every recipe unlocks in the vanilla recipe book once you hold its material (logs, bones or leaves), like vanilla armour.
- **Normal rules** for both sets: enchantability 15, all enchantments, anvil repair with bones (`c:bones`) or any leaves (`minecraft:leaves`). Equip sounds: turtle shell (bone), leather (ghillie). Neither burns as fuel. No recipe clashes in the ATM10 8.6 recipe scan.
- **Looks:** bone: pale plates with dark seams and cracks; ghillie: leaf litter with twigs and a ragged, tufted fringe; both leave the face open.

### What the sets do (1.1.0)
**Shrub disguise, full ghillie suit**
- After standing still for 2 seconds (1 second before 1.4.0) you look like a shrub to every player. The server decides, so everyone sees the same one, also players who arrive later.
- Which shrub: the most common block of the tag `cubicdreams_armory:shrub_foliage` (all leaves, also from other mods, and the Nether's wart blocks) within 7 blocks. If there is none, it goes by the place: cactus in deserts, dead bush in badlands and on beaches, mushrooms in the Nether, in mushroom fields and in caves, chorus flower in the End, otherwise acacia, jungle, spruce or oak leaves. Under water it's kelp. Datapacks can add blocks to the tag.
- You're a player again as soon as you move, jump, get hurt, attack, shoot or throw something, ride, sleep or take a piece off. Then the two seconds start again. Harmless things don't reveal you (1.4.0): opening chests, crafting, eating, trading, placing and breaking blocks, drawing a bow without shooting. What turrets and pets do for you doesn't either.
- **Mobs (1.4.0):** no mob picks a shrub as its target, even right beside it, and mobs within 48 blocks that were after you lose track. Not fooled: everything in the entity tag `cubicdreams_armory:never_fooled_by_shrubs` (bosses, by the common tag `c:bosses`, and the warden; datapacks can add to it), and for 30 seconds a mob that you've hurt. Mobs from other mods that don't use Minecraft's way of choosing a target may notice you anyway. When you walk, the suit hides 90% as before.
- Now and then, about every ten seconds, two eyes look out on the side you're looking at, and blink. That's on purpose.
- Nothing gives you away: the shrub doesn't move when you look around, has no player's shadow, and appears without a sound or leaves for others. The advancement isn't announced in the chat. With Jade installed, looking at you shows the plant's name instead of yours.
- Maps (1.3.0): with JourneyMap or FTB Chunks, a shrub isn't on the maps of other players, nearby or far away, small map or large, and also not for operators. You stay on your own map, and you're back on theirs a moment after you move. Players far away come from the server, so there the map mod and this one must be on the server too.
- What still can: other map mods, particles of potion effects, and the player list.
- You see it yourself in the third-person view (F5). In first person, leaves around the edge of the screen show that you're hidden. The inventory still shows you.
- Your size and where you can be hit don't change.
- Game rule `armoryShrubDisguise` (on by default): `/gamerule armoryShrubDisguise false` switches it off.

**Settings (1.4.0)**, in `config/cubicdreams_armory-common.toml`, or in the game: main menu, Mods, CubicDreams - Armory, Config. In multiplayer only the server's file counts. Saved changes work at once.

| Setting | Default | What it does |
|---|---|---|
| `delaySeconds` | 2.0 | how long you stand still before you're a shrub (0 to 60) |
| `attackRevealChance` | 100 | how likely an attack or a shot reveals you, in percent |
| `useRevealChance` | 0 | the same for using things, such as chests, food and villagers |
| `mineRevealChance` | 0 | the same for starting to break a block |
| `mobsIgnoreShrubs` | true | mobs don't notice a shrub; with false it's as hard to notice as you are when you walk in the suit |

**Wood**
- The full set lifts you slowly to the surface when the water is deeper than about 1.1 blocks. Sneak to go down; swimming works as usual.
- The Wooden Shield catches half of the arrows it blocks, by chance: they go to your inventory instead of bouncing off. Normal, tipped and spectral arrows; not tridents, and not arrows that can't be picked up, such as those from a bow with Infinity. An arrow from a mob counts as a normal arrow.

**Bone**
- In the full set, skeletons of every kind notice you at half the distance, like with a skeleton skull on your head. It doesn't add up with the ghillie suit, because you can't wear both in full.
- Calm wolves within 8 blocks now and then tilt their head at any piece of bone armour, as they do for a bone in your hand.

**Advancements:** "Nobody Here but Us Shrubs" (be a shrub once) and "Special Delivery" (catch an arrow with the shield).

## Dependencies and environment
- Minecraft **1.21.1**, NeoForge **21.1.1** or any newer 21.1 version. Tested with 21.1.1 and 21.1.266. No other dependencies. Works with Jade 15.10.6, JourneyMap 6.0.9 and FTB Chunks 2101.1.24, all optional.
- To build: Java **21** (built with OpenJDK 21.0.13), Gradle **9.2.1** (downloaded by `gradlew`), ModDevGradle **2.0.149**, Parchment mappings **2024.11.17**. Python **3** with Pillow (built with Pillow 13.0.0) only to redraw textures.
- Keep a local copy of the mod file and the source. Everything else is downloaded by Gradle from maven.neoforged.net and Maven Central.

## Setup
**Install:** close the game, put `cubicdreams_armory-1.21.1-1.4.1.jar` in the `mods` folder and take any older `cubicdreams_armory-*.jar` out. Worlds made with 0.5.0 or newer keep their items; version 0.5.0 gave the items new IDs, so older ones are lost.

**Remove:** delete the jar from the `mods` folder. The mod's armour and shields disappear from your worlds, so make a backup first. Its settings file `config/cubicdreams_armory-common.toml` stays; you can delete it.

**Build from source:**
```
git clone https://github.com/WickedEmbers/cubicdreams-armory && cd cubicdreams-armory
./gradlew build              # jar appears in build/libs/
./gradlew runGameTestServer  # 35 automated tests on a headless server
python3 tools/make_textures.py src/main/resources/assets/cubicdreams_armory/textures            # optional: redraw textures
python3 tools/make_mockup.py src/main/resources/assets/cubicdreams_armory/textures preview.png [wood|bone|ghillie]  # optional: preview sheet
```
The first build downloads about 1 GB (Minecraft, NeoForge) into `~/.gradle`. Delete `~/.gradle/caches` afterwards if you want it gone. Test runs create a `run/` folder in the project; delete it when done.

## How it was tested
- `./gradlew runGameTestServer` runs 35 tests: numbers, repairs, enchanting, tags and fuel, all thirteen recipes on a crafting grid with mixed woods and leaves, real hits on the armour and the shield, a zombie that has to find a player with and without the full suit, when a shrub appears, disappears and which kind it is, a real zombie beside a shrub, floating, real arrows shot at the shield, and wolves and skeletons looking at bone armour.
- All 35 pass on NeoForge 21.1.1 and 21.1.266. Inside a large modpack (ATM10 8.6 with extra mods, more than 500 in total) 34 pass; the other one checks the recipe book, and that pack switches recipe book unlocks off for every mod and for Minecraft itself.
- With a real server and two real players: the second one sees the shrub appear and disappear, also after coming back from far away. The same with JourneyMap (also with it only on the players' side) and with FTB Chunks: the hidden player is gone from the small map, from a large map that is already open, and from far away, and comes back after the disguise ends.
- Looked at in the real game: every set and every single piece on armour stands and on a player, the shield in both hands, while blocking, dropped and in an item frame, armour trims, the enchantment shimmer, the tooltips, and shrubs in seven kinds of places, also inside that modpack.

## Technical notes
- 1.4.1: `GhillieVisibility` leaves the mobs in `never_fooled_by_shrubs` alone. A wither looks for targets within 20 blocks, so the suit's 10% had left it 2. The name of the tag stayed, although it now covers the suit too.
- 1.4.0: `Config` (common settings). `ShrubDisguise.act` reveals a player by chance; it's called for `AttackEntityEvent`, direct damage, projectiles that start within 3 blocks of their owner (fishing hooks aside), `PlayerInteractEvent` and the start of breaking a block. `ShrubAndMobs` cancels `LivingChangeTargetEvent`, and on hiding it stops the running target goals of mobs nearby and clears their target. `GhillieVisibility` gives 0 for a fooled mob. The eyes are in `ShrubView.eyes`, texture `entity/shrub_eyes.png`.
- 1.3.0: `client/JourneyMapNearby` and `JourneyMapFar` are JourneyMap plugins, loaded only by JourneyMap, and use its official API (client event `ENTITY_RADAR_UPDATE_EVENT`, server event `PLAYER_RADAR_UPDATE_EVENT`); the build needs the API from JourneyMap's Maven, the game doesn't. The API of FTB Chunks can only add icons, so there are two small mixins: `EntityMapIcon.isVisible` for players nearby and `LongRangePlayerTracker.shouldTrack` on the server for those far away. `OnlyWithFtbChunks` loads them only with that mod, and none is required: if FTB Chunks changes these places, players show up on its map again, but the game doesn't break. Check this after an update of FTB Chunks.
- 1.2.0: `client/JadeShrub` is a Jade plugin, loaded only by Jade; the build needs Jade's file from Modrinth's Maven, the game doesn't. The access transformer opens `EntityRenderer.shadowRadius`, because the game draws the shadow even if the player isn't drawn. 
- 1.1.1: the shrub's eyes and their texture are gone.
- 1.1.0: `ShrubDisguise` (server: watches players in the full suit, picks the block, sends the payload `shrub_look` with entity ID and block state to everyone who tracks the player; sent again on `StartTracking`). `client/ShrubView` cancels the player's drawing in `RenderPlayerEvent.Pre` and draws the block model instead, seven scaled cubes for leaves; it also makes the screen edge (`gui/leafy_edge.png`). `WoodAndBone` holds floating, arrow catching and the wolf goal. `SetArmorItem` replaces `GhillieItem` and holds the tooltips and `wearsAll`. Tests in `CharacterTests`.
- 1.0.0: `GhillieItem` adds the tooltip, with the numbers taken from `GhillieVisibility`. `ClientSetup` is now a client-only `@Mod` class, because older NeoForge 21.1 versions don't choose the mod event bus by themselves. The oldest accepted version is `neo_version_oldest` in `gradle.properties`. `make_textures.py` draws the lids of a box only where the sides reach them.
- 0.6.1: `GhillieVisibility` returns early unless the entity is a `Player`. Recipe unlocks: `data/cubicdreams_armory/advancement/recipes/combat/<item>.json` (trigger `inventory_changed` on the material tag). Tests B8–B11.
- 0.6.0: `ModItems` also holds materials `bone` and `ghillie`; `GhillieVisibility` (game event bus) multiplies `LivingVisibilityEvent` by 0.8/0.6/0.4/0.1 for 1–4 worn ghillie pieces (checked in NeoForge 21.1.266: `LivingEntity#getVisibilityPercent` → `CommonHooks.getEntityVisibilityMultiplier`; `TargetingConditions` uses max(range × visibility, 2); `TargetGoal#canContinueToUse` ignores visibility). Worn textures `bone_layer_*.png`, `ghillie_layer_*.png`. Tests in `BoneGhillieTests`.
- Built against: Minecraft 1.21.1, NeoForge 21.1.266, ModDevGradle 2.0.149, Parchment 2024.11.17, Gradle 9.2.1, Java 21.
- Code: `src/main/java/cubicdreams/armory/` — `CubicDreamsArmory` (mod class, creative tab), `ModItems` (armour material `cubicdreams_armory:wood` in the ARMOR_MATERIAL registry; items), `client/ClientSetup` (the `minecraft:blocking` item property for our shields; vanilla registers it only for its own shield).
- Worn armour textures: `assets/cubicdreams_armory/textures/models/armor/wood_layer_1.png` / `_layer_2.png` (64×32, standard humanoid box UV layout, painted by `tools/make_textures.py`; jagged edges are transparent pixels on the last row of each piece).
- Shield model: `models/item/wooden_shield.json` (+ `_blocking`). Elements: the plate (area [-6,-11,1] to [6,11,2]) is split into boxes that follow the opaque pixels of the texture's front face, generated by `tools/make_shield_model.py` (run it again after changing the shield's silhouette; front texels x 1–12, back x 14–25 mirrored, y 1–22); handle [-1,-3,-5] to [1,3,1]. These are the vanilla `ShieldModel` boxes converted from the item renderer's flipped space, with display transforms copied from vanilla `shield.json` / `shield_blocking.json`. Texture `item/wooden_shield_model.png` (64×64; UV units of 4 px). If it renders in the wrong place, the element coordinates or display transforms are the first suspects.
- Verified in the NeoForge 21.1.266 source: armour wear = max(1, damage / 4) per piece per hit (`LivingEntity#doHurtEquipment` → `CommonHooks.onArmorHurt`); shield wear = 0 under 3 damage, else 1 + floor(damage) (`Player#hurtCurrentlyUsedShield`); `LivingShieldBlockEvent#setShieldDamage` exists but isn't used (see changelog).
- Tests: `src/gametest/` (own source set, not shipped). Template `empty` is a 5×5×5 air structure.
- License: LGPL-3.0-or-later. The texts are in `COPYING.LESSER` and `COPYING`.
