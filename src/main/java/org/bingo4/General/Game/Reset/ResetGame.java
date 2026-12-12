package org.bingo4.General.Game.Reset;

import org.bingo4.General.Game.GameLauncher;
import org.bingo4.General.Game.GameSequences;
import org.bingo4.General.Game.GameStates;
import org.bingo4.General.Game.Load.Sequences.*;
import org.bingo4.General.Game.Relaunch.Sequences.UnloadWorld;
import org.bingo4.General.Game.Reset.Sequences.*;
import org.bingo4.General.Game.Start.Sequences.SetWorldBorder;
import org.bingo4.Persistence.SettingsWriter;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public class ResetGame extends GameLauncher {

    private final boolean saveStats;
    private final boolean rebuild;
    private final Location spawnLocation;
    private final long seed;
    public ResetGame(boolean saveStats, Location rebuildSpot, long seed) {
        super();
        this.saveStats = saveStats;
        this.rebuild = true;
        this.seed = seed;
        this.spawnLocation = rebuildSpot;
        start();
    }

    public ResetGame(boolean saveStats) {
        super();
        this.saveStats = saveStats;
        this.rebuild = false;
        this.spawnLocation = null;
        this.seed = -100;
        start();
    }

    public ResetGame() {
        this(false);
    }
    @Override
    protected List<GameSequences> initSequence() {
        List<World> worlds = new ArrayList<>();
        boolean reLocationCheck = true;
        if (!plugin.getWorld().getName().equals("world")) {
            worlds.add(plugin.getWorld());
            worlds.add(plugin.getAnchorWorld().getWorld());
            reLocationCheck = plugin.getWorld().getSeed() != seed;
//            worlds.add(plugin.getNether());
        }

        List<GameSequences> sequences = new ArrayList<>(List.of(
                new ResetBackpacks(),
                new ReloadLobby(),
                new ResetTeams(),
                new ResetPlayers(),
                new SetWorldBorder(29999984),
                new LoadGameRules()
        ));
        if (saveStats) {
            //Order is reversed
            sequences.addFirst(new UploadPlayerStats());
            sequences.addFirst(new SaveGameStatistics());
            sequences.addFirst(new DownloadPlayerStats());
        }
        if (rebuild) {
            List<GameSequences> buildSequences = new ArrayList<>(List.of(
                    new BuildWorlds(spawnLocation, seed),
                    new SetSpawn(spawnLocation),
                    new CenterSettingsConfigurations(),
                    new BuildPlatform(),
                    new SetBingoData()
            ));
            if (reLocationCheck) buildSequences.add(new CallLocationCheck());
            sequences.addAll(0, buildSequences);
            sequences.addAll(List.of(
                    new UnloadWorld(worlds),
                    new DeleteUnusedWorlds()
            ));
        }
        return sequences;
    }

    @Override
    protected boolean canStart() {
        plugin.getGameState().setCurrentState(GameStates.LOBBY_LOADING);

//        plugin.getSettingsUI().getSettings().getTimeline().resetTimeline();//TODO: Temporarily put this line in ResetBackpacks
        return true;
    }

    @Override
    protected void end() {
        TextUtil.debugText("Game has been Reset!");
        plugin.getGameState().setCurrentState(GameStates.LOBBY_NORMAL);

        SettingsWriter writer = new SettingsWriter();
        try {
            writer.open();
        } catch (Exception e) {
            TextUtil.debugText("Failed to open file" + e.getMessage());

        }
        writer.write();
        writer.close();
    }
}
