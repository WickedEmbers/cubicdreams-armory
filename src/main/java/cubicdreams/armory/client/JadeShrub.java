package cubicdreams.armory.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Only loaded by Jade, if it's there: looking at a hidden player names the plant, as for any block, and not the player. */
@WailaPlugin
public final class JadeShrub implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration jade) {
        jade.addRayTraceCallback((hit, accessor, original) -> {
            if (!(accessor instanceof EntityAccessor seen)) return accessor;
            BlockState shrub = ShrubView.shrubOf(seen.getEntity());
            if (shrub == null) return accessor;
            var at = seen.getHitResult().getLocation();
            return jade.blockAccessor().blockState(shrub).hit(new BlockHitResult(at, Direction.UP, BlockPos.containing(at), false)).build();
        });
    }
}
