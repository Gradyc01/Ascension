package org.bingo4.Kits.GUIs;

public enum SlotRestriction {
    HOTBAR("must be in the hotbar"),
    INVENTORY("must be in the inventory"),
    ANY("can go anywhere");

    private final String requirement;

    SlotRestriction(String requirement) {
        this.requirement = requirement;
    }

    public String getRequirement() {
        return requirement;
    }

    /** Slots are EditKitGUI chest slots: 18-44 inventory, 45-53 hotbar, 5 offhand. */
    public boolean allows(int chestSlot) {
        return switch (this) {
            case HOTBAR -> chestSlot >= 45 && chestSlot < 54;
            case INVENTORY -> chestSlot >= 18 && chestSlot < 45;
            case ANY -> true;
        };
    }
}