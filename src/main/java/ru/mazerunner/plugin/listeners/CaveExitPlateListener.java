package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

public class CaveExitPlateListener implements Listener {

    private final MazeRunnerPlugin plugin;

    public CaveExitPlateListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPressurePlate(PlayerInteractEvent event) {
        if (event.getAction() != Action.PHYSICAL) return;
        if (event.getClickedBlock() == null) return;

        Material type = event.getClickedBlock().getType();
        if (type != Material.STONE_PRESSURE_PLATE
                && type != Material.OAK_PRESSURE_PLATE) return;

        Player player = event.getPlayer();
        if (plugin.getGameManager().getState(player) != PlayerState.IN_CAVE) return;

        Location plateLoc = plugin.getPointManager().getPoint(PointManager.CAVE_EXIT_PLATE);
        if (plateLoc == null) return;

        Location blockLoc = event.getClickedBlock().getLocation();
        if (!blockLoc.getWorld().equals(plateLoc.getWorld())) return;

        if (plateLoc.distance(blockLoc) <= 1.5) {
            plugin.getGameManager().onCaveExitPlate(player);
        }
    }
}
