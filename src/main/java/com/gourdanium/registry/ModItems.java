package com.gourdanium.registry;

import com.gourdanium.Gourdanium;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import com.gourdanium.item.ElementalArrowItem;
import com.gourdanium.item.ElementalAxeItem;
import com.gourdanium.item.ElementalHoeItem;
import com.gourdanium.item.ElementalPickaxeItem;
import com.gourdanium.item.ElementalShovelItem;
import com.gourdanium.item.ElementalSwordItem;
import com.gourdanium.item.ChaosBowItem;
import com.gourdanium.item.GourdianStaffItem;
import com.gourdanium.item.SanctumCompassItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Gourdanium.MOD_ID);
    public static final DeferredItem<BlockItem> COLORFUL_ORE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.COLORFUL_ORE);
    public static final DeferredItem<Item> COLORFUL_ELEMENT = ITEMS.registerSimpleItem("colorful_element");
    public static final DeferredItem<BlockItem> GOURDIAN_TROPHY = ITEMS.registerSimpleBlockItem("gourdian_trophy", ModBlocks.GOURDIAN_TROPHY, props -> props.rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant());
    public static final DeferredItem<Item> GOURDIAN_ACOLYTE_SPAWN_EGG = ITEMS.registerItem("gourdian_acolyte_spawn_egg", props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(ModEntities.GOURDIAN_ACOLYTE.get())));
    public static final DeferredItem<Item> GOURDIAN_HEART = ITEMS.registerItem("gourdian_heart", props -> new Item(props.rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant().stacksTo(1)));
    public static final DeferredItem<Item> GOURDIAN_AMULET = ITEMS.registerItem("gourdian_amulet", props -> new Item(props.rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant().stacksTo(1)));
    public static final DeferredItem<Item> CHAOS_RING = ITEMS.registerItem("chaos_ring", props -> new Item(props.rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant().stacksTo(1)));
    public static final DeferredItem<Item> CHAOS_BOW = ITEMS.registerItem("chaos_bow", ChaosBowItem::new);
    public static final DeferredItem<Item> GOURDIAN_STAFF = ITEMS.registerItem("gourdian_staff", GourdianStaffItem::new);
    public static final DeferredItem<Item> SANCTUM_COMPASS = ITEMS.registerItem("sanctum_compass", props -> new SanctumCompassItem(props.rarity(net.minecraft.world.item.Rarity.RARE).fireResistant().stacksTo(1)));
    public static final Map<ElementType, DeferredItem<BlockItem>> ELEMENTAL_ORE_ITEMS = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<Item>> ELEMENTS = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<BlockItem>> ELEMENTAL_MASK_ITEMS = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<Item>> ELEMENTAL_SWORDS = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<Item>> ELEMENTAL_PICKAXES = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<Item>> ELEMENTAL_AXES = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<Item>> ELEMENTAL_SHOVELS = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<Item>> ELEMENTAL_HOES = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredItem<Item>> ELEMENTAL_ARROWS = new EnumMap<>(ElementType.class);
    public static final Map<OreCropType, DeferredItem<BlockItem>> ORE_PUMPKIN_SEEDS = new EnumMap<>(OreCropType.class);

    public static final ResourceKey<EquipmentAsset> CHAOS_ARMOR_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos"));

    public static final DeferredItem<BlockItem> PUMPKIN_DNA_SMASHER_ITEM =
            ITEMS.registerSimpleBlockItem(ModBlocks.PUMPKIN_DNA_SMASHER);
    public static final DeferredItem<BlockItem> PUMPKIN_BIO_GENERATOR_ITEM =
            ITEMS.registerSimpleBlockItem(ModBlocks.PUMPKIN_BIO_GENERATOR);
    public static final DeferredItem<BlockItem> PUMPKIN_HARVESTER_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PUMPKIN_HARVESTER);
    public static final DeferredItem<BlockItem> GROWTH_CATALYST_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.GROWTH_CATALYST);
    public static final DeferredItem<BlockItem> GROWTH_ACCELERATOR_T1_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.GROWTH_ACCELERATOR_T1);
    public static final DeferredItem<BlockItem> GROWTH_ACCELERATOR_T2_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.GROWTH_ACCELERATOR_T2);
    public static final DeferredItem<BlockItem> GROWTH_ACCELERATOR_T3_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.GROWTH_ACCELERATOR_T3);

    public static final DeferredItem<Item> CHAOS_CHESTPLATE = ITEMS.registerItem(
            "chaos_pumpkin_chestplate",
            props -> new Item(netheriteArmorProps(props, EquipmentSlot.CHEST, "chest", 592, 8.0))
    );
    public static final DeferredItem<Item> CHAOS_LEGGINGS = ITEMS.registerItem(
            "chaos_pumpkin_leggings",
            props -> new Item(netheriteArmorProps(props, EquipmentSlot.LEGS, "legs", 555, 6.0))
    );
    public static final DeferredItem<Item> CHAOS_BOOTS = ITEMS.registerItem(
            "chaos_pumpkin_boots",
            props -> new Item(netheriteArmorProps(props, EquipmentSlot.FEET, "feet", 481, 3.0))
    );

    private static Item.Properties netheriteArmorProps(Item.Properties props, EquipmentSlot slot, String slotName, int durability, double armor) {
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(slot);
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_armor_" + slotName), armor, AttributeModifier.Operation.ADD_VALUE), group)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_toughness_" + slotName), 3.0, AttributeModifier.Operation.ADD_VALUE), group)
                .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_kb_" + slotName), 0.1, AttributeModifier.Operation.ADD_VALUE), group)
                .build();
        return props
                .durability(durability)
                .fireResistant()
                .enchantable(15)
                .repairable(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_repair")))
                .component(DataComponents.EQUIPPABLE, Equippable.builder(slot)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE)
                        .setAsset(CHAOS_ARMOR_ASSET)
                        .build())
                .component(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
    }

    static {
        for (ElementType element : ElementType.values()) {
            ELEMENTAL_ORE_ITEMS.put(element, ITEMS.registerSimpleBlockItem(ModBlocks.ELEMENTAL_ORES.get(element)));
            ELEMENTAL_SWORDS.put(element, ITEMS.registerItem(element.getSerializedName() + "_sword", props -> new ElementalSwordItem(element, props)));
            ELEMENTAL_PICKAXES.put(element, ITEMS.registerItem(element.getSerializedName() + "_pickaxe", props -> new ElementalPickaxeItem(element, props)));
            ELEMENTAL_AXES.put(element, ITEMS.registerItem(element.getSerializedName() + "_axe", props -> new ElementalAxeItem(element, props)));
            ELEMENTAL_SHOVELS.put(element, ITEMS.registerItem(element.getSerializedName() + "_shovel", props -> new ElementalShovelItem(element, props)));
            ELEMENTAL_HOES.put(element, ITEMS.registerItem(element.getSerializedName() + "_hoe", props -> new ElementalHoeItem(element, props)));
            ELEMENTAL_ARROWS.put(element, ITEMS.registerItem(element.getSerializedName() + "_arrow", props -> new ElementalArrowItem(element, props)));
            ELEMENTS.put(element, ITEMS.registerSimpleItem(element.getSerializedName() + "_element"));

            boolean isChaos = element == ElementType.CHAOS;
            int maskDurability = isChaos ? 407 : 363;
            double toughness = isChaos ? 3.0 : 2.0;

            ELEMENTAL_MASK_ITEMS.put(element, ITEMS.registerItem(
                    element.getSerializedName() + "_pumpkin_mask",
                    props -> {
                        ItemAttributeModifiers.Builder modBuilder = ItemAttributeModifiers.builder()
                                .add(Attributes.ARMOR, new AttributeModifier(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, element.getSerializedName() + "_mask_armor"), 3.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
                                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, element.getSerializedName() + "_mask_toughness"), toughness, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD);
                        if (isChaos) {
                            modBuilder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_mask_kb"), 0.1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD);
                        }
                        Item.Properties itemProps = props
                                .durability(maskDurability)
                                .enchantable(isChaos ? 15 : 10)
                                .repairable(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, element.getSerializedName() + "_repair")))
                                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).build())
                                .component(DataComponents.ATTRIBUTE_MODIFIERS, modBuilder.build());
                        if (isChaos) {
                            itemProps = itemProps.fireResistant();
                        }
                        return new BlockItem(ModBlocks.ELEMENTAL_MASKS.get(element).get(), itemProps);
                    }
            ));
        }

        for (OreCropType crop : OreCropType.values()) {
            ORE_PUMPKIN_SEEDS.put(crop, ITEMS.registerSimpleBlockItem(crop.getId() + "_pumpkin_seeds", ModBlocks.ORE_STEMS.get(crop)));
        }
    }

    public static void register(IEventBus eventBus) { ITEMS.register(eventBus); }
}
