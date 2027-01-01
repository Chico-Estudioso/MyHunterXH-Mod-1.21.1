package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.CastAnim;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/** Los ojos de quien se fija: ve que alguien carga un Hatsu, tarda lo que una persona en darse cuenta y decide una sola vez si hace algo. */
public final class Watch {

    private int seen, rest;
    private boolean judged, keen;
    /** A quién miraba, y desde cuándo cargaba: otra carga, u otra persona, es volver a empezar. */
    private UUID whom;
    private long began = -1;

    /** Un tick mirando a {@code p}. True cuando acaba de decidir que contesta a lo que está cargando. */
    public boolean notices(LivingEntity who, ServerPlayer p, int level) {
        if (rest > 0) rest--;
        if (!p.getUUID().equals(whom) || began != CastAnim.begun(p)) {
            whom = p.getUUID();
            began = CastAnim.begun(p);
            seen = 0;
            judged = false;
        }
        if (!Minds.isCharging(p, who) || !who.hasLineOfSight(p)) {
            seen = 0;
            judged = false;
            return false;
        }
        if (judged || ++seen < delay(level)) return false;
        judged = true;
        return rest <= 0 && (keen || Minds.takeTurn(p, who));
    }

    /** Acaba de contestar: la siguiente vez, dentro de un rato. */
    public void rest() { rest = NenConfig.COMMON.mindRest.get(); }

    /** Para probar: contesta siempre, ya ha descansado y mira como si fuera la primera vez. */
    public void wake() {
        rest = seen = 0;
        judged = false;
        keen = true;
    }

    /** Ticks que tarda en darse cuenta. Cuanto más nivel, menos, pero nunca menos que una persona. */
    static int delay(int level) {
        NenConfig c = NenConfig.COMMON;
        return Math.round(Mth.lerp(Math.min(1, level / 60F), (float) c.mindSlow.get(), (float) c.mindFast.get()));
    }
}
