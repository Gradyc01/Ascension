package org.bingo4.Items.Uncraftable.HadesBook;

import org.bingo4.Bingo4;
import org.bingo4.Interfaces.ItemClick;
import org.bingo4.Items.CustomItem;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class HadesBook extends CustomItem implements ItemClick {
    private static final NamespacedKey HADES_BOOK_AMOUNT = new NamespacedKey(Bingo4.getInstance(), "hades_book_amount");
    private static HadesBook instance;
    private HadesBook() {
        super("Book of the Gatekeeper", "hades_book");
        registerItem();
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        Player p = pD.getPlayer();
        ItemStack item = e.getItem();
        if (item == null) return false;
        if (!p.hasCooldown(getResult())) {
            int amount = item.getItemMeta().getPersistentDataContainer().getOrDefault(HADES_BOOK_AMOUNT, PersistentDataType.INTEGER, 2);
            new HadesBookGUI(pD, amount);

            p.setCooldown(getResult(), 3 * 20);
            return true;
        }
        return false;
    }

    public static HadesBook getInstance() {
        if (instance == null) {
            instance = new HadesBook();
        }
        return instance;
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setCustomModelData(Bingo4.getInstance().generateModelNumber());
        meta.lore(new ArrayList<>(List.of(
                TextUtil.makeText(" This remnant of the gods allows", TextUtil.DARK_PURPLE),
                TextUtil.makeText("whoever to grant themselves any", TextUtil.DARK_PURPLE),
                TextUtil.makeText("item that they wish from the board", TextUtil.DARK_PURPLE)
        )));
        meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
        meta.displayName(TextUtil.makeText(DISPLAY_NAME, TextUtil.GOLD, true, false).append(TextUtil.rightClickText()));
        item.setItemMeta(meta);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public ItemStack getItem() {
        return getResult();
    }

    @Override
    public ItemStack getResult(PlayerData playerData) {
        ItemStack item = super.getResult(playerData);
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(HADES_BOOK_AMOUNT, PersistentDataType.INTEGER, playerData.getPlayerTeam().getTeam().getTeamComeback().calculateHadesBookItemAmount());
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public void registerItem() {
        addItem(getResult(), this);
    }
}
