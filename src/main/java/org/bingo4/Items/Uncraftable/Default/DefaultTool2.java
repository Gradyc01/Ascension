package org.bingo4.Items.Uncraftable.Default;

import org.bingo4.Bingo4;
import org.bingo4.Interfaces.ItemClick;
import org.bingo4.Items.CustomItem;
import org.bingo4.Items.CustomItemTags;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Structures.AnchorPoints.AnchorPointGUI;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.GREEN;
import static org.bingo4.Utility.TextUtil.WHITE;
import static org.bingo4.Utility.TextUtil.parseLore;

public class DefaultTool2 extends CustomItem implements ItemClick {
    private static final long CLICK_WINDOW = 500;
    private static final Material VOID_BOX = Material.ENDER_CHEST;
    private static final NamespacedKey TIER_KEY = new NamespacedKey(Bingo4.getInstance(), "default_tool_tier");
    private static final int CUSTOM_MODEL_NUMBER = Bingo4.getInstance().generateModelNumber();

    private static final List<String> TIERS = List.of("WOODEN", "COPPER", "STONE", "IRON", "GOLDEN", "DIAMOND", "NETHERITE");
    private static final List<String> TOOL_TYPES = List.of("PICKAXE", "AXE", "SHOVEL", "HOE");

    private final Bingo4 plugin = Bingo4.getInstance();
    private final Map<UUID, Long> lastRightClick = new HashMap<>();

    public DefaultTool2() {
        super("Default Tool", "default_tool_2");
        registerItem();
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_PICKAXE);
        ItemMeta meta = item.getItemMeta();
        applyToolMeta(meta);
        item.setItemMeta(meta);
        setModelNumber(item, CUSTOM_MODEL_NUMBER);
        CustomItemTags.apply(item, CustomItemTags.LOCKED_INVENTORY);
        return item;
    }

    @Override
    public ItemStack getItem() {
        return getResult();
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        ItemStack item = e.getItem();
        if (item == null || !e.getAction().isRightClick()) return false;

        Player player = pD.getPlayer();
        boolean voidMode = item.getType() == VOID_BOX;
        if (voidMode) e.setCancelled(true); // never let the box be placed

        // Sneaking is reserved for cycling
        if (player.isSneaking()) {
            if (e.getHand() != EquipmentSlot.HAND || !isDoubleRightClick(player)) return false;
            player.getInventory().setItem(EquipmentSlot.HAND, nextItem(item));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1F, 1F);
            e.setCancelled(true);
            return true;
        }

        return voidMode && openAnchorGui(e, pD);
    }

    private boolean openAnchorGui(PlayerInteractEvent e, PlayerData pD) {
        Block clicked = e.getClickedBlock();
        if (clicked == null || !plugin.getGameState().inGame()
                || !e.getPlayer().getWorld().equals(plugin.getWorld())) return false;

        Block target = clicked.getRelative(e.getBlockFace());
        if (!target.getType().isAir() || !target.getRelative(BlockFace.DOWN).isSolid()) return false;

        new AnchorPointGUI(pD, target.getLocation().add(0.5, 0, 0.5));
        return true;
    }

    private boolean isDoubleRightClick(Player player) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long previous = lastRightClick.put(uuid, now);

        if (previous == null || now - previous > CLICK_WINDOW) return false;
        lastRightClick.remove(uuid);
        return true;
    }

    private ItemStack nextItem(ItemStack current) {
        if (current.getType() == VOID_BOX) {
            String tier = current.getItemMeta().getPersistentDataContainer()
                    .getOrDefault(TIER_KEY, PersistentDataType.STRING, "IRON");
            ItemStack tool = current.withType(Material.valueOf(tier + "_PICKAXE"));
            ItemMeta meta = tool.getItemMeta();
            applyToolMeta(meta);
            tool.setItemMeta(meta);
            return tool;
        }

        String[] split = current.getType().name().split("_");
        String tier = split[0];
        int next = TOOL_TYPES.indexOf(split[1]) + 1;

        if (next < TOOL_TYPES.size()) {
            return current.withType(Material.valueOf(tier + "_" + TOOL_TYPES.get(next)));
        }

        ItemStack box = current.withType(VOID_BOX);
        ItemMeta meta = box.getItemMeta();
        applyBoxMeta(meta);
        meta.getPersistentDataContainer().set(TIER_KEY, PersistentDataType.STRING, tier);
        box.setItemMeta(meta);
        return box;
    }

    private void applyToolMeta(ItemMeta meta) {
        meta.removeEnchantments();
        meta.setUnbreakable(true);
        meta.addEnchant(Enchantment.EFFICIENCY, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.WHITE));
//        meta.lore(List.of(TextUtil.makeText("Sneak + Double Right-Click to cycle between tools", TextUtil.DARK_PURPLE)));
        meta.lore(parseLore("""
                %cThe Global Tools available to everyone
                
                %cSneak + Double Right-Click to cycle between tools
                
                %cAvailable Tools
                %c-Hatchet
                -Pickaxe
                -Shovel
                -Hoe
                -Voidbox""",
                AQUA, DARK_PURPLE, WHITE, GREEN));
    }

    private void applyBoxMeta(ItemMeta meta) {
        meta.removeEnchantments();
        meta.setUnbreakable(false);
        meta.addEnchant(Enchantment.INFINITY, 1, true);
        meta.customName(TextUtil.makeText("Void Box", TextUtil.DARK_PURPLE).append(TextUtil.rightClickText()));
    }

    @Override
    public void registerItem() {
        for (String tier : TIERS) {
            for (String type : TOOL_TYPES) {
                ItemStack tool = new ItemStack(Material.valueOf(tier + "_" + type));
                ItemMeta meta = tool.getItemMeta();
                applyToolMeta(meta);
                tool.setItemMeta(meta);
                setModelNumber(tool, CUSTOM_MODEL_NUMBER);
                addItem(tool, this);
            }
        }

        ItemStack box = new ItemStack(VOID_BOX);
        ItemMeta meta = box.getItemMeta();
        applyBoxMeta(meta);
        box.setItemMeta(meta);
        setModelNumber(box, CUSTOM_MODEL_NUMBER);
        addItem(box, this);
    }
}