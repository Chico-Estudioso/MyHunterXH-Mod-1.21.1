package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Texture Surprise. Lanzar: saca de la nada un pañuelo a cuadros más grande que él, lo voltea por encima y se le cae encima. Golpear: por un momento se ve su figura debajo de la tela, y de pronto no hay nadie: el
 * pañuelo se viene abajo vacío. Desaparecer: los cuadros del borde siguen corriendo por el suelo, dándose la vuelta, y se van.
 */
public final class VeilFx extends HatsuFx {

    static final String MODEL = "texture_surprise";
    static final double COVER = 0.26, HOLD = 0.62, DROP = 0.80, GONE = 1.9, TALL = 1.98;
    static final int N = 15;
    static final double CELL = 0.235;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean stays() { return true; }
    @Override public boolean busy(Cast c) { return c.t < HOLD; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - DROP; return u < 0 ? 0 : 0.25 * Math.max(0, 1 - u / 0.25); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.ender_dragon.flap", 0.6F, 1.8F), new Cue(When.LOOSE, COVER - 0.05, "block.wool.place", 1.4F, 0.7F), new Cue(When.LOOSE, HOLD, "entity.illusioner.mirror_move", 1.2F, 1.2F), new Cue(When.LOOSE, DROP, "block.wool.fall", 1.6F, 0.8F),
            new Cue(When.LOOSE, DROP + 0.1, "item.book.page_turn", 1.2F, 1.6F), new Cue(When.LOOSE, DROP + 0.3, "item.book.page_turn", 1.0F, 1.8F));

    @Override public Look aura(Cast c) { return c.t > COVER ? new Look(c.feet, AuraPainter.Shape.NONE, 0) : new Look(c.feet, c.stance, 0); }

    /** Un punto de la tela. {@code u} y {@code v}: dónde, en bloques desde el centro. */
    private static double[] cloth(Stage s, Cast c, double u, double v, double yaw) {
        double r = Math.hypot(u, v), a = Math.atan2(v, u);
        // Volando: un plano que da la vuelta por encima de la cabeza.
        double k = c.t / COVER, tilt = -1.9 + 1.9 * smooth(k), wave = 0.22 * Math.sin(u * 2.2 + c.t * 26) + 0.16 * Math.sin(v * 3.1 - c.t * 31), y0 = 2.5 + 0.35 * Math.sin(Math.PI * clamp(k));
        double[] fly = {u * smooth(k * 3) * 1.05, y0 + v * Math.sin(tilt) * 0.9 + wave, 0.55 * Math.cos(k * 1.57) + v * Math.cos(tilt)};
        // Encima de él: plano hasta el borde de la cabeza y, desde ahí, cae a pliegues.
        double full = c.t < HOLD ? 1 : 1 - smooth(span(c.t, HOLD, DROP)), high = TALL * full, breath = c.t > COVER && c.t < HOLD ? 0.03 * Math.sin(c.t * 40) * span(c.t, HOLD - 0.2, HOLD) : 0;
        double brim = 0.30 + 0.05 * Math.cos(4 * a), drop = Math.max(0, r - brim), fold = 0.10 * Math.sin(a * 9) * Math.min(1, drop), down = Math.min(drop, high * 0.97), spill = drop - down;
        double out = Math.min(r, brim) + 0.16 * down + fold + breath + spill * 0.92, y = high - down + 0.03 + (full < 1 ? 0.16 * (1 - full) * Math.sin(r * 6 - c.t * 18) * Math.exp(-Math.max(0, c.t - DROP) * 6) : 0);
        double[] drape = {Math.cos(a) * out, Math.max(0.03, y), Math.sin(a) * out};
        double[] at = lerp(fly, drape, smooth(span(c.t, COVER * 0.62 - 0.02 * r, COVER + 0.05 * r)));
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double[] w = {at[0] * cos + at[2] * sin, at[1], -at[0] * sin + at[2] * cos};
        w[1] += s.floor(w[0], w[2]);
        return w;
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > GONE) return;
        double yaw = Math.atan2(c.aim[0], c.aim[2]), after = c.t - DROP;
        // En el juego ya no se le ve desde el principio: hasta que la tela lo tapa, lo dibuja ella.
        if (c.alive && !c.mine && c.t < COVER + 0.05 && c.body != null) for (int k = 0; k < 6; k++) s.limb(k, c.body[k], 0xFFFFFF);
        int one = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.72F), two = AuraPainter.mix(c.vivid(), 0x101840, 0.10F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F);
        double half = N / 2.0;
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) {
            double u = (i + 0.5 - half) * CELL, v = (j + 0.5 - half) * CELL, r = Math.hypot(u, v);
            boolean edge = i == 0 || j == 0 || i == N - 1 || j == N - 1;
            double[] p = cloth(s, c, u, v, yaw);
            if (length(sub(p, s.eye())) < 0.65 || c.mine && c.t > COVER && c.t < DROP && r < 0.7) continue;
            double flip = span(after, 0.08 + 0.11 * r, 0.30 + 0.11 * r), left = 1 - span(after, 0.45 + 0.10 * r, 0.75 + 0.10 * r);
            if (left <= 0) { continue; }
            double e = CELL * 0.5;
            double[] ax = sub(cloth(s, c, u + e, v, yaw), cloth(s, c, u - e, v, yaw)), az = sub(cloth(s, c, u, v + e, yaw), cloth(s, c, u, v - e, yaw));
            double lx = length(ax), lz = length(az);
            if (lx < 1e-4 || lz < 1e-4) continue;
            double[] n = norm(cross(az, ax)), rx = norm(ax), rz = cross(rx, n);
            double[] m = axes(rx, n, rz, flip > 0 ? add(p, new double[] {0, 0.45 * Math.sin(Math.PI * flip), 0}, 1) : p);
            m = mul(m, mul(turn(flip * Math.PI, 0, 0), scale(lx / 4 * 1.06 * left, PX * 0.45, Math.max(0.3 * CELL, lz) / 4 * 1.06 * left)));
            s.bone(MODEL, edge ? "hem" : "tile", m, edge ? 0xFFFFFF : (i + j) % 2 == 0 ? one : two, shine, Math.min(1, 0.22 + 0.7 * Math.sin(Math.PI * flip) + (c.t < COVER ? 0.25 : 0)));
        }
        double[] here = {0, s.floor(0, 0), 0};
        if (c.t < COVER) flash(s, c, add(c.hand(s, 1), new double[] {0, 0.3, 0}, 1), c.mine ? 0.25 : 0.9, 0.2, 1, c.t);
        ring(s, here, 9, 0.9, 1.0, 0.26, 0xA8977F, 2, (c.t - COVER - 0.03) / 0.5);
        double shut = c.t - HOLD;
        if (shut >= 0) { // el hueco que deja
            flash(s, c, add(here, new double[] {0, 1.1, 0}, 1), 1.1, 0.7, 3, shut);
            if (shut < 0.4 && !c.mine) for (int k = 0; k < 3; k++) { double y = 1.8 - 0.75 * k; hoop(s, c, new double[] {0, here[1] + y * (1 - 0.6 * shut), 0}, 0.42 * (1 - shut / 0.4) + 0.05, 0.03, 1 - shut / 0.4); }
        }
        if (after < 0) return;
        ring(s, here, 12, 0.8, 2.6, 0.30, 0xA8977F, 4, after / 0.5);
        wave(s, c, here, 3.4, after);
        // Y los cuadros siguen por el suelo, más allá de la tela.
        for (int k = 0; k < 44; k++) {
            int key = c.seed + k * 17;
            double a = k * 2.399, d = 1.9 + 2.0 * AuraPainter.rnd(key, 1), on = span(after, 0.10 + 0.10 * d, 0.32 + 0.10 * d), left = 1 - span(after, 0.38 + 0.10 * d, 0.62 + 0.10 * d);
            double x = Math.round((Math.cos(a) * d) / 0.25) * 0.25, z = Math.round((Math.sin(a) * d) / 0.25) * 0.25;
            if (on <= 0 || left <= 0) continue;
            s.bone(MODEL, "tile", mul(move(x, s.floor(x, z) + 0.05 + 0.5 * Math.sin(Math.PI * on), z), mul(turn(on * Math.PI, yaw, 0), scale(CELL / 4 * left, PX * 0.45, CELL / 4 * left))), k % 2 == 0 ? one : two, shine, 0.35 + 0.6 * Math.sin(Math.PI * on));
        }
        for (int k = 0; k < 4; k++) flecks(s, c, add(here, new double[] {1.1 * Math.cos(k * 1.571), 0.2, 1.1 * Math.sin(k * 1.571)}, 1), 6, 70 + k * 9, (float) (1 - span(after, 0.4, GONE - DROP)), 1);
    }
}
