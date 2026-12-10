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

    /** Light Wood (planks): really weak. 4 armour (1/1/1/1); leather is 7. Worn textures: textures/models/armor/light_wood_layer_1/2.png. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LIGHT_WOOD = material("light_wood", 1, 1, 1, 1);
    /** Heavy Wood (logs): just below leather. 6 armour (1/2/2/1). Worn textures: heavy_wood_layer_1/2.png. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HEAVY_WOOD = material("heavy_wood", 1, 2, 2, 1);

    // Durability multipliers (leather is 5): Light 3 -> 33/48/45/39; Heavy 4 -> 44/64/60/52.
    public static final DeferredItem<ArmorItem> LIGHT_WOOD_HELMET = armor("light_wood_helmet", LIGHT_WOOD, ArmorItem.Type.HELMET, 3);
    public static final DeferredItem<ArmorItem> LIGHT_WOOD_CHESTPLATE = armor("light_wood_chestplate", LIGHT_WOOD, ArmorItem.Type.CHESTPLATE, 3);
    public static final DeferredItem<ArmorItem> LIGHT_WOOD_LEGGINGS = armor("light_wood_leggings", LIGHT_WOOD, ArmorItem.Type.LEGGINGS, 3);
    public static final DeferredItem<ArmorItem> LIGHT_WOOD_BOOTS = armor("light_wood_boots", LIGHT_WOOD, ArmorItem.Type.BOOTS, 3);
    public static final DeferredItem<ArmorItem> HEAVY_WOOD_HELMET = armor("heavy_wood_helmet", HEAVY_WOOD, ArmorItem.Type.HELMET, 4);
    public static final DeferredItem<ArmorItem> HEAVY_WOOD_CHESTPLATE = armor("heavy_wood_chestplate", HEAVY_WOOD, ArmorItem.Type.CHESTPLATE, 4);
    public static final DeferredItem<ArmorItem> HEAVY_WOOD_LEGGINGS = armor("heavy_wood_leggings", HEAVY_WOOD, ArmorItem.Type.LEGGINGS, 4);
    public static final DeferredItem<ArmorItem> HEAVY_WOOD_BOOTS = armor("heavy_wood_boots", HEAVY_WOOD, ArmorItem.Type.BOOTS, 4);

    /** Shields block exactly like the vanilla one (repaired with planks, as vanilla) but wear out fast: Light 30, Heavy 60 uses (vanilla 336). */
    public static final DeferredItem<ShieldItem> LIGHT_WOOD_SHIELD = ITEMS.register("light_wood_shield", () -> new ShieldItem(new Item.Properties().durability(30)));
    public static final DeferredItem<ShieldItem> HEAVY_WOOD_SHIELD = ITEMS.register("heavy_wood_shield",
            () -> new ShieldItem(new Item.Properties().durability(60)));

    public static final List<DeferredItem<? extends Item>> ALL = List.of(LIGHT_WOOD_HELMET, LIGHT_WOOD_CHESTPLATE, LIGHT_WOOD_LEGGINGS, LIGHT_WOOD_BOOTS, LIGHT_WOOD_SHIELD,
            HEAVY_WOOD_HELMET, HEAVY_WOOD_CHESTPLATE, HEAVY_WOOD_LEGGINGS, HEAVY_WOOD_BOOTS, HEAVY_WOOD_SHIELD);
    public static final List<DeferredItem<ShieldItem>> SHIELDS = List.of(LIGHT_WOOD_SHIELD, HEAVY_WOOD_SHIELD);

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
