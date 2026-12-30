package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Dragón Dive. Lanzar: la cabeza sale de entre las manos y va creciendo. Vuela: recta, con el cuerpo detrás ondulando. Golpear: abre la boca al llegar, muerde, se para un instante y revienta.
 * Desaparecer: el cuerpo sigue entrando en la explosión hasta la cola y se deshace en luz.
 */
public final class DragonFx extends HatsuFx {

    static final String MODEL = "rhythm_echo";
    /** La velocidad del proyectil de verdad, en bloques por segundo, y lo largo que es el cuerpo. */
    static final double LEAVE = 0.10, SPEED = 23, LONG = 7.5, SIZE = 0.92, BITE = 0.05, BREAK = 0.17;

    static double hit(Cast c) { return LEAVE + (c.struck == null ? 40 : length(c.struck)) / SPEED; }

    @Override public double ends(Cast c) { return hit(c) + 1.7; }
    @Override public double hands() { return 0.6; }
    @Override public double shock(Cast c) { double t = c.t - hit(c) - BREAK; return c.struck == null || t < 0 ? 0 : 0.8 * Math.max(0, 1 - t / 0.5); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.45 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.34 * (1 - c.t / 0.45) + 0.05)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, broke = after - BREAK;
        double[] hand = c.mine ? add(add(s.eye(), s.up(), -0.45), s.ahead(), 0.9) : lerp(c.hand(s, 1), c.hand(s, -1), 0.5), aim = norm(c.aim);
        double[] goal = c.struck == null ? add(hand, aim, 40) : add(new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]}, norm(sub(new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]}, hand)), -0.55);
        double[] way = norm(sub(goal, hand)), side = norm(cross(way, new double[] {0, 1, 0})), up = cross(side, way);
        double whole = length(sub(goal, hand)), head = c.t < LEAVE ? 0.35 * c.t / LEAVE : Math.min(whole, 0.35 + (c.t - LEAVE) * SPEED), run = c.t < LEAVE ? 0.35 * c.t / LEAVE : 0.35 + (Math.min(c.t, hit + BITE) - LEAVE) * SPEED + Math.max(0, after - BITE - 0.07) * SPEED * 0.8;
        int tint = AuraPainter.mix(0xE9E4EE, c.rgb, 0.46F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.38F);
        double grown = smooth(0.25 + head / 1.8);
        // El cuerpo: tramos a pasos iguales por donde ha pasado la cabeza. Lo que ya ha entrado en la explosión no se dibuja.
        double pace = 9.6 * PX * SIZE;
        for (int k = 1; k * pace < LONG; k++) {
            double back = k * pace + 0.45, along = run - back;
            if (along < 0.05 || along > whole) continue;
            double taper = Math.min(1, (LONG - back + 0.9) / 3.2), out = Math.min(1, along / 1.6), size = SIZE * (0.45 + 0.5 * taper) * (0.35 + 0.65 * out);
            double[] at = wavy(hand, way, side, up, along, back, c.t), next = wavy(hand, way, side, up, along + 0.2, back - 0.2, c.t);
            boolean last = (k + 1) * pace >= LONG;
            double roll = 0.35 * Math.sin(back * 0.9 - c.t * 15);
            s.bone(MODEL, last ? "tail" : "seg", mul(facing(at, sub(next, at), roll), scale(PX * size)), tint, shine, 0.45 + 0.2 * Math.sin(back * 2 - c.t * 20));
        }
        if (broke < 0) {
            double[] at = add(wavy(hand, way, side, up, head, 0, c.t), way, after > 0 ? 0.05 * Math.sin(c.t * 170) : 0);
            // La boca se abre los dos últimos bloques y se cierra de golpe.
            double open = c.t < LEAVE ? 0.15 : after < 0 ? 0.22 + 0.10 * Math.sin(c.t * 14) + 0.75 * smooth(1 - (whole - head) / 2.6) : 0.97 * (1 - Math.pow(clamp(after / BITE), 2)) + 0.08, nod = 0.35 * open;
            double[] m = mul(mul(facing(at, way, 0.08 * Math.sin(c.t * 9)), turn(nod * 0.55, 0, 0)), scale(PX * SIZE * 1.12 * grown * (1 + (after > BITE ? 0.10 * (after - BITE) / (BREAK - BITE) : 0))));
            s.bone(MODEL, "head", m, tint, shine, 0.6 + (after > 0 ? 0.4 : 0));
            float[] p = s.bones(MODEL).get("jaw");
            s.bone(MODEL, "jaw", mul(m, mul(move(p[0], p[1] - 16, p[2]), turn(-open, 0, 0))), tint, shine, 0.6 + (after > 0 ? 0.4 : 0));
            if (c.t > LEAVE) trail(s, c, add(hand, way, Math.max(0, head - 4.5)), at, 0.75, 0.55F);
        }
        flash(s, c, hand, 0.9, 0.2, 9, c.t - LEAVE * 0.5);
        if (c.struck == null || after < BITE) return;
        flash(s, c, goal, 1.3, 0.8, 1, after - BITE);
        if (broke < 0) return;
        // Revienta: hasta cuatro bloques, que es a quien alcanza.
        double left = 1 - span(broke, 0.55, 1.3);
        flash(s, c, goal, 3.0, 0.8, 51, broke);
        dome(s, c, goal, c.reach * (1 - Math.pow(1 - span(broke, 0, 0.22), 2.4)), -99, 0.95 * (1 - span(broke, 0.16, 0.40)), span(broke, 0.08, 0.40));
        if (c.spot != null) {
            cracks(s, c, c.spot[0], c.spot[2], Math.min(20, 2 * Math.max(3, c.crater)), 0, (float) Math.min(1, broke / 0.12), (float) Math.max(0, 1 - broke / 0.6), 1 - smooth((broke - 0.6) / 0.6));
            wave(s, c, new double[] {goal[0], c.spot[1], goal[2]}, c.reach, broke);
            if (c.crater > 0) crater(s, c, broke, 0.3); else dust(s, c, c.spot, c.reach, 24, 0xA8977F, broke, 0.3);
        }
        for (int k = 0; k < 14 && left > 0; k++) { // las escamas, que suben hechas luz
            double a = AuraPainter.rnd(c.seed + k, 1) * 6.2832, d = 0.5 + 2.2 * AuraPainter.rnd(c.seed + k, 2) * Math.min(1, broke / 0.3);
            fleck(s, c, add(goal, new double[] {Math.cos(a) * d, 0.3 + 1.8 * broke * (0.5 + AuraPainter.rnd(c.seed + k, 3)), Math.sin(a) * d}, 1), 0.42, (float) left);
        }
    }

    /** Por dónde pasa el cuerpo: la cabeza casi no se aparta de la línea, y cuanto más atrás, más ondula. */
    private static double[] wavy(double[] from, double[] way, double[] side, double[] up, double along, double back, double t) {
        double much = 0.10 + 0.34 * Math.min(1, back / 2.5), near = Math.min(1, along / 1.5), a = back * 1.45 - t * 16;
        return add(add(add(from, way, along), side, much * near * Math.sin(a)), up, much * 0.7 * near * Math.cos(a * 0.8) + 0.05);
    }
}
