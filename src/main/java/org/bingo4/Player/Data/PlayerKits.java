package org.bingo4.Player.Data;

import com.google.gson.JsonObject;
import org.bingo4.Kits.Kits.Anarchist;
import org.bingo4.Kits.Kits.Apollo;
import org.bingo4.Kits.Kits.Artemis;
import org.bingo4.Kits.Kits.Barbarian;
import org.bingo4.Kits.Kits.Default;
import org.bingo4.Kits.Kits.Hyperion;
import org.bingo4.Kits.Kits.Kit;
import org.bingo4.Kits.Kits.Phoenix;
import org.bingo4.Kits.Kits.Poseidon;
import org.bingo4.Persistence.JsonSection;
import org.bingo4.Utility.TextUtil;

import java.util.ArrayList;
import java.util.List;

import static java.util.logging.Level.WARNING;

public class PlayerKits implements JsonSection {

    private final List<Kit> kits;
    private final PlayerData playerData;
    private Kit currentlySelectedKit;

    public PlayerKits(PlayerData playerData) {
        this.playerData = playerData;
        kits = getKitsForPlayer(playerData);
        currentlySelectedKit = kits.getFirst();
        playerData.getPlayerFile().register(this);
    }

    public void giveKit() {
        currentlySelectedKit.giveKit();
    }

    public List<Kit> getKits() {
        return kits;
    }

    public Kit getCurrentlySelectedKit() {
        return currentlySelectedKit;
    }

    public void setCurrentlySelectedKit(Kit currentlySelectedKit) {
        this.currentlySelectedKit = currentlySelectedKit;
    }

    private static List<Kit> getKitsForPlayer(PlayerData playerData) {
        return new ArrayList<>(List.of(
                new Default(playerData), new Artemis(playerData), new Barbarian(playerData), new Anarchist(playerData)
                , new Apollo(playerData), new Phoenix(playerData), new Poseidon(playerData), new Hyperion(playerData)
        ));
    }

    @Override
    public String sectionName() {
        return "kits";
    }

    @Override
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("selected", currentlySelectedKit.getKey());
        for (Kit kit : kits) {
            json.add(kit.getKey(), kit.toJson());
        }
        return json;
    }

    @Override
    public void fromJson(JsonObject section) {
        try {
            String kitString = section.get("selected").getAsString();
            Kit kit = getKitFromString(kitString);
            setCurrentlySelectedKit(kit);
        } catch (Exception e) {
            TextUtil.debugText(String.format("[PlayerKit: %s] Failed to read selected kit from section: '%s'. Exception %s",
                    playerData.getPlayer().getName(),section.toString(), e), WARNING);
        }
        for (Kit kit : kits) {
            kit.fromJson(section);
        }
    }

    private Kit getKitFromString(String key) {
        for (Kit kit : getKits()) {
            if (kit.getKey().equals(key)) {
                return kit;
            }
        }
        throw new RuntimeException(String.format("[PlayerKit: %s] Could not find kit with key '%s'",
                playerData.getPlayer().getName(), key));
    }
}
