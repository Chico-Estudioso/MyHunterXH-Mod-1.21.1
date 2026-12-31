package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Radiación de Aura. Cargar: sale un sol, por encima de la cabeza, que se hincha hasta tapar el cielo. Lanzar: se le cae encima. Golpear: un latido, una sola vez: el sol llena todo lo que alcanza, con rayos
 * cortos a ras de suelo, y se lleva la tierra de alrededor. Desaparecer: se pone, hundiéndose en el agujero, y lo que ha tocado se queda manchado mientras dura el veneno.
 */
public final class SunFx extends HatsuFx {

    /** Lo que tarda en caer, en llenarlo todo, y cuándo empieza a ponerse y acaba. */
    static final double DROP = 0.10, FULL = 0.20, SET = 0.55, DOWN = 1.45, GONE = 3.4;
    private static final int DARK = 0x3B1230, SICK = 0x7A2A52;

    @Override public double ends(Cast c) { return DROP + GONE; }
    @Override public boolean busy(Cast c) { return c.t < 0.8; }
    @Override public double hands() { return 0.8; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - DROP; return c.t < 0 ? 0.10 * c.charge * c.charge : t < 0 ? 0 : 1.1 * Math.pow(Math.max(0, 1 - t / 1.1), 1.4); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "block.beacon.ambient", 1.0F, 0.6F), new Cue(When.CHARGE, 0.35, "entity.blaze.burn", 1.0F, 0.6F), new Cue(When.CHARGE, 0.65, "entity.warden.sonic_charge", 0.7F, 1.3F),
            new Cue(When.CHARGE, 1, "block.beacon.power_select", 1.2F, 0.6F), new Cue(When.LOOSE, 0, "block.respawn_anchor.deplete", 1.4F, 1.5F), new Cue(When.LOOSE, DROP, "entity.generic.explode", 2.4F, 0.5F), new Cue(When.LOOSE, DROP + 0.03, "entity.dragon_fireball.explode", 1.8F, 0.6F),
            new Cue(When.LOOSE, DROP + 0.15, "entity.warden.sonic_boom", 0.7F, 0.6F), new Cue(When.LOOSE, DROP + 0.8, "block.fire.extinguish", 1.2F, 0.5F), new Cue(When.LOOSE, DROP + 1.2, "block.brewing_stand.brew", 1.2F, 0.6F));

    @Override public Look aura(Cast c) { return c.t > 0.8 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.t < 0 ? c.stance : AuraPainter.Shape.REN, c.t < 0 ? 0.6 * c.charge : 0.8); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] up = {0, 1, 0}, feet = c.spot != null ? new double[] {c.feet[0], c.spot[1], c.feet[2]} : new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]}, heart = add(feet, up, 1.1);
        if (c.t < DROP) {
            double fall = Math.max(0, c.t) / DROP, r = (0.22 + 0.95 * c.charge) * (1 - 0.55 * fall * fall);
            double[] sky = c.mine ? add(add(s.eye(), norm(new double[] {c.aim[0], 0, c.aim[2]}), 3.2), up, 1.55 + 0.7 * c.charge) : add(feet, up, 2.55 + 1.15 * c.charge), at = lerp(sky, heart, fall * fall);
            sun(s, c, at, r, 1, c.since);
            gather(s, c, at, (float) r, c.mine ? 0.5 : 2.2);
            if (c.t < 0) {
                stones(s, c);
                cracks(s, c, feet[0], feet[2], 5, 3, (float) (0.8 * c.charge), (float) (0.4 + 0.4 * c.charge), 1);
                if (c.charge > 0.5) { double u = (c.since * 1.3) % 1; wave(s, c, feet, 1.4 + 1.8 * c.charge, u * 0.45); }
                for (int k = 0; k < 6 && !c.mine; k++) { double u = (c.since * 1.2 + k / 6.0) % 1, a = k * 1.047 + c.since; if (c.charge > 0.25) streak(s, add(add(feet, new double[] {Math.cos(a) * 0.9, 0.2, Math.sin(a) * 0.9}, 1), up, 2.4 * u), add(add(feet, new double[] {Math.cos(a) * 0.9, 0.2, Math.sin(a) * 0.9}, 1), up, 2.4 * u + 0.6), 0.05, c.pale(), Math.sin(Math.PI * u)); }
            }
            return;
        }
        double t = c.t - DROP, reach = c.reach, set = span(t, SET, DOWN), left = 1 - span(t, 2.2, GONE);
        double grow = 1 - Math.pow(1 - span(t, 0, FULL), 2.6), r = reach * grow;
        flash(s, c, c.mine ? add(heart, norm(c.aim), 5) : heart, c.mine ? 1.7 : 3.0 + 0.55 * reach, 1.2, 9, t); // por tus ojos no puede dejarte a ciegas
        if (!c.mine) flash(s, c, heart, 2.0 + 0.45 * reach, 1.2, 10, t - 0.10);
        // El sol, a ras de suelo; luego se pone: baja y solo queda lo que asoma.
        if (t < DOWN) {
            double[] mid = add(feet, up, 0.9 - (reach + 0.9) * set * set);
            dome(s, c, mid, r, feet[1] + 0.03, 1.0 - 0.35 * set, 0);
            if (t < SET + 0.3) dome(s, c, mid, r * 0.72, feet[1] + 0.03, 0.7 * (1 - span(t, 0.1, SET + 0.3)), 0);
            rays(s, c, feet, r, span(t, 0.02, 0.16) * (1 - 0.8 * set), t);
            zone(s, c, feet[0], feet[2], reach, (float) grow);
        } else zone(s, c, feet[0], feet[2], reach, (float) (0.6 * left));
        pillar(s, c, feet, c.mine ? 0 : 2.0 * (1 - 0.4 * span(t, 0.2, 0.9)), 24, 5, c.mine ? 0 : (float) (1 - span(t, 0.15, 0.85)));
        for (int k = 0; k < 3; k++) wave(s, c, feet, reach * (1 + 0.14 * k), t - 0.12 * k);
        if (c.crater > 0 && c.spot != null) crater(s, c, t, 1); else dust(s, c, feet, reach, 40, 0xA8977F, t, 1);
        quake(s, c, feet, Math.max(1.6, c.crater + 0.5), reach + 3, t, 16, 6);
        cracks(s, c, feet[0], feet[2], reach * 2.2, 4, 1, (float) Math.max(0.25, 1 - t / 1.4) * (float) left, left);
        stains(s, c, feet, reach, t, left);
        if (c.struck != null && c.target != null) sick(s, c, add(c.target, up, c.tall), 1, t, left);
        for (int k = 0; k < c.others.length; k++) sick(s, c, c.others[k], k + 2, t, left);
    }

    /** El sol pequeño: un corazón blanco, dos cáscaras y rayos cortos que le dan la vuelta. */
    private static void sun(Stage s, Cast c, double[] at, double r, double much, double turn) {
        corona(s, c, at, r * 0.95, (float) much);
        dome(s, c, at, r, -99, 1, 0);
        s.sprite(at, r * 0.66, r * 0.66, DomeFx.core(c), 0xFFFFFF, 1);
        for (int k = 0; k < 14; k++) {
            double a = k * 0.4488 + turn * 1.4, big = (k % 2 == 0 ? 0.62 : 0.34) * r * (0.85 + 0.15 * Math.sin(turn * 9 + k));
            double[] n = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a)), m = add(scaled(s.right(), -Math.sin(a)), s.up(), Math.cos(a));
            tooth(s, add(at, n, r * 1.10), n, m, big, 0.17 * r, c, much);
        }
    }

    /** Un rayo corto: un diente de luz, blanco por la base. */
    private static void tooth(Stage s, double[] foot, double[] n, double[] m, double high, double half, Cast c, double alpha) {
        double[] tip = add(foot, n, high), a = add(foot, m, half), b = add(foot, m, -half), mid = add(foot, n, high * 0.55);
        s.glow(new double[][] {a, tip, tip, b}, plain(c.vivid()), 0xFFFFFF, 0.85 * alpha);
        s.glow(new double[][] {add(foot, m, half * 0.5), mid, mid, add(foot, m, -half * 0.5)}, plain(0xFFFFFF), 0xFFFFFF, 0.95 * alpha);
    }

    /** Los del suelo: salen del borde y giran un poco, tumbados. */
    private static void rays(Stage s, Cast c, double[] feet, double r, double much, double t) {
        if (much <= 0) return;
        int many = 18;
        for (int k = 0; k < many; k++) {
            double a = k * 6.2832 / many + 0.35 * t, big = (k % 2 == 0 ? 0.34 : 0.20) * c.reach * much;
            double[] n = {Math.cos(a), 0.10, Math.sin(a)}, m = {-Math.sin(a), 0, Math.cos(a)}, p = {feet[0] + n[0] * r * 1.02, feet[1] + 0.12, feet[2] + n[2] * r * 1.02};
            tooth(s, p, n, m, big, 0.085 * c.reach, c, Math.min(1, much * 1.2));
        }
    }

    /** Lo que deja en el suelo: charcos oscuros que hierven y sueltan vaho. */
    private static void stains(Stage s, Cast c, double[] feet, double reach, double t, double left) {
        for (int k = 0; k < 26; k++) {
            int key = c.seed + k * 5;
            double a = k * 2.399, d = reach * Math.sqrt((k + 0.6) / 26), born = t - 0.10 - 0.25 * d / reach;
            if (born < 0 || left <= 0) continue;
            double x = feet[0] + Math.cos(a) * d, z = feet[2] + Math.sin(a) * d, low = s.floor(x, z) + 0.035 + 0.002 * (k % 5), big = (0.35 + 0.55 * AuraPainter.rnd(key, 1)) * smooth(born / 0.2) * (0.4 + 0.6 * left);
            if (c.mine && d < 1.4) continue;
            blot(s, new double[] {x, low, z}, big, key, DARK, 0.80);
            blot(s, new double[] {x, low + 0.006, z}, big * 0.62, key + 3, SICK, 0.85);
            double u = (t * 0.8 + AuraPainter.rnd(key, 2)) % 1;
            if (born > 0.4 && k % 2 == 0) puff(s, new double[] {x, low + 0.25 + 1.3 * u, z}, 0.30 + 0.30 * u, SICK, k, (int) (u * FxPainter.PUFF_LIFE), 0.35);
            if (born > 0.3 && k % 3 == 0) fleck(s, c, new double[] {x, low + 0.2 + 0.9 * u, z}, 0.20, (float) ((1 - u) * left));
        }
    }

    /** Una mancha de ocho lados, desigual. */
    private static void blot(Stage s, double[] at, double r, int key, int rgb, double alpha) {
        double[][] p = new double[8][];
        for (int i = 0; i < 8; i++) { double a = i * 0.7854 + 0.4, q = r * (0.7 + 0.6 * AuraPainter.rnd(key, 10 + i)); p[i] = new double[] {at[0] + Math.cos(a) * q, at[1], at[2] + Math.sin(a) * q}; }
        for (int i = 0; i < 8; i += 2) s.glow(new double[][] {at, p[i], p[i + 1], p[(i + 2) % 8]}, plain(rgb), 0xFFFFFF, alpha);
    }

    /** Los que lo han recibido: manchados, y echando vaho. */
    private static void sick(Stage s, Cast c, double[] chest, int key, double t, double left) {
        if (left <= 0) return;
        for (int k = 0; k < 7; k++) {
            double u = (t * 0.9 + k * 0.618) % 1, a = k * 2.399 + key;
            if (t < u * 0.5) continue;
            puff(s, add(chest, new double[] {Math.cos(a) * 0.38, -0.6 + 1.7 * u, Math.sin(a) * 0.38}, 1), 0.24 + 0.16 * u, k % 2 == 0 ? SICK : DARK, k + key, (int) (u * FxPainter.PUFF_LIFE), 0.4);
            if (k < 4) fleck(s, c, add(chest, new double[] {Math.cos(a) * 0.45, 0.5 - 1.2 * u, Math.sin(a) * 0.45}, 1), 0.20, (float) ((1 - u) * left));
        }
    }
}
