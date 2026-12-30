package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Cadena del Juicio. Lanzar: una sola cadena, con su hoja, que sale hacia un lado. Vuela: tuerce ella sola hasta encontrar a quien busca. Golpear: se clava en el pecho y le da una vuelta. Dura: se
 * suelta de la mano y él se queda con ella puesta lo que le dure la flojera. Desaparecer: eslabón a eslabón, hacia arriba.
 */
public final class JudgmentFx extends HatsuFx {

    static final String MODEL = "judgment_chain";
    static final double LEAVE = 0.08, SPEED = 28, STEP = 9, SIZE = 0.62, WRAP = 0.30, LOOSE = 0.75, FADE = 0.7, FLY = 48;

    /** Cuándo llega: a la velocidad del proyectil de verdad, y contando la vuelta que da. */
    static double hit(Cast c) {
        double takes = (c.struck == null ? FLY : length(c.struck) * 1.12) / SPEED;
        return c.landed < 0 ? LEAVE + takes : c.struck == null ? c.landed : Math.max(c.landed, LEAVE + 0.75 * takes);
    }

    /** Lo que se queda puesta. En una pared, nada: se suelta. */
    static double stays(Cast c) { return c.wall ? LOOSE : Math.max(LOOSE, c.lasts); }

    @Override public double lands(Cast c) { return hit(c); }
    @Override public double flies() { return FLY; }
    @Override public boolean busy(Cast c) { return c.t < hit(c) + LOOSE; }
    @Override public double ends(Cast c) { return hit(c) + (c.struck == null ? 0.5 : stays(c) + FADE); }
    @Override public double hands() { return 0.6; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.chain.place", 1.0F, 1.2F), new Cue(When.LOOSE, LEAVE, "item.trident.throw", 0.9F, 1.3F),
            new Cue(When.HIT, 0, "item.trident.hit", 1.0F, 1.1F), new Cue(When.HIT, WRAP * 0.4, "block.chain.place", 1.0F, 0.8F), new Cue(When.HIT, WRAP, "block.chain.place", 1.0F, 0.6F));
    @Override public double shock(Cast c) { return c.struck == null || c.t < hit(c) ? 0 : 0.2 * Math.max(0, 1 - (c.t - hit(c)) / 0.2); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > hit(c) + LOOSE ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.20)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, u = span(c.t, LEAVE, hit);
        boolean air = c.struck == null;
        double[] hand = c.hand(s, 1), aim = norm(c.aim), side = norm(cross(aim, new double[] {0, 1, 0}));
        if (air) u = c.flown != null ? clamp(c.t / LEAVE) : span(Math.min(c.t, hit), LEAVE, LEAVE + FLY / SPEED);
        double[] goal = air ? c.flown != null ? c.flown : add(hand, aim, FLY) : add(c.chest(), new double[] {0, 0.05, 0}, 1), to = norm(sub(goal, hand));
        double far = length(sub(goal, hand)), wide = Math.min(2.4, 0.35 * far) * c.side;
        double[] b = add(add(add(hand, aim, far * 0.35), side, wide * 1.5), new double[] {0, 1, 0}, 0.9), d = add(add(goal, side, wide * 1.1), new double[] {0, 1, 0}, 1.5);
        if (!air) goal = add(goal, norm(sub(goal, d)), -c.wide - 0.1); // la hoja entra por donde viene
        int tint = AuraPainter.mix(0xE6E9E6, c.rgb, 0.30F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        double heat = 0.35 + 0.65 * Math.exp(-Math.max(0, after) * 5);
        // De la mano a la hoja: el camino por donde ha venido, que al clavarse se tensa de golpe.
        double tight = smooth(after / 0.14), pluck = after < 0 ? 0 : 0.10 * Math.exp(-after * 7) * Math.sin(after * 80), gone = air ? span(after, -0.05, 0.4) : span(after, LOOSE - 0.25, LOOSE);
        if (gone < 1) {
            double[][] path = new double[29][];
            for (int i = 0; i <= 28; i++) {
                double k = i / 28.0, curl = 0.10 * (1 - k) * k * 4 * Math.sin(k * 16 - c.t * 40) * (1 - tight);
                path[i] = add(lerp(bend(hand, b, d, goal, k * u), add(lerp(hand, goal, k * u), new double[] {0, -0.12 - pluck, 0}, 4 * k * (1 - k)), tight), side, curl);
            }
            chain(s, c, MODEL, path, STEP, SIZE, k -> after > WRAP && !air ? 1 - clamp(gone * 2 - k) : 1 - clamp(gone * 2 - k), tint, shine, heat);
            if (after < 0.1) trail(s, c, path[(int) (28 * 0.55)], path[28], 0.26, (float) (0.8 * (1 - span(after, 0, 0.1))));
        }
        if (after < 0 || air) return;
        double[] at = lerp(hand, goal, 1);
        flash(s, c, at, 0.85, 0.4, 1, after);
        if (c.wall) return;
        // Una vuelta al pecho y otra a los brazos: es lo que se le queda.
        double on = snap(after / WRAP), left = 1 - span(after, stays(c), stays(c) + FADE), start = Math.atan2(goal[0] - c.target[0], goal[2] - c.target[2]), beat = 0.012 * Math.sin(c.t * 5);
        if (on > 0.05) chain(s, c, MODEL, reversed(coil(c.target, c.wide + 0.17 + beat, c.tall + 0.08, c.tall - 0.42, 2.0 * on, start, 44)), STEP, SIZE * 0.92, k -> clamp(left * 2 - (1 - k)), tint, shine, 0.30 + 0.12 * Math.sin(c.t * 5) + 0.5 * Math.exp(-after * 5));
        double r = c.wide + 0.02;
        if (left > 0) s.bone(MODEL, "tip", mul(facing(add(add(c.target, new double[] {0, c.tall + 0.10, 0}, 1), new double[] {Math.sin(start), 0, Math.cos(start)}, r + 0.42), new double[] {-Math.sin(start), -0.15, -Math.cos(start)}, 0.5), scale(PX * SIZE * 1.15 * left)), tint, shine, heat);
    }

    /** Del revés: así la cadena crece desde el pecho. */
    static double[][] reversed(double[][] path) {
        double[][] out = new double[path.length][];
        for (int i = 0; i < path.length; i++) out[i] = path[path.length - 1 - i];
        return out;
    }
}
