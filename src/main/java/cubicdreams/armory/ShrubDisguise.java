package cubicdreams.armory;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Stand still for two seconds in the full ghillie suit, and everyone sees a shrub of the kind that grows around you.
 * Moving, getting hurt and attacking reveal you; opening chests and other harmless things don't (chances in {@link Config}).
 * The server decides who is a shrub and which one, so all players see the same; the drawing is in client/ShrubView.
 * For players it is only a look: size and hits stay as they are. What mobs make of it is in {@link ShrubAndMobs}.
 */
@EventBusSubscriber(modid = CubicDreamsArmory.MOD_ID)
public final class ShrubDisguise {
    private static final int REACH = 7;
    /** An arrow that starts this close to its owner was shot by hand, not by a turret or a pet. */
    private static final double BY_HAND = 3;
    /** Blocks that make a good shrub when they are nearby: all leaves, and the wart blocks of the Nether's forests. Modpacks can add to it. */
    public static final TagKey<Block> FOLIAGE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "shrub_foliage"));
    public static GameRules.Key<GameRules.BooleanValue> rule;

    private static final class Watch { Vec3 at; Level level; int still; long used = -1; BlockState shrub; }
    private static final Map<UUID, Watch> WATCHED = new ConcurrentHashMap<>();

    /** Tells the players who can see it that this player looks like a shrub now, or, with air, like a player again. */
    public record Look(int entity, BlockState shrub) implements CustomPacketPayload {
        public static final Type<Look> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "shrub_look"));
        public static final StreamCodec<ByteBuf, Look> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Look::entity,
                ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY), Look::shrub, Look::new);
        @Override public Type<Look> type() { return TYPE; }
    }

    /** Set by the client; a server never receives this. */
    public static Consumer<Look> onLook = look -> {};

    static void registerPayload(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Look.TYPE, Look.CODEC, (look, context) -> onLook.accept(look));
    }

    static void registerRule() { rule = GameRules.register("armoryShrubDisguise", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)); }

    /** What this player looks like at the moment, or null for a player. Only on the server. */
    public static BlockState shrubOf(ServerPlayer player) {
        Watch w = WATCHED.get(player.getUUID());
        return w == null ? null : w.shrub;
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) tick(player);
    }

    static void tick(ServerPlayer player) {
        Watch w = WATCHED.get(player.getUUID());
        if (!canHide(player)) {
            if (w != null) { reveal(player, w); WATCHED.remove(player.getUUID()); }
            return;
        }
        if (w == null) WATCHED.put(player.getUUID(), w = new Watch());
        if (w.level != player.level() || !player.position().equals(w.at)) {
            reveal(player, w);
            w.level = player.level(); w.at = player.position(); w.still = 0;
        } else if (w.shrub == null && ++w.still >= Config.delayTicks()) {
            w.shrub = pick(player.serverLevel(), player.blockPosition());
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new Look(player.getId(), w.shrub));
            WoodAndBone.award(player, "just_a_shrub");
            ShrubAndMobs.loseTrack(player);
        } else if (w.shrub != null && player.tickCount % 20 == 0) ShrubAndMobs.loseTrack(player);
    }

    /** The player does something that reveals them with this chance, in percent. Then the wait starts again. */
    static void act(ServerPlayer player, int chance) {
        Watch w = WATCHED.get(player.getUUID());
        if (w == null || chance <= 0 || player.getRandom().nextInt(100) >= chance) return;
        reveal(player, w);
        w.still = 0;
    }

    @SubscribeEvent
    static void onAttack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) act(player, Config.ATTACK.get());
    }

    /** Shooting and throwing, also with weapons and spells from other mods. */
    @SubscribeEvent
    static void onShot(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && !event.loadedFromDisk() && event.getEntity() instanceof Projectile shot && !(shot instanceof FishingHook)
                && shot.getOwner() instanceof ServerPlayer player && shot.distanceToSqr(player.getEyePosition()) < BY_HAND * BY_HAND) act(player, Config.ATTACK.get());
    }

    @SubscribeEvent
    static void onUse(PlayerInteractEvent.RightClickBlock event) { use(event); }
    @SubscribeEvent
    static void onUse(PlayerInteractEvent.RightClickItem event) { use(event); }
    @SubscribeEvent
    static void onUse(PlayerInteractEvent.EntityInteract event) { use(event); }

    /** One click can be several of these events, one for each hand for example. It counts once. */
    private static void use(PlayerInteractEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Watch w = WATCHED.get(player.getUUID());
        if (w == null || w.used == player.level().getGameTime()) return;
        w.used = player.level().getGameTime();
        act(player, Config.USE.get());
    }

    @SubscribeEvent
    static void onMine(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) act(player, Config.MINE.get());
    }

    private static boolean canHide(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && p.onGround() && !p.isPassenger() && !p.isSleeping() && p.hurtTime == 0
                && SetArmorItem.wearsAll(p, ModItems.GHILLIE) && p.level().getGameRules().getBoolean(rule);
    }

    private static void reveal(ServerPlayer player, Watch w) {
        if (w.shrub == null) return;
        w.shrub = null;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new Look(player.getId(), Blocks.AIR.defaultBlockState()));
    }

    /** Someone who comes closer later sees the shrub too. */
    @SubscribeEvent
    static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer hidden && event.getEntity() instanceof ServerPlayer viewer) {
            BlockState shrub = shrubOf(hidden);
            if (shrub != null) PacketDistributor.sendToPlayer(viewer, new Look(hidden.getId(), shrub));
        }
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) { WATCHED.remove(event.getEntity().getUUID()); }

    /** The most common foliage nearby, also from other mods. Where nothing grows, something that fits the place. */
    public static BlockState pick(Level level, BlockPos pos) {
        if (level.getFluidState(pos).is(FluidTags.WATER)) return Blocks.KELP_PLANT.defaultBlockState();
        Map<Block, Integer> count = new LinkedHashMap<>();
        Map<Block, BlockState> seen = new LinkedHashMap<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-REACH, -3, -REACH), pos.offset(REACH, REACH, REACH))) {
            if (!level.isLoaded(p)) continue;
            BlockState state = level.getBlockState(p);
            if (!state.is(FOLIAGE) || state.getRenderShape() != RenderShape.MODEL) continue;
            count.merge(state.getBlock(), 1, Integer::sum);
            seen.putIfAbsent(state.getBlock(), state);
        }
        var most = count.entrySet().stream().max(Map.Entry.comparingByValue());
        if (most.isPresent()) return seen.get(most.get().getKey());

        var biome = level.getBiome(pos);
        Block block;
        if (biome.is(BiomeTags.IS_NETHER)) block = Blocks.BROWN_MUSHROOM;
        else if (biome.is(BiomeTags.IS_END)) block = Blocks.CHORUS_FLOWER;
        else if (biome.is(Tags.Biomes.IS_MUSHROOM)) block = Blocks.RED_MUSHROOM;
        else if (pos.getY() < level.getSeaLevel() - 8 && !level.canSeeSky(pos)) block = Blocks.BROWN_MUSHROOM;
        else if (biome.is(Tags.Biomes.IS_DESERT)) block = Blocks.CACTUS;
        else if (biome.is(BiomeTags.IS_BADLANDS) || biome.is(BiomeTags.IS_BEACH)) block = Blocks.DEAD_BUSH;
        else if (biome.is(BiomeTags.IS_SAVANNA)) block = Blocks.ACACIA_LEAVES;
        else if (biome.is(BiomeTags.IS_JUNGLE)) block = Blocks.JUNGLE_LEAVES;
        else if (biome.is(BiomeTags.IS_TAIGA) || biome.value().coldEnoughToSnow(pos)) block = Blocks.SPRUCE_LEAVES;
        else block = Blocks.OAK_LEAVES;
        return block.defaultBlockState();
    }

    private ShrubDisguise() {}
}
