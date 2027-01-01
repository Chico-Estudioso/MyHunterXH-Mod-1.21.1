package com.myhunterxh.dossier;

import com.myhunterxh.dossier.Rogue.Clue;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** El expediente que alguien lleva entre manos y a quién ha cazado ya. Aquí solo se apunta: las reglas, en {@link Dossiers}. */
public final class DossierState {

    /** Por dónde va. Las tres primeras son las pistas; se puede dejar de buscarlas cuando se quiera. */
    public enum Step {
        NONE, FIELD, SURVIVOR, CREW,
        /** Se sabe todo: falta poner el cebo. */
        READY,
        /** El cebo está puesto y se espera. */
        SET;

        public String id() { return name().toLowerCase(Locale.ROOT); }
        @Nullable Clue clue() { return this == FIELD ? Clue.FIELD : this == SURVIVOR ? Clue.SURVIVOR : this == CREW ? Clue.CREW : null; }
    }

    private Step step = Step.NONE;
    private int rogue, clues;
    private BlockPos spot = BlockPos.ZERO;
    /** Por dónde iba buscando cuando puso el cebo: si se escapa, ahí sigue. */
    private Step before = Step.READY;
    /** Viene de noche, si se ha pedido así. */
    private boolean night;
    /** Cuándo se puso el cebo. */
    private long since;
    private boolean close;
    /** Cuántas veces se ha cazado a cada uno, y qué día fue la última. */
    private final int[] beaten = new int[Rogue.values().length];
    private final long[] last = new long[Rogue.values().length];

    public Step step() { return step; }
    public boolean isOpen() { return step != Step.NONE; }
    public @Nullable Rogue rogue() { return isOpen() ? Rogue.values()[rogue] : null; }
    public boolean knows(Clue clue) { return (clues & 1 << clue.ordinal()) != 0; }
    public int clues() { return Integer.bitCount(clues); }
    public BlockPos spot() { return spot; }
    public boolean isNight() { return night; }
    long since() { return since; }
    boolean isClose() { return close; }
    public int beaten(Rogue who) { return beaten[who.ordinal()]; }
    public long last(Rogue who) { return last[who.ordinal()]; }
    /** Cuántas veces, entre todos. */
    public int total() {
        int all = 0;
        for (int n : beaten) all += n;
        return all;
    }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    void begin(Rogue who, boolean close) {
        rogue = who.ordinal();
        clues = 0;
        this.close = close;
        step = Step.FIELD;
    }

    void go(Step to, BlockPos at) {
        step = to;
        spot = at.immutable();
    }

    void moveTo(BlockPos at) { spot = at.immutable(); }
    void learn(Clue clue) { clues |= 1 << clue.ordinal(); }

    void set(BlockPos at, boolean night, long now) {
        if (step != Step.SET) before = step;
        this.night = night;
        since = now;
        go(Step.SET, at);
    }

    /** Lo que había antes de poner el cebo. */
    Step before() { return before; }

    void count(long day) {
        beaten[rogue]++;
        last[rogue] = day;
    }

    void close() { step = Step.NONE; }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("step", step.ordinal());
        tag.putInt("before", before.ordinal());
        tag.putString("rogue", Rogue.values()[rogue].id());
        tag.putInt("clues", clues);
        tag.putLong("spot", spot.asLong());
        tag.putBoolean("night", night);
        tag.putLong("since", since);
        tag.putBoolean("close", close);
        CompoundTag done = new CompoundTag();
        for (Rogue r : Rogue.values()) if (beaten(r) > 0) {
            done.putInt(r.id(), beaten(r));
            done.putLong(r.id() + "_day", last(r));
        }
        tag.put("beaten", done);
        return tag;
    }

    public void load(CompoundTag tag) {
        Rogue who = Rogue.byId(tag.getString("rogue"));
        step = who == null ? Step.NONE : step(tag.getInt("step"));
        before = step(tag.getInt("before"));
        if (before == Step.NONE || before == Step.SET) before = Step.READY;
        rogue = who == null ? 0 : who.ordinal();
        clues = tag.getInt("clues") & 7;
        spot = BlockPos.of(tag.getLong("spot"));
        night = tag.getBoolean("night");
        since = tag.getLong("since");
        close = tag.getBoolean("close");
        CompoundTag done = tag.getCompound("beaten");
        for (Rogue r : Rogue.values()) {
            beaten[r.ordinal()] = Math.max(0, done.getInt(r.id()));
            last[r.ordinal()] = done.getLong(r.id() + "_day");
        }
    }

    private static Step step(int i) { return Step.values()[Math.clamp(i, 0, Step.values().length - 1)]; }
}
