import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Plantilla: algo que sale del cuerpo hacia todos los lados. Estallidos, rugidos, novas, olas.
 * Cargar: el aura se encoge contra el cuerpo. Lanzar: un parpadeo apretada y revienta. Golpear: la onda llega justo hasta donde alcanza. Desaparecer: se afina y se rompe.
 */
public final class Onda extends HatsuFx {

    static final double BURST = 0.08, OPEN = 0.75;

    @Override public double ends(Cast c) { return BURST + 1.0; }

    @Override public Look aura(Cast c) {
        AuraPainter.Shape big = c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS);
        if (c.since < 0 || c.t > BURST + 0.6) return new Look(c.feet, c.stance, 0);
        // Al soltar se aprieta un instante y sale entera: por eso el cuerpo se queda sin ella.
        if (c.t < 0) return new Look(c.feet, big, 0);
        return new Look(c.feet, c.t < BURST ? AuraPainter.Shape.gather(big, 4) : AuraPainter.Shape.mix(AuraPainter.Shape.NONE, c.stance, (float) span(c.t, BURST + 0.25, BURST + 0.6)), 0);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] mid = add(c.feet, new double[] {0, 1.0, 0}, 1);
        double ago = c.t - BURST, u = span(ago, 0, OPEN), out = 1 - Math.pow(1 - u, 2.2);
        if (c.t < 0) { gather(s, c, mid, 0.8F, 1); stones(s, c); return; }
        flash(s, c, mid, 1.9, 0.6, 1, ago);
        if (ago < 0) return;
        wave(s, c, c.feet, c.reach, ago); // ◆ hasta donde alcanza de verdad
        dust(s, c, c.feet, c.reach, 26, 0xA8977F, ago, 0.3); // ◆ lo que arrastra
        for (int k = 0; k < 22; k++) { // ◆ lo que se ve en el aire
            double a = (k + 0.7 * AuraPainter.rnd(c.seed + k, 1)) / 22 * 6.2832, b = 0.75 * AuraPainter.rnd(c.seed + k, 2) - 0.1, far = c.reach * out * (0.75 + 0.25 * AuraPainter.rnd(c.seed + k, 3));
            double[] way = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}, tip = add(mid, way, far);
            if (u < 1) streak(s, tip, add(tip, way, -Math.min(far, 1.5 * (1 - u) + 0.15)), 0.06 * (1 - u) + 0.01, k % 3 == 0 ? c.vivid() : c.pale(), 0.9 * (1 - u * u));
        }
    }
}
