package dev.playertwo.core.knowledge;

import java.util.List;

/**
 * A mod-agnostic recipe. {@code type} is the registry id of the recipe type
 * (e.g. {@code minecraft:smelting}); {@link dev.playertwo.core.adapter.AdapterRegistry}
 * decides whether and how the companion can perform it.
 */
public record Recipe(String id, String type, List<Ingredient> inputs, String output, int outputCount) {}
