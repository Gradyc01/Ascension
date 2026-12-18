package org.bingo4.testingCommands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bingo4.Bingo4;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class changeCooldown implements BasicCommand {

    private final Bingo4 ab;

    public changeCooldown() {
        this.ab = Bingo4.getInstance();
    }

    @Override
    public void execute(@NotNull CommandSourceStack commandSourceStack,
                        @NotNull String[] args) {

        if (!(commandSourceStack.getSender() instanceof Player p)) {
            return;
        }

        if (!p.hasPermission("ascensionbingo.command.changeBingoScore")) {
            p.sendMessage("You do not have permission to use this command!");
            return;
        }

        if (args.length != 1) {
            p.sendMessage("Usage: /changeBingoScore <num>");
            return;
        }


        int num = Integer.parseInt(args[0]);

//        if (operation == null) {
//            p.sendMessage("Invalid arguments! Usage: /changeBingoScore <give|take> <index>");
//            return;
//        }

        PlayerData playerData = PlayerUtil.getPlayerData(p);
        if (playerData == null) return;

        for (Ability ability :playerData.getPlayerAbilities().getRegisteredAbilities()) {
            ab.getTimeline().getPlayerCooldowns().adjustCooldown(playerData, ability, -num);
        }
    }

    private int findIndex(String str) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String findOperation(String str) {
        if (str.equalsIgnoreCase("give")) {
            return "give";
        } else if (str.equalsIgnoreCase("take")) {
            return "take";
        }
        return null;
    }


    @Override
    public @NotNull java.util.Collection<String> suggest(
            @NotNull CommandSourceStack commandSourceStack,
            @NotNull String[] args
    ) {
        if (args.length == 1) {
//            return java.util.List.of("give", "take");
        }
        return java.util.List.of();
    }
}