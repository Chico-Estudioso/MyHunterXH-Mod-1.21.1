package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Los Espejismos: todo está hecho de espejo roto. El suelo se raja como una luna, los trozos se vencen y caen a un pozo que no existe, hondo de verdad se mire desde donde se mire; cuando se acaba la mentira, los trozos vuelven volando y encajan.
 * Los tres como él salen de un espejo que estalla: a los cuatro sitios llega lo mismo, y no se sabe cuál es el de verdad. Y a quien cree que se muere se le planta detrás un espejo en el que ya ha caído, con el corazón partiéndose delante.
 */
public final class MiragesFx extends HatsuFx {

    static final String MODEL = "mirages";
    private static final int TWINS = 1, DOOM = 2;
    /** Cuándo se raja el suelo del todo, cuándo ha caído y lo que tarda en volver. */
    static final double CRACK = 0.24, GONE = 0.80, MEND = 0.55;
    /** El espejo de los cuatro: cuándo estalla, cuándo llega cada trozo y cuándo se deshacen las figuras. */
    private static final double POP = 0.16, LAND = 0.52, CLEAR = 0.95;
    private static final int GLASS = 0xE9DCFF, SECTORS = 48, RINGS = 16;

    @Override public double ends(Cast c) { return c.lasts + (c.mode == TWINS ? 0.9 : c.mode == DOOM ? 1.1 : MEND + 0.35); }
    @Override public boolean busy(Cast c) { return c.t < (c.mode == TWINS ? CLEAR : 0.6); }
    @Override public boolean stays() { return true; }
    @Override public boolean loses() { return true; }
    /** Sale del espejo como los otros tres: hasta que están hechos los cuatro, no hay ninguno. */
    @Override public boolean hides(Cast c) { return c.mode == TWINS && c.t < LAND; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.at() < 0.3 || mode == 0; }
    @Override public double shock(Cast c) { return c.mode == 0 && c.t > CRACK ? 0.25 * Math.max(0, 1 - (c.t - CRACK) / 0.5) : 0; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.glass.hit", 1.4F, 0.6F), new Cue(When.LOOSE, 0.12, "block.glass.break", 1.2F, 0.7F), new Cue(When.LOOSE, CRACK, "block.amethyst_block.chime", 1.4F, 0.6F), new Cue(When.LOOSE, 0.45, "block.glass.break", 0.8F, 0.5F), new Cue(When.LOOSE, 0.7, "block.portal.trigger", 0.15F, 0.6F));

    @Override public Look aura(Cast c) { return c.mode == TWINS ? new Look(c.feet, c.t < LAND ? AuraPainter.Shape.NONE : c.stance, 0) : c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.25 * (1 - c.t)), c.focus(-1, 0.25 * (1 - c.t))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        int glass = AuraPainter.mix(GLASS, c.vivid(), 0.20F);
        if (c.mode == TWINS) twins(s, c, glass);
        else if (c.mode == DOOM) { if (c.target != null) doom(s, c, glass); }
        else pit(s, c, glass);
    }

    private static String piece(int k) { return "trozo_" + Math.floorMod(k, 8); }

    // ── El pozo que no existe ────────────────────────────────────────────────

    /** Por dónde va el borde roto, de un lado a otro: a picos. */
    private static double rim(Cast c, double a) {
        double u = ((a / 6.2832) % 1 + 1) % 1 * 18;
        int i = (int) u;
        double p = AuraPainter.rnd(c.seed + i, 61), q = AuraPainter.rnd(c.seed + (i + 1) % 18, 61);
        return c.reach * (0.84 + 0.15 * (p + (q - p) * (u - i)));
    }

    private static void pit(Stage s, Cast c, int glass) {
        double[] mid = c.struck != null ? c.struck : new double[] {0, 0, 4};
        double y = s.floor(mid[0], mid[2]), over = c.t - c.lasts, shut = span(over, 0, MEND);
        if (Math.abs(y - mid[1]) > 2.5) y = mid[1];
        double[] at = {mid[0], y, mid[2]};
        // El suelo se raja como una luna: rayas rectas desde el centro y, entre ellas, cuerdas.
        double lines = span(c.t, 0, CRACK), left = Math.max(1 - span(c.t, CRACK, GONE), 0) + Math.sin(Math.PI * span(over, MEND * 0.6, MEND + 0.3));
        if (left > 0.02) for (int k = 0; k < 14; k++) {
            double a = k * 0.4488 + 0.25 * (AuraPainter.rnd(c.seed + k, 62) - 0.5), b = (k + 1) * 0.4488 + 0.25 * (AuraPainter.rnd(c.seed + (k + 1) % 14, 62) - 0.5);
            line(s, at, a, 0.1, a, rim(c, a) * lines, 0.045, c.pale(), left);
            for (int n = 0; n < 3; n++) { double r = c.reach * (0.25 + 0.27 * n) * (0.9 + 0.2 * AuraPainter.rnd(c.seed + k * 3 + n, 63)), q = c.reach * (0.25 + 0.27 * n) * (0.9 + 0.2 * AuraPainter.rnd(c.seed + (k + 1) % 14 * 3 + n, 63)); if (r < c.reach * lines) line(s, at, a, r, b, q, 0.03, c.vivid(), left * 0.9); }
        }
        if (c.t < 0.4) flash(s, c, add(at, new double[] {0, 0.4, 0}, 1), 1.6, 0.4, 1, c.t);
        double open = smooth(span(c.t, CRACK, GONE - 0.15)) * (1 - smooth(shut));
        if (open > 0) hollow(s, c, at, open);
        // Los trozos que se vencen y caen. Al final, los mismos, al revés.
        for (int k = 0; k < 30; k++) {
            double a = k * 2.399, r = c.reach * 0.86 * Math.sqrt((k + 0.5) / 30), wait = CRACK + 0.30 * (1 - r / c.reach) * 0.6 + 0.16 * AuraPainter.rnd(k, 1);
            double down = over < 0 ? Math.max(0, c.t - wait) : Math.max(0, 0.62 * (1 - span(over, 0.10 * AuraPainter.rnd(k, 2), MEND))), deep = 11 * down * down;
            if (c.t < CRACK * 0.5 || deep > 9 || over > MEND + 0.05) continue;
            piece(s, c, at, a, r, deep, down, k, glass, 1.75);
        }
        if (over > MEND - 0.05) { flash(s, c, add(at, new double[] {0, 0.3, 0}, 1), 1.8, 0.4, 5, over - MEND + 0.05); wave(s, c, at, c.reach, over - MEND + 0.05); }
        // El borde: picos de espejo que se quedan de pie, temblando, y un hilo de luz.
        double stand = snap(span(c.t, CRACK + 0.05, GONE)) * (1 - span(over, MEND * 0.5, MEND));
        if (stand <= 0.02) return;
        for (int k = 0; k < 18; k++) {
            double a = (k + 0.5) * 0.3491, r = rim(c, a) + 0.12, x = at[0] + Math.cos(a) * r, z = at[2] + Math.sin(a) * r, big = 0.9 + 0.55 * AuraPainter.rnd(k, 3);
            s.bone(MODEL, piece(k * 3), mul(mul(facing(new double[] {x, y + 0.16 * big * stand, z}, new double[] {-Math.cos(a), 0, -Math.sin(a)}, 0), turn(-0.55 - 0.05 * Math.sin(c.t * 2 + k), 0.4 * Math.sin(k * 5), k * 1.3)), scale(PX * big * stand)), glass, 0xFFFFFF, 0.45);
        }
        for (int k = 0; k < 54; k++) { double a = k * 6.2832 / 54, b = (k + 1) * 6.2832 / 54; line(s, at, a, rim(c, a), b, rim(c, b), 0.05, c.pale(), 0.9 * open * (0.75 + 0.25 * Math.sin(c.t * 3 + k))); }
    }

    private static void line(Stage s, double[] at, double a, double r, double b, double q, double w, int rgb, double alpha) {
        double[] p = {at[0] + Math.cos(a) * r, at[1] + 0.05, at[2] + Math.sin(a) * r}, e = {at[0] + Math.cos(b) * q, at[1] + 0.05, at[2] + Math.sin(b) * q}, n = scaled(norm(cross(sub(e, p), new double[] {0, 1, 0})), w);
        s.glow(new double[][] {add(p, n, 1), add(e, n, 1), add(e, n, -1), add(p, n, -1)}, plain(rgb), 0xFFFFFF, alpha);
    }

    /** El hueco: cada casilla del suelo enseña lo que se vería mirando por ella a un pozo de verdad. Así es hondo desde cualquier lado, sin tocar un bloque. */
    private static void hollow(Stage s, Cast c, double[] at, double open) {
        double[] eye = sub(s.eye(), at);
        double tall = Math.max(0.3, eye[1]), wide = c.reach * 0.93;
        for (int k = 0; k < SECTORS; k++) for (int j = 0; j < RINGS; j++) {
            double a = k * 6.2832 / SECTORS, b = (k + 1) * 6.2832 / SECTORS, m = (a + b) / 2, v0 = j / (double) RINGS * open, v1 = (j + 1) / (double) RINGS * open;
            double x = Math.cos(m) * rim(c, m) * (v0 + v1) / 2, z = Math.sin(m) * rim(c, m) * (v0 + v1) / 2, dx = x - eye[0], dz = z - eye[2];
            // Desde ahí, siguiendo la mirada, cuánto falta para la pared del fondo.
            double qa = dx * dx + dz * dz, qb = 2 * (x * dx + z * dz), qc = x * x + z * z - wide * wide, root = Math.max(0, qb * qb - 4 * qa * qc), far = qa < 1e-6 ? 9 : (-qb + Math.sqrt(root)) / (2 * qa), deep = far * tall;
            double way = Math.atan2(z + dz * far, x + dx * far);
            s.glow(new double[][] {spot(c, at, a, v1), spot(c, at, b, v1), spot(c, at, b, v0), spot(c, at, a, v0)}, plain(wall(c, deep, way)), 0xFFFFFF, 1);
        }
    }

    /** La pared a esa hondura: el corte del suelo, a capas, para que se lea que es un hoyo y no un disco; y por debajo, lo que no existe. */
    private static int wall(Cast c, double deep, double way) {
        int side = (int) Math.floor(way * 9), row = (int) (deep * 2.2);
        double grain = AuraPainter.rnd(side + (row % 2) * 31, row + 65), wavy = deep + 0.22 * AuraPainter.rnd((int) Math.floor(way * 5), 64);
        int rock = wavy < 0.34 ? 0x5D8C36 : wavy < 1.25 ? 0x7A5639 : wavy < 2.6 ? 0x6F6D74 : AuraPainter.mix(c.vivid(), 0x2A1248, 0.55F);
        double lit = Math.max(0, 1 - deep / 6.0) * (0.72 + 0.34 * grain);
        if (deep > 4.2 && grain > 0.93) return AuraPainter.mix(c.pale(), 0x07030D, (float) (0.25 + 0.5 * Math.abs(Math.sin(c.t * 2 + side)))); // algo brilla en el fondo
        return AuraPainter.mix(0x07030D, rock, Math.round(Math.min(1, lit) * 14) / 14F);
    }

    private static double[] spot(Cast c, double[] at, double a, double v) { return new double[] {at[0] + Math.cos(a) * rim(c, a) * v, at[1] + 0.03, at[2] + Math.sin(a) * rim(c, a) * v}; }

    /** Un trozo del suelo. Mientras cae por dentro del pozo se dibuja encima del suelo, más pequeño y corrido, donde se le vería. */
    private static void piece(Stage s, Cast c, double[] at, double a, double r, double deep, double down, int k, int glass, double big) {
        double[] eye = s.eye(), real = {at[0] + Math.cos(a) * r, at[1] + 0.06 - deep, at[2] + Math.sin(a) * r};
        double near = deep <= 0 ? 1 : (eye[1] - at[1] - 0.06) / Math.max(0.1, eye[1] - real[1]);
        if (near <= 0.05 || near > 1) return;
        double[] p = lerp(eye, real, near);
        if (Math.hypot(p[0] - at[0], p[2] - at[2]) > rim(c, Math.atan2(p[2] - at[2], p[0] - at[0])) * 0.97) return; // lo tapa el borde de este lado
        double tip = Math.min(1.25, down * 3.4);
        s.bone(MODEL, piece(k), mul(mul(move(p), turn(Math.PI / 2 - Math.sin(a) * tip, 0, 0)), mul(turn(0, Math.cos(a) * tip, k * 1.7 + down * 2), scale(PX * big * near))), AuraPainter.mix(glass, 0x14081F, (float) Math.min(0.8, deep / 8)), 0xFFFFFF, 0.45 * near);
    }

    // ── Tres como tú ─────────────────────────────────────────────────────────

    private static void twins(Stage s, Cast c, int glass) {
        double over = c.t - c.lasts;
        List<double[]> four = new java.util.ArrayList<>();
        if (c.target != null) four.add(c.target);
        for (double[] o : c.others) four.add(new double[] {o[0], s.floor(o[0], o[2]), o[2]});
        four.add(c.feet.clone());
        double[] mid = {0, 0, 0};
        for (double[] p : four) mid = add(mid, p, 1.0 / four.size());
        // El espejo, entero y de pie en medio de los cuatro: un fogonazo, y estalla.
        if (c.t < POP + 0.3) flash(s, c, add(mid, new double[] {0, 1.1, 0}, 1), 2.2, 0.5, 3, c.t - POP);
        for (int f = 0; f < four.size(); f++) {
            double[] feet = four.get(f);
            boolean own = c.mine && f == four.size() - 1;
            for (int k = 0; k < 13; k++) { // cada trozo sale del espejo y acaba en su sitio de la figura
                double wait = POP + 0.10 * AuraPainter.rnd(k + f * 13, 1), go = smooth(span(c.t, wait, LAND + 0.08 * AuraPainter.rnd(k, 2))), come = snap(span(c.t, 0, 0.10)), off = span(c.t, CLEAR - 0.25, CLEAR);
                if (off >= 1 || own && go > 0.6) continue;
                double a = k * 2.399, sx = PART[k][0], sy = PART[k][1];
                double[] side = norm(new double[] {-(feet[2] - mid[2]), 0, feet[0] - mid[0]});
                if (length(side) < 0.5) side = new double[] {1, 0, 0};
                double[] from = add(add(mid, side, sx * 1.1 + 0.05 * f), new double[] {0, 0.25 + sy * 0.95, 0}, 1), to = add(add(feet, side, sx), new double[] {0, sy, 0}, 1), at = lerp(from, to, go);
                at[1] += 0.9 * Math.sin(Math.PI * go) * (0.5 + AuraPainter.rnd(k, 3));
                double spin = Math.sin(Math.PI * go) * 7;
                double[] face = norm(new double[] {-side[2], 0, side[0]});
                s.bone(MODEL, piece(k + f), mul(mul(facing(at, face, 0), turn(spin, spin * 0.7 + a * (1 - go), 0)), scale(PX * (0.9 + 0.25 * AuraPainter.rnd(k, 4)) * come * (1 - off))), glass, 0xFFFFFF, 0.5 + 0.4 * (1 - go));
            }
            if (c.t > LAND && c.t < CLEAR + 0.4) { flash(s, c, add(feet, new double[] {0, 1, 0}, 1), 1.3, 0.5, 10 + f, c.t - LAND); flecks(s, c, add(feet, new double[] {0, 1, 0}, 1), 8, f * 20, (float) (1 - span(c.t, CLEAR - 0.2, CLEAR + 0.4)), 1); }
            if (!c.alive && f < four.size() - 1) FakeDoubleFx.twin(s, c, feet, 0, 1 - span(over, 0, 0.35), c.t < LAND ? 0 : 10 + c.t, 0, 0);
            if (over > 0 && !c.alive && f < four.size() - 1) shatter(s, c, feet, over, glass); // y al acabar se rompen
        }
        for (double[] b : c.bites) if (c.t >= b[3]) shatter(s, c, new double[] {b[0], b[1], b[2]}, c.t - b[3], glass); // en el juego, cada uno cuando le toca
    }

    /** Uno de los tres se rompe como lo que era: un espejo. */
    private static void shatter(Stage s, Cast c, double[] feet, double ago, int glass) {
        if (ago > 0.9) return;
        flash(s, c, add(feet, new double[] {0, 1, 0}, 1), 1.1, 0.45, 70, ago);
        for (int k = 0; k < 13; k++) {
            double a = k * 2.399;
            shard(s, c, MODEL, piece(k), add(feet, new double[] {PART[k][0], PART[k][1], 0.1}, 1), new float[] {(float) Math.cos(a), 1.5F + k % 3, (float) Math.sin(a)}, 0.9, (float) ago, (float) (1 - span(ago, 0.4, 0.85)), glass, 0xFFFFFF);
        }
    }

    /** Dónde cae cada trozo para que entre todos hagan una persona: a lo ancho y a lo alto, en bloques. */
    private static final double[][] PART = {{0, 1.72}, {0.10, 1.55}, {-0.10, 1.30}, {0.12, 1.15}, {0, 0.95}, {-0.38, 1.28}, {-0.40, 0.95}, {0.38, 1.28}, {0.40, 0.95}, {-0.13, 0.62}, {-0.13, 0.25}, {0.13, 0.62}, {0.13, 0.25}};

    // ── Cree que se muere ────────────────────────────────────────────────────

    private static void doom(Stage s, Cast c, int glass) {
        double over = c.t - c.lasts, come = span(c.t, 0.05, 0.45), part = smooth(span(c.t, 0.5, c.lasts)), tall = c.tall / 0.54;
        double[] feet = c.target, face = norm(new double[] {c.feet[0] - feet[0], 0, c.feet[2] - feet[2]}), side = {-face[2], 0, face[0]}, behind = add(feet, face, -(c.wide + 0.55));
        double high = Math.max(2.5, tall * 1.28), wide = 0.62 * high / 1.25 * 0.5;
        // El espejo, de pie detrás: trozos que llegan y encajan, cada vez más separados.
        if (over < 0) {
            double[] mid = add(behind, new double[] {0, high * 0.52, 0}, 1);
            s.sheet(mid, scaled(side, wide * 0.98 * come), new double[] {0, high * 0.49 * come, 0}, fallen(c, (int) (part * 8)), 0xFFFFFF, 0.93 * come);
            for (int k = 0; k < 22; k++) { // el marco de picos
                double u = k / 22.0 * 4, e = u % 1 * 2 - 1, x = u < 1 ? e : u < 2 ? 1 : u < 3 ? -e : -1, y = u < 1 ? 1 : u < 2 ? -e : u < 3 ? -1 : e, own = snap(span(c.t, 0.02 * k * 0.6, 0.30 + 0.012 * k)), far = (1 - own) * 1.6 + 0.10 * part;
                double[] at = add(add(mid, side, x * (wide + 0.05 + far)), new double[] {0, y * (high * 0.5 + 0.04 + far * 0.6) + 0.015 * Math.sin(c.t * 3 + k), 0}, 1);
                s.bone(MODEL, piece(k * 3 + 1), mul(mul(facing(at, face, k * 1.9), turn(0.25 * Math.sin(k * 4), 0.25 * Math.cos(k * 7), 0)), scale(PX * 0.92 * Math.max(0.01, own))), glass, 0xFFFFFF, 0.45);
            }
        } else for (int k = 0; k < 22; k++) {
            double a = k * 2.399;
            shard(s, c, MODEL, piece(k), add(add(behind, side, (AuraPainter.rnd(k, 5) - 0.5) * 2 * wide), new double[] {0, 0.2 + (high - 0.3) * AuraPainter.rnd(k, 6), 0}, 1), new float[] {(float) (Math.cos(a) * 1.4), (float) (1.2 + 2 * AuraPainter.rnd(k, 7)), (float) (Math.sin(a) * 1.4)}, 1.0, (float) over, (float) (1 - span(over, 0.5, 1.0)), glass, 0xFFFFFF);
        }
        // El corazón, encima de la cabeza: late cada vez más despacio y se va partiendo.
        double beat = Math.pow(Math.max(0, Math.sin(c.t * (7 - 3.6 * part))), 6), size = 1.15 * snap(span(c.t, 0.30, 0.50)) * (1 + 0.18 * beat);
        double[] heart = add(feet, new double[] {0, tall + 0.85 + 0.04 * Math.sin(c.t * 2), 0}, 1), look = norm(new double[] {s.eye()[0] - heart[0], 0, s.eye()[2] - heart[2]}), right = {-look[2], 0, look[0]};
        int red = AuraPainter.mix(0xE8265A, c.vivid(), 0.22F);
        if (size > 0.02) for (int n = 0; n < 2; n++) {
            double e = n == 0 ? -1 : 1, gap = 0.11 * part * part, drop = Math.max(0, over);
            // La mitad 0 es la de -x: mirando hacia quien la ve, cae a su derecha.
            double[] at = add(add(heart, right, e * (gap + 0.9 * drop)), new double[] {0, -3.5 * drop * drop, 0}, 1);
            double gone = 1 - span(over, 0.25, 0.6);
            if (gone > 0) s.bone(MODEL, "mitad_" + n, mul(facing(at, look, e * -(0.30 * part * part + 2.2 * drop)), scale(PX * size * gone)), red, 0xFF5A86, 0.40 + 0.5 * beat);
        }
        if (part > 0.05 && over < 0) for (int k = 0; k < 4; k++) { double u = (c.t * 0.8 + k * 0.25) % 1; fleck(s, c, add(heart, new double[] {right[0] * 0.05 * (k - 1.5), -0.35 - 0.6 * u, right[2] * 0.05 * (k - 1.5)}, 1), 0.3, (float) (part * (1 - u))); }
        if (over > 0) { flash(s, c, heart, 1.3, 0.4, 9, over); flash(s, c, add(behind, new double[] {0, high / 2, 0}, 1), 2.0, 0.5, 11, over); }
    }

    /** Él, tumbado boca arriba: la cabeza, el cuerpo, las piernas con una rodilla doblada y un brazo que cae. */
    private static boolean lies(int x, int y) {
        return x >= 2 && x < 8 && y >= 25 && y < 31 || x >= 8 && x < 18 && y >= 26 && y < 31 || x >= 18 && x < 30 && y >= 28 && y < 31 || x >= 20 && x < 23 && y >= 23 && y < 28 || x >= 11 && x < 14 && y >= 31 && y < 36 || x >= 9 && x < 14 && y >= 35 && y < 37;
    }

    /** Lo que se ve en el espejo: 32 por 40, un cuarto oscuro y él, tumbado en el suelo. {@code split}: lo rajado que está. */
    private static Print fallen(Cast c, int split) {
        int deep = AuraPainter.mix(0x120720, c.vivid(), 0.14F), pale = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.55F), body = 0x05020A;
        return new Print(List.of("mirage_fallen", c.rgb, split), 32, 40, p -> {
            for (int y = 0; y < 40; y++) for (int x = 0; x < 32; x++) {
                int tone = AuraPainter.mix(deep, pale, (float) (0.08 + 0.42 * Math.max(0, 1 - Math.hypot((x - 16) / 17.0, (y - 27) / 13.0))));
                if ((x + y * 0.8 + 40) % 23 < 3.2) tone = AuraPainter.mix(tone, pale, 0.28F);
                boolean him = lies(x, y), edge = him && (!lies(x, y - 1) || !lies(x - 1, y)); // la luz le da por arriba: así se ve que es alguien tumbado
                p[y * 32 + x] = 0xFF000000 | (edge ? pale : him ? body : tone);
            }
            for (int k = 0; k < split; k++) { // las rajas que van saliendo
                double a = k * 0.785 + 0.3, x = 16, y = 20;
                for (int i = 0; i < 26; i++) { x += Math.cos(a); y += Math.sin(a); a += 0.35 * (AuraPainter.rnd(k * 31 + i / 4, 66) - 0.5); int px = (int) x, py = (int) y; if (px >= 0 && py >= 0 && px < 32 && py < 40) p[py * 32 + px] = 0xFF000000 | pale; }
            }
        });
    }
}
