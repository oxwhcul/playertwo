package dev.playertwo.mc;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Menu icons are paper with a custom-model-data number; the mod's resources map each number to its own 16x16 texture
 * (assets/minecraft/models/item/paper.json). Without those resources they simply show as paper.
 */
final class Icons {
    static final int FOLLOW = 1, STAY = 2, GUARD = 3, FARM = 4, GET = 5, BACKPACK = 6, PREFS = 7, UNLOAD = 8, STATUS = 9, AUTONOMY = 10, LOOT = 11,
            BLACKLIST = 12, WHITELIST = 13, PREFERRED = 14, RECIPE_PREFERRED = 15, RECIPE_DISABLED = 16;

    private Icons() {}

    static ItemStack stack(int icon) { return Compat.modelData(new ItemStack(Items.PAPER), icon); }
}
