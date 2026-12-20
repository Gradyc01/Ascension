package org.bingo4.Player.Data.Scoreboards;

import org.bingo4.Bingo4;
import org.bingo4.General.Game.GameStates;
import org.bingo4.General.Queue.Queue;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import net.kyori.adventure.text.Component;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.scoreboard.Objective;
import org.w3c.dom.Text;

import java.util.List;

public class LobbyBoard extends Boards {
    public LobbyBoard(Objective board, PlayerData playerData) {
        super(board, playerData);
    }

    @Override
    public void makeBoard() {
        blankBoard(board, 0, 14);

        editLine(board, 13, TextUtil.makeText("  Game Type:", TextUtil.GOLD, true, false));



//        editLine(board, 0, TextUtil.makeText("Discord: zAhJTXbFeB", TextUtil.YELLOW));
        editLine(board, 0, TextUtil.makeText("discord.gg/zAhJTXbFeB", TextUtil.YELLOW));
        update();
    }

    @Override
    public void update() {
        String name = Bingo4.getInstance().getSettingsUI().getSettings().getName();
        editLine(board, 12, TextUtil.makeText("      " + name, TextUtil.YELLOW));
        displayQueueTime();
        editLine(board, 7, TextUtil.makeText("  Selected: ", TextUtil.GOLD, true, false));
        editLine(board, 6, TextUtil.makeText("      " + getPlayerData().getPlayerKits().getCurrentlySelectedKit().getDisplayName(), TextUtil.YELLOW));
        editLine(board, 4, TextUtil.makeText( "  Your Team", TextUtil.GREEN, true, false));
        displayTeamMembers(board, 3);
    }

    public void updateCooldowns() {
        PlayerData playerData = getPlayerData();
        if (!playerData.checkState(1)) return;
        List<Ability> abilities = playerData.getPlayerAbilities().getAbilitiesOnCooldown();
        for (int i = 4; i >= 2; i--) {
            if (abilities.isEmpty()) {
                editLine(board, i, TextUtil.emptyText());
            } else {
                Ability ability = abilities.removeFirst();
                editLine(board, i, TextUtil.makeText("  " +ability.getDisplayName())
                        .append(TextUtil.makeText(" "))
                        .append(TextUtil.makeText(String.format("(%.1f%%)",
                                playerData.getPlayerAbilities().getCooldownPercentage(ability)), TextUtil.RED)));
            }
        }
    }

    public void displayQueueTime() {
        if (Bingo4.getInstance().getGameState().checkState(GameStates.LOBBY_QUEUE)) {
            editLine(board, 11, TextUtil.makeText(""));
            int time = Queue.getInstance().getTimer();
            String minutes = time/60 + "";
            String seconds = time%60 <= 9 ? "0" + time%60 : time%60 + "";
            Component queueText = TextUtil.makeText("  Queue   ", TextUtil.BLUE, true, false);
            Component timeText = TextUtil.makeText("(" + minutes + ":" + seconds + ")");
            editLine(board, 10, queueText.append(timeText));

            Pair<Integer, Integer> playerNumbers = Queue.getInstance().getPlayerQueueNumbers();
            editLine(board, 9, TextUtil.makeText("    " + playerNumbers.getLeft() + "/" + playerNumbers.getRight() + " Ready" , TextUtil.GREEN));

        } else {
            editLine(board, 10, TextUtil.makeText("To add players use ", TextUtil.WHITE));
//            editLine(board, 10, TextUtil.makeText(" your party use", TextUtil.WHITE));
            Component commandPart1 = TextUtil.makeText("/party invite ", TextUtil.WHITE);
            Component commandPart2 = TextUtil.makeText("<name>", TextUtil.YELLOW);
            editLine(board, 9, commandPart1.append(commandPart2));
        }
    }

}
