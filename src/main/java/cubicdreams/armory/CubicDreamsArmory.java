package cubicdreams.armory;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/** CubicDreams - Armory: armour and shields that fill the gaps other mods leave. */
@Mod(CubicDreamsArmory.MOD_ID)
public final class CubicDreamsArmory {
    public static final String MOD_ID = "cubicdreams_armory";

    public CubicDreamsArmory(IEventBus modBus) {
        ModItems.ARMOR_MATERIALS.register(modBus);
        ModItems.ITEMS.register(modBus);
        modBus.addListener(CubicDreamsArmory::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT)
            for (var item : new net.neoforged.neoforge.registries.DeferredItem<?>[]{ModItems.WOODEN_HELMET, ModItems.WOODEN_CHESTPLATE,
                    ModItems.WOODEN_LEGGINGS, ModItems.WOODEN_BOOTS, ModItems.WOODEN_SHIELD}) event.accept(item);
    }
}
