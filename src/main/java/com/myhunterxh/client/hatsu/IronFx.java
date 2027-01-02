package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Polvo de hierro. Limaduras que se aprietan y se erizan como alrededor de un imán. Las cuatro maneras son la misma mano y el mismo polvo: un brazo que se alarga con una mano demasiado grande que aprieta tres veces; púas que salen
 * del suelo de fuera adentro; placas que dan vueltas a su alrededor; y, hecha de arena, la mano entera que sale de la tierra y se cierra en un puño.
 */
public final class IronFx extends HatsuFx {

    static final String MODEL = "iron_dust";
    private static final int ARM = 0, SPIKES = 1, SHIELD = 2;
    static final int IRON = 0x9AA3B0, SAND = 0xE2CB92, SOOT = 0x4A4F57;
    /** Cuándo aprieta, lo que avisa antes de salir del suelo, y cuántas placas: como en el servidor (Iron). */
    static final double[] PRESS = {0.05, 0.65, 1.25};
    static final double WARN = 0.5;
    private static final int PLATES = 6;

    @Override public double ends(Cast c) { return c.mode == ARM ? c.lasts + 0.8 : c.mode == SPIKES ? WARN + 1.5 : c.lasts + 0.9; }
    @Override public boolean busy(Cast c) { return c.t < (c.mode == ARM ? c.lasts : 0.7); }
    @Override public boolean owns() { return false; }
    @Override public boolean parries() { return true; }
    @Override public double hands() { return 1.4; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.at() < 0.4 || (mode == ARM) == cue.at() > 0.6; }
    @Override public double shock(Cast c) {
        if (c.mode == ARM) { double ago = c.t - PRESS[pressed(c)]; return ago < 0 || c.struck == null || c.t > c.lasts ? 0 : 0.30 * Math.max(0, 1 - ago / 0.2); }
        return c.mode == SHIELD ? 0 : c.t < WARN ? 0.10 : 0.5 * Math.max(0, 1 - (c.t - WARN) / 0.35);
    }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.sand.break", 1.2F, 0.7F), new Cue(When.LOOSE, 0.05, "block.chain.place", 1.1F, 0.6F), new Cue(When.LOOSE, 0.5, "block.anvil.land", 0.35F, 1.3F), new Cue(When.LOOSE, 0.65, "block.chain.break", 1.1F, 0.7F), new Cue(When.LOOSE, 1.25, "block.anvil.land", 0.5F, 0.9F));

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        if (c.t < 0) { gathering(s, c); return; }
        if (c.mode == SHIELD) { shield(s, c); return; }
        if (c.struck == null) return;
        if (c.mode == ARM) arm(s, c);
        else if (c.mode == SPIKES) spikes(s, c);
        else fist(s, c);
    }

    private static int iron(Cast c) { return AuraPainter.mix(IRON, c.vivid(), 0.05F); }
    private static int sand(Cast c) { return AuraPainter.mix(SAND, c.vivid(), 0.08F); }
    private static int pressed(Cast c) { return c.t >= PRESS[2] ? 2 : c.t >= PRESS[1] ? 1 : 0; }

    /** Un grano suelto, que apunta hacia donde va. */
    private static void grain(Stage s, Cast c, double[] at, double[] way, double size, int tint) { if (size > 0.05) s.bone(MODEL, "grano", mul(facing(at, way, 0), scale(PX * size)), tint, c.vivid(), 0.04); }

    /** Limaduras que dan vueltas alrededor de un eje. {@code at}: el centro, {@code xy}: su plano. */
    private static void swarm(Stage s, Cast c, double[] at, double[][] xy, double r, double thick, int many, double fast, double size, int tint, int key) {
        for (int k = 0; k < many; k++) {
            double a = k * 2.39996 + c.t * fast * (0.8 + 0.4 * AuraPainter.rnd(c.seed + k, key)), l = r * (0.85 + 0.3 * AuraPainter.rnd(c.seed + k, key + 1)), h = thick * (AuraPainter.rnd(c.seed + k, key + 2) - 0.5);
            double[] out = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), along = add(scaled(xy[0], -Math.sin(a)), xy[1], Math.cos(a)), p = add(add(at, out, l), cross(xy[0], xy[1]), h);
            if (!c.mine || length(sub(p, s.eye())) > 0.8) grain(s, c, p, add(along, out, 0.35), size, tint);
        }
    }

    /** Cargando: el polvo acude a la mano, se aprieta en un puño y se eriza a tirones. */
    private static void gathering(Stage s, Cast c) {
        double[] hand = c.hand(s, 1);
        double near = c.mine ? 0.5 : 1, beat = 0.5 + 0.5 * Math.sin(c.since * 16);
        double[][] xy = sides(c.aim);
        s.bone(MODEL, "taco", mul(facing(add(hand, c.aim, 0.10 * near), c.aim, c.since * 2), scale(PX * near * (0.3 + 0.9 * c.charge) * (1 + 0.10 * beat * c.charge))), iron(c), c.vivid(), 0.3 * beat);
        swarm(s, c, hand, xy, (0.75 - 0.25 * c.charge) * near, 0.5 * near, 10 + (int) (16 * c.charge), 6, near * 0.9, iron(c), 3);
        for (int k = 0; k < 8; k++) { double u = (c.since * 1.4 + k / 8.0) % 1, a = k * 2.4; grain(s, c, lerp(new double[] {c.feet[0] + Math.cos(a) * 1.1, c.feet[1] + 0.1, c.feet[2] + Math.sin(a) * 1.1}, hand, u * u), new double[] {-Math.cos(a), 1, -Math.sin(a)}, near * (1 - 0.5 * u), iron(c)); }
    }

    /** La mano entera: la palma, los cuatro dedos y el pulgar. {@code m}: de sus píxeles a su sitio, con los dedos hacia -z; {@code shut}: lo que están cerrados, de 0 a 1. */
    private static void hand(Stage s, double[] m, double shut, int tint, int shine, double glow, double left) {
        s.bone(MODEL, "palma", mul(m, scale(0.4 + 0.6 * left)), tint, shine, glow);
        for (int k = 0; k < 5; k++) {
            boolean thumb = k == 4;
            double side = thumb ? -1 : 1, big = (thumb ? 0.85 : 1) * (0.4 + 0.6 * left), near = (0.55 - 0.95 * shut - 0.03 * k) * side, far = -(0.25 + 1.45 * shut) * side; // de abiertos hacia fuera a doblados sobre lo que cogen
            double[] first = mul(m, mul(thumb ? move(0.5, -6.0, -1.5) : move(-4.6 + 3.1 * k, 5.2, -1.6), turn(near, thumb ? 0 : 0.10 * (1.5 - k) * (1 - shut), 0))), next = mul(mul(first, move(0, 0, -8.8 * big)), turn(far, 0, 0));
            s.bone(MODEL, "dedo", mul(first, scale(big)), tint, shine, glow);
            s.bone(MODEL, "garra", mul(next, mul(turn(0, 0, thumb ? Math.PI : 0), scale(big))), tint, shine, glow);
        }
    }

    /** El brazo: se alarga, agarra y aprieta. A cada apretón se le clavan más limaduras, y una sacudida recorre el brazo. */
    private static void arm(Stage s, Cast c) {
        double end = c.t - c.lasts, left = 1 - span(end, 0, 0.35), go = smooth(c.t / 0.09);
        double[] from = c.hand(s, 1), chest = add(c.chest(), new double[] {0, c.mine ? -0.38 : 0, 0}, 1), way = norm(sub(chest, c.mine ? add(s.eye(), new double[] {0, -0.4, 0}, 1) : from));
        int n = pressed(c);
        double ago = c.t - PRESS[n], tight = c.t < PRESS[0] ? 0 : Math.exp(-ago * 6), squeeze = c.t < PRESS[0] ? 0.1 : 0.80 + 0.06 * n + 0.12 * tight - 0.16 * Math.pow(clamp(ago / 0.55), 6);
        double big = PX * (c.mine ? 1.25 : 1.75), grip = c.wide + 0.30;
        double[] wrist = lerp(from, add(chest, way, -grip), go);
        double[][] path = rope(from, add(wrist, way, -0.15), 0.25 - 0.15 * tight, 0.16 * (1 - go) + 0.05 * tight + 0.03, c.t * 0.5, 15);
        if (left > 0) {
            for (int i = 0; i + 1 < path.length; i++) { // el brazo, cada vez más gordo, y el apretón que lo recorre
                double u = (i + 0.5) / (path.length - 1), run = Math.exp(-Math.pow((u - span(ago, -0.12, 0.10)) * 5, 2)) * (ago < 0.15 ? 1 : 0), w = (0.75 + 0.95 * u) * (1 + 0.30 * run) * left;
                double[] d = sub(path[i + 1], path[i]), mid = lerp(path[i], path[i + 1], 0.5);
                if (c.mine) w *= clamp((length(sub(mid, s.eye())) - 0.5) / 3.5);
                if (w > 0.05) s.bone(MODEL, "taco", mul(facing(mid, d, i * 1.1 + 0.15 * Math.sin(c.t * 20 + i)), scale(PX * w, PX * w, length(d) * 1.2 / 8)), iron(c), c.vivid(), 0.45 * run);
            }
            // De canto: los cuatro dedos le rodean por un lado y el pulgar por el otro.
            hand(s, mul(facing(wrist, way, c.side * Math.PI / 2), scale(big)), end > 0 ? 0.9 - 0.85 * smooth(end / 0.15) : squeeze, iron(c), c.vivid(), 0.40 * tight, left);
            double[][] xy = sides(way);
            swarm(s, c, add(wrist, way, -0.5), xy, c.mine ? 0.5 : 0.75, 1.2, 16, 5, 1.2 * left, iron(c), 9);
        }
        if (c.t >= PRESS[0] && end < 0.7) for (int k = 0; k < 8 * (n + 1); k++) { // las que se le clavan y se le quedan
            double a = k * 2.4, h = 0.35 + 1.15 * AuraPainter.rnd(c.seed + k, 4);
            double[] out = {Math.sin(a), 0, Math.cos(a)}, p = {c.target[0] + out[0] * (c.wide + 0.14), c.target[1] + h * c.tall / 1.05, c.target[2] + out[2] * (c.wide + 0.14)};
            double born = k / 8 == n ? smooth(ago / 0.06) : 1;
            if (end <= 0) grain(s, c, add(p, out, 0.5 * (1 - born)), add(scaled(out, -1), new double[] {0, 0.5 * Math.sin(k), 0}, 1), 1.35, k % 3 == 0 ? iron(c) : SOOT);
        }
        if (c.t >= PRESS[0]) { flash(s, c, add(chest, way, -0.2), 0.75 + 0.18 * n, 0.5, 20 + n, ago); if (ago < 0.5 && end <= 0) NodeFistFx.round(s, c, add(chest, way, -0.1), sides(way), 0.6 + (0.7 + 0.2 * n) * smooth(ago / 0.3), 0.025, 0.9 * (1 - ago / 0.5)); }
        if (end > 0) { // se cae hecho polvo
            for (int i = 0; i + 1 < path.length; i += 2) rain(s, c, path[i], 3, 50 + i * 9, end, iron(c), SOOT);
            rain(s, c, wrist, 16, 400, end, iron(c), SOOT);
        }
    }

    /** Lo que se deshace: los granos caen y el polvo se queda un momento en el aire. */
    private static void rain(Stage s, Cast c, double[] at, int many, int key, double ago, int tint, int dust) {
        if (c.mine && length(sub(at, s.eye())) < 2.2) return;
        for (int k = 0; k < many; k++) {
            float r = AuraPainter.rnd(key + k, 1), a = 6.2832F * AuraPainter.rnd(key + k, 2);
            float[] f = Pieces.fall((float) at[1], 0.8F * r, (float) s.floor(at[0], at[2]) + 0.05F, (float) ago);
            grain(s, c, new double[] {at[0] + Math.cos(a) * (0.25 + 1.1 * r * f[1]), f[0], at[2] + Math.sin(a) * (0.25 + 1.1 * r * f[1])}, new double[] {Math.cos(a), -0.6, Math.sin(a)}, 1.2 * (1 - span(ago, 0.35, 0.75)), tint);
        }
        if (ago < 0.6 && many > 4) puff(s, add(at, new double[] {0, 0.1, 0}, 1), 0.28 + 0.3 * ago, dust, key, (int) (ago / 0.6 * FxPainter.PUFF_LIFE));
    }

    /** Las púas: el suelo avisa con el borde y montoncitos que tiemblan, y salen de golpe, primero las de fuera. Cada una en su sitio y con su altura de verdad. */
    private static void spikes(Stage s, Cast c) {
        double[] mid = c.struck;
        double r = c.reach, ago = c.t - WARN, left = 1 - span(ago, 0.75, 1.15);
        zone(s, c, mid[0], mid[2], r, (float) Math.min(smooth(c.t / 0.15), 1 - span(ago, 0.05, 0.4)));
        int many = 14;
        for (int i = 0; i < many; i++) {
            double turn = i * 2.4, far = r * Math.sqrt((i + 0.5) / many), high = Math.max(0.6, 1.8 - 0.3 * far), wait = 0.09 * (1 - far / r), x = mid[0] + Math.cos(turn) * far, z = mid[2] + Math.sin(turn) * far, up = snap((ago - wait) / 0.10);
            double warn = smooth(span(c.t, 0.05 + 0.15 * (1 - far / r), 0.40)), tall = ago < wait ? 0.22 * warn * (1 + 0.25 * Math.sin(c.t * 70 + i * 2)) : (0.22 + (high - 0.22) * up) * left;
            if (tall <= 0.02) continue;
            double[] foot = {x, s.floor(x, z) - 0.05, z}, lean = norm(new double[] {Math.cos(turn) * 0.26 * far / r, 1, Math.sin(turn) * 0.26 * far / r});
            double wide = PX * (ago < wait ? 1.3 : 1.0 + 0.25 * (1 - far / r)) * (0.4 + 0.6 * left);
            s.bone(MODEL, "pua", mul(facing(foot, lean, turn), scale(wide, wide, tall / 32)), iron(c), c.vivid(), 0.5 * Math.exp(-Math.max(0, ago - wait) * 7) * (ago > wait ? 1 : 0));
            if (ago > wait && ago < wait + 0.5) if (i % 3 == 0) puff(s, add(foot, new double[] {0, 0.15, 0}, 1), 0.24, SOOT, i, (int) ((ago - wait) / 0.5 * FxPainter.PUFF_LIFE));
            if (left < 1) rain(s, c, add(foot, new double[] {0, high * 0.6, 0}, 1), 3, 90 + i * 7, ago - 0.75, iron(c), SOOT);
        }
        double[][] flat = {{1, 0, 0}, {0, 0, 1}};
        if (ago < 0.1) for (int k = 0; k < 26; k++) { // el polvo que corre por el suelo desde sus pies y da la vuelta al corro
            double u = clamp(c.t / 0.22 - 0.3 * AuraPainter.rnd(c.seed + k, 1)), a = k * 2.4 + c.t * 9, l = r * (0.55 + 0.45 * AuraPainter.rnd(c.seed + k, 2));
            double[] to = {mid[0] + Math.cos(a) * l, 0, mid[2] + Math.sin(a) * l}, p = lerp(new double[] {c.feet[0], 0, c.feet[2]}, to, u);
            p[1] = s.floor(p[0], p[2]) + 0.08 + 0.12 * Math.abs(Math.sin(a * 3));
            grain(s, c, p, u < 1 ? sub(to, p) : new double[] {-Math.sin(a), 0.2, Math.cos(a)}, 1.3, iron(c));
        }
        if (ago >= 0) { wave(s, c, mid, r, ago); if (left > 0.3) swarm(s, c, add(mid, new double[] {0, 0.9, 0}, 1), flat, r * 0.7, 1.3, 18, 4, 1.1 * left, iron(c), 15); }
    }

    /** El escudo: el polvo sube en espiral y se cuaja en seis placas que dan vueltas; al final, salen despedidas. */
    private static void shield(Stage s, Cast c) {
        double end = c.t - c.lasts;
        double[] mid = add(c.feet, new double[] {0, 1.0, 0}, 1);
        double[][] flat = {{1, 0, 0}, {0, 0, 1}};
        for (int k = 0; k < PLATES; k++) {
            double come = snap(span(c.t, 0.06 * k, 0.06 * k + 0.25)), a = k * 6.2832 / PLATES + Math.min(c.t, c.lasts) * 1.7, r = 1.15 + 0.9 * (1 - come), h = 0.10 * Math.sin(c.t * 2.3 + k * 2) + (k % 2 == 0 ? 0.14 : -0.14);
            double[] out = {Math.sin(a), 0, Math.cos(a)}, at = add(mid, new double[] {out[0] * r, h, out[2] * r}, 1);
            if (c.mine) { double ahead = dot(out, norm(new double[] {s.ahead()[0], 0, s.ahead()[2]})); at[1] -= 0.55 * smooth((ahead - 0.1) / 0.6); } // por delante pasan por debajo de la mira
            double jump = 0;
            for (double[] b : c.bites) if (k == plate(c, b)) { // salta a ponerse delante de lo que viene, y vuelve
                double ago = c.t - b[3], go = ago < 0 ? 0 : ago < 0.05 ? ago / 0.05 : Math.exp(-(ago - 0.05) * 7);
                double[] to = sub(new double[] {b[0], b[1], b[2]}, mid);
                if (go < 0.03) continue;
                at = lerp(at, add(mid, norm(to), Math.min(1.9, Math.max(1.2, length(to) - 0.15))), go * (c.mine ? 0.6 : 1));
                out = norm(lerp(out, norm(to), go));
                jump = Math.max(jump, go);
            }
            if (end > 0) { shard(s, c, MODEL, "placa", at, new float[] {(float) (out[0] * 4), 2.2F, (float) (out[2] * 4)}, 1.0, (float) end, (float) (1 - span(end, 0.35, 0.8)), iron(c), c.vivid()); continue; }
            if (come <= 0) continue;
            s.bone(MODEL, "placa", mul(facing(at, out, 0.10 * Math.sin(c.t * 1.9 + k)), mul(turn(-0.12, 0, 0), scale(PX * come))), iron(c), c.vivid(), 0.08 + 0.06 * Math.sin(c.t * 5 + k) + 0.7 * jump);
            if (c.t < 0.06 * k + 0.5) flash(s, c, at, 0.35, 0.1, 30 + k, c.t - 0.06 * k - 0.16);
        }
        for (int k = 0; k < c.bites.length; k++) stopped(s, c, mid, c.bites[k], k);
        double left = 1 - span(end, 0, 0.3), up = smooth(c.t / 0.35);
        if (left > 0) {
            swarm(s, c, add(mid, new double[] {0, -0.15, 0}, 1), flat, 1.15, 1.1 * up, 22, 3.2, 1.0 * left, iron(c), 21);
            swarm(s, c, add(c.feet, new double[] {0, 0.12, 0}, 1), flat, 0.9 + 0.6 * (1 - up), 0.15, 16, 5, 0.9 * left, iron(c), 31);
        }
        if (end > 0) { wave(s, c, c.feet, 2, end); rain(s, c, mid, 14, 700, end, iron(c), SOOT); }
    }

    /** La placa que estaba más cerca de donde venía el disparo. */
    private static int plate(Cast c, double[] b) {
        int best = 0;
        double near = -2, turn = Math.min(b[3], c.lasts) * 1.7, to = Math.atan2(b[0] - c.feet[0], b[2] - c.feet[2]);
        for (int k = 0; k < PLATES; k++) { double d = Math.cos(k * 6.2832 / PLATES + turn - to); if (d > near) { near = d; best = k; } }
        return best;
    }

    /** Donde ha parado algo: una lengua de limaduras llega hasta allí, el golpe suena a chapa y las chispas caen. */
    private static void stopped(Stage s, Cast c, double[] mid, double[] b, int key) {
        double ago = c.t - b[3], left = 1 - span(ago, 0.16, 0.50);
        if (ago < 0 || left <= 0) return;
        double[] at = {b[0], b[1], b[2]}, out = norm(sub(at, mid));
        if (c.mine && length(sub(at, s.eye())) < 1.5) at = add(at, out, 1.5);
        double[][] face = sides(out);
        flash(s, c, at, c.mine ? 0.32 : 0.52, 0.3, 120 + key, ago);
        NodeFistFx.round(s, c, at, face, 0.15 + 0.45 * smooth(ago / 0.25), 0.032, left);
        double far = Math.max(0, length(sub(at, mid)) - 1.1);
        for (int k = 0; k < 18; k++) {
            double u = AuraPainter.rnd(c.seed + key * 5 + k, 31), a = k * 2.4 + c.t * 8, r = (0.10 + 0.34 * u) * (1 + 1.5 * (1 - left));
            double[] p = add(add(add(at, out, -far * (1 - u) * clamp(ago / 0.04) - 0.1), face[0], Math.cos(a) * r), face[1], Math.sin(a) * r);
            if (!c.mine || length(sub(p, s.eye())) > 1.2) grain(s, c, p, add(out, face[0], Math.cos(a)), 1.5 * left, k % 3 == 0 ? SOOT : iron(c));
        }
        for (int k = 0; k < 7; k++) { // chispas de chapa contra chapa
            double a = k * 0.8976 + key, go = 1 - Math.pow(1 - clamp(ago / 0.35), 2);
            double[] way = norm(add(add(scaled(face[0], Math.cos(a)), face[1], Math.sin(a)), out, 0.45)), p = add(add(at, way, 0.12 + 0.75 * go), new double[] {0, -1.4 * ago * ago, 0}, 1);
            streak(s, p, add(p, way, 0.30 * left), 0.024, k % 2 == 0 ? 0xFFFFFF : 0xFFD9A0, left);
        }
    }

    /** La mano de arena: el suelo se hunde en remolino, los cinco dedos salen del borde y se cierran en un puño, y lo que hay dentro no sale. */
    private static void fist(Stage s, Cast c) {
        double[] mid = {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]};
        double r = c.reach, ago = c.t - WARN, end = c.t - c.lasts, left = 1 - span(end, 0.10, 0.60), rise = smooth(ago / 0.16), shut = smooth(span(ago, 0.05, 0.28)), tremble = ago > 0.28 && end < 0 ? 0.015 * Math.sin(c.t * 34) : 0;
        Cast dry = c.dyed(SAND);
        spiral(s, dry, mid[0], mid[2], r, c.t * 1.4, Math.min(1, c.t / 0.35), 0.85 * left);
        zone(s, c, mid[0], mid[2], r, (float) (smooth(c.t / 0.15) * left));
        for (int k = 0; k < 18; k++) { // la arena corre hacia el centro antes, y da vueltas por dentro después
            double a = k * 0.349 + c.t * 3.2, u = (c.t * 1.6 + k * 0.137) % 1, l = ago < 0 ? r * (1.05 - 0.5 * u) : r * (0.45 + 0.35 * AuraPainter.rnd(c.seed + k, 1));
            double[] p = {mid[0] + Math.cos(a) * l, mid[1] + 0.20 + (ago < 0 ? 0 : 0.9 * AuraPainter.rnd(c.seed + k, 2)), mid[2] + Math.sin(a) * l};
            if (left > 0.4) puff(s, p, 0.30, SAND, k, (int) (u * FxPainter.PUFF_LIFE));
            if (left > 0.1) grain(s, c, add(p, new double[] {0, 0.15 * Math.sin(k + c.t * 6), 0}, 1), new double[] {-Math.sin(a), 0.2, Math.cos(a)}, 1.3 * left, k % 4 == 0 ? iron(c) : sand(c));
        }
        if (ago <= 0) { for (int k = 0; k < 5; k++) { double[] foot = root(mid, r, k); s.bone(MODEL, "taco", mul(facing(add(foot, new double[] {0, -0.15 + 0.03 * Math.sin(c.t * 60 + k), 0}, 1), new double[] {0, 1, 0}, k), scale(PX * 2.2 * smooth(c.t / 0.45))), sand(c), c.vivid(), 0.1); } return; }
        if (left <= 0) { if (end < 0.9) dust(s, c, mid, r * 1.1, 18, SAND, end - 0.2, 0.6); return; }
        for (int k = 0; k < 5; k++) { // tres tramos por dedo: de tumbados hacia fuera a cerrados sobre el centro
            double[] foot = root(mid, r, k), in = norm(new double[] {mid[0] - foot[0], 0, mid[2] - foot[2]});
            double big = (k == 4 ? 2.7 : 3.1) * (0.45 + 0.55 * left), lean = -0.45 + 0.60 * shut + tremble * (k % 2 == 0 ? 1 : -1), bend = 0.10 + 0.72 * shut, sink = -0.35 - 1.6 * (1 - rise) - 1.2 * (1 - left);
            double[] at = add(foot, new double[] {0, sink, 0}, 1);
            for (int j = 0; j < 3; j++) {
                double a = lean + bend * j;
                double[] way = norm(add(scaled(in, Math.sin(a)), new double[] {0, 1, 0}, Math.cos(a)));
                double w = big * (1 - 0.13 * j);
                // El lomo del dedo, hacia fuera.
                double[] back = norm(add(scaled(in, -Math.cos(a)), new double[] {0, 1, 0}, Math.sin(a)));
                s.bone(MODEL, j < 2 ? "dedo" : "garra", mul(rim(at, norm(cross(way, back)), way), scale(PX * w * 1.25, PX * w * 1.25, PX * w)), j < 2 ? sand(c) : AuraPainter.mix(sand(c), iron(c), 0.55F), c.vivid(), 0.06 + 0.35 * Math.exp(-ago * 6));
                at = add(at, way, PX * w * (j < 2 ? 8.6 : 12));
            }
            if (ago < 0.5) ring(s, foot, 4, 0.2, 0.9, 0.36, SAND, k * 3, ago / 0.5);
            if (end > 0.1) rain(s, c, add(foot, new double[] {in[0] * 0.6, 1.5, in[2] * 0.6}, 1), 7, 900 + k * 11, end - 0.1, sand(c), SAND);
            else if (AuraPainter.rnd(c.beat, k) > 0.5) puff(s, add(foot, new double[] {in[0] * 0.8, 1.4, in[2] * 0.8}, 1), 0.16, SAND, k + c.beat, c.beat % 4); // se le va cayendo arena
        }
        wave(s, c, mid, r * 1.15, ago);
        flash(s, c, add(mid, new double[] {0, 2.4, 0}, 1), 1.0, 0.3, 44, ago - 0.28);
    }

    /** De dónde sale cada dedo: cuatro juntos por el fondo y el pulgar enfrente. */
    private static double[] root(double[] mid, double r, int k) {
        double a = k == 4 ? Math.PI : -1.15 + 0.77 * k;
        return new double[] {mid[0] + Math.sin(a) * r * 0.86, mid[1], mid[2] + Math.cos(a) * r * 0.86};
    }
}
