package cubicdreams.armory;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

/**
 * Ghillie suit hiding. Mobs spot a target within (their follow range × the target's visibility), with a
 * 2-block minimum (vanilla TargetingConditions). Vanilla already lowers visibility for sneaking (×0.8), invisibility and mob heads;
 * NeoForge's LivingVisibilityEvent lets us multiply it further. Each ghillie piece hides 20% (1 piece 0.8, 2 pieces 0.6, 3 pieces 0.4),
 * and the full set hides 90% (0.1). Only players are hidden (0.6.1): a mob that picks up ghillie pieces stays visible. It stacks with sneaking. It changes only when a mob starts targeting you: a mob that already chases
 * you keeps chasing within its normal follow range (vanilla TargetGoal), and mobs with their own targeting code may ignore it.
 */
@EventBusSubscriber(modid = CubicDreamsArmory.MOD_ID)
public final class GhillieVisibility {
    /** Visibility multiplier for 0 to 4 worn ghillie pieces. */
    static final double[] MULTIPLIER = {1.0, 0.8, 0.6, 0.4, 0.1};

    public static int piecesWorn(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
            if (entity.getItemBySlot(slot).getItem() instanceof ArmorItem armor && armor.getMaterial().is(ModItems.GHILLIE.getKey())) n++;
        return n;
    }

    /** How much harder to spot you are with this many pieces, in percent (for the tooltip). */
    public static int hiddenPercent(int pieces) { return (int) Math.round(100 * (1 - MULTIPLIER[pieces])); }

    @SubscribeEvent
    static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        int n = piecesWorn(event.getEntity());
        if (n > 0) event.modifyVisibility(MULTIPLIER[n]);
    }

    private GhillieVisibility() {}
}
