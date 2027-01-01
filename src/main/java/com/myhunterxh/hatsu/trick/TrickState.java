package com.myhunterxh.hatsu.trick;

import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.trick.Pick.Drawn;
import com.myhunterxh.hatsu.trick.Pick.Figure;
import com.myhunterxh.hatsu.trick.Pick.Mirage;
import com.myhunterxh.hatsu.trick.Pick.Use;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lo que un jugador guarda de los Hatsus que engañan, invocan o piden un precio. Lo elegido y el dibujo se quedan al renacer; los corazones, no:
 * van en otra clave. También está aquí lo que es de otro y tiene que volver: lo que lleva un papel suyo y la criatura en la que va metido.
 */
public final class TrickState {

    public static final int MOST_HEARTS = 5;

    /** El cuerpo prestado de Dos en uno, para quien lo ve. {@code look}, cómo es esa criatura en concreto. */
    public record Body(EntityType<?> type, CompoundTag look, EntityDimensions size) {}

    private Drawn drawn = Drawn.TIGER;
    private byte[] sketch = new byte[Sketch.SIZE];
    private Figure figure = Figure.CRANE;
    private Use use = Use.BURST;
    private Mirage mirage = Mirage.GROUND;
    /** Lo que lleva un papel suyo, o vacío. Sale de aquí en el mismo momento en que alguien lo recibe. */
    private CompoundTag parcel = new CompoundTag();
    /** La criatura en la que va metido, entera, o vacío. */
    private CompoundTag host = new CompoundTag();

    private final List<Heart> hearts = new ArrayList<>();
    private int worn;
    /** Ticks que faltan para que otro corazón pueda salvarle. */
    private int lifeWait;

    // Lo de ahora mismo: no se guarda.
    private final Map<String, Ongoing> out = new LinkedHashMap<>();
    @Nullable private Body body;
    @Nullable private HatsuTechnique open;

    // ── Lo elegido ────────────────────────────────────────────────────────────

    public Drawn drawn() { return drawn; }
    public byte[] sketch() { return sketch; }
    public Figure figure() { return figure; }
    public Use use() { return use; }
    public Mirage mirage() { return mirage; }

    public void draw(Drawn what) { drawn = what; }
    public void setSketch(byte[] raw) { sketch = Sketch.clean(raw); }
    public void setMirage(Mirage what) { mirage = what; }

    public void fold(Figure figure, Use use) {
        this.figure = figure;
        this.use = use;
    }

    // ── Lo que tiene que volver ───────────────────────────────────────────────

    CompoundTag parcel() { return parcel; }
    void setParcel(CompoundTag tag) { parcel = tag; }
    CompoundTag host() { return host; }
    void setHost(CompoundTag tag) { host = tag; }

    // ── Los corazones ─────────────────────────────────────────────────────────

    public List<Heart> hearts() { return hearts; }

    /** El que gastaría ahora, o null si no tiene ninguno. */
    @Nullable
    public Heart worn() { return hearts.isEmpty() ? null : hearts.get(wornIndex()); }

    public int wornIndex() { return Math.clamp(worn, 0, Math.max(0, hearts.size() - 1)); }
    public void wear(int i) { worn = Math.clamp(i, 0, MOST_HEARTS - 1); }

    /** False si ya tiene los cinco. */
    public boolean addHeart(Heart heart) { return hearts.size() < MOST_HEARTS && hearts.add(heart); }

    public int lifeWait() { return lifeWait; }
    void setLifeWait(int ticks) { lifeWait = Math.max(0, ticks); }

    /** El Hatsu del último corazón gastado, por si es de dos toques y falta el segundo. */
    @Nullable
    public HatsuTechnique open() { return open; }
    public void setOpen(HatsuTechnique tech) { open = tech; }

    // ── Lo de ahora mismo ─────────────────────────────────────────────────────

    /** ¿Tiene en marcha ese Hatsu? Mientras, volver a pulsarlo no cuesta nada, y la recarga empieza al acabar. */
    public boolean isOut(String technique) { return out.containsKey(technique); }

    @Nullable Ongoing out(String technique) { return out.get(technique); }
    Collection<Ongoing> outs() { return out.values(); }

    void setOut(String technique, @Nullable Ongoing what) {
        if (what != null) out.put(technique, what);
        else out.remove(technique);
    }

    /** El cuerpo que lleva puesto, o null si es el suyo. Lo saben el servidor y quien lo ve. */
    @Nullable
    public Body body() { return body; }
    public void setBody(@Nullable Body body) { this.body = body; }

    // ── Guardar ───────────────────────────────────────────────────────────────

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("drawn", drawn.ordinal());
        if (Sketch.inked(sketch) > 0) tag.putByteArray("sketch", sketch.clone());
        tag.putInt("figure", figure.ordinal());
        tag.putInt("use", use.ordinal());
        tag.putInt("mirage", mirage.ordinal());
        if (!parcel.isEmpty()) tag.put("parcel", parcel.copy());
        if (!host.isEmpty()) tag.put("host", host.copy());
        return tag;
    }

    public void load(CompoundTag tag) {
        drawn = Pick.of(Drawn.values(), tag.getInt("drawn"));
        sketch = Sketch.clean(tag.getByteArray("sketch"));
        figure = Pick.of(Figure.values(), tag.getInt("figure"));
        use = Pick.of(Use.values(), tag.getInt("use"));
        mirage = Pick.of(Mirage.values(), tag.getInt("mirage"));
        parcel = tag.getCompound("parcel").copy();
        host = tag.getCompound("host").copy();
    }

    public CompoundTag saveHearts() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        hearts.forEach(h -> list.add(h.save()));
        tag.put("all", list);
        tag.putInt("worn", worn);
        tag.putInt("wait", lifeWait);
        return tag;
    }

    public void loadHearts(CompoundTag tag) {
        hearts.clear();
        for (Tag one : tag.getList("all", Tag.TAG_COMPOUND)) addHeart(Heart.load((CompoundTag) one));
        wear(tag.getInt("worn"));
        setLifeWait(tag.getInt("wait"));
    }

    public void copyFrom(TrickState other) {
        load(other.save());
        loadHearts(other.saveHearts());
    }
}
