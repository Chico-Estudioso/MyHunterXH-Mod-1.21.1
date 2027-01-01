package com.myhunterxh.lost;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.Locale;

/** A quién se está buscando y a quién se ha encontrado ya. Aquí solo se apunta: las reglas, en {@link Lost}. */
public final class LostState {

    public enum Step {
        NONE,
        /** Al Teléfono, preguntando. */
        ASKING,
        /** Andando, a ver si se le oye mejor. */
        SEARCHING;

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    /** Lo que se complica al llegar, o antes. */
    public enum Trouble { NONE, HUNGRY, STALKED, BATTERY }

    private Step step = Step.NONE;
    private Caller caller = Caller.LILA;
    private Trouble trouble = Trouble.NONE;
    private BlockPos spot = BlockPos.ZERO;
    private Trail trail = Trail.load(new int[0]);
    /** Las preguntas gastadas, lo lejos que estaba al empezar y la mejor cobertura que ha tenido. */
    private int asked, far = 1, heard;
    /** Desde cuándo se busca, y cuándo puede volver a sonar. */
    private long since, next;
    /** Estrada ha dicho dónde está; todo a unos pasos, para probar. */
    private boolean aided, close;
    /** Los de hoy, y qué día es hoy. */
    private int today;
    private long day;
    /** El último día que se cobró lo que deja la trama. */
    private long given = -1;
    private final int[] found = new int[Caller.values().length];

    public Step step() { return step; }
    public boolean is(Step which) { return step == which; }
    public boolean isOpen() { return step != Step.NONE; }
    public Caller caller() { return caller; }
    public Trouble trouble() { return trouble; }
    public BlockPos spot() { return spot; }
    public Trail trail() { return trail; }
    public boolean hasAsked(Question q) { return (asked & 1 << q.ordinal()) != 0; }
    public int asked() { return Integer.bitCount(asked); }
    public boolean isAided() { return aided; }
    public int today(long day) { return this.day == day ? today : 0; }
    public int found(Caller who) { return found[who.ordinal()]; }
    public boolean hasGift(long day) { return given != day; }
    int far() { return far; }
    int heard() { return heard; }
    long since() { return since; }
    long next() { return next; }
    boolean isClose() { return close; }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    void begin(Caller who, Trouble what, BlockPos at, Trail trail, int far, boolean close) {
        step = Step.ASKING;
        caller = who;
        trouble = what;
        spot = at.immutable();
        this.trail = trail;
        this.far = Math.max(1, far);
        this.close = close;
        asked = heard = 0;
        aided = false;
    }

    void ask(Question q) { asked |= 1 << q.ordinal(); }

    void search(long now) {
        if (step == Step.ASKING) since = now;
        step = Step.SEARCHING;
    }

    void hear(int bars) { heard = Math.max(heard, bars); }
    void moveTo(BlockPos at) { spot = at.immutable(); }
    void aid() { aided = true; }
    void waitUntil(long when) { next = when; }

    /** Uno más, hoy y en total. */
    void count(long day) {
        today = today(day) + 1;
        this.day = day;
        found[caller.ordinal()]++;
    }

    void give(long day) { given = day; }
    void close() { step = Step.NONE; }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag tag = view();
        tag.putLong("spot", spot.asLong());
        return tag;
    }

    /** Lo que sabe la pantalla: todo menos dónde está. */
    public CompoundTag view() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("step", step.ordinal());
        tag.putString("caller", caller.id());
        tag.putInt("trouble", trouble.ordinal());
        tag.putIntArray("trail", trail.save());
        tag.putInt("asked", asked);
        tag.putInt("far", far);
        tag.putInt("heard", heard);
        tag.putLong("since", since);
        tag.putLong("next", next);
        tag.putBoolean("aided", aided);
        tag.putBoolean("close", close);
        tag.putInt("today", today);
        tag.putLong("day", day);
        tag.putLong("given", given);
        CompoundTag done = new CompoundTag();
        for (Caller c : Caller.values()) if (found(c) > 0) done.putInt(c.id(), found(c));
        tag.put("found", done);
        return tag;
    }

    public void load(CompoundTag tag) {
        Caller who = Caller.byId(tag.getString("caller"));
        step = who == null ? Step.NONE : Step.values()[Math.clamp(tag.getInt("step"), 0, Step.values().length - 1)];
        caller = who == null ? Caller.LILA : who;
        trouble = Trouble.values()[Math.clamp(tag.getInt("trouble"), 0, Trouble.values().length - 1)];
        spot = BlockPos.of(tag.getLong("spot"));
        trail = Trail.load(tag.getIntArray("trail"));
        asked = tag.getInt("asked") & (1 << Question.values().length) - 1;
        far = Math.max(1, tag.getInt("far"));
        heard = Math.max(0, tag.getInt("heard"));
        since = tag.getLong("since");
        next = tag.getLong("next");
        aided = tag.getBoolean("aided");
        close = tag.getBoolean("close");
        today = Math.max(0, tag.getInt("today"));
        day = tag.getLong("day");
        given = tag.contains("given") ? tag.getLong("given") : -1;
        for (Caller c : Caller.values()) found[c.ordinal()] = Math.max(0, tag.getCompound("found").getInt(c.id()));
    }
}
