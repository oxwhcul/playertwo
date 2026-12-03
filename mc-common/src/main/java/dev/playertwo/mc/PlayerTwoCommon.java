package dev.playertwo.mc;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Loader-independent entry points; each loader module wires its own events to these. */
public final class PlayerTwoCommon {
    public static final String ID = "playertwo";

    private PlayerTwoCommon() {}

    public static void init() { PrefsStore.load(); SettingsStore.load(); }
    public static void serverStarted(MinecraftServer s) { KnowledgeLoader.reload(s); }
    public static void dataReloaded(MinecraftServer s) { KnowledgeLoader.reload(s); }
    public static void serverStopped() { KnowledgeLoader.clear(); }
    public static void chat(ServerPlayer p, String text) { CompanionChat.onChat(p, text); }
    public static void commands(CommandDispatcher<CommandSourceStack> d) { CompanionCommand.register(d); }
}
