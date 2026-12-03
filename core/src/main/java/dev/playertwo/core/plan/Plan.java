package dev.playertwo.core.plan;

import java.util.List;

/** Ordered steps, or the reason the goal can't be reached ({@code missing} lists items with no known route). */
public record Plan(List<Step> steps, List<String> missing, double cost) {
    public boolean feasible() { return missing.isEmpty(); }
}
