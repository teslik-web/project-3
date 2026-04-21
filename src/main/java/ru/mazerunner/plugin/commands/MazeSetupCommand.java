package ru.mazerunner.plugin.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.managers.PointManager;

public class MazeSetupCommand implements CommandExecutor {

    private final MazeRunnerPlugin plugin;

    public MazeSetupCommand(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Эта команда только для игроков.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("mazerunner.setup")) {
            player.sendMessage("У вас нет прав для этой команды.");
            return true;
        }

        if (args.length < 1) {
            sendHelp(player);
            return true;
        }

        String pointName = args[0].toLowerCase();
        PointManager pm = plugin.getPointManager();

        if (!pm.isValidPointName(pointName)) {
            player.sendMessage("[MazeRunner] Неизвестная точка: " + pointName);
            player.sendMessage("Доступные точки:");
            for (String p : PointManager.ALL_POINTS) {
                boolean set = pm.hasPoint(p);
                player.sendMessage("  - " + p + (set ? " ✔" : " ✘"));
            }
            return true;
        }

        pm.savePoint(pointName, player.getLocation());
        player.sendMessage("[MazeRunner] Точка " + pointName + " установлена на вашей позиции!");
        player.sendMessage("  X=" + (int)player.getLocation().getX() +
            " Y=" + (int)player.getLocation().getY() +
            " Z=" + (int)player.getLocation().getZ());

        int set = 0;
        for (String p : PointManager.ALL_POINTS) {
            if (pm.hasPoint(p)) set++;
        }
        player.sendMessage("Настроено точек: " + set + "/" + PointManager.ALL_POINTS.length);

        if (set == PointManager.ALL_POINTS.length) {
            player.sendMessage("✔ Все точки настроены! Плагин готов к работе.");
        }

        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("");
        player.sendMessage("=== MazeRunner Настройка ===");
        player.sendMessage("Встаньте на нужное место и введите:");
        player.sendMessage("/mazesetup <точка>");
        player.sendMessage("");
        player.sendMessage("Доступные точки (✔ = задана):");
        PointManager pm = plugin.getPointManager();
        String[][] descriptions = {
            {PointManager.SPAWN,       "Точка появления в доме"},
            {PointManager.DOOR1,       "Первая дверь (начало игры)"},
            {PointManager.DOOR2,       "Вторая дверь (выход без игры)"},
            {PointManager.CHEST_HOUSE, "Сундук в доме с запиской"},
            {PointManager.MAZE_START,  "Старт лабиринта"},
            {PointManager.MAZE_END,    "Конец лабиринта"},
            {PointManager.CHEST_MAZE,  "Финальный сундук с алмазом"},
            {PointManager.CAVE_START,  "Начало пещеры (2-е испытание)"},
            {PointManager.CAVE_EXIT,   "Выход из пещеры"},
        };
        for (String[] desc : descriptions) {
            boolean set = pm.hasPoint(desc[0]);
            player.sendMessage("  " + (set ? "✔" : "✘") + " " + desc[0] + " - " + desc[1]);
        }
        player.sendMessage("");
    }
}
