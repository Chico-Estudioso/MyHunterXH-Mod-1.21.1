package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Estallido de Aura. Cargar: con la mano en alto, el aura del cuerpo sube a la palma y se aprieta hasta ser una canica. Lanzar: parpadea y se abre en cúpula. Golpear: la cúpula llega a cada uno
 * y lo aparta. Desaparecer: se queda un instante, entera, y salta a facetas.
 */
public final class DomeFx extends HatsuFx {

    /** Cuándo revienta la canica, cuándo llega la cúpula a su sitio, y cuándo empieza a romperse. */
    public static final double BURST = 0.06, OPEN = 0.40, CRACK = 0.55, GONE = 1.05;

    @Override public double ends(Cast c) { return 1.3; }
    @Override public double shock(Cast c) { return c.t < BURST ? 0 : 0.5 * Math.max(0, 1 - (c.t - BURST) / 0.4); }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(false, 0.05, false, "block.beacon.ambient", 0.8F, 1.6F), new Cue(false, 0.9, false, "block.amethyst_block.chime", 1.0F, 1.8F),
            new Cue(true, BURST, false, "entity.generic.explode", 0.7F, 1.4F), new Cue(true, CRACK, false, "block.glass.break", 0.7F, 0.7F));

    /** El radio de la bola: grande y floja al empezar, una canica al final. */
    static double marble(Cast c) { return c.t < 0 ? Math.min(1, c.since / 0.2) * (0.46 - 0.33 * smooth(c.charge)) * (1 + 0.05 * Math.sin(c.beat * 1.9)) : 0.13 * (1 - 0.6 * span(c.t, 0, BURST)); }

    @Override public Look aura(Cast c) {
        if (c.since < 0 || c.t > CRACK) return new Look(c.feet, c.t < 0 ? c.stance : AuraPainter.Shape.mix(AuraPainter.Shape.NONE, c.stance, (float) span(c.t, CRACK, GONE)), 0);
        // El cuerpo se va quedando sin ella.
        return c.t >= 0 ? null : new Look(c.feet, AuraPainter.Shape.mix(c.stance, AuraPainter.Shape.NONE, (float) smooth(c.charge)), 0, c.focus(1, 0.30 * (1 - 0.5 * c.charge)));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] palm = c.mine ? add(add(add(s.eye(), s.right(), 0.34 * c.side), s.up(), 0.30), s.ahead(), 1.0) : add(c.hand(s, 1), new double[] {0, 0.28, 0}, 1);
        double r = marble(c), near = c.mine ? 0.42 : 1;
        if (c.t < BURST) {
            s.held(c.mine);
            dome(s, c, palm, (r + 0.05) * near, -99, 1, 0);
            s.sprite(palm, r * 1.5 * near, r * 1.5 * near, core(c), 0xFFFFFF, 1); // el corazón, cada vez más blanco
            gather(s, c, palm, (float) (r * near), near);
            s.held(false);
            stones(s, c);
            return;
        }
        double u = span(c.t, BURST, OPEN), out = 1 - Math.pow(1 - u, 2.6), gone = span(c.t, CRACK, GONE), ago = c.t - BURST, wide = c.reach * out;
        double[] mid = lerp(c.t < OPEN && !c.mine ? palm : c.feet, c.feet, smooth(u * 1.6));
        double low = s.floor(c.feet[0], c.feet[2]) - (c.crater > 0 ? 0 : 0) + 0.02;
        dome(s, c, mid, wide, Math.max(low, c.crater > 0 ? c.spot[1] + 0.02 : low), 1 - 0.45 * span(c.t, OPEN, CRACK), gone);
        if (ago < 0.25) flash(s, c, palm, c.mine ? 0.55 : 1.7, 0.2, 1, ago);
        wave(s, c, new double[] {c.feet[0], c.spot == null ? c.feet[1] : c.spot[1], c.feet[2]}, c.reach, ago);
        // El polvo va pegado al borde de la cúpula: es lo que empuja.
        for (int k = 0; k < 30; k++) {
            double a = (k + 0.6 * AuraPainter.rnd(c.seed + k, 1)) / 30 * 6.2832, d = c.reach * (1 - Math.pow(1 - span(ago - 0.03 * AuraPainter.rnd(c.seed + k, 2), 0, OPEN), 2.6)) * 0.96, x = c.feet[0] + Math.cos(a) * d, z = c.feet[2] + Math.sin(a) * d;
            puff(s, new double[] {x, (c.spot == null ? c.feet[1] : c.spot[1]) + 0.3 + 0.4 * AuraPainter.rnd(c.seed + k, 3), z}, 0.34 + 0.2 * AuraPainter.rnd(c.seed + k, 4), 0xA8977F, k, (int) (ago * 0.8 * AuraPainter.BEATS) - k % 3);
        }
        if (c.crater > 0 && c.spot != null) crater(s, c, ago, 0);
        if (c.struck != null) flash(s, c, c.chest(), 0.7, 0.4, 7, c.t - hit(c));
    }

    /** Cuándo le llega a quien está a esa distancia. */
    static double hit(Cast c) { return BURST + (OPEN - BURST) * (1 - Math.pow(1 - Math.min(0.98, length(c.struck) / c.reach), 1 / 2.6)); }

    /** Un disco de luz a píxeles, con el borde mordido. */
    static Print core(Cast c) {
        int pale = c.pale(), beat = c.beat & 3;
        return new Print(java.util.List.of("core", c.rgb, beat), 12, 12, p -> {
            for (int y = 0; y < 12; y++) for (int x = 0; x < 12; x++) {
                double d = Math.hypot(x - 5.5, y - 5.5) + 0.8 * AuraPainter.rnd(x * 13 + y, beat);
                p[y * 12 + x] = d > 6 ? 0 : d > 4.4 ? 0xA0000000 | c.vivid() & 0xFFFFFF : 0xFF000000 | (d > 3 ? pale : 0xFFFFFF) & 0xFFFFFF;
            }
        });
    }
}
