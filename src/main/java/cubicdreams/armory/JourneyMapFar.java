package cubicdreams.armory;

import journeymap.api.v2.common.JourneyMapPlugin;
import journeymap.api.v2.common.event.ServerEventRegistry;
import journeymap.api.v2.server.IServerAPI;
import journeymap.api.v2.server.IServerPlugin;

/**
 * Only loaded by JourneyMap, if it's there: a server with JourneyMap tells everyone where the players far away are.
 * It leaves out those who are hidden, also for operators.
 */
@JourneyMapPlugin(apiVersion = "2.0.0")
public final class JourneyMapFar implements IServerPlugin {
    @Override public String getModId() { return CubicDreamsArmory.MOD_ID; }

    @Override
    public void initialize(IServerAPI api) {
        try {
            ServerEventRegistry.PLAYER_RADAR_UPDATE_EVENT.subscribe(CubicDreamsArmory.MOD_ID, event -> {
                if (event.getRemote() != null && ShrubDisguise.shrubOf(event.getRemote()) != null) event.setVisible(false);
            });
        } catch (LinkageError e) {
            // An older JourneyMap that can't ask: players nearby are still hidden.
        }
    }
}
