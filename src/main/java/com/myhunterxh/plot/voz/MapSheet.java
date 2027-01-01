package com.myhunterxh.plot.voz;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * El mapa que se dejó a medias, con seis agujeros. Sale entero de su semilla: el servidor y la pantalla dibujan el mismo. En cada agujero cabe un solo trozo, y se
 * sabe cuál por lo que le llega por cada lado. Sin clases de Minecraft.
 */
public final class MapSheet {

    /** Lo que mide, en casillas, y lo que mide cada agujero. */
    public static final int W = 116, H = 58, HOLE = 11;
    /** Los trozos que faltan, y los que cuenta la voz. */
    public static final int HOLES = 6, CALLS = 3;

    private static final int COLS = 3, ROWS = 2, ROOM_W = W / COLS, ROOM_H = H / ROWS, HALF = HOLE / 2;
    /** Desde dónde es mar, y lo que se mete la tierra. */
    private static final int COAST = W - 11;

    public enum Tile {
        LAND(0xFFE6D8B0), SEA(0xFF9DB9B6), RIVER(0xFF4E86A4), ROAD(0xFF9A6238), FOREST(0xFF7E8F52), MOUNTAIN(0xFF8C7A62), PEAK(0xFFF4ECD8), TOWN(0xFFB0342C), SHORE(0xFF6E8F90);

        public final int color;

        Tile(int color) { this.color = color; }
    }

    /** Lo que llega por un lado del agujero. */
    private enum Side { NOTHING, RIVER, ROAD, SEA, FOREST, MOUNTAIN }

    /** Cómo es el trozo que falta: lo que le entra por arriba, por la derecha, por abajo y por la izquierda. */
    public enum Spot {
        LAKE(Side.RIVER, Side.NOTHING, Side.NOTHING, Side.NOTHING), FORD(Side.ROAD, Side.RIVER, Side.ROAD, Side.RIVER), END(Side.NOTHING, Side.NOTHING, Side.NOTHING, Side.ROAD),
        BEND(Side.NOTHING, Side.NOTHING, Side.RIVER, Side.RIVER), PASS(Side.MOUNTAIN, Side.ROAD, Side.MOUNTAIN, Side.ROAD), CROSSROADS(Side.ROAD, Side.ROAD, Side.ROAD, Side.ROAD),
        CLEARING(Side.FOREST, Side.FOREST, Side.FOREST, Side.FOREST),
        /** Los dos de la costa. */
        CAPE(Side.SEA, Side.SEA, Side.SEA, Side.NOTHING), MOUTH(Side.NOTHING, Side.SEA, Side.NOTHING, Side.RIVER);

        private final Side[] sides;

        Spot(Side... sides) { this.sides = sides; }

        public String id() { return name().toLowerCase(Locale.ROOT); }
        public boolean isCoast() { return this == CAPE || this == MOUTH; }
    }

    /** Un agujero: qué cabe en él y dónde está, por su esquina. */
    public record Hole(Spot spot, int col, int row, int x, int y) {
        public boolean contains(int px, int py) { return px >= x && py >= y && px < x + HOLE && py < y + HOLE; }
        private int midX() { return x + HALF; }
        private int midY() { return y + HALF; }
    }

    private static final int[][] TO = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    private final Random dice;
    private final Tile[] tiles = new Tile[W * H];
    private final List<Hole> holes = new ArrayList<>();
    private final int[] calls;

    public MapSheet(int seed) {
        dice = new Random(seed * 0x9E3779B97F4A7C15L ^ 0x5DEECE66DL);
        Arrays.fill(tiles, Tile.LAND);
        List<Spot> inland = new ArrayList<>(Arrays.stream(Spot.values()).filter(s -> !s.isCoast()).toList()), coast = new ArrayList<>(List.of(Spot.CAPE, Spot.MOUTH));
        Collections.shuffle(inland, dice);
        Collections.shuffle(coast, dice);
        for (int y = 0; y < H; y++) for (int x = COAST + (int) Math.round(Math.sin(y * 0.35) * 1.6); x < W; x++) set(x, y, Tile.SEA);
        for (int row = 0; row < ROWS; row++) for (int col = 0; col < COLS; col++) {
            boolean sea = col == COLS - 1;
            Spot spot = sea ? coast.get(row) : inland.get(row * (COLS - 1) + col);
            int cx = col * ROOM_W + ROOM_W / 2 + (sea ? 5 : dice.nextInt(7) - 3), cy = row * ROOM_H + ROOM_H / 2 + dice.nextInt(5) - 2;
            holes.add(new Hole(spot, col, row, cx - HALF, cy - HALF));
        }
        holes.forEach(this::surround);
        holes.forEach(this::fill);
        scatter();
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (at(x, y) == Tile.LAND && touchesSea(x, y)) set(x, y, Tile.SHORE);
        List<Integer> all = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5));
        Collections.shuffle(all, dice);
        calls = all.stream().limit(CALLS).mapToInt(i -> i).toArray();
    }

    public List<Hole> holes() { return holes; }
    /** El agujero del que habla en esa llamada. */
    public int asked(int call) { return calls[call]; }
    public Tile at(int x, int y) { return x < 0 || y < 0 || x >= W || y >= H ? Tile.LAND : tiles[y * W + x]; }

    /** En qué agujero cae, o -1. */
    public int holeAt(int x, int y) {
        for (int i = 0; i < holes.size(); i++) if (holes.get(i).contains(x, y)) return i;
        return -1;
    }

    private void set(int x, int y, Tile what) { if (x >= 0 && y >= 0 && x < W && y < H) tiles[y * W + x] = what; }

    private boolean touchesSea(int x, int y) {
        for (int[] d : TO) if (at(x + d[0], y + d[1]) == Tile.SEA) return true;
        return false;
    }

    // ── Lo de alrededor ───────────────────────────────────────────────────────

    /** Lo que se ve desde fuera: lo que llega a cada lado, y de dónde viene. */
    private void surround(Hole h) {
        // Una bahía, y el agujero en medio: la tierra solo le llega por la izquierda.
        if (h.spot == Spot.CAPE) for (int y = h.y - 5; y < h.y + HOLE + 5; y++) for (int x = h.x + Math.max(0, Math.abs(y - h.midY()) - HALF - 2) * 2 + (y & 1); x < W; x++) set(x, y, Tile.SEA);
        if (h.spot == Spot.MOUTH) for (int y = h.y - 2; y < h.y + HOLE + 2; y++) for (int x = h.x + HOLE; x < W; x++) set(x, y, Tile.SEA);
        for (int i = 0; i < 4; i++) {
            int dx = TO[i][0], dy = TO[i][1], long_ = dx == 0 ? (ROOM_H - HOLE) / 2 - 1 : (ROOM_W - HOLE) / 2 - 2;
            switch (h.spot.sides[i]) {
                case RIVER, ROAD -> {
                    Tile what = h.spot.sides[i] == Side.RIVER ? Tile.RIVER : Tile.ROAD;
                    int x = h.midX() + dx * (HALF + 1), y = h.midY() + dy * (HALF + 1), side = 0;
                    for (int n = 0; n < long_; n++) {
                        // Los dos primeros pasos van rectos: que se vea bien que sale del agujero.
                        if (n > 1 && dice.nextInt(3) == 0) side = Math.clamp(side + dice.nextInt(3) - 1, -2, 2);
                        stroke(x + dx * n + (dx == 0 ? side : 0), y + dy * n + (dy == 0 ? side : 0), dx == 0, what);
                    }
                    int ex = x + dx * long_ + (dx == 0 ? side : 0), ey = y + dy * long_ + (dy == 0 ? side : 0);
                    if (what == Tile.ROAD) town(ex, ey);
                    else if (h.spot == Spot.BEND && i == 2 || h.spot == Spot.FORD && i == 1) blob(ex, ey, 2, Tile.RIVER);
                    else peak(ex, ey, 2);
                }
                case FOREST -> { for (int n = -HALF - 2; n <= HALF + 2; n += 2) for (int d = 1; d < 4; d++) tree(h.midX() + dx * (HALF + d) + (dx == 0 ? n : 0), h.midY() + dy * (HALF + d) + (dy == 0 ? n : 0)); }
                case MOUNTAIN -> { for (int n = -HALF; n <= HALF; n += 5) peak(h.midX() + (dx == 0 ? n : 0) + dx * (HALF + 3), h.midY() + dy * (HALF + 3), 2 + dice.nextInt(2)); }
                default -> { }
            }
        }
    }

    /** Bosques y cerros sueltos donde no haya nada, lejos de los agujeros: que no confundan. */
    private void scatter() {
        for (int i = 0; i < 90; i++) {
            int x = 3 + dice.nextInt(COAST - 8), y = 3 + dice.nextInt(H - 6), kind = dice.nextInt(3);
            if (!isFree(x, y)) continue;
            if (kind == 0) peak(x, y, 1 + dice.nextInt(2));
            else for (int k = 0; k < 5; k++) tree(x + dice.nextInt(5) - 2, y + dice.nextInt(5) - 2);
        }
    }

    private boolean isFree(int x, int y) {
        for (int dy = -4; dy <= 4; dy++) for (int dx = -4; dx <= 4; dx++) if (at(x + dx, y + dy) != Tile.LAND || holeAt(x + dx, y + dy) >= 0) return false;
        return true;
    }

    // ── Los trozos ────────────────────────────────────────────────────────────

    private void fill(Hole h) {
        int mx = h.midX(), my = h.midY();
        for (int y = h.y; y < h.y + HOLE; y++) for (int x = h.x; x < h.x + HOLE; x++) set(x, y, Tile.LAND);
        switch (h.spot) {
            case LAKE -> {
                line(mx, h.y, mx, my, Tile.RIVER);
                blob(mx, my + 1, 3, Tile.RIVER);
            }
            case FORD -> {
                line(h.x, my, h.x + HOLE - 1, my, Tile.RIVER);
                line(mx, h.y, mx, h.y + HOLE - 1, Tile.ROAD);
            }
            case END -> line(h.x, my, mx, my, Tile.ROAD);
            case BEND -> {
                line(h.x, my, mx, my, Tile.RIVER);
                line(mx, my, mx, h.y + HOLE - 1, Tile.RIVER);
            }
            case PASS -> {
                line(h.x, my, h.x + HOLE - 1, my, Tile.ROAD);
                for (int n : new int[] {-3, 2}) {
                    peak(mx + n, my - 3, 2);
                    peak(mx + n + 1, my + 4, 2);
                }
            }
            case CROSSROADS -> {
                line(h.x, my, h.x + HOLE - 1, my, Tile.ROAD);
                line(mx, h.y, mx, h.y + HOLE - 1, Tile.ROAD);
            }
            case CLEARING -> { for (int y = h.y; y < h.y + HOLE; y += 2) for (int x = h.x; x < h.x + HOLE; x += 2) if (Math.hypot(x - mx, y - my) > 3.4) tree(x, y); }
            case CAPE -> {
                for (int y = h.y; y < h.y + HOLE; y++) for (int x = h.x; x < h.x + HOLE; x++) if (Math.abs(y - my) > 4 - (x - h.x) / 2.6 || x > mx + 3) set(x, y, Tile.SEA);
            }
            case MOUTH -> {
                line(h.x, my, h.x + HOLE - 1, my, Tile.RIVER);
                for (int y = h.y; y < h.y + HOLE; y++) for (int x = mx + 3 - (Math.abs(y - my) < 2 ? 2 : 0); x < h.x + HOLE; x++) set(x, y, Tile.SEA);
            }
        }
    }

    // ── A mano ────────────────────────────────────────────────────────────────

    /** Un paso de río o de camino, de dos de ancho. Lo que caiga en un agujero lo tapa luego su trozo. */
    private void stroke(int x, int y, boolean upright, Tile what) {
        set(x, y, what);
        if (what == Tile.RIVER) set(x + (upright ? 1 : 0), y + (upright ? 0 : 1), what);
    }

    private void line(int x0, int y0, int x1, int y1, Tile what) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) stroke(x, y, x0 == x1, what);
    }

    private void blob(int cx, int cy, int r, Tile what) { for (int y = -r; y <= r; y++) for (int x = -r - 1; x <= r + 1; x++) if (x * x * 0.6 + y * y <= r * r) set(cx + x, cy + y, what); }

    private void peak(int cx, int cy, int r) {
        for (int y = 0; y <= r; y++) for (int x = -y; x <= y; x++) set(cx + x, cy - r / 2 + y, y == 0 ? Tile.PEAK : Tile.MOUNTAIN);
    }

    private void tree(int x, int y) { if (at(x, y) == Tile.LAND) set(x, y, Tile.FOREST); }

    private void town(int x, int y) {
        set(x, y, Tile.TOWN);
        set(x + 2, y, Tile.TOWN);
        set(x + 1, y - 2, Tile.TOWN);
    }
}
