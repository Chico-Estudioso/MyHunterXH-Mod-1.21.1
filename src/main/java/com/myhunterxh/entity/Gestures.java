package com.myhunterxh.entity;

import com.myhunterxh.entity.CalamityForm.Gesture;
import com.myhunterxh.entity.CalamityForm.Move;
import org.jetbrains.annotations.Nullable;

import java.util.StringJoiner;

/**
 * Qué gesto le toca a una Calamidad en cada tick. El combate manda avisos que a veces se pisan, y ella solo tiene un cuerpo: aquí se decide cuál corta a cuál, cuál espera su turno y
 * cuál ya no cabe. Lo que no cambia nunca es el golpe: si un gesto empieza tarde, coge impulso más deprisa y pega en su tick ({@link #at}).
 */
public final class Gestures {

    /** Tics que tarda en pasar de un gesto a otro. */
    public static final int BLEND = 3;
    /** Lo que se espera a que acabe un golpe que ya está cayendo, aunque lo que venga importe más. */
    private static final int WAIT = 8;
    /** Lo más deprisa que coge impulso. Con menos tiempo, mejor que no lo haga. */
    private static final double HASTE = 2.6;

    private final CalamityForm form;
    @Nullable private Move now, next;
    private int since, lead, last, nextHit;
    private boolean roar;
    /** Los que ha hecho y los que no le han cabido, por gesto. */
    private final int[] done = new int[Move.values().length], missed = new int[done.length];

    public Gestures(CalamityForm form) { this.form = form; }

    /** Tiene que haber pegado dentro de {@code lead} ticks. */
    public void act(Move move, int lead, int t) {
        Gesture g = form.gesture(move);
        if (g == null) return;
        if (!isBusy(t) || last - t > WAIT && g.rank() > rank(now)) start(move, t + lead, t);
        else if (next == null || g.rank() >= rank(next)) {
            if (next != null) missed[next.ordinal()]++;
            next = move;
            nextHit = t + lead;
        } else missed[move.ordinal()]++;
    }

    /** En cuanto tenga un hueco. */
    public void roar() { roar = true; }

    /** Deja lo que estuviera haciendo. */
    public void rest() {
        now = next = null;
        last = 0;
    }

    public void tick(int t) {
        if (isBusy(t)) return;
        if (next != null) {
            Move m = next;
            next = null;
            start(m, nextHit, t);
        } else if (roar && form.gesture(Move.ROAR) != null) {
            roar = false;
            start(Move.ROAR, t + BLEND + form.gesture(Move.ROAR).first(), t);
        }
    }

    private void start(Move move, int hit, int t) {
        Gesture g = form.gesture(move);
        if (!g.isLoop() && hit - t < BLEND + g.first() / HASTE) {
            missed[move.ordinal()]++;
            return;
        }
        now = move;
        since = t;
        lead = hit - t;
        last = hit + g.last() - g.first();
        done[move.ordinal()]++;
    }

    private int rank(Move move) { return form.gesture(move).rank(); }

    private boolean isBusy(int t) { return now != null && t < last; }

    /** Lo último que ha empezado, cuándo y con cuánto tiempo hasta el golpe. */
    @Nullable public Move now() { return now; }
    public int since() { return since; }
    public int lead() { return lead; }

    public int done(Move move) { return done[move.ordinal()]; }
    public int missed(Move move) { return missed[move.ordinal()]; }
    /** Lo que ha pedido, con el gesto que sea, y lo que ha pedido sin que se le viera. */
    public int asked() { return asks(done); }
    public int unasked() { return asks(missed); }

    private static int asks(int[] all) {
        int n = 0;
        for (Move m : Move.values()) if (m.isAsk()) n += all[m.ordinal()];
        return n;
    }

    /** «BLOW 12 de 14, ASK 3 de 3». */
    @Override
    public String toString() {
        StringJoiner all = new StringJoiner(", ");
        for (Move m : Move.values()) if (done(m) + missed(m) > 0) all.add(m + " " + done(m) + " de " + (done(m) + missed(m)));
        return all.toString();
    }

    /** Por qué tick de su animación va un gesto {@code elapsed} ticks después de empezar: el impulso, estirado o encogido para que el golpe caiga a los {@code lead}; el resto, a su paso. */
    public static double at(Gesture g, int lead, double elapsed) { return at(g.first(), 0, lead, elapsed); }

    /** Lo mismo, con los últimos {@code own} ticks antes del golpe a su paso, sin estirar: los que ya va por el aire o corriendo. Si no caben, se estira entero. */
    public static double at(int first, int own, int lead, double elapsed) {
        double t = Math.max(0, elapsed - BLEND);
        int room = lead - BLEND;
        if (first <= 0 || room <= 0) return t;
        if (t >= room || own > 0 && own < first && own < room && t >= room - own) return first + t - room;
        return own > 0 && own < first && own < room ? t * (first - own) / (room - own) : t * first / room;
    }
}
