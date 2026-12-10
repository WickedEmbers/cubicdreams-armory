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

    /**
     * Wood: 6 armour in total (helmet 1, chest 2, legs 2, boots 1), just below leather (7). (0.1.0 had 9, which was more than leather.) Enchantability 15 like leather.
     * Worn textures: textures/models/armor/wood_layer_1.png and wood_layer_2.png. Repaired with planks.
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> WOOD = ARMOR_MATERIALS.register("wood", () -> new ArmorMaterial(
            new EnumMap<>(Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 2, ArmorItem.Type.LEGGINGS, 2,
                    ArmorItem.Type.BOOTS, 1, ArmorItem.Type.BODY, 2)),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ItemTags.PLANKS),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "wood"))), 0.0F, 0.0F));

    /** Durability multiplier 4 (leather is 5): helmet 44, chestplate 64, leggings 60, boots 52. */
    private static final int WOOD_DURABILITY = 4;

    public static final DeferredItem<ArmorItem> WOODEN_HELMET = armor("wooden_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> WOODEN_CHESTPLATE = armor("wooden_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> WOODEN_LEGGINGS = armor("wooden_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> WOODEN_BOOTS = armor("wooden_boots", ArmorItem.Type.BOOTS);

    /** Blocks exactly like the vanilla shield (repaired with planks, as vanilla), but 120 durability instead of 336. No banner patterns. */
    public static final DeferredItem<ShieldItem> WOODEN_SHIELD = ITEMS.register("wooden_shield",
            () -> new ShieldItem(new Item.Properties().durability(120)));

    private static DeferredItem<ArmorItem> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(WOOD, type, new Item.Properties().durability(type.getDurability(WOOD_DURABILITY))));
    }

    private ModItems() {}
}
