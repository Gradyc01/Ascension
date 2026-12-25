package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Items.ItemKeyWord.CHARGED;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.GREEN;
import static org.bingo4.Utility.TextUtil.PINK;
import static org.bingo4.Utility.TextUtil.makeText;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.potion.PotionEffectType.ABSORPTION;
import static org.bukkit.potion.PotionEffectType.REGENERATION;
import static org.bukkit.potion.PotionEffectType.RESISTANCE;
import static org.bukkit.potion.PotionEffectType.SPEED;

public class ForceOfNature extends Passive {
    private static final Random random = new Random();

    public ForceOfNature() {
        super("Force of Nature", "force_of_nature");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {

    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (attackType.equals(PROJECTILE) && attacker.getPlayerAbilities().tryUse(this)) {
            Player player = attacker.getPlayer();
            PotionEffect potionEffect = getRandomEffect(isPlayerVictim ? 1 : 0, random);
            player.addPotionEffect(potionEffect);
            player.sendMessage(makeText("You have been blessed with ", GREEN)
                    .append(makeText(potionEffect.getType().getKey().getKey(), PINK))
                    .append(makeText(" for ", GREEN))
                    .append(makeText(potionEffect.getDuration() / 20 + " seconds", AQUA)));

            uponUse(attacker, getResult());
        }
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 15 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("%c Let the Gods be my witness");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(CHARGED, "the next projectile shot will give a random positive effect");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(15, Map.of());
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmU" +
                "vY2ZiYjk1NTAyZTBmZDBkYmE2MGJiZTU4MThlMmZkNTI3OGVkYTI5OTljYzJkNzgxMDljMmNhNTc3NTU3YTBhNiJ9fX0=";
        ItemStack item = buildHead(base64, makeText(getDisplayName(), TextUtil.AQUA), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    private static PotionEffect getRandomEffect(int level, Random random) {
        if (level < 0) throw new RuntimeException("level can't be less than zero");
        return switch (random.nextInt(0, 4)) {
            case 0 -> new PotionEffect(ABSORPTION, 30 * 20, 1 + level, true);
            case 1 -> new PotionEffect(REGENERATION, 10 * 20, level, true);
            case 2 -> new PotionEffect(RESISTANCE, 8 * 20, level, true);
            default -> new PotionEffect(SPEED, 10 * 20, level, true);
        };
    }
}
