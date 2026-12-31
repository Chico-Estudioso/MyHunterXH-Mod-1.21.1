package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Varita del Choque. Lanzar: la vara aparece en la mano y la bola da una vuelta por encima de la cabeza. Golpear: cae como una maza, abre el suelo y lo clava. Espera: la bola vuelve a la vara y
 * cuelga, dando vueltas despacio y señalándolo. Segundo toque: sube desde abajo y lo manda por los aires. Desaparecer: cuenta a cuenta, hacia la mano.
 */
public final class DowsingFx extends HatsuFx {

    static final String MODEL = "dowsing_chain";
    /** Cuándo cae, cuándo vuelve a la vara, y cuándo da el segundo golpe. */
    static final double HIT = 0.24, BACK = 0.55, HOME = 0.90, UP = 0.14, FADE = 0.55, STEP = 5.4, SIZE = 0.62;

    @Override public double ends(Cast c) { return (c.again >= 0 ? c.t - c.again + 0.75 : Math.max(HOME, c.lasts)) + FADE; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < HOME || c.again >= 0 && c.again < 0.9; }
    @Override public double hands() { return 99; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.chain.place", 1.0F, 1.0F), new Cue(When.LOOSE, 0.06, "entity.player.attack.sweep", 0.9F, 0.6F),
            new Cue(When.HIT, HIT, "item.mace.smash_ground", 1.0F, 0.9F), new Cue(When.HIT, BACK, "block.chain.step", 1.0F, 0.8F), new Cue(When.AGAIN, 0, "entity.player.attack.sweep", 0.9F, 0.8F),
            new Cue(When.AGAIN, UP, "item.mace.smash_air", 1.2F, 1.0F));
    @Override public double shock(Cast c) { return c.again >= UP ? 0.5 * Math.max(0, 1 - (c.again - UP) / 0.3) : c.struck == null || c.t < HIT ? 0 : 0.6 * Math.max(0, 1 - (c.t - HIT) / 0.35); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > ends(c) ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.14)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        int tint = AuraPainter.mix(0xE6E9E6, c.rgb, 0.30F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        double left = 1 - span(c.t, ends(c) - FADE, ends(c)), grow = snap(c.t / 0.12), near = c.mine ? 0.62 : 1;
        // La vara, empuñada: en la mano, y hacia delante y hacia arriba.
        double[] hand = c.hand(s, 1), way;
        if (c.mine) way = norm(add(add(scaled(s.ahead(), 0.75), s.up(), 0.62), s.right(), -0.10 * c.side));
        else way = norm(sub(at(c.body[2], new double[] {-1, 10 + 6, -8}), at(c.body[2], new double[] {-1, 10, 0})));
        double[] rod = facing(hand, way, 0), hook = at(mul(rod, scale(PX * near)), new double[] {0, 4.6, -17.4});
        s.held(c.mine);
        if (left > 0) s.bone(MODEL, "rod", mul(rod, scale(PX * near * grow * (0.3 + 0.7 * left))), tint, shine, 0.35 + 0.65 * Math.exp(-c.t * 6));
        s.held(false);
        if (c.target == null) return;

        double[] feet = {c.target[0], s.floor(c.target[0], c.target[2]), c.target[2]}, to = sub(add(feet, new double[] {0, 1, 0}, 1), hook), flat = norm(new double[] {to[0], 0, to[2]});
        double far = Math.hypot(to[0], to[2]);
        // Colgando: vueltas despacio, y siempre un poco echada hacia él.
        double spin = c.t * 5.2;
        double[] rest = add(add(add(hook, new double[] {0, -1, 0}, 0.62 * near), flat, (0.34 + 0.04 * Math.sin(c.t * 2)) * near), new double[] {Math.cos(spin), 0, Math.sin(spin)}, 0.13 * near), ball;
        double heat = 0.35, sag = 0.02, big = c.mine ? 1 : 1;
        double[] land = add(feet, flat, -c.wide - 0.55);
        land[1] += 0.30;
        if (c.again >= 0) { // desde abajo, por delante de él, hacia arriba
            double u = c.again / UP, over = c.again - UP;
            double[] low = add(add(feet, flat, -0.9), new double[] {0, 0.25, 0}, 1), high = add(add(feet, flat, 0.2), new double[] {0, 3.1, 0}, 1);
            ball = u < 1 ? bend(rest, add(low, flat, -1.2), low, add(add(feet, flat, -0.45), new double[] {0, 1.0, 0}, 1), Math.pow(u, 1.5)) : lerp(lerp(add(add(feet, flat, -0.45), new double[] {0, 1.0, 0}, 1), high, smooth(over / 0.12)), rest, smooth((over - 0.16) / 0.35));
            heat = 0.4 + 0.6 * Math.exp(-Math.abs(over) * 8);
            sag = over > 0.16 ? 0.4 * (1 - smooth((over - 0.16) / 0.35)) : 0.02;
            if (over > -0.05 && over < 0.22) trail(s, c, low, ball, 0.42, (float) (1 - span(over, 0.05, 0.22)));
            if (over >= 0) {
                flash(s, c, add(feet, new double[] {0, 1.1, 0}, 1), 1.5, 0.6, 21, over);
                wave(s, c, feet, new double[] {2.6, 0, 0}, new double[] {0, 0, 2.6}, over, 1);
                ring(s, feet, 12, 0.5, 1.6, 0.34, 0x9A8C78, 9, over / 0.6);
            }
        } else if (c.t < HIT) { // una vuelta por encima de la cabeza y cae
            double u = c.t / HIT, a = -Math.PI * 1.15 + u * Math.PI * 1.75;
            double[] turn = add(add(hook, flat, 1.25 * Math.sin(a)), new double[] {0, 1.25 * Math.cos(a), 0}, 1);
            ball = lerp(turn, land, smooth((u - 0.55) / 0.45));
            heat = 0.4 + 0.6 * u;
            if (u > 0.3) trail(s, c, add(add(ball, new double[] {0, 1, 0}, 1.7 * u), flat, -1.0 * u), ball, 0.40, 0.9F);
        } else {
            double back = c.t - BACK;
            double shake = 0.05 * Math.exp(-(c.t - HIT) * 12) * Math.sin(c.t * 160);
            ball = back < 0 ? add(land, new double[] {0, shake, 0}, 1) : add(lerp(land, rest, smooth(back / (HOME - BACK))), new double[] {0, 1, 0}, 1.1 * Math.sin(Math.PI * clamp(back / (HOME - BACK))));
            heat = 0.35 + 0.65 * Math.exp(-(c.t - HIT) * 6) + 0.12 * Math.max(0, Math.sin(c.t * 4));
            sag = 0.35 * Math.min(1, (c.t - HIT) * 6) * (1 - smooth(back / (HOME - BACK)));
        }
        double k2 = left;
        double[][] path = rope(hook, ball, sag + 0.01, 0, 0, 14);
        double[] end = path[13];
        for (double[][] p : steps(path, STEP * PX * SIZE)) if (length(sub(p[0], ball)) > 0.30 && left > 0) s.bone(MODEL, "link", mul(facing(p[0], length(p[1]) == 0 ? new double[] {0, -1, 0} : p[1], 0), scale(PX * SIZE * (0.4 + 0.6 * k2) * (c.mine ? 0.85 : 1))), tint, shine, Math.min(1, heat));
        double[] down = c.again < 0 && c.t > HOME ? norm(add(new double[] {0, -1, 0}, flat, 0.75)) : norm(sub(ball, end));
        if (left > 0) s.bone(MODEL, "tip", mul(facing(ball, down, c.t * 3), scale(PX * SIZE * 1.15 * big * (0.4 + 0.6 * left))), tint, shine, Math.min(1, heat));
        if (left < 1) flecks(s, c, ball, 9, 40, (float) left, 1);

        // Donde cayó: grietas, el suelo abierto y, mientras está clavado, un cerco de luz a sus pies.
        double ago = c.t - HIT;
        if (ago < 0 || c.struck == null) return;
        flash(s, c, land, 1.25, 0.4, 1, ago);
        cracks(s, c, c.spot == null ? feet[0] : c.spot[0], c.spot == null ? feet[2] : c.spot[2], 2 * Math.max(3, c.crater), 0, (float) Math.min(1, ago / 0.12), (float) Math.max(0, 1 - ago / 0.6), 1 - smooth((ago - 0.8) / 0.6));
        if (c.spot != null && c.crater > 0) crater(s, c, ago, 0);
        else if (ago < 1.2) dust(s, c, feet, 2.5, 16, 0xA8977F, ago, 0);
        double pin = c.again >= 0 ? 0 : 1 - span(ago, 1.8, 2.0);
        if (pin > 0) for (int n = 0; n < 2; n++) hoop(s, c, add(c.target, new double[] {0, 0.10 + 0.34 * n + 0.03 * Math.sin(c.t * 9 + n), 0}, 1), c.wide + 0.28 - 0.05 * n, 0.045, 0.9 * pin * Math.min(1, ago / 0.1));
    }
}
