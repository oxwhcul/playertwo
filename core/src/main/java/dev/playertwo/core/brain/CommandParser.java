package dev.playertwo.core.brain;

import java.util.*;
import java.util.regex.*;

/** Offline chat understanding; the LLM layer falls back to this when unavailable. */
public final class CommandParser {
    private static final Pattern GET = Pattern.compile("^(?:get|gather|craft|make|collect|fetch|mine)\\s+(?:(\\d+)\\s+)?(.+)$");

    private final Set<String> knownItems;

    /** @param knownItems full ids (namespace:path) of every registered item, for fuzzy name matching */
    public CommandParser(Collection<String> knownItems) { this.knownItems = new HashSet<>(knownItems); }

    public Optional<Goal> parse(String text) {
        String t = text.toLowerCase(Locale.ROOT).trim().replaceAll("[.!?]+$", "");
        if (t.matches("(follow( me)?|come( here)?|come with me|guard( me)?|protect( me)?)")) return Optional.of(new Goal.Follow());
        if (t.matches("(stay|wait|stop|stay here|hold)")) return Optional.of(new Goal.Stay());
        if (t.matches("(flatten|level)( (the |this )?(area|ground|land))?")) return Optional.of(new Goal.Flatten());
        if (t.matches("(farm|harvest|tend( the)? (crops|farm)|farm for me|harvest( the)? crops)")) return Optional.of(new Goal.Farm());
        if (t.matches("(unload|unload (your )?(inventory|stuff|items)|drop (it )?off|drop off (your )?(stuff|items|inventory)|empty (out )?(your )?(inventory|backpack)|store (your )?(stuff|items)|put (your )?(stuff|things|items) away|stash (your )?(stuff|items))")) return Optional.of(new Goal.Unload());
        if (t.matches("(refuel|fuel( up)?|feed)( (the |your )?(generators?|machines?|burners?|endoflames?))?")) return Optional.of(new Goal.Refuel());
        Matcher m = GET.matcher(t);
        if (m.matches()) {
            int n = m.group(1) == null ? 1 : Integer.parseInt(m.group(1));
            return resolve(m.group(2)).map(id -> new Goal.Obtain(id, n));
        }
        return Optional.empty();
    }

    /** "iron ingot" / "iron ingots" / "minecraft:iron_ingot" -> id. Prefers minecraft, then shortest match. */
    public Optional<String> resolve(String name) {
        String n = name.trim().replace(' ', '_');
        if (knownItems.contains(n)) return Optional.of(n);
        List<String> variants = new ArrayList<>(List.of(n));
        if (n.endsWith("s")) variants.add(n.substring(0, n.length() - 1));
        if (n.endsWith("es")) variants.add(n.substring(0, n.length() - 2));
        for (String v : variants) {
            List<String> hits = knownItems.stream().filter(id -> id.substring(id.indexOf(':') + 1).equals(v)).sorted(
                    Comparator.comparing((String id) -> !id.startsWith("minecraft:")).thenComparing(id -> id)).toList();
            if (!hits.isEmpty()) return Optional.of(hits.get(0));
        }
        return Optional.empty();
    }
}
