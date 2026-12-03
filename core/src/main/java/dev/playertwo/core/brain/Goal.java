package dev.playertwo.core.brain;

/** What the companion has been asked to do. */
public sealed interface Goal {
    record Obtain(String item, int count) implements Goal {}
    record Follow() implements Goal {}
    record Stay() implements Goal {}
    /** Remove everything standing higher than a marked block, in a square around it. */
    record Flatten() implements Goal {}
    /** Feed whatever fuel-burning blocks are nearby from what's carried. No reading of power or mana levels: just top them up. */
    record Refuel() implements Goal {}
    /** Harvest ripe crops nearby and replant them, until told otherwise. */
    record Farm() implements Goal {}
    /** Put surplus into a nearby container, keeping tools, armour and a stack of scaffolding blocks; then resume what it was doing. */
    record Unload() implements Goal {}
}
