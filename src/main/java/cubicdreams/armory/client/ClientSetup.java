package cubicdreams.armory.client;

import cubicdreams.armory.CubicDreamsArmory;
import cubicdreams.armory.ModItems;
import cubicdreams.armory.ShrubDisguise;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Client only: the "blocking" model switch, so our shields are raised while blocking (vanilla registers this only for its own shield). */
@Mod(value = CubicDreamsArmory.MOD_ID, dist = Dist.CLIENT)   // a second entry point, not @EventBusSubscriber: older NeoForge 21.1 versions don't pick the mod bus by themselves
public final class ClientSetup {
    public ClientSetup(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(ClientSetup::onClientSetup);
        modBus.addListener((RegisterGuiLayersEvent event) ->
                event.registerBelow(VanillaGuiLayers.HOTBAR, ResourceLocation.fromNamespaceAndPath(CubicDreamsArmory.MOD_ID, "leafy_edge"), ShrubView::drawEdge));
        ShrubDisguise.onLook = ShrubView::onLook;
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModItems.SHIELDS.forEach(shield -> ItemProperties.register(shield.get(), ResourceLocation.withDefaultNamespace("blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F)));
    }
}
