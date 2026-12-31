package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Copiar Objeto. Cargar: al lado, en grande y en el aire, una plantilla de luz; una raya sube por lo que lleva en la mano y, a la vez, lo va dibujando ahí punto a punto, desde el mango. Lanzar: se termina de golpe y
 * coge color. Golpear: se encoge dando una vuelta y se le encaja en la otra mano. Desaparecer: la plantilla se borra y la copia ya es suya.
 */
public final class TwinFx extends HatsuFx {

    static final String MODEL = "copy_object";
    static final double DONE = 0.12, INK = 0.28, FLY = 0.42, HELD = 0.66, GONE = 1.5, BIG = 2.3;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean busy(Cast c) { return c.t < HELD + 0.2; }
    @Override public double hands() { return HELD + 0.3; }
    @Override public boolean keeps() { return true; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - HELD; return u < 0 ? 0 : 0.35 * Math.max(0, 1 - u / 0.25); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.03, "block.enchantment_table.use", 0.7F, 1.4F), new Cue(When.CHARGE, 0.33, "block.amethyst_block.hit", 0.8F, 1.0F), new Cue(When.CHARGE, 0.66, "block.amethyst_block.hit", 0.8F, 1.3F), new Cue(When.CHARGE, 1, "block.amethyst_block.hit", 1.0F, 1.7F),
            new Cue(When.LOOSE, DONE, "block.amethyst_block.place", 1.2F, 1.4F), new Cue(When.LOOSE, INK, "item.armor.equip_iron", 1.2F, 1.4F), new Cue(When.LOOSE, FLY, "entity.player.attack.sweep", 0.8F, 1.5F), new Cue(When.LOOSE, HELD, "item.armor.equip_netherite", 1.2F, 1.4F), new Cue(When.LOOSE, HELD, "block.anvil.land", 0.4F, 1.9F));

    @Override public Look aura(Cast c) {
        if (c.since < 0 || c.t > HELD + 0.3) return new Look(c.feet, c.stance, 0);
        double k = c.t < 0 ? 0.14 + 0.14 * c.charge : c.t < HELD ? 0.24 : 0.32 * (1 - (c.t - HELD) / 0.3);
        return new Look(c.feet, c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, 0, c.focus(1, k), c.focus(-1, k));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > GONE) return;
        double yaw = Math.atan2(c.aim[0], c.aim[2]), grow = c.t < 0 ? c.charge * 0.94 : 0.94 * c.charge + (1 - 0.94 * c.charge) * span(c.t, 0, DONE), ink = smooth(span(c.t, DONE, INK)), fly = smooth(span(c.t, FLY, HELD)), born = snap(c.since / 0.2);
        double[] ahead = {Math.sin(yaw), 0, Math.cos(yaw)}, left = {ahead[2], 0, -ahead[0]}, hand = c.hand(s, -1), panel = c.mine ? add(add(add(s.eye(), s.right(), -1.15 * c.side), s.up(), 0.10), s.ahead(), 1.9) : add(add(c.feet, left, 1.55 * c.side), new double[] {0, 1.85, 0}, 1);
        double big = c.mine ? 0.95 : BIG, size = big + ((c.mine ? 0.55 : 0.95) - big) * fly;
        double[] face = c.mine ? scaled(s.ahead(), -1) : norm(new double[] {s.eye()[0] - panel[0], 0, s.eye()[2] - panel[2]}), tip = c.mine ? norm(add(s.up(), s.ahead(), 0.4)) : norm(add(ahead, new double[] {0, 1, 0}, 1.1));
        // La plantilla: un marco con su cuadrícula y las esquinas marcadas.
        double board = born * (1 - span(c.t, FLY, FLY + 0.22));
        double[] x = norm(cross(new double[] {0, 1, 0}, face)), up = c.mine ? s.up() : new double[] {0, 1, 0};
        if (board > 0) {
            double h = big / 2 * 1.08 * born;
            for (int k = 0; k <= 8; k++) { double p = -h + 2 * h * k / 8; double w = k % 4 == 0 ? 0.014 : 0.006, a = (k % 4 == 0 ? 0.8 : 0.45) * board; if (c.mine) w *= 0.45; thread(s, c, new double[][] {add(add(panel, x, p), up, -h), add(add(panel, x, p), up, h)}, w, a); thread(s, c, new double[][] {add(add(panel, x, -h), up, p), add(add(panel, x, h), up, p)}, w, a); }
            s.sheet(add(panel, face, -0.06), scaled(x, h), scaled(up, h), plain(AuraPainter.mix(c.vivid(), 0x02120A, 0.75F)), 0xFFFFFF, 0.42 * board);
            for (int k = 0; k < 4; k++) { double ex = k % 2 * 2 - 1, ey = k / 2 * 2 - 1, l = 0.16 * big / BIG * 1.6; double[] q = add(add(panel, x, ex * h * 1.06), up, ey * h * 1.06); thread(s, c, new double[][] {add(q, x, -ex * l), q, add(q, up, -ey * l)}, c.mine ? 0.012 : 0.03, board); }
        }
        // Los puntos, en orden desde el mango.
        int[] icon = s.icon();
        double[] still = mul(axes(x, up, face, panel), scale(big / 16)), held = wield(add(hand, tip, c.mine ? 0.20 : 0.42), tip, 0, 6.2832 * (1 - fly) * (fly > 0 ? 1 : 0), size);
        if (c.t < INK) for (int i = 0; i < 256; i++) {
            if (icon[i] >>> 24 < 128) continue;
            double px = i % 16 - 7.5, py = 7.5 - i / 16, order = (px + py + 15) / 30;
            if (order > grow) continue;
            double fresh = Math.exp(-Math.max(0, grow - order) * 14);
            s.bone(MODEL, "voxel", mul(still, mul(move(px, py, 0), scale(0.47))), AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.35 + 0.65 * fresh)), c.pale(), 1);
        }
        if (c.t >= INK) { // ya es el objeto: se queda un instante en la plantilla y vuela
            double[] m = held;
            if (fly < 1) {
                double[] p0 = {panel[0], panel[1], panel[2]}, p1 = {held[3], held[7], held[11]}, d = scaled(sub(p0, p1), 1 - fly), turned = wield(p1, fly <= 0 ? norm(add(x, up, 1)) : norm(add(scaled(norm(add(x, up, 1)), 1 - fly), tip, fly)), 0, 6.2832 * fly, size);
                m = new double[] {turned[0], turned[1], turned[2], p1[0] + d[0], turned[4], turned[5], turned[6], p1[1] + d[1], turned[8], turned[9], turned[10], p1[2] + d[2]};
            }
            if (c.t < HELD + 0.55 || c.mine) s.item(m, AuraPainter.mix(0xFFFFFF, c.vivid(), (float) (0.55 * Math.exp(-(c.t - INK) * 6))));
        }
        // La raya que lee el uno y escribe el otro.
        double[] right = c.hand(s, 1);
        if (c.t < DONE && grow > 0) {
            double h = big / 2, q = (grow * 2 - 1) * h; // va en diagonal, como el objeto
            double[] at = add(add(panel, x, q), up, q), along = add(scaled(x, 1), up, -1);
            thread(s, c, new double[][] {add(at, along, -h * 0.42), add(at, along, h * 0.42)}, c.mine ? 0.010 : 0.024, 1);
            double[] same = add(right, tip, (c.mine ? 0.6 : 0.95) * grow);
            if (!c.mine) { hoop(s, c, same, 0.20, 0.02, 1); thread(s, c, rope(same, at, 0.10, 0.05, c.since, 10), 0.010, 0.7); }
        }
        flash(s, c, panel, big * 0.75, 0.3, 1, c.t - INK);
        if (c.t > FLY && c.t < HELD + 0.08) trail(s, c, lerp(panel, hand, Math.max(0, fly - 0.45)), lerp(panel, hand, fly), 0.5 * size, 1);
        double set = c.t - HELD;
        if (set < 0) return;
        for (int e = -1; e <= 1; e += 2) { double[] at = add(c.hand(s, e), tip, c.mine ? 0.25 : 0.45); flash(s, c, at, c.mine ? 0.26 : 1.0, 0.2, 4 + e, set); if (set < 0.3 && !c.mine) for (int k = 0; k < 6; k++) { double a = k * 1.047 + 0.3, r = 0.35 + 2.6 * set; double[] d = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a)); streak(s, add(at, d, r), add(at, d, r + 0.32), 0.04, k % 2 == 0 ? 0xFFFFFF : c.pale(), 1 - set / 0.3); } }
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
        wave(s, c, foot, 2.8, set);
        ring(s, foot, 9, 0.4, 1.6, 0.26, 0xA8977F, 3, set / 0.5);
    }
}
