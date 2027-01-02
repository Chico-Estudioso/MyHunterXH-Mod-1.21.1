package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Marca de vuelta (Mau del Especialista). Dejarla ({@code mode} 0): pisa, y bajo el pie se despliega su huella, con un lazo del que sale una cinta que lo sigue adonde vaya. Cuanto más lejos, menos se le ve la parte de en
 * medio. Volver ({@code mode} 1, un dibujo aparte, con el cero en la marca y {@link Cast#struck} en el pecho, donde estaba): la cinta se recoge de golpe, llega dándole vueltas y se abre con él dentro.
 */
public final class ReturnMarkFx extends HatsuFx {

    static final String MODEL = "return_mark";
    private static final double PRINTS = 0.10, LEAVES = 0.6, BACK = 0.95, REELS = 0.16;

    @Override public double ends(Cast c) { return c.mode == 1 ? BACK : c.lasts + LEAVES; }
    @Override public boolean busy(Cast c) { return c.mode == 0 && c.t < 0.35; }
    @Override public boolean owns() { return true; }
    @Override public boolean stays() { return true; }
    @Override public boolean springs(int mode) { return mode == 1; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.sound().startsWith("entity.player") || cue.sound().endsWith("flap") ? mode == 1 : mode == 0; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.wool.step", 1.2F, 0.7F), new Cue(When.LOOSE, PRINTS, "item.armor.equip_leather", 0.9F, 1.4F), new Cue(When.LOOSE, 0, "entity.player.teleport", 0.7F, 1.4F), new Cue(When.LOOSE, REELS, "entity.phantom.flap", 0.8F, 1.6F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double yaw = Math.atan2(c.aim[0], c.aim[2]), ground = s.floor(0, 0);
        double[] foot = {0, ground + 0.02, 0};
        if (c.mode == 1) { back(s, c, foot, yaw); return; }
        double over = c.t - c.lasts, left = 1 - smooth(span(over, 0, 0.35)), lit = Math.max(0.45 + 0.15 * Math.sin(c.t * 2.4), Math.exp(-c.t * 4));
        print(s, c, foot, yaw, c.t, left, lit);
        Gauze.lint(s, c, foot, 0.22, 7, 0.6, 2, c.t - 0.04);
        if (over > 0) Gauze.lint(s, c, foot, 0.25, 9, 0.7, 6, over);
        tether(s, c, add(foot, new double[] {0, 0.16, 0}, 1), span(c.t, PRINTS, PRINTS + 0.25), left);
    }

    /** La huella: el talón, la planta y los dedos, de uno en uno, y encima, el lazo. */
    private static void print(Stage s, Cast c, double[] foot, double yaw, double t, double left, double lit) {
        double[] m = mul(mul(move(foot), turn(0, yaw + Math.PI, 0)), scale(PX * 1.0));
        var bones = s.bones(MODEL);
        int k = 0;
        for (String b : bones.keySet()) {
            double own = snap(span(t, 0.02 + 0.014 * k, 0.09 + 0.014 * k)) * left;
            float[] p = bones.get(b);
            k++;
            if (own <= 0.02) continue;
            boolean bow = b.equals("bow");
            double lift = bow ? 2.8 + 0.5 * Math.sin(t * 2.4) : 0.5 + 5 * (1 - left) * (1 + 0.3 * k);
            Gauze.bone(s, c, MODEL, b, mul(m, mul(move(p[0], lift, p[2] + (bow ? 6.5 : 0)), bow ? mul(turn(-0.9, 0, 0.10 * Math.sin(t * 3)), scale(0.62 * own)) : scale(own))), lit);
        }
    }

    /** La cinta, de la huella a su cintura. Cerca de los dos cabos se ve; por en medio, cuanto más larga, menos. */
    private static void tether(Stage s, Cast c, double[] from, double grown, double left) {
        if (grown <= 0.02 || left <= 0.02) return;
        double[] to = c.body == null || c.mine ? add(c.feet, new double[] {0, 0.85, 0}, 1) : at(worn(c.body[1]), new double[] {0, -10.5, 2.6});
        double far = length(sub(to, from));
        int many = (int) Math.max(10, Math.min(44, Math.round(far / 0.35)));
        double[][] path = new double[many + 1][];
        for (int i = 0; i <= many; i++) {
            double u = i / (double) many * grown, d = Math.min(u, 1 - u) * far, slack = Math.min(0.30, 0.10 + 0.05 * far) * Math.min(1, d / 0.8);
            double[] p = lerp(from, to, u);
            p[0] += slack * Math.sin(u * far * 1.3 + c.t * 1.4);
            p[1] += slack * 0.8 * Math.sin(u * far * 0.9 - c.t * 1.9 + 1) - 0.25 * Math.min(1, far / 4) * Math.sin(Math.PI * u);
            p[2] += slack * Math.cos(u * far * 1.1 - c.t * 1.2);
            p[1] = Math.max(p[1], s.floor(p[0], p[2]) + 0.06);
            path[i] = p;
        }
        double see = 5 / Math.max(5, far);
        Gauze.ribbon(s, c, path, u -> 0.17 + 0.05 * Math.sin(u * many * 0.9), u -> left * Math.max(0.22 * see, clamp(1.15 - Math.min(u, 1 - u) * far / 6)), far * 0.10, 0.55);
    }

    /** La vuelta. */
    private static void back(Stage s, Cast c, double[] foot, double yaw) {
        double reel = smooth(c.t / REELS), ago = c.t - REELS, open = span(ago, 0.02, 0.42);
        double[] chest = {0, foot[1] + 1.0, 0};
        print(s, c, foot, yaw, 1, 1 - smooth(span(c.t, 0.10, 0.45)), 1);
        if (c.struck != null) {
            double[][] path = new double[26][];
            double far = length(sub(c.struck, chest));
            if (reel < 1) { // lo que queda de cinta corre hacia aquí, tirante, y trae detrás un remolino
                for (int i = 0; i < 26; i++) {
                    double u = i / 25.0, w = 0.35 * u * u * Math.min(1, far / 4), a = u * far * 1.6 - c.t * 40;
                    path[i] = add(lerp(chest, lerp(c.struck, chest, reel), u), new double[] {w * Math.cos(a), w * Math.sin(a), w * Math.sin(a * 0.7)}, 1);
                }
                Gauze.ribbon(s, c, path, u -> 0.14 + 0.34 * u, u -> 0.4 + 0.6 * u, far * 0.15, 1);
            }
            Gauze.lint(s, c, add(c.struck, new double[] {0, -0.5, 0}, 1), 0.35, 12, 0.9, 11, c.t);
        }
        // Tres vueltas alrededor de él, que se sueltan de dentro afuera y se van hacia arriba
        if (open < 1 && c.t > REELS * 0.5) {
            double r = (c.mine ? 1.1 : 0.55) + 0.75 * (1 - (1 - open) * (1 - open)), left = 1 - smooth(span(open, 0.35, 1));
            double[][] path = new double[40][];
            for (int i = 0; i < 40; i++) {
                double u = i / 39.0, a = u * 15 + 7 * open + c.t * 3;
                path[i] = new double[] {Math.cos(a) * r, foot[1] + 0.15 + 1.75 * u + 0.9 * open * open, Math.sin(a) * r};
            }
            Gauze.ribbon(s, c, path, u -> 0.26 * Math.sin(Math.PI * (0.08 + 0.84 * u)) + 0.02, u -> left, 0, 1 - open);
        }
        flash(s, c, chest, c.mine ? 0 : 0.5, 0.45, 4, ago);
        Gauze.lint(s, c, add(foot, new double[] {0, 0.7, 0}, 1), 0.65, 12, 0.8, 15, ago - 0.10);
    }
}
