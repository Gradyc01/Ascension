package org.bingo4.Utility;


import net.kyori.adventure.text.TranslatableComponent;
import org.bingo4.Bingo4;
import org.bingo4.testingCommands.Debugger;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jline.utils.Log;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TextUtil {
    public static TextColor YELLOW = TextColor.color(255, 255, 0);
    public static TextColor GOLD = TextColor.color(0xFF, 0xAA, 0);
    public static TextColor GRAY = TextColor.color(0xAA, 0xAA, 0xAA);
    public static TextColor DARK_GRAY = TextColor.color(0x77, 0x77, 0x77);
    public static TextColor BLUE = TextColor.color(0x55, 0x55, 0xFF);
    public static TextColor AQUA = TextColor.color(0x00, 0xFF, 0xFF);
    public static TextColor RED = TextColor.color(0xFF, 0x55, 0x55);
    public static TextColor DARK_RED = TextColor.color(0xFF, 0x00, 0x00);
    public static TextColor BLACK = TextColor.color(0x22, 0x22, 0x22);
    public static TextColor DARK_GREEN = TextColor.color(0x00, 0xAA, 0x00);
    public static TextColor DARK_PURPLE = TextColor.color(0xAA, 0x00, 0xAA);
    public static TextColor PINK = TextColor.color(0xFF, 0x55, 0xFF);
    public static TextColor GREEN = TextColor.color(0x55, 0xFF, 0x55);
    public static TextColor WHITE = TextColor.color(0xFF, 0xFF, 0xFF);
    public static TextColor ORANGE = TextColor.color(0xFF, 0xA5, 0x00);
    public static Component topBorder(TextColor color) {
        Component text =  Component.text("=====================================================\n").color(color);
        text = text.decoration(TextDecoration.ITALIC, false);
        return text;
    }

    public static Component bottomBorder(TextColor color) {
        Component text =  Component.text("\n=====================================================").color(color);
        text = text.decoration(TextDecoration.ITALIC, false);
        return text;
    }

    public static Title makeTitle(Component title, Component subtitle, double secFadeIn, double secStay, double secFadeOut) {
        Duration fadeIn = Duration.ofMillis((long) (secFadeIn * 1000));
        Duration stay = Duration.ofMillis((long) (secStay * 1000));
        Duration fadeOut = Duration.ofMillis((long) (secFadeOut * 1000));

        Title.Times times = Title.Times.times(fadeIn, stay, fadeOut);
        return Title.title(title, subtitle, times);
    }

    public static Title makeTitle(Component title, double secFadeIn, double secStay, double secFadeOut) {
        return makeTitle(title, TextUtil.makeText(""), secFadeIn, secStay, secFadeOut);
    }

    public static Component makeText(String text) {
        return makeText(text, TextUtil.WHITE, false, false);
    }

    public static Component makeText(String text, TextColor color) {
        return makeText(text, color, false, false);
    }

    public static Component makeText(String text, TextColor color, Boolean bold, Boolean italic) {
        Component str = Component.text(text, color);
        str = str.decoration(TextDecoration.BOLD, bold);
        str = str.decoration(TextDecoration.ITALIC, italic);
        return str;
    }

    public static Component emptyText() {
        return makeText("");
    }

    public static void broadcastTitle(Title title) {
        broadcastTitle(title, new ArrayList<>(Bukkit.getOnlinePlayers()));
    }

    public static void broadcastTitle(Title title, List<Player> players) {
        for (Player p: players) {
            p.showTitle(title);
        }
    }


    public static void broadcastMessage(Component text) {
        Audience.audience(Bukkit.getOnlinePlayers()).sendMessage(text);
    }

    public static void broadcastMessage(Component text, List<Player> players) {
        Audience.audience(players).sendMessage(text);
    }

    public static String toRomanNumeral(int num) {
        int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] numerals = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < values.length; i++) {
            while (num >= values[i]) {
                result.append(numerals[i]);
                num -= values[i];
            }
        }

        return result.toString();
    }

    public static String toRomanNumeral(String num) {
        return toRomanNumeral(Integer.parseInt(num));
    }

    public static void sendActionBar(List<Player> players, Component message, int ticks) {
        for (Player p: players) {
            TextUtil.sendActionBar(p, message, ticks);
        }
    }

    public static void sendActionBar(Player player, Component message, int ticks) {
        // Duration is in ticks; 20 ticks = 1 second
        int interval = 20; // Send message every second to ensure it's displayed
        int repetitions = ticks / interval;

        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count >= repetitions || !player.isOnline()) {
                    cancel(); // Stop when the duration ends or player logs out
                    return;
                }
                player.sendActionBar(message); // Send the action bar message
                count++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, interval); // Schedule to run every second
    }

    public static void errorMessage(Player p, String msg) {
        p.sendMessage(makeText(msg, RED));
        SoundUtil.playErrorSoundEffect(p);
    }

    public static Component rightClickText() {
        return TextUtil.makeText(" [Right Click]", TextUtil.GRAY);
    }

    public static Component applyText() {
        return TextUtil.makeText(" [Apply]", TextUtil.GRAY);
    }

    public static Component clickText() {
        return TextUtil.makeText(" [Click]", TextUtil.GRAY);
    }

    public static void debugText(String text) {
        debugText(text, Level.INFO);
    }

    public static void debugText(String text, Level level) {
        if (Debugger.getDebugger() || level.equals(Level.SEVERE)) {
            TextColor color = switch (level.getName().toUpperCase()) {
                case "FINEST", "FINE" -> TextUtil.DARK_GRAY;
                case "INFO" -> TextUtil.GRAY;
                case "WARNING" -> TextUtil.RED;
                case "SEVERE" -> TextUtil.DARK_RED;
                default -> TextUtil.WHITE;
            };
            Bukkit.getServer().broadcast(TextUtil.makeText(String.format("[Debug: %s] %s", level.getName(), text), color));
        }
        Logger logger = Bingo4.getInstance().getLogger();
        logger.log(level, text);
    }

    public static String getItemNameString(ItemStack item) {
        return getItemNameString(item, true);
    }

    public static String getItemNameString(ItemStack item, boolean removeItemTags) {
        String displayName = getComponentString(item.displayName(), removeItemTags);
        return displayName.substring(1, displayName.length() - 1);
    }

    public static String getComponentString(Component text) {
        return getComponentString(text, false);
    }

    public static String getComponentString(Component text, boolean removeTags) {
        String displayName = PlainTextComponentSerializer.plainText().serialize(text);
        if (removeTags) {
            List<Component> textComponents = List.of(rightClickText(), applyText(), clickText());
            for (Component component : textComponents) {
                displayName = displayName.replace(getComponentString(component), "");
            }
        }
        return displayName;
    }

    public static Component displayNameNoBrackets(ItemStack item) {
        Component display = item.displayName();

        if (display instanceof TranslatableComponent tc
                && tc.key().equals("chat.square_brackets")
                && !tc.arguments().isEmpty()) {

            Component inner = tc.arguments().getFirst().asComponent();

            return Component.empty()
                    .style(tc.style())
                    .append(inner);
        }

        return display;
    }

    public static String formatLocation(Location location) {
        return "(" + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ() + ")";
    }

    public static String formatTime(int totalSeconds) {
        if (totalSeconds < 0) throw new IllegalArgumentException("Seconds cannot be negative.");

        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%02d:%02d", minutes, seconds);
        }
    }

    public static List<Component> parseLore(String text, List<TextColor> colors) {
        return parseLore(text, 40, colors.toArray(new TextColor[0]));
    }

    public static List<Component> parseLore(String text, TextColor... colors) {
        return parseLore(text, 40, colors);
    }

    /**
     * Parses a string into wrapped lore lines.
     *
     * Supported markup:
     *   <b> ... </b>   bold
     *   <i> ... </i>   italic
     *   %c             switches to the next color in the colors array (in order)
     *   \n             forced line break
     *
     * Color stays active until the next %c. If there are more %c than colors,
     * extra ones reset to DEFAULT_LORE_COLOR. Tags don't count toward width.
     * Words are never split; a word longer than maxWidth gets its own line.
     *
     * @param text     the markup string
     * @param maxWidth max visible characters per line
     * @param colors   colors consumed in order by each %c
     */
    public static List<Component> parseLore(String text, int maxWidth, TextColor... colors) {
        LoreBuilder builder = new LoreBuilder(maxWidth);
        int colorIndex = 0;

        for (int i = 0; i < text.length(); ) {
            if (text.startsWith("<b>", i)) {
                builder.setBold(true);
                i += 3;
            } else if (text.startsWith("</b>", i)) {
                builder.setBold(false);
                i += 4;
            } else if (text.startsWith("<\\b>", i)) { // tolerate the <\b> spelling
                builder.setBold(false);
                i += 4;
            } else if (text.startsWith("<i>", i)) {
                builder.setItalic(true);
                i += 3;
            } else if (text.startsWith("</i>", i)) {
                builder.setItalic(false);
                i += 4;
            } else if (text.startsWith("<\\i>", i)) {
                builder.setItalic(false);
                i += 4;
            } else if (text.startsWith("%c", i)) {
                builder.setColor(colorIndex < colors.length ? colors[colorIndex++] : DARK_PURPLE);
                i += 2;
            } else {
                char c = text.charAt(i);
                if (c == '\n') {
                    builder.forceNewLine();
                } else if (c == ' ') {
                    builder.endWord();
                } else {
                    builder.append(c);
                }
                i++;
            }
        }
        return builder.finish();
    }

    private record LorePiece(String text, boolean bold, boolean italic, TextColor color) {
        Component toComponent() {
            return Component.text(text, color)
                    .decoration(TextDecoration.BOLD, bold)
                    .decoration(TextDecoration.ITALIC, italic);
        }
    }

    private static class LoreBuilder {
        private final int maxWidth;
        private final List<Component> lines = new ArrayList<>();
        private final List<LorePiece> line = new ArrayList<>();
        private final List<LorePiece> word = new ArrayList<>();
        private final StringBuilder buf = new StringBuilder();
        private int lineLen = 0;
        private int wordLen = 0;

        private boolean bold = false;
        private boolean italic = false;
        private TextColor color = DARK_PURPLE;

        LoreBuilder(int maxWidth) {
            this.maxWidth = maxWidth;
        }

        void setBold(boolean value)       { flushBuf(); bold = value; }
        void setItalic(boolean value)     { flushBuf(); italic = value; }
        void setColor(TextColor value)    { flushBuf(); color = value; }
        void append(char c)               { buf.append(c); }

        private void flushBuf() {
            if (buf.isEmpty()) return;
            word.add(new LorePiece(buf.toString(), bold, italic, color));
            wordLen += buf.length();
            buf.setLength(0);
        }

        void endWord() {
            flushBuf();
            if (word.isEmpty()) return;

            if (lineLen > 0) {
                if (lineLen + 1 + wordLen > maxWidth) {
                    newLine();
                } else {
                    line.add(new LorePiece(" ", bold, italic, color));
                    lineLen++;
                }
            }
            line.addAll(word);
            lineLen += wordLen;
            word.clear();
            wordLen = 0;
        }

        void forceNewLine() {
            endWord();
            newLine();
        }

        private void newLine() {
            Component out = Component.empty().decoration(TextDecoration.ITALIC, false);
            for (LorePiece piece : line) {
                out = out.append(piece.toComponent());
            }
            lines.add(out);
            line.clear();
            lineLen = 0;
        }

        List<Component> finish() {
            endWord();
            if (!line.isEmpty()) newLine();
            return lines;
        }
    }

}
