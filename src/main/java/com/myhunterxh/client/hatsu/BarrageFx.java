package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Tormenta de Golpeos. Cargar: detrás de los hombros se abre un abanico de puños vendados, tres al empezar y siete con la carga llena: tantos como golpes da. Lanzar: el primero, de abajo arriba, lo manda por
 * los aires. Golpear: los demás van detrás uno a uno, cada vez más deprisa y cada uno por su lado; el último, enorme, le cae desde arriba y lo que sobra abre el suelo. Desaparecer: la venda se suelta.
 */
public final class BarrageFx extends HatsuFx {

    static final String MODEL = "aura_ward";
    /** Cuándo llega el primero, cuándo el último, lo que tarda uno en llegar y cuándo se abre el suelo. */
    static final double FIRST = 0.05, LAST = 0.72, FLY = 0.09, BREAK = LAST + 0.05;

    @Override public double ends(Cast c) { return LAST + 1.5; }
    @Override public boolean busy(Cast c) { return c.t < LAST + 0.1; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double best = 0; if (c.t >= 0) for (int k = 0, n = many(c); k < n; k++) { double ago = c.t - hit(k, n); if (ago >= 0) best = Math.max(best, (k == n - 1 ? 0.95 : 0.22) * Math.max(0, 1 - ago / (k == n - 1 ? 0.6 : 0.15))); } return best; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "item.armor.equip_leather", 1.0F, 0.7F), new Cue(When.CHARGE, 0.40, "item.armor.equip_leather", 1.0F, 0.8F), new Cue(When.CHARGE, 0.75, "item.armor.equip_leather", 1.0F, 0.9F),
            new Cue(When.LOOSE, FIRST, "entity.player.attack.knockback", 1.4F, 0.7F), new Cue(When.LOOSE, 0.36, "entity.player.attack.strong", 1.3F, 0.9F), new Cue(When.LOOSE, 0.48, "entity.player.attack.strong", 1.3F, 1.0F), new Cue(When.LOOSE, 0.56, "entity.player.attack.strong", 1.4F, 1.1F),
            new Cue(When.LOOSE, LAST - 0.16, "entity.player.attack.sweep", 1.4F, 0.5F), new Cue(When.LOOSE, LAST, "entity.generic.explode", 1.8F, 0.7F), new Cue(When.LOOSE, LAST, "entity.player.attack.crit", 1.6F, 0.6F));

    /** Tantos puños como golpes da de verdad. */
    static int many(Cast c) { return 3 + Math.round(4 * c.charge); }

    /** Cuándo llega cada uno: cada vez más seguidos, y un respiro antes del último. */
    static double hit(int k, int many) { return k == many - 1 ? LAST : FIRST + 0.52 * Math.pow(k / (many - 2.0 + 0.001), 0.72); }

    @Override public Look aura(Cast c) {
        if (c.since < 0 || c.t > LAST) return new Look(c.feet, c.stance, 0);
        return new Look(c.feet, c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, 0);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] flat = norm(new double[] {c.aim[0], 0, c.aim[2]});
        if (Math.abs(c.aim[1]) > 0.98) flat = new double[] {0, 0, 1};
        double full = 3 + 4 * c.charge;
        int n = c.t < 0 ? (int) Math.ceil(full - 0.001) : many(c);
        double[] goal = c.struck == null ? add(new double[] {0, 1.4, 0}, c.aim, c.reach) : c.chest();
        for (int k = 0; k < n; k++) {
            double born = k < 3 ? snap(span(c.since, 0.05 * k, 0.05 * k + 0.16)) : c.t < 0 ? snap(full - k) : 1;
            double[] slot = slot(s, c, flat, k, c.t < 0 ? Math.max(3, full) : n);
            if (born > 0) one(s, c, flat, goal, slot, k, n, born);
        }
        if (c.t < 0) { if (c.charge > 0.5) stones(s, c); return; }
        if (c.struck == null) return;
        // El suelo: con el primero salta el polvo; con el último, se abre.
        double[] foot = {c.struck[0], c.spot != null ? c.spot[1] : s.floor(c.struck[0], c.struck[2]), c.struck[2]};
        double up = c.t - FIRST, down = c.t - BREAK;
        ring(s, foot, 9, 0.4, 1.4, 0.36, 0xA8977F, 4, up / 0.6);
        if (up >= 0 && up < 0.5) for (int k = 0; k < 3; k++) hoop(s, c, add(foot, new double[] {0, 0.6 + 7 * up + 0.7 * k, 0}, 1), 0.75 - 0.12 * k, 0.05, (1 - up / 0.5) * (1 - 0.25 * k));
        if (down < 0) return;
        double far = Math.max(0.5, goal[1] - foot[1]), beam = 1 - span(down, 0.02, 0.30);
        if (beam > 0) { // lo que sobra del último, que le pasa por en medio y baja
            streak(s, foot, goal, 0.55 * beam, c.vivid(), 0.8);
            streak(s, foot, goal, 0.26 * beam, 0xFFFFFF, 1);
            for (int k = 0; k < 3; k++) hoop(s, c, add(foot, new double[] {0, far * (0.25 + 0.25 * k), 0}, 1), 0.5 + 2.4 * down + 0.2 * k, 0.05, beam);
        }
        flash(s, c, add(foot, new double[] {0, 0.6, 0}, 1), 2.4, 1.0, 31, down);
        wave(s, c, foot, 5.2, down);
        wave(s, c, foot, 3.4, down - 0.10);
        cracks(s, c, foot[0], foot[2], 9, 3, (float) span(down, 0, 0.12), (float) Math.max(0, 1 - down / 0.8), 1 - span(down, 0.9, 1.4));
        if (c.crater > 0 && c.spot != null) crater(s, c, down, 0.7); else dust(s, c, foot, 3.4, 22, 0xA8977F, down, 0.6);
    }

    /** Su sitio en el abanico: detrás de los hombros o, por los ojos, en arco por encima de la vista. */
    private static double[] slot(Stage s, Cast c, double[] flat, int k, double full) {
        // De dentro a fuera: los nuevos salen por los lados y los que había se aprietan.
        int row = (k + 1) / 2, way = k % 2 == 0 ? 1 : -1;
        double a = row * way * (0.66 - 0.030 * full) * (1 + 0.04 * Math.sin(c.since * 2.2 + k)), bob = 0.05 * Math.sin(c.since * 3.1 + k * 1.9);
        if (c.mine) return add(add(add(s.eye(), s.ahead(), 2.1), s.right(), Math.sin(a) * 1.9), s.up(), 0.30 + Math.cos(a) * 0.85 + bob * 0.5);
        double[] side = {-flat[2], 0, flat[0]};
        return add(add(add(c.feet, new double[] {0, 1.05 + bob + Math.cos(a) * 1.65, 0}, 1), side, Math.sin(a) * 1.95), flat, -0.55 + 0.10 * row);
    }

    private static void one(Stage s, Cast c, double[] flat, double[] goal, double[] slot, int k, int n, double born) {
        boolean last = k == n - 1;
        double when = hit(k, n), fly = last ? 0.19 : FLY, ago = c.t - when, go = c.t < 0 ? 0 : clamp((ago + fly) / fly), near = c.mine ? 0.68 : 1, big = (1.02 + 0.10 * c.charge) * near;
        double tremble = c.t < 0 && c.over > 0 ? 0.012 * Math.sin(c.since * 160 + k * 2) : 0;
        if (c.t >= 0 && c.struck == null && go >= 1) return;
        // Cada uno entra por su lado.
        double[] side = {-flat[2], 0, flat[0]}, way = k == 0 ? norm(add(flat, new double[] {0, 1.9, 0}, 1)) : last ? norm(add(scaled(flat, 0.35), new double[] {0, -1, 0}, 1)) : norm(add(add(scaled(flat, 0.75), side, (k % 2 == 0 ? -1 : 1) * (0.7 + 0.5 * AuraPainter.rnd(c.seed + k, 1))), new double[] {0, 0.8 * (AuraPainter.rnd(c.seed + k, 2) - 0.35), 0}, 1));
        double size = last ? big * (1 + 1.7 * smooth(go * 1.4)) : big;
        double[] end = add(goal, way, -0.40 * size), bend = add(goal, way, last ? -4.2 : -2.0), at = add(slot, new double[] {tremble, tremble, 0}, 1), ahead = norm(sub(goal, slot));
        if (c.t < 0) ahead = norm(add(c.mine ? s.ahead() : flat, new double[] {0, 0.06, 0}, 1));
        if (go > 0) {
            double u = last ? Math.pow(go, 1.6) : go;
            at = curve(slot, bend, end, u);
            double[] was = curve(slot, bend, end, Math.max(0, u - 0.35));
            ahead = go < 1 ? norm(add(sub(at, was), way, 0.2)) : way;
            if (length(sub(at, was)) > 0.3 && ago < 0) { trail(s, c, was, at, 0.42 * size, 0.9F); streak(s, was, at, 0.08 * size, 0xFFFFFF, 0.9); }
        } else if (c.t >= 0) at = add(at, flat, -0.18 * smooth(span(c.t, 0, when - fly))); // coge carrerilla
        double gone = span(ago, last ? 0.18 : 0.06, last ? 0.42 : 0.22);
        if (gone < 1) {
            double punch = ago >= 0 ? 1 + 0.25 * Math.exp(-ago * 30) : 1, held = born * (1 - gone);
            if (ago > 0) at = add(at, way, -0.6 * gone);
            Doll d = new Doll(s, MODEL, add(at, new double[] {0, 1, 0}, -16 * PX * size * held), ahead, 0, size * held, AuraPainter.mix(0xFFFFFF, c.vivid(), 0.14F), AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F), 0.55 + 0.45 * (go > 0 ? 1 : c.charge));
            double[] m = mul(facing(at, ahead, k == 0 || last ? 0 : (k % 2 == 0 ? 0.9 : -0.9) * go), scale(PX * size * held * punch));
            for (String bone : s.bones(MODEL).keySet()) {
                float[] p = s.bones(MODEL).get(bone);
                boolean tail = bone.startsWith("tail"), tip = bone.startsWith("tip");
                double[] mm = mul(m, move(p[0], p[1] - 16, p[2]));
                double flap = (tail || tip ? 1 : 0) * (0.35 * Math.sin(c.since * 9 + k * 2 + number(bone) * 2 - (tip ? 1.1 : 0)) * (go > 0 ? 0.4 : 1) + (go > 0 ? 0 : 0.55));
                if (tip) { // la punta cuelga del cabo
                    float[] q = s.bones(MODEL).get("tail_" + number(bone));
                    double base = 0.35 * Math.sin(c.since * 9 + k * 2 + number(bone) * 2) * (go > 0 ? 0.4 : 1) + (go > 0 ? 0 : 0.55);
                    mm = mul(mul(mul(m, move(q[0], q[1] - 16, q[2])), turn(base, 0, 0)), move(p[0] - q[0], p[1] - q[1], p[2] - q[2]));
                }
                s.bone(MODEL, bone, flap == 0 ? mm : mul(mm, turn(flap * (tip ? 0.6 : 1), 0, 0)), d.tint, d.shine, d.glow);
            }
        }
        if (gone > 0 && gone < 1) flecks(s, c, at, 6, k * 7, (float) (1 - gone), 1);
        if (ago >= 0 && c.struck != null) {
            double[] spot = add(end, way, 0.30);
            flash(s, c, spot, last ? 2.6 : 0.85 + 0.06 * k, 0.6, 40 + k, ago);
            double[] x = norm(cross(way, Math.abs(way[1]) > 0.9 ? new double[] {1, 0, 0} : new double[] {0, 1, 0})), y = cross(x, way);
            if (ago < 0.4) wave(s, c, spot, scaled(x, last ? 3.4 : 1.3), scaled(y, last ? 3.4 : 1.3), ago * 1.6, 0.9);
        }
    }

    private static double[] curve(double[] a, double[] b, double[] c, double u) { return lerp(lerp(a, b, u), lerp(b, c, u), u); }
}
