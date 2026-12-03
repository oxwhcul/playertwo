package dev.playertwo.core.adapter;

import java.util.List;

/**
 * How the companion performs a recipe type.
 * <ul>
 *   <li>{@code HAND}: crafting grid / inventory, no station.</li>
 *   <li>{@code STATION}: place or find {@code station}, insert inputs (and {@code fuel} if listed), wait, collect.</li>
 *   <li>{@code requires} (any mode): items, any one of which must be held but is not consumed (a knife for a cutting board).</li>
 *   <li>{@code STATION_TOOL}: like STATION but the companion applies a tool by hand (cutting boards, anvils).</li>
 *   <li>{@code UNSUPPORTED}: planner ignores recipes of this type.</li>
 * </ul>
 */
public record RecipeSupport(Mode mode, String station, double cost, List<String> fuel, List<String> requires) {
    public enum Mode { HAND, STATION, STATION_TOOL, UNSUPPORTED }
    public static final RecipeSupport UNSUPPORTED = new RecipeSupport(Mode.UNSUPPORTED, null, Double.MAX_VALUE, List.of(), List.of());
    public RecipeSupport(Mode mode, String station, double cost) { this(mode, station, cost, List.of(), List.of()); }
    public RecipeSupport(Mode mode, String station, double cost, List<String> fuel) { this(mode, station, cost, fuel, List.of()); }
    public boolean supported() { return mode != Mode.UNSUPPORTED; }
}
