package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Items.ItemList;
import org.bingo4.Player.Data.PlayerAbilities;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.TextUtil.parseLore;

public class Valkyrie extends Active {
    public Valkyrie() {
        super("Valkyrie", "valkyrie");
        registerItem();
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        Vector vector = player.getVelocity().add(new Vector(0, 5, 0));
        player.setVelocity(vector);
        World world = player.getLocation().getWorld();
        world.spawnParticle(Particle.EXPLOSION, player.getLocation(), 10, 2, 2, 2, 0);
        world.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 2, 1);
        Bingo4.getInstance().getServer().getScheduler().runTaskLater(Bingo4.getInstance(), () -> {
            Block block = player.getLocation().add(0, -1, 0).getBlock();
            if (block.getType().isAir()) {
                PlayerUtil.giveItem(player, ItemList.STARTING_ELYTRA.item().getResult());
                player.setGliding(true);
            }
        }, 2 * 20);
    }

    @Override
    public void uponBeingDamagedByEntity(EntityDamageByEntityEvent event, PlayerData victim, LivingEntity attacker, AttackType attackType, boolean isPlayerAttacker) {
        refreshCooldown(victim, isPlayerAttacker ? 30 * 20 : 10 * 20);
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 75 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("%cFly with the stars", TextUtil.YELLOW);
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "launch into the air and glide to your destination");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(75, Map.of(
                "Attacked by Player", "-30s",
                "Attacked by Mob", "-10s"
        ));
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1c" +
                "mUvYWVhZjk1MzYxZjM5MjY5YzcwNDkyNTdlMjljN2Q2YzMzZDIzYmU0YWQ2NjUxMmEyMDg1OTFkMzUxOTYzYjZkNyJ9fX0=";
        ItemStack item = buildHead(base64, TextUtil.makeText(getDisplayName(), TextUtil.YELLOW), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }
}
