package cubicdreams.armory;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/cubicdreams_armory-common.toml, written with these defaults at the first start. On a server, the server's file counts. Saved changes work at once. */
public final class Config {
    private static final ModConfigSpec.DoubleValue DELAY;
    static final ModConfigSpec.IntValue ATTACK, USE, MINE;
    static final ModConfigSpec.BooleanValue MOBS;
    static final ModConfigSpec SPEC;

    static {
        var b = new ModConfigSpec.Builder();
        b.comment("The shrub you become when you stand still in the full ghillie suit.", "In multiplayer, only the file on the server counts. Moving and taking damage always reveal you.").push("shrub");
        DELAY = b.comment("How many seconds you have to stand still before you become a shrub.").defineInRange("delaySeconds", 2.0, 0.0, 60.0);
        ATTACK = b.comment("How likely it is, in percent, that an attack or a shot reveals you. 100 = always, 0 = never.").defineInRange("attackRevealChance", 100, 0, 100);
        USE = b.comment("The same for using things: opening a chest or a crafting table, placing a block, eating, trading.").defineInRange("useRevealChance", 0, 0, 100);
        MINE = b.comment("The same for starting to break a block.").defineInRange("mineRevealChance", 0, 0, 100);
        MOBS = b.comment("Mobs don't notice a shrub at all, and those that were after you lose track. A mob you hit still comes for you for a while,",
                "and bosses and wardens are never fooled. With false, a shrub is as hard to notice as you are when you walk in the suit.").define("mobsIgnoreShrubs", true);
        b.pop();
        SPEC = b.build();
    }

    static int delayTicks() { return (int) Math.round(DELAY.get() * 20); }

    private Config() {}
}
