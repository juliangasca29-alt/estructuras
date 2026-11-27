package dev.estructuras;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

final class JoinListener implements Listener {
    private final EstructurasPlugin plugin;

    JoinListener(EstructurasPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> plugin.timer().applyDisplay(player));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.timer().forget(e.getPlayer());
    }
}
