package org.bingo4.General.Game;


import org.bingo4.Utility.TextUtil;
import org.bukkit.entity.Player;

public class GameStates {
    public final static int UNLOADED = 0;
    public final static int LOBBY_LOADING = 12;
    public final static int LOBBY_NORMAL = 1;
    public final static int LOBBY_QUEUE = 2;
    public final static int GAME_BEFORE_GRACE = 3;
    public final static int GAME_LOADING = 4;
    public final static int GAME_AFTER_GRACE = 5;
    public final static int GAME_FEAST_LOADING = 6;
    public final static int GAME_FINAL_ASCENSION = 7;
    public final static int GAME_ENDING = 8;
    public final static int GAME_PAUSED = 10;

    public final static int GAME_ASCENSION = 9;
    public final static int GAME_NETHER_OPEN = 11;

    private int currentState;
    private int previousState;

    public GameStates() {
        currentState = UNLOADED;
        previousState = UNLOADED;
    }

    /*Checks whether the game is currently in one of these states
    * Return True if it is, False Otherwise*/
    public boolean checkState(int... state) {
        for (int s : state) {
            if (s == currentState) return true;
        }
        return false;
    }

    public int getCurrentState() {
        return currentState;
    }

    public int getPreviousState() {
        return previousState;
    }

    public void setCurrentState(int newState) {
        previousState = this.currentState;
        this.currentState = newState;
        TextUtil.debugText("Current state: " + currentState + "             Previous State: " + previousState);

    }

    /*Checks if game is in a state where players can not build
    * Returns True if Players can't build
    * Returns False Otherwise*/
    public boolean canNotBuild() {
        return checkState(LOBBY_NORMAL, LOBBY_QUEUE, LOBBY_LOADING, GAME_LOADING, GAME_FEAST_LOADING, GAME_PAUSED);
    }

    /**
     * Checks if game can be started
     * @return true if game can be started
     */
    public boolean canStartGame() {
        return checkState(LOBBY_NORMAL);
    }

    /*Checks if game is in a lobby state
     * Returns True if Yes
     * Returns False Otherwise*/
    public boolean inLobby() {
        return checkState(LOBBY_NORMAL, LOBBY_QUEUE, LOBBY_LOADING);
    }

    /*Check if Game is in a state where players can teleport
     * Returns True if Yes
     * Returns False Otherwise*/
    public boolean canTeleport(Player p) {
        if (checkState(GAME_FINAL_ASCENSION, GAME_AFTER_GRACE, GAME_ASCENSION, GAME_NETHER_OPEN)) {
            return true;
        } else {
            TextUtil.errorMessage(p, "Teleporting is currently unavailable");
            return false;
        }
    }

    /*Check if Game is in Game state
     * Returns True if Yes
     * Returns False Otherwise*/
    public boolean inGame() {
        return checkState(GAME_BEFORE_GRACE, GAME_LOADING, GAME_AFTER_GRACE, GAME_ASCENSION, GAME_FINAL_ASCENSION, GAME_ENDING, GAME_PAUSED, GAME_NETHER_OPEN);
    }

    /*Check if Game should progress abilities
     * Returns True if Yes
     * Returns False Otherwise*/
    public boolean canProgressAbilities() {
        return (inGame() && !checkState(GAME_BEFORE_GRACE, GAME_LOADING, GAME_PAUSED)) || inLobby();
    }

    /*Check if Game is in a state where players can pvp
     * Returns True if Yes
     * Returns False Otherwise*/
    public boolean canNotPVP() {
        return checkState(GAME_BEFORE_GRACE, GAME_LOADING, GAME_ENDING, GAME_FEAST_LOADING, GAME_PAUSED);
    }

    public boolean canDimensionalTravel(Player p) {
        if (checkState(GAME_NETHER_OPEN)) {
            return true;
        } else {
            TextUtil.errorMessage(p, "Dimensional travel is currently disabled");
            return false;
        }
    }

    /*Check if Game is in a state where players can not drop items
     * Returns True if Yes
     * Returns False Otherwise*/
    public boolean canNotDropItems() {
        return checkState(LOBBY_NORMAL, LOBBY_QUEUE, LOBBY_LOADING);
    }
}
