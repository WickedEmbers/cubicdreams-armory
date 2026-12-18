package cubicdreams.armory.client;

import cubicdreams.armory.CubicDreamsArmory;
import cubicdreams.armory.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client only: the "blocking" model switch, so our shields are raised while blocking (vanilla registers this only for its own shield). */
@EventBusSubscriber(modid = CubicDreamsArmory.MOD_ID, value = Dist.CLIENT)   // mod bus picked automatically (FMLClientSetupEvent is a mod-bus event)
public final class ClientSetup {
    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModItems.SHIELDS.forEach(shield -> ItemProperties.register(shield.get(), ResourceLocation.withDefaultNamespace("blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F)));
    }

    private ClientSetup() {}
}
