package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Items.CustomItem;
import org.bingo4.Items.ItemKeyWord;
import org.bingo4.Player.Cooldowns.CooldownAble;
import org.bingo4.Player.Data.PlayerAbilities;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.stream;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.GOLD;
import static org.bingo4.Utility.TextUtil.GREEN;
import static org.bingo4.Utility.TextUtil.YELLOW;
import static org.bingo4.Utility.TextUtil.parseLore;

public abstract class Ability extends CustomItem implements CooldownAble {
    private final int maxCharges;
    private final Bingo4 plugin = Bingo4.getInstance();

    public Ability(String displayName, String key, int maxCharges) {
        super(displayName, key);
        this.maxCharges = maxCharges;
    }

    public Ability(String displayName, String key) {
        this(displayName, key, 1);
    }

    protected abstract void uponUse(PlayerData playerData, ItemStack item);

    /**
     * Ticks needed to regain ONE charge for this player (a hook for cooldown reduction).
     * For abilities that don't tick down on their own (progressesWithTime() == false) this is
     * the "amount" of progress needed, which you then supply via adjustCooldown().
     * Must be greater than 0.
     */
    public abstract int getCooldownTicks(PlayerData playerData);
    public abstract List<Component> getStoryLore();
    public abstract List<Component> getUsageLore();
    public abstract List<Component> getChargingLore();

    /**
     * The item the player holds while they have no charges. By default this is the normal
     * item (with the vanilla cooldown overlay on top). Override to return a greyed-out item.
     */
    public ItemStack getCooldownResult(PlayerData playerData) {
        String secondsRemaining = playerData.getPlayerAbilities().getSecondsRemaining(this);
        Component title = TextUtil.makeText(getDisplayName() + " - Unavailable", TextUtil.GRAY);
//        if (progressesWithTime()) {
//            title = title.append(TextUtil.makeText(" (" + secondsRemaining + "s)", TextUtil.AQUA));
//        }
        ItemStack item = new ItemStack(Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();
        meta.customName(title);
        meta.setMaxStackSize(99);
        item.setItemMeta(meta);
        return item;
    }

    public Component getAbilityReadyMessage() {
        return TextUtil.makeText(getDisplayName(), TextUtil.GOLD)
                .append(TextUtil.makeText(" is Ready", TextUtil.GREEN));
    }

    public int getMaxCharges() {
        return maxCharges;
    }

    @Override
    public void uponInflicted(PlayerData playerData) {
        //Nothing on purpose
    }

    @Override
    public void periodic(PlayerData playerData) {
    }

    @Override
    public void uponFinished(PlayerData playerData) {
        playerData.getPlayerAbilities().onCooldownFinished(this);
    }

    protected void adjustCooldown(PlayerData playerData, int decreaseCooldownTicks) {
        if (!playerData.getPlayer().hasCooldown(getResult())) {
            plugin.getTimeline().getPlayerCooldowns().adjustCooldown(playerData, this, -decreaseCooldownTicks);
        }
    }

    protected void adjustCooldownByPercentageToTotal(PlayerData playerData, int percentage) {
        if (!playerData.getPlayer().hasCooldown(getResult())) {
            adjustCooldown(playerData, (int) (getCooldownTicks(playerData) * ((double) percentage / 100)));;
        }
    }

    protected void refreshCooldown(PlayerData playerData, int ticks) {
        if (!playerData.getPlayer().hasCooldown(getResult())) {
            PlayerAbilities playerAbilities = playerData.getPlayerAbilities();
            if (playerAbilities.getCharges(this) > 0) {
                playerAbilities.setCharges(this, 0);
                plugin.getTimeline().getPlayerCooldowns().refreshCooldown(playerData, this, ticks);
            } else {
                if (playerAbilities.getTicksRemaining(this) < ticks) {
                    plugin.getTimeline().getPlayerCooldowns().refreshCooldown(playerData, this, ticks);
                }
            }
        }
    }

    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        //Nothing on purpose
    }

    public void uponPlayerDeath(PlayerDeathEvent event, PlayerData playerData) {
        //Nothing on purpose
    }

    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        //Nothing on purpose
    }

    public void uponBeingDamagedByEntity(EntityDamageByEntityEvent event, PlayerData victim, LivingEntity attacker, AttackType attackType, boolean isPlayerAttacker) {
        //Nothing on purpose
    }

    public void uponBlockingAttackFromEntity(EntityDamageByEntityEvent event, PlayerData blocker, LivingEntity attacker, AttackType attackType, boolean isPlayerAttacker) {
        //Nothing on purpose
    }

    protected static List<Component> generateChargeLore(int seconds, Map<String, String> chargingMethods) {
        String overallSeconds = seconds == -1 ? "100%" : seconds + "s";
        StringBuilder text = new StringBuilder("%cCooldown: %c" + overallSeconds + "\n");
        List<TextColor> colors = new ArrayList<>(List.of(GOLD, GREEN));
        for (Map.Entry<String, String> entry : chargingMethods.entrySet()) {
            text.append("\n%c").append(entry.getKey()).append(": %c").append(entry.getValue());
            colors.add(YELLOW);
            colors.add(AQUA);
        }
        return parseLore(text.toString(), colors);
    }

    protected static List<Component> generateChargeLore(int seconds) {
        return generateChargeLore(seconds, Map.of());
    }

    protected static List<Component> generateUsageLore(ItemKeyWord keyWord, String remainingText, TextColor... remainingColors) {
        List<TextColor> colors = new ArrayList<>(List.of(keyWord.getColor(), DARK_PURPLE));
        StringBuilder text = new StringBuilder("Upon %c" + keyWord.getKeyWord() + "%c ");
        text.append(remainingText);
        colors.addAll(stream(remainingColors).toList());
        return parseLore(text.toString(), colors);
    }
}