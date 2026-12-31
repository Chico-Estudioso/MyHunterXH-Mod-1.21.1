package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Nube de Esporas, en dos toques. El primero: una seta le crece debajo de los pies, se aplasta y lo lanza por los aires; arriba, otra le hace de paracaídas. El segundo: tira la suya, que se abre donde apunta, y el
 * suelo se llena de setas, cada una a su altura, que cada segundo se encogen y sueltan veneno. Desaparecer: se arrugan y se caen.
 */
public final class SporeFx extends HatsuFx {

    static final String MODEL = "spore_cloud";
    static final double PUSH = 0.10, WAITS = 10, FLY = 0.30, WILT = 0.8, RADIUS = 5;
    static final int MANY = 19, POISON = 0x9BE36B;

    /** Segundos desde que cae la nube: por debajo de cero, aún no. */
    private static double fallen(Cast c) { return c.again < 0 ? -1 : c.again - FLY; }

    @Override public double ends(Cast c) { return c.again < 0 ? WAITS : c.t - c.again + FLY + Math.max(1.5, c.lasts) + WILT; }
    @Override public boolean busy(Cast c) { return c.t < 0.5 || c.again >= 0 && c.again < 0.5; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = fallen(c); return u < 0 ? 0 : 0.35 * Math.max(0, 1 - u / 0.3); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.fungus.place", 1.4F, 0.6F), new Cue(When.LOOSE, PUSH, "block.slime_block.fall", 1.4F, 0.8F), new Cue(When.LOOSE, PUSH, "entity.slime.jump", 1.2F, 0.7F), new Cue(When.LOOSE, 0.55, "entity.phantom.flap", 0.8F, 1.6F), new Cue(When.AGAIN, 0, "entity.witch.throw", 1.0F, 0.8F),
            new Cue(When.AGAIN, FLY, "entity.puffer_fish.blow_up", 1.6F, 0.6F), new Cue(When.AGAIN, FLY + 0.05, "block.fungus.break", 1.6F, 0.6F), new Cue(When.AGAIN, FLY + 0.18, "block.fungus.place", 1.6F, 0.8F), new Cue(When.AGAIN, FLY + 0.32, "block.fungus.place", 1.6F, 1.0F), new Cue(When.AGAIN, FLY + 1, "entity.puffer_fish.blow_out", 1.2F, 0.7F),
            new Cue(When.AGAIN, FLY + 2, "entity.puffer_fish.blow_out", 1.2F, 0.8F), new Cue(When.AGAIN, FLY + 3, "entity.puffer_fish.blow_out", 1.2F, 0.7F), new Cue(When.AGAIN, FLY + 4, "entity.puffer_fish.blow_out", 1.2F, 0.8F), new Cue(When.AGAIN, FLY + 5, "entity.puffer_fish.blow_out", 1.2F, 0.7F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    /** Una seta de pie. {@code squash}: lo aplastado del sombrero, de 0 a 1; {@code flat}: false si es de las picudas. */
    private static void toad(Stage s, Cast c, double[] foot, double yaw, double lean, double size, double grow, double squash, boolean wide, double glow) {
        if (grow <= 0) return;
        int cap = AuraPainter.mix(c.vivid(), wide ? 0xFFFFFF : 0x5A2A8A, wide ? 0.12F : 0.18F), stem = AuraPainter.mix(0xFFFFFF, c.rgb, 0.10F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F), dot = 0xFFFFFF;
        double up = PX * size * grow, fat = PX * size * (0.55 + 0.45 * grow);
        double[] m = mul(move(foot), turn(lean * Math.cos(yaw), 0, lean * Math.sin(yaw)));
        double high = (wide ? 15 : 13) * (1 - 0.30 * squash);
        s.bone(MODEL, "stem", mul(m, scale(fat * (wide ? 1 : 0.75) * (1 + 0.15 * squash), up * (1 - 0.30 * squash), fat * (wide ? 1 : 0.75) * (1 + 0.15 * squash))), stem, shine, glow * 0.6);
        double[] top = mul(mul(m, move(0, high * up, 0)), mul(turn(0, yaw, 0), scale(fat * (1 + 0.28 * squash), up * (1 - 0.45 * squash), fat * (1 + 0.28 * squash))));
        if (wide) { s.bone(MODEL, "cap", top, cap, shine, glow); s.bone(MODEL, "gills", top, AuraPainter.mix(c.vivid(), 0x2A1040, 0.5F), POISON, 0.8); s.bone(MODEL, "spots", top, dot, 0xFFFFFF, 0.6); }
        else s.bone(MODEL, "cone", top, cap, shine, glow);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] here = {0, s.floor(0, 0), 0};
        // La que lo lanza.
        double wilt = span(c.t, 0.9, 1.5);
        if (wilt < 1) {
            double squash = c.t < PUSH ? smooth(c.t / PUSH) * 0.9 : 0.9 * Math.exp(-(c.t - PUSH) * 5) * Math.cos((c.t - PUSH) * 26);
            if (!c.mine || c.t > 0.18) toad(s, c, here, 0.4, 0, 1.75, snap(c.t / 0.08) * (1 - smooth(wilt)), squash, true, 0.35 + 0.65 * Math.exp(-c.t * 5));
            double ago = c.t - PUSH;
            ring(s, here, 12, 0.8, 2.6, 0.32, 0xA8977F, 2, ago / 0.5);
            wave(s, c, here, 2.8, ago);
            if (ago > 0 && ago < 0.45) for (int k = 0; k < 8; k++) { double a = k * 0.785, y = 0.8 + 7 * ago; streak(s, new double[] {Math.cos(a) * 0.8, y - 1.2, Math.sin(a) * 0.8}, new double[] {Math.cos(a) * 0.6, y, Math.sin(a) * 0.6}, 0.05, k % 2 == 0 ? 0xFFFFFF : c.pale(), 1 - ago / 0.45); }
        }
        // La que le hace de paracaídas, hasta que la tira o toca el suelo.
        double air = c.feet[1] - s.floor(c.feet[0], c.feet[2]), hang = snap(span(c.t, 0.32, 0.52)) * (c.t > 0.8 ? smooth(clamp(air / 0.6)) : 1);
        double[] over = {c.feet[0] + 0.06 * Math.sin(c.t * 2.2), c.feet[1] + 2.45, c.feet[2]};
        if (c.again < 0 && hang > 0 && c.t < 3.6) {
            double sway = 0.10 * Math.sin(c.t * 2.6);
            double[] m = mul(move(over), mul(turn(sway, 0, sway * 0.7), scale(PX * 1.25 * hang)));
            int cap = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.12F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F);
            s.bone(MODEL, "cap", m, cap, shine, 0.4);
            s.bone(MODEL, "spots", m, 0xFFFFFF, 0xFFFFFF, 0.6);
            s.bone(MODEL, "gills", m, AuraPainter.mix(c.vivid(), 0x2A1040, 0.5F), POISON, 0.8);
            if (!c.mine) for (int e = -1; e <= 1; e += 2) thread(s, c, rope(c.hand(s, e), at(m, new double[] {e * 6, 0, 0}), 0.02, 0.02, c.t, 4), 0.014, hang);
            for (int k = 0; k < 10 && !c.mine; k++) { double v = (c.t * 0.7 + k * 0.1) % 1, a = k * 2.4; fleck(s, c.dyed(k % 2 == 0 ? POISON : c.rgb), new double[] {over[0] + Math.cos(a) * 0.75, over[1] - 0.1 - 1.6 * v, over[2] + Math.sin(a) * 0.75}, 0.22, (float) ((1 - v) * hang)); }
        }
        if (c.again < 0 || c.struck == null) return;
        // La que tira.
        double[] hand = c.hand(s, 1), goal = c.struck;
        double u = c.again / FLY, drop = c.again - FLY, stay = Math.max(1.5, c.lasts), over2 = drop - stay;
        if (u < 1) {
            double[] at = bend(hand, add(lerp(hand, goal, 0.35), new double[] {0, 1.4, 0}, 1), add(goal, new double[] {0, 2.2, 0}, 1), goal, u);
            double[] m = mul(move(at), mul(turn(c.again * 16, c.again * 9, 0), scale(PX * (0.45 + 0.35 * u))));
            s.bone(MODEL, "cone", m, AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.12F), 0xFFFFFF, 1);
            for (int k = 0; k < 8; k++) { double v = u - 0.05 * k; if (v > 0) puff(s, bend(hand, add(lerp(hand, goal, 0.35), new double[] {0, 1.4, 0}, 1), add(goal, new double[] {0, 2.2, 0}, 1), goal, v), 0.22 + 0.03 * k, k % 2 == 0 ? 0xB993DC : 0xA9D88A, k, k, 0.5); }
        }
        if (drop < 0) return;
        double fade = 1 - span(over2, 0, WILT * 0.7);
        Cast green = c.dyed(POISON);
        flash(s, c, add(goal, new double[] {0, 0.8, 0}, 1), 2.0, 0.6, 1, drop);
        wave(s, c, goal, RADIUS, drop);
        zone(s, c, goal[0], goal[2], RADIUS * snap(drop / 0.35), (float) fade);
        double pulse = drop > 0.6 && over2 < 0 ? drop % 1.0 : -1, squash = pulse < 0 ? 0 : pulse > 0.82 ? (pulse - 0.82) / 0.18 * 0.8 : 0.8 * Math.exp(-pulse * 9) * Math.cos(pulse * 26);
        for (int k = 0; k < MANY; k++) {
            int key = c.seed + k * 23;
            double a = k * 2.399 + 0.5, d = k == 0 ? 0 : RADIUS * 0.90 * Math.sqrt((k + 0.4) / MANY), x = goal[0] + Math.cos(a) * d, z = goal[2] + Math.sin(a) * d, size = k == 0 ? 2.7 : 0.55 + 1.15 * AuraPainter.rnd(key, 1) * AuraPainter.rnd(key, 2) + (k % 6 == 3 ? 0.8 : 0), born = 0.05 + 0.055 * d + 0.06 * AuraPainter.rnd(key, 3), age = drop - born;
            if (age < 0 || length(sub(new double[] {x, goal[1] + size, z}, s.eye())) < 0.8 + size * 0.6) continue;
            double die = span(over2, 0.25 * AuraPainter.rnd(key, 4), WILT), sink = smooth(die);
            toad(s, c, new double[] {x, s.floor(x, z) - 0.02, z}, a, 0.10 * AuraPainter.rnd(key, 5) + 1.1 * sink, size, snap(age / 0.16) * (1 - 0.85 * sink), Math.max(0.5 * sink, squash * (0.6 + 0.4 * AuraPainter.rnd(key, 6))), k == 0 || k % 3 != 0, 0.25 + 0.6 * Math.exp(-age * 6) + (pulse >= 0 && pulse < 0.3 ? 0.4 * (1 - pulse / 0.3) : 0));
            if (pulse >= 0 && pulse < 0.6 && size > 0.9) for (int i = 0; i < 5; i++) { double b = i * 1.2566 + k, v = pulse / 0.6, y = s.floor(x, z) + size * 0.95 + 1.3 * Math.sqrt(v); puff(s, new double[] {x + Math.cos(b) * (0.3 + 0.9 * v) * size * 0.7, y, z + Math.sin(b) * (0.3 + 0.9 * v) * size * 0.7}, 0.26 + 0.10 * size, i % 2 == 0 ? 0xB993DC : 0xA9D88A, key + i, (int) (v * FxPainter.PUFF_LIFE), 0.45); }
        }
        // La niebla, que da vueltas a ras de suelo, y las esporas que suben.
        for (int k = 0; k < 34 && fade > 0; k++) {
            int key = c.seed * 3 + k * 7;
            double v = (drop * 0.42 + AuraPainter.rnd(key, 1)) % 1, a = k * 2.399 + 0.35 * drop, d = RADIUS * 0.95 * Math.sqrt(AuraPainter.rnd(key, 2)) * Math.min(1, drop / 0.4), x = goal[0] + Math.cos(a) * d, z = goal[2] + Math.sin(a) * d;
            if (length(sub(new double[] {x, goal[1] + 0.6, z}, s.eye())) < 1.6) continue;
            puff(s, new double[] {x, s.floor(x, z) + 0.35 + 0.9 * v, z}, (0.45 + 0.35 * AuraPainter.rnd(key, 3)) * (0.4 + 0.6 * fade), k % 3 == 0 ? 0xA9D88A : 0xB993DC, key, (int) (v * FxPainter.PUFF_LIFE), 0.4);
            if (k % 2 == 0) fleck(s, k % 4 == 0 ? green : c, new double[] {x, s.floor(x, z) + 0.3 + 2.6 * v, z}, 0.26, (float) ((1 - v) * fade));
        }
    }
}
