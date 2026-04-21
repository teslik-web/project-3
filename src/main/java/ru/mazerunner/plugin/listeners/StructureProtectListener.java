package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;

public class StructureProtectListener implements Listener {

    private final MazeRunnerPlugin plugin;

    private static final int PROTECT_MIN_X = -20;
    private static final int PROTECT_MAX_X = 500;
    private static final int PROTECT_MIN_Y = 40;
    private static final int PROTECT_MAX_Y = 130;
    private static final int PROTECT_MIN_Z = -20;
    private static final int PROTECT_MAX_Z = 200;

    public StructureProtectListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (inProtectedZone(event.getBlock().getLocation())) {
            event.blockList().clear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (inProtectedZone(event.getLocation())) {
            event.blockList().clear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockIgnite(BlockIgniteEvent event) {
        if (inProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBurn(BlockBurnEvent event) {
        if (inProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent event) {
        if (inProtectedZone(event.getBlock().getLocation())) {
            if (!event.getPlayer().hasPermission("mazerunner.setup")) {
                event.setCancelled(true);
                event.getPlayer().sendMessage("[Лабиринт] Здесь нельзя ломать блоки.");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (inProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    private boolean inProtectedZone(Location loc) {
        if (loc == null) return false;
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        return x >= PROTECT_MIN_X && x <= PROTECT_MAX_X
            && y >= PROTECT_MIN_Y && y <= PROTECT_MAX_Y
            && z >= PROTECT_MIN_Z && z <= PROTECT_MAX_Z;
    }
}
