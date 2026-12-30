import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Plantilla: una cosa que aparece, se queda y se va. La aspiradora, los soldados, el doble, el muro, el cristal, los brazos.
 * Cargar: el aura se junta entre las manos. Lanzar: los trozos salen de ahí y encajan de uno en uno. Mientras está, vive: respira y flota. Desaparecer: se suelta, cae y se deshace.
 */
public final class Conjuro extends HatsuFx {

    static final double FORM = 0.55, BREAK = 0.05, GONE = 1.0;
    static final String MODEL = "trozos"; // ◆ la cosa
    static final double SIZE = 1.15;

    @Override public double ends(Cast c) { return FORM + c.lasts + GONE; }

    @Override public Look aura(Cast c) {
        return c.since < 0 || c.t > 0.3 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.12 + 0.2 * c.charge), c.focus(-1, 0.12 + 0.2 * c.charge));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] palms = lerp(c.hand(s, 1), c.hand(s, -1), 0.5);
        if (c.t < 0) { gather(s, c, palms, 0.2F, 0.5); return; }
        double end = FORM + c.lasts, ago = c.t - end, live = smooth((c.t - FORM) / 0.4), breath = Math.sin(c.t * 2.4);
        double[] mid = {-1.5, s.floor(-1.5, 1.9) + 1.25 + 0.10 * live * breath, 1.9}; // ◆ dónde se pone
        int tint = AuraPainter.mix(0xF2F0EC, c.rgb, 0.20F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.3F), k = 0, many = s.bones(MODEL).size();
        double[] m = mul(move(mid), mul(turn(0, Math.PI + 0.35 * live * c.t, 0), scale(PX * SIZE))); // ◆ cómo vive
        for (var b : s.bones(MODEL).entrySet()) {
            float[] p = b.getValue();
            double dx = p[0], dy = p[1] - 16, dz = p[2], l = Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz)), start = 0.7 * FORM * k / many, in = span(c.t, start, start + 0.3 * FORM), part = 0.6 * live * (1 + Math.sin(c.t * 2.4 - k * 0.5));
            int key = b.getKey().hashCode();
            k++;
            if (in <= 0) continue;
            double[] own = {dx + dx / l * part, dy + dy / l * part * 0.4, dz + dz / l * part};
            if (ago < BREAK) {
                // De las manos a su sitio, girando.
                double[] there = at(m, own), now = lerp(palms, there, in * in * (3 - 2 * in)), full = mul(m, mul(move(own), turn(3 * (1 - in), 4 * (1 - in), 0)));
                full[3] = now[0]; full[7] = now[1]; full[11] = now[2];
                s.bone(MODEL, b.getKey(), mul(full, scale(0.3 + 0.7 * in)), tint, shine, 0.45 + 0.5 * (1 - in) + 0.1 * breath);
                if (in < 1) fleck(s, c, now, 0.3, (float) (1 - in));
            } else if (!b.getKey().equals("core")) {
                float left = (float) (1 - span(ago, 0.35 + 0.2 * AuraPainter.rnd(key, 4), GONE)), v = 1.6F + 1.4F * AuraPainter.rnd(key, 5);
                double[] way = way(turn(0, Math.PI + 0.35 * c.t, 0), new double[] {dx / l, dy / l, dz / l});
                shard(s, c, MODEL, b.getKey(), at(m, own), new float[] {(float) way[0] * v, (float) way[1] * v + 1.2F, (float) way[2] * v}, SIZE, (float) (ago - BREAK), left, tint, shine);
            }
        }
        flash(s, c, mid, 0.9, 0.9, 1, c.t - FORM);
        if (c.t >= FORM) ring(s, new double[] {mid[0], s.floor(mid[0], mid[2]), mid[2]}, 8, 0.4, 0.7, 0.26, 0x9A8C78, 3, span(c.t, FORM, FORM + 0.6));
    }
}
