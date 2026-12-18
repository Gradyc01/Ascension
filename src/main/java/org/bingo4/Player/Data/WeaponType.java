package org.bingo4.Player.Data;

public enum WeaponType {
    MELEE("melee"),
    PROJECTILE("projectile");


    private final String type;
    WeaponType(String type) {
        this.type =type;
    }
}
