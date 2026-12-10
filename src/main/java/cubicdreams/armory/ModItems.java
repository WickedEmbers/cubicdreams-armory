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

/** Wood armour. Everything follows the normal vanilla rules; only the numbers differ. */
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
    public static final DeferredItem<ShieldItem> WOODEN_SHIELD = ITEMS.register("wooden_shield", () -> new ShieldItem(new Item.Properties().durability(84)));

    public static final List<DeferredItem<? extends Item>> ALL = List.of(WOODEN_HELMET, WOODEN_CHESTPLATE, WOODEN_LEGGINGS, WOODEN_BOOTS, WOODEN_SHIELD);
    public static final List<DeferredItem<ShieldItem>> SHIELDS = List.of(WOODEN_SHIELD);

    private static DeferredItem<ArmorItem> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(WOOD, type, new Item.Properties().durability(ARMOR_DURABILITY)));
    }

    private ModItems() {}
}
