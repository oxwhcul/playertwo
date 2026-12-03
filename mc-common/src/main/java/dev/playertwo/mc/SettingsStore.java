package dev.playertwo.mc;

import dev.playertwo.core.brain.Settings;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** {@code config/playertwo/settings.json}: autonomy mode and the optional LLM endpoint. */
final class SettingsStore {
    static final Settings SETTINGS = new Settings();

    private SettingsStore() {}

    private static Path file() { return Platform.configDir().resolve("playertwo").resolve("settings.json"); }

    static void load() {
        Path f = file();
        try {
            if (Files.exists(f)) try (Reader r = Files.newBufferedReader(f)) { SETTINGS.load(r); }
            else { Files.createDirectories(f.getParent()); Files.writeString(f, SETTINGS.toJson()); }
        } catch (Exception e) { KnowledgeLoader.LOG.warn("Bad settings file {}: {}", f, e.toString()); }
    }

    static void save() {
        try { Files.writeString(file(), SETTINGS.toJson()); } catch (Exception e) { KnowledgeLoader.LOG.warn("Couldn't save settings: {}", e.toString()); }
    }
}
