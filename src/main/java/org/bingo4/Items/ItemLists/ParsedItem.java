package org.bingo4.Items.ItemLists;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

import static org.bingo4.Items.ItemLists.BingoItemManager.isInBiome;
import static org.bingo4.Items.ItemLists.BingoItemManager.isInStructure;

public record ParsedItem(
        ItemStack itemStack,
        Set<Biome> biomes,
        Set<Structure> structures,
        String customDescription
) {


    public boolean isBiomeBased() {
        return !biomes.isEmpty();
    }

    public Material material() {
        return itemStack.getType();
    }

    public boolean isStructureBased() {
        return !structures.isEmpty();
    }

    public boolean isObtainable(BingoItemManager.WorldScan scan) {
        if (scan == null) return true;

        for (Biome b : biomes)
            if (scan.hasBiome(b)) return true;

        for (Structure s : structures)
            if (scan.hasStructure(s)) return true;

        return biomes.isEmpty() && structures.isEmpty();
    }

    public boolean isAt(Location location) {
        return isBiomeBased()
                ? isInBiome(location, biomes)
                : isInStructure(location, structures);
    }

}