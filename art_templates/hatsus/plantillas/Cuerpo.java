import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Plantilla: algo que se queda en el propio cuerpo. Refuerzos, curas, ojos, copias.
 * Cargar: el aura crece. Lanzar: tres aros suben de los pies a la cabeza. Mientras dura, una señal pequeña en la parte del cuerpo que cambia. Desaparecer: se afloja sin ruido.
 */
public final class Cuerpo extends HatsuFx {

    static final double RISE = 0.7;

    @Override public double ends(Cast c) { return c.lasts; }

    @Override public Look aura(Cast c) {
        if (c.t < 0 || c.t > c.lasts) return super.aura(c);
        double k = 0.20 * Math.min(1, (c.lasts - c.t) / 0.5) + 0.12 * Math.exp(-c.t * 4);
        return new Look(c.feet, c.stance.charge((float) Math.exp(-c.t * 3), -1), 0, c.focus(1, k), c.focus(-1, k)); // ◆ qué parte del cuerpo cambia
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > c.lasts) return;
        double[] mid = add(c.feet, new double[] {0, 1.0, 0}, 1);
        if (c.t < 0) { gather(s, c, mid, 0.7F, 0.8); return; }
        flash(s, c, mid, 1.1, 0.5, 1, c.t);
        ring(s, c.feet, 9, 0.5, 0.8, 0.3, 0x9A8C78, 3, c.t / 0.7);
        for (int n = 0; n < 3; n++) { // ◆ lo que lo recorre
            double u = span(c.t, 0.10 * n, 0.10 * n + RISE), high = 2.1 * u, r = 0.62 + 0.10 * Math.sin(u * 3.1);
            if (u > 0 && u < 1) hoop(s, c, add(c.feet, new double[] {0, high, 0}, 1), r, 0.07 * (1 - u * u) + 0.01, 0.95);
        }
        for (int k = 0; k < 6; k++) { // ◆ lo que se queda
            int key = c.seed * 3 + k * 19, life = 9 + k % 3, when = c.beat + k * 3, turn = Math.floorDiv(when, life);
            double u = Math.floorMod(when, life) / (double) life, a = AuraPainter.rnd(key, turn) * 6.2832;
            fleck(s, c, new double[] {c.feet[0] + Math.cos(a) * 0.55, c.feet[1] + 0.3 + 1.5 * u, c.feet[2] + Math.sin(a) * 0.55}, 0.26, (float) (1 - u));
        }
    }
}
