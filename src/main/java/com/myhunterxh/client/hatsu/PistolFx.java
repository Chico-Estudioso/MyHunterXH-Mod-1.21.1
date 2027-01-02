package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;
import java.util.Map;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Pistola de Nen (Mau del Conjurador). Lanzar: el revólver se monta pieza a pieza en la mano, encandecido, y las cinco balas entran en el tambor. Cada disparo es un aviso con el punto donde se para la bala
 * ({@link Cast#bites}): da una raya de luz, la pistola salta, el tambor gira un hueco y el casquillo sale por un lado. Desaparecer: se desmonta en el aire y se consume.
 */
public final class PistolFx extends HatsuFx {

    static final String MODEL = "nen_pistol";
    static final int SHOTS = 5;
    /** Cuándo está montada, y lo que tarda en deshacerse. */
    static final double MADE = 0.48, GONE = 0.50;
    /** La boca del cañón, en píxeles desde la mano. */
    private static final double[] MUZZLE = {0, 5.6, -19.5}, GATE = {3.4, 5, -1};

    @Override public boolean follows() { return true; }
    @Override public boolean faces() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean parries() { return true; }
    @Override public boolean lends(Cast c) { return c.t >= 0 && c.t < ends(c); }
    @Override public double hands() { return 1e9; }
    @Override public String poses(Cast c) { return c.t < c.lasts ? "finger" : null; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts; }
    @Override public double ends(Cast c) { return Math.max(c.lasts, MADE) + GONE; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "item.armor.equip_chain", 1.0F, 1.4F), new Cue(When.LOOSE, 0.30, "block.iron_door.open", 0.5F, 1.9F), new Cue(When.LOOSE, MADE - 0.04, "block.lever.click", 0.9F, 0.7F),
            new Cue(When.AGAIN, 0, "entity.firework_rocket.blast", 0.8F, 1.3F), new Cue(When.AGAIN, 0.16, "block.chain.step", 0.6F, 1.9F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.6 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.24 * (1 - c.t / 0.6) + 0.04)); }

    /** Cuándo encaja cada pieza, y de dónde viene, en píxeles. */
    private static double[] comes(String bone) {
        return switch (bone) {
            case "grip" -> new double[] {0.00, 0, -9, 4};
            case "frame" -> new double[] {0.07, 0, 9, 3};
            case "drum" -> new double[] {0.14, -13, 1, 0};
            case "barrel", "rim_sight" -> new double[] {0.30, 0, 0, -16};
            case "hammer" -> new double[] {0.38, 0, 9, 5};
            default -> new double[] {0.19 + 0.025 * number(bone), 0, 0, 14}; // las balas, por detrás
        };
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        int shots = Math.min(SHOTS, c.bites.length);
        double ago = shots == 0 ? 9 : c.t - c.bites[shots - 1][3], out = ends(c) - GONE, gone = c.t - out, size = c.mine ? 0.42 : 0.92;
        // Salta hacia arriba y hacia atrás, y baja despacio.
        double kick = ago < 0.03 ? ago / 0.03 : Math.exp(-(ago - 0.03) * 9), shut = c.t < MADE ? 0 : 0.10 * Math.exp(-(c.t - MADE) * 14);
        double[] ahead = c.mine ? norm(add(s.ahead(), s.up(), 0.05)) : norm(way(c.body[1], new double[] {0, 0, -1})), hand = c.hand(s, 1);
        double[] still = mul(facing(hand, ahead, 0), scale(PX * size)), gun = mul(mul(facing(add(add(hand, ahead, -0.10 * kick * size), new double[] {0, 1, 0}, 0.04 * kick * size), ahead, 0), turn(0.55 * kick + shut, 0, 0)), scale(PX * size));
        // El tambor: entra girando, y con cada bala corre un hueco.
        double spin = -1.2566 * (shots - 1 + snap(span(ago, 0.02, 0.14))) * (shots > 0 ? 1 : 0) + 14 * Math.pow(1 - span(c.t, 0.14, 0.52), 2);
        s.held(c.mine);
        for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            String bone = b.getKey();
            if (bone.endsWith("shell")) continue;
            int ball = bone.startsWith("rim_ball") ? number(bone) : 0;
            if (ball > 0 && ball <= shots) continue; // esa ya se ha gastado
            double[] how = comes(bone);
            double in = span(c.t, how[0], how[0] + 0.10), come = snap(in), left = 1 - smooth(span(gone, 0.10, GONE));
            if (in <= 0 || left <= 0) continue;
            float[] p = b.getValue();
            double[] off = {how[1] * (1 - come), how[2] * (1 - come), how[3] * (1 - come)};
            double turned = 0;
            if (gone > 0) { // se abre por donde se montó, y cae
                double k = 0.45 * (1 - Math.pow(1 - span(gone, 0, GONE), 2));
                off = new double[] {how[1] * k, how[2] * k - 70 * gone * gone, how[3] * k};
                turned = gone * (bone.hashCode() % 5 - 2);
            }
            double cock = bone.equals("hammer") ? -0.7 * span(ago, 0.10, 0.20) * (shots > 0 && shots < SHOTS ? 1 : 0) + 0.5 * (1 - snap(span(c.t, 0.42, MADE))) : 0;
            double[] own = mul(move(p[0] + off[0], p[1] - 16 + off[1], p[2] + off[2]), mul(turn(cock + turned, 0, bone.equals("drum") || ball > 0 ? spin : 0), scale((0.35 + 0.65 * in) * left)));
            Forged.bone(s, c, MODEL, bone, mul(gun, own), Forged.heat(c.t - how[0] - 0.10, 0.06 - gone), ball > 0 ? 1 : 0.45 + 0.55 * Math.max(Math.exp(-ago * 7), c.t < MADE ? 0 : Math.exp(-(c.t - MADE) * 6)));
        }
        if (shots > 0) shells(s, c, still, size);
        s.held(false);
        if (c.t > MADE && c.t < MADE + 0.16) edge(s, c, still, c.t - MADE);
        for (int k = 0; k < shots; k++) shot(s, c, at(still, MUZZLE), c.bites[k], ahead, size);
        if (gone > 0) flecks(s, c, at(gun, new double[] {0, 3, -6}), 10, 33, (float) (1 - span(gone, 0.1, GONE)), 1);
    }

    /** Al cerrarse, un brillo corre por el canto del cañón. */
    private static void edge(Stage s, Cast c, double[] gun, double ago) {
        double a = span(ago, 0.03, 0.16), b = span(ago, 0, 0.11);
        streak(s, at(gun, new double[] {0, 8.4, -6 - 13 * a}), at(gun, new double[] {0, 8.4, -6 - 13 * b}), c.mine ? 0.02 : 0.05, c.pale(), 1);
    }

    /** Los casquillos: salen del tambor por su derecha, giran y se apagan. */
    private static void shells(Stage s, Cast c, double[] gun, double size) {
        for (int k = 0; k < Math.min(SHOTS, c.bites.length); k++) {
            double ago = c.t - c.bites[k][3] - 0.07, left = 1 - span(ago, 0.34, 0.5);
            if (ago < 0 || left <= 0) continue;
            double[] m = mul(mul(gun, move(GATE[0] + 34 * ago, GATE[1] + 46 * ago - 150 * ago * ago, GATE[2] + 8 * ago)), mul(turn(ago * 15, ago * 9 + k, 0), scale(0.8 * left)));
            for (String bone : new String[] {"shell", "rim_shell"}) Forged.bone(s, c, MODEL, bone, m, Math.max(0, 1 - ago * 4), left);
        }
    }

    /** La bala: no se la ve llegar, se ve la raya. */
    private static void shot(Stage s, Cast c, double[] from, double[] to, double[] ahead, double size) {
        double ago = c.t - to[3];
        if (ago < 0 || ago > 0.34) return;
        double[][] side = sides(ahead);
        if (ago < 0.20) {
            double go = span(ago, 0, 0.045), back = span(ago, 0.02, 0.12), near = c.mine ? 0.45 : 1;
            line(s, new double[][] {from, lerp(from, to, go)}, 0.010, c.vivid(), 0.7 * (1 - ago / 0.20));
            if (back < 1) streak(s, lerp(from, to, back), lerp(from, to, go), 0.055 * near, c.pale(), 1);
            // En la boca: un aro que se abre y cuatro rayas en aspa, sin tapar el centro.
            double open = 1 - Math.pow(1 - ago / 0.20, 3);
            line(s, arc(add(from, ahead, 0.10), side[0], side[1], (0.10 + 0.24 * open) * size, 0, 1, 14), 0.022 * near, c.vivid(), 1 - ago / 0.20);
            for (int k = 0; k < 4; k++) {
                double a = Math.PI / 4 + k * Math.PI / 2;
                double[] out = norm(add(add(scaled(side[0], Math.cos(a)), side[1], Math.sin(a)), ahead, 0.5));
                streak(s, add(from, out, 0.10 * size + 0.1 * open), add(from, out, (0.20 + 0.34 * open) * size), 0.045 * near * (1 - open), c.pale(), 1);
            }
        }
        double[] hit = {to[0], to[1], to[2]};
        double burst = ago - 0.04;
        if (burst > 0) {
            line(s, arc(hit, side[0], side[1], 0.08 + 0.34 * (1 - Math.pow(1 - burst / 0.30, 3)), 0, 1, 14), 0.03 * (1 - burst / 0.30), c.vivid(), 1);
            Forged.sparks(s, c, hit, 0.05, 9, 2.6, (int) (to[3] * 100), burst);
        }
    }
}
