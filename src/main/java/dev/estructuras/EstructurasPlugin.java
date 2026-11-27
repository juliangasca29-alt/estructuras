package dev.estructuras;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class EstructurasPlugin extends JavaPlugin {
    private TimerManager timer;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        timer = new TimerManager(this);
        timer.load(getConfig());

        PluginCommand command = getCommand("estructuras");
        if (command == null) {
            getLogger().severe("No se encontró el comando 'estructuras' en plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        EstructurasCommand handler = new EstructurasCommand(this);
        command.setExecutor(handler);
        command.setTabCompleter(handler);

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);

        Bukkit.getScheduler().runTaskTimer(this, () -> timer.tick(), 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (timer != null) {
            timer.clearDisplays();
        }
    }

    TimerManager timer() {
        return timer;
    }

    /** Guarda los ajustes actuales en config.yml. */
    void saveSettings() {
        timer.save(getConfig());
        saveConfig();
    }

    void reload() {
        reloadConfig();
        timer.load(getConfig());
    }
}
