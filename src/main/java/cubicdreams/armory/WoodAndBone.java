package cubicdreams.armory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.EnumSet;

/** What wood and bone do besides protecting: wood floats and catches arrows, and wolves can't take their eyes off bones. */
@EventBusSubscriber(modid = CubicDreamsArmory.MOD_ID)
public final class WoodAndBone {
    /** Deep enough that a standing player's head is still above the water when it starts to lift. */
    static final double FLOAT_DEPTH = 1.1, FLOAT_SPEED = 0.12;
    static final float CATCH_CHANCE = 0.5F;

    /** The full wooden set lifts you to the surface. Sneaking, swimming and flying work as usual. The player's own game moves the player. */
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.isControlledByLocalInstance()) floatUp(player);
    }

    static void floatUp(Player player) {
        if (player.getFluidHeight(FluidTags.WATER) <= FLOAT_DEPTH || player.isShiftKeyDown() || player.isSwimming() || player.isPassenger()
                || player.isSpectator() || player.getAbilities().flying || !SetArmorItem.wearsAll(player, ModItems.WOOD)) return;
        Vec3 v = player.getDeltaMovement();
        if (v.y < FLOAT_SPEED) player.setDeltaMovement(v.x, Math.min(FLOAT_SPEED, v.y + 0.04), v.z);
    }

    @SubscribeEvent
    static void onShieldBlock(LivingShieldBlockEvent event) {
        if (event.getBlocked() && event.getEntity() instanceof ServerPlayer player && player.getUseItem().getItem() instanceof WoodenShieldItem
                && event.getDamageSource().getDirectEntity() instanceof AbstractArrow arrow && player.getRandom().nextFloat() < CATCH_CHANCE)
            catchArrow(player, arrow);
    }

    /** The arrow is yours now. Not a trident, and not an arrow that nobody could pick up again (from a bow with Infinity, for example). */
    static boolean catchArrow(ServerPlayer player, AbstractArrow arrow) {
        if (arrow.getType() != EntityType.ARROW && arrow.getType() != EntityType.SPECTRAL_ARROW || arrow.isRemoved()) return false;
        boolean fromPlayer = arrow.getOwner() instanceof Player;
        if (fromPlayer && arrow.pickup != AbstractArrow.Pickup.ALLOWED) return false;
        ItemStack stack = fromPlayer ? arrow.getPickupItemStackOrigin().copyWithCount(1) : new ItemStack(Items.ARROW);
        arrow.discard();
        if (!player.getInventory().add(stack)) player.drop(stack, false);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ARROW_HIT, SoundSource.PLAYERS, 0.7F, 0.8F);
        award(player, "shield_quiver");
        return true;
    }

    static void award(ServerPlayer player, String name) {
        var advancement = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, name));
        if (advancement != null) player.getAdvancements().award(advancement, "done");
    }

    @SubscribeEvent
    static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof Wolf wolf) wolf.goalSelector.addGoal(9, new AdmireBones(wolf));
    }

    /** A calm wolf tilts its head at a player in bone armour, as it does for a bone in the hand. */
    static final class AdmireBones extends Goal {
        private static final double RANGE = 8;
        private final Wolf wolf;
        private Player player;
        private int time;

        AdmireBones(Wolf wolf) { this.wolf = wolf; setFlags(EnumSet.of(Flag.LOOK)); }

        private boolean admirable(Entity p) {
            return p instanceof Player q && q.isAlive() && !q.isSpectator() && wolf.distanceToSqr(q) < RANGE * RANGE && wolf.getTarget() == null
                    && !wolf.isAngry() && SetArmorItem.piecesWorn(q, ModItems.BONE) > 0;
        }

        @Override public boolean canUse() {
            if (wolf.getRandom().nextInt(reducedTickDelay(60)) != 0) return false;
            player = wolf.level().getNearestPlayer(wolf, RANGE);
            return admirable(player);
        }
        @Override public boolean canContinueToUse() { return time > 0 && admirable(player); }
        @Override public void start() { wolf.setIsInterested(true); time = adjustedTickDelay(60 + wolf.getRandom().nextInt(60)); }
        @Override public void stop() { wolf.setIsInterested(false); player = null; }
        @Override public void tick() { wolf.getLookControl().setLookAt(player, 10.0F, wolf.getMaxHeadXRot()); time--; }
    }

    private WoodAndBone() {}
}
