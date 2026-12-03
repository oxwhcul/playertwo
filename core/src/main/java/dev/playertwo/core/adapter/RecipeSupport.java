package dev.playertwo.core.adapter;

import java.util.List;

/**
 * How the companion performs a recipe type.
 * <ul>
 *   <li>{@code HAND}: crafting grid / inventory, no station.</li>
 *   <li>{@code STATION}: place or find {@code station}, insert inputs (and {@code fuel} if listed), wait, collect.</li>
 *   <li>{@code requires} (any mode): items, any one of which must be held but is not consumed (a knife for a cutting board).</li>
 *   <li>{@code STATION_TOOL}: like STATION but the companion applies a tool by hand (cutting boards, anvils).</li>
 *   <li>{@code MACHINE}: a station somebody has already built and powered (rotation, energy, mana): insert, wait, collect.
 *       Never crafted or placed by the companion.</li>
 *   <li>{@code DROP}: like MACHINE, but the inputs are thrown onto the standing station (apothecary, mana pool, altar).</li>
 *   <li>{@code APPLY}: place the first input as a block and right-click it with the second.</li>
 *   <li>{@code POLISH}: hold a {@code requires} tool in one hand and the input in the other, and use it.</li>
 *   <li>{@code UNSUPPORTED}: planner ignores recipes of this type.</li>
 * </ul>
 */
public record RecipeSupport(Mode mode, String station, double cost, List<String> fuel, List<String> requires) {
    public enum Mode { HAND, STATION, STATION_TOOL, MACHINE, DROP, APPLY, POLISH, UNSUPPORTED }
    public static final RecipeSupport UNSUPPORTED = new RecipeSupport(Mode.UNSUPPORTED, null, Double.MAX_VALUE, List.of(), List.of());
    public RecipeSupport(Mode mode, String station, double cost) { this(mode, station, cost, List.of(), List.of()); }
    public RecipeSupport(Mode mode, String station, double cost, List<String> fuel) { this(mode, station, cost, fuel, List.of()); }
    /** The station must already be standing in the world. */
    public boolean standingOnly() { return mode == Mode.MACHINE || mode == Mode.DROP; }
    public boolean supported() { return mode != Mode.UNSUPPORTED; }
}
