package cubicdreams.armory.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import cubicdreams.armory.CubicDreamsArmory;
import cubicdreams.armory.ShrubDisguise;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Draws players as shrubs, and the leafy edge on your own screen. A shrub should not give the player away: it stands perfectly still,
 * has no shadow of a player, and appears without a sound for everyone but the player in it. The one exception is the eyes that look out
 * now and then, because they are fun.
 */
@EventBusSubscriber(modid = CubicDreamsArmory.MOD_ID, value = Dist.CLIENT)
public final class ShrubView {
    private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "textures/entity/shrub_eyes.png");
    private static final ResourceLocation EDGE = ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "textures/gui/leafy_edge.png");
    private static final int EDGE_W = 256, EDGE_H = 144, FADE = 12;
    /** A bush is made of blocks of leaves in different sizes: x, y, z, size, turn. The first is the big one below, where the eyes are; the last carries snow. */
    private static final float[][] BUSH = {{0, 0, 0, 1, 0}, {0.42F, 0, 0.42F, 0.55F, 25}, {-0.44F, 0, -0.4F, 0.6F, 60}, {-0.42F, 0, 0.44F, 0.45F, 35}, {0.4F, 0, -0.44F, 0.5F, 50},
            {0.06F, 0.7F, -0.05F, 0.8F, 40}, {-0.04F, 1.28F, 0.05F, 0.5F, 15}};

    private static final Map<Integer, BlockState> SHRUBS = new HashMap<>();
    private static final Map<PlayerRenderer, Float> NO_SHADOW = new HashMap<>();
    private static float edge, edgeO;
    private static int edgeColor = 0x5E8C31;

    /** The shrub that this entity looks like, or null. */
    static BlockState shrubOf(Entity entity) { return SHRUBS.get(entity.getId()); }

    /** Maps leave hidden players out, except you on your own map. */
    public static boolean isHiddenFromMaps(Entity entity) { return entity != Minecraft.getInstance().player && shrubOf(entity) != null; }

    static void onLook(ShrubDisguise.Look look) {
        boolean hides = !look.shrub().isAir();
        BlockState before = hides ? SHRUBS.put(look.entity(), look.shrub()) : SHRUBS.remove(look.entity());
        refreshOpenMap();
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Entity entity = level == null ? null : level.getEntity(look.entity());
        if (entity == null || (before == null) != hides) return;
        if (hides && entity != mc.player) return;   // nobody else hears or sees you hide
        BlockState state = hides ? look.shrub() : before;
        var sound = state.getSoundType(level, entity.blockPosition(), entity);
        level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), hides ? sound.getPlaceSound() : sound.getBreakSound(), SoundSource.PLAYERS,
                0.5F, 0.9F + level.random.nextFloat() * 0.2F, false);
        if (hides) return;
        for (int i = 0; i < 24; i++)
            level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state).setPos(entity.blockPosition()), entity.getRandomX(0.9), entity.getRandomY(), entity.getRandomZ(0.9),
                    level.random.nextGaussian() * 0.1, 0.1, level.random.nextGaussian() * 0.1);
    }

    /** FTB Chunks collects the icons of its large map only once in a while; this makes it look again. Its API has this only for the small map. */
    private static void refreshOpenMap() {
        if (!ModList.get().isLoaded("ftbchunks")) return;
        try {
            Class.forName("dev.ftb.mods.ftbchunks.client.gui.LargeMapScreen").getMethod("refreshIconsIfOpen").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            // Another version of FTB Chunks: an open map changes a little later.
        }
    }

    @SubscribeEvent
    static void onLeave(EntityLeaveLevelEvent event) { if (event.getLevel().isClientSide()) SHRUBS.remove(event.getEntity().getId()); }

    @SubscribeEvent
    static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) { SHRUBS.clear(); edge = edgeO = 0; }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        BlockState own = SHRUBS.get(mc.player.getId());
        edgeO = edge;
        edge = Mth.clamp(edge + (own != null ? 1F : -2F) / FADE, 0, 1);
        if (own != null) {
            int c = mc.getBlockColors().getColor(own, mc.level, mc.player.blockPosition(), 0);
            edgeColor = c != -1 ? c : own.getMapColor(mc.level, mc.player.blockPosition()).col;
        }
    }

    @SubscribeEvent
    static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        PlayerRenderer renderer = event.getRenderer();
        Float shadow = NO_SHADOW.remove(renderer);   // the game draws the shadow after this event, with one size for all players
        if (shadow != null) renderer.shadowRadius = shadow;
        BlockState shrub = shrubOf(player);
        if (shrub == null) return;
        if (player == Minecraft.getInstance().player && event.getPackedLight() == LightTexture.FULL_BRIGHT && Minecraft.getInstance().screen != null) return;   // the figure in the inventory keeps showing you
        event.setCanceled(true);
        NO_SHADOW.put(renderer, renderer.shadowRadius);
        renderer.shadowRadius = 0;
        draw(player, shrub, event.getPartialTick(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
    }

    private static void draw(Player player, BlockState state, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float half = 0.2F;   // from the middle to the side that the eyes are on
        Level level = player.level();
        BlockPos pos = player.blockPosition();
        if (state.is(ShrubDisguise.FOLIAGE) || state.is(Blocks.CHORUS_FLOWER)) {
            half = 0.5F;
            for (float[] b : BUSH) block(level, state, b[1] < 0.5F ? pos : pos.above(), pose, buffers, b[0], b[1], b[2], b[3], b[4]);
            if (level.canSeeSky(pos.above()) && level.getBiome(pos).value().coldEnoughToSnow(pos)) {
                float[] top = BUSH[BUSH.length - 1];
                block(level, Blocks.SNOW.defaultBlockState(), pos.above(), pose, buffers, top[0], top[1] + top[3], top[2], top[3], top[4]);
            }
        } else if (state.is(Blocks.CACTUS) || state.is(Blocks.KELP_PLANT)) {   // two on top of each other
            if (state.is(Blocks.CACTUS)) half = 0.44F * 0.95F;
            block(level, state, pos, pose, buffers, 0, 0, 0, 0.95F, 0);
            block(level, state.is(Blocks.CACTUS) ? state : Blocks.KELP.defaultBlockState(), pos.above(), pose, buffers, 0, 0.95F, 0, 0.95F, 0);
        } else {   // one big plant
            block(level, state, pos, pose, buffers, 0, 0, 0, state.getBlock() instanceof MushroomBlock ? 2.8F : 1.9F, 0);
        }
        eyes(player, player.tickCount + partial, partial, half, pose, buffers, light);
    }

    private static void block(Level level, BlockState state, BlockPos pos, PoseStack pose, MultiBufferSource buffers, float x, float y, float z, float scale, float turn) {
        var dispatcher = Minecraft.getInstance().getBlockRenderer();
        var model = dispatcher.getBlockModel(state);
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(turn));
        pose.scale(scale, scale, scale);
        var shift = state.getOffset(level, pos);   // plants stand a little off centre in the world; here they shouldn't
        pose.translate(-0.5 - shift.x, -shift.y, -0.5 - shift.z);
        for (RenderType type : model.getRenderTypes(state, RandomSource.create(42), ModelData.EMPTY))
            dispatcher.getModelRenderer().tesselateBlock(level, model, state, pos, pose, buffers.getBuffer(RenderTypeHelper.getMovingBlockRenderType(type)), false,
                    RandomSource.create(), 42, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, type);
        pose.popPose();
    }

    /** Every ten seconds or so, two eyes look out for a moment, blink, and are gone. They sit on the side the player is looking at. */
    private static void eyes(Player player, float time, float partial, float half, PoseStack pose, MultiBufferSource buffers, int light) {
        float t = (time + player.getId() * 37) % 200;
        if (t > 44 || t > 20 && t < 24) return;
        float yaw = Mth.wrapDegrees(Mth.rotLerp(partial, player.yHeadRotO, player.yHeadRot));
        float side = Math.round(yaw / 90F) * 90F;
        float along = Mth.clamp(half * (float) Math.tan((yaw - side) * Mth.DEG_TO_RAD), -half + 0.2F, half - 0.2F);
        if (half < 0.25F) { side = yaw; along = 0; }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-side));
        pose.translate(-along, 0.74, half + (half == 0.5F ? 0.14F : 0.012F));
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(EYES));
        PoseStack.Pose last = pose.last();
        corner(out, last, -0.1875F, -0.0625F, 0, 1, light);
        corner(out, last, 0.1875F, -0.0625F, 1, 1, light);
        corner(out, last, 0.1875F, 0.0625F, 1, 0, light);
        corner(out, last, -0.1875F, 0.0625F, 0, 0, light);
        pose.popPose();
    }

    private static void corner(VertexConsumer out, PoseStack.Pose pose, float x, float y, float u, float v, int light) {
        out.addVertex(pose, x, y, 0).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }

    /** Leaves around the edge of your own screen, in the colour of the shrub: this is how you know you're hidden. */
    static void drawEdge(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        float a = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), edgeO, edge);
        if (a <= 0 || !mc.options.getCameraType().isFirstPerson() || mc.options.hideGui) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor((edgeColor >> 16 & 255) / 255F, (edgeColor >> 8 & 255) / 255F, (edgeColor & 255) / 255F, a);
        graphics.blit(EDGE, 0, 0, graphics.guiWidth(), graphics.guiHeight(), 0, 0, EDGE_W, EDGE_H, EDGE_W, EDGE_H);
        graphics.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    private ShrubView() {}
}
