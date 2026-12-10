package cubicdreams.armory.gametest;

import cubicdreams.armory.CubicDreamsArmory;
import cubicdreams.armory.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Wood armour + wooden shield tests 0.1.0 (A1 to A6). Run with: ./gradlew runGameTestServer */
@GameTestHolder(CubicDreamsArmory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WoodArmorTests {
    private static final String EMPTY = "empty";

    private static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }

    /** A1: a full set gives 6 armour points (helmet 1, chest 2, legs 2, boots 1), no toughness. */
    @GameTest(template = EMPTY)
    public static void fullSetArmor(GameTestHelper h) {
        double armor = 0, tough = 0;
        for (var item : new net.minecraft.world.item.Item[]{ModItems.WOODEN_HELMET.get(), ModItems.WOODEN_CHESTPLATE.get(),
                ModItems.WOODEN_LEGGINGS.get(), ModItems.WOODEN_BOOTS.get()})
            for (var e : new ItemStack(item).getAttributeModifiers().modifiers()) {
                if (e.attribute().is(Attributes.ARMOR)) armor += e.modifier().amount();
                if (e.attribute().is(Attributes.ARMOR_TOUGHNESS)) tough += e.modifier().amount();
            }
        check(h, armor == 6.0, "armour 6, was " + armor);
        check(h, tough == 0.0, "no toughness");
        h.succeed();
    }

    /** A2: durability 44/64/60/52 (below leather's 55/80/75/65); shield 120. */
    @GameTest(template = EMPTY)
    public static void durability(GameTestHelper h) {
        check(h, new ItemStack(ModItems.WOODEN_HELMET.get()).getMaxDamage() == 44, "helmet 44");
        check(h, new ItemStack(ModItems.WOODEN_CHESTPLATE.get()).getMaxDamage() == 64, "chestplate 64");
        check(h, new ItemStack(ModItems.WOODEN_LEGGINGS.get()).getMaxDamage() == 60, "leggings 60");
        check(h, new ItemStack(ModItems.WOODEN_BOOTS.get()).getMaxDamage() == 52, "boots 52");
        check(h, new ItemStack(ModItems.WOODEN_SHIELD.get()).getMaxDamage() == 120, "shield 120");
        h.succeed();
    }

    /** A3: the shield can block; armour and shield are repaired with planks. */
    @GameTest(template = EMPTY)
    public static void shieldAndRepair(GameTestHelper h) {
        ItemStack shield = new ItemStack(ModItems.WOODEN_SHIELD.get());
        check(h, shield.canPerformAction(ItemAbilities.SHIELD_BLOCK), "shield blocks");
        check(h, shield.getItem().isValidRepairItem(shield, new ItemStack(Items.SPRUCE_PLANKS)), "shield repaired with planks");
        ItemStack chest = new ItemStack(ModItems.WOODEN_CHESTPLATE.get());
        check(h, chest.getItem().isValidRepairItem(chest, new ItemStack(Items.OAK_PLANKS)), "armour repaired with planks");
        check(h, !chest.getItem().isValidRepairItem(chest, new ItemStack(Items.LEATHER)), "not with leather");
        h.succeed();
    }

    /** A4: armour takes Protection, Unbreaking, Mending; boots Feather Falling; shield Unbreaking and Mending. */
    @GameTest(template = EMPTY)
    public static void enchantable(GameTestHelper h) {
        var reg = h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        ItemStack chest = new ItemStack(ModItems.WOODEN_CHESTPLATE.get()), boots = new ItemStack(ModItems.WOODEN_BOOTS.get()),
                shield = new ItemStack(ModItems.WOODEN_SHIELD.get());
        check(h, reg.getHolderOrThrow(Enchantments.PROTECTION).value().canEnchant(chest), "protection");
        check(h, reg.getHolderOrThrow(Enchantments.MENDING).value().canEnchant(chest), "mending on armour");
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
        for (String r : new String[]{"wooden_helmet", "wooden_chestplate", "wooden_leggings", "wooden_boots", "wooden_shield"})
            check(h, rm.byKey(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, r)).isPresent(), "recipe " + r);
        h.succeed();
    }

    /** A6: slot tags for other mods (and enchanting). */
    @GameTest(template = EMPTY)
    public static void tags(GameTestHelper h) {
        check(h, new ItemStack(ModItems.WOODEN_HELMET.get()).is(ItemTags.HEAD_ARMOR), "head_armor");
        check(h, new ItemStack(ModItems.WOODEN_BOOTS.get()).is(ItemTags.FOOT_ARMOR), "foot_armor");
        check(h, new ItemStack(ModItems.WOODEN_SHIELD.get()).is(net.neoforged.neoforge.common.Tags.Items.TOOLS_SHIELD), "c:tools/shield");
        h.succeed();
    }
}
