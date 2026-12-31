package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Cristal. Lanzar: un punto de luz va de la frente al sitio elegido. Golpear: del suelo saltan doce esquirlas y se cierran alrededor de un ojo. Dura: flota y gira despacio, el ojo busca a quien
 * tenga más cerca y de vez en cuando manda un aro por el suelo. Segundo tiempo: alguien se acerca, el ojo se abre del todo y las esquirlas salen como agujas, hasta donde hace daño.
 */
public final class CrystalFx extends HatsuFx {

    static final String MODEL = "aura_sense";
    /** Cuándo llega la luz, cuándo se ha cerrado el cristal, cada cuánto mira y lo que duran las agujas. */
    static final double FLY = 0.16, SHUT = 0.46, LOOK = 1.6, NEEDLES = 0.75, HIGH = 1.05, SIZE = 0.92;

    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public double ends(Cast c) { return c.again >= 0 ? c.t - c.again + NEEDLES : c.alive ? SHUT + 0.3 : c.lasts + 0.5; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.amethyst_block.resonate", 0.6F, 1.8F), new Cue(When.LOOSE, FLY, "block.amethyst_cluster.place", 1.0F, 0.8F), new Cue(When.LOOSE, SHUT, "block.amethyst_block.chime", 1.2F, 1.3F),
            new Cue(When.AGAIN, 0, "block.amethyst_cluster.break", 1.4F, 0.7F), new Cue(When.AGAIN, 0.02, "entity.generic.explode", 0.7F, 1.5F));

    @Override public double shock(Cast c) { return c.again < 0 ? 0 : 0.3 * Math.max(0, 1 - c.again / 0.3); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.3 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.14)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] spot = c.wall || c.struck == null ? c.struck == null ? new double[] {0, 0, 4} : c.struck : new double[] {c.struck[0], c.struck[1], c.struck[2]};
        if (!c.alive) spot = new double[] {0, 0, 3.4}; // en el ensayo, delante de quien se va a acercar
        spot = new double[] {spot[0], s.floor(spot[0], spot[2]), spot[2]};
        if (c.t < FLY) {
            double[] brow = c.mine ? add(s.eye(), s.ahead(), 0.8) : add(at(c.body[0], new double[] {0, -5, -5}), new double[] {0, 0.05, 0}, 1), to = add(spot, new double[] {0, 0.2, 0}, 1), up = {0, 1.2, 0};
            double u = c.t / FLY, w = Math.max(0, u - 0.25);
            double[] p = add(lerp(brow, to, u), up, 4 * u * (1 - u)), q = add(lerp(brow, to, w), up, 4 * w * (1 - w));
            streak(s, p, q, 0.07, c.pale(), 1);
            s.sprite(p, 0.16, 0.16, DomeFx.core(c), 0xFFFFFF, 1);
            return;
        }
        if (c.again >= 0) burst(s, c, spot, c.again);
        else if (!c.alive) crystal(s, c, spot, span(c.t, FLY, SHUT), 1 - span(c.t, c.lasts, c.lasts + 0.5), c.t, c.target);
        if (c.t < FLY + 0.5) ring(s, spot, 7, 0.25, 0.7, 0.20, 0xB9A8AE, 2, (c.t - FLY) / 0.5);
        flash(s, c, add(spot, new double[] {0, HIGH, 0}, 1), 0.65, 0.3, 1, c.t - SHUT);
    }

    /** El de verdad, en el cero: {@code c.t} son los segundos que lleva puesto. */
    public static void stand(Stage s, Cast c, double left, double[] prey) { crystal(s, c, new double[] {0, 0, 0}, span(c.t, FLY, SHUT), left, c.t, prey); }

    /** El cristal, entero o cerrándose. El mismo en el ensayo y en el juego. {@code prey}: los pies de quien tiene cerca, o null. */
    static void crystal(Stage s, Cast c, double[] spot, double born, double left, double time, double[] prey) {
        if (born <= 0 || left <= 0) return;
        double turn = time * 0.7, bob = 0.07 * Math.sin(time * 2), pulse = (time % LOOK) / LOOK, open = Math.exp(-pulse * 6), near = prey == null ? 0 : 1 - span(Math.hypot(prey[0] - spot[0], prey[2] - spot[2]), 2.5, 5);
        double[] mid = {spot[0], spot[1] + HIGH + bob, spot[2]};
        int tint = AuraPainter.mix(0xF2E6EC, c.rgb, 0.34F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F);
        s.bones(MODEL).forEach((bone, p) -> {
            if (bone.equals("eye") || bone.equals("pupil")) return;
            int k = bone.charAt(bone.length() - 1) - '0', high = bone.startsWith("up") ? 1 : -1;
            // Las esquirlas saltan del suelo y encajan girando; luego respiran, y se separan un poco cuando el ojo mira.
            double u = snap(span(born, 0.05 * k, 0.65 + 0.05 * k)), a = turn + (1 - u) * 2.6, gap = (0.06 * open + 0.10 * near) * high + 0.02 * Math.sin(time * 2.6 + k);
            double[] m = mul(mul(move(mid), turn(0, a, 0)), scale(PX * SIZE * (0.35 + 0.65 * left)));
            double out = 1 + 1.4 * (1 - u) + 0.10 * open + 0.16 * near;
            double[] q = {p[0] * out, (p[1] - 16) + gap / PX - (1 - u) * 15, p[2] * out};
            s.bone(MODEL, bone, mul(mul(m, move(q)), turn(0, -k * 1.0472, 0)), tint, shine, 0.10 + 0.35 * open);
        });
        // El ojo busca a quien tenga más cerca.
        double[] look = prey == null ? new double[] {Math.sin(time * 0.9), 0, Math.cos(time * 0.9)} : norm(sub(add(prey, new double[] {0, 1.2, 0}, 1), mid));
        double wide = snap(span(born, 0.5, 1)) * left * (1 + 0.18 * open + 0.25 * near);
        double[] e = mul(facing(mid, look, 0), scale(PX * SIZE * wide));
        s.bone(MODEL, "eye", e, 0xFFFFFF, AuraPainter.mix(shine, 0xFFFFFF, 0.35F), 1);
        s.bone(MODEL, "pupil", mul(mul(e, move(0, 0, -3.4)), scale(1 + 1.2 * near, 1, 1)), 0x3A2030, shine, 0);
        if (born >= 1 && time - pulse * LOOK > 0.3) wave(s, c, spot, 2.6, pulse * LOOK);
        if (left < 1) flecks(s, c, mid, 8, 4, (float) left, 0.8F);
    }

    /** Las doce esquirlas, en todas direcciones, hasta donde hace daño. */
    private static void burst(Stage s, Cast c, double[] spot, double ago) {
        double[] mid = {spot[0], spot[1] + HIGH, spot[2]};
        double left = 1 - span(ago, 0.35, NEEDLES), far = (c.reach > 0 ? c.reach : 5) * (1 - Math.pow(1 - span(ago, 0, 0.30), 2.2));
        int tint = AuraPainter.mix(0xF2E6EC, c.rgb, 0.34F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.55F);
        flash(s, c, mid, 2.0, 0.4, 9, ago);
        wave(s, c, spot, c.reach > 0 ? c.reach : 5, ago);
        int n = 0;
        for (String bone : s.bones(MODEL).keySet()) {
            if (bone.equals("eye") || bone.equals("pupil")) continue;
            double a = n * 0.5236 * 5, b = n % 3 == 0 ? 0.55 : n % 3 == 1 ? 0.12 : -0.12;
            double[] dir = {Math.sin(a) * Math.cos(b), Math.sin(b), Math.cos(a) * Math.cos(b)}, p = add(mid, dir, 0.4 + far);
            p[1] = Math.max(s.floor(p[0], p[2]) + 0.10, p[1] - 1.2 * ago * ago * 4);
            if (left > 0) s.bone(MODEL, bone, mul(facing(p, dir, ago * 20), mul(turn(-1.57, 0, 0), scale(PX * 0.62 * left, PX * 1.15 * left, PX * 0.62 * left))), tint, shine, 0.7);
            if (ago < 0.40) streak(s, p, add(p, dir, -Math.min(far, 1.6)), 0.07 * (1 - ago / 0.4), c.pale(), 0.95);
            if (left < 1) flecks(s, c, p, 3, n * 5, (float) left, 1);
            n++;
        }
    }
}
