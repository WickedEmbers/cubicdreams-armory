# CubicDreams - Armory

<img src="docs/images/logo.png" alt="Logo of Armory" width="160">

*A small dream from the CubicDreams collection, by WickedEmbers. Made with AI tools, for fun, and free for the community.*

Three sets of early armour for Minecraft 1.21.1 (NeoForge), and a shield to go with the first one. Small, simple, and made to fill the gap before your first iron.

## What's in it

| Set | Armour | Made from | What it's for |
|---|---|---|---|
| **Wood**, with a Wooden Shield | 7, like leather | logs | Your very first day. It wears out quickly, but it floats. |
| **Bone** | 10, between leather and chainmail | bones | A step up from leather, without cows. Skeletons take you for one of theirs. |
| **Ghillie suit** | 4 | leaves and sticks | Hiding. Mobs barely notice you in the full suit, and players see a shrub. |

- Any log, plank or leaf works, also from other mods.
- Enchanting and repairing follow Minecraft's normal rules.
- The ghillie suit only helps *before* a mob has seen you. Once it's chasing you, run.
- It works without touching any settings. If you want to change how the shrub works, there's a small settings file. The recipes show up in the recipe book, and in JEI or EMI if you have one of them.

The full numbers, recipes and rules are in the [guide](GUIDE.md).

## Become a shrub

Put on the whole ghillie suit and stand still for two seconds. Everyone else now sees a shrub where you were, of the kind that grows around you: cherry leaves in a cherry grove, a cactus in the desert, snow on top in the cold. Your name and your shadow are gone too, and nobody hears you hide. You also vanish from other players' maps in JourneyMap and FTB Chunks for as long as you're a shrub.

Mobs don't notice you at all now, and those that were after you lose track. Only bosses and wardens aren't fooled, not even by the suit itself, and a mob you've hit still comes for you.

You can look around, open chests, craft and eat in there. Walk, jump, attack, shoot or get hurt, and you're a player again in a puff of leaves. And if someone looks closely: now and then, two eyes peek out and blink.

You can still be hit where you stand. How long you have to stand still, what reveals you and whether mobs are fooled is up to you, in the settings. If it's too sneaky for your server, switch it off with `/gamerule armoryShrubDisguise false`.

## Small things to find

- The full **wooden** set carries you to the surface of deep water. Sneak to dive.
- About half of the arrows you block with the **Wooden Shield** get stuck in it, and then they're yours.
- In the full **bone** set, skeletons notice you at half the distance. Wolves find it very interesting.
- Two advancements.

## Pictures

![Three shrubs in a forest, a desert and a cherry grove](docs/images/shrubs.png)

*Three players, standing still. Now and then they peek out.*

![A forest with a zombie, seen through a frame of leaves](docs/images/screen-edge.png)

*What you see yourself: the leaves around the screen tell you that you're hidden.*

![Wood, bone and ghillie armour next to each other](docs/images/three-sets.png)

*Wood with its shield, bone, and the ghillie suit.*

![A player in a ghillie suit, a few blocks from a zombie that looks the other way](docs/images/hiding.png)

*In the full suit, a zombie notices you at 3.5 blocks instead of 35.*

![A player in bone armour between two wolves; one tilts its head](docs/images/wolves.png)

*Wolves find bone armour very interesting.*

![A player in wooden armour floating in a pond](docs/images/floating.png)

*Wood floats.*

![A player holding up the Wooden Shield](docs/images/shield.png)

*The Wooden Shield. Half of the arrows get stuck in it, and you keep them.*

![The inventory with all items and the tooltip of the Ghillie Tunic](docs/images/tooltip.png)

*All thirteen items. The tooltips tell you what each set does.*

## Install

1. You need Minecraft 1.21.1 with NeoForge 21.1.1 or a newer 21.1 version.
2. Download the newest file from [Releases](https://github.com/WickedEmbers/cubicdreams-armory/releases/latest) and put it in your `mods` folder.
3. On a server, the server and every player need the same version.

Removing the mod also removes its items from your world, so make a backup first.

## Questions and bugs

Please open an [issue on GitHub](https://github.com/WickedEmbers/cubicdreams-armory/issues). Everything there is public, so leave out private details.

## Build it yourself

You need Java 21. Run `./gradlew build`; the mod file appears in `build/libs/`. More is in the [guide](GUIDE.md).

## License

LGPL-3.0-or-later. The texts are in `COPYING.LESSER` and `COPYING`.

---

**A word on balance**

I make these mods for fun, mostly with All the Mods 10 and a pile of extra mods in mind. Most of them haven't been tested for balance, so some items may be too strong, too weak, or pair oddly with other mods. If something feels off, tell me on [GitHub](https://github.com/WickedEmbers/cubicdreams-armory/issues). And if it's gloriously overpowered, enjoy it while it lasts!

---

This mod was dreamed up and shaped by me, first for my own world and the friends I play with. It's a passion project, and I want to share it with the world in the hope that someone finds some joy in it.

I made it with AI tools, which did much of the heavy lifting: most of the code, textures and texts come from them. The direction and the play-testing are mine, and so are most of the ideas.

This mod is made purely for entertainment. If you recognize your own work in here, please tell me in an [issue on GitHub](https://github.com/WickedEmbers/cubicdreams-armory/issues), and I'll credit or remove it.

Free and open under LGPL 3.0: use it, change it, carry it on, and keep it open for others.

– WickedEmbers

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
