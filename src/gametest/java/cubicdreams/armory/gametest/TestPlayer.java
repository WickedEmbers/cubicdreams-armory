package cubicdreams.armory.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.UUID;

/**
 * A survival player that can be hurt and that mobs can see. NeoForge's fake player, because it has a working connection that sends nothing:
 * the players GameTestHelper makes can't be hurt, and they break in a big modpack, where other mods send them their own data.
 */
public final class TestPlayer extends FakePlayer {
    private TestPlayer(ServerLevel level) { 
        super(level, new GameProfile(UUID.randomUUID(), "test-player"));
        ObfuscationReflectionHelper.setPrivateValue(ServerPlayer.class, this, 0, "spawnInvulnerableTime");   // fake players don't tick, so it would never run out
    }

    public static TestPlayer at(GameTestHelper h, double x, double y, double z) {
        TestPlayer p = new TestPlayer(h.getLevel());
        p.setGameMode(GameType.SURVIVAL);
        Vec3 v = h.absoluteVec(new Vec3(x, y, z));
        p.moveTo(v.x, v.y, v.z, 0, 0);
        return p;
    }

    @Override public boolean isInvulnerableTo(DamageSource source) { return false; }
}
