package dev.playertwo.mc;

import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Fabric implementations of what the shared code needs from the loader. */
final class Platform {
    private Platform() {}

    static Path configDir() { return FabricLoader.getInstance().getConfigDir(); }

    static ServerPlayer fakePlayer(ServerLevel level) { return FakePlayer.get(level); }

    // Item storage of whatever is at pos, through the loader's own interface so modded machines work.
    private static final Direction[] SIDES = {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN, null};

    /** Returns how many of the stack went in. */
    static int insert(ServerLevel level, BlockPos pos, ItemStack stack) {
        for (Direction side : SIDES) {
            var storage = ItemStorage.SIDED.find(level, pos, side);
            if (storage == null) continue;
            try (Transaction t = Transaction.openOuter()) {
                long n = storage.insert(ItemVariant.of(stack), stack.getCount(), t);
                if (n > 0) { t.commit(); return (int) n; }
            }
        }
        return 0;
    }

    static ItemStack extract(ServerLevel level, BlockPos pos, Item item, int max) {
        for (Direction side : SIDES) {
            var storage = ItemStorage.SIDED.find(level, pos, side);
            if (storage == null || max <= 0) continue;
            try (Transaction t = Transaction.openOuter()) {
                long n = storage.extract(ItemVariant.of(item), max, t);
                if (n > 0) { t.commit(); return new ItemStack(item, (int) n); }
            }
        }
        return ItemStack.EMPTY;
    }
}
