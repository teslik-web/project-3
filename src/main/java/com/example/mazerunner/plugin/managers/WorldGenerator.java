package ru.mazerunner.plugin.managers;

import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.data.type.Chest;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.mazerunner.plugin.MazeRunnerPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class gWorldGenerator {

    private final MazeRunnerPlugin plugin;
    private final PointManager pm;
    private World world;
    private int baseX, baseY, baseZ;

    private static final int MAZE_COLS = 15;
    private static final int MAZE_ROWS = 15;
    private static final int CELL_SIZE = 4; // блоков на клетку

    public WorldGenerator(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
        this.pm = plugin.getPointManager();
    }


    public void generateAll() {
        world = Bukkit.getWorlds().get(0);

        Location center = findBuildLocation();
        baseX = center.getBlockX();
        baseY = center.getBlockY();
        baseZ = center.getBlockZ();

        plugin.getLogger().info("[MazeRunner] Начинаю генерацию мира на X=" + baseX + " Y=" + baseY + " Z=" + baseZ);

        buildHouse();

        buildMaze();

        buildCave();

        plugin.getLogger().info("[MazeRunner] ✔ Генерация завершена! Все точки зарегистрированы.");
        plugin.getLogger().info("[MazeRunner] Телепортируйтесь на X=" + baseX + " Y=" + (baseY+1) + " Z=" + baseZ + " чтобы начать.");
    }

    private Location findBuildLocation() {
        Location spawn = world.getSpawnLocation();
        int x = spawn.getBlockX() + 50;
        int z = spawn.getBlockZ() + 50;

        int y = world.getHighestBlockYAt(x, z);
        if (y < 62) y = 62;

        return new Location(world, x, y, z);
    }

    private void buildHouse() {
        int hx = baseX;
        int hy = baseY;
        int hz = baseZ;

        flattenArea(hx - 5, hy, hz - 5, 20, 12);

        fillBox(hx, hy, hz, 9, 5, 9, Material.STONE_BRICKS, true);
        fillBox(hx + 1, hy, hz + 1, 7, 1, 7, Material.STONE_BRICK_SLAB, false);
        fillBox(hx + 1, hy + 4, hz + 1, 7, 1, 7, Material.STONE_BRICKS, false);
        fillBox(hx + 1, hy + 1, hz + 1, 7, 3, 7, Material.AIR, false);

        buildRoof(hx, hy + 5, hz, 9);

        setBlock(hx + 3, hy + 2, hz, Material.GLASS_PANE);
        setBlock(hx + 5, hy + 2, hz, Material.GLASS_PANE);
        setBlock(hx + 3, hy + 2, hz + 8, Material.GLASS_PANE);
        setBlock(hx + 5, hy + 2, hz + 8, Material.GLASS_PANE);


        int door1X = hx + 8;
        int door1Z = hz + 4;
        setBlock(door1X, hy + 1, door1Z, Material.AIR);
        setBlock(door1X, hy + 2, door1Z, Material.AIR);
        placeDoor(door1X, hy + 1, door1Z, Material.OAK_DOOR, BlockFace.EAST);

        int door2X = hx + 4;
        int door2Z = hz;
        setBlock(door2X, hy + 1, door2Z, Material.AIR);
        setBlock(door2X, hy + 2, door2Z, Material.AIR);
        placeDoor(door2X, hy + 1, door2Z, Material.OAK_DOOR, BlockFace.NORTH);

        int chestX = hx + 4;
        int chestZ = hz + 4;
        setBlock(chestX, hy + 1, chestZ, Material.CHEST);
        Block chestBlock = world.getBlockAt(chestX, hy + 1, chestZ);
        if (chestBlock.getState() instanceof org.bukkit.block.Chest) {
            org.bukkit.block.Chest chestState = (org.bukkit.block.Chest) chestBlock.getState();
            chestState.getInventory().setItem(13, makeNote());
            chestState.update();
        }

        setBlock(hx + 2, hy + 3, hz + 2, Material.TORCH);
        setBlock(hx + 6, hy + 3, hz + 2, Material.TORCH);
        setBlock(hx + 2, hy + 3, hz + 6, Material.TORCH);
        setBlock(hx + 6, hy + 3, hz + 6, Material.TORCH);

        setBlock(hx + 4, hy + 1, hz + 3, Material.RED_CARPET);
        setBlock(hx + 4, hy + 1, hz + 4, Material.RED_CARPET);
        setBlock(hx + 4, hy + 1, hz + 5, Material.RED_CARPET);
        setBlock(hx + 3, hy + 1, hz + 4, Material.RED_CARPET);
        setBlock(hx + 5, hy + 1, hz + 4, Material.RED_CARPET);

        placeSign(hx + 7, hy + 2, hz + 4, "§6[Лабиринт]", "§7→ Войти в игру", "", "");
        placeSign(hx + 4, hy + 2, hz + 1, "§c[Выход]", "§7↑ Отказаться", "", "");

        pm.savePoint(PointManager.SPAWN,       new Location(world, hx + 4, hy + 1, hz + 6));
        pm.savePoint(PointManager.CHEST_HOUSE, new Location(world, chestX, hy + 1, chestZ));
        pm.savePoint(PointManager.DOOR1,       new Location(world, door1X, hy + 1, door1Z));
        pm.savePoint(PointManager.DOOR2,       new Location(world, door2X, hy + 1, door2Z));

        plugin.getLogger().info("[MazeRunner] ✔ Дом построен.");
    }

    private void buildRoof(int x, int y, int z, int size) {
        Material stair = Material.STONE_BRICK_STAIRS;
        fillBox(x, y, z, size, 1, size, Material.STONE_BRICKS, false);
        for (int i = 0; i < size; i++) {
            setBlock(x + i, y + 1, z, stair);
            setBlock(x + i, y + 1, z + size - 1, stair);
            setBlock(x, y + 1, z + i, stair);
            setBlock(x + size - 1, y + 1, z + i, stair);
        }
    }

    private boolean[][] mazeGrid;

    private void buildMaze() {
        int mazeOriginX = baseX + 12;
        int mazeOriginY = baseY;
        int mazeOriginZ = baseZ - 2;

        int totalW = MAZE_COLS * CELL_SIZE + 1;
        int totalD = MAZE_ROWS * CELL_SIZE + 1;

        flattenArea(mazeOriginX, mazeOriginY, mazeOriginZ, totalW + 5, totalD + 5);

        mazeGrid = generateMazeGrid(MAZE_COLS, MAZE_ROWS);

        buildMazeBlocks(mazeOriginX, mazeOriginY, mazeOriginZ);

        addMazeTorches(mazeOriginX, mazeOriginY, mazeOriginZ);

        addMazeTraps(mazeOriginX, mazeOriginY, mazeOriginZ);

        int endRoomX = mazeOriginX + totalW + 2;
        int endRoomZ = mazeOriginZ + totalD / 2 - 3;
        buildEndRoom(endRoomX, mazeOriginY, endRoomZ);

        int exitZ = mazeOriginZ + (MAZE_ROWS / 2) * CELL_SIZE + 1;
        for (int dz = 0; dz < 2; dz++) {
            setBlock(mazeOriginX + totalW - 1, mazeOriginY + 1, exitZ + dz, Material.AIR);
            setBlock(mazeOriginX + totalW - 1, mazeOriginY + 2, exitZ + dz, Material.AIR);
            for (int dx = 0; dx <= 3; dx++) {
                setBlock(mazeOriginX + totalW + dx, mazeOriginY, exitZ + dz, Material.STONE_BRICKS);
                setBlock(mazeOriginX + totalW + dx, mazeOriginY + 1, exitZ + dz, Material.AIR);
                setBlock(mazeOriginX + totalW + dx, mazeOriginY + 2, exitZ + dz, Material.AIR);
                setBlock(mazeOriginX + totalW + dx, mazeOriginY + 3, exitZ + dz, Material.STONE_BRICKS);
            }
        }

        int entranceZ = mazeOriginZ + (MAZE_ROWS / 2) * CELL_SIZE;
        for (int dz = 0; dz < 2; dz++) {
            setBlock(mazeOriginX, mazeOriginY + 1, entranceZ + dz, Material.AIR);
            setBlock(mazeOriginX, mazeOriginY + 2, entranceZ + dz, Material.AIR);
        }
        int houseExitX = baseX + 9;
        for (int dx = houseExitX; dx < mazeOriginX; dx++) {
            setBlock(dx, mazeOriginY, entranceZ, Material.STONE_BRICKS);
            setBlock(dx, mazeOriginY, entranceZ + 1, Material.STONE_BRICKS);
            setBlock(dx, mazeOriginY + 1, entranceZ, Material.AIR);
            setBlock(dx, mazeOriginY + 1, entranceZ + 1, Material.AIR);
            setBlock(dx, mazeOriginY + 2, entranceZ, Material.AIR);
            setBlock(dx, mazeOriginY + 2, entranceZ + 1, Material.AIR);
        }
        pm.savePoint(PointManager.MAZE_START, new Location(world, mazeOriginX + 2, mazeOriginY + 1, entranceZ + 1));
        pm.savePoint(PointManager.MAZE_END,   new Location(world, endRoomX + 3, mazeOriginY + 1, endRoomZ + 3));

        plugin.getLogger().info("[MazeRunner] ✔ Лабиринт построен.");
    }

    private boolean[][] generateMazeGrid(int cols, int rows) {
        int gridW = cols * 2 + 1;
        int gridH = rows * 2 + 1;
        boolean[][] grid = new boolean[gridW][gridH];

        for (int x = 0; x < gridW; x++)
            for (int z = 0; z < gridH; z++)
                grid[x][z] = true;

        boolean[][] visited = new boolean[cols][rows];
        Random rand = new Random(42);
        recursiveBacktrack(grid, visited, rand, 0, 0, cols, rows);

        grid[0][rows] = false;
        grid[gridW - 1][rows] = false;

        return grid;
    }

    private void recursiveBacktrack(boolean[][] grid, boolean[][] visited,
                                    Random rand, int cx, int cz, int cols, int rows) {
        visited[cx][cz] = true;
        grid[cx * 2 + 1][cz * 2 + 1] = false;

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int i = dirs.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int[] tmp = dirs[i]; dirs[i] = dirs[j]; dirs[j] = tmp;
        }

        for (int[] d : dirs) {
            int nx = cx + d[0];
            int nz = cz + d[1];
            if (nx >= 0 && nx < cols && nz >= 0 && nz < rows && !visited[nx][nz]) {
                grid[cx * 2 + 1 + d[0]][cz * 2 + 1 + d[1]] = false;
                recursiveBacktrack(grid, visited, rand, nx, nz, cols, rows);
            }
        }
    }

    private void buildMazeBlocks(int ox, int oy, int oz) {
        int gridW = mazeGrid.length;
        int gridH = mazeGrid[0].length;
        int wallHeight = 4;

        for (int gx = 0; gx < gridW; gx++) {
            for (int gz = 0; gz < gridH; gz++) {
                int wx = ox + gx * (CELL_SIZE / 2);
                int wz = oz + gz * (CELL_SIZE / 2);

                if (mazeGrid[gx][gz]) {
                    // Стена
                    for (int h = 0; h <= wallHeight; h++) {
                        setBlock(wx, oy + h, wz, h == 0 ? Material.STONE_BRICKS : Material.COBBLESTONE);
                    }
                } else {
                    setBlock(wx, oy, wz, Material.STONE_BRICKS);
                    setBlock(wx, oy + 1, wz, Material.AIR);
                    setBlock(wx, oy + 2, wz, Material.AIR);
                    setBlock(wx, oy + 3, wz, Material.AIR);
                    setBlock(wx, oy + 4, wz, Material.AIR);
                }
            }
        }
    }

    private void addMazeTorches(int ox, int oy, int oz) {
        int gridW = mazeGrid.length;
        int gridH = mazeGrid[0].length;
        Random rand = new Random(123);

        for (int gx = 1; gx < gridW - 1; gx += 4) {
            for (int gz = 1; gz < gridH - 1; gz += 4) {
                if (!mazeGrid[gx][gz] && rand.nextBoolean()) {
                    int wx = ox + gx * (CELL_SIZE / 2);
                    int wz = oz + gz * (CELL_SIZE / 2);
                    setBlock(wx, oy + 3, wz, Material.TORCH);
                }
            }
        }
    }

    private void addMazeTraps(int ox, int oy, int oz) {
        int gridW = mazeGrid.length;
        int gridH = mazeGrid[0].length;
        Random rand = new Random(999);

        int trapCount = 0;
        for (int gx = 2; gx < gridW - 2; gx++) {
            for (int gz = 2; gz < gridH - 2; gz++) {
                if (!mazeGrid[gx][gz] && rand.nextInt(20) == 0 && trapCount < 20) {
                    int wx = ox + gx * (CELL_SIZE / 2);
                    int wz = oz + gz * (CELL_SIZE / 2);
                    int trapType = rand.nextInt(3);
                    switch (trapType) {
                        case 0:
                            setBlock(wx, oy, wz, Material.AIR);
                            setBlock(wx, oy - 1, wz, Material.AIR);
                            setBlock(wx, oy - 2, wz, Material.LAVA);
                            break;
                        case 1:
                            setBlock(wx, oy + 1, wz, Material.COBWEB);
                            break;
                        case 2:
                            setBlock(wx, oy, wz, Material.SOUL_SAND);
                            break;
                    }
                    trapCount++;
                }
            }
        }
    }

    private void buildEndRoom(int rx, int ry, int rz) {
        fillBox(rx, ry, rz, 7, 5, 7, Material.CHISELED_STONE_BRICKS, true);
        fillBox(rx + 1, ry + 1, rz + 1, 5, 3, 5, Material.AIR, false);
        setBlock(rx + 1, ry, rz + 1, Material.GOLD_BLOCK);
        setBlock(rx + 5, ry, rz + 1, Material.GOLD_BLOCK);
        setBlock(rx + 1, ry, rz + 5, Material.GOLD_BLOCK);
        setBlock(rx + 5, ry, rz + 5, Material.GOLD_BLOCK);

        setBlock(rx + 3, ry + 3, rz + 3, Material.GLOWSTONE);

        int cx = rx + 3;
        int cz = rz + 3;
        setBlock(cx, ry + 1, cz, Material.CHEST);
        Block chestBlock = world.getBlockAt(cx, ry + 1, cz);
        if (chestBlock.getState() instanceof org.bukkit.block.Chest) {
            org.bukkit.block.Chest cs = (org.bukkit.block.Chest) chestBlock.getState();
            cs.getInventory().setItem(13, new ItemStack(Material.DIAMOND));
            cs.update();
        }

        placeSign(cx, ry + 2, cz - 1, "★ ФИНАЛ ★", "Возьми алмаз...", "если посмеешь", "");

        pm.savePoint(PointManager.CHEST_MAZE, new Location(world, cx, ry + 1, cz));
    }

    private void buildCave() {
        int caveSurfaceX = baseX + 5;
        int caveSurfaceZ = baseZ + 20;
        int caveSurfaceY = baseY;

        int caveY = baseY - 12;
        int caveX = caveSurfaceX;
        int caveZ = caveSurfaceZ;

        int caveLen = 30;
        int caveWid = 12;
        int caveHgt = 6;

        fillBox(caveX, caveY, caveZ, caveLen, caveHgt, caveWid, Material.AIR, false);

        fillBox(caveX, caveY, caveZ, caveLen, 1, caveWid, Material.LAVA, false);
        fillBox(caveX, caveY, caveZ, caveLen, caveHgt, caveWid, Material.STONE_BRICKS, true);
        fillBox(caveX + 1, caveY + 1, caveZ + 1, caveLen - 2, caveHgt - 2, caveWid - 2, Material.AIR, false);
        fillBox(caveX + 1, caveY + 1, caveZ + 1, caveLen - 2, 1, caveWid - 2, Material.LAVA, false);

        buildCavePlatforms(caveX, caveY, caveZ, caveLen, caveWid);

        Random rand = new Random(555);
        for (int i = 0; i < 8; i++) {
            int px = caveX + 3 + rand.nextInt(caveLen - 6);
            int pz = caveZ + 2 + rand.nextInt(caveWid - 4);
            setBlock(px, caveY + 1, pz, Material.MAGMA_BLOCK);
        }

        for (int i = 4; i < caveLen - 4; i += 6) {
            setBlock(caveX + i, caveY + caveHgt - 1, caveZ + 1, Material.GLOWSTONE);
        }

        buildCaveShaft(caveX + 2, caveSurfaceY, caveY + caveHgt - 1, caveZ + 2);

        buildCaveExit(caveX + caveLen - 3, caveY, caveSurfaceY, caveZ + caveWid / 2);

        pm.savePoint(PointManager.CAVE_START, new Location(world, caveX + 2, caveY + caveHgt - 1, caveZ + 2));
        pm.savePoint(PointManager.CAVE_EXIT,  new Location(world, caveX + caveLen - 2, caveSurfaceY + 1, caveZ + caveWid / 2));

        plugin.getLogger().info("[MazeRunner] ✔ Пещера построена.");
    }

    private void buildCavePlatforms(int ox, int oy, int oz, int len, int wid) {
        Random rand = new Random(777);
        int step = 3;
        for (int x = ox + 3; x < ox + len - 4; x += step) {
            int pz = oz + 2 + rand.nextInt(wid - 4);
            int pw = 1 + rand.nextInt(2);
            for (int dz = 0; dz < pw && (pz + dz) < oz + wid - 2; dz++) {
                setBlock(x, oy + 1, pz + dz, Material.STONE_BRICKS);
            }
            if (rand.nextBoolean()) {
                int pz2 = oz + 2 + rand.nextInt(wid - 4);
                setBlock(x + 1, oy + 1, pz2, Material.STONE_BRICKS);
            }
        }

        int z = oz + wid / 2;
        for (int x = ox + 3; x < ox + len - 3; x += 2) {
            setBlock(x, oy + 1, z, Material.STONE_BRICKS);
            int shift = (x % 4 == 0) ? 1 : ((x % 6 == 0) ? -1 : 0);
            z = Math.max(oz + 2, Math.min(oz + wid - 3, z + shift));
        }
    }

    private void buildCaveShaft(int x, int surfaceY, int caveTopY, int z) {
        for (int y = caveTopY; y <= surfaceY; y++) {
            setBlock(x, y, z, Material.AIR);
            setBlock(x + 1, y, z, Material.AIR);
        }
        for (int y = caveTopY + 1; y <= surfaceY; y++) {
            setBlock(x, y, z + 1, Material.LADDER);
        }
        setBlock(x, surfaceY + 1, z, Material.AIR);
        setBlock(x + 1, surfaceY + 1, z, Material.AIR);
        setBlock(x, surfaceY + 2, z, Material.AIR);
        setBlock(x + 1, surfaceY + 2, z, Material.AIR);

        placeSign(x, surfaceY + 3, z, "ПЕЩЕРА", "испытание", "Прыгай по", "платформам!");
    }

    private void buildCaveExit(int x, int caveY, int surfaceY, int z) {
        for (int y = caveY; y <= surfaceY + 1; y++) {
            setBlock(x, y, z, Material.AIR);
            setBlock(x + 1, y, z, Material.AIR);
        }
        for (int y = caveY + 1; y <= surfaceY; y++) {
            setBlock(x + 1, y, z, Material.LADDER);
        }
        setBlock(x, caveY + 1, z, Material.STONE_BRICKS);

        int px = x;
        int py = surfaceY;
        int pz = z;
        fillBox(px - 1, py, pz - 1, 5, 3, 4, Material.AIR, false);
        fillBox(px - 1, py, pz - 1, 5, 1, 4, Material.STONE_BRICKS, false);
        placeSign(px + 1, py + 1, pz - 1, "ВЫХОД", "Иди к свету!", "", "");
    }


    private void setBlock(int x, int y, int z, Material mat) {
        world.getBlockAt(x, y, z).setType(mat, false);
    }

    private void fillBox(int x, int y, int z, int w, int h, int d, Material mat, boolean hollow) {
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < h; dy++) {
                for (int dz = 0; dz < d; dz++) {
                    boolean isWall = dx == 0 || dx == w-1 || dy == 0 || dy == h-1 || dz == 0 || dz == d-1;
                    if (!hollow || isWall) {
                        setBlock(x + dx, y + dy, z + dz, mat);
                    }
                }
            }
        }
    }

    private void flattenArea(int x, int y, int z, int w, int d) {
        for (int dx = 0; dx < w; dx++) {
            for (int dz = 0; dz < d; dz++) {
                for (int dy = -2; dy <= 10; dy++) {
                    Block block = world.getBlockAt(x + dx, y + dy, z + dz);
                    if (block.getType() != Material.BEDROCK) {
                        if (dy <= 0) {
                            if (block.getType() == Material.AIR) {
                                block.setType(Material.DIRT, false);
                            }
                        } else {
                            block.setType(Material.AIR, false);
                        }
                    }
                }
            }
        }
    }

    private void placeDoor(int x, int y, int z, Material doorMat, BlockFace facing) {
        Block lower = world.getBlockAt(x, y, z);
        Block upper = world.getBlockAt(x, y + 1, z);

        lower.setType(doorMat, false);
        upper.setType(doorMat, false);

        Door lowerData = (Door) lower.getBlockData();
        lowerData.setFacing(facing);
        lowerData.setHalf(Bisected.Half.BOTTOM);
        lower.setBlockData(lowerData, false);

        Door upperData = (Door) upper.getBlockData();
        upperData.setFacing(facing);
        upperData.setHalf(Bisected.Half.TOP);
        upper.setBlockData(upperData, false);
    }

    private void placeSign(int x, int y, int z, String line1, String line2, String line3, String line4) {
        setBlock(x, y, z, Material.OAK_SIGN);
        Block signBlock = world.getBlockAt(x, y, z);
        if (signBlock.getState() instanceof Sign) {
            Sign sign = (Sign) signBlock.getState();
            sign.setLine(0, line1);
            sign.setLine(1, line2);
            sign.setLine(2, line3);
            sign.setLine(3, line4);
            sign.update(true);
        }
    }

    private ItemStack makeNote() {
        ItemStack note = new ItemStack(Material.PAPER);
        ItemMeta meta = note.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("Записка");
            List<String> lore = new ArrayList<>();
            lore.add("Добро пожаловать, странник...");
            lore.add("");
            lore.add("Первая дверь = войти в лабиринт");
            lore.add("Вторая дверь = уйти восвояси");
            meta.setLore(lore);
            note.setItemMeta(meta);
        }
        return note;
    }
}
