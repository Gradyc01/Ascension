package org.bingo4.Mobs;

import net.kyori.adventure.text.Component;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class MapArrow extends ItemDisplay {
    public MapArrow(Location location, ItemStack itemStack, PlayerData playerData, Component title) {
        super(location, itemStack, new ArrayList<>(List.of(playerData)));
        Transformation t = ((org.bukkit.entity.ItemDisplay) this.getBukkitEntity()).getTransformation();
        t.getScale().set(0.10);
        ((org.bukkit.entity.ItemDisplay) this.getBukkitEntity()).setTransformation(t);
        setCustomName(io.papermc.paper.adventure.PaperAdventure.asVanilla(title));
    }

    public MapArrow(Location location, PlayerData playerData, Component title) {
        this(location, new ItemStack(Material.RED_STAINED_GLASS), playerData, title);
    }


}
