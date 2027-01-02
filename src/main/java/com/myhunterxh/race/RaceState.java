package com.myhunterxh.race;

import com.myhunterxh.race.gift.Debt;
import com.myhunterxh.race.gift.Moon;
import com.myhunterxh.race.gift.Puddles;
import com.myhunterxh.race.piece.Change;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Slot;
import com.myhunterxh.race.piece.Worn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** De qué raza es, lo que lleva puesto en el cuerpo y lo que le va pasando. Es su cuerpo, no su aura: al renacer se queda entero. */
public final class RaceState {

    /** El cuerpo chorreando. */
    public static final int SOAKED = 100;
    /** Lo que cabe en la bodega de un autómata con la mejor nota. */
    public static final int HOLD = 27;
    /** Moverse menos que esto en un segundo es estar quieto. */
    private static final double STILL = 0.1;

    private Race race = Race.HUMANA;
    /** Desplazamiento visual respecto a la quinta fila de la skin. Vale cero en las partidas anteriores. */
    private int eyeOffset;
    /** Lo mojado que está, de 0 a {@link #SOAKED}. Solo lo lleva la gente del agua. */
    private double wet;
    /** De qué criaturas ha probado la carne, por su nombre de registro. */
    private final Set<String> tasted = new LinkedHashSet<>();
    private final Map<Slot, Worn> worn = new EnumMap<>(Slot.class);
    /** Lo que un autómata se ha quitado y guarda: de cada pieza, la mejor que ha tenido. */
    private final Map<Piece, Worn> spare = new EnumMap<>(Piece.class);
    private final SimpleContainer hold = new SimpleContainer(HOLD);
    /** Ya se le ha despertado el Hatsu de nacimiento. */
    private boolean awake;
    /** Viales llenos en la reserva de un vampiro. */
    private int blood;
    /** Hasta cuándo tiene los mollogones fuera. */
    private long limbs;
    /** Le han enseñado el Hatsu de su aldea. */
    private boolean taught;
    /** Hasta cuándo es niebla. */
    private long mist;
    /** Hasta cuándo está un autómata demasiado caliente para usar sus piezas. */
    private long hot;
    /** A quién le ha hecho sangre un vampiro, de la deuda más vieja a la última. */
    private final List<Debt> debts = new ArrayList<>();
    /** Los charcos marcados, del más viejo al último, y cuándo se podrá volver a viajar entre ellos. */
    private final List<GlobalPos> puddles = new ArrayList<>();
    private long puddleAt;
    /** Lo que ha probado de la ventaja de su raza. Qué es cada bit lo dice {@code race/gift/Gifts}. */
    private int tried;
    private boolean dirty;

    // Lo de ahora mismo. No se guarda.
    /** Cuándo volvió a beber el último golpe. */
    private long sipAt = Long.MIN_VALUE / 2;
    private Vec3 stood = Vec3.ZERO;
    private boolean moving;
    /** Con la pieza de la luna: segundos que lleva escondido, y cuándo podrá volver a hacerlo. */
    private int moonlit;
    private long moonAt = Long.MIN_VALUE / 2;
    /** Ticks que lleva tocando a alguien con el Rayo vital, y hasta cuándo no lo cura nada. */
    private int heat;
    private long drained;
    /** El mollogón que sale ahora, y cuándo podrán volver a parar un golpe. */
    private int limb;
    private long parryAt;
    /** Ticks agachado dentro de un charco. En negativo, ya ha viajado y tiene que levantarse antes de volver. */
    private int dip;
    /** La luna que se le ha contado. */
    private @Nullable Moon moon;

    public Race race() { return race; }
    public int eyeOffset() { return eyeOffset; }

    public void setEyeOffset(int offset) {
        eyeOffset = Math.clamp(offset, -1, 1);
    }
    public boolean is(Race which) { return race == which; }

    /** Al cambiar de cuerpo no queda nada de lo que llevaba el otro. */
    public void setRace(Race next) {
        if (next == race) return;
        race = next;
        wet = 0;
        worn.clear();
        spare.clear();
        awake = taught = false;
        blood = tried = 0;
        debts.clear();
        puddles.clear();
        puddleAt = 0;
        moon = null;
        rest();
        dirty = true;
    }

    public double wet() { return wet; }

    public void setWet(double value) {
        double next = Math.clamp(value, 0, SOAKED);
        dirty |= (int) next != (int) wet; // al cliente, solo cuando se nota
        wet = next;
    }

    public Set<String> tasted() { return Collections.unmodifiableSet(tasted); }

    /** Cierto si es la primera vez. */
    public boolean taste(String who) {
        if (!tasted.add(who)) return false;
        return dirty = true;
    }

    /** ¿Puede volver a beber? Si puede, se apunta. */
    boolean sip(long now, int every) {
        if (sipAt <= now && now - sipAt < every) return false;
        sipAt = now;
        return true;
    }

    // ── Las piezas ────────────────────────────────────────────────────────────

    public Map<Slot, Worn> worn() { return Collections.unmodifiableMap(worn); }
    public boolean hasPieces() { return !worn.isEmpty(); }

    public @Nullable Worn worn(Slot slot) { return worn.get(slot); }

    /** Se la pone. Devuelve la que había en su sitio, o null. */
    public @Nullable Worn wear(Worn piece) {
        dirty = true;
        return worn.put(piece.piece().slot, piece);
    }

    public @Nullable Worn takeOff(Slot slot) {
        dirty = true;
        return worn.remove(slot);
    }

    /** La que tiene guardada de esa pieza, o null. */
    public @Nullable Worn spare(Piece piece) { return spare.get(piece); }

    /** La guarda, si no tenía ya una mejor. */
    public void keep(Worn piece) {
        Worn had = spare.get(piece.piece());
        if (had == null || piece.grade().atLeast(had.grade())) spare.put(piece.piece(), piece);
        dirty = true;
    }

    public @Nullable Worn takeSpare(Piece piece) {
        dirty = true;
        return spare.remove(piece);
    }

    /** Lo que vale eso con lo que lleva puesto; cero si nada se lo da, o si está demasiado caliente para usarlo. */
    public double worth(Change what) {
        if (isHot()) return 0;
        double sum = 0;
        for (Worn w : worn.values()) if (w.piece().good == what || w.piece().bad == what) sum += what.at(w.grade());
        return sum;
    }

    /** La bodega del torso. Lo de dentro no se pierde al morir. */
    public SimpleContainer hold() { return hold; }

    // ── El Hatsu de nacimiento ────────────────────────────────────────────────

    public boolean isAwake() { return awake; }

    /** Se le despierta. Un vampiro empieza con la reserva llena. */
    public void wake(int vials) {
        awake = dirty = true;
        blood = race == Race.VAMPIRO ? vials : 0;
    }

    public int blood() { return blood; }

    public void setBlood(int vials) {
        blood = Math.max(0, vials);
        dirty = true;
    }

    public int heat() { return heat; }
    public void setHeat(int ticks) { heat = ticks; }

    /** Hasta ese momento no lo cura nada. */
    public void dontHeal(long until) { drained = until; }

    public boolean isDrained(long now) { return now < drained; }

    public void growLimbs(long until) {
        limbs = until;
        dirty = true;
    }

    /** Ticks que le quedan fuera, o cero. */
    public long limbsLeft(long now) { return Math.max(0, limbs - now); }

    public int nextLimb(int of) { return limb = (limb + 1) % of; }

    /** ¿Pueden volver a parar? Si pueden, se apunta. */
    public boolean parry(long now, int every) {
        if (now < parryAt) return false;
        parryAt = now + every;
        return true;
    }

    // ── El Hatsu de la aldea ──────────────────────────────────────────────────

    public boolean isTaught() { return taught; }
    public void teach() { taught = dirty = true; }

    public void setMist(long until) {
        mist = until;
        dirty = true;
    }

    public boolean isMist(long now) { return now < mist; }

    /** Sus piezas no valen, ni para bien ni para mal, hasta ese momento. */
    public void overheat(long until) {
        hot = until;
        dirty = true;
    }

    public boolean isHot() { return hot > 0; }

    /** ¿Acaba de enfriarse? */
    public boolean cools(long now) {
        if (!isHot() || now < hot) return false;
        hot = 0;
        return dirty = true;
    }

    /** Lo que estuviera en marcha se acaba: ha muerto o ha cambiado de cuerpo. */
    public void rest() {
        limbs = drained = parryAt = mist = hot = 0;
        heat = dip = 0;
        dirty = true;
    }

    // ── La ventaja de su raza ─────────────────────────────────────────────────

    public List<Debt> debts() { return Collections.unmodifiableList(debts); }

    public @Nullable Debt debt(UUID who) {
        for (Debt d : debts) if (d.who().equals(who)) return d;
        return null;
    }

    /** Le debe sangre, o se la debe otra vez. Con más de {@code most}, se olvida la más vieja. */
    public void owe(Debt debt, int most) {
        debts.removeIf(d -> d.who().equals(debt.who()));
        debts.add(debt);
        while (debts.size() > most) debts.removeFirst();
        dirty = true;
    }

    /** Por dónde andan ahora. A su pantalla solo se le cuenta si falta alguno: el sitio lo enseña el servidor. */
    public void setDebts(Collection<Debt> now) {
        List<Debt> next = List.copyOf(now);
        dirty |= next.size() != debts.size();
        debts.clear();
        debts.addAll(next);
    }

    public List<GlobalPos> puddles() { return Collections.unmodifiableList(puddles); }

    /** Marca ese charco. Con más de los que caben, se olvida el más viejo. */
    public void addPuddle(GlobalPos at) {
        puddles.add(at);
        while (puddles.size() > Puddles.MOST) puddles.removeFirst();
        dirty = true;
    }

    public void dropPuddle(GlobalPos at) { dirty |= puddles.remove(at); }

    /** Ticks que faltan para poder viajar otra vez, o cero. */
    public long puddleWait(long now) { return Math.max(0, puddleAt - now); }

    public void restPuddles(long until) {
        puddleAt = until;
        dirty = true;
    }

    public int dip() { return dip; }
    public void setDip(int ticks) { dip = ticks; }

    public int tried() { return tried; }

    public void tryOut(int bit) {
        dirty |= (tried & bit) == 0;
        tried |= bit;
    }

    /** ¿Es otra luna que la última que se le contó? Si lo es, se apunta. */
    public boolean turns(Moon now) {
        if (moon == now) return false;
        moon = now;
        return true;
    }

    // ── Lo de ahora mismo ─────────────────────────────────────────────────────

    /** Una vez por segundo: ¿se ha movido desde la última? */
    void stand(Vec3 at) {
        moving = at.distanceToSqr(stood) > STILL * STILL;
        stood = at;
    }

    public boolean isMoving() { return moving; }

    /** Un segundo más escondido con la luna llena. Falso si ya no aguanta más: entonces tiene que esperar. */
    boolean hideFromMoon(int most, long now, int rest) {
        if (++moonlit <= most) return true;
        moonlit = 0;
        moonAt = now + rest;
        return false;
    }

    /** Ha dejado de esconderse por su cuenta. Espera como si hubiera aguantado hasta el final. */
    void leaveMoon(long now, int rest) {
        if (moonlit > 0) moonAt = now + rest;
        moonlit = 0;
    }

    boolean canHideFromMoon(long now) { return now >= moonAt; }

    public boolean takeDirty() {
        boolean was = dirty;
        dirty = false;
        return was;
    }

    // ── Guardar ───────────────────────────────────────────────────────────────

    /** Lo que ven los demás. */
    public CompoundTag look() {
        CompoundTag tag = new CompoundTag();
        tag.putString("race", race.id);
        if (eyeOffset != 0) tag.putInt("eyeOffset", eyeOffset);
        tag.put("worn", list(worn));
        if (limbs > 0) tag.putLong("limbs", limbs);
        if (mist > 0) tag.putLong("mist", mist);
        if (hot > 0) tag.putLong("hot", hot);
        return tag;
    }

    /** Lo que sabe su dueño. */
    public CompoundTag own() {
        CompoundTag tag = look();
        tag.putDouble("wet", wet);
        ListTag list = new ListTag();
        for (String s : tasted) list.add(StringTag.valueOf(s));
        tag.put("tasted", list);
        tag.put("spare", list(spare));
        tag.putBoolean("awake", awake);
        tag.putBoolean("taught", taught);
        tag.putInt("blood", blood);
        if (tried != 0) tag.putInt("tried", tried);
        ListTag owed = new ListTag();
        for (Debt d : debts) owed.add(d.save());
        if (!owed.isEmpty()) tag.put("debts", owed);
        ListTag marked = new ListTag();
        for (GlobalPos puddle : puddles) {
            CompoundTag at = new CompoundTag();
            at.putString("where", puddle.dimension().location().toString());
            at.putLong("at", puddle.pos().asLong());
            marked.add(at);
        }
        if (!marked.isEmpty()) tag.put("puddles", marked);
        if (puddleAt > 0) tag.putLong("puddleAt", puddleAt);
        return tag;
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = own();
        if (!hold.isEmpty()) tag.put("hold", ContainerHelper.saveAllItems(new CompoundTag(), hold.getItems(), registries));
        return tag;
    }

    private static ListTag list(Map<?, Worn> pieces) {
        ListTag list = new ListTag();
        for (Worn w : pieces.values()) list.add(w.save());
        return list;
    }

    /** Todo menos la bodega, que solo la conoce el servidor. */
    public void load(CompoundTag tag) {
        race = Race.byId(tag.getString("race"));
        setEyeOffset(tag.getInt("eyeOffset"));
        wet = Math.clamp(tag.getDouble("wet"), 0, SOAKED);
        tasted.clear();
        for (Tag t : tag.getList("tasted", Tag.TAG_STRING)) tasted.add(t.getAsString());
        worn.clear();
        for (Worn w : read(tag, "worn")) worn.put(w.piece().slot, w);
        spare.clear();
        for (Worn w : read(tag, "spare")) spare.put(w.piece(), w);
        limbs = tag.getLong("limbs");
        mist = tag.getLong("mist");
        hot = tag.getLong("hot");
        awake = tag.getBoolean("awake");
        taught = tag.getBoolean("taught");
        blood = tag.getInt("blood");
        tried = tag.getInt("tried");
        debts.clear();
        for (Tag t : tag.getList("debts", Tag.TAG_COMPOUND)) if (Debt.load((CompoundTag) t) instanceof Debt d) debts.add(d);
        puddles.clear();
        for (Tag t : tag.getList("puddles", Tag.TAG_COMPOUND)) {
            CompoundTag at = (CompoundTag) t;
            ResourceLocation where = ResourceLocation.tryParse(at.getString("where"));
            if (where != null) puddles.add(GlobalPos.of(ResourceKey.create(Registries.DIMENSION, where), BlockPos.of(at.getLong("at"))));
        }
        puddleAt = tag.getLong("puddleAt");
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        load(tag);
        NonNullList<ItemStack> items = hold.getItems();
        for (int i = 0; i < HOLD; i++) items.set(i, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag.getCompound("hold"), items, registries);
    }

    /** Solo las que siguen siendo de su raza. */
    private Iterable<Worn> read(CompoundTag tag, String key) {
        return tag.getList(key, Tag.TAG_COMPOUND).stream().map(t -> Worn.load((CompoundTag) t)).filter(w -> w != null && w.piece().race == race).toList();
    }

    public void copyFrom(RaceState other) {
        load(other.own());
        for (int i = 0; i < HOLD; i++) hold.getItems().set(i, other.hold.getItem(i).copy());
    }
}
