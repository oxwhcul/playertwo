package dev.playertwo.mc;

import dev.playertwo.core.brain.Goal;
import dev.playertwo.core.brain.Settings;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * What right-clicking the companion opens: its backpack with a row of action tabs along the top. Every action available as a
 * chat/command phrase is a tab here too, so nothing depends on typing. A vanilla 9x6 chest menu: no client code, works on every
 * loader and with unmodified clients. Requesting an item: click "Get" while holding the item on the cursor (left = 1, right = a stack).
 */
final class ActionMenu extends ChestMenu {
    private enum Act {
        FOLLOW(Icons.FOLLOW, "Follow"), STAY(Icons.STAY, "Stay"), GUARD(Icons.GUARD, "Guard"), FARM(Icons.FARM, "Farm"),
        GET(Icons.GET, "Get"), UNLOAD(Icons.UNLOAD, "Unload"), PREFS(Icons.PREFS, "Preferences"),
        AUTONOMY(Icons.AUTONOMY, "Autonomy"), LOOT(Icons.LOOT, "Auto-loot");
        final int icon; final String label;
        Act(int icon, String label) { this.icon = icon; this.label = label; }
    }

    static final int TABS = 9;

    /** Slots 0-8 are the tab buttons (nothing can be put in or taken out); the rest map onto the companion's inventory. */
    private static final class TabContainer implements Container {
        final ItemStack[] tabs = new ItemStack[TABS];
        final Container inv;
        TabContainer(Container inv) { this.inv = inv; java.util.Arrays.fill(tabs, ItemStack.EMPTY); }
        public int getContainerSize() { return TABS + inv.getContainerSize(); }
        public boolean isEmpty() { return inv.isEmpty(); }
        public ItemStack getItem(int i) { return i < TABS ? tabs[i] : inv.getItem(i - TABS); }
        public ItemStack removeItem(int i, int n) { return i < TABS ? ItemStack.EMPTY : inv.removeItem(i - TABS, n); }
        public ItemStack removeItemNoUpdate(int i) { return i < TABS ? ItemStack.EMPTY : inv.removeItemNoUpdate(i - TABS); }
        public void setItem(int i, ItemStack s) { if (i >= TABS) inv.setItem(i - TABS, s); }
        public boolean canPlaceItem(int i, ItemStack s) { return i >= TABS; }
        public void setChanged() { inv.setChanged(); }
        public boolean stillValid(Player p) { return true; }
        public void clearContent() {}
    }

    private final TabContainer view;
    private final CompanionEntity companion;

    private ActionMenu(int id, net.minecraft.world.entity.player.Inventory inv, TabContainer view, CompanionEntity c) {
        super(MenuType.GENERIC_9x6, id, inv, view, 6);
        this.view = view; this.companion = c;
        refresh();
    }

    static void open(ServerPlayer p, CompanionEntity c) {
        Goal g = c.brain().goal();
        Component title = Component.literal(c.getName().getString() + (g == null ? "" : " - " + CompanionChat.describe(g)));
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new ActionMenu(id, inv, new TabContainer(c.inventory), c), title));
    }

    private boolean mayConfigure(Player p) {
        return p instanceof ServerPlayer sp && (sp.hasPermissions(2) || sp.server.isSingleplayerOwner(sp.getGameProfile()));
    }

    private void refresh() {
        Goal g = companion.brain().goal();
        Settings s = SettingsStore.SETTINGS;
        Act[] acts = Act.values();
        for (int i = 0; i < acts.length; i++) {
            Act a = acts[i];
            boolean active = switch (a) {
                case FOLLOW -> g instanceof Goal.Follow; case STAY -> g instanceof Goal.Stay;
                case GUARD -> g instanceof Goal.Guard; case FARM -> g instanceof Goal.Farm;
                case LOOT -> s.autoLoot; case UNLOAD -> g instanceof Goal.Unload; default -> false;
            };
            String label = a.label + (a == Act.AUTONOMY ? ": " + s.autonomy.name().toLowerCase().replace('_', ' ') : "")
                    + (a == Act.LOOT ? (s.autoLoot ? ": on" : ": off") : "");
            view.tabs[i] = Compat.named(Icons.stack(a.icon), Component.literal((active ? "> " : "") + label));
        }
        broadcastChanges();
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (slot >= 0 && slot < TABS) {
            if (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE) { if (slot < Act.values().length) act(Act.values()[slot], button, player); }
            return;
        }
        super.clicked(slot, button, type, player);
    }

    private void act(Act a, int button, Player player) {
        if (!(player instanceof ServerPlayer sp)) return;
        var brain = companion.brain();
        switch (a) {
            case FOLLOW -> brain.setGoal(new Goal.Follow());
            case STAY -> brain.setGoal(new Goal.Stay());
            case GUARD -> brain.setGoal(new Goal.Guard());
            case FARM -> brain.setGoal(new Goal.Farm());
            case GET -> {
                ItemStack held = getCarried();
                if (held.isEmpty()) return;
                String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
                int n = button == 1 ? Math.min(64, held.getMaxStackSize()) : 1;
                brain.setGoal(new Goal.Obtain(id, n));
                sp.sendSystemMessage(Component.literal("<" + companion.getName().getString() + "> " + CompanionChat.describe(new Goal.Obtain(id, n))));
            }
            case UNLOAD -> { companion.body().unloadAt(null); brain.setGoal(new Goal.Unload()); } // nearest container
            case PREFS -> { PrefsMenu.open(sp); return; }
            case AUTONOMY -> {
                if (!mayConfigure(player)) return;
                var v = Settings.Autonomy.values();
                SettingsStore.SETTINGS.autonomy = v[(SettingsStore.SETTINGS.autonomy.ordinal() + 1) % v.length];
                SettingsStore.save();
            }
            case LOOT -> {
                if (!mayConfigure(player)) return;
                SettingsStore.SETTINGS.autoLoot = !SettingsStore.SETTINGS.autoLoot;
                SettingsStore.save();
            }
        }
        refresh();
    }

    /** Shift-click moves items between the backpack and the player's inventory, never into the tab row. */
    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        Slot sl = slots.get(slot);
        if (slot < TABS || !sl.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = sl.getItem(), copy = stack.copy();
        int top = TABS + companion.inventory.getContainerSize();
        if (slot < top ? !moveItemStackTo(stack, top, slots.size(), true) : !moveItemStackTo(stack, TABS, top, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) sl.setByPlayer(ItemStack.EMPTY); else sl.setChanged();
        return copy;
    }
}
