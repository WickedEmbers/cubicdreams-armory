package cubicdreams.armory.gametest;

import cubicdreams.armory.CubicDreamsArmory;
import cubicdreams.armory.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Wood armour 0.5.0 tests (A1 to A6). Run with: ./gradlew runGameTestServer */
@GameTestHolder(CubicDreamsArmory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WoodArmorTests {
    private static final String EMPTY = "empty";

    private static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }

    /** A1: a full set gives 7 armour points (1/3/2/1), like leather; no toughness. */
    @GameTest(template = EMPTY)
    public static void fullSetArmor(GameTestHelper h) {
        double armor = 0, tough = 0;
        for (Item item : new Item[]{ModItems.WOODEN_HELMET.get(), ModItems.WOODEN_CHESTPLATE.get(), ModItems.WOODEN_LEGGINGS.get(), ModItems.WOODEN_BOOTS.get()})
            for (var e : new ItemStack(item).getAttributeModifiers().modifiers()) {
                if (e.attribute().is(Attributes.ARMOR)) armor += e.modifier().amount();
                if (e.attribute().is(Attributes.ARMOR_TOUGHNESS)) tough += e.modifier().amount();
            }
        check(h, armor == 7.0, "armour 7, was " + armor);
        check(h, tough == 0.0, "no toughness");
        h.succeed();
    }

    /** A2: every armour piece has 48 durability; the shield 84 (1/4 of vanilla's 336). */
    @GameTest(template = EMPTY)
    public static void durability(GameTestHelper h) {
        for (var i : java.util.List.of(ModItems.WOODEN_HELMET, ModItems.WOODEN_CHESTPLATE, ModItems.WOODEN_LEGGINGS, ModItems.WOODEN_BOOTS))
            check(h, new ItemStack(i.get()).getMaxDamage() == 48, i.getId() + " durability 48");
        check(h, new ItemStack(ModItems.WOODEN_SHIELD.get()).getMaxDamage() == 84, "shield 84");
        check(h, new ItemStack(Items.SHIELD).getMaxDamage() == 4 * 84, "vanilla shield is 4x ours");
        h.succeed();
    }

    /** A3: the shield blocks; armour is repaired with logs, the shield with planks (vanilla shield rule). */
    @GameTest(template = EMPTY)
    public static void shieldAndRepair(GameTestHelper h) {
        ItemStack shield = new ItemStack(ModItems.WOODEN_SHIELD.get()), chest = new ItemStack(ModItems.WOODEN_CHESTPLATE.get());
        check(h, shield.canPerformAction(ItemAbilities.SHIELD_BLOCK), "shield blocks");
        check(h, shield.getItem().isValidRepairItem(shield, new ItemStack(Items.SPRUCE_PLANKS)), "shield repaired with planks");
        check(h, chest.getItem().isValidRepairItem(chest, new ItemStack(Items.BIRCH_LOG)), "armour repaired with logs");
        check(h, !chest.getItem().isValidRepairItem(chest, new ItemStack(Items.LEATHER)), "not with leather");
        h.succeed();
    }

    /** A4: normal enchanting rules, including Unbreaking and Mending. */
    @GameTest(template = EMPTY)
    public static void enchantable(GameTestHelper h) {
        var reg = h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        ItemStack chest = new ItemStack(ModItems.WOODEN_CHESTPLATE.get()), boots = new ItemStack(ModItems.WOODEN_BOOTS.get()),
                shield = new ItemStack(ModItems.WOODEN_SHIELD.get());
        for (var k : java.util.List.of(Enchantments.PROTECTION, Enchantments.UNBREAKING, Enchantments.MENDING, Enchantments.THORNS))
            check(h, reg.getHolderOrThrow(k).value().canEnchant(chest), "chestplate takes " + k.location());
        check(h, reg.getHolderOrThrow(Enchantments.FEATHER_FALLING).value().canEnchant(boots), "feather falling");
        check(h, reg.getHolderOrThrow(Enchantments.UNBREAKING).value().canEnchant(shield), "unbreaking on shield");
        check(h, reg.getHolderOrThrow(Enchantments.MENDING).value().canEnchant(shield), "mending on shield");
        check(h, chest.getItem().getEnchantmentValue(chest) == 15, "enchantability 15");
        h.succeed();
    }

    /** A5: all five recipes are loaded. */
    @GameTest(template = EMPTY)
    public static void recipes(GameTestHelper h) {
        var rm = h.getLevel().getServer().getRecipeManager();
        for (var item : ModItems.ALL) check(h, rm.byKey(item.getId()).isPresent(), "recipe " + item.getId());
        h.succeed();
    }

    /** A6: slot and common tags for other mods. */
    @GameTest(template = EMPTY)
    public static void tags(GameTestHelper h) {
        check(h, new ItemStack(ModItems.WOODEN_HELMET.get()).is(ItemTags.HEAD_ARMOR), "head_armor");
        check(h, new ItemStack(ModItems.WOODEN_CHESTPLATE.get()).is(ItemTags.CHEST_ARMOR), "chest_armor");
        check(h, new ItemStack(ModItems.WOODEN_LEGGINGS.get()).is(ItemTags.LEG_ARMOR), "leg_armor");
        check(h, new ItemStack(ModItems.WOODEN_BOOTS.get()).is(ItemTags.FOOT_ARMOR), "foot_armor");
        check(h, new ItemStack(ModItems.WOODEN_BOOTS.get()).is(Tags.Items.ARMORS), "c:armors");
        check(h, new ItemStack(ModItems.WOODEN_SHIELD.get()).is(Tags.Items.TOOLS_SHIELD), "c:tools/shield");
        h.succeed();
    }

    /** 0.5.2: the wood set burns in a furnace (300 ticks each, like a log). */
    @GameTest(template = EMPTY)
    public static void burnsAsFuel(GameTestHelper h) {
        for (var item : java.util.List.of(ModItems.WOODEN_HELMET.get(), ModItems.WOODEN_CHESTPLATE.get(), ModItems.WOODEN_LEGGINGS.get(), ModItems.WOODEN_BOOTS.get(), ModItems.WOODEN_SHIELD.get()))
            check(h, new ItemStack(item).getBurnTime(net.minecraft.world.item.crafting.RecipeType.SMELTING) == 300, item + " burns 300");
        h.succeed();
    }
}
