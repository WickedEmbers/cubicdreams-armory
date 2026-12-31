package cubicdreams.armory.client;

import cubicdreams.armory.CubicDreamsArmory;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.client.event.EntityRadarUpdateEvent;
import journeymap.api.v2.common.JourneyMapPlugin;
import journeymap.api.v2.common.event.ClientEventRegistry;
import net.minecraft.world.entity.Entity;

/** Only loaded by JourneyMap, if it's there: takes hidden players nearby off the map. Those far away are in {@link cubicdreams.armory.JourneyMapFar}. */
@JourneyMapPlugin(apiVersion = "2.0.0")
public final class JourneyMapNearby implements IClientPlugin {
    @Override public String getModId() { return CubicDreamsArmory.MOD_ID; }

    @Override
    public void initialize(IClientAPI api) {
        ClientEventRegistry.ENTITY_RADAR_UPDATE_EVENT.subscribe(CubicDreamsArmory.MOD_ID, event -> {
            Entity entity = event.getWrappedEntity().getEntityRef().get();
            if (entity != null && ShrubView.isHiddenFromMaps(entity)) event.cancel();
        });
    }
}
