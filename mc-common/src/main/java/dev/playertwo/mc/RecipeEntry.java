package dev.playertwo.mc;

import net.minecraft.world.item.crafting.Recipe;

/** A recipe plus its id, hiding the 1.20 (Recipe#getId) vs 1.21 (RecipeHolder) difference. */
public record RecipeEntry(String id, Recipe<?> recipe) {}
