package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Disparo de corte (Mau del Emisor). Lanzar: nada más que un chispazo en el dedo; no se ve salir. Golpear: el perdigón ya está allí, parado en seco, y detrás queda la raya, que se va apagando desde la mano. Si corta lo
 * que el otro estaba haciendo ({@code mode} 1), la hoja pega un tajo y el aro de lo que cargaba se parte en dos mitades, que se resbalan y caen. Desaparecer: el perdigón se deshace en astillas.
 */
public final class CutShotFx extends HatsuFx {

    static final String MODEL = "cut_shot";
    /** Cuándo se ve la raya, lo que tarda en apagarse, lo que aguanta el perdigón y lo que tarda en irse todo. */
    private static final double SEEN = 0.03, BURN = 0.26, STAYS = 0.30, GONE = 0.55, SPLIT = 0.95, LEAN = 0.62;

    @Override public double ends(Cast c) { return c.mode == 1 ? SPLIT : GONE; }
    @Override public boolean busy(Cast c) { return c.t < 0.25; }
    @Override public double shock(Cast c) { return c.mode != 1 || c.t < 0.06 ? 0 : 0.16 * Math.max(0, 1 - (c.t - 0.06) / 0.18); }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.at() < 0.05 || mode == 1; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.arrow.shoot", 0.9F, 2.0F), new Cue(When.LOOSE, SEEN, "item.trident.hit", 0.5F, 1.9F), new Cue(When.LOOSE, 0.06, "item.shield.break", 0.8F, 1.6F), new Cue(When.LOOSE, 0.08, "block.glass.break", 0.6F, 1.5F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, 0.13 * Math.max(0, 1 - c.t / 0.2))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.body == null) return;
        double[] hand = c.hand(s, 1), goal = c.struck == null ? s.stop(hand, add(hand, norm(c.aim), c.reach)) : c.target != null && c.wide > 0 ? add(c.target, new double[] {0, c.tall, 0}, 1) : c.struck;
        double[] way = norm(sub(goal, hand));
        flash(s, c, add(hand, way, 0.12), c.mine ? 0.06 : 0.20, 0.05, 1, c.t);
        if (c.t < SEEN) return;
        double ago = c.t - SEEN;
        double[] stop = add(goal, way, -Math.max(0.15, c.wide * 1.3));
        double far = length(sub(stop, hand)), eaten = far * Math.pow(span(ago, 0.02, BURN), 1.4);
        // La raya: entera y blanca un instante, y enseguida a guiones, que se apagan desde la mano.
        if (ago < 0.05) streak(s, add(hand, way, c.mine ? 0.8 : 0.1), stop, 0.022, Gleam.heart(c), 0.9);
        double gap = 0.95;
        for (double d = gap / 2; d < far; d += gap) {
            double left = clamp((d - eaten) / 2.2 + 0.15) * (d < eaten ? 0 : 1), near = clamp(d / (c.mine ? 3 : 0.8));
            if (left <= 0.02) continue;
            Gleam.dash(s, c, add(hand, way, d), way, gap * (0.9 - 0.5 * span(ago, 0.02, BURN)) * left, (0.055 - 0.02 * span(ago, 0, BURN)) * (0.3 + 0.7 * near) * (0.5 + 0.5 * left), 1);
        }
        pellet(s, c, stop, way, ago);
        if (c.mode == 1) halves(s, c, goal, way, c.t - 0.06);
        else if (c.struck != null) Gleam.bits(s, c, stop, scaled(way, -0.7), 5, 2.2, 0.9, 2, ago);
    }

    /** El perdigón, clavado en el sitio: la hoja llega de canto y pega un tajo de lado a lado. */
    private static void pellet(Stage s, Cast c, double[] at, double[] way, double ago) {
        boolean cut = c.mode == 1;
        double turned = -LEAN + (cut ? 2.6 : 1.2) * (1 - snap(span(ago, 0.01, 0.07))), gone = span(ago, STAYS, STAYS + 0.05), size = PX * (cut ? 1.15 : 0.72) * (1 - gone), shake = 0.05 * Math.exp(-ago * 14) * Math.sin(ago * 90);
        if (gone > 0) Gleam.bits(s, c, at, scaled(way, -0.3), 7, 1.8, 1.2, 9, ago - STAYS);
        if (size < 0.004) return;
        double[] m = mul(facing(add(at, way, shake), way, turned), scale(size));
        Gleam.bone(s, c, MODEL, "pellet", mul(m, scale(0.8)), 1);
        for (String b : List.of("blade", "rim_blade")) Gleam.bone(s, c, MODEL, b, mul(m, scale(1, 1.35, 1)), 1);
    }

    /** Lo que el otro cargaba: un aro de guiones de cara a quien dispara, que la hoja parte por su misma raya. */
    private static void halves(Stage s, Cast c, double[] mid, double[] way, double ago) {
        double[][] xy = sides(way);
        // «Arriba» es el filo de la hoja, y «fuera», a un lado de él
        double[] r = norm(cross(way, new double[] {0, 1, 0})), v = norm(cross(r, way)), blade = add(scaled(v, Math.cos(LEAN)), r, Math.sin(LEAN)), out = add(scaled(r, Math.cos(LEAN)), v, -Math.sin(LEAN));
        double left = 1 - smooth(span(ago, 0.50, SPLIT - 0.08)), radius = Math.max(0.62, c.wide * 2 + 0.25), held = span(ago, 0.05, 0.12), apart = 0.05 + 0.34 * snap(held) + 0.25 * Math.max(0, ago - 0.12), fall = Math.max(0, ago - 0.20);
        if (left <= 0.02) return;
        int half = 7;
        for (int side = -1; side <= 1; side += 2) for (int ring = 0; ring < 2; ring++) for (int k = 0; k < half; k++) {
            double a = Math.PI * (k + 0.5) / half, q = radius * (ring == 0 ? 1 : 0.55);
            if (ring == 1 && k % 2 == 1) continue;
            double[] p = add(add(add(mid, way, -c.wide * 1.2 - 0.05), blade, Math.cos(a) * q + side * 0.28 * snap(held)), out, side * (Math.sin(a) * q + apart));
            p[1] = Math.max(s.floor(p[0], p[2]) + 0.05, p[1] - 3.4 * fall * fall * (1 + 0.25 * side));
            double[] along = add(scaled(blade, -Math.sin(a)), out, side * Math.cos(a));
            Gleam.dash(s, c, p, along, (ring == 0 ? 0.26 : 0.17) * left, 0.07 * left, 1 - 0.5 * span(ago, 0.2, 0.6));
        }
        // Y el tajo, que se ve un instante por la raya
        if (ago < 0.16) streak(s, add(add(mid, blade, -radius * 1.7), way, -0.5), add(add(mid, blade, radius * 1.7), way, -0.5), 0.05 * (1 - Math.max(0, ago) / 0.16), Gleam.heart(c), 1);
        Gleam.bits(s, c, add(mid, way, -0.4), new double[3], 8, 2.4, 1, 4, ago - 0.04);
    }
}
