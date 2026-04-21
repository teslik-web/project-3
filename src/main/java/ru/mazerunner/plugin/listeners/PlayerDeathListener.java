package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerDeathListener implements Listener {

    private final MazeRunnerPlugin plugin;
    private final Set<UUID> respawnToHouse = new HashSet<>();

    public PlayerDeathListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PlayerState state = plugin.getGameManager().getState(player);

        if (state == PlayerState.IN_MAZE || state == PlayerState.IN_CAVE
                || state == PlayerState.IN_HOUSE) {

            event.setKeepInventory(true);
            event.setKeepLevel(true);
            event.getDrops().clear();
            event.setDeathMessage(null);

            respawnToHouse.add(player.getUniqueId());

            plugin.getGameManager().setState(player, PlayerState.IN_HOUSE);
            plugin.getGameManager().cancelTasks(player.getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if (!respawnToHouse.remove(player.getUniqueId())) return;

        Location spawn = plugin.getPointManager().getPoint(PointManager.SPAWN);
        if (spawn == null) return;

        event.setRespawnLocation(spawn);

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            player.sendMessage("");
            player.sendMessage("[Лабиринт] Вы погибли, но испытание продолжается.");
            player.sendMessage("Откройте сундук и выберите дверь заново.");
            player.sendMessage("Вторая дверь — выйти из испытания.");
            player.sendMessage("");
        }, 2L);
    }
}
