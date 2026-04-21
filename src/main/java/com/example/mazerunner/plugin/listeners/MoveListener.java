package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

public class MoveListener implements Listener {

    private final MazeRunnerPlugin plugin;

    public MoveListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (plugin.getGameManager().getState(player) != PlayerState.IN_CAVE) return;

        PointManager pm = plugin.getPointManager();
        if (!pm.hasPoint(PointManager.CAVE_EXIT)) return;

        Location exit = pm.getPoint(PointManager.CAVE_EXIT);
        Location playerLoc = player.getLocation();

        if (isNear(playerLoc, exit, 3.0)) {
            plugin.getGameManager().onCaveExit(player);
        }
    }

    private boolean isNear(Location a, Location b, double radius) {
        if (!a.getWorld().equals(b.getWorld())) return false;
        return a.distance(b) <= radius;
    }
}
