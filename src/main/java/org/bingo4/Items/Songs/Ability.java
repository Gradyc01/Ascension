package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Items.CustomItem;
import org.bingo4.Player.Cooldowns.CooldownAble;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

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
            adjustCooldown(playerData, getCooldownTicks(playerData) / 33);;
        }
    }

    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        //Nothing on purpose
    }

    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        //Nothing on purpose
    }

    public void uponBeingDamagedByEntity(EntityDamageByEntityEvent event, PlayerData victim, LivingEntity attacker, AttackType attackType, boolean isPlayerAttacker) {
        //Nothing on purpose
    }
}