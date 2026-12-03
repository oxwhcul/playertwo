package dev.playertwo.mc;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;

/** Spawning helpers; entity type registration lives in each loader module. */
public final class CompanionSpawner {
    private CompanionSpawner() {}

    public static CompanionEntity spawn(ServerLevel level, BlockPos pos, ServerPlayer owner) {
        CompanionEntity e = CompanionEntity.TYPE.spawn(level, pos, MobSpawnType.COMMAND);
        if (e == null) return null;
        if (owner != null) e.setOwner(owner);
        e.setCustomName(net.minecraft.network.chat.Component.literal(CompanionEntity.nameFor(nextNumber(level, e))));
        return e;
    }

    /** Smallest number from 2 up that no loaded companion uses (so a replacement for a dead one reuses its number). */
    private static int nextNumber(ServerLevel level, CompanionEntity self) {
        java.util.Set<Integer> used = new java.util.HashSet<>();
        for (ServerLevel l : level.getServer().getAllLevels())
            for (var c : l.getEntities(CompanionEntity.TYPE, x -> x != self)) {
                String n = c.getName().getString();
                if (n.equals(CompanionEntity.nameFor(2))) used.add(2);
                else if (n.startsWith("Player ")) try { used.add(Integer.parseInt(n.substring(7))); } catch (NumberFormatException ignored) { }
            }
        int n = 2;
        while (used.contains(n)) n++;
        return n;
    }
}
