package ru.mazerunner.plugin;

import org.bukkit.plugin.java.JavaPlugin;
import ru.mazerunner.plugin.commands.MazeGenerateCommand;
import ru.mazerunner.plugin.commands.MazeResetCommand;
import ru.mazerunner.plugin.commands.MazeSetupCommand;
import ru.mazerunner.plugin.listeners.*;
import ru.mazerunner.plugin.managers.GameManager;
import ru.mazerunner.plugin.managers.PointManager;
import ru.mazerunner.plugin.managers.WorldGenerator;

public class MazeRunnerPlugin extends JavaPlugin {

    private static MazeRunnerPlugin instance;
    private GameManager gameManager;
    private PointManager pointManager;
    private WorldGenerator worldGenerator;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        pointManager   = new PointManager(this);
        gameManager    = new GameManager(this);
        worldGenerator = new WorldGenerator(this);

        getCommand("mazesetup").setExecutor(new MazeSetupCommand(this));
        getCommand("mazereset").setExecutor(new MazeResetCommand(this));
        getCommand("mazegenerate").setExecutor(new MazeGenerateCommand(this));

        // Слушатели
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this),        this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this),       this);
        getServer().getPluginManager().registerEvents(new ChestInteractListener(this),     this);
        getServer().getPluginManager().registerEvents(new DoorListener(this),              this);
        getServer().getPluginManager().registerEvents(new MoveListener(this),              this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this),        this);
        getServer().getPluginManager().registerEvents(new TrapPressurePlateListener(this), this);
        getServer().getPluginManager().registerEvents(new StructureProtectListener(this),  this);

        // Автогенерация при первом запуске
        boolean generated = getConfig().getBoolean("world-generated", false);
        if (!generated) {
            getLogger().info("[MazeRunner] Первый запуск — генерация через 2 сек...");
            getServer().getScheduler().runTaskLater(this, () -> {
                worldGenerator.generateAll();
                getConfig().set("world-generated", true);
                saveConfig();
                getLogger().info("[MazeRunner] ✔ Мир сгенерирован!");
            }, 40L);
        }

        getLogger().info("§a[MazeRunner] Плагин загружен! v4");
    }

    @Override
    public void onDisable() {
        getLogger().info("§c[MazeRunner] Плагин выключен.");
    }

    public static MazeRunnerPlugin getInstance() { return instance; }
    public GameManager     getGameManager()      { return gameManager; }
    public PointManager    getPointManager()     { return pointManager; }
    public WorldGenerator  getWorldGenerator()   { return worldGenerator; }
}
