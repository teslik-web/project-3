package ru.mazerunner.plugin.listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

import java.util.Arrays;
import java.util.List;

public class TrapPressurePlateListener implements Listener {

    private final MazeRunnerPlugin plugin;

    private static final List<Material> PLATES = Arrays.asList(
        Material.STONE_PRESSURE_PLATE,
        Material.OAK_PRESSURE_PLATE,
        Material.SPRUCE_PRESSURE_PLATE,
        Material.BIRCH_PRESSURE_PLATE,
        Material.JUNGLE_PRESSURE_PLATE,
        Material.ACACIA_PRESSURE_PLATE,
        Material.DARK_OAK_PRESSURE_PLATE
    );

    public TrapPressurePlateListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPressurePlate(PlayerInteractEvent event) {
        if (event.getAction() != Action.PHYSICAL) return;
        if (event.getClickedBlock() == null) return;
        if (!PLATES.contains(event.getClickedBlock().getType())) return;

        Player player = event.getPlayer();
        PlayerState state = plugin.getGameManager().getState(player);

        if (state == PlayerState.IN_MAZE) {
            plugin.getGameManager().triggerTrap(player);
            return;
        }

        if (state == PlayerState.IN_CAVE) {
            PointManager pm = plugin.getPointManager();
            if (pm.hasPoint(PointManager.CAVE_EXIT_PLATE)) {
                org.bukkit.Location plateLoc = pm.getPoint(PointManager.CAVE_EXIT_PLATE);
                org.bukkit.Location blockLoc = event.getClickedBlock().getLocation();
                if (plateLoc.getWorld().equals(blockLoc.getWorld())
                    && Math.abs(plateLoc.getBlockX() - blockLoc.getBlockX()) <= 1
                    && Math.abs(plateLoc.getBlockY() - blockLoc.getBlockY()) <= 1
                    && Math.abs(plateLoc.getBlockZ() - blockLoc.getBlockZ()) <= 1) {
                    plugin.getGameManager().onCaveExitPlate(player);
                }
            }
        }
    }
}
