package dev.playertwo.core.knowledge;

import java.util.List;

/** One recipe slot: any of {@code alternatives} (tags already expanded by the platform layer) x {@code count}. */
public record Ingredient(List<String> alternatives, int count) {
    public static Ingredient of(int count, String... items) { return new Ingredient(List.of(items), count); }
}
