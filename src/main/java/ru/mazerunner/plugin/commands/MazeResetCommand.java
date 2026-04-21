package ru.mazerunner.plugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.mazerunner.plugin.MazeRunnerPlugin;

public class MazeResetCommand implements CommandExecutor {

    private final MazeRunnerPlugin plugin;

    public MazeResetCommand(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mazerunner.admin")) {
            sender.sendMessage("У вас нет прав для этой команды.");
            return true;
        }

        Player target;
        if (args.length < 1) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Укажите имя игрока: /mazereset <игрок>");
                return true;
            }
            target = (Player) sender;
        } else {
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("Игрок " + args[0] + " не найден или не в сети.");
                return true;
            }
        }

        plugin.getGameManager().resetPlayer(target);
        sender.sendMessage("[MazeRunner] Прогресс игрока " + target.getName() + " сброшен.");
        return true;
    }
}
