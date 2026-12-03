package dev.playertwo.core.llm;

import dev.playertwo.core.brain.Goal;
import java.util.Optional;

/** Optional natural-language layer. Returning empty means "fall back to the offline parser". */
public interface LlmClient {
    Optional<Goal> interpret(String playerMessage, String context);
}
