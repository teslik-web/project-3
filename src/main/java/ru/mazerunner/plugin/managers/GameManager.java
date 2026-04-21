package ru.mazerunner.plugin.managers;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import ru.mazerunner.plugin.MazeRunnerPlugin;
import ru.mazerunner.plugin.PlayerState;

import java.util.*;

public class GameManager {

    private final MazeRunnerPlugin plugin;

    private final Map<UUID, PlayerState>      playerStates  = new HashMap<>();
    private final Map<UUID, List<BukkitTask>> playerTasks   = new HashMap<>();
    private final Set<UUID>  tookMazeDiamond                = new HashSet<>();
    private final Set<UUID>  inVictoryRoom                  = new HashSet<>();
    private final Map<UUID, Long> trapCooldown              = new HashMap<>();

    private final Map<UUID, Long> exitPlateCooldown = new HashMap<>();

    private static final long TRAP_CD_MS      = 4000L;
    private static final long EXIT_PLATE_CD_MS = 3000L;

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
        inVictoryRoom.remove(uuid);
        trapCooldown.remove(uuid);
        exitPlateCooldown.remove(uuid);
        cancelTasks(uuid);
        Location spawn = plugin.getPointManager().getPoint(PointManager.SPAWN);
        if (spawn != null) player.teleport(spawn);
        player.sendMessage("[Лабиринт] Ваш прогресс сброшен.");
    }

    public void exitToHouse(Player player) {
        UUID uuid = player.getUniqueId();
        PlayerState prev = getState(player);
        cancelTasks(uuid);
        tookMazeDiamond.remove(uuid);
        inVictoryRoom.remove(uuid);
        trapCooldown.remove(uuid);
        exitPlateCooldown.remove(uuid);
        playerStates.remove(uuid);
        Location spawn = plugin.getPointManager().getPoint(PointManager.SPAWN);
        if (spawn != null) player.teleport(spawn);
        player.removePotionEffect(PotionEffectType.BLINDNESS);
        player.removePotionEffect(PotionEffectType.CONFUSION);
        player.removePotionEffect(PotionEffectType.WEAKNESS);
        player.removePotionEffect(PotionEffectType.SLOW);
        player.removePotionEffect(PotionEffectType.HUNGER);
        player.removePotionEffect(PotionEffectType.POISON);
        player.setFireTicks(0);
        if (prev == PlayerState.NONE || prev == PlayerState.IN_HOUSE) {
            player.sendMessage("[Лабиринт] Удачи в путешествии. Загляните в сундук снова.");
        } else {
            player.sendMessage("");
            player.sendMessage("[Лабиринт] Вы вышли из испытания.");
            player.sendMessage("Откройте сундук и войдите в первую дверь — начать снова.");
            player.sendMessage("");
        }
    }

    public void giveNote(Player player) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        if (meta != null) {
            meta.setTitle("Записка");
            meta.setAuthor("Неизвестный");
            meta.addPage(
                "Добро пожаловать, странник...\n\n" +
                "Перед тобой — лабиринт, откуда мало кто возвращался.\n\n" +
                "Первая дверь → войти в лабиринт.\n\n" +
                "Вторая дверь → уйти восвояси.\n\n" +
                "Выбор за тобой..."
            );
        }
        book.setItemMeta(meta);
        player.getInventory().addItem(book);
        player.sendMessage("[Лабиринт] Вы нашли записку!");
        setState(player, PlayerState.IN_HOUSE);
    }

    public void startMaze(Player player) {
        Location mazeStart = plugin.getPointManager().getPoint(PointManager.MAZE_START);
        if (mazeStart == null) {
            player.sendMessage("[Лабиринт] Ошибка: точка старта не задана!");
            return;
        }
        setState(player, PlayerState.IN_MAZE);
        player.teleport(mazeStart);
        player.setGameMode(GameMode.SURVIVAL);

        player.sendMessage("");
        player.sendMessage("");
        player.sendMessage("ЛАБИРИНТ НАЧАЛСЯ!");
        player.sendMessage("Найди выход... если сможешь.");
        player.sendMessage("Остерегайся ловушек!");
        player.sendMessage("");
        player.sendMessage("");
        player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 1.0f, 0.5f);
    }

    public void triggerTrap(Player player) {
        if (getState(player) != PlayerState.IN_MAZE) return;
        long now = System.currentTimeMillis();
        Long last = trapCooldown.get(player.getUniqueId());
        if (last != null && now - last < TRAP_CD_MS) return;
        trapCooldown.put(player.getUniqueId(), now);
        applyDebuff(player, new Random().nextInt(8));
    }

    private void applyDebuff(Player player, int type) {
        int dur = 120; // 6 секунд
        switch (type) {
            case 0:
                player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS,  dur, 1));
                player.sendMessage("[Ловушка] Вы почувствовали слабость...");
                break;
            case 1:
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, dur, 0));
                player.sendMessage("[Ловушка] Темнота окутала вас...");
                break;
            case 2:
                player.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, dur, 0));
                player.sendMessage("[Ловушка] Голова пошла кругом...");
                break;
            case 3:
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW,      dur, 2));
                player.sendMessage("[Ловушка] Ноги стали ватными...");
                break;
            case 4:
                player.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, dur * 2, 2));
                player.sendMessage("[Ловушка] Вас мучает голод...");
                break;
            case 5:
                player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 0));
                player.sendMessage("[Ловушка] Яд! Но вы выживете...");
                break;
            case 6:
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, dur, 2));
                player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS,     dur, 0));
                player.sendMessage("[Ловушка] Силы покидают вас...");
                break;
            case 7:
                player.addPotionEffect(new PotionEffect(PotionEffectType.UNLUCK,    dur, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40,  0));
                player.sendMessage("[Ловушка] Чёрная кошка перебежала путь...");
                break;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_WITCH_DRINK, 0.7f, 1.0f);
        player.getWorld().spawnParticle(Particle.SPELL_WITCH,
            player.getLocation().add(0,1,0), 20, 0.3, 0.5, 0.3, 0.05);
    }

    public void onMazeDiamondTaken(Player player) {
        if (tookMazeDiamond.contains(player.getUniqueId())) return;
        tookMazeDiamond.add(player.getUniqueId());

        player.sendMessage("");
        player.sendMessage("");
        player.sendMessage("ВЫ НАШЛИ АЛМАЗ!");
        player.sendMessage("Но что-то пошло не так...");
        player.sendMessage("");
        player.sendMessage("");
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);

        int delay = plugin.getConfig().getInt("cave-teleport-delay", 40);
        BukkitTask t = Bukkit.getScheduler().runTaskLater(plugin, () -> startCaveChallenge(player), delay);
        addTask(player.getUniqueId(), t);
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

        player.getWorld().spawnParticle(Particle.PORTAL,
            player.getLocation().add(0, 1, 0), 50, 0.5, 1, 0.5, 0.5);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.3f);

        BukkitTask t = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            player.teleport(caveStart);

            player.sendMessage("");
            player.sendMessage("");
            player.sendMessage("ИСПЫТАНИЕ 2: ПОЛ — ЭТО ЛАВА!");
            player.sendMessage("Не касайся пола! Доберись до плиты!");
            player.sendMessage("");
            player.sendMessage("");
            player.sendTitle("ПОЛ — ЭТО ЛАВА!", "Прыгай по платформам!", 10, 50, 20);
            player.playSound(player.getLocation(), Sound.ENTITY_BLAZE_AMBIENT, 1.0f, 0.5f);
            player.getWorld().spawnParticle(Particle.LAVA,
                player.getLocation().add(0, 0.5, 0), 30, 2, 0, 2, 0);

            startLavaCheckTask(player);
        }, 15L);
        addTask(player.getUniqueId(), t);
    }

    private void startLavaCheckTask(Player player) {
        BukkitTask t = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (getState(player) != PlayerState.IN_CAVE || !player.isOnline()) return;
            Material below = player.getLocation().clone().subtract(0,1,0).getBlock().getType();
            if (below == Material.LAVA || below == Material.MAGMA_BLOCK) {
                player.damage(4.0);
                player.sendMessage("[ЛАВА] Не касайся пола!");
                player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_BURN, 1.0f, 1.0f);
            }
        }, 10L, 10L);
        addTask(player.getUniqueId(), t);
    }

    public void onCaveExitPlate(Player player) {
        if (getState(player) != PlayerState.IN_CAVE) return;

        long now = System.currentTimeMillis();
        Long last = exitPlateCooldown.get(player.getUniqueId());
        if (last != null && now - last < EXIT_PLATE_CD_MS) return;
        exitPlateCooldown.put(player.getUniqueId(), now);

        cancelTasks(player.getUniqueId());
        setState(player, PlayerState.COMPLETED);

        player.sendMessage("[Лабиринт] Плита активирована! Телепортация...");
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.5f);

        BukkitTask t = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location vroom = plugin.getPointManager().getPoint(PointManager.VICTORY_ROOM);
            if (vroom == null) {
                player.sendMessage("[Лабиринт] Ошибка: комната победы не задана!");
                return;
            }
            player.teleport(vroom);
            inVictoryRoom.add(player.getUniqueId());

            player.sendMessage("");
            player.sendMessage("");
            player.sendMessage("ВЫ ПРОШЛИ ИСПЫТАНИЕ С ЛАВОЙ!");
            player.sendMessage("Открой сундук... но будь готов.");
            player.sendMessage("");
            player.sendMessage("");
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            player.sendTitle("ВЫ ВЫШЛИ ИЗ ПЕЩЕРЫ!", "Найди свою награду...", 10, 60, 20);
        }, 20L);
        addTask(player.getUniqueId(), t);
    }

    public void onVictoryChestOpen(Player player) {
        if (!inVictoryRoom.contains(player.getUniqueId())) return;
        inVictoryRoom.remove(player.getUniqueId());

        removeCeiling(player);

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage("");
            online.sendMessage("" + player.getName() + "ПРОШЁЛ ЛАБИРИНТ!");
            online.sendMessage("");
        }
        player.sendTitle("ВЫ ПРОШЛИ ИСПЫТАНИЕ!", "Поздравляем, храбрец!", 10, 100, 20);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

        int dur = plugin.getConfig().getInt("diamond-rain-duration", 10);
        startDiamondRain(player, dur);

        BukkitTask t = Bukkit.getScheduler().runTaskLater(plugin, () -> dropAnvil(player), 60L);
        addTask(player.getUniqueId(), t);
    }

    private void removeCeiling(Player player) {
        Location loc = player.getLocation();
        World w = player.getWorld();
        int px = loc.getBlockX();
        int py = loc.getBlockY();
        int pz = loc.getBlockZ();
        int radius = 5;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = 2; dy <= 50; dy++) {
                    Block b = w.getBlockAt(px + dx, py + dy, pz + dz);
                    if (b.getType() != Material.AIR) {
                        b.setType(Material.AIR, false);
                    }
                }
            }
        }
    }

    public boolean isInVictoryRoom(Player player) {
        return inVictoryRoom.contains(player.getUniqueId());
    }

    private void startDiamondRain(Player player, int seconds) {
        final int[] ticks = {0};
        final int max = seconds * 4;
        BukkitTask t = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline() || ticks[0]++ >= max) return;
            Random r = new Random();
            Location drop = player.getLocation().clone().add(r.nextInt(8)-4, 8, r.nextInt(8)-4);
            player.getWorld().dropItem(drop, new ItemStack(Material.DIAMOND));
            player.getWorld().spawnParticle(Particle.SPELL_INSTANT,
                player.getLocation().add(0,1,0), 8, 1, 1, 1, 0.1);
        }, 0L, 5L);
        addTask(player.getUniqueId(), t);
        BukkitTask stop = Bukkit.getScheduler().runTaskLater(plugin, t::cancel, (long)seconds*20);
        addTask(player.getUniqueId(), stop);
    }

    private void dropAnvil(Player player) {
        if (!player.isOnline()) return;
        player.getWorld().dropItem(
            player.getLocation().clone().add(0, 18, 0),
            new ItemStack(Material.ANVIL)
        );
        player.sendMessage("[Лабиринт]...и специальный приз!");
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 0.5f);
    }

    private void addTask(UUID uuid, BukkitTask task) {
        playerTasks.computeIfAbsent(uuid, k -> new ArrayList<>()).add(task);
    }

    public void cancelTasks(UUID uuid) {
        List<BukkitTask> tasks = playerTasks.remove(uuid);
        if (tasks != null) tasks.forEach(BukkitTask::cancel);
    }

    public void onPlayerQuit(Player player) {
        cancelTasks(player.getUniqueId());
    }
}
