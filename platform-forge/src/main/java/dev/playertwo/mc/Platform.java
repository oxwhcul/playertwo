package dev.playertwo.mc;

import java.nio.file.Path;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge implementations of what the shared code needs from the loader. */
final class Platform {
    private Platform() {}

    static Path configDir() { return FMLPaths.CONFIGDIR.get(); }

    static ServerPlayer fakePlayer(ServerLevel level) { return FakePlayerFactory.getMinecraft(level); }
}
