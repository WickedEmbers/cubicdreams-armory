package cubicdreams.armory;

import cubicdreams.armory.gametest.TestPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** 1.1.0: the shrub disguise and what wood and bone can do. In the mod's own package, to reach its insides. */
@GameTestHolder(CubicDreamsArmory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CharacterTests {
    private static final String EMPTY = "empty";
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final List<Item> GHILLIE = List.of(ModItems.GHILLIE_HOOD.get(), ModItems.GHILLIE_TUNIC.get(), ModItems.GHILLIE_LEGGINGS.get(), ModItems.GHILLIE_BOOTS.get());
    private static final List<Item> BONE = List.of(ModItems.BONE_HELMET.get(), ModItems.BONE_CHESTPLATE.get(), ModItems.BONE_LEGGINGS.get(), ModItems.BONE_BOOTS.get());
    private static final List<Item> WOOD = List.of(ModItems.WOODEN_HELMET.get(), ModItems.WOODEN_CHESTPLATE.get(), ModItems.WOODEN_LEGGINGS.get(), ModItems.WOODEN_BOOTS.get());

    private static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }

    private static TestPlayer dressed(GameTestHelper h, List<Item> set) {
        TestPlayer p = TestPlayer.at(h, 2.5, 1, 2.5);
        for (int i = 0; i < 4; i++) p.setItemSlot(SLOTS[i], new ItemStack(set.get(i)));
        p.setOnGround(true);
        return p;
    }

    private static void still(TestPlayer p, int ticks) { for (int i = 0; i < ticks; i++) ShrubDisguise.tick(p); }

    /** D1: a shrub after two seconds, not before; and a player again after anything that would give you away. */
    @GameTest(template = EMPTY)
    public static void shrubAfterTwoSeconds(GameTestHelper h) {
        TestPlayer p = dressed(h, GHILLIE);
        still(p, ShrubDisguise.STILL_TICKS);
        check(h, ShrubDisguise.shrubOf(p) == null, "not yet a shrub");
        still(p, 1);
        check(h, ShrubDisguise.shrubOf(p) != null, "a shrub after two seconds");
        p.setYRot(90); p.setXRot(30); still(p, 1);
        check(h, ShrubDisguise.shrubOf(p) != null, "looking around is fine");
        List<Runnable> giveaways = List.of(() -> p.setPos(p.getX() + 0.05, p.getY(), p.getZ()), () -> p.swing(InteractionHand.MAIN_HAND),
                () -> p.hurtTime = 5, () -> p.setOnGround(false), () -> p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY));
        for (int i = 0; i < giveaways.size(); i++) {
            giveaways.get(i).run(); still(p, 1);
            check(h, ShrubDisguise.shrubOf(p) == null, "giveaway " + i + " ends the disguise");
            p.swinging = false; p.hurtTime = 0; p.setOnGround(true); p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.GHILLIE_BOOTS.get()));
            still(p, ShrubDisguise.STILL_TICKS + 1);
            check(h, ShrubDisguise.shrubOf(p) != null, "a shrub again after giveaway " + i);
        }
        h.succeed();
    }

    /** D2: three pieces are not enough. */
    @GameTest(template = EMPTY)
    public static void shrubNeedsTheFullSuit(GameTestHelper h) {
        TestPlayer p = dressed(h, GHILLIE);
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.BONE_HELMET.get()));
        still(p, 100);
        check(h, ShrubDisguise.shrubOf(p) == null, "no shrub with three pieces");
        h.succeed();
    }

    /** D3: the game rule switches it off, also for someone who is a shrub already. */
    @GameTest(template = EMPTY, batch = "rule")
    public static void shrubGameRule(GameTestHelper h) {
        TestPlayer p = dressed(h, GHILLIE);
        still(p, 50);
        var rule = h.getLevel().getGameRules().getRule(ShrubDisguise.rule);
        check(h, rule.get() && ShrubDisguise.shrubOf(p) != null, "on by default");
        rule.set(false, h.getLevel().getServer());
        still(p, 50);
        boolean off = ShrubDisguise.shrubOf(p) == null;
        rule.set(true, h.getLevel().getServer());
        check(h, off, "off when the rule is off");
        h.succeed();
    }

    private static void shrubBeside(GameTestHelper h, Block most, Block fewer) {
        for (int i = 0; i < 3; i++) h.setBlock(new BlockPos(i, 1, 0), most);
        h.setBlock(new BlockPos(0, 1, 4), fewer);
        Block got = ShrubDisguise.pick(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 2))).getBlock();
        check(h, got == most, "the most common foliage nearby is " + most + ", got " + got);
    }

    /** D4: the shrub is of the kind that grows around you, and kelp under water. Alone in its batch: it looks seven blocks far. */
    @GameTest(template = EMPTY, batch = "shrubs")
    public static void shrubFitsThePlace(GameTestHelper h) {
        shrubBeside(h, Blocks.CHERRY_LEAVES, Blocks.OAK_LEAVES);
        shrubBeside(h, Blocks.WARPED_WART_BLOCK, Blocks.BIRCH_LEAVES);
        h.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
        check(h, ShrubDisguise.pick(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 2))).is(Blocks.KELP_PLANT), "kelp under water");
        for (BlockPos b : BlockPos.betweenClosed(0, 1, 0, 4, 2, 4)) h.setBlock(b, Blocks.AIR);
        h.succeed();
    }

    /** D5: skeletons, and only skeletons, notice a full bone set at half the distance. */
    @GameTest(template = EMPTY)
    public static void skeletonsTakeYouForAFriend(GameTestHelper h) {
        TestPlayer p = dressed(h, BONE);
        var skeleton = h.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 1, 4));
        var spider = h.spawnWithNoFreeWill(EntityType.SPIDER, new BlockPos(3, 1, 4));
        check(h, p.getVisibilityPercent(skeleton) == 0.5, "skeleton 0.5, was " + p.getVisibilityPercent(skeleton));
        check(h, p.getVisibilityPercent(spider) == 1.0, "spider 1, was " + p.getVisibilityPercent(spider));
        p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        check(h, p.getVisibilityPercent(skeleton) == 1.0, "three pieces do nothing");
        h.succeed();
    }

    private static void fence(GameTestHelper h, BlockPos middle) {
        for (BlockPos b : BlockPos.betweenClosed(middle.offset(-1, -1, -1), middle.offset(1, 1, 1)))
            if (b.getX() != middle.getX() || b.getZ() != middle.getZ()) h.setBlock(b, Blocks.GLASS);
    }

    /** D6: a calm wolf tilts its head at bone armour. */
    @GameTest(template = EMPTY, batch = "wolf", timeoutTicks = 1200)
    public static void wolvesAdmireBones(GameTestHelper h) {
        TestPlayer p = dressed(h, BONE);
        h.getLevel().players().add(p);
        fence(h, new BlockPos(2, 1, 3));   // a wolf that strolls out of the test area is frozen by the game
        var wolf = h.spawn(EntityType.WOLF, new BlockPos(2, 1, 3));
        h.succeedWhen(() -> {
            check(h, wolf.isInterested(), "the wolf is interested");
            h.getLevel().players().remove(p);
        });
    }

    /** D7: the wooden set lifts you in deep water, unless you sneak; other armour doesn't. */
    @GameTest(template = EMPTY)
    public static void woodFloats(GameTestHelper h) {
        for (BlockPos b : BlockPos.betweenClosed(1, 1, 1, 3, 4, 3)) h.setBlock(b, b.getX() == 2 && b.getZ() == 2 ? Blocks.WATER : Blocks.GLASS);
        for (var set : List.of(WOOD, BONE)) {
            TestPlayer p = dressed(h, set);
            p.updateFluidHeightAndDoFluidPushing();
            p.setDeltaMovement(Vec3.ZERO);
            for (int i = 0; i < 10; i++) WoodAndBone.floatUp(p);
            double up = p.getDeltaMovement().y;
            check(h, set == WOOD ? up == WoodAndBone.FLOAT_SPEED : up == 0, "lift with " + set.getFirst() + " was " + up);
            p.setDeltaMovement(Vec3.ZERO); p.setShiftKeyDown(true); WoodAndBone.floatUp(p);
            check(h, p.getDeltaMovement().y == 0, "no lift while sneaking");
        }
        h.succeed();
    }

    /** D8: a caught arrow is yours; one from a bow with Infinity, or a trident, isn't. */
    @GameTest(template = EMPTY)
    public static void shieldCatchesArrows(GameTestHelper h) {
        TestPlayer p = dressed(h, WOOD);
        AbstractArrow arrow = EntityType.ARROW.create(h.getLevel()), infinite = EntityType.ARROW.create(h.getLevel()), trident = EntityType.TRIDENT.create(h.getLevel());
        arrow.setOwner(h.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 1, 4)));
        infinite.setOwner(p); infinite.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        check(h, !WoodAndBone.catchArrow(p, infinite) && !infinite.isRemoved() && !WoodAndBone.catchArrow(p, trident) && !trident.isRemoved(), "not these");
        check(h, WoodAndBone.catchArrow(p, arrow) && arrow.isRemoved() && p.getInventory().countItem(Items.ARROW) == 1, "one arrow caught");
        check(h, !WoodAndBone.catchArrow(p, arrow) && p.getInventory().countItem(Items.ARROW) == 1, "but only once");
        h.succeed();
    }

    /** D9: the whole way, with a real shot: about half of forty blocked arrows are caught, and none hurts. */
    @GameTest(template = EMPTY, batch = "arrows")
    public static void realShots(GameTestHelper h) {
        TestPlayer p = dressed(h, WOOD);
        p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.WOODEN_SHIELD.get()));
        p.gameMode.useItem(p, h.getLevel(), p.getOffhandItem(), InteractionHand.OFF_HAND);
        for (int i = 0; i < 6; i++) p.doTick();
        var skeleton = h.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(2, 1, 4));
        float health = p.getHealth();
        for (int i = 0; i < 40; i++) {
            AbstractArrow arrow = EntityType.ARROW.create(h.getLevel());
            arrow.setOwner(skeleton);
            arrow.setPos(p.getX(), p.getEyeY(), p.getZ() + 1.5);
            p.invulnerableTime = 0;
            p.getOffhandItem().setDamageValue(0);
            p.hurt(h.getLevel().damageSources().arrow(arrow, skeleton), 4);
        }
        int caught = p.getInventory().countItem(Items.ARROW);
        check(h, p.getHealth() == health, "no damage through the shield");
        check(h, caught >= 8 && caught <= 32, "about half of 40 caught, was " + caught);
        h.succeed();
    }
}
