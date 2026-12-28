package com.gourdanium.core;

import net.minecraft.util.StringRepresentable;

public enum ElementType implements StringRepresentable {
    EARTH("earth", "Earth", 0x5C4033),
    WATER("water", "Water", 0x2B65EC),
    FIRE("fire", "Fire", 0xE25822),
    AIR("air", "Air", 0xE0F7FA),
    LIGHT("light", "Light", 0xFFF59D),
    DARK("dark", "Dark", 0x231F30),
    LIFE("life", "Life", 0x4CAF50),
    DEATH("death", "Death", 0x4A148C),
    CHAOS("chaos", "Chaos", 0xD500F9);

    private final String id;
    private final String displayName;
    private final int color;

    ElementType(String id, String displayName, int color) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
    }

    public String getId() { return id; }
    @Override
    public String getSerializedName() { return id; }
    public String getDisplayName() { return displayName; }
    public int getColor() { return color; }
}
