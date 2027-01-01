package com.myhunterxh.clinic;

import com.myhunterxh.plot.Cast;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Alguien en una camilla: lo que tiene, lo que dice que le ha pasado y lo que ya se sabe. En la pantalla de quien juega solo está lo último. */
public final class Patient {

    private Cast who;
    private @Nullable Ill ill;
    /** Lo que se ha visto, lo que se ha oído y lo que ha dicho. */
    private @Nullable Ill.Knot knot;
    private @Nullable Pulse pulse;
    private @Nullable Ill.Cause says;
    /** ¿Miente? Entonces ha empujado algo debajo de la cama. */
    private boolean hides;
    /** Lo que contesta, si es algo suyo; vacío, lo que contestaría cualquiera. */
    private String line = "";
    private int words;
    /** Las horas que le quedan antes de irse a otro sitio; cero, no tiene prisa. */
    private int waits;
    private boolean urgent, looked, heard, asked, cured, gone, own;
    private int wrong;

    private Patient(Cast who) { this.who = who; }

    /** Tiene eso y cuenta lo que le ha pasado. */
    public Patient(Cast who, Ill ill, int words) {
        this(who);
        this.ill = ill;
        this.words = words;
        knot = ill.knot;
        pulse = ill.pulse;
        says = ill.cause;
    }

    /** Dice que es otra cosa. {@code hides}: es mentira, y tiene algo debajo de la cama. */
    public Patient says(Ill.Cause what, boolean hides) {
        says = what;
        this.hides = hides;
        return this;
    }

    public Patient line(String key) {
        line = key;
        return this;
    }

    /** Tiene prisa: se va dentro de esas horas. */
    public Patient hurries(int hours) {
        urgent = true;
        waits = hours;
        return this;
    }

    // ── Preguntar ─────────────────────────────────────────────────────────────

    public Cast who() { return who; }
    /** Lo que tiene. En la pantalla no se sabe hasta que se cura. */
    public @Nullable Ill ill() { return ill; }
    public @Nullable Ill.Knot knot() { return looked ? knot : null; }
    public @Nullable Pulse pulse() { return heard ? pulse : null; }
    public @Nullable Ill.Cause says() { return asked ? says : null; }
    /** ¿Ha escondido algo al contestar? */
    public boolean hides() { return asked && hides; }
    /** ¿Miente? En la pantalla no se sabe hasta que se le pregunta. */
    public boolean lies() { return hides; }
    public boolean isLooked() { return looked; }
    public boolean isHeard() { return heard; }
    public boolean isAsked() { return asked; }
    public boolean isCured() { return cured; }
    public boolean isGone() { return gone; }
    public boolean isDone() { return cured || gone; }
    public boolean isUrgent() { return urgent; }
    public int waits() { return waits; }
    public int wrong() { return wrong; }
    boolean isOwn() { return own; }

    /** Cómo se presenta. */
    public Component hello() { return Clinic.tr("hello." + who.id()); }

    /** Lo que contesta. Vacío si aún no se le ha preguntado. */
    public Component answer() { return !asked || says == null ? Component.empty() : line.isEmpty() ? Clinic.tr("says." + says.id() + "." + (1 + Math.floorMod(words, 3))) : Component.translatable(line); }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    void look() { looked = true; }
    void hear() { heard = true; }
    void ask() { asked = true; }
    void miss() { wrong++; }
    void leave() { gone = true; }

    void cure(boolean own) {
        cured = true;
        this.own = own;
    }

    /** Una hora más. True si se cansa de esperar. */
    boolean tires() { return urgent && waits > 0 && --waits == 0; }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    /** {@code all} a false, solo lo que ya sabe quien juega. */
    CompoundTag save(boolean all) {
        CompoundTag tag = new CompoundTag();
        tag.putString("who", who.id());
        if (ill != null && (all || cured)) tag.putString("ill", ill.id());
        if (knot != null && (all || looked)) tag.putInt("knot", knot.ordinal());
        if (pulse != null && (all || heard)) tag.putInt("pulse", pulse.ordinal());
        if (says != null && (all || asked)) tag.putInt("says", says.ordinal());
        tag.putBoolean("hides", hides && (all || asked));
        tag.putString("line", line);
        tag.putInt("words", words);
        tag.putInt("waits", waits);
        tag.putInt("wrong", wrong);
        tag.putBoolean("urgent", urgent);
        tag.putBoolean("looked", looked);
        tag.putBoolean("heard", heard);
        tag.putBoolean("asked", asked);
        tag.putBoolean("cured", cured);
        tag.putBoolean("gone", gone);
        tag.putBoolean("own", own);
        return tag;
    }

    static Patient load(CompoundTag tag) {
        Patient it = new Patient(Cast.byId(tag.getString("who")));
        it.ill = Ill.byId(tag.getString("ill"));
        it.knot = one(Ill.Knot.values(), tag, "knot");
        it.pulse = one(Pulse.values(), tag, "pulse");
        it.says = one(Ill.Cause.values(), tag, "says");
        it.hides = tag.getBoolean("hides");
        it.line = tag.getString("line");
        it.words = tag.getInt("words");
        it.waits = Math.max(0, tag.getInt("waits"));
        it.wrong = Math.max(0, tag.getInt("wrong"));
        it.urgent = tag.getBoolean("urgent");
        it.looked = tag.getBoolean("looked");
        it.heard = tag.getBoolean("heard");
        it.asked = tag.getBoolean("asked");
        it.cured = tag.getBoolean("cured");
        it.gone = tag.getBoolean("gone");
        it.own = tag.getBoolean("own");
        return it;
    }

    private static <T> @Nullable T one(T[] all, CompoundTag tag, String key) { return tag.contains(key) ? all[Math.clamp(tag.getInt(key), 0, all.length - 1)] : null; }
}
