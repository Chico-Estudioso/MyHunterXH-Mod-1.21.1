package com.myhunterxh.profession;

import java.util.EnumMap;
import java.util.Map;
import com.myhunterxh.bounty.BountyState;
import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.dossier.DossierState;
import com.myhunterxh.heist.HeistState;
import com.myhunterxh.lost.LostState;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.tomb.TombState;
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

    /** El expediente que lleva entre manos, si es de Cazador, y a quién ha cazado. */
    private final DossierState dossier = new DossierState();
    /** A quién está buscando, si es de Buscador, y a quién ha encontrado. */
    private final LostState lost = new LostState();
    /** El golpe que lleva entre manos, si es de Forajido, y los que ha dado. */
    private final HeistState heist = new HeistState();
    /** El mapa que lleva entre manos, si es de Tesoros, y las tumbas que ha abierto. */
    private final TombState tomb = new TombState();
    /** La consulta que lleva entre manos, si es de Médico, y a cuántos ha curado. */
    private final ClinicState clinic = new ClinicState();
    /** Por dónde va en la trama de cada una. */
    private final Map<Plot, PlotState> plots = new EnumMap<>(Plot.class);

    public int life() { return life; }
    public void setLife(int life) { this.life = Math.max(0, life); }

    public BountyState bounty() { return bounty; }
    public DossierState dossier() { return dossier; }
    public LostState lost() { return lost; }
    public HeistState heist() { return heist; }
    public TombState tomb() { return tomb; }
    public ClinicState clinic() { return clinic; }
    public PlotState plot(Plot which) { return plots.computeIfAbsent(which, w -> new PlotState()); }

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
        tag.put("dossier", dossier.save());
        tag.put("lost", lost.save());
        tag.put("heist", heist.save());
        tag.put("tomb", tomb.save());
        tag.put("clinic", clinic.save());
        CompoundTag told = new CompoundTag();
        plots.forEach((plot, s) -> told.put(plot.id(), s.save()));
        tag.put("plots", told);
        return tag;
    }

    /** Lo que le hace falta a la pantalla. */
    public CompoundTag view() {
        CompoundTag tag = save();
        tag.remove("found");
        tag.put("lost", lost.view());
        tag.put("tomb", tomb.view());
        tag.put("clinic", clinic.view());
        return tag;
    }

    public void load(CompoundTag tag) {
        life = Math.max(0, tag.getInt("life"));
        beaten = Math.max(0, tag.getInt("beaten"));
        healed = Math.max(0, tag.getDouble("healed"));
        found.clear();
        for (long at : tag.getLongArray("found")) found.add(at);
        bounty.load(tag.getCompound("bounty"));
        dossier.load(tag.getCompound("dossier"));
        lost.load(tag.getCompound("lost"));
        heist.load(tag.getCompound("heist"));
        tomb.load(tag.getCompound("tomb"));
        clinic.load(tag.getCompound("clinic"));
        plots.clear();
        CompoundTag told = tag.getCompound("plots");
        for (Plot plot : Plot.values()) if (told.contains(plot.id())) plot(plot).load(told.getCompound(plot.id()));
    }

    public void copyFrom(ProfessionState other) { load(other.save()); }
}
