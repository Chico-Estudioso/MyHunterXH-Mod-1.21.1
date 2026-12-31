package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Puño a distancia. Cargar: el puño de aura se monta sobre el tuyo, de la muñeca a los nudillos. Lanzar: se suelta girando como un tornillo, con sus alerones cerrados y dos hilos que le dan vueltas.
 * Golpear: se aplasta contra el pecho y suelta un anillo. Desaparecer: se deshace en luces hacia delante. Cargado del todo atraviesa y sigue un trecho.
 */
public final class PunchFx extends ShotFx {

    static final String MODEL = "nen_punch_ranged";
    static final double SQUASH = 0.16, FADE = 0.34;

    public PunchFx() { super(0.07, 36, 12, 60); }

    @Override public double ends(Cast c) { return spent(c) + FADE; }
    @Override public boolean pierces() { return true; }

    /** Cuándo empieza a deshacerse. */
    private double spent(Cast c) {
        double hit = hit(c);
        return c.struck == null ? hit : goes(c, hit) ? c.gone < 0 ? hit + 4.5 : c.gone : hit + SQUASH;
    }
    @Override public double hands() { return 0.35; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - hit(c); return c.struck == null || t < 0 ? 0 : 0.16 * Math.max(0, 1 - t / 0.2); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.3, "block.amethyst_block.step", 0.6F, 0.8F), new Cue(When.CHARGE, 1, "block.amethyst_block.chime", 0.8F, 0.8F), new Cue(When.LOOSE, 0, "entity.breeze.shoot", 0.8F, 1.3F),
            new Cue(When.HIT, 0, "entity.player.attack.strong", 1.2F, 0.7F), new Cue(When.HIT, 0.02, "block.amethyst_block.break", 0.8F, 0.7F));

    @Override public Look aura(Cast c) { return c.t > 0.25 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, c.t < 0 ? 0.12 + 0.20 * c.charge : 0.2)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, u = span(c.t, leave, hit), size = (c.mine && c.t < leave ? 0.36 : 1) * (0.62 + 0.42 * c.charge), left = 1 - span(c.t, spent(c), spent(c) + FADE);
        boolean goes = goes(c, hit);
        double bitten = after; // desde la última vez que ha dado
        for (double[] b : c.bites) if (c.t >= b[3]) bitten = Math.min(bitten, c.t - b[3]);
        double[] hand = c.hand(s, 1), goal = goal(c, hand, far, 0.5), way = norm(c.t < leave ? c.aim : sub(goal, hand)), at = after < 0 ? at(c, hand, goal) : goal;
        if (after > SQUASH && c.charge > 0.5 && c.struck != null && c.flown == null) at = add(goal, way, 7 * (after - SQUASH)); // cargado, lo atraviesa
        if (after >= 0 && goes) at = c.flown;
        int tint = AuraPainter.mix(0xF4EFEA, c.rgb, 0.30F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        double wind = c.t < 0 ? 0 : c.t < leave ? -0.10 * smooth(c.t / leave) : 0, flat = after < 0 ? 1 : 1 - 0.42 * Math.exp(-bitten * 11), roll = c.t < leave ? 0 : after < 0 ? u * length(sub(goal, hand)) * 1.5 : length(sub(goes ? at : goal, hand)) * 1.5, long_ = c.t < leave ? 1 : after < 0 ? 1.22 : flat;
        double[] m = mul(facing(add(at, way, wind + (c.t < leave ? 0.16 * size : 0)), way, roll), scale(PX * size * (2 - flat), PX * size * (2 - flat), PX * size * long_));
        double heat = after >= 0 ? 0.4 * Math.exp(-bitten * 9) : 0, grown = c.t < 0 ? 0.12 + 0.88 * c.charge : 1;
        // De la muñeca a los nudillos; los alerones, los últimos, y al salir se cierran.
        s.bones(MODEL).forEach((bone, p) -> {
            int fin = number(bone);
            double in = snap(fin >= 0 ? span(grown, 0.62 + 0.08 * fin, 0.76 + 0.08 * fin) : bone.equals("wrist") ? span(grown, 0, 0.2) : bone.equals("fist") ? span(grown, 0.12, 0.5) : span(grown, 0.45, 0.65));
            if (in <= 0 || left <= 0) return;
            double shut = c.t < leave ? 0.25 * Math.sin(c.since * 5 + fin) : -0.35;
            double[] own = mul(seat(p, 16, 1), fin >= 0 ? mul(turn(0, 0, -fin * Math.PI / 2), turn(shut, 0, 0)) : scale(1));
            s.bone(MODEL, bone, mul(m, mul(own, scale(in * (0.35 + 0.65 * left)))), tint, shine, 0.55 + heat);
        });
        if (c.t < 0) gather(s, c, hand, 0.10F + 0.16F * c.charge, c.mine ? 0.35 : 1);
        double ending = goes ? c.t - spent(c) : after;
        if (u > 0 && ending < 0.1) {
            double[] back = add(at, way, -Math.min(2.6, length(sub(at, hand)))), x = norm(cross(way, new double[] {0.01, 1, 0})), y = cross(x, way);
            trail(s, c, back, at, 0.42 * size, (float) (0.9 * (1 - span(ending, 0, 0.1))));
            // La rosca que va dejando.
            for (int arm = 0; arm < 2; arm++) for (int k = 0; k < 9; k++) {
                double d = 0.32 * k, a = roll - d * 2.3 + arm * Math.PI, e = a - 0.32 * 2.3, r = 0.36 * size * (1 + 0.10 * k);
                if (d + 0.32 > length(sub(at, hand)) || c.mine && length(sub(at, hand)) - d < 1.6) break;
                double[] p = add(add(add(at, way, -d), x, r * Math.cos(a)), y, r * Math.sin(a)), q = add(add(add(at, way, -d - 0.32), x, r * 1.1 * Math.cos(e)), y, r * 1.1 * Math.sin(e));
                streak(s, p, q, 0.05 * (1 - k / 10.0), arm == 0 ? c.pale() : c.vivid(), 0.9 * (1 - k / 9.0));
            }
        }
        if (c.t >= 0 && c.t < 0.3 && !c.mine) wave(s, c, add(hand, way, 0.45), scaled(norm(cross(way, new double[] {0.01, 1, 0})), 0.9), scaled(cross(norm(cross(way, new double[] {0.01, 1, 0})), way), 0.9), c.t * 1.4, 0.8);
        if (left < 1) flecks(s, c, at, 7, 40, (float) left, 1);
        if (c.struck == null || after < 0) return;
        double[] x = norm(cross(way, new double[] {0.01, 1, 0}));
        for (double[] b : c.bites) {
            flash(s, c, b, 0.65 + 0.4 * c.charge, 0.5, 9, c.t - b[3]);
            wave(s, c, b, scaled(x, 1.1 + 0.7 * c.charge), scaled(cross(x, way), 1.1 + 0.7 * c.charge), (c.t - b[3]) * 1.3, 0.9);
        }
        flash(s, c, goal, 0.65 + 0.4 * c.charge, 0.5, 1, after);
        wave(s, c, goal, scaled(x, 1.1 + 0.7 * c.charge), scaled(cross(x, way), 1.1 + 0.7 * c.charge), after * 1.3, 0.9);
        ring(s, c.struck, 7, 0.3, 1.0, 0.24, 0xA8977F, 4, after / 0.45);
    }
}
