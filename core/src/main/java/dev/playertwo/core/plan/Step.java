package dev.playertwo.core.plan;

import dev.playertwo.core.adapter.RecipeSupport;
import dev.playertwo.core.knowledge.Recipe;
import dev.playertwo.core.knowledge.Source;

/** One executable unit of a plan, in dependency order. */
public sealed interface Step {
    /** Acquire {@code count} of {@code item} from a world source (mine a block, kill a mob...). */
    record Gather(String item, int count, Source source) implements Step {}
    /** Run {@code recipe} {@code runs} times using {@code support} (hand, station or station+tool). */
    record Craft(Recipe recipe, int runs, RecipeSupport support) implements Step {}
}
