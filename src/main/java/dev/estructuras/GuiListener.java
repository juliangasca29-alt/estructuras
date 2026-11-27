package dev.estructuras;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

final class GuiListener implements Listener {
    private final EstructurasPlugin plugin;

    GuiListener(EstructurasPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        InventoryHolder holder = e.getView().getTopInventory().getHolder(false);
        if (holder instanceof MainHolder || holder instanceof WeightsHolder) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        InventoryHolder holder = top.getHolder(false);
        boolean main = holder instanceof MainHolder;
        boolean weights = holder instanceof WeightsHolder;
        if (!main && !weights) {
            return;
        }
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!player.hasPermission(Msg.PERM)) {
            player.closeInventory();
            return;
        }
        int raw = e.getRawSlot();
        if (raw < 0 || raw >= top.getSize()) {
            return;
        }
        if (main) {
            mainClick(player, top, raw);
        } else {
            weightsClick(e, player, top, raw);
        }
    }

    private void mainClick(Player player, Inventory inv, int slot) {
        TimerManager t = plugin.timer();
        switch (slot) {
            case Menus.S_TIMER -> t.toggleRunning();
            case Menus.S_SPAWN -> t.toggleSpawn();
            case Menus.S_MODE -> t.toggleDimensionOnly();
            case Menus.S_TP -> t.toggleTeleport();
            case Menus.S_DISPLAY -> t.setDisplay(t.display().next());
            case Menus.S_NOW -> {
                t.reset();
                t.spawnAll();
            }
            case Menus.S_RESET -> t.reset();
            case Menus.S_I15 -> t.setInterval(15);
            case Menus.S_I30 -> t.setInterval(30);
            case Menus.S_I60 -> t.setInterval(60);
            case Menus.S_I120 -> t.setInterval(120);
            case Menus.S_STRUCTS -> {
                Bukkit.getScheduler().runTask(plugin, () -> Menus.openWeights(player, t));
                return;
            }
            case Menus.S_CLOSE -> {
                Bukkit.getScheduler().runTask(plugin, () -> player.closeInventory());
                return;
            }
            default -> {
                return;
            }
        }
        plugin.saveSettings();
        Menus.fillMain(inv, t);
    }

    private void weightsClick(InventoryClickEvent e, Player player, Inventory inv, int slot) {
        TimerManager t = plugin.timer();
        StructureType[] types = StructureType.values();
        if (slot < types.length) {
            StructureType type = types[slot];
            int weight = t.weight(type);
            if (e.isShiftClick()) {
                t.setWeight(type, weight > 0 ? 0 : 1);
            } else if (e.isRightClick()) {
                t.setWeight(type, weight - 1);
            } else {
                t.setWeight(type, weight + 1);
            }
        } else {
            switch (slot) {
                case Menus.W_BACK -> {
                    Bukkit.getScheduler().runTask(plugin, () -> Menus.openMain(player, t));
                    return;
                }
                case Menus.W_ALL -> t.setAllWeights(1);
                case Menus.W_NONE -> {
                    t.setAllWeights(0);
                    Msg.send(player, "Todas desactivadas: no se generará nada hasta que actives alguna.",
                            NamedTextColor.YELLOW);
                }
                case Menus.W_CLOSE -> {
                    Bukkit.getScheduler().runTask(plugin, () -> player.closeInventory());
                    return;
                }
                default -> {
                    return;
                }
            }
        }
        plugin.saveSettings();
        Menus.fillWeights(inv, t);
    }
}
