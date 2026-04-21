package com.example.mazerunner;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class MazeRunnerPlugin extends JavaPlugin {

    private static MazeRunnerPlugin instance;

    @Override
    public void onEnable() {
        instance = this;

        getServer().getPluginManager().registerEvents(new GameListener(this), this);

        HouseGenerator.generateHouse();

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.teleport(new Location(Bukkit.getWorld("world"), 0.5, 65, 0.5, -90, 0));
                }
            }
        }.runTaskLater(this, 20L);

        getLogger().info("MazeRunner включён!");
    }

    @Override
    public void onDisable() {
        getLogger().info("MazeRunner выключён.");
    }

    public static MazeRunnerPlugin getInstance() {
        return instance;
    }
}
