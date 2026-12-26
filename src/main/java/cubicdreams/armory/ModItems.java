package cubicdreams.armory;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Wood armour, bone armour and ghillie suit.
 * Armour, wear, repairs and enchanting follow the normal vanilla rules. What the sets can do besides: {@link GhillieVisibility}, {@link ShrubDisguise}, {@link WoodAndBone}.
 */
public final class ModItems {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, CubicDreamsArmory.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CubicDreamsArmory.MOD_ID);

    /**
     * Wood: same armour as leather (helmet 1, chestplate 3, leggings 2, boots 1 = 7), enchantability 15 like leather, leather equip sound,
     * repaired with logs (its crafting material). Worn textures: textures/models/armor/wood_layer_1.png and wood_layer_2.png (jagged bark look).
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> WOOD = ARMOR_MATERIALS.register("wood", () -> new ArmorMaterial(
            new EnumMap<>(Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 3, ArmorItem.Type.LEGGINGS, 2,
                    ArmorItem.Type.BOOTS, 1, ArmorItem.Type.BODY, 3)),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ItemTags.LOGS),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "wood"))), 0.0F, 0.0F));

    /** 48 durability for every piece: about 48 ordinary hits. Leather: 55/80/75/65. */
    private static final int ARMOR_DURABILITY = 48;

    public static final DeferredItem<ArmorItem> WOODEN_HELMET = armor("wooden_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> WOODEN_CHESTPLATE = armor("wooden_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> WOODEN_LEGGINGS = armor("wooden_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> WOODEN_BOOTS = armor("wooden_boots", ArmorItem.Type.BOOTS);

    /** A normal vanilla shield (same blocking and wear rules, repaired with planks) with 84 durability, 1/4 of vanilla's 336. */
    public static final DeferredItem<ShieldItem> WOODEN_SHIELD = ITEMS.register("wooden_shield", () -> new WoodenShieldItem(new Item.Properties().durability(84)));

    /**
     * Bone: between leather (7) and chainmail (12): helmet 2, chestplate 4, leggings 3, boots 1 = 10. Leather's durability
     * (factor 5: 55/80/75/65), enchantability 15 like leather, turtle-shell equip sound, repaired with bones (tag c:bones).
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BONE = ARMOR_MATERIALS.register("bone", () -> new ArmorMaterial(
            new EnumMap<>(Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 4, ArmorItem.Type.LEGGINGS, 3,
                    ArmorItem.Type.BOOTS, 1, ArmorItem.Type.BODY, 4)),
            15, SoundEvents.ARMOR_EQUIP_TURTLE, () -> Ingredient.of(Tags.Items.BONES),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "bone"))), 0.0F, 0.0F));

    public static final DeferredItem<ArmorItem> BONE_HELMET = armor("bone_helmet", BONE, ArmorItem.Type.HELMET, ArmorItem.Type.HELMET.getDurability(5));
    public static final DeferredItem<ArmorItem> BONE_CHESTPLATE = armor("bone_chestplate", BONE, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.CHESTPLATE.getDurability(5));
    public static final DeferredItem<ArmorItem> BONE_LEGGINGS = armor("bone_leggings", BONE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.LEGGINGS.getDurability(5));
    public static final DeferredItem<ArmorItem> BONE_BOOTS = armor("bone_boots", BONE, ArmorItem.Type.BOOTS, ArmorItem.Type.BOOTS.getDurability(5));

    /**
     * Ghillie suit: poor armour (1 per piece = 4), 48 durability per piece like the wood set, enchantability 15, leather equip sound,
     * repaired with leaves (tag minecraft:leaves). Its point is hiding: see {@link GhillieVisibility}.
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GHILLIE = ARMOR_MATERIALS.register("ghillie", () -> new ArmorMaterial(
            new EnumMap<>(Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 1, ArmorItem.Type.LEGGINGS, 1,
                    ArmorItem.Type.BOOTS, 1, ArmorItem.Type.BODY, 1)),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ItemTags.LEAVES),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "ghillie"))), 0.0F, 0.0F));

    public static final DeferredItem<ArmorItem> GHILLIE_HOOD = armor("ghillie_hood", GHILLIE, ArmorItem.Type.HELMET, ARMOR_DURABILITY);
    public static final DeferredItem<ArmorItem> GHILLIE_TUNIC = armor("ghillie_tunic", GHILLIE, ArmorItem.Type.CHESTPLATE, ARMOR_DURABILITY);
    public static final DeferredItem<ArmorItem> GHILLIE_LEGGINGS = armor("ghillie_leggings", GHILLIE, ArmorItem.Type.LEGGINGS, ARMOR_DURABILITY);
    public static final DeferredItem<ArmorItem> GHILLIE_BOOTS = armor("ghillie_boots", GHILLIE, ArmorItem.Type.BOOTS, ARMOR_DURABILITY);

    public static final List<DeferredItem<? extends Item>> ALL = List.of(WOODEN_HELMET, WOODEN_CHESTPLATE, WOODEN_LEGGINGS, WOODEN_BOOTS, WOODEN_SHIELD,
            BONE_HELMET, BONE_CHESTPLATE, BONE_LEGGINGS, BONE_BOOTS, GHILLIE_HOOD, GHILLIE_TUNIC, GHILLIE_LEGGINGS, GHILLIE_BOOTS);
    public static final List<DeferredItem<ShieldItem>> SHIELDS = List.of(WOODEN_SHIELD);

    private static DeferredItem<ArmorItem> armor(String name, ArmorItem.Type type) {
        return armor(name, WOOD, type, ARMOR_DURABILITY);
    }

    private static DeferredItem<ArmorItem> armor(String name, DeferredHolder<ArmorMaterial, ArmorMaterial> material, ArmorItem.Type type, int durability) {
        return ITEMS.register(name, () -> new SetArmorItem(material, type, new Item.Properties().durability(durability), () -> about(material)));
    }

    private static List<Component> about(DeferredHolder<ArmorMaterial, ArmorMaterial> material) {
        if (material == WOOD) return List.of(line("wood"));
        if (material == BONE) return List.of(line("bone"), line("bone_wolves"));
        return List.of(line("ghillie", GhillieVisibility.hiddenPercent(1)), line("ghillie_full", GhillieVisibility.hiddenPercent(4)), line("ghillie_shrub"));
    }

    private static Component line(String key, Object... numbers) { return Component.translatable("tooltip.cubicdreams_armory." + key, numbers); }

    private ModItems() {}
}
