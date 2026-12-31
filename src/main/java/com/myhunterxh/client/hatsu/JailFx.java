package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Cárcel de Humo. Lanzar: la mano al suelo y un río de humo que corre hasta el otro. Golpear: a su alrededor revienta una columna, y del humo salen barrotes que suben, se doblan y se cierran por
 * arriba. Dura: un carcelero encapuchado se asoma por encima, agarrado a los barrotes; cada segundo aprieta, y es cuando ahoga. Desaparecer: los barrotes vuelven a ser humo, de arriba abajo.
 */
public final class JailFx extends HatsuFx {

    static final String MODEL = "smoky_jail";
    static final int BARS = 10;
    /** Cuándo llega el humo, cuándo se cierran los barrotes y cuándo se ha asomado el carcelero. */
    static final double RUN = 0.24, SHUT = 0.72, LOOM = 1.05, FADE = 0.9, WIDE = 1.75, TALL = 3.5;

    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.fire.extinguish", 0.7F, 0.5F), new Cue(When.HIT, RUN, "entity.breeze.shoot", 1.2F, 0.5F), new Cue(When.HIT, 0.42, "block.chain.place", 1.0F, 0.5F), new Cue(When.HIT, SHUT, "block.iron_door.close", 1.2F, 0.5F),
            new Cue(When.HIT, SHUT + 0.02, "block.anvil.land", 0.5F, 0.6F), new Cue(When.HIT, LOOM - 0.1, "entity.warden.sniff", 1.0F, 0.6F), new Cue(When.HIT, 2, "entity.warden.heartbeat", 1.4F, 0.6F), new Cue(When.HIT, 3, "entity.warden.heartbeat", 1.4F, 0.6F),
            new Cue(When.HIT, 4, "entity.warden.heartbeat", 1.4F, 0.6F), new Cue(When.HIT, 5, "entity.warden.heartbeat", 1.4F, 0.6F));

    @Override public double shock(Cast c) { return c.t < RUN ? 0 : 0.35 * Math.max(0, 1 - Math.abs(c.t - RUN - 0.1) / 0.3) + 0.45 * (c.t < SHUT ? 0 : Math.max(0, 1 - (c.t - SHUT) / 0.3)); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.6 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0, c.focus(1, 0.40 * (1 - c.t / 0.6) + 0.05)); }

    /** Lo que aprieta ahora: una vez por segundo, que es cuando ahoga. */
    static double squeeze(Cast c) {
        if (c.t < SHUT + 0.2 || c.t > c.lasts) return 0;
        double u = c.t % 1;
        return Math.exp(-u * 5) * Math.min(1, u / 0.05);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.struck == null) return;
        double[] at = {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]}, hand = c.mine ? new double[] {-0.3 * c.side, c.feet[1], 0.9} : c.hand(s, 1);
        double gone = span(c.t, c.lasts, ends(c)), grip = squeeze(c), run = span(c.t, 0, RUN), thin = 1 - span(c.t, 0.5, 1.3);
        // El río, a ras de suelo, que culebrea.
        int many = (int) (length(sub(at, hand)) * 3.2) + 4;
        double[] side = norm(cross(sub(at, hand), new double[] {0, 1, 0}));
        for (int k = 0; k < many && thin > 0; k++) {
            double u = (k + 0.5) / many;
            if (u > run) break;
            double[] p = add(lerp(hand, at, u), side, 0.38 * Math.sin(u * 9 + c.t * 6) * Math.sin(Math.PI * u) + 0.5 * (AuraPainter.rnd(k, 3) - 0.5));
            p[1] = s.floor(p[0], p[2]) + 0.22 + 0.18 * AuraPainter.rnd(k, 4);
            smoke(s, c, p, (0.28 + 0.26 * u) * (0.5 + 0.5 * thin) * (0.6 + 0.4 * span(run - u, 0, 0.12)), k, thin * (0.6 + 0.4 * AuraPainter.rnd(k, 5)));
        }
        if (c.t < RUN) return;
        double age = c.t - RUN;
        // La columna.
        double burst = snap(span(age, 0, 0.24)), calm = span(age, 0.35, 1.0);
        for (int k = 0; k < 38 && calm < 1; k++) {
            float r = AuraPainter.rnd(c.seed + k, 7);
            double u = k / 37.0, a = k * 2.399 + age * 3, far = (0.5 + 1.35 * Math.sin(Math.PI * (0.25 + 0.6 * u))) * (0.6 + 0.4 * r);
            smoke(s, c, new double[] {at[0] + Math.sin(a) * far, at[1] + 0.2 + 4.9 * u * burst * (1 - 0.25 * calm), at[2] + Math.cos(a) * far}, (0.45 + 0.35 * r) * (1 - 0.25 * calm), 40 + k, (1 - calm) * (0.7 + 0.3 * r));
        }
        if (age < 0.4) pillar(s, c, at, 1.1, 7, 3, (float) (1 - age / 0.4));
        flash(s, c, add(at, new double[] {0, 1.4, 0}, 1), 2.2, 0.8, 2, age);
        if (age < 0.6) quake(s, c, at, 1.4, 3.4, age, 10, 4);
        cracks(s, c, at[0], at[2], 6, 6, (float) span(age, 0, 0.3), (float) (0.35 + 0.65 * grip), 1 - gone);
        zone(s, c, at[0], at[2], WIDE + 0.25, (float) ((0.55 + 0.45 * grip) * span(age, 0.1, 0.4) * (1 - gone)));
        // Los barrotes.
        int tint = AuraPainter.mix(0xB4ACC4, c.rgb, 0.40F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        double tight = 1 - 0.13 * grip;
        for (int i = 0; i < BARS; i++) {
            double a = i * 6.2832 / BARS + 0.31, up = span(c.t, 0.34 + 0.014 * i, SHUT);
            if (up <= 0) continue;
            double[] way = {Math.sin(a), 0, Math.cos(a)}, foot = add(at, way, WIDE);
            foot[1] = s.floor(foot[0], foot[2]);
            // Suben rectos, se pasan y se doblan hacia dentro.
            double in = smooth(span(up, 0.45, 1)), r = WIDE * tight;
            double[] b = add(at, new double[] {way[0] * (r + 0.55), 1.5, way[2] * (r + 0.55)}, 1), cc = add(at, new double[] {way[0] * (r + 0.75 - 0.75 * in), 2.6 + 0.9 * (1 - in) + 0.7 * in, way[2] * (r + 0.75 - 0.75 * in)}, 1), d = add(at, new double[] {way[0] * (r + 0.6 - (r + 0.45) * in), TALL + 0.9 * (1 - in), way[2] * (r + 0.6 - (r + 0.45) * in)}, 1);
            int parts = 11;
            double[] last = foot;
            for (int k = 0; k < parts; k++) {
                double u = (k + 1.0) / parts;
                if (u > up * 1.6) break;
                double[] p = bend(foot, b, cc, d, u);
                double melt = 1 - span(gone * 1.7 - (1 - u) * 0.8, 0, 0.35), l = length(sub(p, last));
                if (melt > 0) s.bone(MODEL, "bar", mul(facing(lerp(last, p, 0.5), sub(p, last), k * 1.1 + i), scale(PX * 0.86 * melt, PX * 0.86 * melt, l * 1.16 / 9)), tint, shine, Math.max(0, 1 - (c.t - SHUT) * 3) * 0.8 + 0.7 * grip);
                if (melt < 1 && melt > 0 || k % 4 == i % 4) smoke(s, c, add(p, new double[] {0, 0.25 * (1 - melt), 0}, 1), 0.24 + 0.2 * (1 - melt), i * 13 + k, melt < 1 ? melt : 0.45);
                last = p;
            }
            s.bone(MODEL, "foot", mul(mul(move(foot), turn(0, a, 0)), scale(PX * 0.95 * (1 - gone))), tint, shine, 0.4 * grip);
            if (up < 1) smoke(s, c, last, 0.40, i * 13, 1);
        }
        if (c.t > SHUT - 0.02) { // el golpe de cerrarse
            flash(s, c, add(at, new double[] {0, TALL, 0}, 1), 1.6, 0.5, 8, c.t - SHUT);
            ring(s, at, 14, WIDE, 1.6, 0.42, AuraPainter.mix(0x8F889C, c.rgb, 0.25F), 4, (c.t - SHUT) / 0.7);
        }
        // Dos aros de humo que los atan, y el que no le deja respirar.
        for (int k = 0; k < 26 && c.t > SHUT - 0.1; k++) {
            double a = k * 6.2832 / 13 + c.t * (k < 13 ? 1.1 : -0.9), r = WIDE * tight + 0.18, y = k < 13 ? 1.05 : 2.25;
            smoke(s, c, new double[] {at[0] + Math.sin(a) * r, at[1] + y + 0.08 * Math.sin(a * 3 + c.t * 4), at[2] + Math.cos(a) * r}, 0.24 + 0.08 * grip, 90 + k, 0.75 * (1 - gone) * span(c.t, SHUT - 0.1, SHUT + 0.1));
        }
        double[] his = c.target == null ? at : c.target;
        for (int k = 0; k < 9; k++) {
            double u = (c.t * 0.6 + k / 9.0) % 1, a = k * 2.399 + c.t * 1.4, r = 0.55 + 0.25 * Math.sin(k * 3);
            smoke(s, c, new double[] {his[0] + Math.sin(a) * r, his[1] + 0.15 + 1.9 * u, his[2] + Math.cos(a) * r}, 0.30 * (1 - 0.4 * u) + 0.12 * grip, 130 + k, (1 - u) * (1 - gone) * span(age, 0.2, 0.6) * 0.8);
        }
        jailer(s, c, at, grip, gone, tint, shine);
    }

    /** El carcelero: la capucha que se asoma por encima y las dos manos que agarran los barrotes. */
    private static void jailer(Stage s, Cast c, double[] at, double grip, double gone, int tint, int shine) {
        double come = smooth(span(c.t, SHUT - 0.18, LOOM)), left = 1 - span(gone, 0, 0.7);
        if (come <= 0 || left <= 0) return;
        double[] dir = {0, 0, -1}; // de cara a quien lo ha llamado
        double k = (0.55 + 0.45 * come) * (0.4 + 0.6 * left), look = 0.35 * Math.sin(c.t * 0.9), dip = 0.42 + 0.12 * grip, size = 1.75 * k;
        double[] head = add(at, new double[] {0.06 * Math.sin(c.t * 1.3), TALL + 0.55 + 0.9 * (1 - come) - 0.18 * grip + 0.05 * Math.sin(c.t * 2) + 0.7 * (1 - left), 0.25}, 1);
        s.bone(MODEL, "hood", mul(mul(facing(head, dir, 0), mul(turn(0, look, 0), turn(-dip, 0, 0))), scale(PX * size)), tint, AuraPainter.mix(shine, 0xFFFFFF, 0.3F), 0.65 + 0.35 * grip);
        for (int i = -1; i < 2; i += 2) {
            double a = Math.PI + 0.86 * i, r = WIDE * (1 - 0.13 * grip) + 0.30;
            double[] p = {at[0] + Math.sin(a) * r, at[1] + 2.55 - 0.15 * grip + 1.2 * (1 - come), at[2] + Math.cos(a) * r}, shoulder = add(head, new double[] {-0.95 * i, -0.15, 0.1}, 1);
            // El modelo de la mano tiene la palma hacia dentro: la derecha, en +x.
            s.bone(MODEL, i > 0 ? "hand_l" : "hand_r", mul(mul(facing(p, new double[] {-Math.sin(a), 0, -Math.cos(a)}, 0), turn(0.25, 0, 0)), scale(PX * 1.25 * k)), tint, shine, 0.4 * grip);
            double[] out = add(lerp(shoulder, p, 0.5), new double[] {-0.75 * i, 0.35, -0.2}, 1);
            for (int n = 0; n < 7; n++) { double u = n / 6.0; smoke(s, c, bend(shoulder, out, out, add(p, new double[] {0, 0.25, 0}, 1), u), 0.42 - 0.12 * u, 160 + n + 9 * i, come * left); }
        }
        for (int n = 0; n < 12; n++) { // el manto, que se pierde por detrás
            double u = n / 11.0, a = n * 2.399;
            smoke(s, c, add(head, new double[] {0.95 * Math.sin(a) * (0.6 + 0.5 * u), -0.35 - 0.25 * u + 0.10 * Math.sin(c.t * 3 + n), 0.55 + 0.75 * u + 0.4 * Math.cos(a)}, 1), 0.55 - 0.12 * u, 180 + n, come * left * (1 - 0.35 * u));
        }
    }
}
