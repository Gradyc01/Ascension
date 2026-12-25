package org.bingo4.Player.Data;

import org.bingo4.Bingo4;
import org.bingo4.Player.Interfaces.WeaponInfo;
import org.bingo4.Utility.TextUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

import static org.bingo4.Player.Interfaces.WeaponInfo.MELEE;
import static org.bingo4.Player.Interfaces.WeaponInfo.PROJECTILE;
import static org.bingo4.Teams.TeamComeback.COMEBACK_TIER;

public class PlayerWeapons implements PlayerDataObservers{

    private static final NamespacedKey WEAPON_WIELDER_KEY = new NamespacedKey(Bingo4.getInstance(), "weapon_wielder");

    private final PlayerData playerData;

    private final List<WeaponInfo> meleeWeapons = new ArrayList<>();
    private final List<WeaponInfo> projectileWeapons = new ArrayList<>();

    public PlayerWeapons(PlayerData playerData) {
        this.playerData = playerData;
    }

    public ItemStack registerPlayerWeapon(ItemStack item, String weaponType, List<Enchantment> comeBackEnchants) {
        // Validates the type before the item is modified
        List<WeaponInfo> weapons = getWeapons(weaponType);

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String weaponId = playerData.getPlayer().getName() + "-" + UUID.randomUUID();
        container.set(WEAPON_WIELDER_KEY, PersistentDataType.STRING, weaponId);
        container.set(COMEBACK_TIER, PersistentDataType.INTEGER, 0);
        item.setItemMeta(meta);

        weapons.add(new WeaponInfo(weaponId, comeBackEnchants, weaponType));
        return item;
    }

    /** Shifts the tier of every weapon of this type. Returns the items that were found. */
    public List<ItemStack> changePlayerWeaponTier(int tierChange, String weaponType, NamespacedKey tierType) {
        List<ItemStack> updatedItems = new ArrayList<>();

        for (WeaponInfo weaponInfo : getWeapons(weaponType)) {
            ItemStack item = getWeaponItemStack(playerData.getPlayer().getInventory(), weaponInfo);
            if (item == null) continue;

            int newTierLevel = Math.max(0, getTierLevel(item, tierType) + tierChange);
            applyTier(item, weaponInfo, newTierLevel, tierType);
            updatedItems.add(item);
        }
        return updatedItems;
    }

    /** Sets every weapon of this type to the same tier. Returns the items that were found. */
    public List<ItemStack> setPlayerWeaponTier(int newTierLevel, String weaponType, NamespacedKey tierType) {
        List<ItemStack> updatedItems = new ArrayList<>();

        for (WeaponInfo weaponInfo : getWeapons(weaponType)) {
            ItemStack item = getWeaponItemStack(playerData.getPlayer().getInventory(), weaponInfo);
            if (item == null) continue;

            applyTier(item, weaponInfo, newTierLevel, tierType);
            updatedItems.add(item);
        }
        return updatedItems;
    }

    private int getTierLevel(ItemStack item, NamespacedKey tierType) {
        return item.getItemMeta()
                .getPersistentDataContainer()
                .getOrDefault(tierType, PersistentDataType.INTEGER, 0);
    }

    private void applyTier(ItemStack item, WeaponInfo weaponInfo, int newTierLevel, NamespacedKey tierType) {
        int tierChange = newTierLevel - getTierLevel(item, tierType);
        ItemMeta meta = item.getItemMeta();

        for (Enchantment enchantment : weaponInfo.enchantments()) {
            int newEnchantmentLevel = meta.getEnchantLevel(enchantment) + tierChange;

            if (newEnchantmentLevel > 0) {
                meta.addEnchant(enchantment, newEnchantmentLevel, true);
            } else {
                meta.removeEnchant(enchantment);
            }
        }

        meta.getPersistentDataContainer().set(tierType, PersistentDataType.INTEGER, newTierLevel);
        item.setItemMeta(meta);
    }

    private List<WeaponInfo> getWeapons(String weaponType) {
        return switch (weaponType) {
            case MELEE -> meleeWeapons;
            case PROJECTILE -> projectileWeapons;
            default -> throw new IllegalArgumentException(String.format("Weapon type must be either %s or %s", MELEE, PROJECTILE));
        };
    }

    private ItemStack getWeaponItemStack(PlayerInventory playerInventory, WeaponInfo weaponInfo) {
        for (ItemStack item : playerInventory.getContents()) {
            if (item == null || item.getType().isAir()) continue;
            ItemMeta meta = item.getItemMeta();
            if (meta == null) continue;

            String weaponId = meta.getPersistentDataContainer()
                    .get(WEAPON_WIELDER_KEY, PersistentDataType.STRING);
            if (weaponInfo.weaponUUID().equals(weaponId)) {
                return item;
            }
        }
        TextUtil.debugText(String.format("[%s items] weapon type '%s' name '%s' has been lost",
                playerData.getPlayer().getName(),
                weaponInfo.weaponType(),
                weaponInfo.weaponUUID()), Level.SEVERE);
        return null;
    }

    public void clearRegisteredWeapons() {
        meleeWeapons.clear();
        projectileWeapons.clear();
    }

    @Override
    public void updatePlayer() {

    }
}