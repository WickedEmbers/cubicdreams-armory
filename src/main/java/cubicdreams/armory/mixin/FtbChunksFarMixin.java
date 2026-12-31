package cubicdreams.armory.mixin;

import cubicdreams.armory.ShrubDisguise;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A server with FTB Chunks tells teams and allies where their players far away are. This leaves out those who are hidden. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbchunks.LongRangePlayerTracker", remap = false)
public abstract class FtbChunksFarMixin {
    @Inject(method = "shouldTrack", at = @At("HEAD"), cancellable = true, require = 0)
    private void cubicdreams_armory$hideShrubs(ServerPlayer viewer, ServerPlayer seen, int distance, CallbackInfoReturnable<Boolean> result) {
        if (ShrubDisguise.shrubOf(seen) != null) result.setReturnValue(false);
    }
}
