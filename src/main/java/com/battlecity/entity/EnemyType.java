package com.battlecity.entity;

public enum EnemyType {
    BASIC, FAST, ARMORED;

    public int getScore() {
        return switch (this) {
            case BASIC   -> 100;
            case FAST    -> 200;
            case ARMORED -> 400;
        };
    }
}
