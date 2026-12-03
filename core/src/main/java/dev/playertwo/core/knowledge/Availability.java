package dev.playertwo.core.knowledge;

/** How hard a source really is to reach right now; multiplies its cost. Lets the planner avoid sources that are rare or far away. */
public interface Availability {
    double factor(Source source);
    Availability NONE = s -> 1.0;
}
