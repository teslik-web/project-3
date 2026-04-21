package ru.mazerunner.plugin.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import ru.mazerunner.plugin.MazeRunnerPlugin;

public class MoveListener implements Listener {

    private final MazeRunnerPlugin plugin;

    public MoveListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
    }
}
