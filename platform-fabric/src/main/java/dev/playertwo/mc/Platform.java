package dev.playertwo.mc;

import java.nio.file.Path;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Fabric implementations of what the shared code needs from the loader. */
final class Platform {
    private Platform() {}

    static Path configDir() { return FabricLoader.getInstance().getConfigDir(); }

    static ServerPlayer fakePlayer(ServerLevel level) { return FakePlayer.get(level); }
}
