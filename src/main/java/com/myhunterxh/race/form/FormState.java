package com.myhunterxh.race.form;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

/**
 * Lo que sabe un jugador de su forma: cuáles le han dado y cuánto le falta para repetir. Se queda al renacer, también la de otra raza: al volver a ser
 * de esa, sigue teniéndola. La que lleva puesta ahora mismo no se guarda: al salir del juego se vuelve al cuerpo.
 */
public final class FormState {

    private final Set<Form> given = EnumSet.noneOf(Form.class);
    /** Ticks que faltan para poder transformarse otra vez, y de cuántos eran. */
    private int wait, waitOf;

    // Lo de ahora mismo.
    @Nullable private Form worn;
    private double speed;
    private boolean turning;

    /** ¿Se la han dado? Quien manda en la aldea de su raza la tiene aunque no esté aquí: eso lo sabe {@link Forms#owns}. */
    public boolean has(Form form) { return given.contains(form); }

    void give(Form form) { given.add(form); }
    void takeAway(Form form) { given.remove(form); }

    public int waitTicks() { return wait; }
    public int waitOf() { return waitOf; }

    void setWait(int ticks) { wait = waitOf = Math.max(0, ticks); }

    /** Un tick menos. True si acaba de terminar. */
    public boolean rest() { return wait > 0 && --wait == 0; }

    /** La que lleva puesta, o null si está en su cuerpo. */
    @Nullable
    public Form worn() { return worn; }

    /** Bloques por tick a los que va de viaje. Lo dice el servidor: los ajustes de cada cual no cuentan. */
    public double speed() { return speed; }

    /** Se está transformando: aún tiene su cuerpo. */
    public boolean isTurning() { return turning; }

    public void wear(@Nullable Form form, double speed) {
        this.worn = form;
        this.speed = speed;
    }

    public void setTurning(boolean turning) { this.turning = turning; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag all = new ListTag();
        given.forEach(f -> all.add(StringTag.valueOf(f.id)));
        tag.put("given", all);
        tag.putInt("wait", wait);
        tag.putInt("wait_of", waitOf);
        return tag;
    }

    public void load(CompoundTag tag) {
        given.clear();
        for (Tag one : tag.getList("given", Tag.TAG_STRING)) if (Form.byId(one.getAsString()) instanceof Form f) given.add(f);
        wait = Math.max(0, tag.getInt("wait"));
        waitOf = Math.max(wait, tag.getInt("wait_of"));
        wear(null, 0);
        turning = false;
    }

    public void copyFrom(FormState other) { load(other.save()); }
}
