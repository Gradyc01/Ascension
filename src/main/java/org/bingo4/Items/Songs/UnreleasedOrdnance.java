package org.bingo4.Items.Songs;

import net.kyori.adventure.audience.Audience;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.bingo4.Effects.UnreleasedOrdnanceEffects;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Mobs.WitherRealmFireball;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bukkit.Sound.ENTITY_BLAZE_SHOOT;

public class UnreleasedOrdnance extends Active implements ShootsProjectiles {
    private final Map<UUID, UnreleasedOrdnanceEffects> timeFrame = new HashMap<>();
    private final ItemStack bow;
    public UnreleasedOrdnance() {
        super("Unreleased Ordnance", "unreleased_ordnance");
        bow = initBow();
        registerItem();
        addProjectile(getItem(), this);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        Audience audience = Audience.audience(player.getLocation().getNearbyPlayers(32, 5));
        audience.sendMessage(TextUtil.makeText("Boom boom", TextUtil.RED));
//        audience.playSound(sound(ENTITY_BLAZE_AMBIENT, MASTER, 4f, 0f));
        player.getInventory().setItem(playerData.getPlayerAbilities().getPlayerInventorySlotNum(this), getItem());
        timeFrame.put(player.getUniqueId(), new UnreleasedOrdnanceEffects(playerData,
                getItem(),
                playerData.getPlayerAbilities().getPlayerInventorySlotNum(this),
                5,
                20,
                2));
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (isPlayerVictim && attackType.equals(PROJECTILE)) {
            adjustCooldown(attacker, getCooldownTicks(attacker) / 33);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldown(playerData, getCooldownTicks(playerData) / 100);
        };
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 240 * 20;
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM" +
                "zFiNzUzNjhkYjlhNzYzMzJkYzZkOWU1YzAwZTIzMmZkNDIzOGNhMWEzMDE5ZTdiNTIxZjE0ZmZjODMzMGU3YiJ9fX0=";
        ItemStack item = buildHead(base64, TextUtil.makeText(getDisplayName(), TextUtil.YELLOW), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public boolean applyKey(EntityShootBowEvent event, ItemStack weapon) {
        if (timeFrame.containsKey(event.getEntity().getUniqueId())) {
            UnreleasedOrdnanceEffects effect = timeFrame.get(event.getEntity().getUniqueId());
            if (event.getForce() > 0.8 && effect.canFireShot()) {
                effect.shotFired();
                shootProjectile(event, effect, (Player) event.getEntity());
                return true;
            }
        }
        return false;
    }

    private void shootProjectile(EntityShootBowEvent event, UnreleasedOrdnanceEffects effects, Player player) {
        if (event.getForce() > 0.8 /* && meta.getDamage() == 0 */) {
            Vector v = player.getEyeLocation().getDirection();
            ServerLevel level = ((CraftWorld) player.getWorld()).getHandle();
            WitherRealmFireball fireball = new WitherRealmFireball(level, player,
                    new Vec3(v.getX(), v.getY(), v.getZ()), 20);
            level.addFreshEntity(fireball);
            player.getWorld().playSound(player.getLocation(), ENTITY_BLAZE_SHOOT, 1.0F, 1.0F);
            event.getProjectile().remove();
        }
        event.setCancelled(true);
    }

    @Override
    public double setProjectileComponent(EntityDamageByEntityEvent event, LivingEntity victim) {
        return -1;
    }

    @Override
    public boolean onHit(ProjectileHitEvent event) {
        return true;
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        if (e.getAction().isRightClick() && pD.getPlayerAbilities().tryUse(this, e.getItem(), false)) {

            uponUse(pD, getResult());
        }
        return false;
    }

    @Override
    public ItemStack getItem() {
        return bow;
    }

    private ItemStack initBow() {
        ItemStack item = new ItemStack(Material.BOW);
        Repairable meta = (Repairable) item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.YELLOW));
        meta.setRepairCost(999);
        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public void registerItem() {
        addItem(getResult(), this);
    }
}
