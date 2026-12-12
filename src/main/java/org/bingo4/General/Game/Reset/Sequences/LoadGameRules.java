package org.bingo4.General.Game.Reset.Sequences;

import org.bingo4.Bingo4;
import org.bingo4.General.Game.GameLauncher;
import org.bingo4.General.Game.GameSequences;
import org.bukkit.GameRule;
import org.bukkit.GameRules;
import org.bukkit.World;

import static org.bingo4.General.Game.Reset.Sequences.LoadGameRules.loadGameRules;

public class LoadGameRules extends GameSequences {
    @Override
    public void run(GameLauncher game) {
        loadGameRules(plugin.getSpawnWorld());
        plugin.getSpawnWorld().setGameRule(GameRules.SPAWN_MOBS, false);
        loadGameRules(plugin.getWorld());
        plugin.getWorld().setGameRule(GameRules.ADVANCE_TIME, false);
        plugin.getWorld().setTime(1000);
        loadGameRules(plugin.getNether());
        loadGameRules(plugin.getAnchorWorld().getWorld());
        plugin.getAnchorWorld().getWorld().setGameRule(GameRules.SPAWN_MOBS, false);
        game.callback();
    }

    public static void loadGameRules(World world) {
        world.setGameRule(GameRules.RESPAWN_RADIUS, 0);
        world.setGameRule(GameRules.KEEP_INVENTORY, true);
        world.setGameRule(GameRules.IMMEDIATE_RESPAWN, true);
//        world.setGameRule(GameRules.NATURAL_HEALTH_REGENERATION, false);
        // world.setGameRule(GameRule.COMMAND_BLOCK_OUTPUT, true);
        world.setGameRule(GameRules.SPAWN_PHANTOMS, false);
        world.setGameRule(GameRules.LOCATOR_BAR,true); //TODO: False For Now
        world.setGameRule(GameRules.ADVANCE_WEATHER, false);
    }

}
