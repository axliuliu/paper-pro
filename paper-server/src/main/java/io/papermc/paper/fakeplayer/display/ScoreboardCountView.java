package io.papermc.paper.fakeplayer.display;

import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

/**
 * Sidebar scoreboard view for the real-player online count.
 */
public final class ScoreboardCountView {

    private Objective objective;

    public void init(Scoreboard scoreboard) {
        objective = scoreboard.registerNewObjective(
                "player-count",
                "dummy",
                Component.text("服务器信息")
        );
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
    }

    public void render(int online, int max) {
        if (objective == null) {
            return;
        }
        String entry = "在线 " + online + "/" + max;
        objective.getScore(entry).setScore(0);
    }

    public void shutdown() {
        if (objective != null) {
            objective.unregister();
            objective = null;
        }
    }
}
