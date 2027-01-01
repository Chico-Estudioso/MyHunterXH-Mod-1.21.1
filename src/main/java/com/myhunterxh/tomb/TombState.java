package com.myhunterxh.tomb;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** El mapa que lleva entre manos un Cazador de Tesoros, los trozos que tiene guardados y las tumbas que ha abierto. Al renacer se queda. */
public final class TombState {

    /** Los trozos en los que viene partido un mapa. */
    public static final int PIECES = 3;

    /** De la que toca: con qué semilla se hace, dónde está y adónde lleva la brújula mientras falte un trozo. */
    private long seed;
    private BlockPos door = BlockPos.ZERO, zone = BlockPos.ZERO;
    /** Los trozos que tiene; 0, no hay mapa. */
    private int pieces;
    /** Cuántas galerías, y hacia dónde está cavada; negativo, aún no se sabe. */
    private int rooms, turn = -1;
    private int sprung, broken, taken, opened;
    private boolean been;
    /** Las de hoy y qué día es hoy; los trozos que le sobran. */
    private int today, spare;
    private long day;
    /** Las que ha abierto, y en cuántas no saltó ninguna trampa. */
    private int done, clean;

    public boolean isOpen() { return pieces > 0; }
    public int pieces() { return pieces; }
    public boolean isWhole() { return pieces >= PIECES; }
    public long seed() { return seed; }
    public int rooms() { return rooms; }
    public boolean isBig() { return rooms > PIECES; }
    public BlockPos door() { return door; }
    public BlockPos zone() { return zone; }
    public int spare() { return spare; }
    public int today(long day) { return this.day == day ? today : 0; }
    public int done() { return done; }
    public int clean() { return clean; }
    int turn() { return turn; }
    int sprung() { return sprung; }
    int broken() { return broken; }
    int taken() { return taken; }
    int opened() { return opened; }
    public boolean hasBeen() { return been; }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    void begin(long seed, BlockPos door, BlockPos zone, int rooms, int pieces) {
        this.seed = seed;
        this.door = door.immutable();
        this.zone = zone.immutable();
        this.rooms = rooms;
        this.pieces = pieces;
        turn = -1;
        sprung = broken = taken = opened = 0;
        been = false;
    }

    /** Pega un trozo más. */
    void piece() { pieces = Math.min(PIECES, pieces + 1); }
    void keep(int most) { spare = Math.min(most, spare + 1); }
    void useSpare() { spare = Math.max(0, spare - 1); }

    /** Ya se ha visto dónde está exactamente. */
    void settle(BlockPos door, int turn) {
        this.door = door.immutable();
        this.turn = turn;
    }

    void mark(Tomb it) {
        sprung = it.sprung();
        broken = it.broken();
        taken = it.taken();
        opened = it.opened();
    }

    void bottom() { been = true; }

    void count(long day) {
        today = today(day) + 1;
        this.day = day;
    }

    void won(boolean clean) {
        done++;
        if (clean) this.clean++;
    }

    void close() { pieces = 0; }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("seed", seed);
        tag.putLong("door", door.asLong());
        tag.putLong("zone", zone.asLong());
        tag.putInt("pieces", pieces);
        tag.putInt("rooms", rooms);
        tag.putInt("turn", turn);
        tag.putInt("sprung", sprung);
        tag.putInt("broken", broken);
        tag.putInt("taken", taken);
        tag.putInt("opened", opened);
        tag.putBoolean("been", been);
        tag.putInt("today", today);
        tag.putLong("day", day);
        tag.putInt("spare", spare);
        tag.putInt("done", done);
        tag.putInt("clean", clean);
        return tag;
    }

    /** Lo que le hace falta a la pantalla. Dónde está la puerta no lo sabe hasta que tiene los tres trozos. */
    public CompoundTag view() {
        CompoundTag tag = save();
        if (!isWhole()) tag.putLong("door", zone.asLong());
        return tag;
    }

    public void load(CompoundTag tag) {
        seed = tag.getLong("seed");
        door = BlockPos.of(tag.getLong("door"));
        zone = BlockPos.of(tag.getLong("zone"));
        rooms = tag.getInt("rooms");
        pieces = rooms % 2 == 1 && rooms > 0 && rooms <= 5 ? Math.clamp(tag.getInt("pieces"), 0, PIECES) : 0;
        turn = tag.contains("turn") ? Math.clamp(tag.getInt("turn"), -1, 3) : -1;
        sprung = tag.getInt("sprung");
        broken = tag.getInt("broken");
        taken = tag.getInt("taken");
        opened = tag.getInt("opened");
        been = tag.getBoolean("been");
        today = Math.max(0, tag.getInt("today"));
        day = tag.getLong("day");
        spare = Math.max(0, tag.getInt("spare"));
        done = Math.max(0, tag.getInt("done"));
        clean = Math.max(0, tag.getInt("clean"));
    }
}
