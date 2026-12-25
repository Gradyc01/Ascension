package org.bingo4.Items.Songs;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bingo4.Effects.NatureWrath;
import org.bingo4.Effects.TridentStunTimeline;
import org.bingo4.Interfaces.AbilityDamageHandler;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Repairable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.bingo4.Items.CustomItemTags.LOCKED_SLOT;
import static org.bingo4.Items.CustomItemTags.apply;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.entity.AbstractArrow.PickupStatus.DISALLOWED;

public class TridentStun extends Active implements ShootsProjectiles, AbilityDamageHandler {
    private final Map<UUID, TridentStunTimeline> timeFrame = new HashMap<>();
    private final ItemStack trident;

    public TridentStun() {
        super("Nature's Wrath", "trident_stun");
        trident = initTrident();
        registerItem();
        addProjectile(getItem(), this);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        Audience audience = Audience.audience(player.getLocation().getNearbyPlayers(32, 5));
        audience.sendMessage(TextUtil.makeText("The tide is rising", TextUtil.AQUA));

        int slot = playerData.getPlayerAbilities().getPlayerInventorySlotNum(this);
        player.getInventory().setItem(slot, getItem());
        timeFrame.put(player.getUniqueId(), new TridentStunTimeline(playerData,
                getItem(),
                slot,
                3,
                10));
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (isPlayerVictim) {
            adjustCooldownByPercentageToTotal(attacker, 5);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldownByPercentageToTotal(playerData, 1);
        }
    }


    @Override
    public double setAbilityDamage(LivingEntity attacker, LivingEntity victim, boolean isPlayerVictim, boolean isPlayerAttacker) {
        if (isPlayerVictim) {
            return 5;
        }
        return 8;
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 240 * 20;
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR" +
                "1cmUvNjAzNTRiMDc5Y2VhMDBmMTFhMjhlN2MyMWJhOWMxM2ExN2NjY2IwNjA1NjAxOWNiNGM2NGJjMjQzNTc1NTI5YSJ9fX0=";
        ItemStack item = buildHead(base64, TextUtil.makeText(getDisplayName(), TextUtil.YELLOW), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    /** The bow handler also routes trident throws here. */
    @Override
    public boolean applyKey(EntityShootBowEvent event, ItemStack weapon) {
        TridentStunTimeline effect = timeFrame.get(event.getEntity().getUniqueId());
        if (effect != null && effect.canFireShot() && event.getProjectile() instanceof Trident thrown) {
            effect.shotFired(thrown);
            thrown.setPickupStatus(DISALLOWED);
            return true;
        }
        return false;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("The tide remembers every storm");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "get given a trident that charges up. When fully charged " +
                "throw it to stun everything near where it lands");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(240, Map.of(
                "Attacking Player", "+5%",
                "Killing Mobs", "+1%"
        ));
    }

    @Override
    public double setProjectileComponent(EntityDamageByEntityEvent event, LivingEntity victim) {
        if (event.getDamageSource().getCausingEntity() instanceof Player player) {
            PlayerData playerData = PlayerUtil.getPlayerData(player);
            if (playerData != null) {
                new NatureWrath(victim, playerData, 8, this);
            }
        }
        return -1;
    }

    @Override
    public boolean onHit(ProjectileHitEvent event) {
        return true;
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        // Right clicking is also how a trident is thrown, so ignore clicks while one is running
        TridentStunTimeline effect = timeFrame.get(pD.getPlayer().getUniqueId());
        if (effect != null && effect.isActive()) return false;

        if (e.getAction().isRightClick() && pD.getPlayerAbilities().tryUse(this, e.getItem(), false)) {
            uponUse(pD, getResult());
        }
        return false;
    }

    @Override
    public ItemStack getItem() {
        return trident;
    }

    private ItemStack initTrident() {
        ItemStack item = new ItemStack(Material.TRIDENT);
        Repairable meta = (Repairable) item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.AQUA));
        meta.setRepairCost(999);
        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        apply(item, LOCKED_SLOT);
        return item;
    }

    @Override
    public void registerItem() {
        addItem(getResult(), this);
    }
}