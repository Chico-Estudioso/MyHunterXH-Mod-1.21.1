package com.myhunterxh.plot;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Un sitio de una trama. Puede valer para varias partes seguidas. */
public abstract class Scene extends Stage {

    protected final Plot plot;
    private final List<String> beats;

    protected Scene(ServerPlayer p, Plot plot, ServerLevel level, String... beats) {
        super(p, level, firm(p, level, plot.state(NenCapabilityProvider.get(p)).spot()));
        this.plot = plot;
        this.beats = List.of(beats);
        state(p).moveTo(at);
    }

    /** Cada tick, con quien juega cerca. */
    protected void tick(ServerPlayer p, PlotState s) {}

    /** Ha tocado un bloque de los suyos. */
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {}

    /** ¿Se quedan al margen los monstruos mientras dura? */
    protected boolean isQuiet() { return false; }

    protected abstract void talk(ServerPlayer p, PlotState s, CastEntity who);

    @Override
    protected final void spoken(ServerPlayer p, CastEntity who) { talk(p, state(p), who); }

    public boolean covers(String beat) { return beats.contains(beat); }

    protected PlotState state(ServerPlayer p) { return plot.state(NenCapabilityProvider.get(p)); }
}
