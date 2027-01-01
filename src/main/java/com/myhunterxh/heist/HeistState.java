package com.myhunterxh.heist;

import com.myhunterxh.squad.Place;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.Locale;

/** El golpe que lleva alguien entre manos, y los que ha dado. Aquí solo se apunta: las reglas, en {@link Heists}. */
public final class HeistState {

    public enum Step {
        NONE,
        /** Hay que entrar, vaciar el cofre y salir. */
        GOING,
        /** Ha sonado la alarma: al punto, antes de que se vayan. */
        FLEEING;

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    private Step step = Step.NONE;
    private Place place = Place.BRIDGE;
    private BlockPos center = BlockPos.ZERO, gate = BlockPos.ZERO, meet = BlockPos.ZERO;
    private int crew;
    /** De los imposibles; si ya ha abierto el cofre; si ha caído alguien. */
    private boolean hard, taken, fallen;
    /** Hasta cuándo esperan. */
    private long until;
    /** Los de hoy y qué día es hoy; el último día que se dio uno imposible. */
    private int today;
    private long day, lastHard = -1;
    /** El día que vendrá alguien a por él. Solo con el nombre. */
    private long chase = -1;
    /** Los que han salido, los que han salido sin que nadie gritara y los imposibles. */
    private int done, clean, harder;
    private final Alarm alarm = new Alarm();

    public Step step() { return step; }
    public boolean is(Step which) { return step == which; }
    public boolean isOpen() { return step != Step.NONE; }
    public Place place() { return place; }
    public BlockPos center() { return center; }
    public BlockPos gate() { return gate; }
    public BlockPos meet() { return meet; }
    public int crew() { return crew; }
    public boolean brings(Crew who) { return who.isIn(crew); }
    public boolean isHard() { return hard; }
    public boolean hasTaken() { return taken; }
    public boolean hasFallen() { return fallen; }
    /** ¿Van a por él? */
    public boolean isHunted() { return step == Step.FLEEING || alarm.isShouting(); }
    public Alarm alarm() { return alarm; }
    public int today(long day) { return this.day == day ? today : 0; }
    public boolean hasHard(long day) { return lastHard != day; }
    public int done() { return done; }
    public int clean() { return clean; }
    public int harder() { return harder; }
    long until() { return until; }
    long chase() { return chase; }
    /** ¿Está puesto el día, y no más lejos de lo que puede estar? */
    boolean expects(long day, int days) { return chase >= 0 && chase <= day + days; }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    void begin(Place place, BlockPos center, BlockPos gate, int crew, boolean hard) {
        step = Step.GOING;
        this.place = place;
        this.center = center.immutable();
        this.gate = gate.immutable();
        this.crew = crew;
        this.hard = hard;
        taken = fallen = false;
        alarm.clear();
    }

    void chase(long day) { chase = day; }
    void take() { taken = true; }
    void fell() { fallen = true; }

    void flee(BlockPos to, long until) {
        step = Step.FLEEING;
        meet = to.immutable();
        this.until = until;
    }

    /** Uno más, salga como salga: se da uno al día. */
    void count(long day) {
        if (hard) {
            lastHard = day;
            return;
        }
        today = today(day) + 1;
        this.day = day;
    }

    void won(boolean quiet) {
        done++;
        if (quiet) clean++;
        if (hard) harder++;
    }

    void close() {
        step = Step.NONE;
        alarm.clear();
    }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("step", step.ordinal());
        tag.putString("place", place.id);
        tag.putLong("center", center.asLong());
        tag.putLong("gate", gate.asLong());
        tag.putLong("meet", meet.asLong());
        tag.putInt("crew", crew);
        tag.putBoolean("hard", hard);
        tag.putBoolean("taken", taken);
        tag.putBoolean("fallen", fallen);
        tag.putBoolean("sung", alarm.hasSung());
        tag.putLong("until", until);
        tag.putInt("today", today);
        tag.putLong("day", day);
        tag.putLong("last_hard", lastHard);
        tag.putLong("chase", chase);
        tag.putInt("done", done);
        tag.putInt("clean", clean);
        tag.putInt("harder", harder);
        return tag;
    }

    public void load(CompoundTag tag) {
        Place where = Place.byId(tag.getString("place"));
        step = where == null ? Step.NONE : Step.values()[Math.clamp(tag.getInt("step"), 0, Step.values().length - 1)];
        place = where == null ? Place.BRIDGE : where;
        center = BlockPos.of(tag.getLong("center"));
        gate = BlockPos.of(tag.getLong("gate"));
        meet = BlockPos.of(tag.getLong("meet"));
        crew = tag.getInt("crew") & Crew.ALL;
        hard = tag.getBoolean("hard");
        taken = tag.getBoolean("taken");
        fallen = tag.getBoolean("fallen");
        alarm.sung(tag.getBoolean("sung"));
        until = tag.getLong("until");
        today = Math.max(0, tag.getInt("today"));
        day = tag.getLong("day");
        lastHard = tag.contains("last_hard") ? tag.getLong("last_hard") : -1;
        chase = tag.contains("chase") ? tag.getLong("chase") : -1;
        done = Math.max(0, tag.getInt("done"));
        clean = Math.max(0, tag.getInt("clean"));
        harder = Math.max(0, tag.getInt("harder"));
    }
}
