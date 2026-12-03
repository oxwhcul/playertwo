package dev.playertwo.mc;

import java.nio.file.Path;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** NeoForge implementations of what the shared code needs from the loader. */
final class Platform {
    private Platform() {}

    static Path configDir() { return FMLPaths.CONFIGDIR.get(); }

    static ServerPlayer fakePlayer(ServerLevel level) { return FakePlayerFactory.getMinecraft(level); }
}
