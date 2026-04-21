package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.block.Block;
import org.bukkit.Material;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

import java.util.Arrays;
import java.util.List;

public class DoorListener implements Listener {

    private final MazeRunnerPlugin plugin;

    private static final List<Material> DOOR_TYPES = Arrays.asList(
        Material.OAK_DOOR, Material.SPRUCE_DOOR, Material.BIRCH_DOOR,
        Material.JUNGLE_DOOR, Material.ACACIA_DOOR, Material.DARK_OAK_DOOR,
        Material.CRIMSON_DOOR, Material.WARPED_DOOR,
        Material.OAK_TRAPDOOR, Material.SPRUCE_TRAPDOOR, Material.BIRCH_TRAPDOOR,
        Material.IRON_DOOR
    );

    public DoorListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDoorInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;
        if (!DOOR_TYPES.contains(event.getClickedBlock().getType())) return;

        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        Location blockLoc = block.getLocation();

        PointManager pm = plugin.getPointManager();

        boolean nearDoor1 = pm.hasPoint(PointManager.DOOR1) &&
            isNear(blockLoc, pm.getPoint(PointManager.DOOR1));
        boolean nearDoor2 = pm.hasPoint(PointManager.DOOR2) &&
            isNear(blockLoc, pm.getPoint(PointManager.DOOR2));

        if (!nearDoor1 && !nearDoor2) return;

        PlayerState state = plugin.getGameManager().getState(player);

        if (nearDoor1) {
            onDoor1(player, state);
        } else {
            onDoor2(player, state);
        }
    }

    private void onDoor1(Player player, PlayerState state) {
        if (state == PlayerState.IN_HOUSE || state == PlayerState.NONE) {
            player.sendMessage("");
            player.sendMessage("[Лабиринт] Вы выбрали первую дверь. Игра начинается!");
            player.sendMessage("");
            player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_AMBIENT, 0.5f, 1.5f);

            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                plugin.getGameManager().startMaze(player);
            }, 40L);
        } else if (state == PlayerState.IN_MAZE) {
            player.sendMessage("[Лабиринт] Вы уже в лабиринте!");
        } else {
            player.sendMessage("[Лабиринт] Эта дверь вам сейчас недоступна.");
        }
    }

    private void onDoor2(Player player, PlayerState state) {
        if (state == PlayerState.IN_HOUSE || state == PlayerState.NONE) {
            player.sendMessage("");
            player.sendMessage("[Лабиринт] Вы выбрали вторую дверь. Удачи вам в путешествии.");
            player.sendMessage("[Лабиринт] Если передумаете — загляните в сундук снова.");
            player.sendMessage("");
            player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_DOOR_OPEN, 1.0f, 1.0f);
            plugin.getGameManager().setState(player, PlayerState.NONE);
        } else {
            player.sendMessage("[Лабиринт] Эта дверь вам сейчас недоступна.");
        }
    }

    private boolean isNear(Location a, Location b) {
        if (!a.getWorld().equals(b.getWorld())) return false;
        return a.distance(b) <= 2.5;
    }
}
