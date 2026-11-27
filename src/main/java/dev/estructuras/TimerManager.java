package dev.estructuras;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

/** Lógica del temporizador, de la generación de estructuras y del panel en pantalla. */
final class TimerManager {

    enum Display {
        SIDEBAR("Esquina derecha (panel lateral)"),
        BOSSBAR("Barra superior"),
        ACTIONBAR("Barra de acción (abajo)"),
        NINGUNO("Oculto");

        final String label;

        Display(String label) {
            this.label = label;
        }

        Display next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    private static final String GRAY = "\u00a77";
    private static final String GREEN = "\u00a7a";
    private static final String RED = "\u00a7c";
    private static final String YELLOW = "\u00a7e";
    private static final String AQUA = "\u00a7b";
    private static final String BOLD = "\u00a7l";

    private final EstructurasPlugin plugin;
    private final Map<StructureType, Integer> weights = new EnumMap<>(StructureType.class);
    private final Map<UUID, Scoreboard> boards = new HashMap<>();
    private final BossBar bar = BossBar.bossBar(Component.text("Estructuras"), 1f,
            BossBar.Color.YELLOW, BossBar.Overlay.PROGRESS);
    private final Random random = new Random();

    private int interval = 30;
    private int remaining = 30;
    private boolean running = false;
    private boolean spawnEnabled = true;
    private boolean dimensionOnly = false;
    private boolean teleport = true;
    private Display display = Display.SIDEBAR;

    TimerManager(EstructurasPlugin plugin) {
        this.plugin = plugin;
    }

    // ------------------------------------------------------------ ajustes

    void load(FileConfiguration cfg) {
        clearDisplays();
        interval = Math.max(1, cfg.getInt("intervalo-segundos", 30));
        remaining = interval;
        spawnEnabled = cfg.getBoolean("spawneo-activo", true);
        dimensionOnly = cfg.getBoolean("modo-dimension", false);
        teleport = cfg.getBoolean("teletransportar", true);
        try {
            display = Display.valueOf(cfg.getString("temporizador", "SIDEBAR").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            display = Display.SIDEBAR;
        }
        for (StructureType type : StructureType.values()) {
            weights.put(type, Math.max(0, cfg.getInt("pesos." + type.id, 1)));
        }
        updateDisplay();
    }

    void save(FileConfiguration cfg) {
        cfg.set("intervalo-segundos", interval);
        cfg.set("spawneo-activo", spawnEnabled);
        cfg.set("modo-dimension", dimensionOnly);
        cfg.set("teletransportar", teleport);
        cfg.set("temporizador", display.name());
        for (StructureType type : StructureType.values()) {
            cfg.set("pesos." + type.id, weights.getOrDefault(type, 1));
        }
    }

    int interval() { return interval; }
    int remaining() { return remaining; }
    boolean running() { return running; }
    boolean spawnEnabled() { return spawnEnabled; }
    boolean dimensionOnly() { return dimensionOnly; }
    boolean teleport() { return teleport; }
    Display display() { return display; }

    int weight(StructureType type) {
        return weights.getOrDefault(type, 1);
    }

    int totalWeight() {
        int total = 0;
        for (StructureType type : StructureType.values()) {
            total += weight(type);
        }
        return total;
    }

    void setWeight(StructureType type, int weight) {
        weights.put(type, Math.max(0, Math.min(20, weight)));
    }

    void setAllWeights(int weight) {
        for (StructureType type : StructureType.values()) {
            weights.put(type, weight);
        }
    }

    // ------------------------------------------------------------ control

    void toggleRunning() {
        if (running) {
            running = false;
        } else {
            if (remaining <= 0) {
                remaining = interval;
            }
            running = true;
        }
        updateDisplay();
    }

    void setRunning(boolean value) {
        if (value && remaining <= 0) {
            remaining = interval;
        }
        running = value;
        updateDisplay();
    }

    void toggleSpawn() {
        spawnEnabled = !spawnEnabled;
        updateDisplay();
    }

    void setSpawnEnabled(boolean value) {
        spawnEnabled = value;
        updateDisplay();
    }

    void toggleDimensionOnly() {
        dimensionOnly = !dimensionOnly;
        updateDisplay();
    }

    void toggleTeleport() {
        teleport = !teleport;
    }

    void setInterval(int seconds) {
        interval = Math.max(1, seconds);
        remaining = interval;
        updateDisplay();
    }

    void reset() {
        remaining = interval;
        updateDisplay();
    }

    void setDisplay(Display value) {
        clearDisplays();
        display = value;
        updateDisplay();
    }

    // ------------------------------------------------------------ bucle

    /** Se llama una vez por segundo. */
    void tick() {
        if (running) {
            remaining--;
            if (remaining <= 0) {
                remaining = interval;
                if (spawnEnabled) {
                    spawnAll();
                }
            }
        }
        updateDisplay();
    }

    void spawnAll() {
        for (Player player : new ArrayList<>(Bukkit.getOnlinePlayers())) {
            spawnFor(player);
        }
    }

    /** Genera una estructura aleatoria en la posición del jugador. */
    void spawnFor(Player player) {
        World world = player.getWorld();
        StructureType type = pick(world.getEnvironment());
        if (type == null) {
            Msg.send(player, "No hay estructuras disponibles con la configuración actual.", NamedTextColor.RED);
            return;
        }
        Location loc = player.getLocation();
        final int cx = (loc.getBlockX() >> 4) * 16 + 8;
        final int cz = (loc.getBlockZ() >> 4) * 16 + 8;

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "execute at " + player.getName() + " run place structure minecraft:" + type.id + " ~ ~ ~");

        Bukkit.broadcast(Component.text("[Estructuras] ", NamedTextColor.GOLD)
                .append(Component.text(player.getName(), NamedTextColor.WHITE))
                .append(Component.text(" recibió: ", NamedTextColor.GRAY))
                .append(Component.text(type.displayName, NamedTextColor.AQUA))
                .append(Component.text(" · X " + cx + " Z " + cz, NamedTextColor.GRAY)));

        if (teleport && type.surface && world.getEnvironment() == World.Environment.NORMAL) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline()) {
                    return;
                }
                int y = world.getHighestBlockYAt(cx, cz, HeightMap.MOTION_BLOCKING) + 1;
                Location now = player.getLocation();
                player.teleport(new Location(world, cx + 0.5, y, cz + 0.5, now.getYaw(), now.getPitch()));
            }, 2L);
        }
    }

    private StructureType pick(World.Environment environment) {
        World.Environment env = environment == World.Environment.CUSTOM ? World.Environment.NORMAL : environment;
        int total = 0;
        for (StructureType type : StructureType.values()) {
            if (eligible(type, env)) {
                total += weight(type);
            }
        }
        if (total <= 0) {
            return null;
        }
        int roll = random.nextInt(total);
        for (StructureType type : StructureType.values()) {
            if (!eligible(type, env)) {
                continue;
            }
            roll -= weight(type);
            if (roll < 0) {
                return type;
            }
        }
        return null;
    }

    private boolean eligible(StructureType type, World.Environment env) {
        return weight(type) > 0 && (!dimensionOnly || type.dimension == env);
    }

    // ------------------------------------------------------------ panel en pantalla

    void updateDisplay() {
        switch (display) {
            case SIDEBAR -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    updateSidebar(player);
                }
            }
            case BOSSBAR -> {
                bar.name(Component.text(barText()));
                bar.progress(Math.max(0f, Math.min(1f, (float) remaining / (float) interval)));
                bar.color(running ? BossBar.Color.YELLOW : BossBar.Color.WHITE);
                Bukkit.getServer().showBossBar(bar);
            }
            case ACTIONBAR -> Bukkit.getServer().sendActionBar(Component.text(barText()));
            case NINGUNO -> { }
        }
    }

    private String barText() {
        if (!running) {
            return "\u23f8 Temporizador pausado (" + remaining + " s)";
        }
        return "\u23f1 Próxima estructura en " + remaining + " s" + (spawnEnabled ? "" : " (spawneo desactivado)");
    }

    private void updateSidebar(Player player) {
        Scoreboard sb = boards.get(player.getUniqueId());
        if (sb == null) {
            sb = newBoard();
            boards.put(player.getUniqueId(), sb);
            player.setScoreboard(sb);
        }
        for (String entry : new ArrayList<>(sb.getEntries())) {
            sb.resetScores(entry);
        }
        Objective objective = sb.getObjective("est");
        if (objective == null) {
            return;
        }
        objective.getScore(GRAY + "Próxima estructura:").setScore(5);
        objective.getScore(YELLOW + BOLD + remaining + " s").setScore(4);
        objective.getScore(GRAY + "Cronómetro: " + (running ? GREEN + "Corriendo" : YELLOW + "Pausado")).setScore(3);
        objective.getScore(GRAY + "Spawneo: " + (spawnEnabled ? GREEN + "Activado" : RED + "Desactivado")).setScore(2);
        objective.getScore(GRAY + "Modo: " + AQUA + (dimensionOnly ? "Misma dimensión" : "Todas")).setScore(1);
    }

    private Scoreboard newBoard() {
        Scoreboard sb = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = sb.registerNewObjective("est", Criteria.DUMMY,
                Component.text("\u23f1 Estructuras", NamedTextColor.GOLD, TextDecoration.BOLD));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        return sb;
    }

    /** Aplica el panel a un jugador que acaba de entrar. */
    void applyDisplay(Player player) {
        switch (display) {
            case SIDEBAR -> updateSidebar(player);
            case BOSSBAR -> player.showBossBar(bar);
            default -> { }
        }
    }

    void forget(Player player) {
        boards.remove(player.getUniqueId());
        player.hideBossBar(bar);
    }

    /** Quita de la pantalla todos los paneles del plugin. */
    void clearDisplays() {
        Bukkit.getServer().hideBossBar(bar);
        if (Bukkit.getScoreboardManager() == null) {
            boards.clear();
            return;
        }
        Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (boards.containsKey(player.getUniqueId())) {
                player.setScoreboard(main);
            }
        }
        boards.clear();
    }
}
