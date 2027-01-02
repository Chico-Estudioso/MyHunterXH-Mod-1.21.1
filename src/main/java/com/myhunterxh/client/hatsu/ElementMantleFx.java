package com.myhunterxh.client.hatsu;

import java.util.ArrayList;
import java.util.List;

import static com.myhunterxh.client.hatsu.Essence.*;
import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/** Manto elemental (Mau): una capa corta de lo suyo, de los hombros a la cintura y abierta por delante, que se mueve como él. A quien pega de cerca le salta un trozo, y donde estaba queda el hueco un momento. {@code mode}: qué elemento. Cada aviso que llega después, el pecho de quien ha pegado. */
public final class ElementMantleFx extends HatsuFx {

    /** Lo que tarda en cerrarse la capa, en volar el trozo, en volver a crecer, y en irse. */
    private static final double GROWS = 0.30, FLIES = 0.10, BACK = 0.55, GONE = 0.35;

    @Override public double ends(Cast c) { return c.lasts + GONE; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean parries() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return Essence.sounds(CUES, cue, mode); }

    private static final List<Cue> CUES = all();

    private static List<Cue> all() {
        List<Cue> out = new ArrayList<>(Essence.cues(When.LOOSE, 0, -1, 1.0F, 0.9F));
        out.addAll(Essence.cues(When.AGAIN, FLIES, 0, 0.7F, 1.4F));
        return List.copyOf(out);
    }

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    /** Un trozo de la capa: dónde se cuelga, hacia dónde cae y cuánto mide. */
    private record Strip(double[] m, double[] mid) {}

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        Kind k = of(c);
        double[] neck = c.mine || c.body == null ? neck(s) : worn(c.body[1]);
        List<Strip> all = cut(c, k, neck);
        boolean[] lost = new boolean[all.size()];
        double[] grown = new double[all.size()];
        java.util.Arrays.fill(grown, 1);
        for (int n = 0; n < c.bites.length; n++) {
            double ago = c.t - c.bites[n][3];
            if (ago < 0 || ago > BACK + 0.25) continue;
            double[] to = c.bites[n];
            int near = 0;
            for (int i = 1; i < all.size(); i++) if (!lost[i] && (lost[near] || gap(all.get(i).mid, to) < gap(all.get(near).mid, to))) near = i;
            lost[near] = true;
            grown[near] = smooth(span(ago, 0.25, BACK + 0.25));
            leaps(s, c, k, all.get(near).mid, to, ago, n);
        }
        double over = c.t - c.lasts;
        for (int i = 0; i < all.size(); i++) {
            double come = snap(span(c.t, 0.02 + (GROWS - 0.14) * i / all.size(), 0.14 + (GROWS - 0.14) * i / all.size())), left = come * grown[i] * (over > 0 ? 1 - smooth(span(over, 0.12 * i / all.size(), GONE)) : 1);
            if (left <= 0.03 || k.is() == BOLT && ((int) (c.t * 14) + i * 5) % 9 == 0) continue;
            piece(s, k, mul(all.get(i).m, scale(c.mine && k.is() != POISON ? 0.7 * left : left)), i);
            if (k.is() == BOLT && (c.beat + i) % 7 == 0 && i + 1 < all.size()) bolt(s, k.dyed(), all.get(i).mid, all.get(i + 1).mid, 0.10, i, (float) left);
            if (k.is() == FIRE && !c.mine) { // arde de verdad: una llama pintada por encima de cada dos lenguas, y alguna pavesa
                double[] skin = norm(new double[] {all.get(i).mid[0] - neck[3], 0, all.get(i).mid[2] - neck[11]});
                if (i % 2 == 0) flame(s, k.dyed(), add(add(all.get(i).mid, skin, 0.07), new double[] {0, i < 9 ? -0.26 : -0.12, 0}, 1), 0.17, i < 9 ? 0.62 : 0.50, i, (float) left);
                if (i % 4 == 1) fleck(s, k.dyed(), add(all.get(i).mid, new double[] {0, 0.25 + 0.5 * ((c.t * 1.7 + i * 0.37) % 1), 0}, 1), 0.20, (float) (left * (1 - (c.t * 1.7 + i * 0.37) % 1)));
            }
            if (k.is() == FIRE && c.mine && (i == 0 || i == all.size() - 1)) flame(s, k.dyed(), at(all.get(i).m, new double[] {0, 6, 1.5}), 0.09, 0.26, i, (float) left);
            if ((k.is() == WATER || k.is() == POISON) && !c.mine && i % 3 == 0) { // gotea
                double u = (c.t * (k.is() == WATER ? 1.5 : 0.8) + i * 0.31) % 1, y = all.get(i).mid[1] - 0.25 - 0.9 * u * u;
                if (left > 0.9 && y > s.floor(all.get(i).mid[0], all.get(i).mid[2])) bone(s, k, "burbuja", mul(move(all.get(i).mid[0], y, all.get(i).mid[2]), scale(PX * 0.20, PX * 0.28, PX * 0.20)));
            }
        }
    }

    private static double gap(double[] a, double[] b) { return length(new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]}); }

    /** Sus hombros vistos por sus ojos: sin inclinarse con la mirada. */
    private static double[] neck(Stage s) {
        double[] flat = norm(new double[] {s.ahead()[0], 0, s.ahead()[2]});
        if (Math.abs(s.ahead()[1]) > 0.98) flat = norm(new double[] {-s.up()[0] * s.ahead()[1], 0, -s.up()[2] * s.ahead()[1]});
        return mul(axes(cross(flat, new double[] {0, 1, 0}), new double[] {0, 1, 0}, flat, add(s.eye(), new double[] {0, -0.235, 0}, 1)), scale(PX));
    }

    /** De dónde cuelga cada trozo. Dentro de {@code neck} se mide en píxeles: el cero en el cuello, los hombros a 4 y los brazos a 8, y -z hacia delante. */
    private static List<Strip> cut(Cast c, Kind k, double[] neck) {
        List<Strip> out = new ArrayList<>();
        double t = c.t, drag = Math.min(0.5, 0.07 * length(c.run)); // al correr se levanta por detrás
        if (k.is() == WIND) { // no cuelga: da vueltas, en tres pisos
            for (int n = 0; n < 3; n++) for (int i = 0; i < 5; i++) {
                double a = i * 1.2566 + n * 0.5 + (n == 1 ? -1 : 1) * t * (3.4 - 0.5 * n);
                if (c.mine && (n != 1 || Math.cos(a) > 0.84)) continue; // por sus ojos, solo un piso, y por delante de la mira no pasan
                double rx = 8.6 + 1.3 * n, rz = (c.mine ? 9.6 : 5.4) + 1.3 * n;
                double[] o = norm(new double[] {Math.sin(a) / rx, 0, -Math.cos(a) / rz}), p = {rx * Math.sin(a), (c.mine ? -1.6 : 0.4 - 4.2 * n) + 0.5 * Math.sin(t * 5 + a * 2), -rz * Math.cos(a)};
                double[] m = mul(neck, axes(cross(scaled(o, -1), new double[] {0, 1, 0}), new double[] {0, 1, 0}, scaled(o, -1), p));
                out.add(new Strip(mul(m, mul(turn(0, 0, n == 1 ? -0.22 : 0.22), scale((n == 1 ? -1 : 1) * (0.34 + 0.03 * n), 0.40, 0.40))), at(neck, p)));
            }
            return out;
        }
        int[] many = {9, 8};
        for (int n = 0; n < (c.mine ? 1 : 2); n++) for (int i = 0; i < many[n]; i++) { // abajo los largos, y encima los cortos, a tresbolillo. Por sus ojos, solo los de abajo, y más abierta
            double open = c.mine ? 50 : 48, a = Math.toRadians(open + (360 - 2 * open) * i / (many[n] - 1)), long_ = n == 0 ? 11.5 : 6.5, wave = Math.sin(t * 5 + i * 1.3 + n), fast = Math.sin(t * 21 + i * 2.1 + n * 3);
            double behind = Math.max(0, -Math.cos(a)), flare = (n == 0 ? 0.22 : 0.42) + drag * behind, wide = 1, tall = 1;
            switch (k.is()) {
                case FIRE -> { flare = n == 1 ? Math.PI - 0.65 - 0.14 * fast : flare + 0.16 + 0.07 * fast; tall = (n == 0 ? 1.1 : 1.35) * (1 + 0.13 * Math.sin(t * 27 + i * 1.7)); wide = n == 0 ? 1.9 : 1.7; }
                case WATER -> { flare += 0.05 * wave; tall = 1 + 0.06 * wave; wide = 1.15; }
                case ICE -> { flare += 0.04; wide = 0.85; tall = n == 0 && i % 2 == 0 ? 1.12 : 0.95; }
                case POISON -> { double u = (t * 0.55 + i * 0.37 + n * 0.2) % 1; tall = 0.85 + 0.35 * smooth(u / 0.8) * (1 - span(u, 0.9, 1)); wide = 1.05 - 0.12 * smooth(u); }
                case BOLT -> { flare += 0.10 + 0.05 * (((int) (t * 14) + i) % 3 - 1); wide = 1.1; }
                default -> { flare += 0.03 * Math.abs(wave); wide = 1.2; tall = n == 0 && i % 2 == 1 ? 1.08 : 0.94; }
            }
            double rx = n == 0 ? 7.9 : 7.5, rz = c.mine ? 8.6 : n == 0 ? 3.6 : 3.5; // por sus ojos cuelga algo más adelante: si no, no se vería que la lleva
            double[] o = norm(new double[] {Math.sin(a) / rx, 0, -Math.cos(a) / rz}), p = {rx * Math.sin(a), n == 0 ? -0.6 : 1.4, -rz * Math.cos(a) + 0.4}, d = {o[0] * Math.sin(flare), -Math.cos(flare), o[2] * Math.sin(flare)}, skin = {o[0] * Math.cos(flare), Math.sin(flare), o[2] * Math.cos(flare)};
            double[] m, size;
            if (k.is() == POISON) { // el goterón cuelga cabeza abajo, con la cola arriba
                m = axes(cross(d, skin), skin, d, add(p, d, long_ * tall * 0.78));
                size = new double[] {0.30 * wide * (n == 0 ? 1 : 0.9), 0.24, long_ * tall / 31};
            } else {
                double high = new double[] {45, 30, 44, 0, 52, 0, 41}[k.is()], big = long_ * tall / high, across = new double[] {0.30, 0.34, 0.19, 0, 0.30, 0, 0.25}[k.is()] * wide;
                m = axes(cross(skin, d), d, skin, p);
                size = new double[] {across * (k.is() == BOLT && i % 2 == 1 ? -1 : 1), big, across};
            }
            out.add(new Strip(mul(mul(neck, m), scale(size[0], size[1], size[2])), at(neck, add(p, d, long_ * 0.6))));
        }
        return out;
    }

    /** El trozo que salta: sale de la capa, llega, y a quien ha pegado le hace lo suyo. */
    private static void leaps(Stage s, Cast c, Kind k, double[] from, double[] to, double ago, int key) {
        double[] way = norm(sub(to, from));
        if (ago < FLIES) {
            double[] at = lerp(from, to, ago / FLIES);
            OwnElementFx.flies(s, c, k, at, way, 0.34);
            return;
        }
        double since = ago - FLIES;
        Cast b = c.dyed(c.rgb);
        b.mine = true;
        b.feet = new double[] {to[0], to[1] - 1.05, to[2]};
        flash(s, k.dyed(), add(to, way, -0.3), 0.6, 0.25, 50 + key, since);
        ElementLordFx.hit(s, b, k.dyed(), k.is(), b.feet, 7 + key, since * 1.4, k.tint(), k.shine());
    }
}
