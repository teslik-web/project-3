package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

public class PlayerJoinListener implements Listener {

    private final MazeRunnerPlugin plugin;

    public PlayerJoinListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;

            Location spawn = plugin.getPointManager().getPoint(PointManager.SPAWN);
            if (spawn == null) return;

            plugin.getGameManager().setState(player, PlayerState.NONE);
            plugin.getGameManager().cancelTasks(player.getUniqueId());

            player.teleport(spawn);
            player.sendMessage("");
            player.sendMessage("");
            player.sendMessage("БЕГУЩИЙ В ЛАБИРИНТЕ");
            player.sendMessage("");
            player.sendMessage("Открой сундук и прочитай записку.");
            player.sendMessage("");
        }, 5L);
    }
}
