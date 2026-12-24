package me.gab.fc;

import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Menu text: bold names, plain descriptions, no italics, one meaning per colour. */
final class Look {
    private static final Set<String> HEADINGS = Set.of("Contract Board", "New Contract", "Returns");

    static void apply(Inventory inv) {
        for (int slot = 0; slot < 54; slot++) {
            ItemStack shown = inv.getItem(slot);
            if (shown == null) continue;
            ItemStack copy = shown.clone();
            ItemMeta meta = copy.getItemMeta();
            if (meta == null) continue;
            Component name = meta.displayName();
            List<Component> lore = meta.lore();
            if (name == null && lore == null) continue;
            if (name != null) {
                meta.displayName(paint(name, nameColour(name))
                        .decoration(TextDecoration.BOLD, true)
                        .decoration(TextDecoration.ITALIC, false));
            }
            if (lore != null) meta.lore(lore.stream().map(Look::description).toList());
            copy.setItemMeta(meta);
            inv.setItem(slot, copy);
        }
    }

    private static TextColor nameColour(Component name) {
        String text = name instanceof TextComponent t ? t.content() : "";
        if (HEADINGS.contains(text) || text.contains("Back")) return NamedTextColor.GOLD;
        TextColor c = name.color();
        if (c == NamedTextColor.RED || c == NamedTextColor.GREEN) return c;
        return NamedTextColor.GOLD;
    }

    /** Red and green keep their meaning; everything else in a description becomes gray. */
    private static Component description(Component line) {
        TextColor c = line.color();
        TextColor use = c == NamedTextColor.RED || c == NamedTextColor.GREEN ? c : NamedTextColor.GRAY;
        return line.color(use)
                .decoration(TextDecoration.BOLD, false)
                .decoration(TextDecoration.ITALIC, false)
                .children(line.children().stream().map(Look::description).toList());
    }

    private static Component paint(Component part, TextColor colour) {
        return part.color(colour).children(part.children().stream().map(p -> paint(p, colour)).toList());
    }
}
