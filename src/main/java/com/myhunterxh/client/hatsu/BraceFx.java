package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Encajar (Mau del Potenciador). Dos placas gordas entran cada una por un lado y chocan en equis delante del pecho. Esperan. Al llegar el golpe ({@code again}, con quien lo da en {@link Cast#struck}) se abollan hacia dentro, aguantan un
 * instante y saltan: la misma equis sale disparada y se le queda estampada mientras está descubierto. Si no llega nada, se separan.
 */
public final class BraceFx extends HatsuFx {

    static final String MODEL = "brace";
    /** Cuándo chocan, lo que aguantan abolladas, lo que tarda el rebote en llegar y lo que se queda la marca: lo mismo que descubierto. */
    static final double CLASH = 0.12, GIVES = 0.09, FLIES = 0.07, OPEN = 1.5, GONE = 0.3, SIZE = 0.66;

    @Override public boolean follows() { return true; }
    @Override public boolean faces() { return true; }
    @Override public boolean bites() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.again < 0 ? c.t < c.lasts : c.again < GIVES; }
    @Override public double holds() { return 0.3; }
    @Override public double ends(Cast c) { return c.again >= 0 ? c.t - c.again + OPEN + 0.35 : c.lasts + GONE; }
    @Override public double shock(Cast c) { return c.again < 0 ? 0 : 0.35 * Math.max(0, 1 - c.again / 0.3); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "item.armor.equip_gold", 1.0F, 0.7F), new Cue(When.LOOSE, CLASH, "block.copper.place", 1.0F, 0.6F), new Cue(When.LOOSE, CLASH, "item.armor.equip_netherite", 1.0F, 0.9F),
            new Cue(When.AGAIN, 0, "item.shield.block", 1.0F, 0.7F), new Cue(When.AGAIN, GIVES, "block.copper.hit", 1.0F, 1.5F), new Cue(When.AGAIN, GIVES + FLIES, "entity.player.attack.knockback", 1.0F, 0.9F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] ahead = c.mine ? s.ahead() : norm(new double[] {c.aim[0], 0, c.aim[2]}), up = {0, 1, 0};
        double near = c.mine ? 0.52 : 1, hit = c.again, over = hit < 0 ? c.t - c.lasts : -1;
        double[] mid = c.mine ? add(add(s.eye(), ahead, 1.0), s.up(), -0.66) : add(add(c.feet, up, 1.10), ahead, 0.72);
        if (hit < 0 || hit < GIVES + 0.42) {
            double dent = hit < 0 ? 0.10 * Gilt.clack(c.t - CLASH) : hit < GIVES ? snap(span(hit, 0, 0.035)) : -0.55 * Math.exp(-(hit - GIVES) * 11) * Math.cos((hit - GIVES) * 30), broke = hit < 0 ? 0 : span(hit, GIVES + 0.12, GIVES + 0.40);
            double apart = c.t < CLASH ? 1 - span(c.t, 0, CLASH) * span(c.t, 0, CLASH) : over > 0 ? smooth(over / GONE) : 0, lit = Math.max(hit < 0 ? 0 : Math.exp(-hit * 5), Math.max(0.34 + 0.08 * Math.sin(c.t * 7), c.t < CLASH ? 0.7 : Math.exp(-(c.t - CLASH) * 7)));
            double[] m = mul(facing(add(mid, ahead, -0.22 * near * dent), ahead, 0), scale(PX * SIZE * near));
            for (int k = 1; k <= 4; k++) {
                int plate = k % 2; // cada placa, sus dos mitades: se dobla por el medio
                double slide = 26 * apart * (plate == 1 ? -1 : 1), size = Math.min(1, c.t / 0.05) * (over > 0 ? 1 - smooth(over / GONE) : 1) * (1 - broke);
                double turn = Math.PI / 4 + Math.PI / 2 * (k - 1), line = plate == 1 ? Math.PI / 4 : 3 * Math.PI / 4;
                if (size <= 0.02) continue;
                double[] one = mul(m, mul(move(Math.cos(line) * slide, Math.sin(line) * Math.abs(slide), 0), mul(turn(0, 0, turn), mul(turn(0, 0.42 * dent, 0), mul(turn(0, 0, -turn), scale(size))))));
                Gilt.bone(s, c, MODEL, "arm_" + k, one, lit);
                Gilt.bone(s, c, MODEL, "rim_" + k, one, lit);
            }
            double boss = snap(span(c.t, CLASH - 0.02, CLASH + 0.06)) * (over > 0 ? 1 - smooth(over / 0.1) : 1) * (1 - broke);
            if (boss > 0.02) for (String bone : new String[] {"boss", "rim_boss"}) Gilt.bone(s, c, MODEL, bone, mul(m, mul(move(0, 0, 2.5 * Math.max(0, dent)), scale(boss))), lit);
            Gilt.chips(s, c, add(mid, ahead, 0.1), scaled(ahead, 0.3), 8, 1.7, 0.8 * near, 3, c.t - CLASH);
            if (over > 0) Gilt.chips(s, c, mid, new double[3], 6, 1.4, 0.7 * near, 8, over - 0.1);
            if (hit >= 0) {
                flash(s, c, add(mid, ahead, 0.25 * near), 0.5 * near, 0.3, 31, hit);
                for (int k = 0; k < 4; k++) { double a = Math.PI / 4 + k * Math.PI / 2; Gilt.chips(s, c, at(m, new double[] {Math.cos(a) * 10, Math.sin(a) * 10, 0}), new double[3], 4, 1.8, 0.9 * near, 20 + k, hit - GIVES - 0.14); }
            }
        }
        if (hit >= GIVES && c.struck != null && c.target != null) back(s, c, mid, near, hit - GIVES);
    }

    /** El rebote: la equis sale hacia quien ha pegado y se le queda estampada en el pecho. */
    private static void back(Stage s, Cast c, double[] mid, double near, double ago) {
        double[] chest = c.chest(), way = norm(sub(chest, mid)), flat = norm(new double[] {way[0], 0, way[2]}), skin = add(chest, flat, -c.wide - 0.10);
        double go = span(ago, 0, FLIES), stays = ago - FLIES, left = 1 - smooth(span(stays, OPEN - 0.15, OPEN));
        if (left <= 0) return;
        double size = SIZE * (go < 1 ? near + (0.62 - near) * go : 0.50 + 0.28 * Math.exp(-stays * 18) * Math.cos(stays * 40) + 0.02 * Math.sin(stays * 9)) * left;
        double[] m = mul(facing(lerp(mid, skin, go), way, 0), scale(PX * size, PX * size, PX * size * 0.7));
        double lit = go < 1 ? 1 : Math.max(0.45 + 0.25 * Math.sin(stays * 9), Math.exp(-stays * 6));
        for (int k = 1; k <= 4; k++) for (String bone : new String[] {"arm_", "rim_"}) Gilt.bone(s, c, MODEL, bone + k, m, lit);
        if (stays < 0) return;
        flash(s, c, add(skin, flat, -0.1), 0.8, 0.3, 33, stays);
        Gilt.chips(s, c, skin, scaled(flat, -0.3), 8, 2.2, 0.8 * (c.mine ? 0.6 : 1), 44, stays);
        Gilt.chips(s, c, skin, new double[3], 6, 1.2, 0.6, 47, stays - OPEN + 0.1);
    }
}
