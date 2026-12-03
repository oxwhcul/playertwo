package dev.playertwo.core.knowledge;

/**
 * A way to get an item without a recipe.
 * <ul>
 *   <li>BLOCK: break {@code id}; {@code tool} is a tool requirement like {@code pickaxe:stone} (kind:minimum tier).</li>
 *   <li>MOB: kill (or wait on) entity {@code id}; {@code tool} unused.</li>
 *   <li>INTERACT: use item {@code tool} on entity {@code id}, consuming it (bucket on a cow gives milk).</li>
 * </ul>
 * {@code yield} is the expected item count per action; {@code cost} the relative effort of one action.
 */
public record Source(Kind kind, String id, double yield, double cost, String tool) {
    public enum Kind { BLOCK, MOB, INTERACT, FISHING, CHEST }
    public Source(Kind kind, String id, double yield, double cost) { this(kind, id, yield, cost, null); }
}
