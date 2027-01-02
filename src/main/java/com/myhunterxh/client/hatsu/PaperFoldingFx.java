package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Papel doblado: sale una hoja escrita y se dobla sola por el camino, con tres dobleces secos y un tirón. Cada doblez deja en el aire el contorno de lo que era, así que se ve la hoja hacerse
 * figura de un vistazo. La figura la dibuja su criatura. Al llegar se desdobla igual de seca, se enciende lo que llevaba escrito y pasa eso: estalla, envenena, mira, oye o entrega.
 */
public final class PaperFoldingFx extends HatsuFx {

    private static final String MODEL = "paper_folding";
    private static final int CRANE = 0, PLANE = 1, FROG = 2, DOLL = 3, BURST = 0, VENOM = 1, TRACK = 2, LISTEN = 3, CARRY = 4, PAPER = 0xF4F1F4;
    /** Cuándo cae cada doblez, y cuándo tira de las puntas y ya es una figura. */
    private static final double[] FOLDS = {0.06, 0.13, 0.20};
    private static final double QUICK = 0.045, PULL = 0.28, SHEET = 0.80, KEPT = 1.4, POISONED = 5.0;
    /** Lo que mide la hoja después de cada doblez, en píxeles: ancho y alto. */
    private static final double[][] SIZES = {{16, 16}, {8, 16}, {8, 8}, {4, 8}};

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.0, "item.book.page_turn", 1.2F, 1.0F), new Cue(When.LOOSE, FOLDS[0], "item.book.put", 1.0F, 1.5F), new Cue(When.LOOSE, FOLDS[1], "item.book.put", 1.0F, 1.7F),
            new Cue(When.LOOSE, FOLDS[2], "item.book.put", 1.0F, 1.9F), new Cue(When.LOOSE, PULL, "entity.experience_orb.pickup", 0.5F, 1.6F), new Cue(When.AGAIN, 0.0, "item.book.page_turn", 1.4F, 0.7F),
            new Cue(When.AGAIN, 0.10, "entity.firework_rocket.blast", 1.3F, 0.8F), new Cue(When.AGAIN, 0.12, "block.brewing_stand.brew", 1.2F, 0.7F), new Cue(When.AGAIN, 0.14, "block.beacon.power_select", 0.7F, 1.7F),
            new Cue(When.AGAIN, 0.16, "block.note_block.chime", 1.0F, 0.7F), new Cue(When.AGAIN, 0.18, "entity.player.levelup", 0.6F, 1.6F));

    @Override public boolean summons() { return true; }
    @Override public double ends(Cast c) { return c.again < 0 ? c.lasts + 0.8 : c.t - c.again + (c.mode == VENOM ? POISONED + 0.4 : 1.7); }
    @Override public boolean owns() { return true; }
    @Override public boolean turns() { return false; }
    @Override public boolean loses() { return true; }
    @Override public double tracks() { return KEPT; }
    @Override public boolean busy(Cast c) { return c.t <= 0.6; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.again >= 0 && c.mode == BURST ? 0.5 * (1 - span(c.again, 0.05, 0.35)) : 0; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.when() != When.AGAIN || cue.at() == 0 || cue.at() == 0.10 + 0.02 * mode; }
    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.t < 0 || c.t > 0.35 ? new AuraPainter.Focus[0] : new AuraPainter.Focus[] {c.focus(1, 0.30 * (1 - c.t / 0.35))}); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        if (c.again < 0) {
            folding(s, c);
            if (c.t > PULL) travels(s, c);
            for (double[] b : c.bites) torn(s, c, b, c.t - b[3]);
        } else if (c.struck != null) arrives(s, c);
    }

    // ── La hoja ──────────────────────────────────────────────────────────────

    /**
     * La hoja doblada: primero por la mitad de lado a lado, luego de arriba abajo y luego otra vez de lado. {@code a}, {@code b} y {@code d}: cuánto lleva cada doblez, de 0 a 1.
     * {@code m}: de sus píxeles, con el centro de lo que queda en el cero, a su sitio.
     */
    private static void sheet(Stage s, Cast c, double[] m, double a, double b, double d, double glow) {
        double flat = Math.PI * 0.985, thin = 0.30;
        double[] mid = move(4 * a + 2 * d, 4 * b, 0);
        for (int i = 0; i < 8; i++) {
            int col = i % 4, row = i / 4;
            double[] g = scale(1, 1, thin);
            if (col >= 2) g = mul(mul(move(0, 0, -0.35 * a), turn(0, flat * a, 0)), g);
            if (row == 1) g = mul(mul(move(0, 0, -0.75 * b), turn(-flat * b, 0, 0)), g);
            if (col == 1 || col == 2) g = mul(mul(move(-4, 0, -1.5 * d), mul(turn(0, flat * d, 0), move(4, 0, 0))), g);
            s.bone(MODEL, "hoja_" + i, mul(m, mul(mid, g)), 0xFFFFFF, c.vivid(), glow);
        }
    }

    /** Por dónde va mientras se dobla: sale de la mano y alcanza a su figura, que ya está de camino. */
    private static double[] path(Stage s, Cast c, double when) {
        double[] now = c.others.length > 0 ? c.others[0] : new double[] {0, 1.3, 0.6}, was = was(c, 0, when), from = c.hand(s, 1);
        double[] goal = was == null || when >= c.t ? now : add(now, sub(new double[] {was[0], was[1], was[2]}, c.tracks[0]), 1);
        double u = smooth(span(when, 0, PULL));
        double[] p = lerp(from, goal, u);
        p[1] += (c.mine ? -0.10 : 0.45) * Math.sin(Math.PI * u); // en primera persona, por debajo de la mira
        return p;
    }

    private static void folding(Stage s, Cast c) {
        double[] look = {c.aim[0], 0.15, c.aim[2]};
        double near = c.mine ? 0.45 : 1, px = SHEET / 16 * near;
        // Lo que era antes de cada doblez, en el aire.
        for (int k = 0; k < 4; k++) {
            double when = k < 3 ? FOLDS[k] : PULL, ago = c.t - when;
            if (ago < 0 || ago > 0.45) continue;
            double[] m = mul(facing(path(s, c, when), scaled(look, -1), 0.10 * k), scale(px * (1 + 0.25 * ago)));
            double w = SIZES[k][0] / 2, h = SIZES[k][1] / 2;
            double[][] edge = {at(m, new double[] {-w, -h, 0}), at(m, new double[] {w, -h, 0}), at(m, new double[] {w, h, 0}), at(m, new double[] {-w, h, 0}), at(m, new double[] {-w, -h, 0})};
            thread(s, c, edge, 0.014 * near, 0.9 * (1 - ago / 0.45));
            if (k < 3 && ago < 0.16) thread(s, c, k == 1 ? new double[][] {at(m, new double[] {-w * 1.3, 0, 0}), at(m, new double[] {w * 1.3, 0, 0})} : new double[][] {at(m, new double[] {0, -h * 1.3, 0}), at(m, new double[] {0, h * 1.3, 0})}, 0.026 * near, 1 - ago / 0.16); // la raya del doblez
        }
        if (c.t < PULL + 0.06) {
            double a = bite(c.t, 0), b = bite(c.t, 1), d = bite(c.t, 2), pull = span(c.t, PULL - 0.03, PULL + 0.06), open = snap(span(c.t, 0, 0.05));
            double flip = 0.35 * Math.sin(c.t * 40) * (1 - pull);
            double[] m = mul(facing(path(s, c, c.t), scaled(look, -1), 0.3 * c.t / PULL + pull * 2.4), mul(turn(0.25 * flip, flip, 0), scale(px * open * (1 - pull))));
            if (pull < 1) sheet(s, c, m, a, b, d, 0);
        }
        double[] now = path(s, c, Math.min(c.t, PULL));
        flash(s, c, now, c.mine ? 0.28 : 0.75, 0.1, 5, c.t - PULL);
        if (c.t > PULL && c.t < PULL + 0.35) for (int k = 0; k < 8; k++) { // las puntas de las que tira
            double ago = c.t - PULL, t = k * 0.785;
            double[] out = add(scaled(s.right(), Math.cos(t)), s.up(), Math.sin(t));
            streak(s, add(now, out, near * (0.25 + 1.5 * ago)), add(now, out, near * (0.42 + 2.2 * ago)), 0.018, k % 2 == 0 ? 0xFFFFFF : c.pale(), 1 - ago / 0.35);
        }
    }

    /** Un doblez: seco, y se pasa un pelo. */
    private static double bite(double t, int k) { return Math.min(1, smooth(span(t, FOLDS[k] - QUICK / 2, FOLDS[k] + QUICK / 2))); }

    /** Lo que deja por el camino: la grulla, un hilo que cae; el avión, dos rayas rectas de lápiz; la rana, los arcos de sus saltos; y el muñeco, lo que tiene escrito alrededor. */
    private static void travels(Stage s, Cast c) {
        if (c.mode == DOLL) {
            if (c.others.length == 0) return;
            double[] at = c.others[0];
            double grow = smooth(span(c.t, PULL, PULL + 0.35));
            words(s, c, at[0], at[2], 1.05 * grow, (int) (c.clock * 2.5), 1);
            for (int k = 0; k < 5; k++) { double v = (c.clock * 0.35 + k * 0.2) % 1, a = k * 2.4 + c.clock * 0.3; fleck(s, c, new double[] {at[0] + Math.cos(a) * 0.85, s.floor(at[0], at[2]) + 0.1 + 1.0 * v, at[2] + Math.sin(a) * 0.85}, 0.16, (float) ((1 - v) * grow)); }
            return;
        }
        for (int k = 0; k + 1 < c.tracks.length; k++) {
            double[] p = c.tracks[k], q = c.tracks[k + 1];
            double left = 1 - p[3] / (c.mode == PLANE ? KEPT : 0.9);
            if (left <= 0 || c.t - p[3] < PULL) continue;
            double[] way = norm(new double[] {p[0] - q[0], 0, p[2] - q[2]}), side = {way[2], 0, -way[0]};
            long tick = Math.round((c.t - p[3]) * 20);
            if (c.mode == PLANE) for (int w = -1; w <= 1; w += 2) {
                if (tick % 4 == 3) continue; // a trazos, como en un plano
                double[] a = add(new double[] {p[0], p[1] + 0.15, p[2]}, side, 0.36 * w), b = add(new double[] {q[0], q[1] + 0.15, q[2]}, side, 0.36 * w);
                strand(s, c, new double[][] {a, b}, 0.014, 0.85 * left);
            } else if (c.mode == CRANE) {
                double u = p[3], v = q[3];
                strand(s, c, new double[][] {{p[0] + side[0] * 0.14 * Math.sin(u * 9), p[1] + 0.2 - 0.5 * u * u, p[2] + side[2] * 0.14 * Math.sin(u * 9)}, {q[0] + side[0] * 0.14 * Math.sin(v * 9), q[1] + 0.2 - 0.5 * v * v, q[2] + side[2] * 0.14 * Math.sin(v * 9)}}, 0.016 * (0.4 + 0.6 * left), 0.9 * left);
                if (tick % 4 == 0) shred(s, c, new double[] {p[0], p[1] + 0.1 - 0.7 * u, p[2]}, 2, 0.35 * left, (int) tick, u);
            } else if (tick % 3 != 2) {
                double up = Math.abs(Math.sin((c.t - p[3]) / 0.6 * Math.PI)) * 0.28, next = Math.abs(Math.sin((c.t - q[3]) / 0.6 * Math.PI)) * 0.28;
                strand(s, c, new double[][] {{p[0], p[1] + 0.06 + up, p[2]}, {q[0], q[1] + 0.06 + next, q[2]}}, 0.014, 0.8 * left);
            }
        }
    }

    /** Un corro de letras en el suelo, a saltos. {@code radius}: hasta dónde llega. */
    private static void words(Stage s, Cast c, double x, double z, double radius, int step, double much) {
        float left = Math.round(much * 6) / 6.0F;
        int side = 2 * (int) Math.round(radius * 16) + 2, turn = Math.floorMod(step, 24), ink = c.vivid(), lit = c.pale();
        if (left <= 0 || side < 8) return;
        s.decal(new Print(List.of("paper_words", ink, side, turn, left), side, side, p -> {
            for (int py = 0; py < side; py++) for (int px = 0; px < side; px++) {
                double dx = px + 0.5 - side / 2.0, dy = py + 0.5 - side / 2.0, r = side / 2.0 - Math.hypot(dx, dy), a = (Math.atan2(dy, dx) + 6.2832) % 6.2832;
                if (r < 0 || r > 7) continue;
                boolean line = r < 1 || r > 6;
                int around = (int) (a / 6.2832 * side * 2.6) + turn * 4, glyph = Math.floorDiv(around, 4);
                boolean on = line || r > 1.8 && r < 5.2 && Math.floorMod(around, 4) < 3 && AuraPainter.rnd(glyph * 37 + Math.floorMod(around, 4) * 5 + (int) r, 9) > 0.42F;
                if (on && AuraPainter.rnd(px * 13 + py, 4) < left * 1.2) p[py * side + px] = (line ? 0xB0 : 0xF0) << 24 | (line ? ink : lit);
            }
        }), x, z, 1);
    }

    /** Un trozo de papel que cae de lado a lado. */
    private static void shred(Stage s, Cast c, double[] at, int which, double size, int key, double ago) {
        if (size <= 0.02) return;
        s.bone(MODEL, "trozo_" + which, mul(move(at), mul(turn(1.2 + 0.8 * Math.sin(ago * 7 + key), key * 1.9 + ago * 2, 0.9 * Math.sin(ago * 6 + key * 2)), scale(PX * 1.5 * size, PX * 1.5 * size, PX * 0.5))), 0xFFFFFF, c.vivid(), 0.2);
    }

    /** Se ha roto por el camino. */
    private static void torn(Stage s, Cast c, double[] at, double ago) {
        if (ago < 0 || ago > 0.8) return;
        for (int k = 0; k < 9; k++) {
            double a = k * 2.399, out = 0.75 * (1 - Math.exp(-5 * ago)) * (0.5 + 0.5 * AuraPainter.rnd(k, 1)), y = Math.max(s.floor(at[0], at[2]) + 0.04, at[1] + 0.3 + 0.35 * AuraPainter.rnd(k, 2) - 1.1 * ago * ago);
            shred(s, c, new double[] {at[0] + Math.cos(a) * out, y, at[2] + Math.sin(a) * out}, k % 3, 1 - smooth(span(ago, 0.5, 0.8)), k, ago);
        }
    }

    // ── Al llegar ────────────────────────────────────────────────────────────

    private static void arrives(Stage s, Cast c) {
        double ago = c.again;
        double[] hit = c.struck, back = {c.feet[0] - hit[0], 0, c.feet[2] - hit[2]};
        back = length(back) < 0.3 ? new double[] {0, 0, -1} : norm(back);
        double low = s.floor(hit[0], hit[2]);
        // La hoja abierta, entre quien la recibe y quien la manda, y a la altura de su cabeza.
        double[] at = add(new double[] {hit[0], Math.max(hit[1] + 0.35, low + 1.15), hit[2]}, back, 0.62);
        switch (c.mode) {
            case BURST -> burst(s, c, hit, at, back, ago);
            case VENOM -> venom(s, c, hit, at, back, ago, low);
            case TRACK -> sense(s, c, hit, at, back, ago, 2);
            case LISTEN -> sense(s, c, hit, at, back, ago, 3);
            default -> deliver(s, c, hit, at, back, ago);
        }
    }

    /** Se abre en tres tirones y se enciende lo escrito. {@code fold}: cuánto se vuelve a doblar después, de 0 a 1. */
    private static void open(Stage s, Cast c, double[] at, double[] face, double ago, double size, int sign, double left, double fold) {
        double d = 1 - smooth(span(ago, 0.00, 0.04)), b = 1 - smooth(span(ago, 0.035, 0.08)), a = 1 - smooth(span(ago, 0.07, 0.12));
        if (fold > 0) { a = smooth(span(fold, 0, 0.3)); b = smooth(span(fold, 0.33, 0.63)); d = smooth(span(fold, 0.66, 0.96)); }
        double px = size / 16 * left;
        if (px <= 0.002) return;
        double[] m = mul(facing(at, face, 0.06 * Math.sin(c.clock * 5)), mul(turn(0.10 * Math.sin(c.clock * 4), 0.08 * Math.sin(c.clock * 3), 0), scale(px)));
        sheet(s, c, m, a, b, d, 0);
        double lit = smooth(span(ago, 0.10, 0.15)) * (1 - span(fold, 0, 0.25));
        if (lit > 0) s.bone(MODEL, "sello_" + sign, mul(m, mul(move(0, 0, -0.6), scale(0.80 * (1.5 - 0.5 * lit)))), 0xFFFFFF, AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.25F), lit);
    }

    /** Estalla: la estrella que llevaba escrita crece hasta los tres bloques y la hoja se hace confeti. */
    private static void burst(Stage s, Cast c, double[] hit, double[] at, double[] face, double ago) {
        double reach = c.reach > 0 ? c.reach : 3, out = ago - 0.09;
        if (out < 0.03) { open(s, c, at, face, ago, 1.1, BURST, 1, 0); return; }
        flash(s, c, at, 2.3, 0.3, 11, out);
        flash(s, c, add(at, face, -0.5), 1.5, 0.3, 12, out - 0.06);
        if (out < 0.75) wave(s, c, new double[] {hit[0], s.floor(hit[0], hit[2]), hit[2]}, reach, out);
        // La estrella, de pie y dando una vuelta.
        double grow = 1 - Math.pow(1 - span(out, 0, 0.35), 3), fade = 1 - smooth(span(out, 0.22, 0.55));
        if (fade > 0.02) {
            s.bone(MODEL, "sello_0", mul(facing(at, face, 0.5 * grow), scale((0.5 + 0.95 * grow) / 9.5, (0.5 + 0.95 * grow) / 9.5 * fade, 0.02)), 0xFFFFFF, c.pale(), 1);
            for (int k = 0; k < 20; k++) { // y sus rayos, hasta el borde
                double a = k * 0.3142 + 0.5 * grow, l = reach * (k % 2 == 0 ? 0.97 : 0.66);
                double[] side = cross(new double[] {0, 1, 0}, face), way = add(scaled(side, Math.cos(a)), new double[] {0, 1, 0}, Math.sin(a) * (Math.sin(a) < 0 ? 0.45 : 1));
                streak(s, add(at, way, l * (0.15 + 0.35 * span(out, 0.1, 0.5))), add(at, way, l * (0.3 + 0.7 * grow)), k % 2 == 0 ? 0.10 : 0.06, k % 4 == 0 ? 0xFFFFFF : k % 2 == 0 ? c.vivid() : c.pale(), fade);
            }
        }
        // Los trozos salen hasta el borde de verdad, se paran en el aire como papel que son y caen meciéndose, con la orilla encendida.
        for (int k = 0; k < (c.mine ? 30 : 44); k++) {
            double a = k * 2.399, up = -0.25 + 1.15 * AuraPainter.rnd(k, 1), far = reach * (0.45 + 0.52 * AuraPainter.rnd(k, 2)) * (1 - Math.exp(-6.5 * out));
            double[] p = {at[0] + Math.cos(a) * far * Math.sqrt(Math.max(0.1, 1 - up * up * 0.6)), at[1] + up * far * 0.75, at[2] + Math.sin(a) * far * Math.sqrt(Math.max(0.1, 1 - up * up * 0.6))};
            double fall = Math.max(0, out - 0.18), floor = s.floor(p[0], p[2]) + 0.03;
            p[0] += 0.22 * Math.sin(out * 5 + k) * span(out, 0.2, 0.6);
            p[1] = Math.max(floor, p[1] - 1.9 * fall - 0.3 * Math.sin(out * 6 + k * 2) * span(out, 0.2, 0.5));
            double size = (0.9 + 0.7 * AuraPainter.rnd(k, 3)) * (1 - smooth(span(out, 0.85 + 0.35 * AuraPainter.rnd(k, 4), 1.5)));
            shred(s, c, p, k % 3, size, k, out);
            if (k % 3 == 0 && out < 0.9) fleck(s, c, p, 0.22, (float) (1 - out / 0.9));
            if (k % 2 == 0 && out < 0.22) streak(s, lerp(at, p, 0.55), p, 0.035, k % 4 == 0 ? 0xFFFFFF : c.pale(), 1 - out / 0.22);
        }
        ring(s, new double[] {hit[0], s.floor(hit[0], hit[2]), hit[2]}, 14, 0.6, reach - 0.8, 0.32, 0xE6E0E8, 3, out / 0.7);
    }

    /** Envenena: la gota escrita cae de la hoja, y donde da el suelo se moja hasta los tres bloques. La hoja se deshace en ella. */
    private static void venom(Stage s, Cast c, double[] hit, double[] at, double[] face, double ago, double low) {
        Cast v = c.dyed(SporeFx.POISON);
        double reach = c.reach > 0 ? c.reach : 3, lands = 0.34, own = ago - lands, left = 1 - smooth(span(ago, POISONED - 0.5, POISONED));
        if (ago < 0.9) open(s, c, add(at, new double[] {0, -0.25 * span(ago, 0.5, 0.9), 0}, 1), face, ago, 1.0 - 0.35 * span(ago, 0.4, 0.9), ago < 0.16 ? VENOM : VENOM, 1 - smooth(span(ago, 0.55, 0.9)), 0);
        double drop = span(ago, 0.14, lands);
        if (drop > 0 && drop < 1) s.bone(MODEL, "sello_1", mul(facing(new double[] {at[0], at[1] + (low - at[1]) * drop * drop, at[2]}, face, 0), scale(0.055, 0.055 * (1 + drop), 0.055)), 0xFFFFFF, SporeFx.POISON, 1);
        if (own < 0 || left <= 0) return;
        double grow = 1 - Math.pow(1 - span(own, 0, 0.45), 3);
        puddle(s, v, hit[0], hit[2], reach, grow, left);
        zone(s, v, hit[0], hit[2], reach * grow, (float) left);
        if (own < 0.6) hoop(s, v, new double[] {hit[0], low + 0.08, hit[2]}, reach * (0.2 + 0.8 * grow), 0.10 * (1 - own / 0.6), 1 - own / 0.6);
        // Burbujas que suben y se abren, y los vapores.
        for (int k = 0; k < 15; k++) {
            double life = 0.9 + 0.5 * AuraPainter.rnd(k, 1), turn = Math.floor((own + k * 0.31) / life), u = (own + k * 0.31) / life - turn;
            int key = k * 41 + (int) turn * 7;
            double a = AuraPainter.rnd(key, 2) * 6.2832, r = reach * 0.9 * Math.sqrt(AuraPainter.rnd(key, 3)) * grow;
            double[] p = {hit[0] + Math.cos(a) * r, low + 0.05, hit[2] + Math.sin(a) * r};
            if (u < 0.6) bulb(s, add(p, new double[] {0, 0.05 + 0.10 * u, 0}, 1), 0.10 * Math.sin(u / 0.6 * Math.PI) * left + 0.02, SporeFx.POISON, 0.8 * left);
            if (!c.mine || length(sub(p, s.eye())) > 2) smoke(s, v, add(p, new double[] {0, 0.35 + 0.9 * u, 0}, 1), 0.26 + 0.30 * u, key, (1 - u) * 0.75 * left);
        }
        for (int k = 0; k < 9; k++) { double a = k * 0.698 + own * 0.25, r = reach * grow * (0.35 + 0.5 * AuraPainter.rnd(k, 8)); shred(s, c, new double[] {hit[0] + Math.cos(a) * r, low + 0.05 + 0.01 * Math.sin(own * 4 + k), hit[2] + Math.sin(a) * r}, k % 3, 0.9 * left, k, 0.2 * Math.sin(own * 2)); }
    }

    /** Mira u oye: se abre, se enciende el ojo o la voz, y se vuelve a doblar para quedarse pegado. El ojo manda ondas hacia fuera; el oído las recoge. */
    private static void sense(Stage s, Cast c, double[] hit, double[] at, double[] face, double ago, int sign) {
        double fold = span(ago, 0.62, 0.90);
        open(s, c, lerp(at, new double[] {hit[0], hit[1] + 0.3, hit[2]}, smooth(span(ago, 0.80, 1.0))), face, ago, 0.95, sign, 1 - smooth(span(ago, 0.90, 1.0)), fold);
        flash(s, c, at, 0.9, 0.3, 21, ago - 0.12);
        double[] mid = {hit[0], at[1], hit[2]};
        for (int k = 0; k < 3; k++) {
            double u = span(ago, 0.16 + 0.17 * k, 0.72 + 0.17 * k), r = sign == 2 ? 0.3 + 2.3 * smooth(u) : 2.6 - 2.3 * smooth(u), a = Math.sin(Math.PI * u);
            if (u > 0 && u < 1) hoop(s, c, add(mid, new double[] {0, sign == 2 ? 0 : 0.35 - 0.35 * k, 0}, 1), r, 0.030, 0.9 * a);
        }
        // Lo escrito sube por encima de quien lo lleva, y se queda en un punto.
        double up = smooth(span(ago, 0.62, 1.0)), left = 1 - smooth(span(ago, 1.3, 1.65));
        if (up > 0 && left > 0) s.bone(MODEL, "sello_" + sign, mul(facing(add(mid, new double[] {0, 1.25 * up, 0}, 1), sub(s.eye(), mid), 0), scale(0.060 * (0.5 + 0.5 * up) * left, 0.060 * (0.5 + 0.5 * up) * left * (sign == 2 && ago > 1.08 && ago < 1.18 ? 0.15 : 1), 0.03)), 0xFFFFFF, AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.2F), 1);
    }

    /** Entrega: se abre como una carta, el lazo se suelta y la hoja cae despacio, ya sin nada. */
    private static void deliver(Stage s, Cast c, double[] hit, double[] at, double[] face, double ago) {
        double untie = smooth(span(ago, 0.34, 0.62)), fall = span(ago, 0.60, 1.5);
        double[] p = add(at, new double[] {0.16 * Math.sin(fall * 7), -0.75 * fall, 0}, 1);
        open(s, c, p, add(face, new double[] {0, 1, 0}, 1.2 * fall), ago, 0.95, ago < 0.34 ? CARRY : CARRY, 1 - smooth(span(ago, 1.25, 1.5)), ago > 0.34 ? 0.0001 : 0);
        // Las dos puntas del lazo, que se van cada una por su lado.
        if (ago > 0.34 && ago < 1.1) for (int w = -1; w <= 1; w += 2) {
            double[] side = scaled(cross(new double[] {0, 1, 0}, face), w);
            double[][] line = new double[9][];
            for (int i = 0; i < 9; i++) { double u = i / 8.0; line[i] = add(add(at, side, (0.1 + 0.9 * u) * (0.3 + untie) + 0.3 * untie), new double[] {0, 1, 0}, 0.25 * untie + 0.13 * Math.sin(u * 7 + ago * 9) - 0.5 * u * untie * untie); }
            strand(s, c, line, 0.028, 1 - smooth(span(ago, 0.7, 1.1)));
        }
        flash(s, c, at, 1.1, 0.3, 31, ago - 0.34);
        for (int k = 0; k < 14; k++) { double own = ago - 0.34 - 0.02 * k, a = k * 2.399; if (own > 0 && own < 0.9) fleck(s, c, add(at, new double[] {Math.cos(a) * (0.15 + 0.5 * own), 0.9 * own, Math.sin(a) * (0.15 + 0.5 * own)}, 1), 0.24, (float) (1 - own / 0.9)); }
    }
}
