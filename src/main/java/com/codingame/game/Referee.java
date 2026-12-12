package com.codingame.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import com.codingame.gameengine.core.AbstractPlayer.TimeoutException;
import com.codingame.gameengine.core.AbstractReferee;
import com.codingame.gameengine.core.GameManager;
import com.codingame.gameengine.core.MultiplayerGameManager;
import com.codingame.gameengine.module.endscreen.EndScreenModule;
import com.codingame.gameengine.module.entities.Circle;
import com.codingame.gameengine.module.entities.Curve;
import com.codingame.gameengine.module.entities.GraphicEntityModule;
import com.codingame.gameengine.module.entities.Group;
import com.codingame.gameengine.module.entities.Polygon;
import com.codingame.gameengine.module.entities.Rectangle;
import com.codingame.gameengine.module.entities.Sprite;
import com.codingame.gameengine.module.entities.Text;
import com.codingame.gameengine.module.toggle.ToggleModule;
import com.codingame.gameengine.module.tooltip.TooltipModule;
import com.google.inject.Inject;

public class Referee extends AbstractReferee {
    private static final int[][] LABYRINTH_SIZES = {
        {9, 9},
        {11, 9},
        {11, 11},
        {13, 11},
        {13, 13}
    };
    public static final int MAX_TURNS = 100;
    private static final int MAX_SANCTUM_HP = 40;
    private static final int MAX_MINION_SLOTS = 12;
    private static final int COLOR_NEUTRAL = 0x94a3b8;

    private static final int[] DX = {0, 1, 0, -1};
    private static final int[] DY = {-1, 0, 1, 0};
    private static final int WALL_N = 1;
    private static final int WALL_E = 2;
    private static final int WALL_S = 4;
    private static final int WALL_W = 8;

    public enum MinionType {
        HOUND(2, 12, 6, 1, "minion_hound.png", "H"),
        GUARD(3, 24, 8, 1, "monster_skeleton.png", "G"),
        WRAITH(4, 16, 7, 2, "minion_wraith.png", "W");

        public final int cost;
        public final int maxHp;
        public final int atk;
        public final int range;
        public final String sprite;
        public final String code;

        MinionType(int cost, int maxHp, int atk, int range, String sprite, String code) {
            this.cost = cost;
            this.maxHp = maxHp;
            this.atk = atk;
            this.range = range;
            this.sprite = sprite;
            this.code = code;
        }
    }

    public static class Pentagram {
        int id;
        int x, y;
        int owner; // -1=neutral, 0=p0, 1=p1
        int sanctumOwner; // -1=ordinary pentagram, 0/1=Sanctum belonging to player 0/1
        Circle auraCircle;
        Polygon debugHex;
        Polygon sanctumCrest;
        Rectangle sanctumHpBar;
        Group group;
    }

    public static class MinionSlot {
        int id;
        boolean active;
        Player owner;
        MinionType type;
        int x, y;
        int hp;
        int activationsThisTurn;
        boolean summonedThisTurn;

        // Dual-Mode PixiJS Graphics (pre-allocated pool)
        Group rootGroup;
        Circle aura;
        Sprite sprite;
        Rectangle hpBar;
        Polygon debugShape;
        Text debugText;
    }

    private enum CommandKind {
        WAIT, SUMMON, ACTIVATE, MSG
    }

    private static class ParsedCommand {
        final CommandKind kind;
        final int pid;
        final MinionType type;
        final int mid;
        final int tx;
        final int ty;
        final String message;

        ParsedCommand(CommandKind kind, int pid, MinionType type, int mid, int tx, int ty, String message) {
            this.kind = kind;
            this.pid = pid;
            this.type = type;
            this.mid = mid;
            this.tx = tx;
            this.ty = ty;
            this.message = message;
        }
    }

    @Inject private MultiplayerGameManager<Player> gameManager;
    @Inject private GraphicEntityModule graphicEntityModule;
    @Inject private TooltipModule tooltipModule;
    @Inject private EndScreenModule endScreenModule;
    @Inject private ToggleModule toggleModule;

    private int width = 11;
    private int height = 11;
    private int cellSize = 76;
    private int originX = (1920 - 11 * 76) / 2;
    private int originY = (1080 - 11 * 76) / 2 + 25;
    private int[][] wallMask; // Bitmask: N=1, E=2, S=4, W=8
    private final List<Pentagram> pentagrams = new ArrayList<>();
    private final List<MinionSlot> minionPool = new ArrayList<>();
    private Text turnText;
    private int leagueLevel;
    private int nextMinionId = 0;

    private int cellX(int x) {
        return originX + x * cellSize + cellSize / 2;
    }

    private int cellY(int y) {
        return originY + y * cellSize + cellSize / 2;
    }

    @Override
    public void init() {
        Random rng = gameManager.getRandom();
        leagueLevel = Math.max(1, gameManager.getLeagueLevel());
        int publicLeagueLevel = 4 - leagueLevel;

        int[] dims = LABYRINTH_SIZES[rng.nextInt(LABYRINTH_SIZES.length)];
        width = dims[0];
        height = dims[1];
        wallMask = new int[height][width];
        cellSize = Math.min(836 / width, 836 / height);
        originX = (1920 - width * cellSize) / 2;
        originY = (1080 - height * cellSize) / 2 + 25;

        gameManager.setMaxTurns(MAX_TURNS);
        gameManager.setFirstTurnMaxTime(1000);
        gameManager.setTurnMaxTime(50);
        gameManager.setFrameDuration(550);

        int midY = height / 2;
        Player p0 = gameManager.getPlayer(0);
        Player p1 = gameManager.getPlayer(1);
        p0.setSanctumPos(1, midY);
        p1.setSanctumPos(width - 2, midY);

        generateLabyrinth(rng);
        initGraphics();

        // Spawn 1 initial GUARD for each Overlord on symmetric flank tiles
        spawnMinion(p0, MinionType.GUARD, 2, midY);
        spawnMinion(p1, MinionType.GUARD, width - 3, midY);
        for (MinionSlot m : minionPool) {
            if (m.active) m.summonedThisTurn = false;
        }
        refreshGraphics();

        for (Player player : gameManager.getActivePlayers()) {
            Player opp = gameManager.getPlayer(1 - player.getIndex());
            player.sendInputLine(String.format("%d %d %d", width, height, publicLeagueLevel));
            player.sendInputLine(String.format("%d %d %d %d",
                player.getSanctumX(), player.getSanctumY(), opp.getSanctumX(), opp.getSanctumY()));
            for (int y = 0; y < height; y++) {
                StringBuilder row = new StringBuilder(width);
                for (int x = 0; x < width; x++) {
                    row.append(Integer.toHexString(wallMask[y][x]).toUpperCase());
                }
                player.sendInputLine(row.toString());
            }
        }
    }

    private void setThinWall(int x, int y, int dir) {
        wallMask[y][x] |= (1 << dir);
        int nx = x + DX[dir], ny = y + DY[dir];
        if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
            wallMask[ny][nx] |= (1 << ((dir + 2) % 4));
        }
    }

    private void generateLabyrinth(Random rng) {
        int midX = width / 2;
        int midY = height / 2;
        for (int attempt = 0; attempt < 60; attempt++) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) wallMask[y][x] = 0;
            }
            // Perimeter outer walls
            for (int x = 0; x < width; x++) {
                wallMask[0][x] |= 1;             // N
                wallMask[height - 1][x] |= 4;    // S
            }
            for (int y = 0; y < height; y++) {
                wallMask[y][0] |= 8;             // W
                wallMask[y][width - 1] |= 2;     // E
            }

            // Symmetric thin directional walls across the labyrinth
            for (int y = 0; y < height; y++) {
                for (int x = 0; x <= midX; x++) {
                    if (x == midX && y > midY) continue;
                    // Keep direct exit from Sanctum spawns (1,midY)->(2,midY) and mirror open
                    if ((x == 1 && y == midY) || (x == 2 && y == midY)) continue;
                    if (x < width - 1 && rng.nextDouble() < 0.24) {
                        setThinWall(x, y, 1); // East wall
                        setThinWall(width - 1 - x, height - 1 - y, 3); // Symmetric West wall
                    }
                    if (y < height - 1 && rng.nextDouble() < 0.24) {
                        setThinWall(x, y, 2); // South wall
                        setThinWall(width - 1 - x, height - 1 - y, 0); // Symmetric North wall
                    }
                }
            }

            int sideX = 2 + rng.nextInt(Math.max(1, midX - 1)); // [2, midX]
            int sideY = 1 + rng.nextInt(Math.max(1, midY - 1)); // [1, midY - 1]
            buildSymmetricPentagrams(1, midY, midX, midY, sideX, sideY);

            if (isLabyrinthConnected()) {
                return;
            }
        }
        // Fallback: clear internal thin walls while preserving outer border and symmetric pentagrams
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                wallMask[y][x] = (y == 0 ? 1 : 0) | (x == width - 1 ? 2 : 0)
                    | (y == height - 1 ? 4 : 0) | (x == 0 ? 8 : 0);
            }
        }
        buildSymmetricPentagrams(1, midY, midX, midY, midX - 1, Math.max(1, midY - 2));
    }

    private void buildSymmetricPentagrams(int sX, int sY, int midX, int midY, int sideX, int sideY) {
        pentagrams.clear();
        int[][] pCoords = {
            {sX, sY, 0, 0},
            {width - 1 - sX, height - 1 - sY, 1, 1},
            {midX, midY, -1, -1},
            {sideX, sideY, -1, -1},
            {width - 1 - sideX, height - 1 - sideY, -1, -1}
        };
        for (int i = 0; i < pCoords.length; i++) {
            Pentagram p = new Pentagram();
            p.id = i;
            p.x = pCoords[i][0];
            p.y = pCoords[i][1];
            p.owner = pCoords[i][2];
            p.sanctumOwner = pCoords[i][3];
            pentagrams.add(p);
        }
    }

    private boolean isLabyrinthConnected() {
        boolean[][] vis = new boolean[height][width];
        int[][] dist = new int[height][width];
        Queue<int[]> q = new ArrayDeque<>();
        int midY = height / 2;
        vis[midY][1] = true;
        q.add(new int[]{1, midY});
        int visitedCount = 1;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            int cx = c[0], cy = c[1];
            for (int d = 0; d < 4; d++) {
                if ((wallMask[cy][cx] & (1 << d)) != 0) continue; // Blocked by thin directional wall!
                int nx = cx + DX[d], ny = cy + DY[d];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height && !vis[ny][nx]) {
                    vis[ny][nx] = true;
                    dist[ny][nx] = dist[cy][cx] + 1;
                    visitedCount++;
                    q.add(new int[]{nx, ny});
                }
            }
        }
        if (visitedCount < width * height) return false;
        for (Pentagram p : pentagrams) {
            if (!vis[p.y][p.x]) return false;
        }
        // Fair distribution check: no neutral Pentagram behind an extreme maze detour
        int maxFairDetour = width + height;
        Pentagram center = pentagrams.get(2);
        Pentagram side0 = pentagrams.get(3);
        Pentagram side1 = pentagrams.get(4);
        return dist[center.y][center.x] <= maxFairDetour
            && dist[side0.y][side0.x] <= maxFairDetour
            && dist[side1.y][side1.x] <= maxFairDetour;
    }

    private void initGraphics() {
        graphicEntityModule.createSprite()
            .setImage("background.jpg")
            .setBaseWidth(1920)
            .setBaseHeight(1080)
            .setZIndex(-20);

        graphicEntityModule.createRectangle()
            .setX(originX - 14)
            .setY(originY - 14)
            .setWidth(width * cellSize + 28)
            .setHeight(height * cellSize + 28)
            .setFillColor(0x0b0e17)
            .setAlpha(0.90)
            .setLineWidth(4)
            .setLineColor(0x553c9a)
            .setZIndex(-15);

        graphicEntityModule.createText("OVERLORD'S LABYRINTH")
            .setX(960)
            .setY(40)
            .setAnchor(0.5)
            .setFontFamily("Lato")
            .setFontSize(42)
            .setFillColor(0xd6bcfa)
            .setStrokeThickness(4)
            .setStrokeColor(0x000000)
            .setZIndex(30);

        graphicEntityModule.createRectangle()
            .setX(960 - 150)
            .setY(92 - 24)
            .setWidth(300)
            .setHeight(48)
            .setFillColor(0x0b0e17)
            .setAlpha(0.86)
            .setLineWidth(2)
            .setLineColor(0x553c9a)
            .setZIndex(29);

        turnText = graphicEntityModule.createText("TURN 0 / " + MAX_TURNS)
            .setX(960)
            .setY(92)
            .setAnchor(0.5)
            .setFontFamily("Lato")
            .setFontSize(36)
            .setFillColor(0xfef08a)
            .setStrokeThickness(4)
            .setStrokeColor(0x000000)
            .setZIndex(30);

        for (Player p : gameManager.getPlayers()) {
            int idx = p.getIndex();
            int hudX = idx == 0 ? 235 : 1685;

            graphicEntityModule.createRectangle()
                .setX(hudX - 195)
                .setY(180)
                .setWidth(390)
                .setHeight(365)
                .setFillColor(0x171426)
                .setAlpha(0.90)
                .setLineWidth(4)
                .setLineColor(p.getColorToken())
                .setZIndex(20);

            graphicEntityModule.createSprite()
                .setImage(p.getAvatarToken())
                .setX(hudX)
                .setY(250)
                .setAnchor(0.5)
                .setBaseWidth(86)
                .setBaseHeight(86)
                .setZIndex(22);

            graphicEntityModule.createText(p.getNicknameToken())
                .setX(hudX)
                .setY(325)
                .setAnchor(0.5)
                .setFontFamily("Lato")
                .setFontSize(36)
                .setFillColor(p.getColorToken())
                .setZIndex(22);

            Text scoreTxt = graphicEntityModule.createText("SCORE: 0")
                .setX(hudX)
                .setY(390)
                .setAnchor(0.5)
                .setFontFamily("Lato")
                .setFontSize(40)
                .setFillColor(0xf6e05e)
                .setZIndex(22);
            p.setScoreText(scoreTxt);

            Text statusTxt = graphicEntityModule.createText("SANCTUM: 40 HP")
                .setX(hudX)
                .setY(448)
                .setAnchor(0.5)
                .setFontFamily("Lato")
                .setFontSize(36)
                .setFillColor(0xd6bcfa)
                .setZIndex(22);
            p.setStatusText(statusTxt);

            Text msgTxt = graphicEntityModule.createText("")
                .setX(hudX)
                .setY(506)
                .setAnchor(0.5)
                .setFontFamily("Lato")
                .setFontSize(22)
                .setFillColor(0xcbd5e1)
                .setZIndex(22);
            p.setMessageText(msgTxt);
        }

        // Tiles & Directional Thin Walls (Dual-Mode)
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int cx = cellX(x), cy = cellY(y);
                String img = ((x + y) % 2 == 0) ? "floor1.png" : "floor2.png";
                Sprite ts = graphicEntityModule.createSprite()
                    .setImage(img)
                    .setX(cx)
                    .setY(cy)
                    .setAnchor(0.5)
                    .setBaseWidth(cellSize)
                    .setBaseHeight(cellSize)
                    .setZIndex(1);
                toggleModule.displayOnToggleState(ts, "renderMode", true);

                Rectangle dt = graphicEntityModule.createRectangle()
                    .setX(cx - cellSize / 2 + 1)
                    .setY(cy - cellSize / 2 + 1)
                    .setWidth(cellSize - 2)
                    .setHeight(cellSize - 2)
                    .setFillColor(0x151824)
                    .setLineWidth(1)
                    .setLineColor(0x232738)
                    .setZIndex(1);
                toggleModule.displayOnToggleState(dt, "renderMode", false);
            }
        }

        // Draw directional thin-wall partitions on cell edges (N=1, E=2, S=4, W=8)
        int wallThick = Math.max(7, cellSize / 8);
        int dbgThick = Math.max(5, cellSize / 12);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int mask = wallMask[y][x];
                int left = originX + x * cellSize;
                int top = originY + y * cellSize;

                // Horizontal thin walls: North (outer top edge) and South
                if (y == 0 && (mask & WALL_N) != 0) {
                    drawThinWallBar(left - wallThick / 2, top - wallThick / 2, cellSize + wallThick, wallThick,
                                    left - dbgThick / 2, top - dbgThick / 2, cellSize + dbgThick, dbgThick);
                }
                if ((mask & WALL_S) != 0) {
                    int sy = top + cellSize;
                    drawThinWallBar(left - wallThick / 2, sy - wallThick / 2, cellSize + wallThick, wallThick,
                                    left - dbgThick / 2, sy - dbgThick / 2, cellSize + dbgThick, dbgThick);
                }
                // Vertical thin walls: West (outer left edge) and East
                if (x == 0 && (mask & WALL_W) != 0) {
                    drawThinWallBar(left - wallThick / 2, top - wallThick / 2, wallThick, cellSize + wallThick,
                                    left - dbgThick / 2, top - dbgThick / 2, dbgThick, cellSize + dbgThick);
                }
                if ((mask & WALL_E) != 0) {
                    int ex = left + cellSize;
                    drawThinWallBar(ex - wallThick / 2, top - wallThick / 2, wallThick, cellSize + wallThick,
                                    ex - dbgThick / 2, top - dbgThick / 2, dbgThick, cellSize + dbgThick);
                }
            }
        }

        // Pentagrams & Sanctums (Dual-Mode)
        int auraRad = Math.max(20, (int) Math.round(cellSize * 0.39));
        int runeSize = Math.max(36, (int) Math.round(cellSize * 0.68));
        int hexR = Math.max(18, (int) Math.round(cellSize * 0.36));
        int hexDx = (int) Math.round(hexR * 0.86);
        int hexDy = hexR / 2;
        for (Pentagram p : pentagrams) {
            Circle aura = graphicEntityModule.createCircle()
                .setRadius(auraRad)
                .setFillColor(COLOR_NEUTRAL)
                .setFillAlpha(0.26)
                .setLineWidth(4)
                .setLineColor(COLOR_NEUTRAL);
            Sprite rune = graphicEntityModule.createSprite()
                .setImage("fx_heal.png")
                .setAnchor(0.5)
                .setBaseWidth(runeSize)
                .setBaseHeight(runeSize);
            Group spView = graphicEntityModule.createGroup(aura, rune);
            toggleModule.displayOnToggleState(spView, "renderMode", true);

            Polygon hex = graphicEntityModule.createPolygon()
                .addPoint(0, -hexR).addPoint(hexDx, -hexDy).addPoint(hexDx, hexDy)
                .addPoint(0, hexR).addPoint(-hexDx, hexDy).addPoint(-hexDx, -hexDy)
                .setFillColor(COLOR_NEUTRAL)
                .setLineWidth(3)
                .setLineColor(0xffffff);
            toggleModule.displayOnToggleState(hex, "renderMode", false);

            p.auraCircle = aura;
            p.debugHex = hex;
            if (p.sanctumOwner >= 0) {
                int sanctumCol = gameManager.getPlayer(p.sanctumOwner).getColorToken();
                int crestR = Math.max(22, (int) Math.round(cellSize * 0.45));
                p.sanctumCrest = graphicEntityModule.createPolygon()
                    .addPoint(0, -crestR).addPoint(crestR, 0)
                    .addPoint(0, crestR).addPoint(-crestR, 0)
                    .setFillColor(sanctumCol)
                    .setFillAlpha(0.14)
                    .setLineWidth(3)
                    .setLineColor(0xf6e05e);

                int barW = Math.max(36, (int) Math.round(cellSize * 0.72));
                int barY = -cellSize / 2 + 4;
                Rectangle sHpBg = graphicEntityModule.createRectangle()
                    .setX(-barW / 2)
                    .setY(barY)
                    .setWidth(barW)
                    .setHeight(6)
                    .setFillColor(0x0b0e17)
                    .setLineWidth(1)
                    .setLineColor(0xf6e05e);
                p.sanctumHpBar = graphicEntityModule.createRectangle()
                    .setX(-barW / 2 + 1)
                    .setY(barY + 1)
                    .setWidth(barW - 2)
                    .setHeight(4)
                    .setFillColor(sanctumCol);
                p.group = graphicEntityModule.createGroup(p.sanctumCrest, spView, hex, sHpBg, p.sanctumHpBar)
                    .setX(cellX(p.x))
                    .setY(cellY(p.y))
                    .setZIndex(5);
            } else {
                p.group = graphicEntityModule.createGroup(spView, hex)
                    .setX(cellX(p.x))
                    .setY(cellY(p.y))
                    .setZIndex(4);
            }
        }

        // Pre-allocate Minion Pool (Dual-Mode: RPG Sprites vs Geometric Shapes)
        for (int i = 0; i < MAX_MINION_SLOTS; i++) {
            createMinionSlot();
        }
    }

    private MinionSlot createMinionSlot() {
        MinionSlot slot = new MinionSlot();
        slot.active = false;
        int mAuraR = Math.max(18, (int) Math.round(cellSize * 0.33));
        int mSpriteSize = Math.max(38, (int) Math.round(cellSize * 0.71));
        int barW = Math.max(30, (int) Math.round(cellSize * 0.58));
        int dbgR = Math.max(17, (int) Math.round(cellSize * 0.31));

        slot.aura = graphicEntityModule.createCircle()
            .setRadius(mAuraR)
            .setFillAlpha(0.35)
            .setLineWidth(3);
        slot.sprite = graphicEntityModule.createSprite()
            .setImage("monster_skeleton.png")
            .setAnchor(0.5)
            .setBaseWidth(mSpriteSize)
            .setBaseHeight(mSpriteSize);
        slot.hpBar = graphicEntityModule.createRectangle()
            .setX(-barW / 2)
            .setY(-cellSize / 2 + 4)
            .setWidth(barW)
            .setHeight(6)
            .setFillColor(0x48bb78);
        Group spView = graphicEntityModule.createGroup(slot.aura, slot.sprite, slot.hpBar);
        toggleModule.displayOnToggleState(spView, "renderMode", true);

        slot.debugShape = graphicEntityModule.createPolygon()
            .addPoint(0, -dbgR).addPoint(dbgR, 0).addPoint(0, dbgR).addPoint(-dbgR, 0)
            .setLineWidth(3)
            .setLineColor(0xffffff);
        slot.debugText = graphicEntityModule.createText("G")
            .setAnchor(0.5)
            .setFontFamily("Lato")
            .setFontSize(Math.max(15, (int) Math.round(cellSize * 0.26)))
            .setFillColor(0xffffff)
            .setStrokeThickness(2)
            .setStrokeColor(0x000000);
        Group dbgView = graphicEntityModule.createGroup(slot.debugShape, slot.debugText);
        toggleModule.displayOnToggleState(dbgView, "renderMode", false);

        slot.rootGroup = graphicEntityModule.createGroup(spView, dbgView)
            .setVisible(false)
            .setZIndex(10);
        minionPool.add(slot);
        return slot;
    }

    private void drawThinWallBar(int sx, int sy, int sw, int sh, int dx, int dy, int dw, int dh) {
        Rectangle spWall = graphicEntityModule.createRectangle()
            .setX(sx)
            .setY(sy)
            .setWidth(sw)
            .setHeight(sh)
            .setFillColor(0xb8a38a)
            .setLineWidth(2)
            .setLineColor(0x2b211a)
            .setZIndex(6);
        toggleModule.displayOnToggleState(spWall, "renderMode", true);

        Rectangle dbgWall = graphicEntityModule.createRectangle()
            .setX(dx)
            .setY(dy)
            .setWidth(dw)
            .setHeight(dh)
            .setFillColor(0x63b3ed)
            .setLineWidth(1)
            .setLineColor(0x1a365d)
            .setZIndex(6);
        toggleModule.displayOnToggleState(dbgWall, "renderMode", false);
    }

    private MinionSlot getMinionAt(int x, int y) {
        for (MinionSlot m : minionPool) {
            if (m.active && m.x == x && m.y == y) return m;
        }
        return null;
    }

    private MinionSlot getMinionById(int id) {
        for (MinionSlot m : minionPool) {
            if (m.active && m.id == id) return m;
        }
        return null;
    }

    private boolean spawnMinion(Player owner, MinionType type, int x, int y) {
        if (getMinionAt(x, y) != null) return false;
        MinionSlot targetSlot = null;
        for (MinionSlot slot : minionPool) {
            if (!slot.active) {
                targetSlot = slot;
                break;
            }
        }
        if (targetSlot == null) {
            targetSlot = createMinionSlot();
        }
        targetSlot.active = true;
        targetSlot.id = nextMinionId++;
        targetSlot.owner = owner;
        targetSlot.type = type;
        targetSlot.x = x;
        targetSlot.y = y;
        targetSlot.hp = type.maxHp;
        targetSlot.activationsThisTurn = 0;
        targetSlot.summonedThisTurn = true;

        int col = owner.getColorToken();
        targetSlot.aura.setFillColor(col).setLineColor(col);
        targetSlot.sprite.setImage(type.sprite);
        targetSlot.debugShape.setFillColor(col);
        targetSlot.rootGroup.setX(cellX(x)).setY(cellY(y)).setVisible(true);
        return true;
    }

    @Override
    public void gameTurn(int turn) {
        turnText.setText("TURN " + turn + " / " + MAX_TURNS);

        for (MinionSlot m : minionPool) {
            if (m.active) {
                m.activationsThisTurn = 0;
                m.summonedThisTurn = false;
            }
        }

        // Grant Energy Gems to each Overlord (9 - publicLeagueLevel + controlled Pentagrams)
        int publicLeagueLevel = 4 - leagueLevel;
        for (Player p : gameManager.getActivePlayers()) {
            int pIdx = p.getIndex();
            int ownedPents = 0;
            for (Pentagram pent : pentagrams) {
                if (pent.owner == pIdx) ownedPents++;
            }
            p.setGems(9 - publicLeagueLevel + ownedPents);
        }

        for (Player player : gameManager.getActivePlayers()) {
            sendTurnInput(player);
            player.execute();
        }

        Map<Integer, List<ParsedCommand>> playerCommands = new HashMap<>();
        for (Player player : gameManager.getActivePlayers()) {
            try {
                String line = player.getOutputs().get(0).trim();
                List<ParsedCommand> parsed = parsePlayerCommands(player, line);
                if (parsed != null) {
                    playerCommands.put(player.getIndex(), parsed);
                }
            } catch (TimeoutException e) {
                String msg = player.getNicknameToken() + " timed out!";
                gameManager.addToGameSummary(msg);
                player.deactivate(msg);
                player.setScore(-1);
            }
        }

        if (gameManager.getActivePlayers().size() < 2) {
            refreshGraphics();
            gameManager.endGame();
            return;
        }

        executeOverlordsSimultaneously(playerCommands);
        resolveCombatAndScoring();
        refreshGraphics();
        checkEndConditions();
    }

    private void sendTurnInput(Player player) {
        int myIdx = player.getIndex();
        Player opp = gameManager.getPlayer(1 - myIdx);
        player.sendInputLine(String.format("%d %d %d %d %d",
            player.getGems(), player.getSanctumHp(), opp.getSanctumHp(),
            player.getScore(), opp.getScore()));

        player.sendInputLine(String.valueOf(pentagrams.size()));
        for (Pentagram p : pentagrams) {
            int relOwner = (p.owner == -1) ? -1 : ((p.owner == myIdx) ? 0 : 1);
            player.sendInputLine(String.format("%d %d %d %d", p.id, p.x, p.y, relOwner));
        }

        List<MinionSlot> activeMinions = new ArrayList<>();
        for (MinionSlot m : minionPool) {
            if (m.active && m.owner.getIndex() == myIdx) activeMinions.add(m);
        }
        for (MinionSlot m : minionPool) {
            if (m.active && m.owner.getIndex() != myIdx) activeMinions.add(m);
        }

        player.sendInputLine(String.valueOf(activeMinions.size()));
        for (MinionSlot m : activeMinions) {
            int relOwner = (m.owner.getIndex() == myIdx) ? 0 : 1;
            player.sendInputLine(String.format("%d %d %s %d %d %d",
                m.id, relOwner, m.type.name(), m.x, m.y, m.hp));
        }
    }

    private int[] nextStep(int sx, int sy, int tx, int ty) {
        if (sx == tx && sy == ty) return new int[]{sx, sy};
        int[][] dist = new int[height][width];
        int[][][] first = new int[height][width][2];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) dist[y][x] = -1;
        }
        Queue<int[]> q = new ArrayDeque<>();
        dist[sy][sx] = 0;
        q.add(new int[]{sx, sy});
        int[] best = {sx, sy};
        int bestM = Math.abs(sx - tx) + Math.abs(sy - ty);

        while (!q.isEmpty()) {
            int[] cur = q.poll();
            int cx = cur[0], cy = cur[1];
            if (cx == tx && cy == ty) return first[cy][cx];
            for (int d = 0; d < 4; d++) {
                if ((wallMask[cy][cx] & (1 << d)) != 0) continue;
                int nx = cx + DX[d], ny = cy + DY[d];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height && dist[ny][nx] == -1) {
                    dist[ny][nx] = dist[cy][cx] + 1;
                    first[ny][nx][0] = (cx == sx && cy == sy) ? nx : first[cy][cx][0];
                    first[ny][nx][1] = (cx == sx && cy == sy) ? ny : first[cy][cx][1];
                    q.add(new int[]{nx, ny});
                    int m = Math.abs(nx - tx) + Math.abs(ny - ty);
                    if (m < bestM) {
                        bestM = m;
                        best = first[ny][nx];
                    }
                }
            }
        }
        return best;
    }

    private List<ParsedCommand> parsePlayerCommands(Player player, String line) {
        if (line.isEmpty()) {
            failInvalidCommand(player, player.getNicknameToken() + " sent an empty command line!");
            return null;
        }
        String[] actions = line.split(";", -1);
        List<ParsedCommand> parsed = new ArrayList<>();
        for (String raw : actions) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                failInvalidCommand(player, player.getNicknameToken() + " sent an invalid empty command!");
                return null;
            }
            String[] tokens = trimmed.split("\\s+");
            String cmd = tokens[0].toUpperCase();
            if ("WAIT".equals(cmd)) {
                if (tokens.length != 1) {
                    failInvalidCommand(player, player.getNicknameToken() + " sent an invalid WAIT command: " + trimmed);
                    return null;
                }
                parsed.add(new ParsedCommand(CommandKind.WAIT, -1, null, -1, 0, 0, ""));
            } else if ("MSG".equals(cmd)) {
                String msgText = trimmed.length() > 3 ? trimmed.substring(3).trim() : "";
                if (msgText.length() > 28) {
                    msgText = msgText.substring(0, 28);
                }
                parsed.add(new ParsedCommand(CommandKind.MSG, -1, null, -1, 0, 0, msgText));
            } else if ("SUMMON".equals(cmd)) {
                if (tokens.length != 3) {
                    failInvalidCommand(player, player.getNicknameToken() + " sent an invalid SUMMON command: " + trimmed);
                    return null;
                }
                try {
                    int pid = Integer.parseInt(tokens[1]);
                    MinionType type = MinionType.valueOf(tokens[2].toUpperCase());
                    parsed.add(new ParsedCommand(CommandKind.SUMMON, pid, type, -1, 0, 0, ""));
                } catch (IllegalArgumentException e) {
                    failInvalidCommand(player, player.getNicknameToken() + " sent invalid SUMMON arguments: " + trimmed);
                    return null;
                }
            } else if ("ACTIVATE".equals(cmd)) {
                if (tokens.length != 4) {
                    failInvalidCommand(player, player.getNicknameToken() + " sent an invalid ACTIVATE command: " + trimmed);
                    return null;
                }
                try {
                    int mid = Integer.parseInt(tokens[1]);
                    int tx = Integer.parseInt(tokens[2]);
                    int ty = Integer.parseInt(tokens[3]);
                    parsed.add(new ParsedCommand(CommandKind.ACTIVATE, -1, null, mid, tx, ty, ""));
                } catch (NumberFormatException e) {
                    failInvalidCommand(player, player.getNicknameToken() + " sent invalid ACTIVATE arguments: " + trimmed);
                    return null;
                }
            } else {
                failInvalidCommand(player, player.getNicknameToken() + " sent an unknown command: " + trimmed);
                return null;
            }
        }
        return parsed;
    }

    private void failInvalidCommand(Player player, String reason) {
        gameManager.addToGameSummary("[Invalid Command] " + reason);
        player.deactivate(reason);
        player.setScore(-1);
    }

    private static class ActivationIntent {
        final MinionSlot minion;
        final int tx;
        final int ty;

        ActivationIntent(MinionSlot minion, int tx, int ty) {
            this.minion = minion;
            this.tx = tx;
            this.ty = ty;
        }
    }

    private static class PendingSummon {
        final Player player;
        final Pentagram pentagram;
        final MinionType type;

        PendingSummon(Player player, Pentagram pentagram, MinionType type) {
            this.player = player;
            this.pentagram = pentagram;
            this.type = type;
        }
    }

    private void executeOverlordsSimultaneously(Map<Integer, List<ParsedCommand>> playerCommands) {
        int maxActivations = (leagueLevel >= 3) ? 2 : 1;
        List<ActivationIntent> wave1 = new ArrayList<>();
        List<ActivationIntent> wave2 = new ArrayList<>();
        List<PendingSummon> pendingSummons = new ArrayList<>();

        for (Player player : gameManager.getActivePlayers()) {
            List<ParsedCommand> cmds = playerCommands.getOrDefault(player.getIndex(), List.of());
            int tempGems = player.getGems();
            Map<Integer, Integer> plannedActs = new HashMap<>();
            Set<Integer> plannedSummonPents = new HashSet<>();
            Set<Integer> movingMinionIds = new HashSet<>();

            for (ParsedCommand cmd : cmds) {
                if (cmd.kind == CommandKind.WAIT) {
                    continue;
                } else if (cmd.kind == CommandKind.MSG) {
                    if (player.getMessageText() != null) {
                        player.getMessageText().setText(cmd.message);
                    }
                } else if (cmd.kind == CommandKind.SUMMON) {
                    if (cmd.type == MinionType.WRAITH && leagueLevel < 2) {
                        logIgnored(player, "SUMMON WRAITH ignored (locked in Wood 3)");
                        continue;
                    }
                    if (cmd.pid < 0 || cmd.pid >= pentagrams.size()) {
                        logIgnored(player, "SUMMON ignored (unknown pentagram " + cmd.pid + ")");
                        continue;
                    }
                    Pentagram pent = pentagrams.get(cmd.pid);
                    if (pent.owner != player.getIndex()) {
                        logIgnored(player, "SUMMON " + cmd.pid + " ignored (pentagram not owned)");
                        continue;
                    }
                    if (!plannedSummonPents.add(cmd.pid)) {
                        logIgnored(player, "SUMMON " + cmd.pid + " ignored (duplicate summon on pentagram)");
                        continue;
                    }
                    MinionSlot occ = getMinionAt(pent.x, pent.y);
                    if (occ != null && !movingMinionIds.contains(occ.id)) {
                        plannedSummonPents.remove(cmd.pid);
                        logIgnored(player, "SUMMON " + cmd.pid + " ignored (pentagram occupied)");
                        continue;
                    }
                    if (tempGems < cmd.type.cost) {
                        plannedSummonPents.remove(cmd.pid);
                        logIgnored(player, "SUMMON " + cmd.type + " ignored (insufficient gems)");
                        continue;
                    }
                    tempGems -= cmd.type.cost;
                    pendingSummons.add(new PendingSummon(player, pent, cmd.type));
                } else if (cmd.kind == CommandKind.ACTIVATE) {
                    if (cmd.tx < 0 || cmd.tx >= width || cmd.ty < 0 || cmd.ty >= height) {
                        logIgnored(player, "ACTIVATE " + cmd.mid + " ignored (target out of bounds)");
                        continue;
                    }
                    MinionSlot m = getMinionById(cmd.mid);
                    if (m == null || m.owner != player) {
                        logIgnored(player, "ACTIVATE " + cmd.mid + " ignored (unknown or enemy minion)");
                        continue;
                    }
                    if (m.summonedThisTurn) {
                        logIgnored(player, "ACTIVATE " + cmd.mid + " ignored (summoned this turn)");
                        continue;
                    }
                    int count = plannedActs.getOrDefault(m.id, 0);
                    if (count >= maxActivations) {
                        logIgnored(player, "ACTIVATE " + cmd.mid + " ignored (activation limit reached)");
                        continue;
                    }
                    int gemCost = (count == 0) ? 1 : 2;
                    if (tempGems < gemCost) {
                        logIgnored(player, "ACTIVATE " + cmd.mid + " ignored (insufficient gems)");
                        continue;
                    }
                    tempGems -= gemCost;
                    plannedActs.put(m.id, count + 1);
                    movingMinionIds.add(m.id);
                    player.setGems(player.getGems() - gemCost);
                    m.activationsThisTurn++;
                    ActivationIntent intent = new ActivationIntent(m, cmd.tx, cmd.ty);
                    if (count == 0) {
                        wave1.add(intent);
                    } else {
                        wave2.add(intent);
                    }
                }
            }
        }

        // Simultaneous movement resolution: wave 1 (step 1 + step 2 for HOUND), then wave 2 (Frenzy)
        resolveSimultaneousMoveWave(wave1);
        resolveSimultaneousMoveWave(wave2);

        // Finalize summons on unoccupied pentagrams; refund gems if pentagram stayed/became occupied
        for (PendingSummon ps : pendingSummons) {
            if (ps.player.getGems() >= ps.type.cost && getMinionAt(ps.pentagram.x, ps.pentagram.y) == null) {
                if (spawnMinion(ps.player, ps.type, ps.pentagram.x, ps.pentagram.y)) {
                    ps.player.setGems(ps.player.getGems() - ps.type.cost);
                }
            } else {
                logIgnored(ps.player, "SUMMON " + ps.pentagram.id + " ignored (pentagram still occupied)");
            }
        }
    }

    private void logIgnored(Player player, String detail) {
        gameManager.addToGameSummary("[" + player.getNicknameToken() + "] " + detail);
    }

    private void resolveSimultaneousMoveWave(List<ActivationIntent> intents) {
        if (intents.isEmpty()) return;
        for (int step = 0; step < 2; step++) {
            Map<MinionSlot, int[]> proposals = new HashMap<>();
            for (ActivationIntent intent : intents) {
                MinionSlot m = intent.minion;
                if (!m.active) continue;
                int maxSteps = (m.type == MinionType.HOUND) ? 2 : 1;
                if (step >= maxSteps) continue;
                int[] next = nextStep(m.x, m.y, intent.tx, intent.ty);
                if (next[0] != m.x || next[1] != m.y) {
                    proposals.put(m, next);
                }
            }
            if (proposals.isEmpty()) continue;

            // Cancel same-destination collisions and head-on position swaps
            Set<MinionSlot> cancelled = new HashSet<>();
            Map<Long, List<MinionSlot>> byDest = new HashMap<>();
            for (Map.Entry<MinionSlot, int[]> e : proposals.entrySet()) {
                long key = (((long) e.getValue()[0]) << 16) | (e.getValue()[1] & 0xFFFFL);
                byDest.computeIfAbsent(key, k -> new ArrayList<>()).add(e.getKey());
            }
            for (List<MinionSlot> contenders : byDest.values()) {
                if (contenders.size() > 1) {
                    cancelled.addAll(contenders);
                }
            }
            List<MinionSlot> movers = new ArrayList<>(proposals.keySet());
            for (int i = 0; i < movers.size(); i++) {
                MinionSlot a = movers.get(i);
                int[] pa = proposals.get(a);
                for (int j = i + 1; j < movers.size(); j++) {
                    MinionSlot b = movers.get(j);
                    int[] pb = proposals.get(b);
                    if (pa[0] == b.x && pa[1] == b.y && pb[0] == a.x && pb[1] == a.y) {
                        cancelled.add(a);
                        cancelled.add(b);
                    }
                }
            }

            // Fixed-point cancellation for moves into stationary or cancelled minions
            boolean changed = true;
            while (changed) {
                changed = false;
                Set<Long> occupiedStationary = new HashSet<>();
                for (MinionSlot m : minionPool) {
                    if (!m.active) continue;
                    if (!proposals.containsKey(m) || cancelled.contains(m)) {
                        occupiedStationary.add((((long) m.x) << 16) | (m.y & 0xFFFFL));
                    }
                }
                for (Map.Entry<MinionSlot, int[]> e : proposals.entrySet()) {
                    MinionSlot m = e.getKey();
                    if (cancelled.contains(m)) continue;
                    long destKey = (((long) e.getValue()[0]) << 16) | (e.getValue()[1] & 0xFFFFL);
                    if (occupiedStationary.contains(destKey)) {
                        cancelled.add(m);
                        changed = true;
                    }
                }
            }

            for (Map.Entry<MinionSlot, int[]> e : proposals.entrySet()) {
                MinionSlot m = e.getKey();
                if (!cancelled.contains(m)) {
                    m.x = e.getValue()[0];
                    m.y = e.getValue()[1];
                    m.rootGroup.setX(cellX(m.x), Curve.EASE_IN_AND_OUT)
                               .setY(cellY(m.y), Curve.EASE_IN_AND_OUT);
                }
            }
        }
    }

    private void resolveCombatAndScoring() {
        // 1. Capture Pentagrams
        for (Pentagram p : pentagrams) {
            MinionSlot occ = getMinionAt(p.x, p.y);
            if (occ != null && p.owner != occ.owner.getIndex()) {
                p.owner = occ.owner.getIndex();
                String event = occ.owner.getNicknameToken() + " captured Pentagram " + p.id + " (" + p.x + "," + p.y + ")";
                gameManager.addToGameSummary(event);
                gameManager.addTooltip(occ.owner, "Captured Pentagram " + p.id);
            }
        }

        // 2. Minions attack nearby enemies or opposing Overlord Sanctum simultaneously
        Map<MinionSlot, Integer> pendingDamage = new HashMap<>();
        int[] sanctumDmgTaken = new int[2];
        for (MinionSlot m : minionPool) {
            if (!m.active) continue;
            Player opp = gameManager.getPlayer(1 - m.owner.getIndex());

            int distToSanctum = Math.abs(m.x - opp.getSanctumX()) + Math.abs(m.y - opp.getSanctumY());
            if (distToSanctum <= m.type.range) {
                opp.setSanctumHp(opp.getSanctumHp() - m.type.atk);
                m.owner.setScore(m.owner.getScore() + m.type.atk * 2);
                sanctumDmgTaken[opp.getIndex()] += m.type.atk;
                continue;
            }

            MinionSlot bestTarget = null;
            for (MinionSlot e : minionPool) {
                if (e.active && e.owner != m.owner) {
                    int d = Math.abs(m.x - e.x) + Math.abs(m.y - e.y);
                    if (d <= m.type.range
                        && (bestTarget == null || e.hp < bestTarget.hp
                            || (e.hp == bestTarget.hp && e.id < bestTarget.id))) {
                        bestTarget = e;
                    }
                }
            }
            if (bestTarget != null) {
                pendingDamage.merge(bestTarget, m.type.atk, Integer::sum);
            }
        }
        for (int idx = 0; idx < 2; idx++) {
            if (sanctumDmgTaken[idx] > 0) {
                Player victim = gameManager.getPlayer(idx);
                Player attacker = gameManager.getPlayer(1 - idx);
                gameManager.addToGameSummary(
                    victim.getNicknameToken() + "'s Sanctum took " + sanctumDmgTaken[idx]
                        + " dmg (" + victim.getSanctumHp() + " HP left)");
                gameManager.addTooltip(attacker, "Sanctum hit -" + sanctumDmgTaken[idx] + " HP");
            }
        }
        for (Map.Entry<MinionSlot, Integer> entry : pendingDamage.entrySet()) {
            entry.getKey().hp -= entry.getValue();
        }

        // 3. Remove slain minions
        for (MinionSlot m : minionPool) {
            if (m.active && m.hp <= 0) {
                m.active = false;
                m.rootGroup.setVisible(false);
                Player killer = gameManager.getPlayer(1 - m.owner.getIndex());
                killer.setScore(killer.getScore() + 5);
                gameManager.addToGameSummary(
                    m.owner.getNicknameToken() + "'s " + m.type.name() + " #" + m.id + " destroyed (+5 pts to " + killer.getNicknameToken() + ")");
            }
        }

        // 4. Award Pentagram control score
        for (Player p : gameManager.getActivePlayers()) {
            int pIdx = p.getIndex();
            int owned = 0;
            for (Pentagram pent : pentagrams) {
                if (pent.owner == pIdx) owned++;
            }
            p.setScore(p.getScore() + owned * 2);
        }
    }

    private void refreshGraphics() {
        for (Player p : gameManager.getPlayers()) {
            p.getScoreText().setText("SCORE: " + p.getScore());
            p.getStatusText().setText("SANCTUM: " + p.getSanctumHp() + " HP");
        }
        int sanctumMaxBarW = Math.max(36, (int) Math.round(cellSize * 0.72)) - 2;
        for (Pentagram p : pentagrams) {
            int col = (p.owner == -1) ? COLOR_NEUTRAL : gameManager.getPlayer(p.owner).getColorToken();
            p.auraCircle.setFillColor(col).setLineColor(col);
            p.debugHex.setFillColor(col);
            if (p.sanctumOwner >= 0) {
                Player sOwner = gameManager.getPlayer(p.sanctumOwner);
                int sHp = sOwner.getSanctumHp();
                if (p.sanctumHpBar != null) {
                    int curW = Math.max(0, (int) Math.round((double) sanctumMaxBarW * sHp / MAX_SANCTUM_HP));
                    p.sanctumHpBar.setWidth(curW);
                }
                tooltipModule.setTooltipText(p.group,
                    String.format("Sanctum (Overlord %d) & Pentagram %d (%d, %d)\nController: %s | Sanctum HP: %d/%d",
                        p.sanctumOwner, p.id, p.x, p.y,
                        p.owner == -1 ? "Neutral" : "Player " + p.owner, sHp, MAX_SANCTUM_HP));
            } else {
                tooltipModule.setTooltipText(p.group,
                    String.format("Pentagram %d (%d, %d)\nOwner: %s",
                        p.id, p.x, p.y, p.owner == -1 ? "Neutral" : "Player " + p.owner));
            }
        }
        int mBarW = Math.max(30, (int) Math.round(cellSize * 0.58));
        for (MinionSlot m : minionPool) {
            if (m.active) {
                int barW = Math.max(4, (int) Math.round((double) mBarW * m.hp / m.type.maxHp));
                m.hpBar.setWidth(barW);
                m.debugText.setText(m.type.code + m.id);
                tooltipModule.setTooltipText(m.rootGroup,
                    String.format("Minion %d (%s - Player %d)\nPos: (%d, %d) | HP: %d/%d",
                        m.id, m.type.name(), m.owner.getIndex(), m.x, m.y, m.hp, m.type.maxHp));
            }
        }
    }

    private void checkEndConditions() {
        Player p0 = gameManager.getPlayer(0);
        Player p1 = gameManager.getPlayer(1);
        if (p0.getSanctumHp() <= 0 || p1.getSanctumHp() <= 0) {
            if (p0.getSanctumHp() > 0) {
                p0.setScore(p0.getScore() + 50);
                gameManager.addToGameSummary(p0.getNicknameToken() + " destroys the rival Sanctum (+50 pts)!");
            } else if (p1.getSanctumHp() > 0) {
                p1.setScore(p1.getScore() + 50);
                gameManager.addToGameSummary(p1.getNicknameToken() + " destroys the rival Sanctum (+50 pts)!");
            } else {
                gameManager.addToGameSummary("Both Sanctums fall on the same turn!");
            }
            refreshGraphics();
            gameManager.endGame();
        }
    }

    @Override
    public void onEnd() {
        int[] scores = gameManager.getPlayers().stream().mapToInt(Player::getScore).toArray();
        String[] texts = gameManager.getPlayers().stream()
            .map(p -> p.getScore() + " pts (Sanctum: " + p.getSanctumHp() + " HP)")
            .toArray(String[]::new);
        endScreenModule.setScores(scores, texts);
    }
}
