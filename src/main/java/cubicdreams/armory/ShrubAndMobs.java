package cubicdreams.armory;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Mobs don't notice a shrub, and those that were after the player lose track. Not fooled: bosses, and for a while a mob that the player has hurt. */
@EventBusSubscriber(modid = CubicDreamsArmory.MOD_ID)
public final class ShrubAndMobs {
    /** Bosses and the warden. Modpacks can add to it. */
    public static final TagKey<EntityType<?>> NEVER_FOOLED = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "never_fooled_by_shrubs"));
    /** A mob you hurt knows where you are for this long after the last hit. */
    static final int GRUDGE_TICKS = 30 * 20;
    private static final double SEARCH = 48;

    private record Grudge(UUID player, long until) {}
    private static final Map<Entity, Grudge> GRUDGES = Collections.synchronizedMap(new WeakHashMap<>());

    /** Whether this mob sees only a shrub where the player is. */
    static boolean isFooled(Entity mob, Entity target) {
        if (!(target instanceof ServerPlayer player) || ShrubDisguise.shrubOf(player) == null || !Config.MOBS.get() || mob.getType().is(NEVER_FOOLED)) return false;
        Grudge grudge = GRUDGES.get(mob);
        return grudge == null || !grudge.player.equals(player.getUUID()) || mob.level().getGameTime() > grudge.until;
    }

    @SubscribeEvent
    static void onTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() != null && isFooled(event.getEntity(), event.getNewAboutToBeSetTarget())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() == player) return;
        if (event.getEntity() instanceof Mob mob) GRUDGES.put(mob, new Grudge(player.getUUID(), mob.level().getGameTime() + GRUDGE_TICKS));
        // Hits without AttackEntityEvent, such as some from other mods. Arrows were noticed when they were shot, and turrets and the like aren't the player.
        if (event.getSource().getDirectEntity() == player) ShrubDisguise.act(player, Config.ATTACK.get());
    }

    /** Called when a player becomes a shrub, and now and then while they are one. */
    static void loseTrack(ServerPlayer player) {
        if (!Config.MOBS.get()) return;
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(SEARCH), m -> targetOf(m) == player && isFooled(m, player))) {
            // The goals first: one that is still running would pick the player again right after the disguise.
            mob.targetSelector.getAvailableGoals().stream().filter(g -> g.isRunning() && g.getGoal() instanceof TargetGoal).forEach(WrappedGoal::stop);
            mob.setTarget(null);
            if (mob.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            mob.getNavigation().stop();
        }
    }

    private static LivingEntity targetOf(Mob mob) {
        LivingEntity target = mob.getTarget();
        if (target != null || !mob.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) return target;
        return mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    private ShrubAndMobs() {}
}
