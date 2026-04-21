package ru.mazerunner.plugin.managers;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.scheduler.BukkitTask;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;

import java.util.*;

public class GameManager {

    private final MazeRunnerPlugin plugin;

    private final Map<UUID, PlayerState> playerStates = new HashMap<>();

    private final Map<UUID, List<BukkitTask>> playerTasks = new HashMap<>();

    private final Set<UUID> tookMazeDiamond = new HashSet<>();

    public GameManager(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
    }

    public PlayerState getState(Player player) {
        return playerStates.getOrDefault(player.getUniqueId(), PlayerState.NONE);
    }

    public void setState(Player player, PlayerState state) {
        playerStates.put(player.getUniqueId(), state);
    }

    public void resetPlayer(Player player) {
        UUID uuid = player.getUniqueId();
        playerStates.remove(uuid);
        tookMazeDiamond.remove(uuid);
        cancelTasks(uuid);
        Location spawn = plugin.getPointManager().getPoint(PointManager.SPAWN);
        if (spawn != null) {
            player.teleport(spawn);
        }
        player.sendMessage("[Лабиринт] Ваш прогресс сброшен.");
    }

    public void giveNote(Player player) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        meta.setTitle("Записка");
        meta.setAuthor("Неизвестный");
        meta.addPage(
            "Добро пожаловать, странник...\n\n" +
            "Перед тобой — лабиринт, откуда мало кто возвращался.\n\n" +
            "Если хочешь сыграть — выйди в первую дверь.\n\n" +
            "Если нет — выйди во вторую дверь и иди своей дорогой.\n\n" +
            "Выбор за тобой..."
        );
        book.setItemMeta(meta);

        player.getInventory().addItem(book);
        player.sendMessage("[Лабиринт] Вы нашли записку! Откройте её, чтобы прочитать.");
        setState(player, PlayerState.IN_HOUSE);
    }

    public void startMaze(Player player) {
        Location mazeStart = plugin.getPointManager().getPoint(PointManager.MAZE_START);
        if (mazeStart == null) {
            player.sendMessage("[Лабиринт] Ошибка: точка старта лабиринта не задана! Сообщите администратору.");
            return;
        }

        setState(player, PlayerState.IN_MAZE);
        player.teleport(mazeStart);

        player.sendMessage("");
        player.sendMessage(" ");
        player.sendMessage("ЛАБИРИНТ НАЧАЛСЯ!");
        player.sendMessage("Найди выход... если сможешь.");
        player.sendMessage(" ");
        player.sendMessage("");

        player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 1.0f, 0.5f);
        player.setGameMode(GameMode.SURVIVAL);

        spawnMazeMobs(mazeStart);

        startTrapTask(player);
    }

    private void spawnMazeMobs(Location center) {
        World world = center.getWorld();
        if (world == null) return;

        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            Location loc = center.clone().add(
                random.nextInt(20) - 10, 0, random.nextInt(20) - 10
            );
            loc = getSafeLocation(loc);
            if (loc != null) world.spawnEntity(loc, EntityType.ZOMBIE);
        }
        for (int i = 0; i < 3; i++) {
            Location loc = center.clone().add(
                random.nextInt(20) - 10, 0, random.nextInt(20) - 10
            );
            loc = getSafeLocation(loc);
            if (loc != null) world.spawnEntity(loc, EntityType.SKELETON);
        }
        for (int i = 0; i < 2; i++) {
            Location loc = center.clone().add(
                random.nextInt(15) - 7, 0, random.nextInt(15) - 7
            );
            loc = getSafeLocation(loc);
            if (loc != null) world.spawnEntity(loc, EntityType.SPIDER);
        }
    }

    private void startTrapTask(Player player) {
        int trapChance = plugin.getConfig().getInt("trap-chance", 30);
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (getState(player) != PlayerState.IN_MAZE) return;
            if (!player.isOnline()) return;

            Random random = new Random();
            int roll = random.nextInt(100);

            if (roll < trapChance) {
                int trapType = random.nextInt(4);
                switch (trapType) {
                    case 0:
                        Location lightning = player.getLocation().clone().add(
                            random.nextInt(6) - 3, 0, random.nextInt(6) - 3
                        );
                        player.getWorld().strikeLightning(lightning);
                        player.sendMessage("[Лабиринт] Ловушка! Молния!");
                        break;
                    case 1:
                        player.setFireTicks(60);
                        player.sendMessage("[Лабиринт] Ловушка! Огонь!");
                        break;
                    case 2: // Яд
                        player.damage(2.0);
                        player.sendMessage("[Лабиринт] Ловушка! Отравленная стрела!");
                        break;
                    case 3:
                        Location creeperLoc = player.getLocation().clone().add(
                            random.nextInt(8) - 4, 0, random.nextInt(8) - 4
                        );
                        Location safe = getSafeLocation(creeperLoc);
                        if (safe != null) {
                            player.getWorld().spawnEntity(safe, EntityType.CREEPER);
                            player.sendMessage("[Лабиринт] Ловушка! Слышишь шипение?");
                        }
                        break;
                }
            }
        }, 100L, 100L);

        addTask(player.getUniqueId(), task);
    }

    public void onMazeDiamondTaken(Player player) {
        tookMazeDiamond.add(player.getUniqueId());

        player.sendMessage("");
        player.sendMessage("");
        player.sendMessage("ВЫ НАШЛИ АЛМАЗ!");
        player.sendMessage("Но что-то пошло не так...");
        player.sendMessage("");
        player.sendMessage("");

        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 0.5f);

        int delay = plugin.getConfig().getInt("cave-teleport-delay", 60);
        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            startCaveChallenge(player);
        }, delay);
        addTask(player.getUniqueId(), task);
    }

    public boolean hasTakenMazeDiamond(Player player) {
        return tookMazeDiamond.contains(player.getUniqueId());
    }

    public void startCaveChallenge(Player player) {
        Location caveStart = plugin.getPointManager().getPoint(PointManager.CAVE_START);
        if (caveStart == null) {
            player.sendMessage("[Лабиринт] Ошибка: точка пещеры не задана!");
            return;
        }

        setState(player, PlayerState.IN_CAVE);
        player.teleport(caveStart);

        player.sendMessage("");
        player.sendMessage("");
        player.sendMessage("ИСПЫТАНИЕ 2: ПОЛ — ЭТО ЛАВА!");
        player.sendMessage("Не касайся пола! Найди выход наружу!");
        player.sendMessage("");
        player.sendMessage("");

        player.playSound(player.getLocation(), Sound.ENTITY_BLAZE_AMBIENT, 1.0f, 0.5f);

        startLavaCheckTask(player);
    }

    private void startLavaCheckTask(Player player) {
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (getState(player) != PlayerState.IN_CAVE) return;
            if (!player.isOnline()) return;

            Location loc = player.getLocation();
            Material below = loc.clone().subtract(0, 1, 0).getBlock().getType();

            if (below == Material.LAVA || below == Material.MAGMA_BLOCK) {
                player.damage(4.0);
                player.sendMessage("[ЛАВА] Не касайся пола!");
                player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_BURN, 1.0f, 1.0f);
            }
        }, 10L, 10L);

        addTask(player.getUniqueId(), task);
    }

    public void onCaveExit(Player player) {
        if (getState(player) != PlayerState.IN_CAVE) return;

        setState(player, PlayerState.COMPLETED);
        cancelTasks(player.getUniqueId());

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        player.sendMessage("");

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage("");
            online.sendMessage("" + player.getName() + "ПРОШЁЛ ИСПЫТАНИЕ!");
            online.sendMessage("");
        }

        player.sendTitle(
            "ВЫ ПРОШЛИ ИСПЫТАНИЕ!",
            "Поздравляем, храбрец!",
            10, 80, 20
        );

        int duration = plugin.getConfig().getInt("diamond-rain-duration", 10);
        startDiamondRain(player, duration);

        BukkitTask anvilTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            dropAnvil(player);
        }, 60L);
        addTask(player.getUniqueId(), anvilTask);
    }

    private void startDiamondRain(Player player, int durationSeconds) {
        final int[] ticks = {0};
        final int maxTicks = durationSeconds * 20;

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) return;
            ticks[0] += 5;

            if (ticks[0] >= maxTicks) return;

            Location loc = player.getLocation().clone().add(
                new Random().nextInt(8) - 4,
                8,
                new Random().nextInt(8) - 4
            );
            Item item = player.getWorld().dropItem(loc, new ItemStack(Material.DIAMOND));
            item.setVelocity(item.getVelocity().multiply(0.1));

            player.getWorld().spawnParticle(
                Particle.SPELL_INSTANT,
                player.getLocation().add(0, 1, 0),
                10, 1, 1, 1, 0.1
            );

        }, 0L, 5L);

        addTask(player.getUniqueId(), task);

        BukkitTask stopTask = Bukkit.getScheduler().runTaskLater(plugin, task::cancel, maxTicks);
        addTask(player.getUniqueId(), stopTask);
    }

    private void dropAnvil(Player player) {
        if (!player.isOnline()) return;
        Location above = player.getLocation().clone().add(0, 15, 0);
        player.getWorld().dropItem(above, new ItemStack(Material.ANVIL));
        player.sendMessage("[Лабиринт]...и приз от лабиринта!");
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 0.5f);
    }

    private Location getSafeLocation(Location loc) {
        if (loc.getWorld() == null) return null;
        for (int dy = 0; dy <= 3; dy++) {
            Location check = loc.clone().add(0, dy, 0);
            if (check.getBlock().getType() == Material.AIR &&
                check.clone().subtract(0, 1, 0).getBlock().getType().isSolid()) {
                return check;
            }
        }
        return null;
    }

    private void addTask(UUID uuid, BukkitTask task) {
        playerTasks.computeIfAbsent(uuid, k -> new ArrayList<>()).add(task);
    }

    public void cancelTasks(UUID uuid) {
        List<BukkitTask> tasks = playerTasks.remove(uuid);
        if (tasks != null) {
            for (BukkitTask task : tasks) {
                task.cancel();
            }
        }
    }

    public void onPlayerQuit(Player player) {
        cancelTasks(player.getUniqueId());
    }
}
