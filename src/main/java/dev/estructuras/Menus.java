package dev.estructuras;

import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** Ventanas de inventario del plugin. */
final class Menus {
    // Ventana principal (36 ranuras)
    static final int S_TIMER = 10;
    static final int S_SPAWN = 11;
    static final int S_MODE = 12;
    static final int S_TP = 13;
    static final int S_DISPLAY = 14;
    static final int S_NOW = 15;
    static final int S_RESET = 16;
    static final int S_I15 = 20;
    static final int S_I30 = 21;
    static final int S_I60 = 22;
    static final int S_I120 = 23;
    static final int S_STRUCTS = 25;
    static final int S_CLOSE = 31;

    // Ventana de estructuras (54 ranuras)
    static final int W_BACK = 45;
    static final int W_ALL = 48;
    static final int W_NONE = 50;
    static final int W_CLOSE = 53;

    private Menus() {}

    static void openMain(Player player, TimerManager t) {
        MainHolder holder = new MainHolder();
        Inventory inv = Bukkit.createInventory(holder, 36, Component.text("Estructuras aleatorias"));
        holder.setInventory(inv);
        fillMain(inv, t);
        player.openInventory(inv);
    }

    static void fillMain(Inventory inv, TimerManager t) {
        ItemStack filler = Ui.filler();
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, filler);
        }
        inv.setItem(S_TIMER, t.running()
                ? Ui.item(Material.CLOCK, 1, "Cronómetro: CORRIENDO", NamedTextColor.GREEN,
                        "Clic para pausar", "Faltan " + t.remaining() + " s")
                : Ui.item(Material.CLOCK, 1, "Cronómetro: PAUSADO", NamedTextColor.YELLOW,
                        "Clic para iniciar o reanudar", "Faltan " + t.remaining() + " s"));
        inv.setItem(S_SPAWN, t.spawnEnabled()
                ? Ui.item(Material.LIME_DYE, 1, "Spawneo: ACTIVADO", NamedTextColor.GREEN,
                        "Clic para desactivar", "(el cronómetro sigue contando)")
                : Ui.item(Material.RED_DYE, 1, "Spawneo: DESACTIVADO", NamedTextColor.RED,
                        "Clic para activar"));
        inv.setItem(S_MODE, Ui.item(Material.COMPASS, 1,
                t.dimensionOnly() ? "Modo: solo mi dimensión" : "Modo: todas las dimensiones",
                NamedTextColor.LIGHT_PURPLE, "Clic para cambiar"));
        inv.setItem(S_TP, Ui.item(Material.ENDER_PEARL, 1,
                t.teleport() ? "Teletransporte: SÍ" : "Teletransporte: NO",
                t.teleport() ? NamedTextColor.GREEN : NamedTextColor.RED,
                "Lleva al jugador sobre la estructura", "(solo estructuras de superficie del Overworld)"));
        inv.setItem(S_DISPLAY, Ui.item(Material.ITEM_FRAME, 1, "Temporizador: " + t.display().label,
                NamedTextColor.AQUA, "Clic para cambiar la ubicación"));
        inv.setItem(S_NOW, Ui.item(Material.NETHER_STAR, 1, "Generar ahora", NamedTextColor.AQUA,
                "Genera una estructura para cada jugador"));
        inv.setItem(S_RESET, Ui.item(Material.REDSTONE, 1, "Reiniciar cronómetro", NamedTextColor.YELLOW,
                "Vuelve a " + t.interval() + " s"));

        inv.setItem(19, Ui.item(Material.PAPER, 1, "Intervalo actual: " + t.interval() + " s",
                NamedTextColor.WHITE, "Elige uno de los valores de la derecha"));
        inv.setItem(S_I15, interval(15, t));
        inv.setItem(S_I30, interval(30, t));
        inv.setItem(S_I60, interval(60, t));
        inv.setItem(S_I120, interval(120, t));

        inv.setItem(S_STRUCTS, Ui.item(Material.BOOKSHELF, 1, "Estructuras y probabilidades",
                NamedTextColor.GOLD, "Activa, desactiva y da peso a cada estructura"));
        inv.setItem(S_CLOSE, Ui.item(Material.BARRIER, 1, "Cerrar", NamedTextColor.GRAY));
    }

    private static ItemStack interval(int seconds, TimerManager t) {
        boolean selected = t.interval() == seconds;
        return Ui.item(Material.CLOCK, seconds >= 64 ? 64 : seconds, seconds + " s",
                selected ? NamedTextColor.GREEN : NamedTextColor.WHITE,
                selected ? "Seleccionado" : "Clic para elegir");
    }

    static void openWeights(Player player, TimerManager t) {
        WeightsHolder holder = new WeightsHolder();
        Inventory inv = Bukkit.createInventory(holder, 54, Component.text("Estructuras y probabilidades"));
        holder.setInventory(inv);
        fillWeights(inv, t);
        player.openInventory(inv);
    }

    static void fillWeights(Inventory inv, TimerManager t) {
        ItemStack filler = Ui.filler();
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, filler);
        }
        int total = Math.max(1, t.totalWeight());
        StructureType[] types = StructureType.values();
        for (int i = 0; i < types.length; i++) {
            StructureType type = types[i];
            int weight = t.weight(type);
            double chance = 100.0 * weight / total;
            String dimension = switch (type.dimension) {
                case NORMAL -> "Overworld";
                case NETHER -> "Nether";
                case THE_END -> "End";
                default -> "Otra";
            };
            inv.setItem(i, Ui.item(type.icon, Math.max(1, weight), type.displayName,
                    weight > 0 ? NamedTextColor.GREEN : NamedTextColor.RED,
                    "Peso: " + weight + (weight == 0 ? " (desactivada)" : ""),
                    "Probabilidad: " + String.format(Locale.US, "%.1f", chance) + " %",
                    "Dimensión: " + dimension,
                    "Clic izq: +1 · Clic der: -1",
                    "Shift + clic: activar/desactivar"));
        }
        inv.setItem(W_BACK, Ui.item(Material.ARROW, 1, "Volver", NamedTextColor.YELLOW));
        inv.setItem(W_ALL, Ui.item(Material.LIME_DYE, 1, "Todas con peso 1", NamedTextColor.GREEN));
        inv.setItem(W_NONE, Ui.item(Material.RED_DYE, 1, "Todas desactivadas", NamedTextColor.RED));
        inv.setItem(W_CLOSE, Ui.item(Material.BARRIER, 1, "Cerrar", NamedTextColor.GRAY));
    }
}
