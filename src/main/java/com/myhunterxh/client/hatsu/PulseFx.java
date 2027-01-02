package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Pulso perfecto. Un tambor bajo le rodea los pies, con la piel de luz, y dos mazas que nadie lleva. Suben despacio y caen cada dos segundos, con el reloj del mundo, a la vez que el aro de la mira. Si un Hatsu sale en el
 * latido, el tambor salta, las mazas se cruzan en el aire y un anillo sale hasta muy lejos.
 */
public final class PulseFx extends HatsuFx {

    static final String MODEL = "perfect_pulse";
    static final int PARTS = 12;
    /** Cada cuánto late: lo mismo que {@code Pulse.distance}. Lo que tarda en montarse y en irse, y lo que se ve un acierto. */
    static final double EVERY = 2, BUILD = 0.55, GONE = 0.9, HIT = 1.1;
    /** El radio del aro y lo alta que está la piel, en bloques. */
    private static final double R = 1.18, SKIN = 0.33;

    @Override public double ends(Cast c) { return c.lasts + GONE; }
    @Override public boolean follows() { return true; }
    @Override public boolean bites() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double shock(Cast c) { return c.again < 0 ? 0 : 0.40 * Math.max(0, 1 - c.again / 0.3); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.02, "block.wood.place", 1.0F, 0.6F), new Cue(When.LOOSE, 0.25, "block.wood.place", 1.0F, 0.7F), new Cue(When.LOOSE, 0.5, "entity.warden.heartbeat", 1.5F, 1.4F),
            new Cue(When.AGAIN, 0, "block.bell.use", 1.0F, 1.5F), new Cue(When.AGAIN, 0, "entity.warden.heartbeat", 1.6F, 0.9F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
        double phase = ((c.clock % EVERY) + EVERY) % EVERY, end = c.t - c.lasts, hit = c.again < 0 || c.again > HIT ? -1 : c.again;
        double beat = c.t < BUILD || end > 0 ? 9 : phase, ring = Math.exp(-beat * 5), jump = hit < 0 ? 0 : Math.max(0, 3.1 * hit - 9.5 * hit * hit), flat = hit >= 0 && hit > 0.32 ? 0.25 * Math.exp(-(hit - 0.32) * 12) : 0.14 * Math.exp(-beat * 14);
        double left = end < 0 ? 1 : 1 - smooth(end / GONE);
        drum(s, c, foot, ring, jump, flat, hit, end, left);
        skin(s, c, add(foot, new double[] {0, SKIN * (1 - flat) + jump, 0}, 1), beat, hit, smooth(span(c.t, BUILD - 0.1, BUILD + 0.1)) * left);
        mallets(s, c, foot, phase, hit, smooth(span(c.t, 0.35, 0.65)) * left);
        if (beat < 0.5) { // cada latido: una onda corta y un aro
            wave(s, c, foot, 2.5, beat);
            if (beat < 0.34) hoop(s, c, add(foot, new double[] {0, 0.20, 0}, 1), R + 1.15 * smooth(beat / 0.34), 0.035, 0.8 * (1 - beat / 0.34));
        }
        if (hit >= 0) far(s, c, foot, hit);
    }

    /** El aro: doce gajos que salen del suelo uno detrás de otro. Con un acierto se abren y se vuelven a juntar. */
    private static void drum(Stage s, Cast c, double[] foot, double ring, double jump, double flat, double hit, double end, double left) {
        int tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.55F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.25 + 0.6 * Math.max(ring, hit < 0 ? 0 : Math.exp(-hit * 3))));
        double apart = hit < 0 ? 0 : 0.34 * Math.sin(Math.PI * clamp(hit / 0.34));
        for (int k = 0; k < PARTS; k++) {
            double come = span(c.t, 0.032 * k, 0.032 * k + 0.18), a = k * 6.2832 / PARTS, away = end < 0 ? 0 : span(end, 0.03 * k, 0.03 * k + 0.35);
            if (come <= 0 || away >= 1) continue;
            double r = R + 0.05 * ring + apart + 0.3 * (1 - snap(come)), y = foot[1] + jump - 0.40 * (1 - snap(come)) - 0.42 * away * away;
            double[] m = mul(move(foot[0] + Math.sin(a) * r, y, foot[2] + Math.cos(a) * r), mul(turn(0, a + Math.PI, 0), scale(PX * 0.96 * (1 + 0.10 * flat), PX * (1 - flat), PX)));
            double lit = 0.35 + 0.65 * Math.max(ring, hit < 0 ? 0 : Math.exp(-hit * 2));
            s.bone(MODEL, "gajo", m, AuraPainter.mix(0x8E3A22, c.vivid(), 0.10F), shine, lit);
            s.bone(MODEL, "cerco", m, tint, shine, lit);
            if (come < 1 && k % 2 == 0) puff(s, new double[] {foot[0] + Math.sin(a) * (r + 0.1), foot[1] + 0.15, foot[2] + Math.cos(a) * (r + 0.1)}, 0.2, 0xC9B48A, k, (int) (come * FxPainter.PUFF_LIFE));
            if (away > 0.1) flecks(s, c, new double[] {foot[0] + Math.sin(a) * r, foot[1] + 0.25, foot[2] + Math.cos(a) * r}, 2, 40 + k, (float) (1 - away), 1);
        }
    }

    /** La piel: luz lisa, que al latir se llena de anillos del centro al borde. */
    private static void skin(Stage s, Cast c, double[] mid, double beat, double hit, double on) {
        if (on <= 0) return;
        double strong = Math.max(Math.exp(-beat * 3), hit < 0 ? 0 : Math.exp(-hit * 2));
        int n = 24, rings = 5;
        for (int j = 0; j < rings; j++) {
            double r0 = R * 0.95 * j / rings, r1 = R * 0.95 * (j + 1) / rings, run = beat < 1 ? Math.exp(-Math.pow((beat * 5.0 - j - 0.5) / 0.8, 2)) : 0, dip = -0.07 * strong * Math.cos((j + 0.5) / rings * 1.57) * Math.cos(beat * 22);
            double alpha = (0.50 + 0.10 * (j % 2) + 0.25 * strong + 0.5 * run) * on;
            for (int k = 0; k < n; k++) {
                double a = k * 6.2832 / n, b = (k + 1) * 6.2832 / n, y = mid[1] + dip;
                s.glow(new double[][] {{mid[0] + Math.sin(a) * r1, y, mid[2] + Math.cos(a) * r1}, {mid[0] + Math.sin(b) * r1, y, mid[2] + Math.cos(b) * r1}, {mid[0] + Math.sin(b) * r0, y, mid[2] + Math.cos(b) * r0}, {mid[0] + Math.sin(a) * r0, y, mid[2] + Math.cos(a) * r0}}, plain(run > 0.4 ? 0xFFFFFF : j % 2 == 0 ? c.vivid() : c.pale()), 0xFFFFFF, notch(Math.min(0.95, alpha), 20));
            }
        }
    }

    /** Las dos mazas: suben despacio, se quedan un momento arriba y caen justo en el latido. Con un acierto se cruzan en lo alto. */
    private static void mallets(Stage s, Cast c, double[] foot, double phase, double hit, double on) {
        if (on <= 0.02) return;
        double up = phase < 0.10 ? 0 : phase > EVERY - 0.13 ? 1 - Math.pow((phase - EVERY + 0.13) / 0.13, 2) : smooth(span(phase, 0.10, 1.35)), bounce = phase < 0.30 ? 0.12 * Math.sin(Math.PI * phase / 0.30) : 0;
        int tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.12F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F);
        double cross = hit < 0 ? 0 : smooth(hit / 0.16) * (1 - smooth(span(hit, 0.65, HIT)));
        for (int e = -1; e <= 1; e += 2) {
            double a = -0.12 + 1.15 * up + bounce; // lo que mira hacia arriba
            double[] in = {-e, 0, 0.25}, ahead = norm(new double[] {in[0] * Math.cos(a), Math.sin(a), in[2] * Math.cos(a)});
            double[] hand = add(foot, new double[] {e * 1.62, 0.58 + 0.20 * up + 0.03 * Math.sin(c.t * 3 + e), -0.10}, 1);
            if (cross > 0) {
                hand = lerp(hand, add(foot, new double[] {e * 0.62, 2.15, 0.12 * e}, 1), cross);
                ahead = norm(lerp(ahead, norm(new double[] {-e * 0.85, 0.75, 0}), cross));
            }
            if (c.mine && cross > 0.2) continue;
            s.bone(MODEL, "maza", mul(facing(hand, ahead, 0), scale(PX * 1.05 * on)), tint, shine, 0.6 + 0.4 * Math.max(cross, Math.exp(-phase * 6)));
            if (phase > EVERY - 0.13 && cross <= 0) { double[] head = add(hand, ahead, 12.6 * PX); streak(s, head, add(head, new double[] {0, 0.7, 0}, 1), 0.10, c.vivid(), 0.5); }
        }
        if (cross > 0.9 && !c.mine) flash(s, c, add(foot, new double[] {0, 2.62, 0}, 1), 0.9, 0.3, 5, hit - 0.16);
    }

    /** Un acierto: el anillo que se ve desde lejos. */
    private static void far(Stage s, Cast c, double[] foot, double t) {
        wave(s, c, foot, 4.5, t);
        wave(s, c, foot, 2.6, t - 0.08);
        for (int k = 0; k < 2; k++) {
            double go = (t - 0.10 * k) / 0.75;
            if (go <= 0 || go >= 1) continue;
            double r = 1.1 + (8.2 - 2.6 * k) * (1 - Math.pow(1 - go, 2.2));
            hoop(s, c, add(foot, new double[] {0, 0.30 + 0.25 * k, 0}, 1), r, (0.16 - 0.05 * k) * (1 - 0.5 * go), 1 - go);
        }
        ring(s, foot, 14, 1.2, 1.9, 0.24, 0xC9B48A, 9, t / 0.6);
        if (!c.mine) pillar(s, c, add(foot, new double[] {0, 0.3, 0}, 1), 0.55, 4.2, 15, (float) (1 - span(t, 0.05, 0.45)));
        for (int k = 0; k < 10; k++) { // lucecitas que saltan de la piel
            double a = k * 0.628 + 0.2, up = 2.9 * t - 4.6 * t * t;
            if (up > 0) bulb(s, add(foot, new double[] {Math.sin(a) * (0.9 + 1.1 * t), SKIN + up, Math.cos(a) * (0.9 + 1.1 * t)}, 1), 0.07 * (1 - t / 0.65), c.vivid(), 1);
        }
    }
}
