package org.bingo4.Items.Uncraftable.Default;

import org.bingo4.Bingo4;
import org.bingo4.Interfaces.ItemClick;
import org.bingo4.Items.CustomItem;
import org.bingo4.Items.CustomItemTags;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.*;
import java.util.logging.Level;

public class DefaultTool extends CustomItem implements ItemClick {
    private static DefaultTool instance;

    private static final long CLICK_WINDOW = 500;

    private final Map<UUID, Long> lastRightClick = new HashMap<>();
    private final Map<UUID, Integer> rightClickCount = new HashMap<>();
    private final List<ItemStack> tools;
    private static int CUSTOM_MODEL_NUMBER = Bingo4.getInstance().generateModelNumber();

    private DefaultTool() {
        super("Default Tool", "default_tool");
        this.tools = initTools();
        registerItem();
    }

    public static DefaultTool getInstance() {
        if (instance == null) instance = new DefaultTool();
        return instance;
    }

    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_PICKAXE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        meta.addEnchant(Enchantment.EFFICIENCY, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.displayName(TextUtil.makeText(getDisplayName(), TextUtil.WHITE));
        meta.lore(List.of(TextUtil.makeText("Sneak + Double Right-Click to cycle between tools", TextUtil.DARK_PURPLE)));
        item.setItemMeta(meta);
        setModelNumber(item, CUSTOM_MODEL_NUMBER);
        CustomItemTags.apply(item, CustomItemTags.LOCKED_INVENTORY);
        return item;
    }

    private boolean isDoubleRightClick(Player player) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        long previous = lastRightClick.getOrDefault(uuid, 0L);

        if (now - previous > CLICK_WINDOW) {
            rightClickCount.put(uuid, 1);
        } else {
            rightClickCount.put(uuid, rightClickCount.getOrDefault(uuid, 0) + 1);
        }

        lastRightClick.put(uuid, now);

        if (rightClickCount.get(uuid) >= 2) {
            rightClickCount.remove(uuid);
            lastRightClick.remove(uuid);
            return true;
        }

        return false;
    }

    @Override
    public ItemStack getItem() {
        return getResult();
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        Player player = pD.getPlayer();
        ItemStack item = e.getItem();

        boolean rightClick = e.getHand() == EquipmentSlot.HAND
                && e.getAction().isRightClick();

        if (rightClick && isDoubleRightClick(player) && player.isSneaking()) {
            EquipmentSlot slot = e.getHand();
            player.getInventory().setItem(slot, item.withType(nextMaterial(item.getType())));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1F, 1F);
            return true;
        }

        return false;
    }

    private Material nextMaterial(Material material) {
        String[] split = material.name().split("_");
        if (split.length != 2) throw new RuntimeException(String.format("Material split for default tool should be 2. Original: '%s'", material.name()));
        String resourceType = split[0];
        String toolType = split[1];
        String newToolType = switch (toolType.toUpperCase()) {
            case "PICKAXE" -> "AXE";
            case "AXE" -> "SHOVEL";
            case "SHOVEL" -> "HOE";
            default -> "PICKAXE";
        };

        Material newMaterial = Material.getMaterial(resourceType + "_" + newToolType);
        if (newMaterial == null) {
            TextUtil.debugText(String.format("New Material turned out to be null %s", resourceType + "_" + newToolType), Level.SEVERE);
            return Material.IRON_PICKAXE;
        }
        return newMaterial;
    }

    @Override
    public void registerItem() {
        for (ItemStack item : tools) {
            Damageable meta = (Damageable) item.getItemMeta();
            meta.setUnbreakable(true);
            meta.addEnchant(Enchantment.EFFICIENCY, 3, true);
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            item.setItemMeta(meta);
            setModelNumber(item, CUSTOM_MODEL_NUMBER);
            addItem(item, this);
        }
    }

    private List<ItemStack> initTools() {
        return new ArrayList<>(List.of(
                new ItemStack(Material.WOODEN_PICKAXE),
                new ItemStack(Material.WOODEN_AXE),
                new ItemStack(Material.WOODEN_SHOVEL),
                new ItemStack(Material.WOODEN_HOE),
                new ItemStack(Material.COPPER_PICKAXE),
                new ItemStack(Material.COPPER_AXE),
                new ItemStack(Material.COPPER_SHOVEL),
                new ItemStack(Material.COPPER_HOE),
                new ItemStack(Material.STONE_PICKAXE),
                new ItemStack(Material.STONE_AXE),
                new ItemStack(Material.STONE_SHOVEL),
                new ItemStack(Material.STONE_HOE),
                new ItemStack(Material.IRON_PICKAXE),
                new ItemStack(Material.IRON_AXE),
                new ItemStack(Material.IRON_SHOVEL),
                new ItemStack(Material.IRON_HOE),
                new ItemStack(Material.GOLDEN_PICKAXE),
                new ItemStack(Material.GOLDEN_AXE),
                new ItemStack(Material.GOLDEN_SHOVEL),
                new ItemStack(Material.GOLDEN_HOE),
                new ItemStack(Material.DIAMOND_PICKAXE),
                new ItemStack(Material.DIAMOND_AXE),
                new ItemStack(Material.DIAMOND_SHOVEL),
                new ItemStack(Material.DIAMOND_HOE),
                new ItemStack(Material.NETHERITE_PICKAXE),
                new ItemStack(Material.NETHERITE_AXE),
                new ItemStack(Material.NETHERITE_SHOVEL),
                new ItemStack(Material.NETHERITE_HOE)
        ));
    }
}