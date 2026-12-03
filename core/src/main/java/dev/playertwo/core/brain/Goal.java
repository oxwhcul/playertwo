package dev.playertwo.core.brain;

/** What the companion has been asked to do. */
public sealed interface Goal {
    record Obtain(String item, int count) implements Goal {}
    record Follow() implements Goal {}
    record Stay() implements Goal {}
    record Guard() implements Goal {}
    /** Harvest ripe crops nearby and replant them, until told otherwise. */
    record Farm() implements Goal {}
    /** Put surplus into a nearby container, keeping tools, armour and a stack of scaffolding blocks; then resume what it was doing. */
    record Unload() implements Goal {}
}
