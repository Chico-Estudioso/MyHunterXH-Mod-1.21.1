package com.myhunterxh.village.tale;

import net.minecraft.nbt.CompoundTag;

import java.util.Locale;

/** Por dónde va alguien en «¿De dónde vengo?», con la gente de una raza. Se guarda con lo demás de su aldea, y se queda al renacer. */
public final class Tale {

    /** Las cuatro preguntas que se le pueden hacer a quien manda en la aldea. */
    public static final int QUESTIONS = 4;

    /** Lo que solo pasa una vez. */
    public enum Once {
        /** No hay ninguna Sede a mano: la hoja se ve desde el Teléfono. */
        COPY,
        /** Ha contestado a lo primero, y a por qué ha venido. */
        MET, CAME,
        /** El Huésped ya le ha dicho lo suyo. */
        HOST,
        /** Ha dejado salir a quien guarda la puerta, y ya está en su clan. */
        FREED, JOINED,
        /** Sin mirar las estrellas ni la hora. Para probar. */
        RUSHED;

        private final int bit = 1 << ordinal();
    }

    private Beat beat = Beat.VISION;
    /** Ya le han llamado para contarle esta parte. */
    private boolean told;
    /** Hasta cuándo no llama nadie, en el reloj del mundo. */
    private long ready;
    /** Las noches que ha pasado algo, y el día de la última. */
    private int nights;
    private long night = -1;
    private int asked, once;
    /** El día en que recogió lo último que le guardaban. */
    private long gift;

    public Beat beat() { return beat; }
    public boolean is(Beat b) { return beat == b; }
    public boolean isPast(Beat b) { return beat.compareTo(b) > 0; }
    public boolean isTold() { return told; }
    public long ready() { return ready; }
    public int nights() { return nights; }
    public long night() { return night; }
    public long gift() { return gift; }

    public boolean has(Once what) { return (once & what.bit) != 0; }
    void mark(Once what) { once |= what.bit; }

    public boolean isAsked(int question) { return (asked & 1 << question) != 0; }
    public int questionsLeft() { return QUESTIONS - Integer.bitCount(asked); }
    void ask(int question) { asked |= 1 << question; }

    /** A la parte siguiente, que no empieza antes de {@code ready}. */
    void go(Beat next, long ready) {
        beat = next;
        told = false;
        this.ready = ready;
    }

    void tell() { told = true; }
    void waitUntil(long when) { ready = when; }
    void spend(long day) { night = day; }
    void nightPassed() { nights++; }
    void receive(long day) { gift = day; }

    /** Por donde se quiera, sin esperar a nada. Para probar. */
    void jump(Beat to) {
        beat = to;
        told = false;
        ready = 0;
        night = -1;
        nights = 9;
        asked = 0;
        once = Once.RUSHED.bit;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("beat", beat.name().toLowerCase(Locale.ROOT));
        tag.putBoolean("told", told);
        tag.putLong("ready", ready);
        tag.putInt("nights", nights);
        tag.putLong("night", night);
        tag.putInt("asked", asked);
        tag.putInt("once", once);
        tag.putLong("gift", gift);
        return tag;
    }

    public void load(CompoundTag tag) {
        if (tag.isEmpty()) return;
        beat = Beat.byId(tag.getString("beat"));
        told = tag.getBoolean("told");
        ready = tag.getLong("ready");
        nights = tag.getInt("nights");
        night = tag.getLong("night");
        asked = tag.getInt("asked");
        once = tag.getInt("once");
        gift = tag.getLong("gift");
    }
}
