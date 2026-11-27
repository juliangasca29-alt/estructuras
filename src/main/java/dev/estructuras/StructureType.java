package dev.estructuras;

import org.bukkit.Material;
import org.bukkit.World;

/** Estructuras que se pueden generar. */
enum StructureType {
    VILLAGE_PLAINS("village_plains", "Aldea de llanura", World.Environment.NORMAL, true, Material.GRASS_BLOCK),
    VILLAGE_DESERT("village_desert", "Aldea del desierto", World.Environment.NORMAL, true, Material.SAND),
    VILLAGE_SAVANNA("village_savanna", "Aldea de sabana", World.Environment.NORMAL, true, Material.ACACIA_LOG),
    VILLAGE_SNOWY("village_snowy", "Aldea nevada", World.Environment.NORMAL, true, Material.SNOW_BLOCK),
    VILLAGE_TAIGA("village_taiga", "Aldea de taiga", World.Environment.NORMAL, true, Material.SPRUCE_LOG),
    PILLAGER_OUTPOST("pillager_outpost", "Puesto de saqueadores", World.Environment.NORMAL, true, Material.CROSSBOW),
    DESERT_PYRAMID("desert_pyramid", "Pirámide del desierto", World.Environment.NORMAL, true, Material.SANDSTONE),
    JUNGLE_PYRAMID("jungle_pyramid", "Templo de la jungla", World.Environment.NORMAL, true, Material.MOSSY_COBBLESTONE),
    IGLOO("igloo", "Iglú", World.Environment.NORMAL, true, Material.ICE),
    SWAMP_HUT("swamp_hut", "Cabaña de bruja", World.Environment.NORMAL, true, Material.LILY_PAD),
    SHIPWRECK("shipwreck", "Naufragio", World.Environment.NORMAL, true, Material.OAK_BOAT),
    SHIPWRECK_BEACHED("shipwreck_beached", "Naufragio varado", World.Environment.NORMAL, true, Material.OAK_PLANKS),
    RUINED_PORTAL("ruined_portal", "Portal en ruinas", World.Environment.NORMAL, true, Material.OBSIDIAN),
    RUINED_PORTAL_DESERT("ruined_portal_desert", "Portal en ruinas (desierto)", World.Environment.NORMAL, true, Material.OBSIDIAN),
    RUINED_PORTAL_JUNGLE("ruined_portal_jungle", "Portal en ruinas (jungla)", World.Environment.NORMAL, true, Material.OBSIDIAN),
    RUINED_PORTAL_SWAMP("ruined_portal_swamp", "Portal en ruinas (pantano)", World.Environment.NORMAL, true, Material.OBSIDIAN),
    RUINED_PORTAL_MOUNTAIN("ruined_portal_mountain", "Portal en ruinas (montaña)", World.Environment.NORMAL, true, Material.OBSIDIAN),
    RUINED_PORTAL_OCEAN("ruined_portal_ocean", "Portal en ruinas (océano)", World.Environment.NORMAL, true, Material.OBSIDIAN),
    MANSION("mansion", "Mansión del bosque", World.Environment.NORMAL, true, Material.DARK_OAK_LOG),
    ANCIENT_CITY("ancient_city", "Ciudad ancestral (subterránea)", World.Environment.NORMAL, false, Material.SCULK),
    TRIAL_CHAMBERS("trial_chambers", "Cámaras de prueba (subterránea)", World.Environment.NORMAL, false, Material.COPPER_BLOCK),
    MINESHAFT("mineshaft", "Mina abandonada (subterránea)", World.Environment.NORMAL, false, Material.RAIL),
    MINESHAFT_MESA("mineshaft_mesa", "Mina abandonada de mesa (subterránea)", World.Environment.NORMAL, false, Material.POWERED_RAIL),
    STRONGHOLD("stronghold", "Fortaleza (subterránea)", World.Environment.NORMAL, false, Material.END_PORTAL_FRAME),
    MONUMENT("monument", "Monumento oceánico", World.Environment.NORMAL, true, Material.PRISMARINE),
    BURIED_TREASURE("buried_treasure", "Tesoro enterrado (subterráneo)", World.Environment.NORMAL, false, Material.CHEST),
    TRAIL_RUINS("trail_ruins", "Ruinas del sendero", World.Environment.NORMAL, true, Material.GRAVEL),
    OCEAN_RUIN_COLD("ocean_ruin_cold", "Ruinas oceánicas frías", World.Environment.NORMAL, true, Material.COD),
    OCEAN_RUIN_WARM("ocean_ruin_warm", "Ruinas oceánicas cálidas", World.Environment.NORMAL, true, Material.TROPICAL_FISH),
    FORTRESS("fortress", "Fortaleza del Nether", World.Environment.NETHER, false, Material.NETHER_BRICKS),
    BASTION_REMNANT("bastion_remnant", "Restos de bastión", World.Environment.NETHER, false, Material.BLACKSTONE),
    RUINED_PORTAL_NETHER("ruined_portal_nether", "Portal en ruinas (Nether)", World.Environment.NETHER, false, Material.CRYING_OBSIDIAN),
    NETHER_FOSSIL("nether_fossil", "Fósil del Nether", World.Environment.NETHER, false, Material.BONE_BLOCK),
    END_CITY("end_city", "Ciudad del End", World.Environment.THE_END, false, Material.PURPUR_BLOCK);

    final String id;
    final String displayName;
    final World.Environment dimension;
    /** true = se puede teletransportar al jugador sobre ella (solo Overworld). */
    final boolean surface;
    final Material icon;

    StructureType(String id, String displayName, World.Environment dimension, boolean surface, Material icon) {
        this.id = id;
        this.displayName = displayName;
        this.dimension = dimension;
        this.surface = surface;
        this.icon = icon;
    }
}
