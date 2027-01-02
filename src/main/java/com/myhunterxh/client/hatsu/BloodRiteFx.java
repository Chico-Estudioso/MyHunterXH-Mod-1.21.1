package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Ritual de sangre: una gota, un silencio, y el círculo se dibuja solo desde los pies, con sus dos redondeles y la raya que siempre apunta al otro. Del borde suben hilos que se juntan en el aire, y de
 * ahí sale uno, tirante, hasta él. En cada corte se enciende todo, a quien se corta se le ve el hueso y al otro le aparece la misma raya. Al acabar se seca, se cuartea y se levanta en escamas.
 */
public final class BloodRiteFx extends HatsuFx {

    private static final String MODEL = "blood_rite";
    private static final int WET = 0xA0121C, LIT = 0xFF4650, DRIED = 0x4A2018, STRUCK = 1;
    /** Cuándo cae la gota, cuándo echa a correr, cuándo se cierra el círculo, cuándo están los redondeles, cuándo suben los hilos y cuándo llega el que va al otro. */
    private static final double DROP = 0.20, RUNS = 0.38, CLOSED = 0.95, KNOTS = 1.20, RISES = 1.25, HUNG = 1.55, TIED = 1.80;
    private static final double CUT = 0.09, TOP = 4.1, THREADS = 14, LEAVES = 2.4;

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, DROP, "block.pointed_dripstone.drip_water", 2.0F, 0.5F), new Cue(When.LOOSE, RUNS, "item.trident.riptide_1", 0.5F, 0.5F), new Cue(When.LOOSE, CLOSED, "block.respawn_anchor.charge", 0.9F, 0.6F),
            new Cue(When.LOOSE, RISES, "entity.warden.heartbeat", 1.6F, 0.8F), new Cue(When.LOOSE, TIED, "entity.warden.heartbeat", 2.0F, 0.6F), new Cue(When.LOOSE, TIED + 0.02, "block.chain.place", 1.0F, 0.5F),
            new Cue(When.AGAIN, 0.0, "item.trident.throw", 0.8F, 1.6F), new Cue(When.AGAIN, CUT, "entity.player.attack.crit", 1.0F, 0.6F), new Cue(When.AGAIN, CUT + 0.02, "entity.warden.heartbeat", 1.6F, 1.1F));

    @Override public double ends(Cast c) { return c.lasts + LEAVES; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t <= 0.8; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public String gesture(int mode) { return mode == STRUCK ? null : "cut"; }
    @Override public double shock(Cast c) { return c.again >= CUT && c.again < 0.4 ? 0.35 * (1 - span(c.again, CUT, 0.35)) : c.t > TIED && c.t < TIED + 0.3 ? 0.3 * (1 - span(c.t, TIED, TIED + 0.3)) : 0; }
    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.again >= 0 && c.again < 0.35 ? new AuraPainter.Focus[] {c.focus(-1, 0.22 * (1 - c.again / 0.35))} : new AuraPainter.Focus[0]); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double floor = s.floor(0, 0), out = c.t - c.lasts, radius = c.reach > 0 ? c.reach : 2.5;
        double[] mid = {0, floor, 0}, far = c.target != null ? c.target : c.struck != null ? c.struck : new double[] {0, 0, 9};
        double[] way = norm(new double[] {far[0], 0, far[2]});
        double cut = c.again >= CUT ? 1 - span(c.again, CUT, 0.55) : 0, live = out < 0 ? 1 : 1 - span(out, 0, 0.30);
        double lit = Math.max(beat(c) * 0.75, cut) * live;
        begins(s, c, mid);
        circle(s, c, mid, way, radius, lit, cut, out);
        threads(s, c, mid, way, radius, lit, cut, out);
        tied(s, c, far, way, lit, cut, out);
        if (c.again >= 0 && c.again < 1.0 && out < 0.4) opens(s, c, mid, far, radius);
        if (out > 0) lifts(s, c, mid, way, radius, out);
    }

    /** Dos golpes seguidos y una espera, como un corazón. */
    private static double beat(Cast c) {
        double u = (c.t - RISES) % 1.2;
        return c.t < RISES ? 0 : Math.max(1 - span(u, 0, 0.22), 0.7 * (u > 0.24 ? 1 - span(u, 0.24, 0.55) : 0));
    }

    // ── Dibujarlo ────────────────────────────────────────────────────────────

    /** La gota que cae de la mano, y el silencio: un aro fino que se abre y nada más. */
    private static void begins(Stage s, Cast c, double[] mid) {
        double[] hand = c.hand(s, 1);
        if (c.t < DROP) {
            double u = c.t / DROP, y = hand[1] - 0.15 + (mid[1] + 0.05 - hand[1] + 0.15) * u * u;
            s.bone(MODEL, "gota", mul(move(c.mine ? new double[] {hand[0], y, hand[2]} : new double[] {hand[0], y, hand[2]}), scale(PX * 0.9, PX * (0.9 + 0.9 * u), PX * 0.9)), WET, LIT, 0.9);
        }
        double own = c.t - DROP;
        if (own > 0 && own < 0.6) {
            hoop(s, c.dyed(LIT), new double[] {0, mid[1] + 0.05, 0}, 0.15 + 2.4 * smooth(own / 0.6), 0.035, 0.9 * (1 - own / 0.6));
            for (int k = 0; k < 7; k++) { double a = k * 0.8976, r = 0.5 * own / 0.25; if (own < 0.25) s.bone(MODEL, "gota", mul(move(Math.cos(a) * r, mid[1] + 0.9 * own - 4.2 * own * own + 0.03, Math.sin(a) * r), scale(PX * 0.35)), WET, LIT, 0.8); }
        }
    }

    /** Un arco, en el plano de {@code r} y {@code u}. De {@code a} a {@code b}, en vueltas. */
    private static double[][] arc(double[] mid, double[] r, double[] u, double radius, double a, double b, int many) {
        double[][] out = new double[many + 1][];
        for (int i = 0; i <= many; i++) { double t = (a + (b - a) * i / many) * 6.2832; out[i] = add(add(mid, r, radius * Math.cos(t)), u, radius * Math.sin(t)); }
        return out;
    }

    /** El mismo dibujo en cualquier sitio: el círculo, los dos redondeles y la raya. {@code round}, {@code knots}: cuánto lleva cada cosa. */
    private static void emblem(Stage s, double[] mid, double[] r, double[] u, double radius, double round, double knots, double thick, int many, int tint, double lit) {
        int shine = AuraPainter.mix(WET, LIT, (float) clamp(0.35 + 0.65 * lit)), n = Math.max(1, (int) Math.ceil(many * round / 2));
        double glow = 0.35 + 0.65 * lit;
        if (round > 0) for (int e = -1; e <= 1; e += 2) grown(s, MODEL, "surco", 8, arc(mid, r, u, radius, 0, 0.5 * e * round, n), x -> thick, 0, tint, shine, glow);
        if (knots <= 0) return;
        for (int e = -1; e <= 1; e += 2) grown(s, MODEL, "surco", 8, arc(add(mid, r, 0.6 * radius * e), scaled(r, -e), u, 0.2 * radius, 0, span(knots, 0, 0.7), 10), x -> 0.8 * thick, 0, tint, shine, glow);
        double bar = 0.4 * radius * span(knots, 0.6, 1);
        if (bar > 0.01) grown(s, MODEL, "surco", 8, new double[][] {add(mid, r, -bar), mid, add(mid, r, bar)}, x -> 0.9 * thick, 0, tint, shine, glow);
    }

    private static void circle(Stage s, Cast c, double[] mid, double[] way, double radius, double lit, double cut, double out) {
        double round = smooth(span(c.t, RUNS, CLOSED)), knots = span(c.t, CLOSED - 0.05, KNOTS), dry = smooth(span(out, 0.1, 0.6));
        double[] side = {way[2], 0, -way[0]}, at = {0, mid[1] + 0.03, 0};
        if (round <= 0) return;
        if (out < 0.62) {
            emblem(s, at, way, side, radius, round, knots, 1.0 + 0.5 * cut, 44, AuraPainter.mix(WET, DRIED, (float) dry), lit);
            floor(s, way, radius, round, knots, Math.max(lit, out < 0 ? 0.25 : 0), dry);
        }
        // Las dos cabezas que lo dibujan, con su salpicadura.
        if (round < 1) for (int e = -1; e <= 1; e += 2) {
            double a = Math.PI * round * e;
            double[] p = add(add(at, way, radius * Math.cos(a)), side, radius * Math.sin(a));
            s.bone(MODEL, "gota", mul(move(p[0], p[1] + 0.10, p[2]), scale(PX * 1.1)), WET, LIT, 1);
            bulb(s, add(p, new double[] {0, 0.14, 0}, 1), 0.07, LIT, 1);
            for (int k = 1; k < 5; k++) { double b = a - e * 0.11 * k, h = 0.16 * k * (1 - 0.18 * k); s.bone(MODEL, "gota", mul(move((way[0] * Math.cos(b) + side[0] * Math.sin(b)) * (radius + 0.07 * k), p[1] + h, (way[2] * Math.cos(b) + side[2] * Math.sin(b)) * (radius + 0.07 * k)), scale(PX * (0.5 - 0.07 * k))), WET, LIT, 0.7); }
        }
        if (c.t > CLOSED && c.t < CLOSED + 0.5) { double own = c.t - CLOSED; flash(s, c.dyed(LIT), add(at, way, -radius), 0.8, 0.2, 3, own); hoop(s, c.dyed(LIT), new double[] {0, at[1] + 0.05 + 0.8 * own, 0}, radius, 0.10 * (1 - own / 0.5), 1 - own / 0.5); }
        // Al latir y al cortarse, el borde levanta una pared baja de luz.
        double wall = Math.max(0.28 * lit, 1.5 * cut * cut);
        if (wall > 0.04 && c.t > RISES && out < 0.1) for (int k = 0; k < 28; k++) {
            double a = k * 0.2244, h = wall * (0.55 + 0.45 * AuraPainter.rnd(k + c.beat / 2, 3));
            if (c.mine && h > 0.9) h = 0.9;
            double[] p = {Math.cos(a) * radius, at[1], Math.sin(a) * radius};
            streak(s, p, add(p, new double[] {0, h, 0}, 1), 0.05, k % 3 == 0 ? 0xFFFFFF : LIT, 0.75 * Math.min(1, lit + cut));
        }
    }

    /** Lo del suelo: el brillo por dentro, las muescas del borde y, al secarse, las grietas. */
    private static void floor(Stage s, double[] way, double radius, double round, double knots, double lit, double dry) {
        int turn = Math.floorMod((int) Math.round(Math.atan2(way[2], way[0]) / 0.0654), 96), side = 2 * (int) Math.ceil(radius * 16) + 10, draw = (int) (round * 24), set = (int) (knots * 6), glow = (int) Math.round(lit * 5), old = (int) Math.round(dry * 5);
        s.decal(new Print(List.of("rite_floor", side, turn, draw, set, glow, old), side, side, p -> {
            for (int py = 0; py < side; py++) for (int px = 0; px < side; px++) {
                double x = px + 0.5 - side / 2.0, y = py + 0.5 - side / 2.0, r = Math.hypot(x, y) / 16, a = Math.abs(Math.atan2(y, x) - turn * 0.0654);
                a = Math.min(a % 6.2832, 6.2832 - a % 6.2832) / Math.PI;
                if (a > draw / 24.0 || r > radius + 0.25) continue;
                float any = AuraPainter.rnd(px * 31 + py, 3);
                int tooth = (int) Math.round(a * 18), rgb = 0, alpha = 0;
                boolean mark = Math.abs(a * 18 - tooth) < 0.16 && r > radius - 0.42 && r < radius - 0.16;
                if (r > radius - 0.12) { rgb = 0x5E0A12; alpha = any < 0.35 + 0.65 * (radius + 0.25 - r) / 0.37 ? 200 : 0; }           // lo que ha calado el suelo
                else if (mark || Math.abs(r - radius + 0.48) < 0.035) { rgb = AuraPainter.mix(WET, LIT, glow / 5F); alpha = 220; }   // muescas y el aro fino de dentro
                else if (set > 3 && any < 0.10 + 0.5 * glow / 5.0 * (r / radius)) { rgb = AuraPainter.mix(WET, LIT, glow / 6F); alpha = 50 + 22 * glow; }
                if (old > 0 && alpha > 0) {
                    rgb = AuraPainter.mix(rgb, DRIED, old / 5F);
                    if (AuraPainter.rnd(px / 3 * 17 + py / 3, 8) < old * 0.13) alpha = 0;
                }
                if (alpha > 0) p[py * side + px] = alpha << 24 | rgb;
            }
        }), 0, 0, 1);
    }

    // ── Los hilos ────────────────────────────────────────────────────────────

    private static double[] top(Cast c, double[] mid) { return new double[] {0, mid[1] + TOP + 0.06 * Math.sin(c.clock * 1.7), 0}; }

    /** Del borde a lo alto: una carpa de hilos rojos, con gotas que suben por ellos, y arriba el mismo dibujo, que se vuelve hacia el otro. */
    private static void threads(Stage s, Cast c, double[] mid, double[] way, double radius, double lit, double cut, double out) {
        if (c.t < RISES) return;
        double[] top = top(c, mid), side = {way[2], 0, -way[0]};
        Cast red = c.dyed(LIT);
        int bright = AuraPainter.mix(WET, LIT, (float) clamp(0.45 + 0.55 * lit));
        for (int k = 0; k < THREADS; k++) {
            double a = (k + 0.5) / THREADS * 6.2832, snap = 0.30 + 0.45 * AuraPainter.rnd(k, 6), up = snap(span(c.t, RISES + 0.012 * k, HUNG + 0.004 * k)), gone = out - snap;
            double[] foot = {Math.cos(a) * radius, mid[1] + 0.05, Math.sin(a) * radius}, head = add(top, new double[] {Math.cos(a), 0, Math.sin(a)}, 0.62);
            if (gone > 0.4) continue;
            double front = c.mine ? dot(norm(new double[] {foot[0] - s.eye()[0], 0, foot[2] - s.eye()[2]}), norm(new double[] {s.ahead()[0], 0, s.ahead()[2]})) : 0, seen = 1 - span(front, 0.70, 0.90); // por tus ojos, los de delante se apartan de la mira
            if (seen <= 0.02) continue;
            double slack = out < 0 ? 0 : 0.5 * smooth(span(out, 0, snap));
            double[][] line = rope(foot, head, slack + 0.10, out > 0 ? 0.05 * slack : 0.07 * cut * Math.sin(c.again * 70 + k), c.clock * 0.2, 7);
            if (gone > 0) { // se parte, y cada mitad se encoge por su lado
                double half = 0.5 * (1 - smooth(gone / 0.4));
                double[][] down = upto(line, half);
                double[][] rev = new double[line.length][];
                for (int i = 0; i < line.length; i++) rev[i] = line[line.length - 1 - i];
                line(s, down, 0.020, AuraPainter.mix(WET, DRIED, 0.6F), 1);
                line(s, upto(rev, half), 0.020, AuraPainter.mix(WET, DRIED, 0.6F), 1);
                continue;
            }
            line(s, upto(line, up), (0.016 + 0.016 * Math.max(lit, cut)) * (c.mine ? 0.55 : 1), out > 0 ? AuraPainter.mix(WET, DRIED, (float) span(out, 0, 0.3)) : bright, seen);
            if (up < 1) { double[][] so = upto(line, up); bulb(s, so[so.length - 1], 0.05, LIT, 1); }
            else if (out < 0 && seen > 0.9) for (int j = 0; j < 2; j++) { // las gotas, hacia arriba
                double v = (c.clock * 0.28 + k * 0.37 + j * 0.5) % 1;
                double[] p = spot(line, v);
                s.bone(MODEL, "gota", mul(move(p), scale(PX * 0.42, -PX * 0.42 * (1 + 0.5 * lit), PX * 0.42)), WET, LIT, 0.5 + 0.5 * lit);
            }
        }
        double open = snap(span(c.t, HUNG - 0.06, HUNG + 0.25)), fall = span(out, 0.35, 0.75);
        if (open <= 0 || fall >= 1) return;
        // El de arriba da un cuarto de vuelta en cada corte y vuelve.
        double spin = (1 - open) * 2.5 + (c.again >= CUT && c.again < 0.9 ? Math.PI * (1 - snap(span(c.again, CUT, 0.6))) : 0);
        double[] axis = norm(add(add(new double[] {0, 1, 0}, way, 0.55), side, 0.55 * Math.sin(c.clock * 0.9 + 1))), flat = norm(add(way, axis, -dot(way, axis))), wide = cross(axis, flat); // ladeado y cabeceando: se ve desde cualquier sitio
        double[] r = add(scaled(flat, Math.cos(spin)), wide, Math.sin(spin)), u = add(scaled(flat, -Math.sin(spin)), wide, Math.cos(spin));
        emblem(s, add(top, new double[] {0, -0.9 * fall * fall, 0}, 1), r, u, 0.95 * open * (1 - fall), 1, 1, 0.85 + 0.5 * cut, 20, AuraPainter.mix(WET, DRIED, (float) span(out, 0, 0.35)), Math.max(0.3 * (out < 0 ? 1 : 0), lit));
        if (out < 0) { bulb(s, top, 0.10 + 0.07 * lit, LIT, 1); if (c.t < HUNG + 0.5) { double own = c.t - HUNG; if (own > 0) hoop(s, red, top, 0.3 + 2.2 * smooth(own / 0.5), 0.05, 1 - own / 0.5); } }
    }

    private static void line(Stage s, double[][] path, double wide, int rgb, double alpha) { for (int i = 0; i + 1 < path.length; i++) if (length(sub(path[i + 1], path[i])) > 0.001) ribbon(s, path[i], path[i + 1], wide, plain(rgb), alpha); }

    private static double[] spot(double[][] path, double u) { double x = u * (path.length - 1); int i = Math.min(path.length - 2, (int) x); return lerp(path[i], path[i + 1], x - i); }

    /** Lo que le ata al otro: el hilo, tirante, por el que baja cada latido; el dibujo a sus pies, y tres vueltas que le suben por el cuerpo. */
    private static void tied(Stage s, Cast c, double[] far, double[] way, double lit, double cut, double out) {
        if (c.t < HUNG || out > 0.75) return;
        double go = span(c.t, HUNG, TIED), snapped = span(out, 0.20, 0.55);
        double[] top = top(c, new double[] {0, s.floor(0, 0), 0}), chest = {far[0], far[1] + c.tall, far[2]}, side = {way[2], 0, -way[0]};
        double gap = length(sub(chest, top)), shake = c.again >= CUT && c.again < 0.6 ? 0.16 * (1 - span(c.again, CUT, 0.6)) * Math.sin(c.again * 80) : 0;
        double[][] line = rope(top, chest, Math.min(0.5, gap * 0.02) + (out > 0 ? 0.8 * span(out, 0, 0.2) : 0), 0, 0, 14);
        for (int i = 1; i < 14; i++) line[i][1] += shake * Math.sin(i * 1.3);
        if (snapped > 0) line = upto(line, 1 - smooth(snapped));
        else if (go < 1) line = upto(line, go * go);
        int rgb = out > 0 ? AuraPainter.mix(WET, DRIED, (float) span(out, 0, 0.3)) : AuraPainter.mix(WET, LIT, (float) clamp(0.5 + 0.5 * lit));
        line(s, line, 0.030 + 0.03 * cut, rgb, 1);
        if (out < 0) line(s, line, 0.011 + 0.012 * cut, 0xFFC0C4, 0.9);
        if (go < 1) { bulb(s, line[line.length - 1], 0.13, LIT, 1); return; }
        // El latido que baja por él, y el corte, más deprisa.
        if (out < 0) {
            double u = ((c.t - RISES) % 1.2) / 0.45;
            if (u < 1) bulb(s, spot(line, u), 0.09, LIT, 1);
            if (c.again >= 0 && c.again < CUT + 0.05) { double v = span(c.again, 0.02, CUT + 0.03); bulb(s, spot(line, v), 0.22, LIT, 1); }
        }
        double own = c.t - TIED, grow = snap(span(own, 0, 0.35)), dry = span(out, 0, 0.4), low = s.floor(far[0], far[2]) + 0.03, size = Math.max(0.95, c.wide * 2.2);
        if (own < 0.5) { wave(s, c.dyed(LIT), new double[] {far[0], low, far[2]}, 2.0, own); flash(s, c.dyed(LIT), chest, 1.1, 0.3, 9, own); }
        if (out < 0.5) emblem(s, new double[] {far[0], low, far[2]}, scaled(way, -1), side, size * grow, 1, 1, 0.8 + 0.5 * cut, 20, AuraPainter.mix(WET, DRIED, (float) dry), lit);
        if (out < 0.3) {
            double[][] coil = coil(new double[] {far[0], far[1], far[2]}, c.wide + 0.22 - 0.06 * lit, 0.05, c.tall, 2.5, c.clock * 0.8, 30);
            line(s, upto(coil, grow * (1 - span(out, 0, 0.3))), 0.016 + 0.014 * Math.max(lit, cut), rgb, 1);
        }
    }

    // ── El corte ─────────────────────────────────────────────────────────────

    /** Se ve el hueso, y la misma raya en los dos. */
    private static void opens(Stage s, Cast c, double[] mid, double[] far, double radius) {
        double own = c.again - CUT;
        Cast red = c.dyed(LIT);
        boolean mine = c.mode != STRUCK;
        if (own < 0) { // el filo, antes de bajar
            if (mine && !c.mine) { double[] h = c.hand(s, 1); streak(s, add(h, new double[] {0, 0.05, 0}, 1), add(h, scaled(c.aim, 0.45), 1), 0.05, 0xFFFFFF, span(c.again, 0, CUT)); }
            return;
        }
        // A quien se corta se le apaga el cuerpo y se le enciende el esqueleto, a dos parpadeos.
        boolean on = own < 0.11 || own > 0.15 && own < 0.26;
        if (on && !c.mine) {
            for (int i = 0; i < 6; i++) {
                double[] b = Doll.BOX[i];
                double x = b[0] + b[3] / 2, y = b[1] + b[4] / 2, z = b[2] + b[5] / 2;
                s.limb(i, mul(c.body[i], mul(mul(move(x, y, z), scale(1.10, 1.03, 1.16)), move(-x, -y, -z))), 0x100408);
            }
            bones(s, c, 1.0);
        }
        // Su corte: una raya corta en la palma, un hilo que cae y nada más.
        if (mine && !c.mine && own < 0.45) {
            double[] palm = c.hand(s, -1), way = norm(add(scaled(s.right(), 1), s.up(), 0.5));
            streak(s, add(palm, way, -0.42 * (1 - own / 0.45)), add(palm, way, 0.42 * (1 - own / 0.45)), 0.035, own < 0.08 ? 0xFFFFFF : LIT, 1 - own / 0.45);
            double y = Math.max(mid[1] + 0.05, palm[1] - 9 * own * own);
            line(s, new double[][] {palm, new double[] {palm[0], y, palm[2]}}, 0.014, LIT, 1 - span(own, 0.25, 0.45));
        }
        if (own < 0.6) wave(s, red, mid, radius, own);
        // Y al otro, la misma raya, del tamaño de él.
        double late = own - 0.03;
        if (late < 0) return;
        double[] chest = {far[0], far[1] + c.tall, far[2]}, near = norm(sub(s.eye(), chest)), a = norm(add(scaled(s.right(), 1), s.up(), 0.75));
        double size = (0.75 + c.wide * 1.1) * (0.5 + 0.5 * snap(span(late, 0, 0.06))), left = 1 - smooth(span(late, 0.20, 0.75));
        double[] at = add(chest, near, c.wide + 0.25);
        if (late < 0.16) { streak(s, add(at, a, -1.9 * size), add(at, a, 1.9 * size), 0.16, 0xFFFFFF, 1); streak(s, add(at, a, 1.9 * size), add(at, a, -1.9 * size), 0.16, 0xFFFFFF, 1); }
        if (left > 0) { streak(s, add(at, a, -1.35 * size), add(at, a, 1.35 * size), 0.085 * left, LIT, left); streak(s, add(at, a, 1.35 * size), add(at, a, -1.35 * size), 0.085 * left, LIT, left); }
        flash(s, red, at, 1.2, 0.3, 17, late);
        // A su alrededor, los hilos del dibujo de sus pies pegan un tirón hacia arriba.
        double pull = Math.sin(Math.PI * Math.min(1, late / 0.35));
        if (late < 0.35) for (int k = 0; k < 10; k++) { double b = k * 0.6283, r = Math.max(0.95, c.wide * 2.2); double[] p = {far[0] + Math.cos(b) * r, s.floor(far[0], far[2]) + 0.05, far[2] + Math.sin(b) * r}; line(s, new double[][] {p, add(p, new double[] {-0.25 * Math.cos(b), (1.2 + 1.3 * AuraPainter.rnd(k, 2)) * pull, -0.25 * Math.sin(b)}, 1)}, 0.022, LIT, 1 - late / 0.35 * 0.5); }
        for (int k = 0; k < 9; k++) { // las gotas que no caen: se van hacia quien dibujó el círculo
            double u = late / (0.45 + 0.02 * k);
            if (u >= 1) continue;
            double[] side = {Math.cos(k * 2.4) * 0.7, 0.5 + 0.5 * AuraPainter.rnd(k, 5), Math.sin(k * 2.4) * 0.7}, home = add(chest, norm(sub(mid, far)), 2.2), p = bend(chest, add(chest, side, 1), add(home, side, 0.8), home, u);
            s.bone(MODEL, "gota", mul(move(p), scale(PX * 0.6 * (1 - u))), WET, LIT, 0.9);
        }
    }

    /** El esqueleto de quien lo lanza, en la postura en la que esté. */
    private static void bones(Stage s, Cast c, double glow) {
        String[] which = {"craneo", "torax", "largo", "largo", "largo", "largo"};
        for (int i = 0; i < 6; i++) {
            double off = i == 2 ? -1 : i == 3 ? 1 : 0;
            s.bone(MODEL, which[i], mul(worn(mul(c.body[i], move(off, 0, 0))), i == 0 ? mul(move(0, -0.6, 0), scale(1.40, 1.30, 1.52)) : i == 1 ? scale(1.12, 1.0, 1.55) : scale(1.35, 1.03, 1.9)), 0xFFFFFF, 0xFFF2E8, glow);
        }
    }

    // ── El final ─────────────────────────────────────────────────────────────

    /** Se ha secado. Cada trozo se abarquilla, se suelta del suelo y sube dando vueltas, hasta que no queda más que la última gota. */
    private static void lifts(Stage s, Cast c, double[] mid, double[] way, double radius, double out) {
        double[] side = {way[2], 0, -way[0]};
        for (int k = 0; k < 96; k++) {
            double a, r;
            if (k < 62) { a = k * 6.2832 / 62; r = radius; }
            else if (k < 86) { double b = (k - 62) * 6.2832 / 12, x = 0.6 * radius * (k < 74 ? 1 : -1) + 0.2 * radius * Math.cos(b), z = 0.2 * radius * Math.sin(b); a = Math.atan2(z, x); r = Math.hypot(x, z); }
            else { double x = (k - 90.5) / 5 * 0.4 * radius; a = x < 0 ? Math.PI : 0; r = Math.abs(x); }
            double wait = 0.42 + 0.55 * (1 - Math.cos(a)) / 2 + 0.22 * AuraPainter.rnd(k, 1), own = out - wait, life = 0.95 + 0.35 * AuraPainter.rnd(k, 2);
            if (out < 0.38 || own > life) continue;
            double u = Math.max(0, own / life), turn = a + 1.9 * u * u * (0.7 + 0.6 * AuraPainter.rnd(k, 3)), wide = r * (1 - (c.mine ? 0 : 0.35) * u) + 0.25 * Math.sin(u * 6 + k) * u, curl = smooth(span(out, 0.30, wait));
            double[] p = add(add(new double[] {0, mid[1] + 0.05 + 0.05 * curl + 3.0 * Math.pow(u, 1.5), 0}, way, wide * Math.cos(turn)), side, wide * Math.sin(turn));
            double size = 1.25 * (1 - smooth(span(u, 0.55, 1)));
            if (c.mine) size *= 0.55 * span(length(sub(p, s.eye())), 1.3, 2.4); // por tus ojos, lejos de la cara
            if (size <= 0.03) continue;
            s.bone(MODEL, "escama_" + k % 3, mul(move(p), mul(turn(0.5 * curl + u * 5 * (k % 2 == 0 ? 1 : -1), a + k, u * 4), scale(PX * size))), AuraPainter.mix(DRIED, 0x7A2A20, AuraPainter.rnd(k, 4)), LIT, 0);
            if (k % 4 == 0 && u > 0.1) fleck(s, c.dyed(LIT), add(p, new double[] {0, 0.06, 0}, 1), 0.12, (float) (0.8 * (1 - u)));
        }
        // La última: cae de lo alto, y con ella se acaba.
        double own = out - 1.15;
        if (own < 0) return;
        double y = TOP - 0.9 - 0.5 * 22 * own * own, land = Math.sqrt(2 * (TOP - 0.9) / 22);
        if (own < land) s.bone(MODEL, "gota", mul(move(0, mid[1] + y, 0), scale(PX * 1.1, PX * 1.6, PX * 1.1)), WET, LIT, 0.9);
        else {
            double rest = (own - land) / 0.65;
            if (rest < 1) { hoop(s, c.dyed(LIT), new double[] {0, mid[1] + 0.05, 0}, 0.1 + 1.5 * smooth(rest), 0.04, 1 - rest); hoop(s, c.dyed(LIT), new double[] {0, mid[1] + 0.05, 0}, 0.1 + 0.8 * smooth(rest), 0.03, 1 - rest); }
        }
    }
}
