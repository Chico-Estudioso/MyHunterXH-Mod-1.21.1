package com.myhunterxh.hatsu.trick;

import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Un Hatsu que sigue en marcha después de lanzarlo y al que se le van dando órdenes con la misma tecla. Mientras dura, pulsarla no cuesta aura, y la
 * recarga empieza cuando se acaba. Se acaba solo al morir, al salir de la partida, al cambiar de mundo o si se cierra el servidor: {@link TrickEvents}.
 */
public abstract class Ongoing {

    protected final ServerPlayer p;
    protected final String id;
    protected int left;
    private boolean ended;

    protected Ongoing(ServerPlayer p, String id, int ticks) {
        this.p = p;
        this.id = id;
        this.left = ticks;
    }

    /** Cada tick. False: hasta aquí. */
    protected abstract boolean tick();

    /** Recoge lo que haya puesto y devuelve lo que no era suyo. Se llama una sola vez. */
    protected abstract void close();

    @Nullable
    public static Ongoing of(ServerPlayer p, String id) { return NenCapabilityProvider.get(p).tricks().out(id); }

    /** Empieza. Si ya había uno igual, se acaba antes. */
    protected final void begin() {
        if (of(p, id) instanceof Ongoing old) old.end();
        NenCapabilityProvider.get(p).tricks().setOut(id, this);
    }

    public final void end() {
        if (ended) return;
        ended = true;
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.tricks().setOut(id, null);
        close();
        HatsuTechnique tech = HatsuRegistry.get(id);
        if (tech != null) HatsuTechnique.applyCooldown(cap, tech);
        NenCapabilityProvider.sync(p);
    }

    public static void endAll(ServerPlayer p) { List.copyOf(NenCapabilityProvider.get(p).tricks().outs()).forEach(Ongoing::end); }

    static void tickAll(ServerPlayer p) {
        for (Ongoing o : List.copyOf(NenCapabilityProvider.get(p).tricks().outs())) if (!o.ended && (--o.left < 0 || !p.isAlive() || !o.tick())) o.end();
    }
}
