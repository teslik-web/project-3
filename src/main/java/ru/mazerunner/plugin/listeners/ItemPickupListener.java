package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

public class ItemPickupListener implements Listener {

    private final MazeRunnerPlugin plugin;

    public ItemPickupListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (plugin.getGameManager().getState(player) != PlayerState.IN_MAZE) return;

        if (event.getInventory().getType() != InventoryType.CHEST) return;

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() != Material.DIAMOND) return;

        PointManager pm = plugin.getPointManager();
        if (!pm.hasPoint(PointManager.CHEST_MAZE)) return;

        Location chestLoc = pm.getPoint(PointManager.CHEST_MAZE);
        if (!isNear(player.getLocation(), chestLoc)) return;

        if (!plugin.getGameManager().hasTakenMazeDiamond(player)) {
            // Запускаем событие взятия алмаза
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                plugin.getGameManager().onMazeDiamondTaken(player);
            }, 1L);
        }
    }

    @EventHandler
    public void onPickupItem(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        Item item = event.getItem();

        if (plugin.getGameManager().getState(player) != PlayerState.IN_MAZE) return;
        if (item.getItemStack().getType() != Material.DIAMOND) return;
        if (plugin.getGameManager().hasTakenMazeDiamond(player)) return;

        PointManager pm = plugin.getPointManager();
        if (!pm.hasPoint(PointManager.CHEST_MAZE)) return;
        if (!isNear(player.getLocation(), pm.getPoint(PointManager.CHEST_MAZE))) return;

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getGameManager().onMazeDiamondTaken(player);
        }, 1L);
    }

    private boolean isNear(Location a, Location b) {
        if (!a.getWorld().equals(b.getWorld())) return false;
        return a.distance(b) <= 5.0;
    }
}
