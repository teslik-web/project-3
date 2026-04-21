package ru.mazerunner.plugin.managers;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import ru.mazerunner.plugin.MazeRunnerPlugin;

import java.util.HashMap;
import java.util.Map;

public class PointManager {

    private final MazeRunnerPlugin plugin;
    private final Map<String, Location> points = new HashMap<>();

    public static final String SPAWN          = "spawn";
    public static final String DOOR1          = "door1";
    public static final String DOOR2          = "door2";
    public static final String CHEST_HOUSE    = "chest_house";
    public static final String MAZE_START     = "maze_start";
    public static final String MAZE_END       = "maze_end";
    public static final String CHEST_MAZE     = "chest_maze";
    public static final String CAVE_START     = "cave_start";
    public static final String CAVE_EXIT      = "cave_exit";
    public static final String CAVE_EXIT_PLATE = "cave_exit_plate";
    public static final String VICTORY_ROOM   = "victory_room";
    public static final String CHEST_VICTORY  = "chest_victory";

    public static final String[] ALL_POINTS = {
        SPAWN, DOOR1, DOOR2, CHEST_HOUSE,
        MAZE_START, MAZE_END, CHEST_MAZE,
        CAVE_START, CAVE_EXIT_PLATE,
        VICTORY_ROOM, CHEST_VICTORY
    };

    public PointManager(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
        loadPoints();
    }

    private void loadPoints() {
        FileConfiguration config = plugin.getConfig();
        ConfigurationSection section = config.getConfigurationSection("points");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            Location loc = section.getLocation(key);
            if (loc != null) points.put(key, loc);
        }
        plugin.getLogger().info("[MazeRunner] Загружено точек: " + points.size());
    }

    public void savePoint(String name, Location location) {
        points.put(name, location);
        plugin.getConfig().set("points." + name, location);
        plugin.saveConfig();
    }

    public Location getPoint(String name) {
        return points.get(name);
    }

    public boolean hasPoint(String name) {
        return points.containsKey(name) && points.get(name) != null;
    }

    public boolean isValidPointName(String name) {
        for (String p : ALL_POINTS) if (p.equalsIgnoreCase(name)) return true;
        return false;
    }

    public boolean isNear(String pointName, Location location, double distance) {
        Location point = getPoint(pointName);
        if (point == null) return false;
        if (!point.getWorld().equals(location.getWorld())) return false;
        return point.distance(location) <= distance;
    }
}
