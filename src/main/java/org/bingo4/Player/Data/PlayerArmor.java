package org.bingo4.Player.Data;

import org.bingo4.Bingo4;
import org.bingo4.Player.Interfaces.ArmorInfo;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

import static org.bingo4.Items.CustomItemTags.*;

/**
 * Owns all of a player's armor so it never has to sit in their inventory.
 * Every piece (worn or spare) is an ArmorInfo in the wardrobe; {@code equipped} says which piece is on the
 * player per slot. A change to an armor slot is only sanctioned if it puts that piece there with the
 * SANCTION_ARMOR_CHANGE tag, anything else is detected and corrected.
 */
public class PlayerArmor implements PlayerDataObservers {

    private static final List<EquipmentSlot> ARMOR_SLOTS = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    /** Bonus per custom (non armor) attribute on an item, e.g. Hermes' Boots movement speed. */
    private static final double CUSTOM_ATTRIBUTE_BONUS = 2.0;

    private final PlayerData playerData;
    private final Map<EquipmentSlot, List<ArmorInfo>> wardrobe;
    private final Map<EquipmentSlot, String> equipped = new EnumMap<>(EquipmentSlot.class); // slot -> ArmorID
    private boolean reconcileQueued;

    public PlayerArmor(PlayerData playerData) {
        this.playerData = playerData;
        this.wardrobe = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            wardrobe.put(slot, new ArrayList<>());
        }
    }

    /**
     * Adds a piece of armor into the player's wardrobe and immediately equips the best piece for its slot.
     * If the itemStack {@code item} is not a piece of armor / can't be equipped, it will return false with no piece added.
     * @param item - Armor piece
     * @return true if armor piece is successfully added to wardrobe, false otherwise
     */
    public boolean addArmorPiece(ItemStack item) {
        EquipmentSlot slot = slotOf(item);
        if (slot == null) return false;

        return addArmorPiece(item, slot);
    }

    /**
     * Adds a piece of armor into the player's wardrobe and immediately equips the best piece for its slot.
     * If the itemStack {@code item} is not a piece of armor / can't be equipped, it will return false with no piece added.
     * @param item - Armor piece
     * @param slot - the slot it will be equipped in
     * @return true if armor piece is successfully added to wardrobe, false otherwise
     */
    public boolean addArmorPiece(ItemStack item, EquipmentSlot slot) {
        if (!slot.isArmor()) return false;

        wardrobe.get(slot).add(new ArmorInfo(slot, item));
        playerData.getPlayer().sendMessage(TextUtil.makeText("New addition to the wardrobe: ", TextUtil.GREEN).append(item.displayName()));
        reconcileArmor();
        return true;
    }

    /**
     * Syncs durability from what the player is wearing, then equips the best usable piece in every slot.
     * Runs when a piece is added and (next tick) whenever a piece breaks or a slot changes unexpectedly.
     */
    public void reconcileArmor() {
        reconcileQueued = false;
//        if (!Bingo4.getInstance().getGameState().inGame()) return;
        Player player = playerData.getPlayer();
        if (player == null || !player.isOnline() || player.isDead()) return;

        Set<EquipmentSlot> blocked = syncWithPlayer(player);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (blocked.contains(slot)) continue;
            List<ArmorInfo> pieces = wardrobe.get(slot);
            pieces.removeIf(a -> !a.isUsable());
            if (pieces.isEmpty()) continue;
            sortBestFirst(pieces);

            // Curse of Binding: the current piece can't be swapped out.
            ArmorInfo current = find(slot, equipped.get(slot));
            if (current != null && current.getEnchantLevel(Enchantment.BINDING_CURSE) > 0) continue;

            ArmorInfo best = pieces.getFirst();
            if (best.getArmorUUID().equals(equipped.get(slot))) continue; // already wearing the best
            equip(player, slot, best);
        }
    }

    /**
     * Removes armor piece {@code item} from wardrobe (looked up by its ARMOR_ID tag).
     * @param item - Armor piece
     * @return true if piece is successfully found and removed, false otherwise
     */
    public boolean removeArmorPiece(ItemStack item) {
        String id = getTagValue(item, ARMOR_ID);
        return !id.isEmpty() && removeArmorPiece(id);
    }

    /**
     * Removes the armor piece with ARMOR_ID {@code armorUUID} and queues a reconcile so the next best piece
     * takes its place. Used for broken pieces (and later dropped ones).
     */
    public boolean removeArmorPiece(String armorUUID) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            List<ArmorInfo> pieces = wardrobe.get(slot);
            for (int i = 0; i < pieces.size(); i++) {
                if (!pieces.get(i).getArmorUUID().equals(armorUUID)) continue;
                pieces.remove(i);
                if (armorUUID.equals(equipped.get(slot))) {
                    equipped.remove(slot);
                    clearWornCopy(slot, armorUUID);
                }
                queueReconcile();
                return true;
            }
        }
        return false;
    }

    /** All pieces owned for {@code slot}, worn one included, best first. Read-only snapshot. */
    public List<ArmorInfo> getWardrobe(EquipmentSlot slot) {
        List<ArmorInfo> pieces = wardrobe.get(slot);
        if (pieces == null) return Collections.emptyList();
        List<ArmorInfo> copy = new ArrayList<>(pieces);
        sortBestFirst(copy);
        return Collections.unmodifiableList(copy);
    }

    /** Forgets everything. Call before the player's inventory is wiped. */
    public void clear() {
        for (List<ArmorInfo> pieces : wardrobe.values()) pieces.clear();
        equipped.clear();
    }

    @Override
    public void updatePlayer() {
        queueReconcile();
    }

    // ------------------------------------------------------------------
    // Equipment change detection (called from the onEquipmentChange listener)
    // ------------------------------------------------------------------

    /**
     * Decides what a change to an armor slot means:
     * sanctioned (our own equip) -> ignore; our piece left and the slot is empty -> it broke, remove it;
     * anything else (foreign item, manual swap) -> queue a reconcile to adopt / correct the slot.
     */
    public void onEquipmentChange(EquipmentSlot slot, ItemStack oldItem, ItemStack newItem) {
        if (!ARMOR_SLOTS.contains(slot)) return;
        Player player = playerData.getPlayer();
        if (player == null || player.isDead() || !playerData.checkState(PlayerData.STATE_ALIVE)) return;

        String expected = equipped.get(slot);
        boolean sanctioned = expected != null
                && hasTags(newItem, SANCTION_ARMOR_CHANGE, ARMOR_ID)
                && expected.equals(getTagValue(newItem, ARMOR_ID));
        if (sanctioned) return;

        boolean nowEmpty = newItem == null || newItem.getType().isAir();
        if (expected != null && nowEmpty && expected.equals(getTagValue(oldItem, ARMOR_ID))) {
            removeArmorPiece(expected); // it broke; this also queues the reconcile
            return;
        }
        queueReconcile();
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    /**
     * Compares what the player wears with what the wardrobe expects: refreshes durability of worn pieces,
     * drops pieces that are gone and adopts foreign armor into the wardrobe.
     * @return slots holding a non-armor item (skull, banner...) that must be left alone
     */
    private Set<EquipmentSlot> syncWithPlayer(Player player) {
        Set<EquipmentSlot> blocked = EnumSet.noneOf(EquipmentSlot.class);
        PlayerInventory inv = player.getInventory();

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack worn = inv.getItem(slot);
            boolean empty = worn == null || worn.getType().isAir();
            String wornId = empty ? "" : getTagValue(worn, ARMOR_ID);
            String expected = equipped.get(slot);

            ArmorInfo known = wornId.isEmpty() ? null : find(slot, wornId);
            if (known != null) { // one of ours is on the player: refresh its durability
                known.updateItemMeta(worn);
                equipped.put(slot, wornId);
                continue;
            }
            if (expected != null) { // we expected a piece but it is gone: it broke or was lost
                wardrobe.get(slot).removeIf(a -> a.getArmorUUID().equals(expected));
                equipped.remove(slot);
            }
            if (empty) continue;

            // Something foreign is in the slot: adopt it if it is armor for this slot, otherwise leave it alone.
            if (slotOf(worn) != slot) {
                blocked.add(slot);
                continue;
            }
            ArmorInfo adopted = new ArmorInfo(slot, worn);
            wardrobe.get(slot).add(adopted);
            equip(player, slot, adopted); // swap the untagged item for its tagged copy
        }
        return blocked;
    }

    private void equip(Player player, EquipmentSlot slot, ArmorInfo info) {
        equipped.put(slot, info.getArmorUUID()); // sanction first: setItem triggers the equipment listener
        ItemStack item = info.buildItem();
        player.sendMessage(TextUtil.makeText("You have equipped armor piece: ", TextUtil.GREEN).append(item.displayName()));
        player.getInventory().setItem(slot, item);
    }

    private void clearWornCopy(EquipmentSlot slot, String armorUUID) {
        Player player = playerData.getPlayer();
        if (player == null) return;
        ItemStack worn = player.getInventory().getItem(slot);
        if (armorUUID.equals(getTagValue(worn, ARMOR_ID))) player.getInventory().setItem(slot, null);
    }

    private ArmorInfo find(EquipmentSlot slot, String armorUUID) {
        if (armorUUID == null) return null;
        for (ArmorInfo info : wardrobe.get(slot)) {
            if (info.getArmorUUID().equals(armorUUID)) return info;
        }
        return null;
    }

    /** Runs reconcileArmor on the next tick, never inside an event handler. */
    private void queueReconcile() {
        if (reconcileQueued) return;
        reconcileQueued = true;
        Bukkit.getScheduler().runTask(Bingo4.getInstance(), this::reconcileArmor);
    }

    // ------------------------------------------------------------------
    // Slot detection
    // ------------------------------------------------------------------

    public static EquipmentSlot slotOf(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;
        String n = item.getType().name();
        if (n.endsWith("_HELMET")) return EquipmentSlot.HEAD;
        if (n.endsWith("_CHESTPLATE") || n.equals("ELYTRA")) return EquipmentSlot.CHEST;
        if (n.endsWith("_LEGGINGS")) return EquipmentSlot.LEGS;
        if (n.endsWith("_BOOTS")) return EquipmentSlot.FEET;
        return null;
    }

    // ------------------------------------------------------------------
    // Scoring
    // ------------------------------------------------------------------

    private static void sortBestFirst(List<ArmorInfo> pieces) {
        Map<ArmorInfo, Double> scores = new IdentityHashMap<>();
        for (ArmorInfo info : pieces) scores.put(info, score(info.buildItem(), info.getSlot()));
        pieces.sort(Comparator.comparingDouble((ArmorInfo a) -> scores.get(a)).reversed());
    }

    /**
     * Single comparable number for any armor piece in a given slot.
     * Roughly "armor points of value": base material (or custom attributes) + enchants, scaled by condition.
     */
    static double score(ItemStack item, EquipmentSlot slot) {
        ItemMeta meta = item.getItemMeta();
        Double armorAttr = sumModifiers(meta, Attribute.ARMOR);
        Double toughAttr = sumModifiers(meta, Attribute.ARMOR_TOUGHNESS);
        Double kbAttr = sumModifiers(meta, Attribute.KNOCKBACK_RESISTANCE);

        double base = (armorAttr != null ? armorAttr : baseDefense(item.getType(), slot))
                + 1.5 * (toughAttr != null ? toughAttr : toughness(item.getType()))
                + 5.0 * (kbAttr != null ? kbAttr * 10 : knockbackResistance(item.getType()))
                + CUSTOM_ATTRIBUTE_BONUS * customAttributeCount(meta);

        double total = base + enchantScore(item, slot);

        // Condition: remaining durability as a fraction, softened so a worn diamond
        // piece still beats a fresh leather one, but a nearly broken piece is penalised.
//        int max = item.getType().getMaxDurability();
//        if (max > 0) {
//            int damage = 0;
//            if (meta instanceof org.bukkit.inventory.meta.Damageable d) damage = d.getDamage();
//            int remaining = Math.max(0, max - damage);
//            double fraction = (double) remaining / max;
//
//            total *= 0.7 + 0.3 * fraction;
//            if (remaining <= 10) total *= 0.25; // about to break
//
//            // Tiebreaker: effective remaining uses (Unbreaking stretches durability).
//            total += 0.001 * remaining * (1 + level(item, Enchantment.UNBREAKING));
//        }
        return total;
    }

    /** Sum of ADD_NUMBER modifiers the item defines for {@code attribute}, or null if it defines none. */
    private static Double sumModifiers(ItemMeta meta, Attribute attribute) {
        if (meta == null) return null;
        Collection<AttributeModifier> mods = meta.getAttributeModifiers(attribute);
        if (mods == null || mods.isEmpty()) return null;
        double sum = 0;
        for (AttributeModifier m : mods) {
            if (m.getOperation() == AttributeModifier.Operation.ADD_NUMBER) sum += m.getAmount();
        }
        return sum;
    }

    /** Number of attributes on the item other than armor / toughness / knockback resistance. */
    private static int customAttributeCount(ItemMeta meta) {
        if (meta == null || !meta.hasAttributeModifiers()) return 0;
        var all = meta.getAttributeModifiers();
        if (all == null) return 0;
        int count = 0;
        for (Attribute a : all.keySet()) {
            if (a != Attribute.ARMOR && a != Attribute.ARMOR_TOUGHNESS && a != Attribute.KNOCKBACK_RESISTANCE) count++;
        }
        return count;
    }

    private static double enchantScore(ItemStack item, EquipmentSlot slot) {
        double s = 0;
        // General protection counts fully; specialised ones are situational so weigh less.
        s += 1.0 * level(item, Enchantment.PROTECTION);
        s += 0.5 * level(item, Enchantment.FIRE_PROTECTION);
        s += 0.5 * level(item, Enchantment.BLAST_PROTECTION);
        s += 0.4 * level(item, Enchantment.PROJECTILE_PROTECTION);
        s += 0.3 * level(item, Enchantment.THORNS);

        // Durability enchants
        s += 0.4 * level(item, Enchantment.UNBREAKING);
        s += level(item, Enchantment.MENDING) > 0 ? 1.0 : 0;

        // Slot-specific utility
        if (slot == EquipmentSlot.FEET) {
            s += 0.5 * level(item, Enchantment.FEATHER_FALLING);
            s += 0.4 * level(item, Enchantment.DEPTH_STRIDER);
            s += 0.4 * level(item, Enchantment.SOUL_SPEED);
        }
        if (slot == EquipmentSlot.HEAD) {
            s += 0.3 * level(item, Enchantment.RESPIRATION);
            s += level(item, Enchantment.AQUA_AFFINITY) > 0 ? 0.3 : 0;
        }
        if (slot == EquipmentSlot.LEGS) {
            s += 0.4 * level(item, Enchantment.SWIFT_SNEAK);
        }

        // Curses
        if (level(item, Enchantment.BINDING_CURSE) > 0) s -= 3.0;
        if (level(item, Enchantment.VANISHING_CURSE) > 0) s -= 0.5;
        return s;
    }

    /** Vanilla armor points per material/slot (item attribute defaults aren't exposed on old APIs). */
    private static double baseDefense(Material m, EquipmentSlot slot) {
        String n = m.name();
        if (n.equals("ELYTRA")) return 10.0; // any real chestplate is beaten
        if (n.equals("TURTLE_HELMET")) return 2;

        int tier;
        if (n.startsWith("LEATHER")) tier = 0;
        else if (n.startsWith("COPPER")) tier = 1;
        else if (n.startsWith("GOLD")) tier = 2;
        else if (n.startsWith("CHAINMAIL")) tier = 3;
        else if (n.startsWith("IRON")) tier = 4;
        else if (n.startsWith("DIAMOND")) tier = 5;
        else if (n.startsWith("NETHERITE")) tier = 6;
        else return 0;

        int[][] table = {
                //   leather copper gold chain iron diamond netherite (Leather is 0 so that it's always last)
                {0, 2, 2, 2, 2, 3, 3}, // HEAD
                {0, 4, 5, 5, 6, 8, 8}, // CHEST
                {0, 3, 3, 4, 5, 6, 6}, // LEGS
                {0, 1, 1, 1, 2, 3, 3}, // FEET
        };
        int row = switch (slot) {
            case HEAD -> 0;
            case CHEST -> 1;
            case LEGS -> 2;
            default -> 3;
        };
        return table[row][tier];
    }

    private static double toughness(Material m) {
        String n = m.name();
        if (n.startsWith("NETHERITE")) return 3;
        if (n.startsWith("DIAMOND")) return 2;
        return 0;
    }

    private static double knockbackResistance(Material m) {
        return m.name().startsWith("NETHERITE") ? 1.0 : 0.0; // 0.1 per piece, scaled in score()
    }

    private static int level(ItemStack item, Enchantment e) {
        return e == null ? 0 : item.getEnchantmentLevel(e);
    }
}