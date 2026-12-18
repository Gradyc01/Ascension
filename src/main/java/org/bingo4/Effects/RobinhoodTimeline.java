package org.bingo4.Effects;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Items.ItemList;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class RobinhoodTimeline {
    private final int seconds;
    private final PlayerData attacker;
    private boolean canFireShot;
    public RobinhoodTimeline(PlayerData attacker, int seconds) {
        this.attacker = attacker;
        this.seconds = seconds;
        start();
    }

    private void start() {
        canFireShot = true;
        loop();
    }

    private void loop() {
        Component name = TextUtil.makeText(ItemList.ROBINHOOD.item().getDisplayName(), TextUtil.AQUA);
        Player player = attacker.getPlayer();
        new BukkitRunnable() {
            int timer = seconds;
            public void run() {
                if (!attacker.checkState(PlayerData.STATE_ALIVE) || !canFireShot) {
                    canceled();
                    cancel();
                    return;
                }
                if (timer <= 0) {
                    stop();
                    canceled();
                    cancel();
                    return;
                }
                Component fullActionBar = name.append(TextUtil.makeText(" (" + TextUtil.formatTime(timer) + "s)"));
                TextUtil.sendActionBar(player, fullActionBar, 30);
                float pitch = 0.7f + (0.1f * (seconds - timer));

                player.playSound(
                        player.getLocation(),
                        Sound.BLOCK_NOTE_BLOCK_HAT,
                        0.6f,
                        pitch
                );
                timer--;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 20);
    }

    private void stop() {
        attacker.getPlayer().sendMessage(TextUtil.makeText("Your shot has expired", TextUtil.GRAY));
    }

    private void canceled() {
        canFireShot = false;
    }

    public boolean isCanFireShot(AbstractArrow arrow) {
        return arrow.isCritical() && canFireShot;
    }

    public void shotFired() {
        canceled();
    }
}
