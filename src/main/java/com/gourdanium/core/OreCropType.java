package com.gourdanium.core;

import com.gourdanium.registry.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import java.util.List;
import java.util.function.Supplier;

public enum OreCropType {
    COAL("coal", "Coal", 0x2D2D2D, 2, List.of(), () -> Blocks.COAL_ORE),
    COPPER("copper", "Copper", 0xD87F33, 3, List.of(), () -> Blocks.COPPER_ORE),
    IRON("iron", "Iron", 0xD8AF93, 4, List.of(), () -> Blocks.IRON_ORE),
    GOLD("gold", "Gold", 0xFCEE4B, 6, List.of(), () -> Blocks.GOLD_ORE),
    REDSTONE("redstone", "Redstone", 0xFF0000, 5, List.of(), () -> Blocks.REDSTONE_ORE),
    LAPIS("lapis", "Lapis", 0x1E438C, 5, List.of(), () -> Blocks.LAPIS_ORE),
    DIAMOND("diamond", "Diamond", 0x4AEDD9, 10, List.of(), () -> Blocks.DIAMOND_ORE),
    EMERALD("emerald", "Emerald", 0x17DD62, 10, List.of(), () -> Blocks.EMERALD_ORE),
    QUARTZ("quartz", "Quartz", 0xEAE5DE, 4, List.of(), () -> Blocks.NETHER_QUARTZ_ORE),
    NETHERITE("netherite", "Netherite", 0x4D494D, 15, List.of(), () -> Blocks.ANCIENT_DEBRIS),

    EARTH("earth", "Earth", 0x5C4033, 3, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.EARTH).get()),
    WATER("water", "Water", 0x2B65EC, 3, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.WATER).get()),
    FIRE("fire", "Fire", 0xE25822, 4, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.FIRE).get()),
    AIR("air", "Air", 0xE0F7FA, 3, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.AIR).get()),
    LIGHT("light", "Light", 0xFFF59D, 5, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.LIGHT).get()),
    DARK("dark", "Dark", 0x231F30, 5, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.DARK).get()),
    LIFE("life", "Life", 0x4CAF50, 6, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.LIFE).get()),
    DEATH("death", "Death", 0x4A148C, 6, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.DEATH).get()),
    CHAOS("chaos", "Chaos", 0xD500F9, 25, List.of(), () -> ModBlocks.ELEMENTAL_ORES.get(ElementType.CHAOS).get()),

    // Mekanism & Shared Tech Metals
    OSMIUM("osmium", "Osmium", 0x7A9BB8, 5, List.of("mekanism"), () -> firstModdedBlock("alltheores:iridium_ore", "alltheores:deepslate_iridium_ore", "alltheores:sapphire_ore", "alltheores:deepslate_sapphire_ore", "alltheores:ruby_ore", "alltheores:deepslate_ruby_ore", "alltheores:cinnabar_ore", "alltheores:deepslate_cinnabar_ore", "alltheores:sulfur_ore", "alltheores:deepslate_sulfur_ore", "alltheores:aluminum_ore", "alltheores:deepslate_aluminum_ore", "alltheores:silver_ore", "alltheores:deepslate_silver_ore", "alltheores:zinc_ore", "alltheores:deepslate_zinc_ore", "alltheores:platinum_ore", "alltheores:deepslate_platinum_ore", "alltheores:nickel_ore", "alltheores:deepslate_nickel_ore", "alltheores:fluorite_ore", "alltheores:deepslate_fluorite_ore", "alltheores:uranium_ore", "alltheores:deepslate_uranium_ore", "alltheores:lead_ore", "alltheores:deepslate_lead_ore", "alltheores:tin_ore", "alltheores:deepslate_tin_ore", "alltheores:osmium_ore", "alltheores:deepslate_osmium_ore", "mekanism:osmium_ore", "mekanism:deepslate_osmium_ore")),
    TIN("tin", "Tin", 0xC7D3D4, 3, List.of("mekanism", "thermal", "modern_industrialization"), () -> firstModdedBlock("mekanism:tin_ore", "mekanism:deepslate_tin_ore", "thermal:tin_ore", "thermal:deepslate_tin_ore", "modern_industrialization:tin_ore", "modern_industrialization:deepslate_tin_ore")),
    LEAD("lead", "Lead", 0x555E70, 4, List.of("mekanism", "thermal", "immersiveengineering", "modern_industrialization"), () -> firstModdedBlock("mekanism:lead_ore", "mekanism:deepslate_lead_ore", "thermal:lead_ore", "thermal:deepslate_lead_ore", "immersiveengineering:ore_lead", "immersiveengineering:deepslate_ore_lead", "modern_industrialization:lead_ore", "modern_industrialization:deepslate_lead_ore")),
    URANIUM("uranium", "Uranium", 0x68A84C, 8, List.of("mekanism", "oritech", "immersiveengineering", "modern_industrialization"), () -> firstModdedBlock("mekanism:uranium_ore", "mekanism:deepslate_uranium_ore", "oritech:deepslate_uranium_ore", "immersiveengineering:ore_uranium", "immersiveengineering:deepslate_ore_uranium", "modern_industrialization:uranium_ore", "modern_industrialization:deepslate_uranium_ore")),
    FLUORITE("fluorite", "Fluorite", 0xD4B8E8, 5, List.of("mekanism"), () -> firstModdedBlock("mekanism:fluorite_ore", "mekanism:deepslate_fluorite_ore")),

    // Oritech & Shared Tech Metals
    NICKEL("nickel", "Nickel", 0xC9B98B, 5, List.of("oritech", "thermal", "immersiveengineering", "modern_industrialization"), () -> firstModdedBlock("oritech:nickel_ore", "oritech:deepslate_nickel_ore", "thermal:nickel_ore", "thermal:deepslate_nickel_ore", "immersiveengineering:ore_nickel", "immersiveengineering:deepslate_ore_nickel", "modern_industrialization:nickel_ore", "modern_industrialization:deepslate_nickel_ore")),
    PLATINUM("platinum", "Platinum", 0x8FE3F5, 10, List.of("oritech", "modern_industrialization"), () -> firstModdedBlock("oritech:deepslate_platinum_ore", "oritech:endstone_platinum_ore", "modern_industrialization:platinum_ore", "modern_industrialization:deepslate_platinum_ore")),

    // Create
    ZINC("zinc", "Zinc", 0xB8D4C8, 4, List.of("create"), () -> firstModdedBlock("create:zinc_ore", "create:deepslate_zinc_ore")),

    // Thermal, Immersive Engineering & Occultism
    SILVER("silver", "Silver", 0xD9E4EC, 5, List.of("thermal", "immersiveengineering", "modern_industrialization", "occultism"), () -> firstModdedBlock("thermal:silver_ore", "thermal:deepslate_silver_ore", "immersiveengineering:ore_silver", "immersiveengineering:deepslate_ore_silver", "modern_industrialization:silver_ore", "modern_industrialization:deepslate_silver_ore", "occultism:silver_ore", "occultism:silver_ore_deepslate")),
    ALUMINUM("aluminum", "Aluminum", 0xDCE3E8, 4, List.of("immersiveengineering"), () -> firstModdedBlock("immersiveengineering:ore_aluminum", "immersiveengineering:deepslate_ore_aluminum")),
    SULFUR("sulfur", "Sulfur", 0xE6D645, 4, List.of("thermal"), () -> firstModdedBlock("thermal:sulfur_ore", "thermal:deepslate_sulfur_ore")),
    NITER("niter", "Niter", 0xEDE6DF, 4, List.of("thermal"), () -> firstModdedBlock("thermal:niter_ore", "thermal:deepslate_niter_ore")),
    CINNABAR("cinnabar", "Cinnabar", 0xC93434, 5, List.of("thermal"), () -> firstModdedBlock("thermal:cinnabar_ore", "thermal:deepslate_cinnabar_ore")),
    APATITE("apatite", "Apatite", 0x45A5D9, 3, List.of("thermal"), () -> firstModdedBlock("thermal:apatite_ore", "thermal:deepslate_apatite_ore")),
    PERIDOT("peridot", "Peridot", 0x7CE645, 8, List.of("alltheores"), () -> firstModdedBlock("alltheores:peridot_ore", "alltheores:deepslate_peridot_ore")),
    SALT("salt", "Salt", 0xF2EFE9, 3, List.of("alltheores"), () -> firstModdedBlock("alltheores:salt_ore", "alltheores:deepslate_salt_ore")),
    RUBY("ruby", "Ruby", 0xD9264B, 8, List.of("thermal"), () -> firstModdedBlock("thermal:ruby_ore", "thermal:deepslate_ruby_ore")),
    SAPPHIRE("sapphire", "Sapphire", 0x2B5CE6, 8, List.of("thermal"), () -> firstModdedBlock("thermal:sapphire_ore", "thermal:deepslate_sapphire_ore")),

    // Applied Energistics 2
    CERTUS_QUARTZ("certus_quartz", "Certus Quartz", 0x9AD9F5, 5, List.of("ae2"), () -> firstModdedBlock("ae2:quartz_ore", "ae2:deepslate_quartz_ore")),

    // Modern Industrialization
    BAUXITE("bauxite", "Bauxite", 0xC86D51, 4, List.of("modern_industrialization"), () -> firstModdedBlock("modern_industrialization:bauxite_ore", "modern_industrialization:deepslate_bauxite_ore")),
    ANTIMONY("antimony", "Antimony", 0x9CA6B8, 5, List.of("modern_industrialization"), () -> firstModdedBlock("modern_industrialization:antimony_ore", "modern_industrialization:deepslate_antimony_ore")),
    MONAZITE("monazite", "Monazite", 0xD98A3C, 6, List.of("modern_industrialization"), () -> firstModdedBlock("modern_industrialization:monazite_ore", "modern_industrialization:deepslate_monazite_ore")),
    TUNGSTEN("tungsten", "Tungsten", 0x484F59, 8, List.of("modern_industrialization"), () -> firstModdedBlock("modern_industrialization:tungsten_ore", "modern_industrialization:deepslate_tungsten_ore")),
    TITANIUM("titanium", "Titanium", 0xC7D1DB, 10, List.of("modern_industrialization", "stellaris"), () -> firstModdedBlock("modern_industrialization:titanium_ore", "modern_industrialization:deepslate_titanium_ore", "stellaris:titanium_ore", "stellaris:deepslate_titanium_ore", "stellaris:moon_titanium_ore")),
    IRIDIUM("iridium", "Iridium", 0xE2EAF2, 12, List.of("modern_industrialization"), () -> firstModdedBlock("modern_industrialization:iridium_ore", "modern_industrialization:deepslate_iridium_ore")),

    // Powah, Occultism & Draconic Evolution
    URANINITE("uraninite", "Uraninite", 0x52D945, 7, List.of("powah"), () -> firstModdedBlock("powah:uraninite_ore", "powah:deepslate_uraninite_ore", "powah:uraninite_ore_dense")),
    IESNIUM("iesnium", "Iesnium", 0x4CE6D9, 12, List.of("occultism"), () -> firstModdedBlock("occultism:iesnium_ore")),
    DESH("desh", "Desh", 0xD98A3C, 10, List.of("ad_astra", "stellaris"), () -> firstModdedBlock("ad_astra:moon_desh_ore", "ad_astra:deepslate_desh_ore", "stellaris:moon_desh_ore")),
    OSTRUM("ostrum", "Ostrum", 0x9E5B6B, 12, List.of("ad_astra"), () -> firstModdedBlock("ad_astra:mars_ostrum_ore", "ad_astra:deepslate_ostrum_ore")),
    CALORITE("calorite", "Calorite", 0xD93848, 15, List.of("ad_astra"), () -> firstModdedBlock("ad_astra:venus_calorite_ore", "ad_astra:deepslate_calorite_ore")),
    ETRIUM("etrium", "Etrium", 0x45D9C8, 14, List.of("ad_astra"), () -> firstModdedBlock("ad_astra:glacio_etrium_ore", "ad_astra:deepslate_etrium_ore", "ad_astra:etrium_ore")),
    NOVITE("novite", "Novite", 0x9B59B6, 12, List.of("stellaris"), () -> firstModdedBlock("stellaris:novite_ore")),
    DRACONIUM("draconium", "Draconium", 0x8A3FFC, 15, List.of("draconicevolution"), () -> firstModdedBlock("draconicevolution:overworld_draconium_ore", "draconicevolution:deepslate_draconium_ore", "draconicevolution:nether_draconium_ore", "draconicevolution:end_draconium_ore")),

    // Allthemodium
    ENDERIUM("enderium", "Enderium", 0x1B998B, 25, List.of("immersiveores"), () -> firstModdedBlock("immersiveores:enderium_ore")),
    VULPUS("vulpus", "Vulpus", 0xFF6B35, 25, List.of("immersiveores"), () -> firstModdedBlock("immersiveores:vulpus_ore")),
    IMMERSIVE_VIBRANIUM("immersive_vibranium", "Vibranium", 0x26C6DA, 25, List.of("immersiveores"), () -> firstModdedBlock("immersiveores:vibranium_ore")),
    ALLTHEMODIUM("allthemodium", "Allthemodium", 0xFFD700, 30, List.of("allthemodium"), () -> firstModdedBlock("allthemodium:allthemodium_ore", "allthemodium:deepslate_allthemodium_ore")),
    VIBRANIUM("vibranium", "Vibranium", 0x00E676, 40, List.of("allthemodium"), () -> firstModdedBlock("allthemodium:nether_vibranium_ore", "allthemodium:other_vibranium_ore", "allthemodium:vibranium_ore")),
    UNOBTAINIUM("unobtainium", "Unobtainium", 0xB388FF, 50, List.of("allthemodium"), () -> firstModdedBlock("allthemodium:end_unobtainium_ore", "allthemodium:unobtainium_ore"));

    private final String id;
    private final String displayName;
    private final int color;
    private final int xpLevels;
    private final List<String> requiredMods;
    private final Supplier<Block> oreSupplier;

    OreCropType(String id, String displayName, int color, int xpLevels, List<String> requiredMods, Supplier<Block> oreSupplier) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.xpLevels = xpLevels;
        this.requiredMods = requiredMods;
        this.oreSupplier = oreSupplier;
    }

    private static Block firstModdedBlock(String... ids) {
        for (String fullId : ids) {
            Block b = BuiltInRegistries.BLOCK.getOptional(Identifier.parse(fullId)).orElse(Blocks.AIR);
            if (b != Blocks.AIR) return b;
        }
        return Blocks.AIR;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public int getColor() { return color; }
    public int getXpLevels() { return xpLevels; }
    public List<String> getRequiredMods() { return requiredMods; }

    public boolean isEnabled() {
if (requiredMods.isEmpty()) return true;
boolean anyLoaded = requiredMods.stream().anyMatch(m -> ModList.get().isLoaded(m));
if (!anyLoaded) return false;
Block b = getOreBlock();
return b != null && b != Blocks.AIR;
}
public boolean requiresGrowthCatalyst() { return this == CHAOS || this == DRACONIUM || this == ALLTHEMODIUM || this == VIBRANIUM || this == UNOBTAINIUM || this == ENDERIUM || this == VULPUS || this == IMMERSIVE_VIBRANIUM || this == CALORITE; }
    public Block getOreBlock() { return oreSupplier.get(); }
}
