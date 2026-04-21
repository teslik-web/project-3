package ru.mazerunner.plugin.managers;

import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Door;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.mazerunner.plugin.MazeRunnerPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WorldGenerator {

    private final MazeRunnerPlugin plugin;
    private final PointManager pm;
    private World world;

    private static final int BASE_X = 0;
    private static final int BASE_Z = 0;
    private int BASE_Y;

    private static final int HOUSE_W = 13;
    private static final int HOUSE_D = 13;
    private static final int HOUSE_H = 6;
    private static final int CONN_GAP = 4;

    private static final int MAZE_COLS = 15;
    private static final int MAZE_ROWS = 15;
    private static final int MAZE_H    = 4;
    private boolean[][] mazeGrid;
    private int gridW, gridH;

    private static final int CAVE_W  = 44;
    private static final int CAVE_D  = 14;
    private static final int CAVE_H  = 8;
    private static final int CAVE_DY = -18;

    private static final int VROOM_W = 11;
    private static final int VROOM_D = 11;
    private static final int VROOM_H = 6;

    private int mazeOX, mazeOY, mazeOZ;
    private int endRX, endRY, endRZ;
    private int shaftX, shaftZ;
    private int caveOX, caveOY, caveOZ;
    private int platX,  platY,  platZ;
    private int vroomX, vroomY, vroomZ;

    public WorldGenerator(MazeRunnerPlugin plugin) {
        this.plugin = plugin;
        this.pm = plugin.getPointManager();
    }

    public void generateAll() {
        world = Bukkit.getWorlds().get(0);

        int surfaceY = world.getHighestBlockYAt(BASE_X, BASE_Z);
        BASE_Y = surfaceY + 1;
        plugin.getLogger().info("[MazeRunner] Поверхность на Y=" + surfaceY
            + ", строю от Y=" + BASE_Y);

        calcCoords();

        clearAll();

        buildHouse();
        buildConnector();
        buildMaze();
        buildEndRoom();
        buildShaft();
        buildCave();
        buildVictoryRoom();

        plugin.getLogger().info("[MazeRunner] ✔ Генерация завершена! BASE_Y=" + BASE_Y);
    }

    private void calcCoords() {
        gridW = MAZE_COLS * 2 + 1; // 31
        gridH = MAZE_ROWS * 2 + 1; // 31

        mazeOX = BASE_X + HOUSE_W + CONN_GAP;
        mazeOY = BASE_Y;
        mazeOZ = BASE_Z;

        endRX = mazeOX + gridW + 2;
        endRY = BASE_Y;
        endRZ = mazeOZ + MAZE_ROWS - 4;

        shaftX = endRX + 4;
        shaftZ = endRZ + 4;

        caveOX = shaftX - 4;
        caveOY = BASE_Y + CAVE_DY;
        caveOZ = shaftZ - 6;

        platX = caveOX + CAVE_W - 4;
        platY = caveOY + 2;
        platZ = caveOZ + CAVE_D / 2;

        vroomX = platX + 7;
        vroomY = caveOY + 2;
        vroomZ = platZ - VROOM_D / 2;

        plugin.getLogger().info("[MazeRunner] BASE_Y=" + BASE_Y
            + " mazeOX=" + mazeOX + " gridW=" + gridW
            + " endRX=" + endRX + " caveOY=" + caveOY
            + " platX=" + platX + " vroomX=" + vroomX);
    }

    private void clearAll() {
        int x1 = BASE_X - 3,       x2 = vroomX + VROOM_W + 5;
        int z1 = BASE_Z - 3,       z2 = mazeOZ + gridH + 5;
        int y1 = caveOY - 5,       y2 = BASE_Y + 20;

        plugin.getLogger().info("[MazeRunner] Очистка: X[" + x1 + "→" + x2
            + "] Y[" + y1 + "→" + y2 + "] Z[" + z1 + "→" + z2 + "]");

        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                for (int y = y1; y <= y2; y++) {
                    Block b = world.getBlockAt(x, y, z);
                    if (y < caveOY - 2) {
                        b.setType(Material.STONE, false);
                    } else if (y < BASE_Y - 1) {
                        b.setType(Material.STONE, false);
                    } else if (y == BASE_Y - 1) {
                        b.setType(Material.DIRT, false);
                    } else {
                        b.setType(Material.AIR, false);
                    }
                }
            }
        }
    }

    private void buildHouse() {
        int x = BASE_X, y = BASE_Y, z = BASE_Z;

        fillSolid(x, y - 1, z, HOUSE_W, 1, HOUSE_D, Material.STONE_BRICKS);
        fillHollow(x, y, z, HOUSE_W, HOUSE_H, HOUSE_D, Material.STONE_BRICKS);
        fillSolid(x+1, y, z+1, HOUSE_W-2, 1, HOUSE_D-2, Material.STONE_BRICK_SLAB);
        fillSolid(x+1, y+1, z+1, HOUSE_W-2, HOUSE_H-2, HOUSE_D-2, Material.AIR);
        fillSolid(x, y+HOUSE_H, z, HOUSE_W, 1, HOUSE_D, Material.STONE_BRICKS);

        setBlock(x+3, y+HOUSE_H-1, z+3, Material.GLOWSTONE);
        setBlock(x+9, y+HOUSE_H-1, z+9, Material.GLOWSTONE);
        setBlock(x+3, y+HOUSE_H-1, z+9, Material.GLOWSTONE);
        setBlock(x+9, y+HOUSE_H-1, z+3, Material.GLOWSTONE);

        int mc = HOUSE_D / 2;
        for (int dz2 = mc-2; dz2 <= mc+2; dz2++) setBlock(x+HOUSE_W/2, y+1, z+dz2, Material.RED_CARPET);
        for (int dx2 = 3; dx2 <= HOUSE_W-4;  dx2++) setBlock(x+dx2, y+1, z+mc, Material.RED_CARPET);

        setBlock(x+4, y+2, z,              Material.GLASS_PANE);
        setBlock(x+8, y+2, z,              Material.GLASS_PANE);
        setBlock(x+4, y+2, z+HOUSE_D-1,   Material.GLASS_PANE);
        setBlock(x+8, y+2, z+HOUSE_D-1,   Material.GLASS_PANE);
        setBlock(x,   y+2, z+4,            Material.GLASS_PANE);
        setBlock(x,   y+2, z+8,            Material.GLASS_PANE);

        int d1x = x+HOUSE_W-1, d1z = z+HOUSE_D/2;
        setBlock(d1x, y+1, d1z, Material.AIR);
        setBlock(d1x, y+2, d1z, Material.AIR);
        placeDoor(d1x, y+1, d1z, BlockFace.EAST);
        placeWallSign(d1x-1, y+2, d1z, BlockFace.WEST, "§6► ЛАБИРИНТ", "§7Начать игру");

        int d2x = x+4, d2z = z;
        setBlock(d2x, y+1, d2z, Material.AIR);
        setBlock(d2x, y+2, d2z, Material.AIR);
        placeDoor(d2x, y+1, d2z, BlockFace.NORTH);
        placeWallSign(d2x, y+2, d2z+1, BlockFace.SOUTH, "§c✗ ВЫХОД", "§7Не играть");

        int cx = x+HOUSE_W/2, cz = z+3;
        setBlock(cx, y,   cz, Material.STONE_BRICKS);
        setBlock(cx, y+1, cz, Material.CHEST);
        final int fcx=cx, fy=y, fcz=cz;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Block b = world.getBlockAt(fcx, fy+1, fcz);
            if (b.getType() != Material.CHEST) b.setType(Material.CHEST, false);
            if (b.getState() instanceof org.bukkit.block.Chest) {
                org.bukkit.block.Chest cs = (org.bukkit.block.Chest) b.getState();
                cs.getInventory().clear();
                cs.getInventory().setItem(13, makeNote());
                cs.update(true);
            }
        }, 40L);
        placeWallSign(cx, y+2, cz-1, BlockFace.SOUTH, "! Сундук", "Прочитай записку");

        pm.savePoint(PointManager.SPAWN,       loc(x+HOUSE_W/2, y+1, z+HOUSE_D-3));
        pm.savePoint(PointManager.DOOR1,       loc(d1x, y+1, d1z));
        pm.savePoint(PointManager.DOOR2,       loc(d2x, y+1, d2z));
        pm.savePoint(PointManager.CHEST_HOUSE, loc(cx, y+1, cz));

        plugin.getLogger().info("[MazeRunner] ✔ Дом на X=" + x + " Y=" + y + " Z=" + z);
    }

    private void buildConnector() {
        int y    = BASE_Y;
        int zc   = BASE_Z + HOUSE_D/2;
        int x1   = BASE_X + HOUSE_W;
        int x2   = mazeOX;

        for (int cx = x1; cx < x2; cx++) {
            setBlock(cx, y, zc,   Material.STONE_BRICKS);
            setBlock(cx, y, zc+1, Material.STONE_BRICKS);
            setBlock(cx, y+MAZE_H+1, zc,   Material.STONE_BRICKS);
            setBlock(cx, y+MAZE_H+1, zc+1, Material.STONE_BRICKS);
            for (int h = 1; h <= MAZE_H; h++) {
                setBlock(cx, y+h, zc-1, Material.STONE_BRICKS);
                setBlock(cx, y+h, zc+2, Material.STONE_BRICKS);
                setBlock(cx, y+h, zc,   Material.AIR);
                setBlock(cx, y+h, zc+1, Material.AIR);
            }
        }
        int mid = (x1+x2)/2;
        setBlock(mid, y+2, zc-1, Material.TORCH);
    }

    private void buildMaze() {
        gridW = MAZE_COLS*2+1;
        gridH = MAZE_ROWS*2+1;
        mazeGrid = new boolean[gridW][gridH];
        for (int i=0;i<gridW;i++) for (int j=0;j<gridH;j++) mazeGrid[i][j]=true;

        Random rand = new Random(98765L);
        carvePath(rand, new boolean[MAZE_COLS][MAZE_ROWS], 0, 0);
        mazeGrid[0][MAZE_ROWS]      = false; // вход
        mazeGrid[gridW-1][MAZE_ROWS]= false; // выход

        int ox=mazeOX, oy=mazeOY, oz=mazeOZ;

        for (int gi=0;gi<gridW;gi++) {
            for (int gj=0;gj<gridH;gj++) {
                int bx=ox+gi, bz=oz+gj;
                if (mazeGrid[gi][gj]) {
                    setBlock(bx, oy, bz, Material.STONE_BRICKS);
                    for (int h=1;h<=MAZE_H;h++) setBlock(bx, oy+h, bz, Material.COBBLESTONE);
                    setBlock(bx, oy+MAZE_H+1, bz, Material.STONE_BRICKS);
                } else {
                    setBlock(bx, oy, bz, Material.STONE_BRICKS);
                    for (int h=1;h<=MAZE_H;h++) setBlock(bx, oy+h, bz, Material.AIR);
                    setBlock(bx, oy+MAZE_H+1, bz, Material.STONE_BRICKS);
                }
            }
        }
        for (int ci=0;ci<MAZE_COLS;ci+=3) {
            for (int cj=0;cj<MAZE_ROWS;cj+=3) {
                int gi=ci*2+1, gj=cj*2+1;
                if (!mazeGrid[gi][gj])
                    setBlock(ox+gi, oy+MAZE_H+1, oz+gj, Material.GLOWSTONE);
            }
        }

        Random tr = new Random(55555L);
        int traps=0;
        for (int ci=0;ci<MAZE_COLS;ci++) for (int cj=0;cj<MAZE_ROWS;cj++) {
            int gi=ci*2+1, gj=cj*2+1;
            if (!mazeGrid[gi][gj] && tr.nextInt(5)==0) {
                setBlock(ox+gi, oy+1, oz+gj, Material.STONE_PRESSURE_PLATE);
                traps++;
            }
        }
        plugin.getLogger().info("[MazeRunner] Ловушек: "+traps);

        Random mr = new Random(77777L);
        int z2=0,sk=0,sp=0;
        for (int ci=0;ci<MAZE_COLS;ci++) for (int cj=0;cj<MAZE_ROWS;cj++) {
            int gi=ci*2+1, gj=cj*2+1;
            if (!mazeGrid[gi][gj]) {
                int r=mr.nextInt(10);
                if      (r==0&&z2<15) { world.spawnEntity(loc(ox+gi,oy+1,oz+gj),EntityType.ZOMBIE);   z2++; }
                else if (r==1&&sk<10) { world.spawnEntity(loc(ox+gi,oy+1,oz+gj),EntityType.SKELETON); sk++; }
                else if (r==2&&sp<7)  { world.spawnEntity(loc(ox+gi,oy+1,oz+gj),EntityType.SPIDER);   sp++; }
            }
        }

        int eGJ = MAZE_ROWS;
        for (int h=1;h<=MAZE_H;h++) {
            setBlock(ox,         oy+h, oz+eGJ, Material.AIR);
            setBlock(ox+gridW-1, oy+h, oz+eGJ, Material.AIR);
        }

        pm.savePoint(PointManager.MAZE_START, loc(ox+2, oy+1, oz+eGJ));
        plugin.getLogger().info("[MazeRunner] ✔ Лабиринт 31×31 на X="+ox+" Y="+oy);
    }

    private void carvePath(Random rand, boolean[][] vis, int cx, int cz) {
        vis[cx][cz]=true;
        mazeGrid[cx*2+1][cz*2+1]=false;
        int[][] dirs={{1,0},{-1,0},{0,1},{0,-1}};
        for (int i=3;i>0;i--) { int j=rand.nextInt(i+1); int[]t=dirs[i];dirs[i]=dirs[j];dirs[j]=t; }
        for (int[]d:dirs) {
            int nx=cx+d[0],nz=cz+d[1];
            if (nx>=0&&nx<MAZE_COLS&&nz>=0&&nz<MAZE_ROWS&&!vis[nx][nz]) {
                mazeGrid[cx*2+1+d[0]][cz*2+1+d[1]]=false;
                carvePath(rand,vis,nx,nz);
            }
        }
    }

    private void buildEndRoom() {
        int rx=endRX, ry=endRY, rz=endRZ;
        int rw=9, rd=9, rh=5;
        int exitBZ = mazeOZ+MAZE_ROWS;

        for (int cx=mazeOX+gridW-1; cx<=rx; cx++) {
            setBlock(cx, ry, exitBZ,   Material.STONE_BRICKS);
            setBlock(cx, ry, exitBZ+1, Material.STONE_BRICKS);
            for (int h=1;h<=rh-1;h++) {
                setBlock(cx, ry+h, exitBZ-1, Material.STONE_BRICKS);
                setBlock(cx, ry+h, exitBZ+2, Material.STONE_BRICKS);
                setBlock(cx, ry+h, exitBZ,   Material.AIR);
                setBlock(cx, ry+h, exitBZ+1, Material.AIR);
            }
            setBlock(cx, ry+rh, exitBZ,   Material.STONE_BRICKS);
            setBlock(cx, ry+rh, exitBZ+1, Material.STONE_BRICKS);
        }

        fillHollow(rx, ry, rz, rw, rh, rd, Material.CHISELED_STONE_BRICKS);
        fillSolid(rx+1, ry+1, rz+1, rw-2, rh-2, rd-2, Material.AIR);
        fillSolid(rx+1, ry,   rz+1, rw-2, 1,    rd-2, Material.GOLD_BLOCK);
        fillSolid(rx+1, ry+rh-1, rz+1, rw-2, 1, rd-2, Material.GLOWSTONE);

        for (int h=1;h<=rh-1;h++) {
            setBlock(rx, ry+h, exitBZ,   Material.AIR);
            setBlock(rx, ry+h, exitBZ+1, Material.AIR);
        }

        int cx=rx+rw/2, cz=rz+rd/2;
        setBlock(cx, ry, cz, Material.GOLD_BLOCK);
        setBlock(cx, ry+1, cz, Material.CHEST);
        final int fcx=cx, fry=ry, fcz=cz;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Block b=world.getBlockAt(fcx,fry+1,fcz);
            if (b.getType()!=Material.CHEST) b.setType(Material.CHEST,false);
            if (b.getState() instanceof org.bukkit.block.Chest) {
                org.bukkit.block.Chest cs=(org.bukkit.block.Chest)b.getState();
                cs.getInventory().clear();
                cs.getInventory().setItem(13, new ItemStack(Material.DIAMOND));
                cs.update(true);
            }
        }, 50L);
        placeWallSign(cx, ry+2, cz-1, BlockFace.SOUTH, "§b★ ФИНАЛ ★", "§7Возьми алмаз...");

        pm.savePoint(PointManager.MAZE_END,   loc(rx+2, ry+1, exitBZ));
        pm.savePoint(PointManager.CHEST_MAZE, loc(cx, ry+1, cz));
        plugin.getLogger().info("[MazeRunner] ✔ Финальная комната на X="+rx+" Y="+ry);
    }

    private void buildShaft() {
        int sx=shaftX, sz=shaftZ;
        int topY=BASE_Y+1, botY=caveOY+CAVE_H-2;

        for (int y=botY; y<=topY; y++) {
            for (int dx=-1;dx<=2;dx++) {
                setBlock(sx+dx, y, sz-1, Material.STONE_BRICKS);
                setBlock(sx+dx, y, sz+2, Material.STONE_BRICKS);
            }
            setBlock(sx-1,y,sz,  Material.STONE_BRICKS);
            setBlock(sx-1,y,sz+1,Material.STONE_BRICKS);
            setBlock(sx+2,y,sz,  Material.STONE_BRICKS);
            setBlock(sx+2,y,sz+1,Material.STONE_BRICKS);
            setBlock(sx,  y,sz,  Material.AIR);
            setBlock(sx+1,y,sz,  Material.AIR);
            setBlock(sx,  y,sz+1,Material.AIR);
            setBlock(sx+1,y,sz+1,Material.AIR);
        }
        for (int y=botY;y<topY;y++) setBlock(sx,y,sz+1,Material.LADDER);

        setBlock(sx,   botY+1,sz,  Material.AIR);
        setBlock(sx+1, botY+1,sz,  Material.AIR);
        setBlock(sx,   botY+1,sz+1,Material.AIR);
        setBlock(sx+1, botY+1,sz+1,Material.AIR);

        setBlock(sx,   caveOY+CAVE_H-2,sz,  Material.STONE_BRICKS);
        setBlock(sx+1, caveOY+CAVE_H-2,sz,  Material.STONE_BRICKS);
        setBlock(sx,   caveOY+CAVE_H-2,sz+1,Material.STONE_BRICKS);
        setBlock(sx+1, caveOY+CAVE_H-2,sz+1,Material.STONE_BRICKS);

        plugin.getLogger().info("[MazeRunner] ✔ Шахт X="+sx+" Y="+botY+"→"+topY);
    }

    private void buildCave() {
        int ox=caveOX, oy=caveOY, oz=caveOZ;

        fillHollow(ox, oy, oz, CAVE_W, CAVE_H, CAVE_D, Material.STONE_BRICKS);

        fillSolid(ox+1,oy+1,oz+1, CAVE_W-2,CAVE_H-2,CAVE_D-2, Material.AIR);

        fillSolid(ox+1,oy+1,oz+1, CAVE_W-2,1,CAVE_D-2, Material.LAVA);

        fillSolid(ox+1,oy+CAVE_H-1,oz+1, CAVE_W-2,1,CAVE_D-2, Material.GLOWSTONE);

        for (int dx=1;dx<CAVE_W-1;dx++) for (int dz=1;dz<CAVE_D-1;dz++) {
            if (dx==1||dx==CAVE_W-2) for (int h=2;h<=CAVE_H-2;h++) setBlock(ox+dx,oy+h,oz+dz,Material.MOSSY_COBBLESTONE);
            if (dz==1||dz==CAVE_D-2) for (int h=2;h<=CAVE_H-2;h++) setBlock(ox+dx,oy+h,oz+dz,Material.MOSSY_COBBLESTONE);
        }

        buildCavePlatforms(ox,oy,oz);

        setBlock(shaftX,   oy+CAVE_H-1,shaftZ,  Material.AIR);
        setBlock(shaftX+1, oy+CAVE_H-1,shaftZ,  Material.AIR);
        setBlock(shaftX,   oy+CAVE_H-1,shaftZ+1,Material.AIR);
        setBlock(shaftX+1, oy+CAVE_H-1,shaftZ+1,Material.AIR);

        platY = oy+2;
        fillSolid(platX-1, platY-1, platZ-1, 3,1,3, Material.STONE_BRICKS);
        fillSolid(platX-1, platY,   platZ-1, 3,CAVE_H-3,3, Material.AIR);
        setBlock(platX, platY, platZ, Material.STONE_PRESSURE_PLATE);
        setBlock(platX, oy+CAVE_H-1, platZ, Material.GLOWSTONE);
        placeWallSign(platX-1,platY+1,platZ, BlockFace.EAST, "ВЫХОД","Встань на плиту!");
        placeWallSign(platX+1,platY+1,platZ, BlockFace.WEST, "ВЫХОД","Встань на плиту!");

        buildExitTunnel(oy);

        pm.savePoint(PointManager.CAVE_START,      loc(shaftX, oy+CAVE_H-2, shaftZ));
        pm.savePoint(PointManager.CAVE_EXIT_PLATE, loc(platX, platY, platZ));
        plugin.getLogger().info("[MazeRunner] ✔ Пещера на X="+ox+" Y="+oy+" Z="+oz);
    }

    private void buildCavePlatforms(int ox, int oy, int oz) {
        Random rand = new Random(33333L);
        int ph  = oy + 2;
        int midZ = oz + CAVE_D / 2;

        int startPX = shaftX - ox;
        for (int dx=-1;dx<=1;dx++)
            for (int dz2=-1;dz2<=1;dz2++)
                setBlock(ox+startPX+dx, ph, oz+CAVE_D/2+dz2, Material.STONE_BRICKS);

        int[] zOff = {0, 2, -2, 1, -1, 3, -3, 2, -1, 0, 1, -2, 2, -1, 1, -3, 0, 2};
        int curZ = midZ;
        int px  = ox + startPX + 3;
        for (int i = 0; i < zOff.length && px < platX - 3; i++, px += 3) {
            curZ += zOff[i];
            if (curZ < oz+2)       curZ = oz+2;
            if (curZ > oz+CAVE_D-4) curZ = oz+CAVE_D-4;
            setBlock(px, ph, curZ, Material.STONE_BRICKS);
            if (rand.nextInt(3) != 0) {
                int ext = rand.nextBoolean() ? 1 : -1;
                int epz = curZ + ext;
                if (epz >= oz+1 && epz <= oz+CAVE_D-2)
                    setBlock(px, ph, epz, Material.STONE_BRICKS);
            }
        }
        int mpx = ox + startPX + 4;
        for (int i=0; i<10 && mpx < platX-4; i++, mpx+=4) {
            int mpz = oz + 2 + rand.nextInt(CAVE_D-5);
            setBlock(mpx, ph, mpz, Material.MAGMA_BLOCK);
            if (rand.nextBoolean()) setBlock(mpx, ph, mpz+1, Material.MAGMA_BLOCK);
        }

        for (int dx=-1;dx<=1;dx++)
            for (int dz2=-1;dz2<=1;dz2++)
                setBlock(platX+dx, ph, platZ+dz2, Material.STONE_BRICKS);
    }

    private void buildExitTunnel(int caveOY) {
        int ty = caveOY + 2;
        int tz = platZ;
        for (int tx = platX+1; tx < vroomX; tx++) {
            setBlock(tx, ty-1, tz,   Material.STONE_BRICKS);
            setBlock(tx, ty-1, tz+1, Material.STONE_BRICKS);
            setBlock(tx, ty+3, tz,   Material.STONE_BRICKS);
            setBlock(tx, ty+3, tz+1, Material.STONE_BRICKS);
            for (int h=0;h<=3;h++) {
                setBlock(tx, ty+h, tz-1, Material.STONE_BRICKS);
                setBlock(tx, ty+h, tz+2, Material.STONE_BRICKS);
                setBlock(tx, ty+h, tz,   Material.AIR);
                setBlock(tx, ty+h, tz+1, Material.AIR);
            }
            if ((tx-platX)%5==0) setBlock(tx, ty+2, tz-1, Material.TORCH);
        }
    }

    private void buildVictoryRoom() {
        int ty = caveOY + 2;
        int vx = vroomX, vz = vroomZ;
        int vw = VROOM_W, vd = VROOM_D, vh = VROOM_H;

        fillHollow(vx, ty-1, vz, vw, vh, vd, Material.GOLD_BLOCK);
        fillSolid(vx+1, ty,   vz+1, vw-2, vh-2, vd-2, Material.AIR);
        fillSolid(vx+1, ty-1, vz+1, vw-2, 1,    vd-2, Material.POLISHED_GRANITE);
        fillSolid(vx+1, ty+vh-2, vz+1, vw-2, 1, vd-2, Material.GLOWSTONE);

        for (int dx=1;dx<vw-1;dx++)
            for (int dz=1;dz<vd-1;dz++)
                setBlock(vx+dx, ty, vz+dz, Material.RED_CARPET);

        setBlock(vx+1,    ty+2, vz+1,    Material.TORCH);
        setBlock(vx+1,    ty+2, vz+vd-2, Material.TORCH);
        setBlock(vx+vw-2, ty+2, vz+1,    Material.TORCH);
        setBlock(vx+vw-2, ty+2, vz+vd-2, Material.TORCH);

        for (int h=0;h<=3;h++) {
            setBlock(vx, ty+h, platZ,   Material.AIR);
            setBlock(vx, ty+h, platZ+1, Material.AIR);
        }

        int cx = vx+vw/2, cz = vz+vd/2;
        setBlock(cx, ty, cz, Material.POLISHED_GRANITE);
        setBlock(cx, ty+1, cz, Material.CHEST);
        final int fcx=cx, fty=ty, fcz=cz;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Block b = world.getBlockAt(fcx, fty+1, fcz);
            if (b.getType()!=Material.CHEST) b.setType(Material.CHEST,false);
            if (b.getState() instanceof org.bukkit.block.Chest) {
                org.bukkit.block.Chest cs=(org.bukkit.block.Chest)b.getState();
                cs.getInventory().clear();
                cs.getInventory().setItem(4,  new ItemStack(Material.DIAMOND,3));
                cs.getInventory().setItem(13, new ItemStack(Material.DIAMOND,4));
                cs.getInventory().setItem(22, new ItemStack(Material.DIAMOND,3));
                cs.update(true);
            }
        }, 60L);
        placeWallSign(cx, ty+2, cz-1, BlockFace.SOUTH, " НАГРАДА ","Открой сундук!");

        pm.savePoint(PointManager.VICTORY_ROOM,  loc(cx, ty+1, cz+2));
        pm.savePoint(PointManager.CHEST_VICTORY, loc(cx, ty+1, cz));
        plugin.getLogger().info("[MazeRunner] ✔ Комната победы на X="+vx+" Y="+ty);
    }


    private void setBlock(int x,int y,int z,Material mat){world.getBlockAt(x,y,z).setType(mat,false);}
    private Location loc(int x,int y,int z){return new Location(world,x+0.5,y,z+0.5);}

    private void fillSolid(int x,int y,int z,int w,int h,int d,Material mat){
        for(int dx=0;dx<w;dx++) for(int dy=0;dy<h;dy++) for(int dz=0;dz<d;dz++)
            setBlock(x+dx,y+dy,z+dz,mat);
    }

    private void fillHollow(int x,int y,int z,int w,int h,int d,Material mat){
        for(int dx=0;dx<w;dx++) for(int dy=0;dy<h;dy++) for(int dz=0;dz<d;dz++)
            if(dx==0||dx==w-1||dy==0||dy==h-1||dz==0||dz==d-1) setBlock(x+dx,y+dy,z+dz,mat);
    }

    private void placeDoor(int x,int y,int z,BlockFace facing){
        Block lo=world.getBlockAt(x,y,z), hi=world.getBlockAt(x,y+1,z);
        lo.setType(Material.OAK_DOOR,false); hi.setType(Material.OAK_DOOR,false);
        Door ld=(Door)lo.getBlockData(); ld.setFacing(facing); ld.setHalf(Bisected.Half.BOTTOM); lo.setBlockData(ld,false);
        Door ud=(Door)hi.getBlockData(); ud.setFacing(facing); ud.setHalf(Bisected.Half.TOP);    hi.setBlockData(ud,false);
    }

    private void placeWallSign(int x,int y,int z,BlockFace facing,String l1,String l2){
        setBlock(x,y,z,Material.OAK_WALL_SIGN);
        Block b=world.getBlockAt(x,y,z);
        try{
            org.bukkit.block.data.type.WallSign ws=(org.bukkit.block.data.type.WallSign)b.getBlockData();
            ws.setFacing(facing); b.setBlockData(ws,false);
        }catch(Exception ignored){}
        if(b.getState() instanceof Sign){
            Sign s=(Sign)b.getState(); s.setLine(0,l1); s.setLine(1,l2); s.update(true);
        }
    }

    private ItemStack makeNote(){
        ItemStack n=new ItemStack(Material.PAPER);
        ItemMeta m=n.getItemMeta();
        if(m!=null){
            m.setDisplayName("Записка");
            List<String> lore=new ArrayList<>();
            lore.add("Добро пожаловать, странник...");
            lore.add(""); lore.add("Первая дверь → лабиринт");
            lore.add("Вторая дверь → уйти");
            m.setLore(lore); n.setItemMeta(m);
        }
        return n;
    }
}
