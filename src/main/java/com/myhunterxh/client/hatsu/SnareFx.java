package com.myhunterxh.client.hatsu;

import java.util.List;
import java.util.Map;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Cepo (Mau del Conjurador). Lanzar: la estaca se clava, el aro sale del suelo cerrado y se abre de un chasquido. Dura: espera abierto, con las puntas que respiran. Golpear ({@code mode} 1, un dibujo aparte): las mordazas
 * se cierran de golpe, se para un instante, la cadena se tensa y el hierro tiembla con los tirones. Desaparecer: se suelta, se calienta y se consume hacia el centro.
 * El aro mide lo que pilla, 0,8 bloques. {@link Cast#struck} es el sitio del cepo.
 */
public final class SnareFx extends HatsuFx {

    static final String MODEL = "snare";
    /** Cuándo está hecho y cuándo abierto, lo que tarda en cerrarse y lo que tarda en irse. */
    static final double MADE = 0.14, OPEN = 0.38, BITES = 0.055, LEAVES = 0.45, R = 0.78;
    /** Dónde está la estaca. */
    private static final double[] STAKE = {1.30, 0, -0.42};
    private static final double SHUT = 1.48;

    @Override public boolean renews() { return true; }
    @Override public boolean springs(int mode) { return mode == 1; }
    @Override public boolean owns() { return true; }
    @Override public boolean turns() { return false; }
    @Override public boolean busy(Cast c) { return c.mode == 0 && c.t < 0.5; }
    @Override public double ends(Cast c) { return Math.max(c.lasts, 0.5) + LEAVES; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return (cue.at() < 0.01) == (mode == 1); }
    @Override public double shock(Cast c) { return c.mode == 1 ? 0.25 * Math.max(0, 1 - c.t / 0.25) : 0; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.04, "block.chain.place", 1.0F, 0.8F), new Cue(When.LOOSE, 0.30, "block.iron_trapdoor.open", 0.8F, 1.3F),
            new Cue(When.LOOSE, 0, "entity.evoker_fangs.attack", 1.0F, 1.2F), new Cue(When.LOOSE, 0.001, "block.anvil.land", 0.4F, 1.5F));

    @Override public Look aura(Cast c) { return c.mode != 0 || c.t < 0 || c.t > 0.4 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.26 * (1 - c.t / 0.4) + 0.04)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.struck == null || c.t < 0 || c.t > ends(c)) return;
        boolean bit = c.mode == 1;
        double out = ends(c) - LEAVES, gone = c.t - out, left = 1 - smooth(span(gone, 0.14, LEAVES));
        double[] at = {c.struck[0], s.floor(c.struck[0], c.struck[2]) + 0.02, c.struck[2]}, peg = add(at, STAKE, 1);
        peg[1] = s.floor(peg[0], peg[2]);
        // Las mordazas: 0, tumbadas; SHUT, cerradas sobre lo que haya en medio.
        double close = Math.acos(clamp(Math.max(0.10, Math.min(0.6, c.wide * 0.75)) / R)), jaw, hold = c.t - BITES, pull = 0, lit;
        if (bit) {
            double struggle = hold < 0.12 || gone > -0.1 ? 0 : Math.max(0, Math.sin(hold * 9)) * Math.sin(hold * 55);
            jaw = c.t < BITES ? close * Math.pow(c.t / BITES, 1.6) : close - 0.10 * Math.exp(-Math.max(0, hold - 0.07) * 16) * Math.sin(Math.max(0, hold - 0.07) * 50) - 0.05 * struggle;
            pull = hold < 0 ? 0 : 0.07 * snap(span(hold, 0.05, 0.12)) + 0.02 * struggle;
            lit = 0.5 + 0.5 * Math.exp(-Math.max(0, hold) * 4) + 0.2 * Math.abs(struggle);
        } else {
            double open = c.t < 0.18 ? 0 : snap(span(c.t, 0.18, OPEN - 0.06));
            jaw = SHUT * (1 - open) - 0.05 * Math.exp(-Math.max(0, c.t - OPEN) * 12) * (c.t > OPEN ? 1 : 0);
            lit = c.t < OPEN ? 0.5 : Math.max(Math.exp(-(c.t - OPEN) * 5), 0.42 + 0.22 * Math.sin(c.clock * 2.6));
        }
        if (gone > 0) jaw = bit ? jaw * (1 - snap(span(gone, 0, 0.12))) : SHUT * 0.9 * smooth(span(gone, 0, 0.3));
        double made = bit ? 1 : snap(span(c.t, 0.04, MADE)), up = bit ? 0 : -0.25 * (1 - made), hot = Forged.heat(bit ? 9 : c.t - MADE, -gone);
        double[] tug = norm(sub(at, peg)), mid = add(at, tug, pull);
        double[] m = mul(move(mid[0], mid[1] + up, mid[2]), scale(PX * (0.5 + 0.5 * made) * (0.15 + 0.85 * left) * (left > 0 ? 1 : 0)));
        if (made > 0 && left > 0) for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            String bone = b.getKey();
            if (bone.equals("stake") || bone.equals("link") || bone.equals("tip")) continue;
            float[] p = b.getValue();
            double turn = bone.endsWith("_a") ? -jaw : bone.endsWith("_b") ? jaw : 0, press = bone.endsWith("plate") && bit ? -0.8 : 0;
            Forged.bone(s, c, MODEL, bone, mul(m, mul(move(p[0], p[1] - 16 + press, p[2]), turn(turn, 0, 0))), hot, bone.equals("rim_plate") && bit ? 0.2 : lit);
        }
        // La estaca cae de punta, y la cadena va del aro a ella.
        double drop = bit ? 1 : span(c.t, 0, 0.09), sunk = 0.5 * PX * 10;
        float[] sp = s.bones(MODEL).get("stake");
        if (sp != null && left > 0) s.bone(MODEL, "stake", mul(move(peg[0], peg[1] + sunk * 0.55 + 1.1 * (1 - drop * drop) - 0.05 * (1 - left), peg[2]), mul(turn(0, 0.5, -0.16 - (bit ? 0.10 * span(hold, 0.05, 0.12) : 0)), scale(PX * left))), Forged.tint(c, hot), Forged.shine(c), hot);
        if (drop >= 1 && left > 0.5 && (bit || c.t > MADE)) {
            double[] a = add(mid, norm(sub(peg, mid)), 0.84), b = {peg[0], peg[1] + 0.34, peg[2]};
            a[1] += 0.06;
            double slack = bit ? 0.16 * (1 - span(hold, 0.03, 0.10)) : 0.16, hum = bit && hold > 0.1 ? 0.03 * Math.exp(-(hold - 0.1) * 6) * Math.sin(hold * 90) : 0;
            double[][] path = rope(a, b, slack, 0, 0, 7);
            for (int i = 1; i < path.length - 1; i++) path[i][1] = Math.max(s.floor(path[i][0], path[i][2]) + 0.03, path[i][1] + hum * Math.sin(Math.PI * i / (path.length - 1)));
            chain(s, c, MODEL, path, 3.2, 0.9, k -> 1, Forged.tint(c, hot), Forged.shine(c), hot);
        }
        if (bit) {
            ring(s, at, 9, 0.75, 0.55, 0.17, 0xA39A8C, 5, hold / 0.45);
            if (hold >= 0) for (int k = -1; k <= 1; k++) Forged.sparks(s, c, add(mid, new double[] {0.34 * k, Math.sin(close) * R, 0}, 1), 0.04, 6, 2.2, 40 + k, hold - 0.01);
        } else {
            Forged.sparks(s, c, peg, 0.06, 7, 1.8, 11, c.t - 0.09);
            if (c.t > OPEN - 0.06) Forged.sparks(s, c, at, R, 10, 1.4, 21, c.t - OPEN + 0.06);
        }
        if (gone > 0.05) flecks(s, c, add(at, new double[] {0, 0.25, 0}, 1), 10, 51, (float) left, 1);
    }
}
