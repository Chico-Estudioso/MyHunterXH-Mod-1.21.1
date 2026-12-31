package com.myhunterxh.bounty;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** El cartel que alguien lleva entre manos y por dónde va. Aquí solo se apunta: las reglas, en {@link Bounties}, y lo que hay en el mundo, en {@link Pursuit}. */
public final class BountyState {

    /** Por dónde va. */
    public enum Step {
        NONE, WITNESS, CAMP, FIRE, HUNT, CUFFED;

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    /** Las tres pistas. */
    public enum Clue {
        OUTFIT, TRINKET, AURA;

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    private Step step = Step.NONE;
    private long seed;
    private int danger = 1;
    private int clues;
    private BlockPos spot = BlockPos.ZERO;
    /** Alguien le ha avisado: no se le coge por sorpresa. */
    private boolean warned;
    /** Ya ha salido corriendo una vez. */
    private boolean ran;
    /** Todo pasa a unos pasos. Para probar. */
    private boolean close;
    /** Los que se han dejado ir y todavía deben una. */
    private int favours;
    /** Los que se han entregado. */
    private int caught;
    /** De qué día son los carteles ya cogidos, y cuáles. */
    private long day = -1;
    private int taken;

    public Step step() { return step; }
    public boolean isOpen() { return step != Step.NONE; }
    public @Nullable Poster poster() { return isOpen() ? new Poster(seed, danger) : null; }
    public boolean knows(Clue clue) { return (clues & 1 << clue.ordinal()) != 0; }
    public int clues() { return Integer.bitCount(clues); }
    public BlockPos spot() { return spot; }
    public boolean isWarned() { return warned; }
    public boolean hasRun() { return ran; }
    boolean isClose() { return close; }
    public int favours() { return favours; }
    public int caught() { return caught; }
    public boolean isTaken(int index, long today) { return day == today && (taken & 1 << index) != 0; }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    void take(int index, long today) {
        if (day != today) taken = 0;
        day = today;
        taken |= 1 << index;
    }

    void begin(Poster poster, boolean close) {
        seed = poster.seed();
        danger = poster.danger();
        step = Step.WITNESS;
        clues = 0;
        warned = false;
        ran = false;
        this.close = close;
    }

    void go(Step to, BlockPos at) {
        step = to;
        spot = at.immutable();
    }

    void moveTo(BlockPos at) { spot = at.immutable(); }
    void learn(Clue clue) { clues |= 1 << clue.ordinal(); }
    void warn() { warned = true; }
    void run() { ran = true; }
    void owe() { favours++; }
    void spendFavour() { favours--; }
    void count() { caught++; }
    void close() { step = Step.NONE; }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("step", step.ordinal());
        tag.putLong("seed", seed);
        tag.putInt("danger", danger);
        tag.putInt("clues", clues);
        tag.putLong("spot", spot.asLong());
        tag.putBoolean("warned", warned);
        tag.putBoolean("ran", ran);
        tag.putBoolean("close", close);
        tag.putInt("favours", favours);
        tag.putInt("caught", caught);
        tag.putLong("day", day);
        tag.putInt("taken", taken);
        return tag;
    }

    public void load(CompoundTag tag) {
        step = Step.values()[Math.clamp(tag.getInt("step"), 0, Step.values().length - 1)];
        seed = tag.getLong("seed");
        danger = Math.clamp(tag.getInt("danger"), 1, Poster.TOP);
        clues = tag.getInt("clues") & 7;
        spot = BlockPos.of(tag.getLong("spot"));
        warned = tag.getBoolean("warned");
        ran = tag.getBoolean("ran");
        close = tag.getBoolean("close");
        favours = Math.max(0, tag.getInt("favours"));
        caught = Math.max(0, tag.getInt("caught"));
        day = tag.contains("day") ? tag.getLong("day") : -1;
        taken = tag.getInt("taken");
    }
}
