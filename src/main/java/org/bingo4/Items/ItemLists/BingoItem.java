package org.bingo4.Items.ItemLists;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bingo4.Utility.TextUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.logging.Level;

public class BingoItem {

    private final ItemStack itemStack;
    private final List<Component> lore;
    private final List<Biome> availableBiomes;
    private final List<Structure> availableStructures;

    private static final int MAX_LINE_LENGTH = 35;

    public BingoItem(ParsedItem parsedItem) {
        this(parsedItem, null);
    }

    public BingoItem(
            ParsedItem parsedItem,
            BingoItemManager.WorldScan scan
    ) {
        this.itemStack = parsedItem.itemStack().clone();

        this.availableBiomes = parsedItem.biomes().stream()
                .filter(b -> scan == null || scan.hasBiome(b))
                .toList();

        this.availableStructures = parsedItem.structures().stream()
                .filter(s -> scan == null || scan.hasStructure(s))
                .toList();

        this.lore = generateLore(parsedItem.customDescription());

        if (this.itemStack.getType().isAir()) return;

        ItemMeta meta = this.itemStack.getItemMeta();
        if (meta == null) {
            TextUtil.debugText(String.format("Meta is null on item %s", TextUtil.getItemNameString(this.itemStack)), Level.SEVERE);
            return;
        }
        meta.lore(lore);
        this.itemStack.setItemMeta(meta);
    }

    public BingoItem(ItemStack itemStack) {
        this(new ParsedItem(itemStack, new HashSet<>(), new HashSet<>(), ""));
    }

    private List<Component> generateLore(String customDescription) {
        List<Component> lore = new ArrayList<>();
        if (customDescription != null && !customDescription.isBlank()) {
            lore.addAll(wrapText(customDescription, TextUtil.DARK_GRAY));
            lore.add(Component.empty());
        }

        if (!availableBiomes.isEmpty()) {
            lore.add(TextUtil.makeText("Resources found in biomes:", TextUtil.AQUA));
            lore.addAll(wrapList(
                    availableBiomes.stream()
                            .map(b -> formatName(b.getKey().value()))
                            .sorted()
                            .toList()
            ));
        }

        if (!availableStructures.isEmpty()) {
            if (!lore.isEmpty()) {
                lore.add(Component.empty());
            }

            lore.add(TextUtil.makeText("Resources found in structures:", TextUtil.AQUA));
            lore.addAll(wrapList(
                    availableStructures.stream()
                            .map(s -> {
                                NamespacedKey key = RegistryAccess.registryAccess()
                                        .getRegistry(RegistryKey.STRUCTURE)
                                        .getKey(s);
                                if (key == null) {
                                    TextUtil.debugText(String.format("Registry Access for structure %s is null", s), Level.SEVERE);
                                    return "";
                                }
                                return formatName(key.getKey());
                            })
                            .sorted()
                            .toList()
            ));
        }

        return lore;
    }

    /**
     * Wraps a normal description into multiple lore lines.
     */
    private static List<Component> wrapText(String text, TextColor color) {
        List<Component> lines = new ArrayList<>();

        for (String paragraph : text.split("\\n")) {
            String[] words = paragraph.trim().split("\\s+");

            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                if (word.isBlank()) continue;

                if (currentLine.length() + word.length() + 1 > MAX_LINE_LENGTH
                        && !currentLine.isEmpty()) {
                    lines.add(TextUtil.makeText(currentLine.toString(), color));
                    currentLine = new StringBuilder();
                }

                if (!currentLine.isEmpty()) {
                    currentLine.append(" ");
                }

                currentLine.append(word);
            }

            if (!currentLine.isEmpty()) {
                lines.add(TextUtil.makeText(currentLine.toString(), color));
            }
        }

        return lines;
    }

    private static List<Component> wrapList(List<String> entries) {
        List<Component> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder(" ");

        for (String entry : entries) {
            String addition = currentLine.length() > 1
                    ? ", " + entry
                    : entry;

            if (currentLine.length() + addition.length() > MAX_LINE_LENGTH
                    && currentLine.length() > 1) {

                lines.add(TextUtil.makeText(currentLine.toString(), TextUtil.GRAY));
                currentLine = new StringBuilder(" " + entry);

            } else {
                currentLine.append(addition);
            }
        }

        if (currentLine.length() > 1) {
            lines.add(TextUtil.makeText(currentLine.toString(), TextUtil.GRAY));
        }

        return lines;
    }

    private static String formatName(String name) {
        String[] words = name.toLowerCase().split("_");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!result.isEmpty()) result.append(" ");

            result.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }

        return result.toString();
    }

    public ItemStack getItem() {
        return itemStack.clone();
    }

    public List<Component> getDescription() {
        return lore;
    }

    public List<Biome> getAvailableBiomes() {
        return availableBiomes;
    }

    public List<Structure> getAvailableStructures() {
        return availableStructures;
    }
}
