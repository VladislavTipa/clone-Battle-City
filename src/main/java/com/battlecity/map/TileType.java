package com.battlecity.map;

public enum TileType {
    EMPTY,
    BRICK,
    STEEL,
    WATER,
    BUSH,
    ICE,
    BASE;

    public boolean isSolid() {
        return this == BRICK || this == STEEL || this == WATER || this == BASE;
    }

    public static TileType fromChar(char c) {
        return switch (c) {
            case 'B' -> BRICK;
            case 'S' -> STEEL;
            case 'W' -> WATER;
            case 'U' -> BUSH;
            case 'I' -> ICE;
            case 'X' -> BASE;
            default  -> EMPTY;
        };
    }
}
