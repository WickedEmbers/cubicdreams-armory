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

/** Wood armour + wooden shield tests 0.3.0 (A1 to A6). Run with: ./gradlew runGameTestServer */
@GameTestHolder(CubicDreamsArmory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WoodArmorTests {
    private static final String EMPTY = "empty";

    private static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }

    private static double armor(net.minecraft.world.item.Item... items) {
        double sum = 0;
        for (var item : items)
            for (var e : new ItemStack(item).getAttributeModifiers().modifiers()) if (e.attribute().is(Attributes.ARMOR)) sum += e.modifier().amount();
        return sum;
    }

    /** A1: full sets: Light Wood 4 armour, Heavy Wood 6 (leather 7). */
    @GameTest(template = EMPTY)
    public static void fullSetArmor(GameTestHelper h) {
        double w = armor(ModItems.LIGHT_WOOD_HELMET.get(), ModItems.LIGHT_WOOD_CHESTPLATE.get(), ModItems.LIGHT_WOOD_LEGGINGS.get(), ModItems.LIGHT_WOOD_BOOTS.get());
        double r = armor(ModItems.HEAVY_WOOD_HELMET.get(), ModItems.HEAVY_WOOD_CHESTPLATE.get(), ModItems.HEAVY_WOOD_LEGGINGS.get(),
                ModItems.HEAVY_WOOD_BOOTS.get());
        check(h, w == 4.0, "light 4, was " + w);
        check(h, r == 6.0, "heavy 6, was " + r);
        h.succeed();
    }

    private static int max(net.neoforged.neoforge.registries.DeferredItem<?> i) { return new ItemStack(i.get()).getMaxDamage(); }

    /** A2: durability: Light 33/48/45/39, shield 30; Heavy 44/64/60/52, shield 60 (leather 55/80/75/65). */
    @GameTest(template = EMPTY)
    public static void durability(GameTestHelper h) {
        check(h, max(ModItems.LIGHT_WOOD_HELMET) == 33 && max(ModItems.LIGHT_WOOD_CHESTPLATE) == 48 && max(ModItems.LIGHT_WOOD_LEGGINGS) == 45
                && max(ModItems.LIGHT_WOOD_BOOTS) == 39, "light durability");
        check(h, max(ModItems.HEAVY_WOOD_HELMET) == 44 && max(ModItems.HEAVY_WOOD_CHESTPLATE) == 64
                && max(ModItems.HEAVY_WOOD_LEGGINGS) == 60 && max(ModItems.HEAVY_WOOD_BOOTS) == 52, "heavy durability");
        check(h, max(ModItems.LIGHT_WOOD_SHIELD) == 30 && max(ModItems.HEAVY_WOOD_SHIELD) == 60, "shield durability");
        h.succeed();
    }

    /** A3: the shield can block; armour and shield are repaired with planks. */
    @GameTest(template = EMPTY)
    public static void shieldAndRepair(GameTestHelper h) {
        ItemStack shield = new ItemStack(ModItems.LIGHT_WOOD_SHIELD.get());
        check(h, shield.canPerformAction(ItemAbilities.SHIELD_BLOCK), "shield blocks");
        check(h, shield.getItem().isValidRepairItem(shield, new ItemStack(Items.SPRUCE_PLANKS)), "shield repaired with planks");
        ItemStack chest = new ItemStack(ModItems.LIGHT_WOOD_CHESTPLATE.get());
        check(h, chest.getItem().isValidRepairItem(chest, new ItemStack(Items.OAK_PLANKS)), "armour repaired with planks");
        check(h, !chest.getItem().isValidRepairItem(chest, new ItemStack(Items.LEATHER)), "not with leather");
        h.succeed();
    }

    /** A4: armour takes Protection, Unbreaking, Mending; boots Feather Falling; shield Unbreaking and Mending. */
    @GameTest(template = EMPTY)
    public static void enchantable(GameTestHelper h) {
        var reg = h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        ItemStack chest = new ItemStack(ModItems.LIGHT_WOOD_CHESTPLATE.get()), boots = new ItemStack(ModItems.LIGHT_WOOD_BOOTS.get()),
                shield = new ItemStack(ModItems.LIGHT_WOOD_SHIELD.get());
        check(h, reg.getHolderOrThrow(Enchantments.PROTECTION).value().canEnchant(chest), "protection");
        check(h, reg.getHolderOrThrow(Enchantments.MENDING).value().canEnchant(chest), "mending on armour");
        check(h, reg.getHolderOrThrow(Enchantments.FEATHER_FALLING).value().canEnchant(boots), "feather falling");
        check(h, reg.getHolderOrThrow(Enchantments.UNBREAKING).value().canEnchant(shield), "unbreaking on shield");
        check(h, reg.getHolderOrThrow(Enchantments.MENDING).value().canEnchant(shield), "mending on shield");
        check(h, chest.getItem().getEnchantmentValue(chest) == 15, "enchantability 15");
        h.succeed();
    }

    /** A5: all ten recipes are loaded. */
    @GameTest(template = EMPTY)
    public static void recipes(GameTestHelper h) {
        var rm = h.getLevel().getServer().getRecipeManager();
        for (var item : ModItems.ALL)
            check(h, rm.byKey(item.getId()).isPresent(), "recipe " + item.getId());
        h.succeed();
    }

    /** A6: slot tags for other mods (and enchanting). */
    @GameTest(template = EMPTY)
    public static void tags(GameTestHelper h) {
        check(h, new ItemStack(ModItems.LIGHT_WOOD_HELMET.get()).is(ItemTags.HEAD_ARMOR), "head_armor");
        check(h, new ItemStack(ModItems.LIGHT_WOOD_BOOTS.get()).is(ItemTags.FOOT_ARMOR), "foot_armor");
        for (var sh : ModItems.SHIELDS) {
            check(h, new ItemStack(sh.get()).is(net.neoforged.neoforge.common.Tags.Items.TOOLS_SHIELD), "c:tools/shield");
            check(h, new ItemStack(sh.get()).canPerformAction(ItemAbilities.SHIELD_BLOCK), "blocks");
        }
        check(h, new ItemStack(ModItems.HEAVY_WOOD_LEGGINGS.get()).is(ItemTags.LEG_ARMOR), "leg_armor");
        h.succeed();
    }
}
