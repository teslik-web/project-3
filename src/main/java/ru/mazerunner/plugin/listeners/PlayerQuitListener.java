package ru.mazerunner.plugin.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;

public class PlayerQuitListener implements Listener {

    private final MazeRunnerPlugin plugin;

    public PlayerQuitListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getGameManager().onPlayerQuit(player);
    }
}
