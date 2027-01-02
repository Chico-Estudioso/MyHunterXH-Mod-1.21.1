package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Teacher;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * De qué instructores le han hablado a alguien, a quién va a ver y por dónde va su encargo. Las reglas están en {@link Meetings}. Al renacer se pierde, como el
 * vínculo: nadie le conoce.
 */
public final class MeetState {

    /** Va a verle, ya se lo ha pedido, o ya está hecho y falta que le enseñe. */
    public enum Step { GO, ASKED, DONE }

    /** De quién le han hablado, y quién. */
    private final Map<Teacher, String> heard = new LinkedHashMap<>();
    private @Nullable Teacher current;
    private @Nullable BlockPos spot;
    private Step step = Step.GO;
    /** Qué toca dentro del encargo: el final de la clave de su texto. */
    private String goal = "";
    private int have, need = 1, tries, mask;
    private long seed;
    /** El sitio donde empezó, para quien hace dar vueltas. */
    private @Nullable BlockPos home;
    /** Lo que le debe a quien cobra, y la última noche que se lo recordó. */
    private int debt;
    private long night = -1;
    /** Las veces que se ha presentado a quien no se acuerda de nadie, y el último día. No se pierde por irse a ver a otro. */
    private int introduced;
    private long introducedOn = -1;
    /** Los segundos que lleva encima el muñeco de Kalluto, o -1 si no lo tiene, y las veces que se le ha mojado. Tampoco se pierde por irse a ver a otro. */
    private int doll = -1, soaked;
    /** Los segundos seguidos que lleva mojándose o sin él, y qué hora era. No se guarda. */
    int adrift;
    long clock = -1;
    /** Ya le han dicho quién enseña a los de su tipo. */
    private boolean told;
    /** Con todo a unos pasos: es una prueba. */
    private boolean close;

    // ── De quién le han hablado ───────────────────────────────────────────────

    /** True si es la primera vez. */
    public boolean hear(Teacher t, String from) { return heard.putIfAbsent(t, from) == null; }
    public boolean hasHeard(Teacher t) { return heard.containsKey(t); }
    public List<Teacher> heard() { return List.copyOf(heard.keySet()); }
    public void forget(Teacher t) { heard.remove(t); }

    // ── A quién va a ver ──────────────────────────────────────────────────────

    public @Nullable Teacher current() { return current; }
    public boolean is(Teacher t) { return current == t; }

    public void begin(Teacher t, @Nullable BlockPos at, long seed, boolean close) {
        clear();
        current = t;
        spot = at;
        this.seed = seed;
        this.close = close;
    }

    public void clear() {
        current = null;
        spot = home = null;
        step = Step.GO;
        goal = "";
        have = tries = mask = 0;
        need = 1;
        close = false;
    }

    /** Dónde está. Null: no tiene sitio, y es él quien aparece. */
    public @Nullable BlockPos spot() { return spot; }
    public void moveTo(@Nullable BlockPos at) { spot = at; }
    public @Nullable BlockPos home() { return home; }
    public void settle(BlockPos at) { home = at.immutable(); }

    // ── El encargo ────────────────────────────────────────────────────────────

    public boolean at(Step what) { return step == what; }
    public boolean isAsked() { return step == Step.ASKED; }
    public void step(Step to) { step = to; }

    public String goal() { return goal; }
    public int have() { return have; }
    public int need() { return need; }

    /** Lo que toca ahora, y cuánto hay que hacer. */
    public void aim(String goal, int need) {
        this.goal = goal;
        this.need = Math.max(1, need);
        have = 0;
    }

    public void setHave(int now) { have = Math.max(0, Math.min(need, now)); }

    /** Las veces que ha salido mal. No cuesta nada: cuantas más, más fácil. */
    public int tries() { return tries; }
    /** Ha salido mal: se empieza de nuevo. */
    public void fail() {
        tries++;
        have = mask = 0;
    }
    /** Ha salido mal, pero lo que llevaba hecho vale. */
    public void slip() { tries++; }

    public long seed() { return seed; }
    public void reseed(long to) { seed = to; }
    /** Lo que ya ha hecho, en los encargos que se hacen en cualquier orden. */
    public boolean has(int what) { return (mask & 1 << what) != 0; }
    public void mark(int what) { mask |= 1 << what; }

    public boolean isClose() { return close; }

    // ── Lo que debe ───────────────────────────────────────────────────────────

    public int debt() { return debt; }
    public void owe(int jenny) { debt = Math.max(0, jenny); }
    public long night() { return night; }
    public void remind(long on) { night = on; }

    // ── Presentarse ───────────────────────────────────────────────────────────

    public int introduced() { return introduced; }
    public long introducedOn() { return introducedOn; }
    public void introduce(long day) {
        introduced++;
        introducedOn = day;
    }
    /** Vuelta a empezar. */
    public void stranger() {
        introduced = 0;
        introducedOn = -1;
    }

    // ── El muñeco de papel ────────────────────────────────────────────────────

    public int doll() { return doll; }
    public int soaked() { return soaked; }
    public void carry(int seconds) { doll = seconds; }
    /** Se ha deshecho: el siguiente empieza de cero. */
    void soak() {
        soaked++;
        doll = 0;
    }
    void unload() {
        doll = -1;
        soaked = adrift = 0;
        clock = -1;
    }

    public boolean isTold() { return told; }
    public void tell() { told = true; }

    // ── Guardar ───────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag out = new CompoundTag(), from = new CompoundTag();
        // El orden en que se lo han dicho cuenta, y un CompoundTag no lo guarda.
        out.putString("order", String.join(",", heard.keySet().stream().map(t -> t.id).toList()));
        heard.forEach((t, who) -> from.putString(t.id, who));
        out.put("heard", from);
        if (current != null) out.putString("current", current.id);
        if (spot != null) out.putLong("spot", spot.asLong());
        if (home != null) out.putLong("home", home.asLong());
        out.putInt("step", step.ordinal());
        out.putString("goal", goal);
        out.putInt("have", have);
        out.putInt("need", need);
        out.putInt("tries", tries);
        out.putInt("mask", mask);
        out.putLong("seed", seed);
        out.putInt("debt", debt);
        out.putLong("night", night);
        out.putInt("introduced", introduced);
        out.putLong("introducedOn", introducedOn);
        out.putInt("doll", doll);
        out.putInt("soaked", soaked);
        out.putBoolean("told", told);
        out.putBoolean("close", close);
        return out;
    }

    public void load(CompoundTag tag) {
        heard.clear();
        CompoundTag from = tag.getCompound("heard");
        for (String id : tag.getString("order").split(",")) {
            Teacher t = Teacher.byId(id);
            if (t != null) heard.put(t, from.getString(id));
        }
        current = Teacher.byId(tag.getString("current"));
        spot = tag.contains("spot") ? BlockPos.of(tag.getLong("spot")) : null;
        home = tag.contains("home") ? BlockPos.of(tag.getLong("home")) : null;
        step = Step.values()[Math.floorMod(tag.getInt("step"), Step.values().length)];
        goal = tag.getString("goal");
        need = Math.max(1, tag.getInt("need"));
        have = Math.min(need, tag.getInt("have"));
        tries = tag.getInt("tries");
        mask = tag.getInt("mask");
        seed = tag.getLong("seed");
        debt = tag.getInt("debt");
        night = tag.contains("night") ? tag.getLong("night") : -1;
        introduced = tag.getInt("introduced");
        introducedOn = tag.contains("introducedOn") ? tag.getLong("introducedOn") : -1;
        doll = tag.contains("doll") ? tag.getInt("doll") : -1;
        soaked = tag.getInt("soaked");
        told = tag.getBoolean("told");
        close = tag.getBoolean("close");
    }
}
