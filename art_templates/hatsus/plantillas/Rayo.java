import com.myhunterxh.client.hatsu.*;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Plantilla: algo que se mantiene de la mano a quien lo recibe. Rayos, chorros, el Rayo vital.
 * En el juego, cada golpe de verdad lo avisa el servidor (HatsuLook.blow(…).pulse()) y llega en c.again. Si en segundo y medio no llega ninguno, se corta.
 * Lanzar: llega en dos saltos. Golpear: engorda y chispea cada vez que pega de verdad, y solo entonces. Desaparecer: se corta por la mano y lo que queda se va hacia delante.
 */
public final class Rayo extends HatsuFx {

    static final double ARRIVE = 0.12, CUT = 0.18;
    /** ◆ Cada cuánto pega de verdad, en segundos. */
    static final double EVERY = 0.5;

    /** Desde el último golpe: el de verdad, si se sabe. */
    static double since(Cast c) { return c.again >= 0 ? c.again : c.t % EVERY; }

    @Override public boolean turns() { return true; }

    @Override public double ends(Cast c) { return c.lasts + CUT; }

    @Override public Look aura(Cast c) {
        return c.t < 0 || c.t > c.lasts ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.24 + 0.10 * Math.exp(-since(c) * 8)));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1), goal = c.struck == null ? add(hand, norm(c.aim), c.reach) : add(c.chest(), new double[] {0, 0, -0.3}, 1);
        double since = since(c), beat = c.t < ARRIVE || c.t > c.lasts ? 0 : Math.exp(-since * 9), cut = span(c.t, c.lasts, c.lasts + CUT);
        double[] from = lerp(hand, goal, cut), to = lerp(hand, goal, Math.max(0.35, span(c.t, 0, ARRIVE)));
        bolt(s, c, from, to, 0.42 + 0.30 * beat, 1, (float) (0.35 + 0.65 * beat)); // ◆ el tronco
        bolt(s, c, from, to, 0.62, 2, 0.0F); // ◆ lo que lo acompaña
        if (c.struck == null || c.t < ARRIVE || cut > 0) return;
        if (since < 0.34) flash(s, c, goal, 0.55 + 0.35 * beat, 0.4, 7 * (int) (c.t / EVERY), since);
        // Chispas: del que lo recibe al suelo, cada una en su sitio.
        for (int k = 0; k < 3; k++) {
            double a = (c.beat * 7 + k * 5) % 12 / 12.0 * 6.2832, far = 0.7 + 0.12 * ((c.beat + k * 3) % 5);
            double x = c.target[0] + Math.cos(a) * far, z = c.target[2] + Math.sin(a) * far;
            bolt(s, c, add(goal, new double[] {0, -0.3, 0.3}, 1), new double[] {x, s.floor(x, z) + 0.05, z}, 0.22, 20 + k, 0.0F);
        }
    }
}
