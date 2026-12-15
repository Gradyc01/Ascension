package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class EveTemptation extends Passive {
    public EveTemptation() {
        super("Eve's Temptation", "eve_temptation");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.APPLE);
        ItemMeta meta = item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.GREEN));
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public void uponFinished(PlayerData playerData) {
        super.uponFinished(playerData);
        if (playerData.getPlayerAbilities().tryUse(this)) {
            uponUse(playerData, getResult());
        }
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        PlayerUtil.giveItem(player, new ItemStack(Material.GOLDEN_APPLE));
        player.setCooldown(item, 30 * 20);
    }

    @Override
    public Component getAbilityReadyMessage() {
        return TextUtil.makeText("Eve's hunger has been fulfilled and grant's you a ", TextUtil.GREEN)
                .append(TextUtil.makeText("Golden Apple", TextUtil.YELLOW));
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 100;
    }

    @Override
    public boolean progressesWithTime() {
        return false;
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        LivingEntity entity = event.getEntity();
        int amount = (entity instanceof Monster) ? 10 : 5;
        adjustCooldown(playerData, -amount);
    }
}
