package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import net.minecraft.world.phys.Vec3;
import org.bingo4.Mobs.ThrowableItem;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.TextUtil.parseLore;

public class ThrowingAxe extends Active {
    public ThrowingAxe() {
        super("Throwing Axe", "throwing_axe", 1);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        ThrowableItem throwableItem = new ThrowableItem(player.getEyeLocation(), item, 6, true);
        Vector vec = player.getLocation().getDirection();
        throwableItem.launch(new Vec3(vec.getX(), vec.getY(), vec.getZ()).scale(2.0), player);
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 10 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("%cCleaved", TextUtil.YELLOW);
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "throw your current axe");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(10, Map.of());
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_AXE);

        return item;
    }
}
