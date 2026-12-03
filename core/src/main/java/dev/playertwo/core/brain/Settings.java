package dev.playertwo.core.brain;

import com.google.gson.*;
import java.io.Reader;

/**
 * Per-installation settings, loaded from {@code config/playertwo/settings.json}.
 * <ul>
 *   <li>{@code autonomy}: ALWAYS (default), OWNER_ONLY (acts only while its owner is online) or COMMANDED_ONLY
 *       (never starts chores; only does what it is told). Servers that ban automation should use COMMANDED_ONLY.</li>
 *   <li>{@code llm}: optional natural-language layer; disabled unless an endpoint is configured.</li>
 * </ul>
 */
public final class Settings {
    public enum Autonomy { ALWAYS, OWNER_ONLY, COMMANDED_ONLY }

    public Autonomy autonomy = Autonomy.ALWAYS;
    public String llmProtocol = "openai";           // "openai" (Ollama, LM Studio, vLLM, ...) or "anthropic"
    public String llmEndpoint = "";                 // empty = LLM disabled
    public String llmModel = "";
    public String llmApiKeyEnv = "PLAYERTWO_LLM_KEY"; // key is read from this environment variable, never stored on disk

    public boolean llmJsonMode = true;              // ask the endpoint for JSON-only output (helps very small models); retried without if rejected
    public boolean debug = true;                    // trace goals, plans, steps and stuck events to logs/playertwo-debug.log
    public boolean autoLoot = true;                 // blocks/mobs it breaks or kills deposit straight into its inventory instead of spawning item entities

    public boolean teleport = true;                 // like a pet: teleport to the owner when left behind, stuck or caught in a current
    public int flattenRadius = 5;                   // "flatten" covers a square of 2r+1 blocks around the marked one

    public boolean llmEnabled() { return !llmEndpoint.isBlank() && !llmModel.isBlank(); }

    public void load(Reader r) {
        JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
        if (o.has("autonomy")) autonomy = Autonomy.valueOf(o.get("autonomy").getAsString().toUpperCase());
        if (o.has("debug")) debug = o.get("debug").getAsBoolean();
        if (o.has("auto_loot")) autoLoot = o.get("auto_loot").getAsBoolean();
        if (o.has("teleport")) teleport = o.get("teleport").getAsBoolean();
        if (o.has("flatten_radius")) flattenRadius = Math.max(1, Math.min(16, o.get("flatten_radius").getAsInt()));
        if (o.has("llm")) {
            JsonObject l = o.getAsJsonObject("llm");
            if (l.has("protocol")) llmProtocol = l.get("protocol").getAsString();
            if (l.has("endpoint")) llmEndpoint = l.get("endpoint").getAsString();
            if (l.has("model")) llmModel = l.get("model").getAsString();
            if (l.has("json_mode")) llmJsonMode = l.get("json_mode").getAsBoolean();
            if (l.has("api_key_env")) llmApiKeyEnv = l.get("api_key_env").getAsString();
        }
    }

    public String toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("autonomy", autonomy.name());
        o.addProperty("auto_loot", autoLoot);
        o.addProperty("debug", debug);
        o.addProperty("teleport", teleport);
        o.addProperty("flatten_radius", flattenRadius);
        JsonObject l = new JsonObject();
        l.addProperty("json_mode", llmJsonMode);
        l.addProperty("protocol", llmProtocol); l.addProperty("endpoint", llmEndpoint);
        l.addProperty("model", llmModel); l.addProperty("api_key_env", llmApiKeyEnv);
        o.add("llm", l);
        return new GsonBuilder().setPrettyPrinting().create().toJson(o);
    }
}
