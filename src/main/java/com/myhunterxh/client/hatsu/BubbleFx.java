package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Burbuja. Lanzar: el agua corre por el suelo hasta su borde y allí se levanta una corona que sube por todos lados a la vez y se cierra arriba con una gota que salta. Mientras dura, dentro es otro sitio: la luz del
 * agua baila en el suelo, suben pompas y tres peces de agua dan vueltas pegados a la pared. Donde le dan, tiembla en corros. Desaparecer: se cae toda a la vez y corre hacia fuera.
 */
public final class BubbleFx extends HatsuFx {

    static final String MODEL = "burbuja";
    static final double RUN = 0.14, CLOSE = 0.52, DROP = 0.24, AFTER = 1.1;
    static final int AROUND = 18, HIGH = 7;
    private static final int WATER = 0x4A62F0, BODY = 0x46A6FF, SHINE = 0xE8FAFF;

    @Override public double ends(Cast c) { return c.lasts + AFTER; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public boolean bites() { return true; } // cada vez que le dan, otra vez
    @Override public boolean owns() { return true; }
    @Override public double shock(Cast c) { double u = c.t - c.lasts - DROP; return u < 0 ? 0 : 0.25 * Math.max(0, 1 - u / 0.3); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.player.splash.high_speed", 0.7F, 1.4F), new Cue(When.LOOSE, RUN, "item.bucket.empty", 1.2F, 0.7F), new Cue(When.LOOSE, CLOSE, "entity.dolphin.splash", 0.9F, 0.9F),
            new Cue(When.LOOSE, CLOSE + 0.2, "block.bubble_column.whirlpool_inside", 0.5F, 1.2F), new Cue(When.AGAIN, 0, "entity.generic.splash", 0.8F, 1.6F), new Cue(When.LOOSE, 7.95, "item.bucket.empty_fish", 1.2F, 0.6F), new Cue(When.LOOSE, 8.2, "entity.generic.splash", 1.2F, 0.6F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        Cast w = c.dyed(WATER);
        if (c.t < 0) { gather(s, w, c.hand(s, 1), 0.2F, 0.5); return; }
        double radius = Math.max(1, c.reach), low = s.floor(0, 0), rise = smooth(span(c.t, RUN, CLOSE)), fall = span(c.t, c.lasts, c.lasts + DROP), after = c.t - c.lasts - DROP, warn = span(c.t, c.lasts - 1.1, c.lasts) * (fall > 0 ? 0 : 1);
        floor(s, w, c, radius, after);
        wall(s, w, c, radius, low, rise, fall, warn);
        crown(s, w, c, radius, low, fall, after);
        inside(s, w, c, radius, low, fall);
        // Arriba, al juntarse: una gota que salta y vuelve.
        double[] top = {0, low + radius, 0};
        double hop = c.t - CLOSE;
        if (hop >= -0.02 && hop < 0.75) {
            double y = Math.max(0, 4.2 * hop - 8 * hop * hop);
            s.bone(MODEL, "gota", mul(move(0, top[1] + y, 0), scale(PX * 2.6 * (1 - span(hop, 0.55, 0.75)))), BODY, SHINE, 0.5);
            for (int k = 0; k < 2; k++) { double u = span(hop, 0.12 * k, 0.5 + 0.12 * k); if (u > 0 && u < 1) hoop(s, w, add(top, new double[] {0, 0.06 - 0.35 * u * u, 0}, 1), 0.2 + 1.5 * u, 0.05 * (1 - u), 1 - u); }
            if (hop > 0) flash(s, w, top, 1.1, 0.3, 1, hop);
        }
        // Donde le dan.
        if (c.again >= 0 && c.struck != null && fall <= 0) {
            double[] n = norm(add(c.struck, new double[] {0, c.struck[1] < 0.6 ? 1.35 : 0, 0}, 1)), at = add(new double[] {0, low, 0}, n, radius);
            double[][] side = sides(n);
            for (int k = 0; k < 3; k++) { double u = span(c.again, 0.10 * k, 0.55 + 0.10 * k); if (u > 0 && u < 1) hoopOn(s, w, n, side, radius + 0.03, 0.12 + 0.34 * u, 0.045 * (1 - u) + 0.01, 1 - u); }
            flash(s, w, add(at, n, 0.1), 0.9, 0.3, 3, c.again);
            if (c.again < 0.8) for (int k = 0; k < 9; k++) {
                double a = k * 0.698, v = 1.6 + 1.4 * AuraPainter.rnd(c.seed + k, 3);
                double[] o = add(add(scaled(n, 1.4), side[0], Math.cos(a)), side[1], Math.sin(a));
                shard(s, w, MODEL, "gota", at, new float[] {(float) (o[0] * v), (float) (o[1] * v + 1.5), (float) (o[2] * v)}, 0.8, (float) c.again, (float) (1 - span(c.again, 0.4, 0.8)), BODY, SHINE);
            }
        }
    }

    /** La pared: una malla de agua que ondula, más llena por el borde que de frente. Por dentro se ve a través. */
    private static void wall(Stage s, Cast w, Cast c, double radius, double low, double rise, double fall, double warn) {
        if (rise <= 0 || fall >= 1) return;
        int phase = Math.floorMod(c.beat, FxPainter.WATER_TURN);
        boolean inside = length(sub(s.eye(), new double[] {0, low, 0})) < radius;
        float lit = inside ? 0.14F : 0.42F;
        Print print = new Print(List.of("water", w.rgb, phase, lit), FxPainter.WATER, FxPainter.WATER, p -> FxPainter.water(p, w.rgb, phase, lit));
        double top = rise * 1.5708, squash = 1 - fall * fall, out = 1 + 0.10 * fall * fall;
        for (int j = 0; j < HIGH; j++) {
            double b0 = 1.5708 * j / HIGH, b1 = Math.min(top, 1.5708 * (j + 1) / HIGH);
            if (b0 >= top) break;
            for (int i = 0; i < AROUND; i++) {
                double a0 = i * 6.2832 / AROUND, a1 = (i + 1) * 6.2832 / AROUND;
                double[][] q = {skin(c, a0, b1, radius, low, squash, out, warn), skin(c, a1, b1, radius, low, squash, out, warn), skin(c, a1, b0, radius, low, squash, out, warn), skin(c, a0, b0, radius, low, squash, out, warn)};
                double[] mid = lerp(lerp(q[0], q[2], 0.5), lerp(q[1], q[3], 0.5), 0.5), n = norm(sub(mid, new double[] {0, low, 0}));
                double rim = Math.pow(1 - Math.abs(dot(n, norm(sub(s.eye(), mid)))), 1.6), edge = b1 >= top - 0.01 && rise < 1 ? 0.5 : 0;
                double alpha = Math.min(1, (inside ? 0.20 + 0.45 * rim + 0.16 * (1 - j / (double) HIGH) : 0.34 + 0.66 * rim) + edge + 0.25 * fall + 0.2 * warn * Math.max(0, Math.sin(c.t * 34)));
                s.glow(q, print, 0xFFFFFF, alpha);
            }
        }
        if (inside) return;
        // El brillo de arriba a la izquierda: lo que dice que es agua y no cristal.
        double yaw = Math.atan2(s.eye()[0], s.eye()[2]);
        for (int k = 0; k < 7; k++) {
            double a = yaw - 0.62 + 0.10 * k, b = 0.98 - 0.045 * Math.abs(k - 2.5) * Math.abs(k - 2.5) * 0.4;
            if (b > top || k == 5) continue;
            double[] p = skin(c, a, b, radius + 0.03, low, squash, out, warn), r = norm(sub(skin(c, a + 0.05, b, radius + 0.03, low, squash, out, warn), p)), u = norm(sub(skin(c, a, b + 0.05, radius + 0.03, low, squash, out, warn), p));
            s.sheet(p, scaled(r, 0.17), scaled(u, k == 6 ? 0.08 : 0.11), plain(0xFFFFFF), 0xFFFFFF, 0.95);
        }
    }

    /** Un punto de la pared. {@code a}: alrededor; {@code b}: de 0, en el suelo, a un cuarto de vuelta, arriba. */
    private static double[] skin(Cast c, double a, double b, double radius, double low, double squash, double out, double warn) {
        double r = radius * (1 + 0.012 * Math.sin(a * 3 + c.t * 2.1) * Math.sin(b * 4 - c.t * 1.7) + warn * 0.022 * Math.sin(a * 8 + c.t * 31) * Math.cos(b * 6 - c.t * 27));
        if (c.again >= 0 && c.again < 0.7 && c.struck != null) { // el golpe, que corre por ella
            double[] n = norm(add(c.struck, new double[] {0, c.struck[1] < 0.6 ? 1.35 : 0, 0}, 1)), m = {Math.sin(a) * Math.cos(b), Math.sin(b), Math.cos(a) * Math.cos(b)};
            double far = Math.acos(Math.max(-1, Math.min(1, dot(n, m)))), front = c.again * 3.4;
            r += 0.20 * Math.exp(-Math.pow((far - front) / 0.22, 2)) * (1 - c.again / 0.7) - 0.34 * Math.exp(-far * far * 9) * Math.exp(-c.again * 9);
        }
        return new double[] {Math.sin(a) * Math.cos(b) * r * out, low + Math.sin(b) * r * squash, Math.cos(a) * Math.cos(b) * r * out};
    }

    /** Un aro pintado sobre la pared alrededor de un punto. {@code open}: lo que se abre, en radianes. */
    private static void hoopOn(Stage s, Cast w, double[] n, double[][] side, double r, double open, double wide, double alpha) {
        double[][] p = new double[21][];
        for (int k = 0; k <= 20; k++) {
            double a = k * 0.31416;
            p[k] = scaled(add(add(scaled(n, Math.cos(open)), side[0], Math.sin(open) * Math.cos(a)), side[1], Math.sin(open) * Math.sin(a)), r);
        }
        thread(s, w, p, wide, alpha);
    }

    /** El borde: lenguas de agua que se levantan al salir, se quedan lamiendo el pie y saltan hacia fuera cuando se cae. */
    private static void crown(Stage s, Cast w, Cast c, double radius, double low, double fall, double after) {
        int many = 20;
        sheet(s, w, c, radius, low, fall, after);
        for (int k = 0; k < many; k++) {
            int key = c.seed + k * 13;
            double a = (k + 0.5 * AuraPainter.rnd(key, 1)) / many * 6.2832, up, r = radius + 0.05;
            if (c.t < RUN - 0.04) continue;
            double jump = c.t - RUN - 0.05 * AuraPainter.rnd(key, 2);
            if (after < 0) up = Math.max(1.5 * Math.sin(Math.PI * span(jump, 0, 0.42)), 0.20 + 0.10 * Math.sin(c.t * 3 + k * 1.9)) * (1 - 0.7 * fall);
            else {
                double u = span(after, 0, 0.5);
                up = 1.9 * Math.sin(Math.PI * Math.pow(u, 0.6));
                r += 2.0 * (1 - Math.exp(-after * 4));
            }
            if (c.mine) up *= 0.6;
            if (up < 0.04) continue;
            double x = Math.sin(a) * r, z = Math.cos(a) * r;
            if (length(sub(s.eye(), new double[] {x, low + 0.8, z})) < 0.9) continue;
            s.bone(MODEL, "lengua_" + (1 + k % 3), mul(facing(new double[] {x, s.floor(x, z) + 0.02, z}, new double[] {Math.sin(a), 0, Math.cos(a)}, 0), scale(PX * 1.5 * (after < 0 ? 1 : 1 - 0.5 * span(after, 0.3, 0.5)), PX * 1.15 * up, PX * 0.9)), BODY, SHINE, 0.6);
        }
        double[] at = {0, low, 0};
        wave(s, w, at, radius + 0.6, c.t - RUN);
        if (after < 0) return;
        wave(s, w, at, radius + 2.2, after);
        if (after < 0.95) for (int k = 0; k < 34; k++) { // lo que salpica
            int key = c.seed + k * 41;
            double a = AuraPainter.rnd(key, 1) * 6.2832, r = radius * (0.5 + 0.5 * AuraPainter.rnd(key, 2)), v = 1.2 + 2.6 * AuraPainter.rnd(key, 3);
            shard(s, w, MODEL, k % 4 == 0 ? "pompa" : "gota", new double[] {Math.sin(a) * r, low + 0.2, Math.cos(a) * r}, new float[] {(float) (Math.sin(a) * v), 2.6F + 3.4F * AuraPainter.rnd(key, 4), (float) (Math.cos(a) * v)}, 0.8 + 0.5 * AuraPainter.rnd(key, 5), (float) after, (float) (1 - span(after, 0.5, 0.95)), BODY, SHINE);
        }
    }

    /** La cortina del borde: una lámina de agua con la cresta rota, entre lengua y lengua. */
    private static void sheet(Stage s, Cast w, Cast c, double radius, double low, double fall, double after) {
        double jump = c.t - RUN, high = after < 0 ? Math.max(1.25 * Math.sin(Math.PI * span(jump, 0, 0.44)), 0.30 * smooth(span(jump, 0, 0.2))) * (1 - 0.6 * fall) : 1.7 * Math.sin(Math.PI * Math.pow(span(after, 0, 0.5), 0.6)), r = radius + (after < 0 ? 0.03 : 2.0 * (1 - Math.exp(-after * 4)));
        if (jump < 0 || high < 0.04) return;
        if (c.mine) high *= 0.6;
        int phase = Math.floorMod(c.beat, FxPainter.WATER_TURN), many = 44;
        Print print = new Print(List.of("water", w.rgb, phase, 0.62F), FxPainter.WATER, FxPainter.WATER, p -> FxPainter.water(p, w.rgb, phase, 0.62F));
        double[][] foot = new double[many + 1][], top = new double[many + 1][];
        for (int i = 0; i <= many; i++) {
            int key = c.seed + (i % many) * 31;
            double a = i * 6.2832 / many, h = high * (0.55 + 0.45 * AuraPainter.rnd(key, 1) + 0.22 * Math.sin(c.t * 9 + i * 2.1) * (i % 2 == 0 ? 1 : -1)), lean = 0.10 + 0.28 * h;
            foot[i] = new double[] {Math.sin(a) * r, s.floor(Math.sin(a) * r, Math.cos(a) * r) + 0.01, Math.cos(a) * r};
            top[i] = new double[] {Math.sin(a) * (r + lean), foot[i][1] + Math.max(0.05, h), Math.cos(a) * (r + lean)};
        }
        for (int i = 0; i < many; i++) s.glow(new double[][] {top[i], top[i + 1], foot[i + 1], foot[i]}, print, 0xFFFFFF, after < 0 ? 0.9 : 0.9 * (1 - span(after, 0.3, 0.5)));
    }

    /** El suelo: la luz del agua, que no se está quieta. Al final queda mojado y se seca. */
    private static void floor(Stage s, Cast w, Cast c, double radius, double after) {
        double wide = (radius + (after > 0 ? 1.0 * (1 - Math.exp(-after * 5)) : 0)) * smooth(c.t / RUN);
        float left = notch(after < 0 ? 1 : 1 - span(after, 0.15, AFTER - DROP), 8);
        double r = Math.round(wide * 8) / 8.0;
        if (left <= 0 || r < 0.2) return;
        int phase = Math.floorMod(c.beat, FxPainter.WATER_TURN), side = 2 * (int) Math.ceil(r * 16) + 4;
        s.decal(new Print(List.of("caustics", w.rgb, side, phase, left), side, side, p -> FxPainter.caustics(p, side, w.rgb, phase, (float) (r * 16), left)), 0, 0, 1);
    }

    /** Lo que vive dentro: pompas que suben y tres peces que dan vueltas pegados a la pared. */
    private static void inside(Stage s, Cast w, Cast c, double radius, double low, double fall) {
        double in = smooth(span(c.t, CLOSE, CLOSE + 0.4)) * (1 - fall);
        if (in <= 0) return;
        for (int k = 0; k < 16; k++) {
            int key = c.seed * 5 + k * 19;
            double life = 1.8 + 1.6 * AuraPainter.rnd(key, 1), when = c.t / life + AuraPainter.rnd(key, 2), u = when - Math.floor(when), a = AuraPainter.rnd(key, (int) Math.floor(when) + 3) * 6.2832, r = radius * (0.55 + 0.38 * AuraPainter.rnd(key, (int) Math.floor(when) + 9));
            double top = Math.sqrt(Math.max(0, radius * radius - r * r)) - 0.15, big = 0.45 + 0.5 * AuraPainter.rnd(key, 4);
            double[] at = {Math.sin(a) * r + 0.08 * Math.sin(c.t * 5 + k), low + 0.1 + top * u, Math.cos(a) * r + 0.08 * Math.cos(c.t * 4 + k)};
            if (length(sub(s.eye(), at)) < 1.2) continue;
            s.bone(MODEL, "pompa", mul(move(at), mul(turn(c.t + k, k, 0), scale(PX * big * in * (1 - span(u, 0.94, 1))))), BODY, SHINE, 0.45);
        }
        for (int k = 0; k < 3; k++) {
            double pace = 0.62 + 0.13 * k, a = c.t * pace * (k == 1 ? -1 : 1) + k * 2.2, high = 0.55 + 0.62 * k + 0.16 * Math.sin(c.t * 1.3 + k * 2), r = Math.sqrt(Math.max(0.1, radius * radius - high * high)) - 0.50, dir = k == 1 ? -1 : 1;
            double[] at = {Math.sin(a) * r, low + high, Math.cos(a) * r}, way = {Math.cos(a) * dir, 0.16 * Math.cos(c.t * 1.3 + k * 2), -Math.sin(a) * dir};
            double ahead = c.mine ? dot(norm(sub(at, s.eye())), s.ahead()) : 0, aside = 1 - smooth(span(ahead, 0.72, 0.90)); // delante de la mira no pasan
            if (length(sub(s.eye(), at)) < 1.0 || aside <= 0.05) continue;
            double wag = 0.5 * Math.sin(c.t * 11 + k);
            Doll fish = new Doll(s, MODEL, at, way, 0.25 * dir, (1.6 + 0.3 * k) * in * aside, BODY, SHINE, 0.7);
            double[] m = fish.set("pez", 0, 0.12 * wag, 0);
            fish.set("cola", m, "pez", 0, -wag, 0, 1);
        }
    }
}
