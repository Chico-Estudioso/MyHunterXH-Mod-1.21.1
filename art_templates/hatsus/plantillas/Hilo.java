import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Plantilla: algo que va de la mano a quien lo recibe y los deja unidos. Cadenas, chicle, hilos, el brazo de cable.
 * Cargar: da vueltas alrededor del puño. Lanzar: sale con la punta por delante y el resto culebreando detrás. Golpear: se enrolla y se tensa de golpe. Desaparecer: se deshace de la mano a la punta.
 * Lo marcado con ◆ se cambia en cada Hatsu: es lo que hace que no haya dos iguales.
 */
public final class Hilo extends HatsuFx {

    static final double LEAVE = 0.10, HIT = 0.28, WRAP = 0.55, FADE = 0.7;
    static final String MODEL = "cadena"; // ◆ el eslabón y la punta
    static final double STEP = 8, SIZE = 0.62;

    @Override public double ends(Cast c) { return HIT + c.lasts + FADE; }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1);
        double end = HIT + c.lasts, gone = span(c.t, end, end + FADE), hit = c.t - HIT;
        int tint = AuraPainter.mix(0xF2F0EC, c.rgb, 0.22F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        double[][] path;
        if (c.t < LEAVE) { // ◆ cómo se prepara
            path = coil(add(hand, new double[] {0, -0.05, 0}, 1), 0.30, -0.14, 0.14, 0.4 + 2.0 * c.charge, c.since * 9, 28);
        } else {
            double u = span(c.t, LEAVE, HIT), out = u * (2 - u), tight = smooth(hit / 0.12), pluck = hit < 0 ? 0 : 0.12 * Math.exp(-hit * 6) * Math.sin(hit * 75);
            double[] to = lerp(hand, add(c.chest(), new double[] {0, 0, -0.42}, 1), out);
            path = rope(hand, to, 0.30 * out * (1 - tight) + 0.05 + pluck, 0.42 * out * (1 - tight), c.t, 24);
            if (hit > 0) path = join(path, coil(c.target, 0.44, 1.05, 0.55, 2.3 * snap(hit / (WRAP - HIT)), Math.PI, 40)); // ◆ cómo agarra
        }
        chain(s, c, MODEL, path, STEP, SIZE, k -> 1 - clamp(gone * 2 - k), tint, shine, 0.45 + 0.5 * Math.exp(-Math.max(0, hit) * 7));
        flash(s, c, add(c.chest(), new double[] {0, 0, -0.4}, 1), 0.75, 0.5, 1, hit);
        if (hit > 0) ring(s, new double[] {c.target[0], s.floor(c.target[0], c.target[2]), c.target[2]}, 7, 0.4, 0.5, 0.24, 0x9A8C78, 5, hit / 0.6); // el tirón levanta polvo de sus pies
    }
}
