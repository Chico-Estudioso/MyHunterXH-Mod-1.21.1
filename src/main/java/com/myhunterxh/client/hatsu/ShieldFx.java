package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Escudo de Nen. Lanzar: de la palma sale un botón de luz y ocho pétalos se abren uno detrás de otro, como un abanico. Dura: una flor curva por delante del brazo, del tamaño justo de lo que tapa,
 * que respira; cada vez que empuja, los pétalos se cierran un poco y sale una onda hacia fuera. Desaparecer: se pliega sobre la mano.
 */
public final class ShieldFx extends HatsuFx {

    static final String MODEL = "nen_shield";
    static final int PETALS = 8;
    /** Lo que tarda en abrirse y en cerrarse, a qué distancia va y cuánto tapa. */
    static final double OPEN = 0.30, FADE = 0.30, FAR = 1.6, WIDE = 1.1;

    @Override public boolean busy(Cast c) { return c.t <= c.lasts; }
    @Override public double hands() { return 0.6; }
    @Override public boolean bites() { return true; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "item.armor.equip_netherite", 1.0F, 1.2F), new Cue(When.LOOSE, OPEN * 0.8, "block.amethyst_block.chime", 1.0F, 1.0F), new Cue(When.AGAIN, 0, "block.amethyst_block.resonate", 0.7F, 0.7F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > c.lasts ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.30)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] aim = norm(c.aim), hand = c.hand(s, 1), x = norm(cross(aim, new double[] {0, 1, 0})), y = cross(x, aim);
        double shut = smooth(span(c.t, c.lasts, ends(c))), hit = c.again < 0 || c.t > c.lasts ? 0 : Math.exp(-c.again * 7) * Math.min(1, c.again / 0.03), breathe = Math.sin(c.t * 3.1);
        // Por tus ojos se abre como un iris: el centro queda libre para ver.
        double hollow = c.mine ? 0.78 : 0.16;
        double[] eye = c.mine ? s.eye() : new double[] {c.feet[0], c.feet[1] + 1.62, c.feet[2]}, mid = add(add(eye, aim, FAR + (c.mine ? 0.25 : 0)), y, c.mine ? 0 : -0.22);
        mid = lerp(mid, hand, Math.max(shut, 1 - snap(span(c.t, 0, 0.14))));
        int tint = AuraPainter.mix(0xDCE8DE, c.rgb, 0.40F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.40F);
        double spin = 0.25 * c.t + 2.2 * Math.exp(-c.t * 7), k = WIDE / (17.6 + 1.0) * (1 - 0.75 * shut);
        for (int i = 0; i < PETALS; i++) {
            double open = snap(span(c.t, 0.05 + 0.018 * i, 0.16 + 0.018 * i)) * (1 - shut), a = spin + i * 6.2832 / PETALS * Math.min(1, 0.15 + 0.85 * open);
            if (open <= 0.02) continue;
            double[] out = add(scaled(x, Math.sin(a)), y, Math.cos(a)), side = cross(out, aim);
            // El pétalo crece hacia fuera y se dobla hacia quien lo lleva. Los pares van un poco por delante: así se montan.
            double[] at = add(add(mid, out, hollow * open * (c.mine ? 1.05 : 1)), aim, i % 2 * 0.07 - 0.05 * hit);
            double[] m = mul(axes(side, out, aim, at), turn(0.10 + 0.05 * breathe + 0.30 * hit + 1.0 * (1 - open), 0, 0));
            double fit = c.mine ? 0.62 : 0.86;
            s.bone(MODEL, "petal", mul(m, scale(k * open * fit * (c.mine ? 1 : 1.0), k * open * fit, k * fit)), tint, shine, 0.40 + 0.25 * breathe + 0.6 * hit);
            double[] tip = at(m, new double[] {0, 17 * k * fit * open, 4 * k});
            if (c.t < 0.5) streak(s, tip, add(tip, side, -0.45 * (1 - c.t / 0.5)), 0.05, c.pale(), 1 - c.t / 0.5);
        }
        if (!c.mine) s.bone(MODEL, "boss", mul(axes(x, y, aim, add(mid, aim, 0.10)), mul(turn(0, 0, -c.t * 1.4), scale(k * (1 + 0.35 * hit)))), tint, shine, 0.8 + 0.2 * hit);
        // El borde de lo que tapa, y la onda de cada empujón.
        double lit = (1 - shut) * span(c.t, 0.12, OPEN);
        double[][] rim = new double[25][];
        for (int i = 0; i <= 24; i++) { double a = i * 6.2832 / 24; rim[i] = add(add(add(mid, x, Math.sin(a) * WIDE), y, Math.cos(a) * WIDE), aim, -0.24); }
        thread(s, c, rim, 0.014 + 0.016 * hit, (c.mine ? 0.45 : 0.8) * lit);
        if (c.again >= 0 && c.again < 0.4 && c.t < c.lasts) for (int n = 0; n < 2; n++) {
            double u = span(c.again, 0.05 * n, 0.36), r = WIDE * (0.5 + 1.0 * u);
            wave(s, c, add(mid, aim, 0.35 + 1.9 * u), scaled(x, r), scaled(y, r), c.again, 0.55 * (1 - u) * (c.mine ? 0.6 : 1));
        }
        flash(s, c, add(mid, aim, 0.2), c.mine ? 0.6 : 1.0, 0.1, 1, c.t - 0.12);
        if (!c.mine && lit > 0) thread(s, c, rope(hand, add(mid, aim, -0.05), 0.02, 0.03, c.t, 6), 0.02, lit); // lo que lo une al brazo
        if (shut > 0) flecks(s, c, mid, 9, 3, (float) (1 - shut), 0.8F);
    }
}
