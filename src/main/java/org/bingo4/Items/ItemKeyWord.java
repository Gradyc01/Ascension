package org.bingo4.Items;

import net.kyori.adventure.text.format.TextColor;

import static org.bingo4.Utility.TextUtil.GOLD;

public enum ItemKeyWord {
    RIGHT_CLICK("Right Click"),
    LEFT_CLICK("Left Click"),
    CHARGED("Charged"),
    CONSUMPTION("Consumption"),
    PLACING("Placing"),
    CROUCH("Sneak"),
    BLOCKING("Blocking"),
    SHOOTING("Shooting"),
    DEATH("Death"),;

    private final String keyWord;
    private final TextColor color;
    ItemKeyWord(String keyWord) {
        this.keyWord = keyWord;
        color = GOLD;
    }

    public String getKeyWord() {
        return "[" + keyWord + "]";
    }

    public TextColor getColor() {
        return color;
    }
}
