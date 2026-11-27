package dev.estructuras;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.CommandSender;

final class Msg {
    static final String PERM = "estructuras.admin";

    private Msg() {}

    static void send(CommandSender to, String text, NamedTextColor color) {
        to.sendMessage(Component.text("[Estructuras] ", NamedTextColor.GOLD)
                .append(Component.text(text, color)));
    }

    static Component plain(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
