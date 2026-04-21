package ru.mazerunner.plugin.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

public class ChestInteractListener implements Listener {

    private final MazeRunnerPlugin plugin;

    public ChestInteractListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChestOpen(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;
        if (event.getClickedBlock().getType() != Material.CHEST) return;

        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        Location blockLoc = block.getLocation();

        PointManager pm = plugin.getPointManager();

        if (pm.hasPoint(PointManager.CHEST_HOUSE) && isNear(blockLoc, pm.getPoint(PointManager.CHEST_HOUSE))) {
            onHouseChestOpen(player, block);
        }
        else if (pm.hasPoint(PointManager.CHEST_MAZE) && isNear(blockLoc, pm.getPoint(PointManager.CHEST_MAZE))) {
            onMazeChestOpen(player, block);
        }
    }

    private void onHouseChestOpen(Player player, Block block) {
        PlayerState state = plugin.getGameManager().getState(player);

        if (state == PlayerState.NONE || state == PlayerState.IN_HOUSE) {
            Chest chest = (Chest) block.getState();
            if (chest.getInventory().isEmpty()) {
                chest.getInventory().setItem(4, createNote());
                player.sendMessage("[Лабиринт] Вы открыли сундук. Внутри лежит записка!");
                player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
            }
            plugin.getGameManager().setState(player, PlayerState.IN_HOUSE);
        }
    }

    private void onMazeChestOpen(Player player, Block block) {
        PlayerState state = plugin.getGameManager().getState(player);
        if (state != PlayerState.IN_MAZE) {
            player.sendMessage("[Лабиринт] Вы должны пройти лабиринт сначала!");
            return;
        }

        Chest chest = (Chest) block.getState();
        if (chest.getInventory().isEmpty()) {
            chest.getInventory().setItem(4, new ItemStack(Material.DIAMOND));
            player.sendMessage("[Лабиринт] Вы нашли алмаз в конце лабиринта!");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        }
    }

    private ItemStack createNote() {
        ItemStack note = new ItemStack(Material.PAPER);
        org.bukkit.inventory.meta.ItemMeta meta = note.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" Записка");
            java.util.List<String> lore = new java.util.ArrayList<>();
            lore.add("Прочитай, чтобы узнать о лабиринте.");
            lore.add("");
            lore.add("Хочешь сыграть? Выйди в первую дверь.");
            lore.add("Нет? Выйди во вторую дверь.");
            meta.setLore(lore);
            note.setItemMeta(meta);
        }
        return note;
    }

    private boolean isNear(Location a, Location b) {
        if (!a.getWorld().equals(b.getWorld())) return false;
        return a.distance(b) <= 2.0;
    }
}
