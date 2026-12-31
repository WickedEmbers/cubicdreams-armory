package cubicdreams.armory.mixin;

import cubicdreams.armory.client.ShrubView;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FTB Chunks can only be asked to add to its maps, not to leave something out, so this does it. Without FTB Chunks it does nothing. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbchunks.client.mapicon.EntityMapIcon", remap = false)
public abstract class FtbChunksNearbyMixin {
    @Shadow @Final private Entity entity;

    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true, require = 0)
    private void cubicdreams_armory$hideShrubs(CallbackInfoReturnable<Boolean> result) {
        if (ShrubView.isHiddenFromMaps(entity)) result.setReturnValue(false);
    }
}
