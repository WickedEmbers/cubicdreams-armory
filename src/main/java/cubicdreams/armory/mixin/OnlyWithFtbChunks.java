package cubicdreams.armory.mixin;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** Uses the two FTB Chunks changes only when that mod is there, so the log stays clean without it. */
public final class OnlyWithFtbChunks implements IMixinConfigPlugin {
    @Override
    public List<String> getMixins() {
        if (LoadingModList.get().getModFileById("ftbchunks") == null) return List.of();
        return FMLEnvironment.dist.isClient() ? List.of("FtbChunksFarMixin", "FtbChunksNearbyMixin") : List.of("FtbChunksFarMixin");
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
