package me.gab.fc;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.util.List;
import java.util.function.BiConsumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;

/** Replaces the anvil typing prompt. Contracts.prompt calls are pointed here. */
final class Typing {
    static void prompt(Contracts owner, Player player, String title, BiConsumer<Player, String> done) {
        InventoryHolder holder = player.getOpenInventory().getTopInventory().getHolder();
        Menu previous = holder instanceof Menu m ? m : null;

        DialogActionCallback save = (view, audience) -> Menu.later(() -> {
            if (!player.isOnline()) return;
            String typed = view.getText("value");
            done.accept(player, typed == null ? "" : typed.trim()); // the caller checks the input
        });
        DialogActionCallback back = (view, audience) -> Menu.later(() -> {
            if (player.isOnline() && previous != null) player.openInventory(previous.getInventory());
        });

        Dialog dialog = Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(bold(title, NamedTextColor.GOLD))
                        .canCloseWithEscape(false)
                        .body(List.of(DialogBody.plainMessage(plain("Type below, then press Save."))))
                        .inputs(List.of(DialogInput.text("value", plain("Your answer")).maxLength(30).build()))
                        .build())
                .type(DialogType.confirmation(
                        button("Save", NamedTextColor.GREEN, save),
                        button("Back", NamedTextColor.GOLD, back))));

        player.closeInventory();
        player.showDialog(dialog);
    }

    private static ActionButton button(String label, TextColor colour, DialogActionCallback action) {
        return ActionButton.builder(bold(label, colour))
                .action(DialogAction.customClick(action, ClickCallback.Options.builder().uses(1).build()))
                .build();
    }

    private static Component bold(String s, TextColor c) {
        return Component.text(s, c).decoration(TextDecoration.BOLD, true).decoration(TextDecoration.ITALIC, false);
    }

    private static Component plain(String s) {
        return Component.text(s, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
    }
}
