package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Effects.TempestEffects;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Items.ItemKeyWord;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static io.papermc.paper.datacomponent.DataComponentTypes.CUSTOM_NAME;
import static io.papermc.paper.datacomponent.DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE;
import static org.bingo4.Items.ItemKeyWord.SHOOTING;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.WHITE;
import static org.bingo4.Utility.TextUtil.makeText;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.Material.TRIDENT;
import static org.bukkit.entity.AbstractArrow.PickupStatus.DISALLOWED;

public class Tempest extends Active implements ShootsProjectiles {
    public Tempest() {
        super("Tempest", "tempest");
        addProjectile(this, this);
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        return false;
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {

    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 16 * 20;
    }

    @Override
    public boolean applyKey(EntityShootBowEvent event, ItemStack weapon) {
        if (event.getEntity() instanceof Player player) {
            PlayerData playerData = PlayerUtil.getPlayerData(player);
            if (playerData != null && playerData.getPlayerAbilities().tryUse(this) && event.getProjectile() instanceof Trident trident) {
                trident.setPickupStatus(DISALLOWED);
                return true;
            }
        }
        return false;
    }

    @Override
    public double setProjectileComponent(EntityDamageByEntityEvent event, LivingEntity victim) {
        return -1;
    }

    @Override
    public boolean onHit(ProjectileHitEvent event) {
        if (event.getEntity().getShooter() instanceof Player player) {
            PlayerData playerData = PlayerUtil.getPlayerData(player);
            if (playerData != null) {
                new TempestEffects(playerData, event.getEntity().getLocation(), 6, 2);
            }
        }
        return true;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("%cZeus' lightning gives you energy", AQUA);
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(SHOOTING, "Create a lightning field%c smiting%c anything " +
                "unlucky enough to be there "
        ,WHITE, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(16);
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(TRIDENT);
        item.setData(CUSTOM_NAME, makeText(getDisplayName(), AQUA));
        item.setData(ENCHANTMENT_GLINT_OVERRIDE, true);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }
}
