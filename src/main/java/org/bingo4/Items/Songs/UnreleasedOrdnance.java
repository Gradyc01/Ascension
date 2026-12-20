package org.bingo4.Items.Songs;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.bingo4.Effects.UnreleasedOrdnanceEffects;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Items.CustomItemTags;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.bingo4.Interfaces.AttackType.EXPLOSION;
import static org.bingo4.Items.CustomItemTags.LOCKED_SLOT;
import static org.bingo4.Items.CustomItemTags.apply;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.TextUtil.parseLore;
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
        if (isPlayerVictim) {
            adjustCooldownByPercentageToTotal(attacker, attackType.equals(EXPLOSION) ? 10 : 5);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldownByPercentageToTotal(playerData, 1);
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

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Can't hold it back anymore");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "get given a bow that charges up. When fully charged " +
                "the next fully charged bow shot will shoot a fireball destroying everything");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(240, Map.of(
                "Explosion Attack Player", "+10%",
                "Attacking Player", "+5%",
                "Killing Mobs", "+1%"
        ));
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
        apply(item, LOCKED_SLOT);
        return item;
    }

    @Override
    public void registerItem() {
        addItem(getResult(), this);
    }
}
