package dev.playertwo.core.knowledge;

import java.util.*;

/**
 * Everything the companion knows about how items come to exist. The platform layer fills it
 * from the live registries (recipes, loot tables, tags) of whatever mods are loaded, so unknown
 * mods work without bespoke code as long as they use standard data-driven recipes and loot.
 */
public final class Knowledge {
    private final Map<String, List<Recipe>> byOutput = new HashMap<>();
    private final Map<String, List<Source>> sources = new HashMap<>();

    public void addRecipe(Recipe r) { byOutput.computeIfAbsent(r.output(), k -> new ArrayList<>()).add(r); }

    public void addSource(String item, Source s) { sources.computeIfAbsent(item, k -> new ArrayList<>()).add(s); }

    public void clearSources(String item) { sources.remove(item); }

    public List<Recipe> recipesFor(String item) { return byOutput.getOrDefault(item, List.of()); }

    public List<Source> sourcesFor(String item) { return sources.getOrDefault(item, List.of()); }

    public int recipeCount() { return byOutput.values().stream().mapToInt(List::size).sum(); }

    public void clear() { byOutput.clear(); sources.clear(); }
}
