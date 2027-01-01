package com.myhunterxh.plot;

import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.plot.fase.LaFaseQueQuitaron;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.plot.voz.LaVoz;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Locale;

/** Las tramas de las profesiones, en {@code docs/PROPUESTA-TRAMAS.md}. Cada una tiene cinco capítulos, uno por grado. */
public enum Plot {
    CARTEL(HunterRole.BOUNTY, new CartelEnBlanco()),
    FASE(HunterRole.HUNTER, new LaFaseQueQuitaron()),
    VOZ(HunterRole.SEEKER, new LaVoz()),
    NOMBRE(HunterRole.OUTLAW, new ElNombre()),
    CAJA(HunterRole.TREASURE, new SiempreLlegaAntes()),
    CUENTA(HunterRole.MEDIC, new LaMismaCuenta());

    public static final int CHAPTERS = 5;

    public final HunterRole role;
    public final Script script;

    Plot(HunterRole role, Script script) {
        this.role = role;
        this.script = script;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String key(String part) { return "plot.myhunterxh." + id() + "." + part; }
    public Component tr(String part, Object... args) { return Component.translatable(key(part), args); }
    public Component title() { return tr("title"); }

    public static @Nullable Plot of(HunterRole role) { return Arrays.stream(values()).filter(p -> p.role == role).findFirst().orElse(null); }

    /** La de su profesión de ahora, o null. */
    public static @Nullable Plot of(INenCapability cap) { return of(cap.getHunterRole()); }

    public PlotState state(INenCapability cap) { return cap.profession().plot(this); }
}
