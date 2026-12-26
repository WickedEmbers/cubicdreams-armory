package cubicdreams.armory.gametest;

import cubicdreams.armory.GhillieVisibility;
import cubicdreams.armory.CubicDreamsArmory;
import cubicdreams.armory.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** 0.6.0 tests (B1 to B7) and 0.6.1 tests (B8 to B11) for the bone armour and ghillie suit. */
@GameTestHolder(CubicDreamsArmory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BoneGhillieTests {
    private static final String EMPTY = "empty";
    private static final List<Item> BONE_SET = List.of(ModItems.BONE_HELMET.get(), ModItems.BONE_CHESTPLATE.get(), ModItems.BONE_LEGGINGS.get(), ModItems.BONE_BOOTS.get());
    private static final List<Item> GHILLIE_SET = List.of(ModItems.GHILLIE_HOOD.get(), ModItems.GHILLIE_TUNIC.get(), ModItems.GHILLIE_LEGGINGS.get(), ModItems.GHILLIE_BOOTS.get());
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }

    private static double armor(List<Item> set) {
        double a = 0;
        for (Item item : set) for (var e : new ItemStack(item).getAttributeModifiers().modifiers()) if (e.attribute().is(Attributes.ARMOR)) a += e.modifier().amount();
        return a;
    }

    /** B1: bone armour 2/4/3/1 = 10 (leather 7, chainmail 12); durability like leather 55/80/75/65. */
    @GameTest(template = EMPTY)
    public static void boneStats(GameTestHelper h) {
        check(h, armor(BONE_SET) == 10.0, "bone armour 10, was " + armor(BONE_SET));
        int[] dur = {55, 80, 75, 65};
        int[] leather = {new ItemStack(Items.LEATHER_HELMET).getMaxDamage(), new ItemStack(Items.LEATHER_CHESTPLATE).getMaxDamage(),
                new ItemStack(Items.LEATHER_LEGGINGS).getMaxDamage(), new ItemStack(Items.LEATHER_BOOTS).getMaxDamage()};
        for (int i = 0; i < 4; i++) {
            check(h, new ItemStack(BONE_SET.get(i)).getMaxDamage() == dur[i], BONE_SET.get(i) + " durability " + dur[i]);
            check(h, dur[i] == leather[i], "leather durability matches " + dur[i]);
        }
        h.succeed();
    }

    /** B2: ghillie suit 1 per piece = 4 armour, 48 durability per piece. */
    @GameTest(template = EMPTY)
    public static void ghillieStats(GameTestHelper h) {
        check(h, armor(GHILLIE_SET) == 4.0, "ghillie armour 4, was " + armor(GHILLIE_SET));
        for (Item i : GHILLIE_SET) check(h, new ItemStack(i).getMaxDamage() == 48, i + " durability 48");
        h.succeed();
    }

    /** B3: repairs: bone with bones, ghillie with any leaves; enchantability 15. */
    @GameTest(template = EMPTY)
    public static void repairAndEnchant(GameTestHelper h) {
        ItemStack bone = new ItemStack(ModItems.BONE_CHESTPLATE.get()), gh = new ItemStack(ModItems.GHILLIE_TUNIC.get());
        check(h, bone.getItem().isValidRepairItem(bone, new ItemStack(Items.BONE)), "bone repaired with bones");
        check(h, !bone.getItem().isValidRepairItem(bone, new ItemStack(Items.BONE_MEAL)), "not with bone meal");
        check(h, gh.getItem().isValidRepairItem(gh, new ItemStack(Items.OAK_LEAVES)), "ghillie repaired with oak leaves");
        check(h, gh.getItem().isValidRepairItem(gh, new ItemStack(Items.CHERRY_LEAVES)), "ghillie repaired with cherry leaves");
        check(h, bone.getItem().getEnchantmentValue(bone) == 15 && gh.getItem().getEnchantmentValue(gh) == 15, "enchantability 15");
        h.succeed();
    }

    /** B4: visibility multiplier: 1, 0.8, 0.6, 0.4, then 0.1 for the full set; times 0.8 when sneaking is vanilla's. */
    @GameTest(template = EMPTY)
    public static void visibilityPerPiece(GameTestHelper h) {
        var wearer = TestPlayer.at(h, 2.5, 1, 2.5);
        var watcher = h.spawnWithNoFreeWill(EntityType.SPIDER, new BlockPos(2, 1, 4));
        double[] want = {1.0, 0.8, 0.6, 0.4, 0.1};
        for (int n = 0; n <= 4; n++) {
            for (int s = 0; s < 4; s++) wearer.setItemSlot(SLOTS[s], s < n ? new ItemStack(GHILLIE_SET.get(s)) : ItemStack.EMPTY);
            double v = wearer.getVisibilityPercent(watcher);
            check(h, Math.abs(v - want[n]) < 1e-9, n + " pieces: visibility " + want[n] + ", was " + v);
        }
        wearer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.BONE_HELMET.get()));   // other armour does not count
        check(h, cubicdreams.armory.SetArmorItem.piecesWorn(wearer, ModItems.GHILLIE) == 3, "bone helmet is not a ghillie piece");
        h.succeed();
    }

    /** B5: a zombie (follow range 35) spots an unhidden target 4 blocks away, but not one in the full suit (35 x 0.1 = 3.5 blocks). */
    @GameTest(template = EMPTY)
    public static void zombieMissesHiddenTarget(GameTestHelper h) {
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(0, 1, 2));
        var target = TestPlayer.at(h, 2.5, 1, 2.5);
        var pos = h.absoluteVec(new net.minecraft.world.phys.Vec3(4.5, 1, 2.5));
        target.moveTo(pos.x, pos.y, pos.z);
        var spot = TargetingConditions.forCombat().range(35.0);
        check(h, spot.test(zombie, target), "spotted without the suit");
        for (int s = 0; s < 4; s++) target.setItemSlot(SLOTS[s], new ItemStack(GHILLIE_SET.get(s)));
        check(h, !spot.test(zombie, target), "not spotted at 4 blocks in the full suit");
        h.succeed();
    }

    /** B6: all eight recipes are loaded. */
    @GameTest(template = EMPTY)
    public static void recipes(GameTestHelper h) {
        var rm = h.getLevel().getServer().getRecipeManager();
        for (var item : List.of(ModItems.BONE_HELMET, ModItems.BONE_CHESTPLATE, ModItems.BONE_LEGGINGS, ModItems.BONE_BOOTS,
                ModItems.GHILLIE_HOOD, ModItems.GHILLIE_TUNIC, ModItems.GHILLIE_LEGGINGS, ModItems.GHILLIE_BOOTS))
            check(h, rm.byKey(item.getId()).isPresent(), "recipe " + item.getId());
        h.succeed();
    }

    /** B7: slot and common tags. */
    @GameTest(template = EMPTY)
    public static void tags(GameTestHelper h) {
        var slotTags = List.of(ItemTags.HEAD_ARMOR, ItemTags.CHEST_ARMOR, ItemTags.LEG_ARMOR, ItemTags.FOOT_ARMOR);
        for (int i = 0; i < 4; i++) {
            check(h, new ItemStack(BONE_SET.get(i)).is(slotTags.get(i)) && new ItemStack(GHILLIE_SET.get(i)).is(slotTags.get(i)), "slot tag " + slotTags.get(i));
            check(h, new ItemStack(BONE_SET.get(i)).is(Tags.Items.ARMORS) && new ItemStack(GHILLIE_SET.get(i)).is(Tags.Items.ARMORS), "c:armors");
        }
        h.succeed();
    }

    /** B8 (0.6.1): only players are hidden; a mob that picked up a full ghillie suit stays visible. */
    @GameTest(template = EMPTY)
    public static void mobsAreNotHidden(GameTestHelper h) {
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 2));
        for (int s = 0; s < 4; s++) zombie.setItemSlot(SLOTS[s], new ItemStack(GHILLIE_SET.get(s)));
        check(h, cubicdreams.armory.SetArmorItem.piecesWorn(zombie, ModItems.GHILLIE) == 4, "zombie wears 4 pieces");
        check(h, zombie.getVisibilityPercent(null) == 1.0, "zombie not hidden, was " + zombie.getVisibilityPercent(null));
        h.succeed();
    }

    /** B9 (0.6.1): the full suit stacks with sneaking: 0.1 x 0.8 = 0.08. */
    @GameTest(template = EMPTY)
    public static void stacksWithSneaking(GameTestHelper h) {
        var p = TestPlayer.at(h, 2.5, 1, 2.5);
        for (int s = 0; s < 4; s++) p.setItemSlot(SLOTS[s], new ItemStack(GHILLIE_SET.get(s)));
        p.setShiftKeyDown(true);
        double v = p.getVisibilityPercent(h.spawnWithNoFreeWill(EntityType.SPIDER, new BlockPos(2, 1, 4)));
        check(h, Math.abs(v - 0.08) < 1e-9, "sneaking in full suit 0.08, was " + v);
        h.succeed();
    }

    /** B10 (0.6.1): normal enchanting rules for both new sets, including Unbreaking and Mending. */
    @GameTest(template = EMPTY)
    public static void newSetsEnchantable(GameTestHelper h) {
        var reg = h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        for (Item item : List.of(ModItems.BONE_CHESTPLATE.get(), ModItems.GHILLIE_TUNIC.get()))
            for (var k : List.of(Enchantments.PROTECTION, Enchantments.UNBREAKING, Enchantments.MENDING))
                check(h, reg.getHolderOrThrow(k).value().canEnchant(new ItemStack(item)), item + " takes " + k.location());
        check(h, reg.getHolderOrThrow(Enchantments.FEATHER_FALLING).value().canEnchant(new ItemStack(ModItems.GHILLIE_BOOTS.get())), "feather falling on ghillie boots");
        h.succeed();
    }

    /** B11 (0.6.1): every recipe has a recipe-book unlock advancement (unlocked by holding the material). */
    @GameTest(template = EMPTY)
    public static void recipeUnlocks(GameTestHelper h) {
        var adv = h.getLevel().getServer().getAdvancements();
        for (var item : ModItems.ALL) {
            var id = ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "recipes/combat/" + item.getId().getPath());
            check(h, adv.get(id) != null, "unlock advancement " + id);
        }
        h.succeed();
    }

    /** The tooltip of every ghillie piece states the real numbers. */
    @GameTest(template = EMPTY)
    public static void ghillieTooltip(GameTestHelper h) {
        check(h, GhillieVisibility.hiddenPercent(1) == 20 && GhillieVisibility.hiddenPercent(4) == 90, "20% and 90%");
        for (Item item : GHILLIE_SET) {
            var lines = new java.util.ArrayList<net.minecraft.network.chat.Component>();
            item.appendHoverText(new ItemStack(item), Item.TooltipContext.of(h.getLevel()), lines, net.minecraft.world.item.TooltipFlag.NORMAL);
            check(h, lines.size() == 3, item + " has three tooltip lines");
        }
        h.succeed();
    }
}
