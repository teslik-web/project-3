package ru.mazerunner.plugin.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.mazerunner.plugin.MazeRunnerPlugin;

public class MazeGenerateCommand implements CommandExecutor {

    private final MazeRunnerPlugin plugin;

    public MazeGenerateCommand(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mazerunner.setup")) {
            sender.sendMessage("У вас нет прав для этой команды.");
            return true;
        }

        sender.sendMessage("[MazeRunner] Начинаю генерацию мира. Это займёт несколько секунд...");

        plugin.getConfig().set("world-generated", false);
        plugin.saveConfig();

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getWorldGenerator().generateAll();
            plugin.getConfig().set("world-generated", true);
            plugin.saveConfig();

            sender.sendMessage("[MazeRunner] ✔ Мир успешно сгенерирован!");

            if (sender instanceof Player) {
                Player player = (Player) sender;
                org.bukkit.Location spawnPoint = plugin.getPointManager().getPoint("spawn");
                if (spawnPoint != null) {
                    player.teleport(spawnPoint);
                    player.sendMessage("[MazeRunner] Вы телепортированы к началу.");
                }
            }
        }, 5L);

        return true;
    }
}
