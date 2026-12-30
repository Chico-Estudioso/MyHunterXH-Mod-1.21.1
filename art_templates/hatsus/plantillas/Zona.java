import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Plantilla: un trozo de suelo en el que pasa algo mientras dura. Llamas, el pozo, las esporas, la cárcel.
 * Lanzar: corre por el suelo desde quien lo lanza. Golpear: se abre de golpe hasta su sitio. Mientras dura, no se está quieta. Desaparecer: el último medio segundo parpadea y se cierra, para que se vea venir.
 */
public final class Zona extends HatsuFx {

    static final double ARRIVE = 0.22, OPEN = 0.30, CLOSE = 0.5;

    @Override public double ends(Cast c) { return ARRIVE + c.lasts; }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1), mid = {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]};
        if (c.t < 0) { gather(s, c, hand, 0.2F, 0.6); return; }
        double run = span(c.t, 0, ARRIVE), ago = c.t - ARRIVE, close = span(ago, c.lasts - CLOSE, c.lasts), radius = c.reach * snap(ago / OPEN) * (1 - close * close);
        if (ago < 0) { // ◆ cómo llega
            for (int k = 0; k < 5; k++) { double u = Math.max(0, run - 0.07 * k); double[] p = lerp(c.feet, mid, u); ring(s, p, 3, 0.1, 0.2, 0.26, 0x9A8C78, k * 9, 0.15 * k); streak(s, add(p, new double[] {0, 0.1, 0}, 1), add(p, new double[] {0, 0.6 - 0.1 * k, -0.35}, 1), 0.08, c.pale(), 0.9); }
            return;
        }
        zone(s, c, mid[0], mid[2], radius, close > 0 && c.beat % 2 == 0 ? 0.55F : 1);
        flash(s, c, add(mid, new double[] {0, 0.4, 0}, 1), 0.9, 0.5, 1, ago);
        dust(s, c, mid, c.reach + 0.3, 16, 0xA8977F, ago, 0);
        for (int k = 0; k < 26; k++) { // ◆ lo que hay dentro
            int key = c.seed * 5 + k * 13, life = 8 + (int) (6 * AuraPainter.rnd(key, 1)), when = c.beat + (int) (life * AuraPainter.rnd(key, 2)), turn = Math.floorDiv(when, life);
            double u = Math.floorMod(when, life) / (double) life, a = AuraPainter.rnd(key, turn + 3) * 6.2832, far = radius * Math.sqrt(AuraPainter.rnd(key, turn + 4));
            fleck(s, c, new double[] {mid[0] + Math.cos(a) * far, mid[1] + 0.2 + u * 1.3, mid[2] + Math.sin(a) * far}, 0.34, (float) (1 - u));
        }
    }
}
