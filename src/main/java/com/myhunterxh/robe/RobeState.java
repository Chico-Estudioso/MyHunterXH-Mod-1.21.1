package com.myhunterxh.robe;

import com.myhunterxh.race.RaceState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * El vestuario de un jugador: su única túnica, las pegatinas ganadas y lo que ha decidido no enseñar. Mientras se pinta solo hay un
 * <b>borrador</b>, que nadie ve ni se lleva puesto. Se la pone al guardarla para siempre, y desde ahí el dibujo no cambia.
 */
public final class RobeState {

    /** Nadie lleva nada. No se toca. */
    public static final CompoundTag NO_UNIFORM = new CompoundTag();

    private boolean owned;
    // Hasta elegir otra cosa, el primer injerto se enseña solo. Sin piezas se ve la armadura.
    private Appearance preferred = Appearance.GRAFTS;
    /** ¿Está el dibujo guardado para siempre? Quien la tenía de antes de que esto existiera todavía puede cambiarlo, una última vez. */
    private boolean sealed;
    /** ¿Se la pone también la gente de su clan? */
    private boolean shared;
    /** Solo lo sabe el cliente, y de su propio jugador: si hay un clan al que vestir. */
    private boolean clan;
    private RobeDesign design = RobeDesign.BLANK;
    /** Lo que se está pintando y todavía no es la túnica. */
    private RobeDesign draft = RobeDesign.BLANK;
    private RobeDesign cutFrom;
    private CompoundTag uniform = NO_UNIFORM;
    private final Set<Sticker> earned = EnumSet.noneOf(Sticker.class);
    private final Set<RobeExtra> hidden = EnumSet.noneOf(RobeExtra.class);
    private boolean dirty;

    public boolean isOwned() { return owned; }
    /** ¿La lleva puesta ahora? */
    public boolean isWorn() { return owned && preferred == Appearance.ROBE; }
    public Appearance appearance(RaceState race) {
        return preferred.available(this, race) ? preferred : Appearance.ARMOR;
    }

    public void choose(Appearance next, RaceState race) {
        if (!next.available(this, race) || preferred == next) return;
        preferred = next;
        dirty = true;
    }
    public RobeDesign design() { return design; }
    public boolean isSealed() { return sealed; }
    /** Lo que sale en el taller: el borrador o, ya guardada, la túnica. */
    public RobeDesign draft() { return sealed ? design : draft; }
    public boolean isShared() { return shared; }
    public boolean hasClan() { return clan; }
    public Set<Sticker> earned() { return Collections.unmodifiableSet(earned); }
    public boolean hides(RobeExtra extra) { return hidden.contains(extra); }
    public Set<RobeExtra> hidden() { return Collections.unmodifiableSet(hidden); }

    /** Guarda el borrador. No cambia nada de lo que se ve, ni se manda a nadie más. */
    public void setDraft(RobeDesign next) { if (!sealed) draft = next.only(earned); }

    /** Para siempre: el borrador pasa a ser la túnica, y se la pone. Falso si ya estaba guardada. */
    public boolean seal() {
        if (sealed) return false;
        design = draft;
        owned = sealed = dirty = true;
        preferred = Appearance.ROBE;
        return true;
    }

    /** Vuelve a dejar pintarla. Solo lo hace una orden de operador. */
    public void reopen() {
        if (!sealed) return;
        sealed = false;
        draft = design;
    }

    public boolean earn(Sticker sticker) {
        if (!earned.add(sticker)) return false;
        return dirty = true;
    }

    public void wear(boolean on) {
        if (!owned || isWorn() == on) return;
        preferred = on ? Appearance.ROBE : Appearance.ARMOR;
        dirty = true;
    }

    public void share(boolean on) {
        if (shared == on) return;
        shared = on;
        dirty = true;
    }

    /** Lo que se pone la gente de su clan: la misma, sin las pegatinas, que son de quien las ha ganado. Vacío si no toca. */
    public CompoundTag uniform() {
        if (!owned || !shared) return NO_UNIFORM;
        if (cutFrom != design) {
            cutFrom = design;
            uniform = design.only(Set.of()).save();
        }
        return uniform;
    }

    public void hide(Collection<RobeExtra> what) {
        if (hidden.equals(Set.copyOf(what))) return;
        hidden.clear();
        hidden.addAll(what);
        dirty = true;
    }

    /** Con la túnica ya guardada solo cambian las pegatinas, que se siguen ganando después. Las que no se haya ganado se caen. */
    public void restick(RobeDesign from) {
        if (!sealed) return;
        RobeDesign next = design.with(from.stickers()).only(earned);
        if (next.equals(design)) return;
        design = next;
        dirty = true;
    }

    public boolean takeDirty() {
        boolean was = dirty;
        dirty = false;
        return was;
    }

    // ── Guardar y mandar ──────────────────────────────────────────────────────

    /** Lo que ven los demás. Sin túnica puesta no hace falta mandar el dibujo. */
    public CompoundTag look() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("owned", owned);
        tag.putBoolean("worn", isWorn());
        tag.putString("appearance", preferred.name());
        if (isWorn()) tag.put("design", design.save());
        tag.put("hidden", names(hidden.stream().map(Enum::name).toList()));
        return tag;
    }

    public CompoundTag save() {
        CompoundTag tag = look();
        if (owned) tag.put("design", design.save());
        tag.putBoolean("sealed", sealed);
        if (!sealed && draft != RobeDesign.BLANK) tag.put("draft", draft.save());
        tag.putBoolean("shared", shared);
        tag.put("earned", names(earned.stream().map(Sticker::id).toList()));
        return tag;
    }

    public void load(CompoundTag tag) {
        owned = tag.getBoolean("owned");
        shared = tag.getBoolean("shared");
        clan = tag.getBoolean("clan");
        RobeDesign next = tag.contains("design") ? RobeDesign.load(tag.getCompound("design")) : RobeDesign.BLANK;
        if (!next.equals(design)) design = next; // el mismo objeto si no ha cambiado: el cliente no la vuelve a coser
        sealed = tag.getBoolean("sealed");
        draft = tag.contains("draft") ? RobeDesign.load(tag.getCompound("draft")) : design; // la de antes sigue por donde iba
        earned.clear();
        for (Tag t : tag.getList("earned", Tag.TAG_STRING)) {
            Sticker s = Sticker.byId(t.getAsString());
            if (s != null) earned.add(s);
        }
        hidden.clear();
        for (Tag t : tag.getList("hidden", Tag.TAG_STRING)) {
            for (RobeExtra e : RobeExtra.values()) if (e.name().equals(t.getAsString())) hidden.add(e);
        }
        // Partidas anteriores: respetar la túnica puesta y los rasgos ocultos.
        preferred = owned && tag.getBoolean("worn") ? Appearance.ROBE
                : hides(RobeExtra.RACE) ? Appearance.ARMOR : Appearance.GRAFTS;
        if (tag.contains("appearance")) {
            preferred = Appearance.ARMOR;
            for (Appearance mode : Appearance.values()) {
                if (mode.name().equals(tag.getString("appearance")) && (mode != Appearance.ROBE || owned)) preferred = mode;
            }
        }
    }

    public void copyFrom(RobeState other) { load(other.save()); }

    private static ListTag names(Collection<String> all) {
        ListTag list = new ListTag();
        for (String s : all) list.add(StringTag.valueOf(s));
        return list;
    }
}
