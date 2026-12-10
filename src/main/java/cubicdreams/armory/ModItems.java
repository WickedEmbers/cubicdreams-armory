package cubicdreams.armory;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, CubicDreamsArmory.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CubicDreamsArmory.MOD_ID);

    /** Wooden (planks): really weak. 4 armour (1/1/1/1); leather is 7. Worn textures: textures/models/armor/wood_layer_1/2.png. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> WOOD = material("wood", 1, 1, 1, 1);
    /** Reinforced Wooden (logs): just below leather. 6 armour (1/2/2/1). Worn textures: reinforced_wood_layer_1/2.png. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> REINFORCED_WOOD = material("reinforced_wood", 1, 2, 2, 1);

    // Durability multipliers (leather is 5): Wooden 3 -> 33/48/45/39; Reinforced 4 -> 44/64/60/52.
    public static final DeferredItem<ArmorItem> WOODEN_HELMET = armor("wooden_helmet", WOOD, ArmorItem.Type.HELMET, 3);
    public static final DeferredItem<ArmorItem> WOODEN_CHESTPLATE = armor("wooden_chestplate", WOOD, ArmorItem.Type.CHESTPLATE, 3);
    public static final DeferredItem<ArmorItem> WOODEN_LEGGINGS = armor("wooden_leggings", WOOD, ArmorItem.Type.LEGGINGS, 3);
    public static final DeferredItem<ArmorItem> WOODEN_BOOTS = armor("wooden_boots", WOOD, ArmorItem.Type.BOOTS, 3);
    public static final DeferredItem<ArmorItem> REINFORCED_WOODEN_HELMET = armor("reinforced_wooden_helmet", REINFORCED_WOOD, ArmorItem.Type.HELMET, 4);
    public static final DeferredItem<ArmorItem> REINFORCED_WOODEN_CHESTPLATE = armor("reinforced_wooden_chestplate", REINFORCED_WOOD, ArmorItem.Type.CHESTPLATE, 4);
    public static final DeferredItem<ArmorItem> REINFORCED_WOODEN_LEGGINGS = armor("reinforced_wooden_leggings", REINFORCED_WOOD, ArmorItem.Type.LEGGINGS, 4);
    public static final DeferredItem<ArmorItem> REINFORCED_WOODEN_BOOTS = armor("reinforced_wooden_boots", REINFORCED_WOOD, ArmorItem.Type.BOOTS, 4);

    /** Shields block exactly like the vanilla one (repaired with planks, as vanilla) but wear out faster: 60 and 120 uses (vanilla 336). */
    public static final DeferredItem<ShieldItem> WOODEN_SHIELD = ITEMS.register("wooden_shield", () -> new ShieldItem(new Item.Properties().durability(60)));
    public static final DeferredItem<ShieldItem> REINFORCED_WOODEN_SHIELD = ITEMS.register("reinforced_wooden_shield",
            () -> new ShieldItem(new Item.Properties().durability(120)));

    public static final List<DeferredItem<? extends Item>> ALL = List.of(WOODEN_HELMET, WOODEN_CHESTPLATE, WOODEN_LEGGINGS, WOODEN_BOOTS, WOODEN_SHIELD,
            REINFORCED_WOODEN_HELMET, REINFORCED_WOODEN_CHESTPLATE, REINFORCED_WOODEN_LEGGINGS, REINFORCED_WOODEN_BOOTS, REINFORCED_WOODEN_SHIELD);
    public static final List<DeferredItem<ShieldItem>> SHIELDS = List.of(WOODEN_SHIELD, REINFORCED_WOODEN_SHIELD);

    /** Enchantability 15 (like leather), leather equip sound, repaired with planks. */
    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String name, int helmet, int chest, int legs, int boots) {
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(
                new EnumMap<>(Map.of(ArmorItem.Type.HELMET, helmet, ArmorItem.Type.CHESTPLATE, chest, ArmorItem.Type.LEGGINGS, legs,
                        ArmorItem.Type.BOOTS, boots, ArmorItem.Type.BODY, chest)),
                15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ItemTags.PLANKS),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, name))), 0.0F, 0.0F));
    }

    private static DeferredItem<ArmorItem> armor(String name, DeferredHolder<ArmorMaterial, ArmorMaterial> material, ArmorItem.Type type, int durability) {
        return ITEMS.register(name, () -> new ArmorItem(material, type, new Item.Properties().durability(type.getDurability(durability))));
    }

    private ModItems() {}
}
