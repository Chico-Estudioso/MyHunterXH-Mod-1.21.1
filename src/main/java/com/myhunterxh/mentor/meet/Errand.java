package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Lo que pide un instructor antes de enseñar. Uno nuevo hereda de aquí, se apunta en {@link Meetings} y lleva sus textos en {@code meet.myhunterxh.<quién>.*}
 * ({@code docs/AMPLIAR-EL-MOD.md}). Salir mal no cuesta nada: se repite cuantas veces haga falta, y cada vez es un poco más fácil.
 */
public abstract class Errand extends Meeting {

    protected Errand(ServerPlayer p, ServerLevel level, BlockPos at, Teacher teacher) { super(p, level, at, teacher); }

    // ── Lo que cambia de uno a otro ───────────────────────────────────────────

    /** Lo pide. Tiene que decir lo que toca con {@link #aim}. */
    protected abstract void ask(ServerPlayer p, MeetState s);

    /** Un tick con el encargo en marcha y nadie hablando. */
    protected abstract void work(ServerPlayer p, MeetState s);

    /** Le habla a mitad. */
    protected void again(ServerPlayer p, MeetState s) { say(p, "again"); }

    /** Un tick antes de que se lo pida. */
    protected void waiting(ServerPlayer p, MeetState s) {}

    // ── Lo que es de todos ────────────────────────────────────────────────────

    @Override
    protected final boolean asked(ServerPlayer p) {
        MeetState s = state(p);
        if (s.at(MeetState.Step.DONE)) return true; // ya le va a enseñar
        if (s.isAsked()) again(p, s);
        else return begin(p);
        return true;
    }

    /** Empieza. False si aún no le enseñaría: le dice por qué, como siempre, y no le pide nada. */
    protected final boolean begin(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (Bonds.refusal(p, cap, teacher) != null) return false;
        cap.meet().step(MeetState.Step.ASKED);
        ask(p, cap.meet());
        Meetings.arrived(p, teacher);
        return true;
    }

    @Override
    protected final void tick(ServerPlayer p) {
        MeetState s = state(p);
        if (s.at(MeetState.Step.GO)) waiting(p, s);
        else if (StoryDialogue.isPlaying(p)) return;
        else if (s.isAsked()) work(p, s);
        else teach(p);
    }

    /** Lo que toca ahora, para la misión: su texto es {@code meet.myhunterxh.<quién>.goal.<cuál>}. */
    protected final void aim(ServerPlayer p, String goal, int need) {
        state(p).aim(goal, need);
        NenCapabilityProvider.sync(p);
    }

    /** Lo que lleva hecho. */
    protected final void progress(ServerPlayer p, int have) {
        MeetState s = state(p);
        if (s.have() == Math.max(0, Math.min(s.need(), have))) return;
        s.setHave(have);
        NenCapabilityProvider.sync(p);
    }

    /** Ha salido mal. Se empieza de nuevo, sin más. */
    protected final void fail(ServerPlayer p) {
        state(p).fail();
        NenCapabilityProvider.sync(p);
    }

    /** Ha salido mal, pero lo que llevaba hecho vale. */
    protected final void slip(ServerPlayer p) {
        int have = state(p).have();
        state(p).fail();
        state(p).setHave(have);
        NenCapabilityProvider.sync(p);
    }

    /** Hecho: se apunta antes de que diga nada. */
    protected final void done(ServerPlayer p, String... keys) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.meet().step(MeetState.Step.DONE);
        say(p, keys);
        Bonds.pass(p, cap, teacher);
        NenCapabilityProvider.sync(p);
    }

    /** Le enseña lo suyo, y se acabó. A quien es de su tipo opuesto, más adelante: se queda con el número. */
    private void teach(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (Learning.isTooFar(cap, teacher)) Bonds.say(p, teacher, "too_far");
        Learning.open(p, cap, teacher);
        cap.meet().clear();
        release();
        NenCapabilityProvider.sync(p);
    }
}
