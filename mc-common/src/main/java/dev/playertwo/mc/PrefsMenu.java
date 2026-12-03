package dev.playertwo.mc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Preferences editor as a vanilla chest menu: it needs no client-side code, so it works on every loader/version and
 * with unmodified clients. Top row = tabs; below = the entries of the selected list. Click an entry to remove it;
 * click an empty slot while holding an item to add that item (recipe tabs add every recipe that produces it).
 */
final class PrefsMenu extends ChestMenu {
    private enum Tab {
        BLACKLIST("Blacklist", Icons.BLACKLIST), WHITELIST("Whitelist", Icons.WHITELIST), PREFER("Preferred", Icons.PREFERRED),
        PREFER_RECIPE("Preferred recipes", Icons.RECIPE_PREFERRED), DISABLE_RECIPE("Disabled recipes", Icons.RECIPE_DISABLED);
        final String label; final int icon;
        Tab(String label, int icon) { this.label = label; this.icon = icon; }
        boolean recipes() { return this == PREFER_RECIPE || this == DISABLE_RECIPE; }
    }

    private static final int FIRST_ENTRY = 9, SLOTS = 54;
    private final SimpleContainer view;
    private Tab tab = Tab.BLACKLIST;
    private List<String> shown = new ArrayList<>();

    private PrefsMenu(int id, net.minecraft.world.entity.player.Inventory inv, SimpleContainer view) {
        super(MenuType.GENERIC_9x6, id, inv, view, 6);
        this.view = view;
        refresh();
    }

    static void open(ServerPlayer p) {
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new PrefsMenu(id, inv, new SimpleContainer(SLOTS)), Component.literal("Companion")));
    }

    private Collection<String> list(Tab t) {
        var p = PrefsStore.PREFS;
        return switch (t) {
            case BLACKLIST -> p.blacklist; case WHITELIST -> p.whitelist; case PREFER -> p.preferred;
            case PREFER_RECIPE -> p.preferredRecipes; case DISABLE_RECIPE -> p.disabledRecipes;
        };
    }

    private void refresh() {
        view.clearContent();
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            ItemStack s = Icons.stack(tabs[i].icon);
            Compat.named(s, Component.literal((tabs[i] == tab ? "> " : "") + tabs[i].label));
            view.setItem(i, s);
        }
        for (int i = tabs.length; i < 9; i++) view.setItem(i, Compat.named(new ItemStack(Items.GRAY_STAINED_GLASS_PANE), Component.literal(" ")));
        shown = new ArrayList<>(list(tab));
        for (int i = 0; i < shown.size() && FIRST_ENTRY + i < SLOTS; i++) {
            String token = shown.get(i);
            var rl = net.minecraft.resources.ResourceLocation.tryParse(token);
            var item = rl != null && BuiltInRegistries.ITEM.containsKey(rl) ? BuiltInRegistries.ITEM.get(rl) : Items.PAPER;
            view.setItem(FIRST_ENTRY + i, Compat.named(new ItemStack(item), Component.literal(token)));
        }
        broadcastChanges();
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (slot < 0 || slot >= SLOTS) return; // never let items move in or out
        if (slot < Tab.values().length) { tab = Tab.values()[slot]; refresh(); return; }
        if (slot < FIRST_ENTRY) return;
        int idx = slot - FIRST_ENTRY;
        var coll = list(tab);
        if (idx < shown.size()) {
            coll.remove(shown.get(idx));
            PrefsStore.save(); refresh(); return;
        }
        ItemStack held = getCarried();
        if (held.isEmpty()) return;
        String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
        if (tab.recipes()) { for (var r : KnowledgeLoader.KNOWLEDGE.recipesFor(id)) coll.add(r.id()); }
        else coll.add(id);
        PrefsStore.save(); refresh();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
}
