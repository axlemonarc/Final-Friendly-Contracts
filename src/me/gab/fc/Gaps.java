package me.gab.fc;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;

/** Fills the glass panes that Style.fill leaves empty. Menu.open calls this in its place. */
final class Gaps {
    static void fill(Inventory inv, Enum<?> screen, boolean deposit, boolean full, String title) {
        Style.fill(inv, screen, deposit, full, title);
        if (deposit) return; // menus where players place items stay untouched
        Look.apply(inv);

        String name = screen.name();
        if (name.equals("BOARD")) {
            // Contract Board: bottom row only
            paint(inv, 45, 53, Material.BLUE_STAINED_GLASS_PANE);
        } else if (title.equals("FRIENDLY: NEW ERA") || title.equals("New Contract")) {
            Material pane = switch (name) {
                case "NEW" -> Material.GREEN_STAINED_GLASS_PANE;
                case "SOLO" -> Material.ORANGE_STAINED_GLASS_PANE;
                case "PUBLIC" -> Material.CYAN_STAINED_GLASS_PANE;
                default -> Material.BLUE_STAINED_GLASS_PANE;
            };
            // Rows 2-5, columns 3-7: the area that showed the plain chest background
            for (int row = 1; row <= 4; row++) paint(inv, row * 9 + 2, row * 9 + 6, pane);
        }
    }

    /** Puts a pane in every empty slot from first to last. Buttons are never replaced. */
    private static void paint(Inventory inv, int first, int last, Material pane) {
        for (int slot = first; slot <= last; slot++) {
            if (inv.getItem(slot) == null) inv.setItem(slot, Menu.pane(pane));
        }
    }
}
