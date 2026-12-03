package dev.playertwo.mc;

import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge implementations of what the shared code needs from the loader. */
final class Platform {
    private Platform() {}

    static Path configDir() { return FMLPaths.CONFIGDIR.get(); }

    static ServerPlayer fakePlayer(ServerLevel level) { return FakePlayerFactory.getMinecraft(level); }

    // Item storage of whatever is at pos, through the loader's own interface so modded machines work.
    private static final Direction[] SIDES = {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN, null};

    private static IItemHandler handler(ServerLevel level, BlockPos pos, Direction side) {
        var be = level.getBlockEntity(pos);
        return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
    }

    /** Returns how many of the stack went in. */
    static int insert(ServerLevel level, BlockPos pos, ItemStack stack) {
        for (Direction side : SIDES) {
            IItemHandler h = handler(level, pos, side);
            if (h == null) continue;
            int in = stack.getCount() - ItemHandlerHelper.insertItem(h, stack.copy(), false).getCount();
            if (in > 0) return in;
        }
        return 0;
    }

    static ItemStack extract(ServerLevel level, BlockPos pos, Item item, int max) {
        for (Direction side : SIDES) {
            IItemHandler h = handler(level, pos, side);
            if (h == null || max <= 0) continue;
            for (int i = 0; i < h.getSlots(); i++) {
                if (!h.getStackInSlot(i).is(item)) continue;
                ItemStack out = h.extractItem(i, max, false);
                if (!out.isEmpty()) return out;
            }
        }
        return ItemStack.EMPTY;
    }
}
