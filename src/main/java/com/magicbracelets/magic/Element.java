package com.magicbracelets.magic;

public enum Element {
    NATURE(20, new int[]{0x5B3A1E, 0x7A5230, 0x3F7D2A, 0x6DBB45}),
    FIRE(25, new int[]{0xFF3B00, 0xFF7A00, 0xFFC21A, 0xFFF08A}),
    WATER(25, new int[]{0x1546C8, 0x2A74E8, 0x55B4FF, 0xC9F0FF}),
    SAND(30, new int[]{0xB89B5E, 0xD6BE83, 0xE8D7A2, 0xF4E9C1});

    public final int manaCost;
    /** RGB colours used by the voxel effects, dark to light. */
    public final int[] colors;

    Element(int manaCost, int[] colors) {
        this.manaCost = manaCost;
        this.colors = colors;
    }
}
