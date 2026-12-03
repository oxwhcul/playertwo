package dev.playertwo.mc;

import dev.playertwo.core.brain.CommandParser;
import dev.playertwo.core.brain.Goal;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** Chat and command handling: "p2 get 8 iron ingots", "p2 follow", "p2 stay". */
public final class CompanionChat {
    private CompanionChat() {}

    /** The player's own companion (nearest owned one). */
    static Optional<CompanionEntity> companionOf(ServerPlayer p) {
        return p.serverLevel().getEntities(CompanionEntity.TYPE, e -> p.getUUID().equals(e.ownerId())).stream()
                .map(e -> (CompanionEntity) e)
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
    }

    static void onChat(ServerPlayer sender, String text) {
        if (sender == null || text == null) return;
        String t = text.trim();
        String lower = t.toLowerCase();
        String rest = null;
        for (String prefix : new String[] {"p2 ", "p2, ", "p2: ", "companion ", "companion, "}) {
            if (lower.startsWith(prefix)) { rest = t.substring(prefix.length()); break; }
        }
        if (rest == null) return;
        String reply = apply(companionOf(sender).orElse(null), rest, m -> sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(m)));
        if (reply != null) sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(reply));
    }

    /** @return message for the sender, or null if the companion will speak for itself */
    static String apply(CompanionEntity c, String command, java.util.function.Consumer<String> later) {
        if (c == null) return "You don't have a companion here. Use /companion spawn.";
        var parser = new CommandParser(KnowledgeLoader.ITEM_IDS);
        Optional<Goal> g = parser.parse(command);
        if (g.isEmpty() && SettingsStore.SETTINGS.llmEnabled()) {
            askLlm(c, command, parser, later);
            return "<" + c.getName().getString() + "> Let me think...";
        }
        if (g.isEmpty()) return "<" + c.getName().getString() + "> I didn't understand that.";
        c.brain().setGoal(g.get());
        return "<" + c.getName().getString() + "> " + describe(g.get());
    }

    /** The model only picks a goal; the request runs on its own thread so a slow model never stalls the server. */
    private static void askLlm(CompanionEntity c, String command, CommandParser parser, java.util.function.Consumer<String> later) {
        var s = SettingsStore.SETTINGS;
        String key = System.getenv(s.llmApiKeyEnv);
        var client = new dev.playertwo.core.llm.HttpLlmClient(
                "anthropic".equalsIgnoreCase(s.llmProtocol) ? dev.playertwo.core.llm.HttpLlmClient.Protocol.ANTHROPIC : dev.playertwo.core.llm.HttpLlmClient.Protocol.OPENAI,
                s.llmEndpoint, s.llmModel, key, parser).jsonMode(s.llmJsonMode);
        String context = "Companion inventory: " + c.body().inventory();
        var server = c.level().getServer();
        java.util.concurrent.CompletableFuture.supplyAsync(() -> client.interpret(command, context)).thenAccept(goal -> server.execute(() -> {
            String name = c.getName().getString();
            if (goal.isPresent()) { c.brain().setGoal(goal.get()); later.accept("<" + name + "> " + describe(goal.get())); }
            else later.accept("<" + name + "> I didn't understand that.");
        }));
    }

    static String describe(Goal g) {
        if (g instanceof Goal.Obtain o) return "On it: " + o.count() + " x " + o.item() + ".";
        if (g instanceof Goal.Follow) return "Following you.";
        if (g instanceof Goal.Stay) return "Staying here.";
        if (g instanceof Goal.Farm) return "I'll tend the crops.";
        if (g instanceof Goal.Unload) return "Unloading.";
        if (g instanceof Goal.Refuel) return "Refuelling.";
        return "Flattening.";
    }
}
