package cubicdreams.armory;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/** CubicDreams - Armory: armour and shields that fill the gaps other mods leave. */
@Mod(CubicDreamsArmory.MOD_ID)
public final class CubicDreamsArmory {
    public static final String MOD_ID = "cubicdreams_armory";

    public CubicDreamsArmory(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModItems.ARMOR_MATERIALS.register(modBus);
        ModItems.ITEMS.register(modBus);
        modBus.addListener(CubicDreamsArmory::addToCreativeTab);
        modBus.addListener(ShrubDisguise::registerPayload);
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ShrubDisguise::registerRule));
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT)
            for (var item : ModItems.ALL) event.accept(item);
    }
}
