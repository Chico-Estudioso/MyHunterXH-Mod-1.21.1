package com.myhunterxh.race.form.kit;

import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.Shift;
import net.minecraft.nbt.CompoundTag;

/** Nada y salta ({@link com.myhunterxh.race.form.FormMotion}), y quien va encima respira. Fuera del agua aguanta unos segundos. */
public final class Orca extends Carrier {

    private int dry;

    public Orca(Shift s) { super(s); }

    private static int most() { return 20 * cfg().formDry.get(); }

    @Override
    protected void tick() {
        super.tick();
        p.setAirSupply(p.getMaxAirSupply());
        int was = dry;
        dry = p.isInWater() ? 0 : dry + 1;
        if (dry == 0 != (was == 0)) s.refresh();
        if (dry >= most()) Forms.leave(p, "dry");
    }

    /** Lo que le queda fuera del agua, si lo está. */
    @Override
    protected void write(CompoundTag tag) { if (dry > 0) tag.putInt("dry", most() - dry); }
}
