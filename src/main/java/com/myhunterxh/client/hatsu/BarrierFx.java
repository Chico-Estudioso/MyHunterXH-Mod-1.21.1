package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Barrera de Nen. Lanzar: dos palmas y, a tu espalda, el suelo se raja a lo ancho. Golpear: las placas suben de los lados al centro y encajan como escamas; al cerrarse la última corre una luz por
 * todas y el muro echa su cresta. Dura: seis escamas pequeñas te rodean y se te pegan al cuerpo. Desaparecer: tiembla, se agrieta y se cae a trozos.
 */
public final class BarrierFx extends HatsuFx {

    static final String MODEL = "nen_barrier";
    /** El muro de verdad: cinco bloques por tres, a dos por detrás. */
    static final int ACROSS = 2, ROWS = 3;
    static final double FAR = 2, SHUT = 0.44, FADE = 0.9;

    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.rooted_dirt.break", 1.0F, 0.6F), new Cue(When.LOOSE, 0.08, "block.amethyst_cluster.place", 1.0F, 0.6F), new Cue(When.LOOSE, 0.20, "block.amethyst_cluster.place", 1.0F, 0.8F),
            new Cue(When.LOOSE, 0.32, "block.amethyst_cluster.place", 1.0F, 1.0F), new Cue(When.LOOSE, SHUT, "block.iron_door.close", 0.9F, 0.8F), new Cue(When.LOOSE, SHUT + 0.03, "block.amethyst_block.chime", 1.2F, 0.8F));

    @Override public double shock(Cast c) { return c.t < SHUT ? 0 : 0.2 * Math.max(0, 1 - (c.t - SHUT) / 0.25); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.26), c.focus(-1, 0.26)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        int tint = AuraPainter.mix(0xD8E4DA, c.rgb, 0.42F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        double gone = c.t - c.lasts, warn = span(c.t, c.lasts - 1.1, c.lasts);
        // En las arenas no hay muro: lo dice el servidor.
        if (c.struck != null || !c.alive) {
            double[] mid = c.struck != null && c.alive ? c.struck : new double[] {0, 0, -FAR};
            double floor = s.floor(mid[0], mid[2]), quiver = 0.02 * warn * Math.sin(c.t * 70);
            if (gone < 0) for (int k = -4; k < 4; k++) curtain(s, c, new double[] {mid[0] + k * 0.66, floor + 0.03, mid[2]}, new double[] {mid[0] + (k + 1) * 0.66, floor + 0.03, mid[2]}, 1.3, k + 9, (float) (1 - span(c.t, 0.05, 0.55)));
            cracks(s, c, mid[0], mid[2], 7, 4, (float) span(c.t, 0, 0.25), (float) (0.4 + 0.6 * Math.exp(-c.t * 2)), 1 - span(gone, 0, 0.6));
            for (int w = -ACROSS; w <= ACROSS; w++) for (int h = 0; h < ROWS; h++) {
                double when = 0.07 * (ACROSS - Math.abs(w)) + 0.075 * h, up = span(c.t, when, when + 0.17);
                if (up <= 0) continue;
                double lit = Math.exp(-Math.pow((c.t - SHUT - 0.07 * Math.hypot(w, h - 1)) * 9, 2)), drop = 1 - Math.pow(1 - up, 2);
                for (int face = -1; face < 2; face += 2) {
                    double[] p = {mid[0] + w, floor + h + 0.5 - (h + 1.6) * (1 - snap(drop)), mid[2] + face * (0.53 + 0.04 * (h % 2)) + quiver * ((w + h) % 2 * 2 - 1)};
                    plate(s, c, p, new double[] {0, 0.10, face}, 1.0, w * 7 + h * 31 + face, gone, tint, shine, Math.min(1, 0.22 + lit + 0.6 * warn * AuraPainter.rnd(w * 5 + h, c.beat)));
                    if (h == ROWS - 1 && c.t > SHUT - 0.04) {
                        double grow = snap(span(c.t, SHUT - 0.04 + 0.03 * Math.abs(w), SHUT + 0.10 + 0.03 * Math.abs(w))) * (1 - span(gone, 0, 0.25));
                        if (grow > 0) s.bone(MODEL, "crest", mul(facing(new double[] {mid[0] + w, floor + ROWS + 0.12, mid[2] + face * 0.30}, new double[] {0, 0, face}, 0), scale(PX * grow, PX * grow * (w == 0 ? 1.5 : Math.abs(w) == 1 ? 1.2 : 0.95), PX * grow)), tint, shine, 0.6 + 0.4 * lit);
                    }
                }
                if (up < 1) puff(s, new double[] {mid[0] + w, floor + 0.2, mid[2] - 0.7}, 0.38, 0x9A8C78, w * 3 + h, (int) (up * 6));
            }
            if (c.t > SHUT) {
                flash(s, c, new double[] {mid[0], floor + 1.6, mid[2] - 0.6}, 1.7, 0.6, 3, c.t - SHUT);
                ring(s, new double[] {mid[0], floor, mid[2]}, 14, 1.6, 1.4, 0.34, 0x9A8C78, 2, (c.t - SHUT) / 0.6);
                if (c.t < SHUT + 0.5) wave(s, c, new double[] {mid[0], floor + 1.5, mid[2] - 0.75}, new double[] {3.6, 0, 0}, new double[] {0, 3.6, 0}, c.t - SHUT, 0.8);
            }
            if (warn > 0 && gone < 0) for (int k = 0; k < 3; k++) { // se agrieta
                double x = mid[0] - 2 + 2 * k, y = floor + 0.4 + 0.7 * k;
                bolt(s, c, new double[] {x - 0.6, y + 0.9, mid[2] - 0.80}, new double[] {x + 0.8 * warn, y - 0.2, mid[2] - 0.80}, 0.45 * warn, k, 0);
            }
        }
        // Las que se quedan contigo.
        double ring = span(c.t, 0.30, 0.62), settle = smooth(span(c.t, 1.1, 1.6)), off = 1 - span(gone, -0.1, 0.4);
        if (c.mine) off *= 1 - span(c.t, 1.6, 2.2); // a ti solo te pasan por delante al salir: no estorban para apuntar
        if (ring <= 0 || off <= 0) return;
        for (int k = 0; k < 6; k++) {
            double a = k * 1.0472 + c.t * (2.6 - 1.7 * settle), r = c.mine ? 1.35 : 0.98 - 0.20 * settle, y = 1.02 + 0.10 * Math.sin(c.t * 2 + k * 2) + (k % 2 == 0 ? 0.16 : -0.16);
            double[] way = {Math.sin(a), 0.10, Math.cos(a)}, p = {c.feet[0] + way[0] * r, c.feet[1] + y * snap(ring), c.feet[2] + way[2] * r};
            s.bone(MODEL, "plate", mul(facing(p, way, 0), scale(PX * 0.46 * snap(ring) * off)), tint, shine, 0.35 + 0.35 * Math.max(0, Math.sin(c.t * 3 - k)));
        }
    }

    /** Una placa, o sus trozos cuando se cae. */
    private static void plate(Stage s, Cast c, double[] at, double[] ahead, double size, int key, double gone, int tint, int shine, double glow) {
        double wait = 0.22 * AuraPainter.rnd(key, 2), ago = gone - wait;
        if (ago < 0) {
            s.bone(MODEL, "plate", mul(facing(at, ahead, 0), scale(size / 16)), tint, shine, glow);
            return;
        }
        double left = 1 - span(ago, 0.30, 0.66);
        float[] f = fall((float) at[1], 1.2F, (float) s.floor(at[0], at[2]) + 0.15F, (float) ago);
        double[] p = {at[0] + (AuraPainter.rnd(key, 3) - 0.5) * 1.6 * f[1], f[0], at[2] + ahead[2] * (0.6 + 1.4 * AuraPainter.rnd(key, 4)) * f[1]};
        double spin = f[1] * (4 * AuraPainter.rnd(key, 5) - 2);
        if (left > 0) s.bone(MODEL, "plate", mul(mul(facing(p, ahead, spin), turn(spin * 2, 0, 0)), scale(size / 16 * (0.25 + 0.55 * left))), tint, shine, 1 - 0.5 * left);
        if (left < 1) flecks(s, c, p, 3, key, (float) left, 1);
    }
}
