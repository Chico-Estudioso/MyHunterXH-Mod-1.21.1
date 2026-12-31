package com.myhunterxh.profession;

import com.myhunterxh.bounty.BountyState;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Lo que alguien lleva a medias en su profesión. Los puntos de cada una van aparte, y qué da cada cosa lo dice solo {@link Professions}. Al renacer se queda. */
public final class ProfessionState {

    /** En qué vida la eligió: en cada una se puede elegir otra. */
    private int life;
    /** Del Forajido: a cuántos con Nen ha vencido desde su último punto. */
    private int beaten;
    /** Del Médico: la vida que ha devuelto a los suyos desde su último punto. */
    private double healed;
    /** Del Buscador: los sitios a los que ya ha llegado. */
    private final LongSet found = new LongOpenHashSet();
    /** El cartel de «Se busca» que lleva entre manos, sea de la profesión que sea. */
    private final BountyState bounty = new BountyState();

    public int life() { return life; }
    public void setLife(int life) { this.life = Math.max(0, life); }

    public BountyState bounty() { return bounty; }

    /** Suma uno, y dice si con ese se completa la cuenta. */
    boolean beat(int each) {
        if (++beaten < each) return false;
        beaten = 0;
        return true;
    }

    /** Suma lo curado, y dice cuántas cuentas completa. */
    int heal(double amount, double each) {
        healed += amount;
        int full = (int) (healed / each);
        healed -= full * each;
        return full;
    }

    /** True la primera vez que se llega ahí. */
    boolean find(BlockPos place) { return found.add(place.asLong()); }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("life", life);
        tag.putInt("beaten", beaten);
        tag.putDouble("healed", healed);
        tag.putLongArray("found", found.toLongArray());
        tag.put("bounty", bounty.save());
        return tag;
    }

    /** Lo que le hace falta a la pantalla. */
    public CompoundTag view() {
        CompoundTag tag = save();
        tag.remove("found");
        return tag;
    }

    public void load(CompoundTag tag) {
        life = Math.max(0, tag.getInt("life"));
        beaten = Math.max(0, tag.getInt("beaten"));
        healed = Math.max(0, tag.getDouble("healed"));
        found.clear();
        for (long at : tag.getLongArray("found")) found.add(at);
        bounty.load(tag.getCompound("bounty"));
    }

    public void copyFrom(ProfessionState other) { load(other.save()); }
}
