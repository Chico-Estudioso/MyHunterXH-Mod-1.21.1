import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Plantilla: algo que sale de la mano, vuela y da. Bolas, puños, agujas, estrellas, la lanza, el disco, el dragón.
 * Cargar: se forma en la mano, de la punta a la cola. Lanzar: un parpadeo encogida y sale estirada. Golpear: se clava y tiembla. Desaparecer: se deshace.
 * En el juego el sitio lo dice el proyectil de verdad: aquí se calcula.
 */
public final class Proyectil extends HatsuFx {

    static final double LEAVE = 0.12, STAY = 1.1, FADE = 0.5;
    static final String MODEL = "aguja"; // ◆ lo que vuela
    static final double SIZE = 0.8;

    /** Cuándo llega. ◆ La velocidad es la del proyectil de verdad, en bloques por segundo. */
    static double hit(Cast c) { return LEAVE + c.struck[2] / 28; }

    @Override public double ends(Cast c) { return hit(c) + STAY + FADE; }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, u = span(c.t, LEAVE, hit), left = 1 - span(after, STAY, STAY + FADE);
        double[] hand = c.hand(s, 1), goal = add(c.chest(), new double[] {0, 0.1, -0.55}, 1), at = lerp(hand, goal, u), way = c.t < LEAVE ? new double[] {0, 0, 1} : sub(goal, hand);
        int tint = AuraPainter.mix(0xF2F0EC, c.rgb, 0.22F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        double grow = c.t < 0 ? c.charge : 1, long_ = c.t < LEAVE ? 1 - 0.25 * span(c.t, 0, LEAVE) : after < 0 ? 1.35 : 1 - 0.3 * Math.exp(-after * 14);
        if (after > 0) way = way(turn(0.10 * Math.exp(-after * 5) * Math.sin(after * 80), 0, 0), way); // clavada, tiembla
        double[] m = mul(facing(at, way, u * 9), scale(PX * SIZE, PX * SIZE, PX * SIZE * long_)); // ◆ si gira, cuánto
        int k = 0, many = s.bones(MODEL).size();
        for (var b : s.bones(MODEL).entrySet()) {
            double in = snap(span(grow, 0.8 * k / many, 0.8 * k / many + 0.2));
            float[] p = b.getValue();
            // Lo de detrás ondea.
            double wag = k == 0 ? 0 : 1.6 * k * Math.sin(c.beat * 0.9 + k) * (after > 0 ? 0.4 : 1);
            if (in > 0 && left > 0) s.bone(MODEL, b.getKey(), mul(m, mul(move(p[0], p[1] - 8 + wag, p[2]), scale(in * (0.4 + 0.6 * left)))), tint, shine, 0.6);
            k++;
        }
        if (c.t < 0) gather(s, c, at, 0.15F, 0.45);
        if (u > 0 && after < 0.12) trail(s, c, lerp(hand, goal, Math.max(0, u - 0.6)), at, 0.24, (float) (1 - span(after, 0, 0.12)));
        if (left < 1) flecks(s, c, at, 9, 40, (float) left, 1);
        flash(s, c, goal, 0.7, 0.4, 1, after); // ◆ el golpe
    }
}
