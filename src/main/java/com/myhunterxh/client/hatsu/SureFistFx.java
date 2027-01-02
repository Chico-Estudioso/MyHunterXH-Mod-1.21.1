package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Puño certero (Mau del Potenciador). Cuatro placas se abren en abanico encima de la mano y se cierran todas de un chasquido, sobre los nudillos. Cada puñetazo ({@code again}) deja en el aire la marca de los cuatro,
 * que aguanta un momento y se parte. Al acabar saltan una detrás de otra.
 */
public final class SureFistFx extends HatsuFx {

    static final String MODEL = "sure_fist";
    /** Cuándo se cierran, hasta cuándo se ve el puño de cerca, lo que dura la marca y lo que tarda en quitárselas. */
    static final double SHUT = 0.15, SEEN = 0.55, MARK = 0.34, GONE = 0.6;

    @Override public double ends(Cast c) { return c.lasts + GONE; }
    @Override public boolean follows() { return true; }
    @Override public boolean bites() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double hands() { return SEEN; }
    @Override public boolean sleeves(Cast c) { return c.t > SEEN && c.t < c.lasts + 0.3; }
    @Override public double shock(Cast c) { return c.again < 0 ? 0 : 0.18 * Math.max(0, 1 - c.again / 0.15); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "item.armor.equip_chain", 0.8F, 1.3F), new Cue(When.LOOSE, SHUT, "item.armor.equip_gold", 1.0F, 0.8F), new Cue(When.LOOSE, SHUT, "block.copper.place", 0.7F, 1.5F),
            new Cue(When.AGAIN, 0, "entity.player.attack.crit", 0.8F, 0.9F), new Cue(When.AGAIN, 0, "block.copper.hit", 0.9F, 0.7F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, c.t > c.lasts ? 0 : 0.10 + 0.14 * Math.max(0, 1 - c.t / 0.4))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.body == null) return;
        if (!c.mine) glove(s, c, c.body[2]);
        else if (c.t < SEEN) { // se mira el puño mientras se cierran
            double seen = smooth(c.t / 0.10) * (1 - smooth(span(c.t, SEEN - 0.18, SEEN)));
            s.held(true);
            double[] wrist = add(add(add(s.eye(), s.right(), 0.52 * c.side), s.up(), -1.05 + 0.60 * seen), s.ahead(), 1.25);
            glove(s, c, forearm(s, c, wrist, norm(add(add(s.ahead(), s.up(), 0.75), s.right(), -0.35 * c.side))));
            s.held(false);
        }
        if (c.again >= 0 && c.struck != null) mark(s, c);
    }

    /** En primera persona, mientras duran: encima del brazo de Minecraft. */
    @Override public void sleeve(Stage s, Cast c, int arm, double[] m) { if (arm == 2) glove(s, c, m); }

    /** Las cuatro placas y su banda. {@code m}: de los píxeles del brazo a su sitio. */
    private static void glove(Stage s, Cast c, double[] m) {
        double[] own = mul(mul(worn(m), move(1, -8, 0)), scale(0.5));
        double over = c.t - c.lasts, clack = Gilt.clack(c.t - SHUT), kick = c.again < 0 ? 0 : Math.exp(-c.again * 14), lit = Math.max(Math.max(kick, c.t < SHUT ? 0.8 : Math.exp(-(c.t - SHUT) * 7)), 0.34 + 0.06 * Math.sin(c.t * 5));
        var bones = s.bones(MODEL);
        double band = snap(span(c.t, 0, 0.07)) * (1 - span(over, 0.18, 0.3));
        if (band > 0.02) part(s, c, own, bones.get("band"), "band", 0, 0, band, lit);
        for (int k = 1; k <= 4; k++) {
            double grow = snap(span(c.t, 0.012 * k, 0.05 + 0.012 * k)), close = span(c.t, SHUT - 0.045, SHUT), open = (1.15 + 0.28 * k) * (1 - close * close) + 0.16 * clack, pops = over - 0.05 * (k - 1);
            if (pops > 0) { // salta: se abre de golpe y cae
                double[] from = at(own, new double[] {bones.get("plate_" + k)[0], -8, -6});
                if (pops < 0.45) shard(s, c, MODEL, "plate_" + k, from, new float[] {(float) (0.9 * (k - 2.5)), 2.2F, 0.8F}, c.mine ? 0.3 : 0.5, (float) pops, (float) (1 - span(pops, 0.2, 0.45)), Gilt.tint(c), Gilt.shine(c));
                continue;
            }
            for (String bone : new String[] {"plate_" + k, "rim_" + k}) if (grow > 0.02) part(s, c, own, bones.get(bone), bone, open, 2.2 * kick, grow, lit);
        }
        if (c.t >= SHUT && c.t < SHUT + 0.5) Gilt.chips(s, c, at(own, new double[] {0, -6, -3}), new double[] {0, 0.25, 0}, 7, 1.5, c.mine ? 0.35 : 0.8, 3, c.t - SHUT);
    }

    private static void part(Stage s, Cast c, double[] own, float[] p, String bone, double open, double out, double size, double lit) {
        if (p != null) Gilt.bone(s, c, MODEL, bone, mul(own, mul(move(p[0], p[1] - 16 - out, p[2]), mul(turn(open, 0, 0), scale(size)))), lit);
    }

    /** La marca de los cuatro nudillos: cuatro placas clavadas en el aire, donde ha dado. */
    private static void mark(Stage s, Cast c) {
        double ago = c.again;
        double[] flat = norm(new double[] {c.struck[0] - c.feet[0], 0, c.struck[2] - c.feet[2]}), side = {-flat[2], 0, flat[0]}, up = {0, 1, 0};
        double[] at = add(add(c.struck, up, c.tall * 1.12), flat, -c.wide - 0.18);
        if (ago < MARK) {
            double in = span(ago, 0, 0.035), left = 1 - span(ago, MARK - 0.05, MARK), press = (1 - in) * 0.5 - 0.05 * Gilt.clack(ago - 0.035);
            for (int k = 0; k < 4; k++) {
                double high = k == 1 || k == 2 ? 0.055 : -0.02;
                double[] p = add(add(add(at, side, (k - 1.5) * 0.225), up, high), flat, -press);
                Gilt.plate(s, c, mul(facing(p, flat, 0), turn(Math.PI / 2, 0, 0)), 0.205 * (1 + 0.5 * (1 - in)) * left, Math.max(0.45, 1 - ago / 0.25));
            }
        }
        flash(s, c, at, 0.55, 0.3, 21 + (int) (c.t - ago), ago);
        for (int k = 0; k < 4; k++) Gilt.chips(s, c, add(at, side, (k - 1.5) * 0.225), scaled(flat, -0.2), 3, 1.3, 0.55, 40 + k, ago - MARK + 0.05);
        Gilt.chips(s, c, at, scaled(flat, -0.5), 6, 2.2, 0.6, 50, ago);
    }
}
