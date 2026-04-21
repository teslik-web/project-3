package ru.mazerunner.plugin.listeners;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;
import ru.mazerunner.plugin.managers.PointManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

public class ChestInteractListener implements Listener {

    private final MazeRunnerPlugin plugin;

    private final Set<UUID> gotNote     = new HashSet<>();
    private final Set<UUID> gotDiamond  = new HashSet<>();
    private final Set<UUID> gotVictory  = new HashSet<>();

    public ChestInteractListener(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChestClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null) return;
        if (event.getClickedBlock().getType() != Material.CHEST) return;

        Player player = event.getPlayer();
        org.bukkit.Location blockLoc = event.getClickedBlock().getLocation();
        PointManager pm = plugin.getPointManager();

        if (pm.hasPoint(PointManager.CHEST_HOUSE)
                && isNear(blockLoc, pm.getPoint(PointManager.CHEST_HOUSE), 3.0)) {
            handleHouseChest(player);
            return;
        }

        if (pm.hasPoint(PointManager.CHEST_MAZE)
                && isNear(blockLoc, pm.getPoint(PointManager.CHEST_MAZE), 3.0)) {
            handleMazeChest(player);
            return;
        }

        if (pm.hasPoint(PointManager.CHEST_VICTORY)
                && isNear(blockLoc, pm.getPoint(PointManager.CHEST_VICTORY), 3.0)) {
            handleVictoryChest(player);
        }
    }

    private void handleHouseChest(Player player) {
        PlayerState state = plugin.getGameManager().getState(player);
        if (state != PlayerState.NONE && state != PlayerState.IN_HOUSE) return;

        plugin.getGameManager().setState(player, PlayerState.IN_HOUSE);

        ItemStack note = makeNote();
        player.getInventory().addItem(note);

        player.sendMessage("");
        player.sendMessage("[Лабиринт] §eВы открыли сундук и нашли записку!");
        player.sendMessage("Записка добавлена в ваш инвентарь.");
        player.sendMessage("");
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN,      1f, 1f);
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP,    1f, 1.5f);
    }

    private void handleMazeChest(Player player) {
        if (plugin.getGameManager().getState(player) != PlayerState.IN_MAZE) {
            player.sendMessage("[Лабиринт] Вы должны пройти лабиринт сначала!");
            return;
        }
        if (plugin.getGameManager().hasTakenMazeDiamond(player)) {
            player.sendMessage("[Лабиринт] Вы уже взяли алмаз.");
            return;
        }

        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 1));

        player.sendMessage("");
        player.sendMessage("");
        player.sendMessage("ВЫ НАШЛИ АЛМАЗ!");
        player.sendMessage("Алмаз добавлен в инвентарь.");
        player.sendMessage("Но что-то пошло не так...");
        player.sendMessage("");
        player.sendMessage("");
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN,   1f, 1f);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);

        plugin.getGameManager().onMazeDiamondTaken(player);
    }

    private void handleVictoryChest(Player player) {
        if (plugin.getGameManager().getState(player) != PlayerState.IN_CAVE
                && !plugin.getGameManager().isInVictoryRoom(player)) {
            if (!plugin.getGameManager().isInVictoryRoom(player)) return;
        }
        if (gotVictory.contains(player.getUniqueId())) {
            player.sendMessage("[Лабиринт] Вы уже получили награду!");
            return;
        }
        gotVictory.add(player.getUniqueId());

        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));

        player.sendMessage("");
        player.sendMessage("");
        player.sendMessage("10 АЛМАЗОВ ДОБАВЛЕНЫ В ИНВЕНТАРЬ!");
        player.sendMessage("");
        player.sendMessage("");
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN,      1f, 1f);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);

        plugin.getGameManager().onVictoryChestOpen(player);
    }

    public void resetPlayer(Player player) {
        gotNote.remove(player.getUniqueId());
        gotDiamond.remove(player.getUniqueId());
        gotVictory.remove(player.getUniqueId());
    }

    private boolean isNear(org.bukkit.Location a, org.bukkit.Location b, double dist) {
        if (a == null || b == null) return false;
        if (!a.getWorld().equals(b.getWorld())) return false;
        return a.distance(b) <= dist;
    }

    private ItemStack makeNote() {
        ItemStack note = new ItemStack(Material.PAPER);
        ItemMeta m = note.getItemMeta();
        if (m != null) {
            m.setDisplayName("ЗАПИСКА");
            List<String> lore = new ArrayList<>();
            lore.add("Добро пожаловать, странник...");
            lore.add("");
            lore.add("Первая дверь — войти в лабиринт");
            lore.add("Вторая дверь — уйти восвояси");
            lore.add("");
            lore.add("(Эту записку можно выбросить)");
            m.setLore(lore);
            note.setItemMeta(m);
        }
        return note;
    }
}
