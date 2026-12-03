package dev.playertwo.mc;

import dev.playertwo.core.plan.Preferences;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/** Preferences: built-in defaults, overridden by {@code config/playertwo/preferences.json} which players (or the GUI) edit. */
final class PrefsStore {
    static final Preferences PREFS = new Preferences();

    private PrefsStore() {}

    private static Path file() { return Platform.configDir().resolve("playertwo").resolve("preferences.json"); }

    static void load() {
        try (var in = PrefsStore.class.getResourceAsStream("/playertwo/defaults.json")) {
            PREFS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (Exception e) { KnowledgeLoader.LOG.warn("No default preferences: {}", e.toString()); }
        Path f = file();
        try {
            if (Files.exists(f)) try (Reader r = Files.newBufferedReader(f)) { PREFS.load(r); }
            else save();
        } catch (Exception e) { KnowledgeLoader.LOG.warn("Bad preferences file {}: {}", f, e.toString()); }
    }

    static void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), PREFS.toJson());
        } catch (IOException e) { KnowledgeLoader.LOG.warn("Couldn't save preferences: {}", e.toString()); }
    }
}
