package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.papermc.paper.datacomponent.DataComponentTypes.CHARGED_PROJECTILES;
import static io.papermc.paper.datacomponent.DataComponentTypes.REPAIR_COST;
import static io.papermc.paper.datacomponent.item.ChargedProjectiles.chargedProjectiles;
import static org.bingo4.Items.ItemKeyWord.SHOOTING;
import static org.bingo4.Utility.TextUtil.YELLOW;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.Sound.ENTITY_ELDER_GUARDIAN_CURSE;

public class Glare extends Active implements ShootsProjectiles {
    public Glare() {
        super("Glare", "apollo_glare");
        addProjectile(this, this);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {

    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        return true;
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 12 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Flashing");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(SHOOTING, "enemies hit with the arrow are%c blinded and glow", YELLOW);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(12, Map.of());
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.CROSSBOW);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(24);
        meta.setEnchantmentGlintOverride(true);
        meta.displayName(TextUtil.makeText(DISPLAY_NAME, YELLOW));
        item.setItemMeta(meta);
        item.setData(REPAIR_COST, 999);
        item.setData(CHARGED_PROJECTILES, chargedProjectiles(new ArrayList<>(List.of(new ItemStack(Material.ARROW)))));
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public boolean applyKey(EntityShootBowEvent event, ItemStack weapon) {
        if (event.getEntity() instanceof Player player) {
            PlayerData playerData = PlayerUtil.getPlayerData(player);
            if (playerData != null) {
                return playerData.getPlayerAbilities().tryUse(this);
            }
        }
        return false;
    }

    @Override
    public double setProjectileComponent(EntityDamageByEntityEvent event, LivingEntity victim) {
        victim.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 4 * 20, 0, true, true));
        victim.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 5 * 20, 0, true, true));

        if (victim instanceof Player) {
            Player p = (Player) victim;
            p.sendMessage(TextUtil.makeText("BLINDED", TextUtil.DARK_GRAY, true, false));
            p.playSound(p.getLocation(), ENTITY_ELDER_GUARDIAN_CURSE, 1.0f, 2.0f);
        }
        return victim instanceof Player ? 0.1 : event.getDamage() * 2;
    }

    @Override
    public boolean onHit(ProjectileHitEvent event) {
        return true;
    }
}
