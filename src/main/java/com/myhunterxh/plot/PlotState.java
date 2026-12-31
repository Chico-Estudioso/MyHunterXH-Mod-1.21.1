package com.myhunterxh.plot;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Por dónde va alguien en la trama de una profesión. Aquí solo se apunta: qué pasa en cada parte lo dice su {@link Script}. Al renacer se queda. */
public final class PlotState {

    /** 0 si no ha empezado; de 1 a {@link Plot#CHAPTERS}, el capítulo; uno más, terminada. */
    private int chapter;
    /** La parte del capítulo en la que está; vacía mientras espera al siguiente. */
    private String beat = "";
    private BlockPos spot = BlockPos.ZERO;
    /** Desde cuándo puede sonar el Teléfono. */
    private long ready;
    /** En qué vida le conocieron. */
    private int life;
    /** Todo a unos pasos y sin mirar el grado. Para probar. */
    private boolean close;
    /** Lo que se ha elegido y lo que hay que recordar. */
    private CompoundTag notes = new CompoundTag();

    public int chapter() { return chapter; }
    public String beat() { return beat; }
    public boolean is(String which) { return beat.equals(which); }
    /** ¿Hay un capítulo a medias? */
    public boolean isOpen() { return !beat.isEmpty(); }
    public boolean isOver() { return chapter > Plot.CHAPTERS; }
    public BlockPos spot() { return spot; }
    public boolean isClose() { return close; }
    public int note(String key) { return notes.getInt(key); }
    long ready() { return ready; }
    int life() { return life; }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    public void note(String key, int value) { notes.putInt(key, value); }
    public void moveTo(BlockPos at) { spot = at.immutable(); }
    void beat(String which) { beat = which; }
    void meet(int life) { this.life = life; }

    /** Se queda a la espera de ese capítulo. */
    void waitFor(int chapter, long ready) {
        this.chapter = chapter;
        this.ready = ready;
        beat = "";
    }

    /** Vuelve a empezar por ahí, con todo cerca. */
    void restart(int chapter, int life) {
        this.life = life;
        close = true;
        waitFor(chapter, 0);
    }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("chapter", chapter);
        tag.putString("beat", beat);
        tag.putLong("spot", spot.asLong());
        tag.putLong("ready", ready);
        tag.putInt("life", life);
        tag.putBoolean("close", close);
        tag.put("notes", notes.copy());
        return tag;
    }

    public void load(CompoundTag tag) {
        chapter = Math.clamp(tag.getInt("chapter"), 0, Plot.CHAPTERS + 1);
        beat = isOver() ? "" : tag.getString("beat");
        spot = BlockPos.of(tag.getLong("spot"));
        ready = tag.getLong("ready");
        life = Math.max(0, tag.getInt("life"));
        close = tag.getBoolean("close");
        notes = tag.getCompound("notes").copy();
    }
}
