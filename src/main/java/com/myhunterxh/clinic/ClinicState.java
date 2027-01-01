package com.myhunterxh.clinic;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/** La consulta que lleva entre manos un Médico, sea la de hoy o la de un capítulo de su trama, y a cuántos ha curado. Al renacer se queda. */
public final class ClinicState {

    private final List<Patient> patients = new ArrayList<>();
    private int hours;
    private BlockPos spot = BlockPos.ZERO;
    /** Es la de un capítulo: la lleva su escena. */
    private boolean plot;
    /** Las de hoy y qué día es hoy. */
    private int today;
    private long day;
    /** A cuántos ha curado, y en cuántas consultas salieron todos bien a la primera. */
    private int healed, perfect;

    public List<Patient> patients() { return List.copyOf(patients); }
    public Patient patient(int i) { return patients.get(i); }
    public int size() { return patients.size(); }
    public int hours() { return hours; }
    public BlockPos spot() { return spot; }
    /** ¿Tiene una de las de cada día? */
    public boolean isOpen() { return !patients.isEmpty() && !plot; }
    public boolean isPlot() { return plot; }
    /** ¿No queda nadie por ver? */
    public boolean isDone() { return patients.stream().allMatch(Patient::isDone); }
    public int today(long day) { return this.day == day ? today : 0; }
    public int healed() { return healed; }
    public int perfect() { return perfect; }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    /** Esos pacientes y esas horas. */
    public void admit(List<Patient> who, int hours, boolean plot) {
        patients.clear();
        patients.addAll(who);
        this.hours = hours;
        this.plot = plot;
    }

    void moveTo(BlockPos at) { spot = at.immutable(); }
    void spend() { hours = Math.max(0, hours - 1); }
    /** Alguien ha pagado unas horas más. */
    public void more(int hours) { this.hours += hours; }

    void count(long day) {
        today = today(day) + 1;
        this.day = day;
    }

    void heal(int many, boolean all) {
        healed += many;
        if (all) perfect++;
    }

    public void close() {
        patients.clear();
        hours = 0;
        plot = false;
    }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    public CompoundTag save() { return save(true); }

    /** Lo que le hace falta a la pantalla: de cada paciente, solo lo que ya se ha mirado. */
    public CompoundTag view() { return save(false); }

    private CompoundTag save(boolean all) {
        CompoundTag tag = new CompoundTag();
        ListTag beds = new ListTag();
        patients.forEach(p -> beds.add(p.save(all)));
        tag.put("patients", beds);
        tag.putInt("hours", hours);
        tag.putLong("spot", spot.asLong());
        tag.putBoolean("plot", plot);
        tag.putInt("today", today);
        tag.putLong("day", day);
        tag.putInt("healed", healed);
        tag.putInt("perfect", perfect);
        return tag;
    }

    public void load(CompoundTag tag) {
        patients.clear();
        ListTag beds = tag.getList("patients", Tag.TAG_COMPOUND);
        for (int i = 0; i < beds.size() && i < Tent.BEDS; i++) patients.add(Patient.load(beds.getCompound(i)));
        hours = Math.max(0, tag.getInt("hours"));
        spot = BlockPos.of(tag.getLong("spot"));
        plot = tag.getBoolean("plot");
        today = Math.max(0, tag.getInt("today"));
        day = tag.getLong("day");
        healed = Math.max(0, tag.getInt("healed"));
        perfect = Math.max(0, tag.getInt("perfect"));
    }
}
