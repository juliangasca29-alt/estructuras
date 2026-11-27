package dev.estructuras;

import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

/** /estructuras [menu|iniciar|pausar|reanudar|spawneo|ahora|reiniciar|intervalo|estado|recargar] */
final class EstructurasCommand implements TabExecutor {
    private static final List<String> SUBS = List.of(
            "menu", "iniciar", "pausar", "reanudar", "spawneo", "ahora", "reiniciar", "intervalo", "estado", "recargar");

    private final EstructurasPlugin plugin;

    EstructurasCommand(EstructurasPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(Msg.PERM)) {
            Msg.send(sender, "No tienes permiso para usar este comando.", NamedTextColor.RED);
            return true;
        }
        TimerManager t = plugin.timer();
        String sub = args.length == 0 ? "menu" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "menu" -> {
                if (sender instanceof Player player) {
                    Menus.openMain(player, t);
                } else {
                    Msg.send(sender, "Solo un jugador puede abrir ventanas.", NamedTextColor.RED);
                }
            }
            case "iniciar" -> {
                t.reset();
                t.setRunning(true);
                plugin.saveSettings();
                Msg.send(sender, "Cronómetro iniciado.", NamedTextColor.GREEN);
            }
            case "pausar" -> {
                t.setRunning(false);
                Msg.send(sender, "Cronómetro pausado.", NamedTextColor.YELLOW);
            }
            case "reanudar" -> {
                t.setRunning(true);
                Msg.send(sender, "Cronómetro reanudado.", NamedTextColor.GREEN);
            }
            case "spawneo" -> {
                if (args.length < 2 || !(args[1].equalsIgnoreCase("on") || args[1].equalsIgnoreCase("off"))) {
                    Msg.send(sender, "Uso: /" + label + " spawneo <on|off>", NamedTextColor.GRAY);
                } else {
                    boolean on = args[1].equalsIgnoreCase("on");
                    t.setSpawnEnabled(on);
                    plugin.saveSettings();
                    Msg.send(sender, on ? "Spawneo activado." : "Spawneo desactivado.",
                            on ? NamedTextColor.GREEN : NamedTextColor.RED);
                }
            }
            case "ahora" -> {
                t.reset();
                t.spawnAll();
            }
            case "reiniciar" -> {
                t.reset();
                Msg.send(sender, "Cronómetro reiniciado.", NamedTextColor.YELLOW);
            }
            case "intervalo" -> {
                try {
                    int seconds = Integer.parseInt(args.length > 1 ? args[1] : "");
                    if (seconds < 1 || seconds > 86400) {
                        throw new NumberFormatException();
                    }
                    t.setInterval(seconds);
                    plugin.saveSettings();
                    Msg.send(sender, "Intervalo: " + seconds + " s.", NamedTextColor.AQUA);
                } catch (NumberFormatException ex) {
                    Msg.send(sender, "Uso: /" + label + " intervalo <segundos> (1 a 86400)", NamedTextColor.GRAY);
                }
            }
            case "estado" -> Msg.send(sender, "Cronómetro: " + (t.running() ? "corriendo" : "pausado")
                    + " · Spawneo: " + (t.spawnEnabled() ? "activado" : "desactivado")
                    + " · Faltan " + t.remaining() + " s de " + t.interval() + " s"
                    + " · Modo: " + (t.dimensionOnly() ? "misma dimensión" : "todas")
                    + " · Teletransporte: " + (t.teleport() ? "sí" : "no"), NamedTextColor.GRAY);
            case "recargar" -> {
                plugin.reload();
                Msg.send(sender, "Configuración recargada.", NamedTextColor.GREEN);
            }
            default -> Msg.send(sender, "Uso: /" + label + " [" + String.join("|", SUBS) + "]", NamedTextColor.GRAY);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(Msg.PERM)) {
            return List.of();
        }
        if (args.length == 1) {
            String p = args[0].toLowerCase(Locale.ROOT);
            return SUBS.stream().filter(s -> s.startsWith(p)).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("spawneo")) {
            return List.of("on", "off");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("intervalo")) {
            return List.of("15", "30", "60", "120");
        }
        return List.of();
    }
}
