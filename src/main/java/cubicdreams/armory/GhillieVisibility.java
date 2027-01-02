package cubicdreams.armory;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

/**
 * Hiding from mobs. The ghillie suit: Mobs spot a target within (their follow range × the target's visibility), with a
 * 2-block minimum (vanilla TargetingConditions). Vanilla already lowers visibility for sneaking (×0.8), invisibility and mob heads;
 * NeoForge's LivingVisibilityEvent lets us multiply it further. Each ghillie piece hides 20% (1 piece 0.8, 2 pieces 0.6, 3 pieces 0.4),
 * and the full set hides 90% (0.1). Only players are hidden (0.6.1): a mob that picks up ghillie pieces stays visible. It stacks with sneaking. It changes only when a mob starts targeting you: a mob that already chases
 * you keeps chasing within its normal follow range (vanilla TargetGoal), and mobs with their own targeting code may ignore it.
 * Bosses and wardens see through the suit (1.4.1): a wither looks only 20 blocks far, so with the suit it ignored players 3 blocks away.
 * As a shrub you hide completely, see {@link ShrubAndMobs}.
 */
@EventBusSubscriber(modid = CubicDreamsArmory.MOD_ID)
public final class GhillieVisibility {
    /** Visibility multiplier for 0 to 4 worn ghillie pieces. */
    static final double[] MULTIPLIER = {1.0, 0.8, 0.6, 0.4, 0.1};
    /** Full bone set: skeletons take you for one of theirs, as with a skeleton skull on your head in Minecraft itself. */
    static final double BONE_FOR_SKELETONS = 0.5;

    /** How much harder to spot you are with this many pieces, in percent (for the tooltip). */
    public static int hiddenPercent(int pieces) { return (int) Math.round(100 * (1 - MULTIPLIER[pieces])); }

    @SubscribeEvent
    static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getLookingEntity() != null && event.getLookingEntity().getType().is(ShrubAndMobs.NEVER_FOOLED)) return;
        int n = SetArmorItem.piecesWorn(player, ModItems.GHILLIE);
        if (event.getLookingEntity() != null && ShrubAndMobs.isFooled(event.getLookingEntity(), player)) event.modifyVisibility(0);
        else if (n > 0) event.modifyVisibility(MULTIPLIER[n]);
        else if (event.getLookingEntity() != null && event.getLookingEntity().getType().is(EntityTypeTags.SKELETONS) && SetArmorItem.wearsAll(player, ModItems.BONE))
            event.modifyVisibility(BONE_FOR_SKELETONS);
    }

    private GhillieVisibility() {}
}
