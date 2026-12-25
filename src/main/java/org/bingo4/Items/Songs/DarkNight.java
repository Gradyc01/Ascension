package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Items.ItemKeyWord;
import org.bingo4.Items.ItemList;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Items.ItemList.GLARE;
import static org.bingo4.Utility.ItemComparison.equalItems;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.SoundUtil.broadcastSound;
import static org.bingo4.Utility.TextUtil.DARK_GRAY;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.YELLOW;
import static org.bingo4.Utility.TextUtil.broadcastMessage;
import static org.bingo4.Utility.TextUtil.makeText;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.potion.PotionEffectType.BLINDNESS;
import static org.bukkit.potion.PotionEffectType.DARKNESS;
import static org.bukkit.potion.PotionEffectType.GLOWING;

public class DarkNight extends Active {
    public DarkNight() {
        super("A Dark Night", "dark_night");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        PotionEffect darkness = new PotionEffect(DARKNESS, 20 * 20, 0, true);
        PotionEffect nearBlind = new PotionEffect(BLINDNESS, 10 * 20, 0, true);
        PotionEffect glow = new PotionEffect(GLOWING, 30 * 20, 0, true);
        PotionEffect farBlind = new PotionEffect(BLINDNESS, 5 * 20, 0, true);
        for (PlayerData pD : PlayerUtil.getAllPlayingPlayers()) {
            if (pD.equals(playerData) || playerData.getPlayerTeam().getTeam().getOtherTeamMembersData(playerData).contains(pD)) continue;
            Player p = pD.getPlayer();
            p.addPotionEffect(darkness);
            p.addPotionEffect(farBlind);
            if (p.getLocation().distance(playerData.getPlayer().getLocation()) < 96) {
                p.addPotionEffect(nearBlind);
                p.addPotionEffect(glow);
            }
        }

        broadcastSound(Sound.ENTITY_WITHER_SPAWN, 1, 0);
        broadcastSound(Sound.ENTITY_GHAST_HURT, 1, 0);
        broadcastMessage(makeText("Tonight will be a very dark night", DARK_GRAY, true, false));
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 300 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("silent your surroundings");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "%cblind%c all players near you and give everyone%c darkness", YELLOW, DARK_PURPLE, YELLOW);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(300, Map.of(
                "Projectile Glare Attack Player", "+10%"
        ));
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (attackType.equals(PROJECTILE) && isPlayerVictim) {
            if (event.getDamager() instanceof AbstractArrow arrow && equalItems(arrow.getWeapon(), GLARE.item().getResult())) {
                adjustCooldownByPercentageToTotal(attacker, 10);
            }
        }
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZm" +
                "Q3NjEwNTkxNzcyMTMyYWNlM2Q5NTU2MWNjMTY3ODQ5ZjVkZDk1M2ZkNWFjOTU4MDRjMTIwMmM1NjRjZmIzIn19fQ==";
        ItemStack item = buildHead(base64, TextUtil.makeText(getDisplayName(), YELLOW), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }
}
