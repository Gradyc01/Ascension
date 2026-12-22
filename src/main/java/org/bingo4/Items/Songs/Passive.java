package org.bingo4.Items.Songs;

public abstract class Passive extends Ability {
    public Passive(String displayName, String key) {
        this(displayName, key, 1);
    }

    public Passive(String displayName, String key, int maxCharges) {
        super(displayName, key, maxCharges);
    }



}
