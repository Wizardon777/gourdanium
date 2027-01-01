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
    COLORFUL("colorful", "Colorful", 0xFF69B4, 4, List.of(), () -> ModBlocks.COLORFUL_ORE.get()),

    // Mekanism & Shared Tech Metals
    OSMIUM("osmium", "Osmium", 0x7A9BB8, 5, List.of("mekanism"), () -> firstModdedBlock("alltheores:iridium_ore", "alltheores:deepslate_iridium_ore", "alltheores:sapphire_ore", "alltheores:deepslate_sapphire_ore", "alltheores:ruby_ore", "alltheores:deepslate_ruby_ore", "alltheores:cinnabar_ore", "alltheores:deepslate_cinnabar_ore", "alltheores:sulfur_ore", "alltheores:deepslate_sulfur_ore", "alltheores:aluminum_ore", "alltheores:deepslate_aluminum_ore", "alltheores:silver_ore", "alltheores:deepslate_silver_ore", "alltheores:zinc_ore", "alltheores:deepslate_zinc_ore", "alltheores:platinum_ore", "alltheores:deepslate_platinum_ore", "alltheores:nickel_ore", "alltheores:deepslate_nickel_ore", "alltheores:fluorite_ore", "alltheores:deepslate_fluorite_ore", "alltheores:uranium_ore", "alltheores:deepslate_uranium_ore", "alltheores:lead_ore", "alltheores:deepslate_lead_ore", "alltheores:tin_ore", "alltheores:deepslate_tin_ore", "alltheores:osmium_ore", "alltheores:deepslate_osmium_ore", "mekanism:osmium_ore", "mekanism:deepslate_osmium_ore")),
    TIN("tin", "Tin", 0xC7D3D4, 3, List.of("mekanism", "thermal", "modern_industrialization", "forestry", "railcraft", "gtceu"), () -> firstModdedBlock("mekanism:tin_ore", "mekanism:deepslate_tin_ore", "thermal:tin_ore", "thermal:deepslate_tin_ore", "modern_industrialization:tin_ore", "modern_industrialization:deepslate_tin_ore", "forestry:tin_ore", "forestry:deepslate_tin_ore", "railcraft:tin_ore", "railcraft:deepslate_tin_ore", "gtceu:tin_ore", "gtceu:deepslate_tin_ore")),
    LEAD("lead", "Lead", 0x555E70, 4, List.of("mekanism", "thermal", "immersiveengineering", "modern_industrialization", "railcraft", "gtceu"), () -> firstModdedBlock("mekanism:lead_ore", "mekanism:deepslate_lead_ore", "thermal:lead_ore", "thermal:deepslate_lead_ore", "immersiveengineering:ore_lead", "immersiveengineering:deepslate_ore_lead", "modern_industrialization:lead_ore", "modern_industrialization:deepslate_lead_ore", "railcraft:lead_ore", "railcraft:deepslate_lead_ore", "gtceu:lead_ore", "gtceu:deepslate_lead_ore")),
    URANIUM("uranium", "Uranium", 0x68A84C, 8, List.of("mekanism", "oritech", "immersiveengineering", "modern_industrialization"), () -> firstModdedBlock("mekanism:uranium_ore", "mekanism:deepslate_uranium_ore", "oritech:deepslate_uranium_ore", "immersiveengineering:ore_uranium", "immersiveengineering:deepslate_ore_uranium", "modern_industrialization:uranium_ore", "modern_industrialization:deepslate_uranium_ore")),
    FLUORITE("fluorite", "Fluorite", 0xD4B8E8, 5, List.of("mekanism"), () -> firstModdedBlock("mekanism:fluorite_ore", "mekanism:deepslate_fluorite_ore")),

    // Oritech & Shared Tech Metals
    NICKEL("nickel", "Nickel", 0xC9B98B, 5, List.of("oritech", "thermal", "immersiveengineering", "modern_industrialization", "railcraft", "gtceu"), () -> firstModdedBlock("oritech:nickel_ore", "oritech:deepslate_nickel_ore", "thermal:nickel_ore", "thermal:deepslate_nickel_ore", "immersiveengineering:ore_nickel", "immersiveengineering:deepslate_ore_nickel", "modern_industrialization:nickel_ore", "modern_industrialization:deepslate_nickel_ore", "railcraft:nickel_ore", "railcraft:deepslate_nickel_ore", "gtceu:nickel_ore", "gtceu:deepslate_nickel_ore")),
    PLATINUM("platinum", "Platinum", 0x8FE3F5, 10, List.of("oritech", "modern_industrialization"), () -> firstModdedBlock("oritech:deepslate_platinum_ore", "oritech:endstone_platinum_ore", "modern_industrialization:platinum_ore", "modern_industrialization:deepslate_platinum_ore")),

    // Create
    ZINC("zinc", "Zinc", 0xB8D4C8, 4, List.of("create", "railcraft", "gtceu"), () -> firstModdedBlock("create:zinc_ore", "create:deepslate_zinc_ore", "railcraft:zinc_ore", "railcraft:deepslate_zinc_ore", "gtceu:sphalerite_ore", "gtceu:deepslate_sphalerite_ore")),

    // Thermal, Immersive Engineering & Occultism
    SILVER("silver", "Silver", 0xD9E4EC, 5, List.of("thermal", "immersiveengineering", "modern_industrialization", "occultism", "railcraft", "gtceu", "ltxi"), () -> firstModdedBlock("thermal:silver_ore", "thermal:deepslate_silver_ore", "immersiveengineering:ore_silver", "immersiveengineering:deepslate_ore_silver", "modern_industrialization:silver_ore", "modern_industrialization:deepslate_silver_ore", "occultism:silver_ore", "occultism:silver_ore_deepslate", "railcraft:silver_ore", "railcraft:deepslate_silver_ore", "gtceu:silver_ore", "gtceu:deepslate_silver_ore", "ltxi:silver_ore", "ltxi:deepslate_silver_ore")),
    ALUMINUM("aluminum", "Aluminum", 0xDCE3E8, 4, List.of("immersiveengineering"), () -> firstModdedBlock("immersiveengineering:ore_aluminum", "immersiveengineering:deepslate_ore_aluminum")),
    SULFUR("sulfur", "Sulfur", 0xE6D645, 4, List.of("thermal", "railcraft", "gtceu"), () -> firstModdedBlock("thermal:sulfur_ore", "thermal:deepslate_sulfur_ore", "railcraft:sulfur_ore", "railcraft:deepslate_sulfur_ore", "gtceu:sulfur_ore", "gtceu:deepslate_sulfur_ore")),
    NITER("niter", "Niter", 0xEDE6DF, 4, List.of("thermal"), () -> firstModdedBlock("thermal:niter_ore", "thermal:deepslate_niter_ore")),
    CINNABAR("cinnabar", "Cinnabar", 0xC93434, 5, List.of("thermal"), () -> firstModdedBlock("thermal:cinnabar_ore", "thermal:deepslate_cinnabar_ore")),
    APATITE("apatite", "Apatite", 0x45A5D9, 3, List.of("thermal", "forestry", "gtceu"), () -> firstModdedBlock("thermal:apatite_ore", "thermal:deepslate_apatite_ore", "forestry:apatite_ore", "forestry:deepslate_apatite_ore", "gtceu:apatite_ore", "gtceu:deepslate_apatite_ore")),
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
    TITANIUM("titanium", "Titanium", 0xC7D1DB, 10, List.of("modern_industrialization", "stellaris", "ltxi"), () -> firstModdedBlock("modern_industrialization:titanium_ore", "modern_industrialization:deepslate_titanium_ore", "stellaris:titanium_ore", "stellaris:deepslate_titanium_ore", "stellaris:moon_titanium_ore", "ltxi:titanium_ore", "ltxi:deepslate_titanium_ore")),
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
    UNOBTAINIUM("unobtainium", "Unobtainium", 0xB388FF, 50, List.of("allthemodium"), () -> firstModdedBlock("allthemodium:end_unobtainium_ore", "allthemodium:unobtainium_ore")),
    // Extended Mod Compatibility (v1.0.3)
    CRIMSON_IRON("crimson_iron", "Crimson Iron", 0xD9455F, 6, List.of("silentgear"), () -> firstModdedBlock("silentgear:crimson_iron_ore", "silentgear:deepslate_crimson_iron_ore")),
    AZURE_SILVER("azure_silver", "Azure Silver", 0x7BA4F5, 8, List.of("silentgear"), () -> firstModdedBlock("silentgear:azure_silver_ore", "silentgear:deepslate_azure_silver_ore")),
    BORT("bort", "Bort", 0x3D4252, 7, List.of("silentgear"), () -> firstModdedBlock("silentgear:bort_ore", "silentgear:deepslate_bort_ore")),
    YELLORITE("yellorite", "Yellorite", 0xD9E038, 7, List.of("bigreactors"), () -> firstModdedBlock("bigreactors:yellorite_ore", "bigreactors:deepslate_yellorite_ore")),
    ANGLESITE("anglesite", "Anglesite", 0xF29F38, 12, List.of("bigreactors"), () -> firstModdedBlock("bigreactors:anglesite_ore")),
    BENITOITE("benitoite", "Benitoite", 0x3888F2, 12, List.of("bigreactors"), () -> firstModdedBlock("bigreactors:benitoite_ore")),
    CLOGGRUM("cloggrum", "Cloggrum", 0x8F7C6B, 5, List.of("undergarden"), () -> firstModdedBlock("undergarden:depthrock_cloggrum_ore", "undergarden:shiverstone_cloggrum_ore")),
    FROSTSTEEL("froststeel", "Froststeel", 0x6EC4E8, 7, List.of("undergarden"), () -> firstModdedBlock("undergarden:shiverstone_froststeel_ore")),
    UTHERIUM("utherium", "Utherium", 0xC93848, 10, List.of("undergarden"), () -> firstModdedBlock("undergarden:depthrock_utherium_ore", "undergarden:shiverstone_utherium_ore", "undergarden:tremblecrust_utherium_ore")),
    REGALIUM("regalium", "Regalium", 0xE8B838, 9, List.of("undergarden"), () -> firstModdedBlock("undergarden:depthrock_regalium_ore", "undergarden:shiverstone_regalium_ore")),
    FALSITE("falsite", "Falsite", 0x6A5ACD, 6, List.of("blue_skies"), () -> firstModdedBlock("blue_skies:everbright_falsite_ore")),
    VENTIUM("ventium", "Ventium", 0xD94E38, 6, List.of("blue_skies"), () -> firstModdedBlock("blue_skies:everbright_ventium_ore")),
    HORIZONITE("horizonite", "Horizonite", 0xF27D38, 8, List.of("blue_skies"), () -> firstModdedBlock("blue_skies:everdawn_horizonite_ore")),
    CHAROITE("charoite", "Charoite", 0x9B59B6, 9, List.of("blue_skies"), () -> firstModdedBlock("blue_skies:everbright_charoite_ore", "blue_skies:everdawn_charoite_ore")),
    DIOPSIDE("diopside", "Diopside", 0x45D95B, 10, List.of("blue_skies"), () -> firstModdedBlock("blue_skies:everbright_diopside_ore", "blue_skies:everdawn_diopside_ore")),
    AQUITE("aquite", "Aquite", 0x38C8F2, 7, List.of("blue_skies"), () -> firstModdedBlock("blue_skies:everbright_aquite_ore", "blue_skies:everdawn_aquite_ore")),
    IRONWOOD("ironwood", "Ironwood", 0x8B7355, 6, List.of("twilightforest"), () -> firstModdedBlock("twilightforest:ironwood_block")),
    KNIGHTMETAL("knightmetal", "Knightmetal", 0x94B898, 9, List.of("twilightforest"), () -> firstModdedBlock("twilightforest:knightmetal_block")),
    FIERY("fiery", "Fiery", 0xE84C22, 12, List.of("twilightforest"), () -> firstModdedBlock("twilightforest:fiery_block")),
    COMPRESSED_IRON("compressed_iron", "Compressed Iron", 0x525866, 7, List.of("pneumaticcraft"), () -> firstModdedBlock("pneumaticcraft:compressed_iron_block")),
    REPLICA("replica", "Replica", 0x4CE6C8, 12, List.of("replication"), () -> firstModdedBlock("replication:deepslate_replica_ore", "replication:replica_ore")),
    SOURCE_GEM("source_gem", "Source Gem", 0xB852F2, 6, List.of("ars_nouveau"), () -> firstModdedBlock("ars_nouveau:source_gem_block")),
    SOULSTONE("soulstone", "Soulstone", 0x8A3878, 6, List.of("malum"), () -> firstModdedBlock("malum:soulstone_ore", "malum:deepslate_soulstone_ore")),
    BLAZING_QUARTZ("blazing_quartz", "Blazing Quartz", 0xF29438, 7, List.of("malum"), () -> firstModdedBlock("malum:blazing_quartz_ore")),
    COBALT("cobalt", "Cobalt", 0x2858D9, 8, List.of("railcraft", "gtceu"), () -> firstModdedBlock("gtceu:cobalt_ore", "gtceu:deepslate_cobalt_ore", "railcraft:cobalt_ore", "railcraft:deepslate_cobalt_ore")),
    CHROMIUM("chromium", "Chromium", 0xE6A8D7, 10, List.of("gtceu"), () -> firstModdedBlock("gtceu:chromite_ore", "gtceu:deepslate_chromite_ore")),
    NEODYMIUM("neodymium", "Neodymium", 0x6E5D75, 10, List.of("gtceu"), () -> firstModdedBlock("gtceu:neodymium_ore", "gtceu:deepslate_neodymium_ore")),
    // Extended Mod Compatibility (v1.0.4)
    NIOBIUM("niobium", "Niobium", 0x6E85D8, 12, List.of("ltxi"), () -> firstModdedBlock("ltxi:niobium_ore")),
    ARCANE_CRYSTAL("arcane_crystal", "Arcane Crystal", 0x52D9F5, 7, List.of("forbidden_arcanus"), () -> firstModdedBlock("forbidden_arcanus:arcane_crystal_ore", "forbidden_arcanus:deepslate_arcane_crystal_ore")),
    RUNIC_STONE("runic_stone", "Runic Stone", 0x45C8D9, 8, List.of("forbidden_arcanus"), () -> firstModdedBlock("forbidden_arcanus:runic_stone", "forbidden_arcanus:dark_runic_stone")),
    STELLA_ARCANUM("stella_arcanum", "Stella Arcanum", 0xE8D858, 15, List.of("forbidden_arcanus"), () -> firstModdedBlock("forbidden_arcanus:stella_arcanum")),
    RESONARIUM("resonarium", "Resonarium", 0x2898A8, 9, List.of("deeperdarker"), () -> firstModdedBlock("deeperdarker:resonarium_ore", "deeperdarker:sculk_stone_resonarium_ore", "deeperdarker:gloomslate_resonarium_ore")),
    AMBROSIUM("ambrosium", "Ambrosium", 0xF5D845, 4, List.of("aether"), () -> firstModdedBlock("aether:ambrosium_ore")),
    ZANITE("zanite", "Zanite", 0x8A45D9, 7, List.of("aether"), () -> firstModdedBlock("aether:zanite_ore")),
    GRAVITITE("gravitite", "Gravitite", 0xE868C8, 12, List.of("aether"), () -> firstModdedBlock("aether:gravitite_ore")),
    PULSATING_CRYSTAL("pulsating_crystal", "Pulsating Crystal", 0x38D978, 8, List.of("enderio"), () -> firstModdedBlock("enderio:pulsating_alloy_block")),
    VIBRANT_CRYSTAL("vibrant_crystal", "Vibrant Crystal", 0x9EE838, 11, List.of("enderio"), () -> firstModdedBlock("enderio:vibrant_alloy_block")),;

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

    public String getId() { return id ; }
    public String getDisplayName() { return displayName ; }
    public int getColor() { return color ; }
    public int getXpLevels() { return xpLevels ; }
    public List<String> getRequiredMods() { return requiredMods ; }

    public boolean isEnabled() {
if (requiredMods.isEmpty()) return true;
boolean anyLoaded = requiredMods.stream().anyMatch(m -> ModList.get().isLoaded(m));
if (!anyLoaded) return false;
Block b = getOreBlock();
return b != null && b != Blocks.AIR;
}
public boolean requiresGrowthCatalyst() { return this == CHAOS || this == DRACONIUM || this == ALLTHEMODIUM || this == VIBRANIUM || this == UNOBTAINIUM || this == ENDERIUM || this == VULPUS || this == IMMERSIVE_VIBRANIUM || this == CALORITE || this == ANGLESITE || this == BENITOITE || this == UTHERIUM || this == DIOPSIDE || this == FIERY || this == REPLICA || this == CHROMIUM || this == NEODYMIUM || this == NIOBIUM || this == STELLA_ARCANUM || this == GRAVITITE || this == VIBRANT_CRYSTAL; }
    public Block getOreBlock() { return oreSupplier.get() ; }
}
