package org.bingo4.Teams;

import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeamUtil {
    private static final Map<String, Team> teams = new HashMap<>();

    public static void createTeam(Player p, Team team) {
        String teamName = p.getName();
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "team add " + teamName);
        teams.put(team.getTeamKey(), team);
    }

    public static void joinTeam(Player team, Player p) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "team modify " + team.getName() + " friendlyFire false");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "team join " + team.getName() + " " + p.getName());
    }

    public static void leaveTeam(Player p) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "team leave " + p.getName());
    }

    public static void disbandTeam(Player teamLeader, Team team) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "team remove " + teamLeader.getName());
        teams.remove(team.getTeamKey());
    }

    public static void clearAllTeams() {
        teams.clear();
    }

    public static void createTeamsForEveryone() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            PlayerData playerData = PlayerUtil.getPlayerData(p);
            if (playerData.getPlayerTeam().getTeam() == null) {
                TextUtil.debugText("Created a brand new team for p");
                playerData.getPlayerTeam().createOrGetTeam();
            }
        }
    }

    public static List<Team> getEveryTeam() {
        return new ArrayList<>(teams.values().stream().toList());
    }

    public static Team getTeam(String teamKey) {
        return teams.get(teamKey);
    }

    public static List<Team> getEveryTeam(boolean activeOnly) {
        List<PlayerData> allPlayingPlayers = PlayerUtil.getAllPlayingPlayers();
        List<Team> allTeams = new ArrayList<>();
        for (PlayerData pD : allPlayingPlayers) {
            Team playerTeam = pD.getPlayerTeam().getTeam();
            if (playerTeam == null) continue;
            if (!allTeams.contains(playerTeam)) {
                if (playerTeam.checkSTATE(Team.STATE_ACTIVE) || !activeOnly) {
                    allTeams.add(playerTeam);
                }
            }
        }
        return allTeams;
    }




}
