package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Rugido de Nen. Lanzar: del pecho le sale una cabeza de fiera hecha de aura, primero los ojos, más grande que quien ruge, con la melena erizada. Golpear: abre la boca y suelta tres rugidos seguidos, tres
 * murallas de aire que corren hasta donde alcanza y arrancan el suelo. A quien le llegan se le cierra un aro en la garganta: es el Nen, que se le corta. Desaparecer: cierra la boca y se deshace mechón a mechón.
 */
public final class RoarFx extends HatsuFx {

    static final String MODEL = "nen_roar";
    /** Cuándo abre la boca, cada cuánto sale un rugido, lo que tarda en llegar al borde, y cuándo se cierra y se va. */
    static final double OPEN = 0.10, EVERY = 0.17, CROSS = 0.34, SHUT = 0.95, GONE = 1.45;

    @Override public double ends(Cast c) { return Math.max(GONE + 0.2, OPEN + c.lasts + 0.2); }
    @Override public boolean busy(Cast c) { return c.t < SHUT; }
    @Override public double hands() { return 0.9; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < OPEN ? 0 : c.t < SHUT ? 0.95 - 0.45 * span(c.t, OPEN, SHUT) : 0.5 * Math.max(0, 1 - (c.t - SHUT) / 0.25); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.ravager.ambient", 1.4F, 0.6F), new Cue(When.LOOSE, OPEN, "entity.ravager.roar", 2.6F, 0.6F), new Cue(When.LOOSE, OPEN + 0.01, "entity.warden.roar", 1.6F, 1.0F),
            new Cue(When.LOOSE, OPEN + EVERY, "entity.warden.sonic_boom", 0.8F, 0.7F), new Cue(When.LOOSE, OPEN + 2 * EVERY, "entity.generic.explode", 1.4F, 0.5F), new Cue(When.LOOSE, SHUT, "entity.phantom.bite", 1.2F, 0.5F), new Cue(When.HIT, 0.25, "block.iron_trapdoor.close", 1.0F, 0.7F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > SHUT ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0.4 * (1 - span(c.t, 0.5, SHUT))); }

    /** La fuerza del rugido, de 0 a 1: sube de golpe, y tiembla con cada uno. */
    private static double voice(double t) { return t < OPEN || t > SHUT ? 0 : (0.65 + 0.35 * Math.exp(-((t - OPEN) % EVERY) * 10)) * (1 - 0.35 * span(t, OPEN + 3 * EVERY, SHUT)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] flat = norm(new double[] {c.aim[0], 0, c.aim[2]}), up = {0, 1, 0};
        if (Math.abs(c.aim[1]) > 0.98) flat = new double[] {0, 0, 1};
        double low = c.spot != null ? c.spot[1] : s.floor(c.feet[0], c.feet[2]), voice = voice(c.t), t = c.t - OPEN;
        double[] foot = {c.feet[0], low, c.feet[2]};
        if (c.mine) maw(s, c, voice); else head(s, c, foot, flat, voice);
        if (t < 0) return;
        double[] mouth = c.mine ? add(s.eye(), s.ahead(), 1.6) : add(add(foot, up, 2.75), flat, 1.25);
        if (!c.mine) flash(s, c, mouth, 2.0, 0.5, 1, t);
        // Los tres rugidos.
        for (int n = 0; n < 3; n++) {
            double age = t - n * EVERY, u = span(age, 0, CROSS);
            if (age < 0) continue;
            wave(s, c, foot, c.reach * (1 + 0.05 * n), age * 0.85);
            if (u >= 1 && age > CROSS + 0.18) continue;
            double r = 0.8 + (c.reach - 0.8) * (1 - Math.pow(1 - u, 1.7)), left = (1 - span(age, CROSS, CROSS + 0.18)) * (1 - 0.25 * n);
            wall(s, c, foot, r, 2.9 * (1 - 0.45 * u), n, left);
            // Y por delante, los arcos que salen de la boca.
            double d = 0.6 + age * 15;
            double[] x = norm(cross(flat, up)), y = {0, 1, 0};
            if (d < c.reach && !c.mine) for (int k = 0; k < 2; k++) arc(s, c, add(mouth, flat, d - 0.5 * k), x, y, 0.7 + 0.42 * d, (1 - d / c.reach) * (k == 0 ? 1 : 0.6));
        }
        if (c.crater > 0 && c.spot != null) crater(s, c, t, 0.4);
        dust(s, c, foot, c.reach, 44, 0xA8977F, t, 0.8);
        quake(s, c, foot, Math.max(1.8, c.crater + 0.6), c.reach, t, c.reach / CROSS * 0.9, 5.6);
        quake(s, c, foot, 3.2, c.reach, t - 2 * EVERY, c.reach / CROSS * 0.9, 4);
        cracks(s, c, foot[0], foot[2], c.reach * 1.9, 3, (float) span(t, 0, 0.3), (float) Math.max(0, 1 - t / 1.0), 1 - span(c.t, GONE - 0.4, GONE + 0.2));
        if (c.struck != null && c.target != null) hush(s, c, add(c.target, up, c.tall), t - Math.hypot(c.struck[0], c.struck[2]) / c.reach * CROSS, 11);
        for (int k = 0; k < c.others.length; k++) hush(s, c, c.others[k], t - Math.hypot(c.others[k][0], c.others[k][2]) / c.reach * CROSS, 12 + k);
    }

    /** La cabeza: sale de la espalda, se adelanta y ruge por encima de quien ruge. */
    private static void head(Stage s, Cast c, double[] foot, double[] flat, double voice) {
        double come = snap(span(c.t, 0, OPEN)), left = 1 - span(c.t, SHUT + 0.05, GONE), size = 2.0 * (0.30 + 0.70 * come);
        if (left <= 0) return;
        double[] up = {0, 1, 0}, back = scaled(flat, -1);
        double jolt = 0.05 * voice;
        double[] at = add(add(add(foot, up, 1.6 + 1.75 * come), back, 0.75 * (1 - 0.7 * smooth(span(c.t, 0, 0.18)))), new double[] {jolt * Math.sin(c.t * 91), jolt * Math.cos(c.t * 83), 0}, 1);
        double nod = c.t < OPEN ? 0.30 * (1 - come) : -0.16 * voice;
        double[] ahead = norm(add(flat, up, -0.10 - nod * 0.6));
        Doll d = new Doll(s, MODEL, add(at, scaled(up, 32 * PX * size), -1), ahead, 0, size, AuraPainter.mix(0xF6EEE0, c.rgb, 0.55F), AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.45 + 0.4 * voice)), 0.75 + 0.25 * voice);
        corona(s, c, add(at, back, 0.6), 1.9 * (0.4 + 0.6 * come), (float) ((0.35 + 0.6 * voice) * left));
        double gape = c.t < SHUT ? 0.78 * smooth(span(c.t, OPEN - 0.03, OPEN + 0.05)) * (0.86 + 0.14 * voice) : 0.78 * (1 - smooth(span(c.t, SHUT, SHUT + 0.07)));
        double solid = left > 0.55 ? 1 : left / 0.55;
        double[] skull = d.set("skull", d.root, null, -0.10 * gape, 0, 0, solid);
        d.set("jaw", skull, "skull", -gape, 0, 0, solid);
        d.set("ear_1", skull, "skull", 0.5 * voice, 0, 0, solid);
        d.set("ear_2", skull, "skull", 0.5 * voice, 0, 0, solid);
        // La melena va de más clara a más honda, para que la cara se despegue de ella.
        int hair = AuraPainter.mix(c.vivid(), 0xF6EEE0, 0.25F), deep = AuraPainter.mix(c.vivid(), 0x7A3A10, 0.22F), back2 = AuraPainter.mix(c.vivid(), 0x5A2608, 0.48F);
        int[] rows = {10, 22};
        for (String bone : s.bones(MODEL).keySet()) {
            int k = number(bone);
            if (!bone.startsWith("mane_")) continue;
            double gone = span(1 - left, 0.05 * (k % 9), 0.05 * (k % 9) + 0.5), wave = 0.10 * Math.sin(c.t * 34 + k * 1.7) * voice, back_ = 0.5 * (1 - come) + 0.95 - 0.50 * voice * (k % 2 == 0 ? 1 : 0.8);
            float[] p = s.bones(MODEL).get(bone), q = s.bones(MODEL).get("skull");
            double a = Math.atan2(p[0] - q[0], p[1] - q[1]);
            if (gone >= 1) continue;
            // Se echa hacia atrás o se eriza alrededor de su propia raíz.
            double[] m = mul(skull, mul(move(p[0] - q[0], p[1] - q[1], p[2] - q[2]), mul(turn(0, 0, -a), mul(turn(back_ + wave, 0, wave), turn(0, 0, a)))));
            s.bone(MODEL, bone, mul(m, scale(solid * (1 - gone))), k <= rows[0] ? hair : k <= rows[1] ? deep : back2, d.shine, 0.35 + 0.35 * voice);
            if (gone > 0) flecks(s, c, at(m, new double[] {Math.sin(a) * 12, Math.cos(a) * 12, 0}), 3, k * 5, (float) (1 - gone), 0.8F);
        }
        // Los ojos, antes que nada.
        if (c.t < OPEN + 0.05) for (int x = -1; x <= 1; x += 2) flash(s, c, at(skull, new double[] {x * 6.4, 5.2, -8}), 0.5, 0.2, 20 + x, c.t);
    }

    /** Por sus ojos: se ruge desde dentro de la boca, con los colmillos arriba y abajo. */
    private static void maw(Stage s, Cast c, double voice) {
        double shut = c.t < OPEN ? 1 - 0.75 * span(c.t, 0.02, OPEN) : span(c.t, SHUT - 0.08, SHUT + 0.02) * 0.6, seen = 1 - span(c.t, SHUT, SHUT + 0.22);
        if (seen <= 0) return;
        s.held(true);
        double jolt = 0.010 * voice;
        double[] mid = add(add(s.eye(), s.ahead(), 1.0), add(scaled(s.right(), jolt * Math.sin(c.t * 91)), s.up(), jolt * Math.cos(c.t * 83)), 1);
        for (int side = -1; side <= 1; side += 2) for (int k = -4; k <= 4; k++) {
            boolean fang = Math.abs(k) == 2;
            double x = k * 0.235, long_ = (fang ? 0.36 : 0.17) * (1 + 0.05 * voice), base = 0.80 - 0.42 * shut - 0.045 * Math.abs(k) * 0.5, wide = fang ? 0.085 : 0.075;
            double[] foot = add(add(mid, s.right(), x), s.up(), side * base), tip = add(foot, s.up(), -side * long_);
            s.glow(new double[][] {add(foot, s.right(), -wide), tip, tip, add(foot, s.right(), wide)}, plain(c.vivid()), 0xFFFFFF, 0.85 * seen);
            s.glow(new double[][] {add(foot, s.right(), -wide * 0.55), lerp(foot, tip, 0.8), lerp(foot, tip, 0.8), add(foot, s.right(), wide * 0.55)}, plain(c.pale()), 0xFFFFFF, seen);
        }
        s.held(false);
    }

    /** Una muralla de aire: dos bandas que corren y, por arriba, dientes. */
    private static void wall(Stage s, Cast c, double[] foot, double r, double high, int n, double left) {
        int many = 48;
        for (int k = 0; k < many; k++) {
            double a = (k + 0.3 * n) / many * 6.2832, b = (k + 1 + 0.3 * n) / many * 6.2832, top = high * (k % 2 == 0 ? 1.12 : 0.84), next = high * (k % 2 == 0 ? 0.84 : 1.12);
            double[] p = {foot[0] + Math.cos(a) * r, 0, foot[2] + Math.sin(a) * r}, q = {foot[0] + Math.cos(b) * r, 0, foot[2] + Math.sin(b) * r};
            if (c.mine && r < 2.2) continue;
            p[1] = s.floor(p[0], p[2]) + 0.03;
            q[1] = s.floor(q[0], q[2]) + 0.03;
            if (Math.abs(p[1] - foot[1]) > 3 || Math.abs(q[1] - foot[1]) > 3) continue;
            double[] out = {Math.cos(a) * 0.35, 0, Math.sin(a) * 0.35};
            s.glow(new double[][] {add(add(p, out, 1), new double[] {0, top, 0}, 1), add(add(q, out, 1), new double[] {0, next, 0}, 1), add(q, new double[] {0, high * 0.45, 0}, 1), add(p, new double[] {0, high * 0.45, 0}, 1)}, plain(c.vivid()), 0xFFFFFF, 0.30 * left);
            s.glow(new double[][] {add(p, new double[] {0, high * 0.45, 0}, 1), add(q, new double[] {0, high * 0.45, 0}, 1), q, p}, plain(c.pale()), 0xFFFFFF, 0.42 * left);
            s.glow(new double[][] {add(p, new double[] {0, 0.22, 0}, 1), add(q, new double[] {0, 0.22, 0}, 1), q, p}, plain(0xFFFFFF), 0xFFFFFF, 0.8 * left);
        }
    }

    /** Un arco de sonido, de pie, abierto por abajo. */
    private static void arc(Stage s, Cast c, double[] mid, double[] x, double[] y, double r, double alpha) {
        for (int k = 0; k < 18; k++) {
            double a = -0.55 + k * 4.24 / 18, b = -0.55 + (k + 1) * 4.24 / 18, w = 0.05 + 0.10 * Math.sin((k + 0.5) / 18 * Math.PI);
            double[] p = add(scaled(x, Math.cos(a)), y, Math.sin(a)), q = add(scaled(x, Math.cos(b)), y, Math.sin(b));
            s.glow(new double[][] {add(mid, p, r + w), add(mid, q, r + w), add(mid, q, r - w), add(mid, p, r - w)}, plain(k % 3 == 0 ? 0xFFFFFF : c.pale()), 0xFFFFFF, alpha);
        }
    }

    /** A quien le llega: el aro de la garganta, que se cierra y aguanta lo que dura el corte. */
    private static void hush(Stage s, Cast c, double[] chest, double t, int key) {
        if (t < 0) return;
        flash(s, c, chest, 0.9, 0.5, key, t);
        double left = 1 - span(t, c.lasts - 0.25, c.lasts), in = smooth(span(t, 0.08, 0.26));
        if (left <= 0) return;
        double[] neck = add(chest, new double[] {0, 0.42, 0}, 1);
        hoop(s, c, neck, 0.24 + 0.9 * (1 - in), 0.045, 0.95 * left);
        for (int k = 0; k < 4 && in >= 1; k++) { double a = k * 1.571 + 0.4; double[] p = add(neck, new double[] {Math.cos(a) * 0.26, 0, Math.sin(a) * 0.26}, 1); streak(s, add(p, new double[] {0, -0.13, 0}, 1), add(p, new double[] {0, 0.13, 0}, 1), 0.035, 0xFFFFFF, left); }
        // El aura, que se le apaga como una vela.
        for (int k = 0; k < 5; k++) { double u = (t * 0.8 + k * 0.2) % 1, a = k * 2.4 + key; if (t > 0.2) puff(s, add(chest, new double[] {Math.cos(a) * 0.35, -0.4 + 1.5 * u, Math.sin(a) * 0.35}, 1), 0.20 + 0.14 * u, 0x8A8580, k + key, (int) (u * FxPainter.PUFF_LIFE)); }
    }
}
