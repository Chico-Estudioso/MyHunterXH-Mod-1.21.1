package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Cinco corazones: detrás de la espalda, en abanico, cada uno con su máscara y su latido. El brazo se mete en un agujero de aire y sale delante del pecho del otro, que se abre como el agua; si cae,
 * el corazón se le va con las raíces, llega a la mano y se le cierra la máscara encima. Al gastarlo crece a la espalda, se abre y grita. Y cuando te mueres, la raya se queda plana, uno se te
 * mete en el pecho y te crece un árbol de venas.
 */
public final class FiveHeartsFx extends HatsuFx {

    private static final String MODEL = "five_hearts";
    private static final int GRAB = 0, KEEP = 1, SPEND = 2, SAVE = 3;
    /** Coger: cuándo llega la mano, los dos apretones y cuándo se va. */
    private static final double IN = 0.10, FIRST = 0.28, SECOND = 0.50, OUT = 0.66;
    /** Quedárselo: cuándo sale, cuándo late fuera, cuándo llega a la mano, cuándo se cierra la máscara y cuándo está en su sitio. */
    private static final double LEAVES = 0.25, BARE = 0.62, CAUGHT = 1.05, SHUT = 1.36, SEATED = 1.82;
    /** Gastarlo: cuándo está arriba, cuándo se abre, cuándo empieza a deshacerse. Y desde qué carga se va a la mano. */
    private static final double UP = 0.22, OPEN = 0.26, CRUMBLES = 0.95, HELD = 0.35;
    /** Salvarse: cuándo echa a andar el corazón, cuándo entra, y los tres latidos con los que crece el árbol. */
    private static final double COMES = 0.35, ENTERS = 0.78, FALLS = 2.55;
    private static final double[] GROWS = {0.84, 1.34, 1.84}, FAN = {0, 48, -48, 96, -96};
    private static final int FLESH = 0x4A1626, MASK = 0xFFF7EA;

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.02, "entity.player.splash", 0.5F, 1.6F), new Cue(When.LOOSE, FIRST, "entity.warden.heartbeat", 2.0F, 0.7F), new Cue(When.LOOSE, SECOND, "entity.warden.heartbeat", 1.6F, 0.9F),
            new Cue(When.LOOSE, LEAVES + 0.01, "block.sculk_vein.break", 1.2F, 0.6F), new Cue(When.LOOSE, BARE, "entity.warden.heartbeat", 2.0F, 0.6F), new Cue(When.LOOSE, SHUT, "block.bone_block.place", 1.4F, 0.8F), new Cue(When.LOOSE, SEATED, "block.respawn_anchor.charge", 1.0F, 0.7F),
            new Cue(When.LOOSE, OPEN + 0.001, "block.wooden_door.open", 1.2F, 0.5F), new Cue(When.LOOSE, OPEN + 0.02, "entity.ravager.roar", 0.9F, 1.3F),
            new Cue(When.LOOSE, ENTERS, "entity.player.splash", 0.8F, 0.6F), new Cue(When.LOOSE, GROWS[0], "entity.warden.heartbeat", 2.0F, 0.5F), new Cue(When.LOOSE, GROWS[1], "entity.warden.heartbeat", 2.0F, 0.6F), new Cue(When.LOOSE, GROWS[2], "entity.warden.heartbeat", 2.0F, 0.8F));

    @Override public double ends(Cast c) { return c.mode == KEEP ? 3.3 : c.mode == SPEND ? 1.9 : c.mode == SAVE ? 3.7 : c.lasts > 0 ? c.lasts + 0.7 : 1.1; }
    @Override public boolean busy(Cast c) { return c.t <= (c.mode == KEEP ? SEATED : c.mode == SPEND ? 0.5 : c.mode == SAVE ? FALLS : 0.8); }
    @Override public boolean turns() { return true; }
    /** Quedárselo y salvarse pasan solos: no son del que se esté cargando. Gastarlo sí. */
    @Override public boolean springs(int mode) { return mode == KEEP || mode == SAVE; }
    @Override public String gesture(int mode) { return mode == KEEP ? "catch" : mode == SAVE ? "revive" : null; }
    @Override public List<Cue> cues() { return CUES; }

    @Override public boolean sounds(Cue cue, int mode) {
        double a = cue.at();
        return switch (mode) {
            case KEEP -> a == LEAVES + 0.01 || a == BARE || a == SHUT || a == SEATED;
            case SPEND -> a == OPEN + 0.001 || a == OPEN + 0.02;
            case SAVE -> a == ENTERS || a == GROWS[0] || a == GROWS[1] || a == GROWS[2];
            default -> a == 0.02 || a == FIRST || a == SECOND;
        };
    }

    @Override public double shock(Cast c) {
        double[] when = c.mode == KEEP ? new double[] {BARE, SHUT} : c.mode == SPEND ? new double[] {OPEN} : c.mode == SAVE ? GROWS : new double[] {FIRST, SECOND};
        double most = 0;
        for (double w : when) if (c.t >= w) most = Math.max(most, (c.mode == SAVE ? 0.8 : 0.45) * (1 - span(c.t, w, w + 0.35)));
        return most;
    }

    @Override public Look aura(Cast c) {
        if (c.mode == SAVE && c.t >= 0 && c.t < GROWS[0]) return new Look(c.feet, AuraPainter.Shape.NONE, 0);
        return super.aura(c);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        if (c.t < 0) { calls(s, c); return; }
        switch (c.mode) {
            case KEEP -> keeps(s, c);
            case SPEND -> spends(s, c);
            case SAVE -> saves(s, c);
            default -> grabs(s, c);
        }
    }

    // ── Los que lleva ────────────────────────────────────────────────────────

    /** Detrás de quien lo lleva: el centro del abanico, hacia dónde mira, su derecha y lo de arriba. Va con el cuerpo, pero siempre de pie. */
    private static double[][] back(Cast c) {
        double[] f = way(c.body[1], new double[] {0, 0, -1}), o = at(c.body[1], new double[] {0, 5, 0});
        f = norm(new double[] {f[0], 0, f[2]});
        return new double[][] {add(add(o, f, -0.58), new double[] {c.run[0], 0, c.run[2]}, -0.025), f, {f[2], 0, -f[0]}, {0, 1, 0}};
    }

    /** El sitio de uno: el de delante, arriba; los demás, a un lado y a otro. */
    private static double[] slot(Cast c, double[][] b, int k) {
        int place = k == c.front ? 0 : k < c.front ? k + 1 : k;
        double a = Math.toRadians(FAN[Math.min(4, place)]) * c.spread, r = 0.86 * c.spread;
        return add(add(add(b[0], b[2], Math.sin(a) * r), b[3], Math.cos(a) * r + 0.10 + 0.035 * Math.sin(c.clock * 1.6 + k * 1.3)), b[1], -0.03 * Math.abs(FAN[Math.min(4, place)]) / 48);
    }

    /** Dos golpes seguidos y una espera. {@code u}: por dónde va, en latidos. */
    private static double beat(double u) {
        u -= Math.floor(u);
        return Math.max(1 - span(u, 0, 0.20), 0.65 * (u > 0.22 ? 1 - span(u, 0.22, 0.48) : 0));
    }

    private static int colour(Cast c, int k) { return k >= 0 && k < c.kept.length ? c.kept[k] : c.rgb; }

    @Override public void carries(Stage s, Cast c) {
        if (c.mine || c.kept.length == 0 || c.spread < 0.05) return; // van a la espalda: no los ve quien los lleva
        boolean now = c.since >= 0 && c.t <= ends(c);
        int away = !now ? -1 : c.t < 0 ? c.charge > HELD - 0.1 ? c.front : -1 : c.mode == KEEP && c.t < SEATED ? c.kept.length - 1 : c.mode == SPEND || c.mode == SAVE ? c.front : -1;
        double[][] b = back(c);
        double[] spine = at(c.body[1], new double[] {0, 5, 2.4});
        double stopped = now && c.mode == SAVE && c.t >= 0 && c.t < GROWS[0] ? 1 : 0, all = !now || c.t < 0 ? 0 : c.mode == KEEP ? c.t < SEATED ? 0 : 1 - span(c.t, SEATED, SEATED + 1.2) : c.mode == SPEND ? c.t < OPEN ? 0 : 1 - span(c.t, OPEN, OPEN + 0.6) : 0;
        if (now && c.mode == SAVE) for (double w : GROWS) if (c.t >= w) all = Math.max(all, 1 - span(c.t, w, w + 0.4));
        for (int k = 0; k < c.kept.length; k++) {
            if (k == away) continue;
            double beat = Math.max(all, beat(c.clock * 0.85 + k * 0.29)) * (1 - stopped);
            double[] p = slot(c, b, k);
            cord(s, spine, p, c.kept[k], beat, c.clock * 0.85 + k * 0.29, stopped);
            heart(s, c, set(p, b, 0.10 * Math.sin(c.clock * 1.1 + k * 2), (k == c.front ? 1.10 : 0.90) * (0.4 + 0.6 * c.spread) * (1 + 0.08 * beat)), k, c.kept[k], beat * (1 - stopped), 0, true, stopped);
        }
    }

    /** El cordón que lo une a la espalda, con su gota de luz. */
    private static void cord(Stage s, double[] spine, double[] to, int rgb, double beat, double u, double stopped) {
        double[] low = add(to, new double[] {0, -1, 0}, 0.30);
        double[][] line = rope(spine, low, 0.16, 0.03, u, 7);
        line(s, line, 0.034, AuraPainter.mix(FLESH, 0x000000, 0.4F), 1);
        if (stopped < 1) { line(s, line, 0.012, AuraPainter.tone(rgb, true), 0.35 + 0.65 * beat); bulb(s, spot(line, u - Math.floor(u)), 0.035, AuraPainter.tone(rgb, true), 0.9); }
    }

    /** Un corazón puesto en un sitio, mirando hacia donde mira el cuerpo. */
    private static double[] set(double[] at, double[][] b, double roll, double size) { return mul(facing(at, b[1], roll), scale(PX * size)); }

    /** El corazón, su cara y su máscara. {@code open}: lo abierta que está, de 0 a 1; {@code dead}: lo apagado. */
    private static void heart(Stage s, Cast c, double[] m, int which, int rgb, double beat, double open, boolean masked, double dead) {
        int vivid = AuraPainter.tone(rgb, true), mask = Math.floorMod(which, 5), flesh = AuraPainter.mix(AuraPainter.mix(FLESH, rgb, 0.28F), 0x1C161A, (float) dead);
        double swell = 1 + 0.10 * beat;
        s.bone(MODEL, "corazon", mul(m, scale(swell, 1 + 0.05 * beat, swell)), flesh, vivid, (0.40 + 0.60 * beat) * (1 - dead));
        if (!masked || open > 0.02) s.bone(MODEL, "cara", mul(m, move(0, 0, -2.9)), flesh, AuraPainter.mix(vivid, 0xFFFFFF, 0.45F), 1 - dead);
        if (masked) for (int e = -1; e <= 1; e += 2) s.bone(MODEL, "hoja_" + mask + (e < 0 ? "_a" : "_b"), mul(m, mul(move(e * 4, 0.6, -3.9), turn(0, -e * 2.2 * open, 0))), AuraPainter.mix(AuraPainter.mix(MASK, rgb, 0.10F), 0x6A6470, (float) (0.6 * dead)), vivid, (0.45 + 0.55 * beat) * (1 - dead));
    }

    // ── Las venas ────────────────────────────────────────────────────────────

    /** Una vena que se ramifica, en el plano de {@code r} y {@code u}. {@code a}: hacia dónde, desde {@code u}; {@code level}: cuántas veces se abre; {@code grow}: lo que lleva, de 0 a 1. */
    private static void vein(Stage s, double[] from, double[] r, double[] u, double a, double length, double wide, int level, double grow, int rgb, double alpha, int key) {
        if (grow <= 0 || alpha <= 0.02) return;
        double[][] path = new double[6][];
        double[] p = from;
        path[0] = p;
        for (int i = 1; i < 6; i++) {
            a += 0.55 * (AuraPainter.rnd(key + i, 3) - 0.5);
            p = add(add(p, r, Math.sin(a) * length / 5), u, Math.cos(a) * length / 5);
            path[i] = p;
        }
        double own = level == 0 ? grow : clamp(grow * 1.8);
        double[][] so = upto(path, own);
        line(s, so, wide, rgb, 0.85 * alpha);
        line(s, so, wide * 0.38, 0xFFFFFF, alpha);
        if (level > 0) for (int k = 0; k < 3; k++) {
            int at = 2 + k + (k == 2 ? 1 : 0);
            vein(s, path[at], r, u, a + (k % 2 == 0 ? 1 : -1) * (0.45 + 0.35 * AuraPainter.rnd(key + k, 5)), length * 0.62, wide * 0.62, level - 1, span(grow, 0.18 * at, 1), rgb, alpha, key * 7 + k + 11);
        }
    }

    /** Las del que lo recibe: cinco, desde el pecho, hacia quien mira. */
    private static void inside(Stage s, double[] chest, double wide, double tall, double grow, int rgb, double alpha) {
        double[] near = sub(s.eye(), chest);
        near = norm(new double[] {near[0], 0, near[2]});
        double[] r = {near[2], 0, -near[0]}, from = add(chest, near, wide + 0.08);
        double[] angles = {0.1, 1.45, -1.45, 2.80, -2.80}, far = {0.55, 0.40 + 0.5 * wide, 0.40 + 0.5 * wide, 0.72, 0.72};
        for (int k = 0; k < 5; k++) vein(s, from, r, new double[] {0, 1, 0}, angles[k], far[k] * tall, 0.030, 2, grow, rgb, alpha, 31 * k + 5);
    }

    /** Aire que se abre como el agua: tres aros que salen del centro, y el fondo oscuro. */
    private static void ripple(Stage s, double[] mid, double[] dir, double radius, double clock, int rgb, double alpha) {
        if (alpha <= 0.02) return;
        double[][] side = sides(dir);
        for (int k = 0; k < 3; k++) {
            double u = (k + clock * 1.6 - Math.floor(clock * 1.6)) / 3, r = radius * (0.25 + 0.75 * u);
            line(s, arc(mid, side[0], side[1], r, 0, 1, 20), 0.030 * (1.2 - u), k == 0 ? 0xFFFFFF : rgb, alpha * (1 - 0.8 * u));
        }
    }

    // ── Cogerlo ──────────────────────────────────────────────────────────────

    private static void grabs(Stage s, Cast c) {
        if (c.target == null) return;
        int rgb = c.vivid();
        double[] chest = c.chest(), to = sub(c.feet, c.target), w = norm(new double[] {to[0], 0.10 * length(to), to[2]}), skin = add(chest, w, c.wide + 0.04), gate = add(skin, w, 0.62);
        boolean won = c.lasts > 0;
        double go = smooth(span(c.t, 0.02, IN)), gone = smooth(span(c.t, OUT, OUT + 0.14)), in = go * (1 - gone), here = span(c.t, 0, 0.05) * (1 - span(c.t, OUT + 0.10, OUT + 0.30));
        // El agujero de aire, delante de su mano y delante del pecho del otro.
        double[] hand = add(c.hand(s, 1), c.aim, c.mine ? 0.5 : 0.22);
        ripple(s, hand, c.aim, (c.mine ? 0.30 : 0.42) * here, c.t, rgb, here);
        ripple(s, gate, w, 0.46 * here, c.t, rgb, here);
        if (in > 0.02) { // y por ahí sale su brazo, de verdad
            double[] y = scaled(w, -1), z = {0, 1, 0}, x = norm(cross(y, z));
            z = cross(x, y);
            double long_ = in * 0.90, twist = c.t > FIRST && c.t < FIRST + 0.1 || c.t > SECOND && c.t < SECOND + 0.1 ? 0.25 : 0;
            double[] m = {x[0], y[0], z[0], gate[0], x[1], y[1], z[1], gate[1], x[2], y[2], z[2], gate[2]};
            s.limb(2, mul(m, mul(turn(0, twist, 0), mul(scale(PX, long_ / 12, PX), move(1, 2, 0)))), 0xFFFFFF);
        }
        if (c.t > IN - 0.02 && c.t < OUT + 0.3) ripple(s, skin, w, 0.34 + 0.25 * c.wide + 0.22 * smooth(span(c.t, IN, 0.3)), 0.6 * c.t, rgb, 1 - span(c.t, OUT, OUT + 0.3));
        if (c.t > IN) flash(s, c, skin, 0.35, 0.3, 5, c.t - IN);
        // Los dos apretones: se le ve por dentro.
        double one = c.t < FIRST ? 0 : 1 - span(c.t, FIRST, FIRST + 0.20), two = c.t < SECOND ? 0 : 1 - span(c.t, SECOND, SECOND + 0.35), lit = Math.max(one, two);
        int tree = won || c.t < OUT ? rgb : AuraPainter.mix(rgb, 0x5A5560, (float) span(c.t, OUT, OUT + 0.15));
        if (c.t > FIRST && (!won || c.t < OUT + 0.4)) inside(s, chest, c.wide, c.tall, snap(span(c.t, FIRST, FIRST + 0.14)), tree, Math.max(0.55, lit) * (1 - span(c.t, OUT, OUT + 0.38)));
        for (double when : new double[] {FIRST, SECOND}) if (c.t > when && c.t < when + 0.6) { wave(s, c, new double[] {c.target[0], s.floor(c.target[0], c.target[2]) + 0.03, c.target[2]}, 2.4, c.t - when); hoop(s, c, new double[] {c.target[0], chest[1], c.target[2]}, c.wide + 0.3 + 1.6 * smooth((c.t - when) / 0.6), 0.07, 1 - (c.t - when) / 0.6); }
        if (won && c.t > FIRST) hold(s, c, chest, w, skin, rgb);
        else if (!won && c.t > OUT) for (int k = 0; k < 8; k++) { // no había nada que llevarse: se le caen de los dedos
            double own = c.t - OUT - 0.02 * k, x = (AuraPainter.rnd(k, 1) - 0.5) * 0.5;
            if (own > 0 && own < 0.42) fleck(s, c.dyed(0x8A8490), new double[] {skin[0] + w[2] * x, skin[1] - 9 * own * own, skin[2] - w[0] * x}, 0.14, (float) (1 - own / 0.42));
        }
    }

    /** Mientras lo tiene cogido: se le ve el corazón a través del pecho, con cinco dedos marcados que se van apagando, y un hilo por el que te llega cada latido. */
    private static void hold(Stage s, Cast c, double[] chest, double[] w, double[] skin, int rgb) {
        double out = c.t - c.lasts, left = 1 - span(out, 0, 0.35), run = Math.min(c.t, c.lasts) / c.lasts;
        double count = -c.lasts / 0.6 * Math.log(1 - 0.6 * run / 1.1), u = count - Math.floor(count), beat = out > 0 ? 0 : beat(count); // cada vez más deprisa
        double[] near = sub(s.eye(), chest);
        near = norm(new double[] {near[0], 0, near[2]});
        double[] r = {near[2], 0, -near[0]}, at = add(chest, near, c.wide + 0.14);
        double born = snap(span(c.t, FIRST, FIRST + 0.2));
        if (left > 0) {
            s.bone(MODEL, "corazon", mul(axes(r, new double[] {0, 1, 0}, scaled(near, -1), at), scale(PX * 0.50 * born * left * (1 + 0.22 * beat))), AuraPainter.mix(rgb, 0xFFFFFF, (float) (0.35 * beat)), 0xFFFFFF, 1);
            if (c.t > OUT + 0.3) inside(s, chest, c.wide, c.tall, 1, rgb, 0.55 * beat * left);
        }
        for (int k = 0; k < 5; k++) { // los dedos: uno menos cada quinta parte
            double off = c.lasts * (k + 1) / 5, mine = (1 - span(c.t, off - 0.15, off)) * span(c.t, OUT, OUT + 0.1), a = Math.toRadians(-70 + 35 * k);
            double[] way = add(scaled(r, Math.sin(a)), new double[] {0, 1, 0}, Math.cos(a)), from = add(add(at, way, 0.26 + 0.25 * c.wide), near, 0.03);
            if (mine > 0) line(s, new double[][] {from, add(from, way, 0.17 + 0.03 * beat)}, 0.042, beat > 0.5 ? 0xFFFFFF : rgb, mine);
            double late = c.t - off;
            if (late > 0 && late < 0.35) fleck(s, c, add(from, new double[] {0, 1, 0}, 0.5 * late), 0.18, (float) (1 - late / 0.35));
        }
        // El hilo.
        double go = smooth(span(c.t, OUT, OUT + 0.25)), fade = 1 - span(out, 0.15, 0.6);
        if (go <= 0 || fade <= 0) return;
        double[] home = c.mine ? add(add(add(s.eye(), s.right(), 0.55), s.up(), -0.62), s.ahead(), 0.8) : at(c.body[1], new double[] {0, 5, -2.2});
        double[][] line = rope(skin, home, 0.10 + 0.05 * length(sub(skin, home)) + 1.2 * span(out, 0, 0.5), out > 0 ? 0 : 0.05 * beat, c.clock, 16);
        line = upto(line, go);
        line(s, line, 0.030 * (0.6 + 0.4 * beat), rgb, fade);
        line(s, line, 0.011, 0xFFFFFF, 0.9 * fade);
        if (out < 0 && u < 0.6) bulb(s, spot(line, u / 0.6), 0.08, rgb, 1);
    }

    // ── Quedárselo ───────────────────────────────────────────────────────────

    /** Por dónde va el que se arranca. */
    private static double[] flies(Stage s, Cast c, double[] chest, double[] hand, double[][] b, double t) {
        double[] top = add(chest, new double[] {0, 1, 0}, 1.35);
        if (t < LEAVES) return chest;
        if (t < BARE + 0.12) return lerp(chest, top, smooth(span(t, LEAVES, BARE)));
        if (t < CAUGHT) { double u = span(t, BARE + 0.12, CAUGHT); return bend(top, add(top, new double[] {0, 1, 0}, 0.9), add(hand, new double[] {0, 1, 0}, 1.2), hand, u * u * (1.6 - 0.6 * u)); }
        if (t < SHUT + 0.06) return hand;
        double u = smooth(span(t, SHUT + 0.06, SEATED));
        if (c.mine) return add(add(hand, s.right(), 1.5 * u), s.ahead(), -1.4 * u);
        double[] seat = slot(c, b, c.kept.length - 1), over = add(add(c.feet, new double[] {0, 1, 0}, 2.3), b[2], dot(sub(hand, c.feet), b[2]) * 1.6);
        return bend(hand, over, add(seat, new double[] {0, 1, 0}, 0.4), seat, u);
    }

    private static void keeps(Stage s, Cast c) {
        double[] from = c.target != null ? c.target : c.struck;
        if (from == null) return;
        int which = Math.max(0, c.kept.length - 1), own = colour(c, which), rgb = AuraPainter.tone(own, true);
        Cast tinted = c.dyed(own);
        double[][] b = back(c);
        double[] chest = {from[0], from[1] + c.tall, from[2]}, hand = c.mine ? c.hand(s, 1) : add(c.hand(s, 1), new double[] {0, 1, 0}, 0.26), p = flies(s, c, chest, hand, b, c.t);
        double bare = c.t < BARE ? 0 : 1 - span(c.t, BARE, BARE + 0.35), shut = c.t < SHUT ? 0 : 1 - span(c.t, SHUT, SHUT + 0.3), beat = Math.max(Math.max(bare, shut), c.t < SEATED ? 0.5 * beat(c.t * 1.8) : 0);
        // Las venas se le apagan al caer: se las lleva el corazón.
        if (c.t < BARE) { inside(s, chest, c.wide, c.tall, 1 - 0.999 * smooth(span(c.t, LEAVES, BARE)), rgb, span(c.t, 0, 0.08)); bulb(s, add(chest, norm(sub(s.eye(), chest)), c.wide + 0.1), 0.30 * (1 - span(c.t, LEAVES, LEAVES + 0.2)), rgb, 1); }
        if (c.t > LEAVES && c.t < SEATED) {
            double size = (c.mine ? c.t < CAUGHT ? 0.85 - 0.50 * smooth(span(c.t, BARE + 0.12, CAUGHT)) : 0.35 * (1 - span(c.t, SHUT + 0.1, SEATED)) : 0.85) * (0.5 + 0.5 * snap(span(c.t, LEAVES, LEAVES + 0.25))) * (1 + 0.15 * beat);
            double[] m = mul(facing(p, c.mine ? scaled(s.ahead(), -1) : c.t < CAUGHT ? norm(sub(s.eye(), p)) : b[1], 0.15 * Math.sin(c.t * 9)), scale(PX * size));
            // Las raíces: le cuelgan al salir, le van detrás al volar y se le recogen en la mano.
            double long_ = 1.15 * smooth(span(c.t, LEAVES, BARE)) * (1 - smooth(span(c.t, CAUGHT - 0.05, SHUT - 0.05)));
            double[] before = flies(s, c, chest, hand, b, c.t - 0.05), back = sub(before, p), tail = length(back) < 0.02 ? new double[] {0, -1, 0} : norm(add(norm(back), new double[] {0, -1, 0}, c.t < BARE + 0.12 ? 1 : 0.15));
            double[][] side = sides(tail);
            if (long_ > 0.05) for (int k = 0; k < 7; k++) {
                double a = k * 0.8976, open = 0.28 + 0.12 * AuraPainter.rnd(k, 2);
                double[][] path = new double[7][];
                for (int i = 0; i < 7; i++) { double v = i / 6.0, sway = 0.10 * v * Math.sin(c.t * 13 + k * 2 - i * 0.9); path[i] = add(add(add(p, tail, 0.12 + v * long_ * (0.7 + 0.5 * AuraPainter.rnd(k, 4))), side[0], Math.cos(a) * open * v + sway), side[1], Math.sin(a) * open * v + sway); }
                grown(s, MODEL, "raiz", 8, path, v -> (c.mine ? 0.35 : 0.55) * (1 - 0.8 * v), 0, AuraPainter.mix(FLESH, own, 0.3F), rgb, 0.6 + 0.4 * beat);
            }
            heart(s, c, m, which, own, beat, 0, c.t >= SHUT, 0);
            if (c.t > CAUGHT && c.t < SHUT) { // la máscara: viene en dos mitades
                double u = span(c.t, CAUGHT, SHUT), far = 15 * (1 - u * u * u);
                for (int e = -1; e <= 1; e += 2) s.bone(MODEL, "hoja_" + Math.floorMod(which, 5) + (e < 0 ? "_a" : "_b"), mul(m, mul(move(e * (4 + far), 0.6 + 0.3 * far * e, -3.9), turn(6 * (1 - u), e * 9 * (1 - u), 0))), AuraPainter.mix(MASK, own, 0.10F), rgb, 1);
            }
            if (c.t > BARE + 0.1 && c.t < CAUGHT + 0.1) for (int k = 1; k < 7; k++) { double[] q = flies(s, c, chest, hand, b, c.t - 0.03 * k); if (c.t - 0.03 * k > BARE) fleck(s, tinted, add(q, side[k % 2], 0.12 * Math.sin(k * 5)), 0.22, (float) (0.9 - 0.13 * k)); }
        }
        if (c.t > BARE && c.t < BARE + 0.7) { // el latido fuera del cuerpo: se oye, y se ve
            double[] top = add(chest, new double[] {0, 1, 0}, 1.35), n = norm(sub(s.eye(), top));
            double[][] side = sides(n);
            wave(s, tinted, top, side[0], side[1], c.t - BARE, 1);
            for (int k = 0; k < 2; k++) { double u = span(c.t, BARE + 0.1 * k, BARE + 0.5 + 0.1 * k); if (u > 0 && u < 1) line(s, arc(top, side[0], side[1], 0.4 + 2.4 * smooth(u), 0, 1, 28), 0.05 * (1 - u), k == 0 ? 0xFFFFFF : rgb, 1 - u); }
            flash(s, tinted, top, 1.1, 0.3, 3, c.t - BARE);
        }
        if (c.t > CAUGHT && c.t < CAUGHT + 0.4) flash(s, tinted, hand, c.mine ? 0.3 : 0.6, 0.2, 9, c.t - CAUGHT);
        if (c.t > SHUT && c.t < SHUT + 0.4) { double u = (c.t - SHUT) / 0.4; double[][] side = sides(norm(sub(s.eye(), p))); line(s, arc(p, side[0], side[1], (c.mine ? 0.14 : 0.4) + (c.mine ? 0.18 : 0.5) * smooth(u), 0, 1, 20), (c.mine ? 0.015 : 0.05) * (1 - u), 0xFFFFFF, 1 - u); if (!c.mine) for (int k = 0; k < 8; k++) { double a = k * 0.7854 + 0.4; double[] way = add(scaled(side[0], Math.cos(a)), side[1], Math.sin(a)); streak(s, add(p, way, 0.35 + 0.5 * u), add(p, way, 0.6 + 0.9 * u), 0.05 * (1 - u), rgb, 1 - u); } }
        // Y ya en su sitio, los cinco a la vez: de cada uno sale una hoja de luz, como una cola abierta.
        double since = c.t - SEATED;
        if (since < 0) return;
        if (since < 0.6) wave(s, tinted, new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]) + 0.03, c.feet[2]}, 3.2, since);
        if (c.mine) return;
        for (int k = 0; k < c.kept.length; k++) {
            int next = Math.floorMod(which - k, c.kept.length);
            double mine = since - 0.07 * k, u = mine / 1.15;
            if (u <= 0 || u >= 1) continue;
            double[] q = slot(c, b, next), way = norm(add(sub(q, b[0]), b[3], 0.05)), cross = norm(cross(way, b[1]));
            int dye = AuraPainter.tone(c.kept[next], true);
            double reach = 2.1 * snap(span(u, 0, 0.22)) * (1 - 0.25 * span(u, 0.5, 1)), a = 1 - smooth(span(u, 0.45, 1));
            for (int e = -2; e <= 2; e++) { double[] lean = norm(add(way, cross, 0.17 * e)); streak(s, add(q, lean, 0.30), add(q, lean, 0.30 + reach * (1 - 0.13 * Math.abs(e))), 0.13 - 0.03 * Math.abs(e), e == 0 ? 0xFFFFFF : dye, a * (e == 0 ? 0.9 : 0.75)); }
            line(s, arc(add(q, b[1], -0.1), cross, way, 0.42 + 0.5 * smooth(u), 0, 1, 20), 0.045 * (1 - u), dye, a);
            for (int j = 0; j < 3; j++) fleck(s, c.dyed(c.kept[next]), add(add(q, way, 0.4 + (1.2 + 0.5 * j) * u), cross, 0.25 * Math.sin(j * 4 + k)), 0.20, (float) a);
        }
    }

    // ── Gastarlo ─────────────────────────────────────────────────────────────

    /** Al mantenerlo, el de delante se descuelga, pasa por encima del hombro y se queda temblando sobre la mano, con la luz saliéndole por la raja. */
    private static void calls(Stage s, Cast c) {
        if (c.charge <= HELD - 0.1 || c.kept.length == 0) return;
        int own = colour(c, c.front), rgb = AuraPainter.tone(own, true);
        double[][] b = back(c);
        double go = smooth(span(c.charge, HELD - 0.1, 0.62)), full = span(c.charge, 0.5, 1), beat = beat(c.since * (1.2 + 2.2 * full)), shake = 0.02 * full;
        double[] to = over(s, c, b), p = c.mine ? add(to, s.right(), 0.9 * (1 - go)) : bend(slot(c, b, c.front), add(slot(c, b, c.front), new double[] {0, 1, 0}, 0.5), add(to, new double[] {0, 1, 0}, 0.5), to, go);
        p = add(p, new double[] {Math.sin(c.since * 61), Math.sin(c.since * 73), 0}, shake);
        double[] ahead = c.mine ? norm(add(scaled(s.ahead(), -1), s.right(), -0.3)) : b[1];
        heart(s, c, mul(facing(p, ahead, 0.08 * Math.sin(c.since * 23) * full), scale(PX * (c.mine ? 0.50 : 1.05) * (1 + 0.1 * beat))), c.front, own, beat, 0.10 * full * (0.5 + 0.5 * beat), true, 0);
        double[] r = {ahead[2], 0, -ahead[0]}, face = add(p, ahead, c.mine ? 0.13 : 0.27);
        for (int k = 0; k < 6; k++) { double a = (k - 2.5) * 0.10, h = (k % 2 == 0 ? 1 : -1) * (0.25 + 0.5 * AuraPainter.rnd(k + c.beat, 2)) * full * (c.mine ? 0.28 : 1); streak(s, face, add(add(add(face, new double[] {0, 1, 0}, h), r, a * h * 2), ahead, (c.mine ? 0.06 : 0.3) * full), c.mine ? 0.014 : 0.04, k % 3 == 0 ? 0xFFFFFF : rgb, 0.8 * full); }
        gather(s, c.dyed(own), p, 0.9F, 0.25);
    }

    /** Sobre la mano derecha, a la altura del hombro; en primera persona, abajo a la derecha. */
    private static double[] over(Stage s, Cast c, double[][] b) { return c.mine ? add(c.hand(s, 1), s.up(), 0.02) : add(add(add(c.feet, b[2], dot(sub(at(c.body[2], new double[] {-1, 0, 0}), c.feet), b[2]) * 2.9), b[1], 0.30), new double[] {0, 1, 0}, 1.50); }

    private static void spends(Stage s, Cast c) {
        int own = colour(c, c.front), rgb = AuraPainter.tone(own, true);
        Cast tinted = c.dyed(own);
        double[][] b = back(c);
        double up = smooth(span(c.t, 0, UP)), open = snap(span(c.t, OPEN, OPEN + 0.14)), gone = span(c.t, CRUMBLES, 1.7), roar = c.t < OPEN ? 0 : 1 - span(c.t, OPEN, CRUMBLES + 0.2);
        if (c.mine) { // en la mano: se abre de golpe y se hace ceniza
            double[] p = over(s, c, b), ahead = norm(add(scaled(s.ahead(), -1), s.right(), -0.3));
            double left = 1 - smooth(span(c.t, 0.15, 0.5));
            if (left > 0) heart(s, c, mul(facing(p, ahead, 0), scale(PX * 0.50 * left)), c.front, own, 1, snap(span(c.t, 0, 0.10)), true, 0);
            flash(s, tinted, p, 0.4, 0.2, 5, c.t);
            ash(s, c, p, 0.35, c.t - 0.12, rgb, own, 14);
            return;
        }
        double[] high = add(add(c.feet, new double[] {0, 1, 0}, 3.05 + 0.05 * Math.sin(c.t * 40) * roar), b[1], -1.0), p = lerp(over(s, c, b), high, up);
        double size = (1.05 + 3.3 * snap(span(c.t, 0.04, UP + 0.04))) * (1 - 0.35 * gone);
        double[] m = mul(facing(p, b[1], 0.03 * Math.sin(c.t * 47) * roar), scale(PX * size));
        double[] face = add(p, b[1], 3.6 * PX * size);
        if (gone < 1) {
            double left = 1 - smooth(gone);
            heart(s, c, mul(m, scale(0.3 + 0.7 * left)), c.front, own, Math.max(0.4, roar), 0, false, 0);
            if (gone < 0.5) for (int e = -1; e <= 1; e += 2) // las dos hojas: se abren, y luego se le caen
                s.bone(MODEL, "hoja_" + Math.floorMod(c.front, 5) + (e < 0 ? "_a" : "_b"), mul(m, mul(move(e * (4 + 5 * gone), 0.6 - 26 * gone * gone, -3.9), mul(turn(0, -e * 2.65 * open, 0), turn(0, 0, -e * 2.2 * gone)))), AuraPainter.mix(MASK, own, 0.10F), rgb, 1);
        }
        if (c.t > OPEN) {
            double own2 = c.t - OPEN;
            double[][] side = sides(b[1]);
            flash(s, tinted, add(face, b[1], -0.5), 2.2, 0, 13, own2); // por detrás de la cara, que se tiene que ver
            for (int k = 0; k < 3; k++) { double u = span(own2, 0.09 * k, 0.09 * k + 0.5); if (u > 0 && u < 1) line(s, arc(add(face, b[1], 1.6 * u), side[0], side[1], 1.2 + 1.8 * smooth(u), 0, 1, 32), 0.09 * (1 - u), k == 1 ? 0xFFFFFF : rgb, 1 - u); }
            for (int k = 0; k < 14; k++) { // la luz que llevaba dentro
                double a = k * 0.4488 + 0.2, far = (1.6 + 1.2 * AuraPainter.rnd(k + c.beat / 2, 4)) * roar;
                double[] way = norm(add(add(scaled(side[0], Math.cos(a)), side[1], Math.sin(a)), b[1], 0.35));
                streak(s, add(face, way, 1.0), add(face, way, 1.0 + far), 0.10 * roar, k % 3 == 0 ? 0xFFFFFF : rgb, 0.85 * roar);
            }
            wave(s, tinted, new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]) + 0.03, c.feet[2]}, 3.0, own2);
        }
        ash(s, c, p, 0.85, c.t - CRUMBLES, rgb, own, 40);
        // Lo que queda baja a la mano.
        double drop = span(c.t, 1.25, 1.65);
        if (drop > 0 && drop < 1) bulb(s, bend(p, add(p, b[1], 1.0), add(c.hand(s, 1), new double[] {0, 1, 0}, 0.8), c.hand(s, 1), drop), 0.12, rgb, 1);
        if (c.t > 1.65) flash(s, tinted, c.hand(s, 1), 0.5, 0.2, 7, c.t - 1.65);
    }

    /** La ceniza de una máscara: trozos que suben dando vueltas. */
    private static void ash(Stage s, Cast c, double[] mid, double half, double ago, int rgb, int own, int many) {
        for (int k = 0; k < many; k++) {
            double mine = ago - 0.35 * AuraPainter.rnd(k, 1), life = 0.45 + 0.35 * AuraPainter.rnd(k, 2), u = mine / life, a = k * 2.4;
            if (u <= 0 || u >= 1) continue;
            double[] at = {mid[0] + Math.cos(a + u * 2) * half * (0.5 + 0.9 * u) * AuraPainter.rnd(k, 5), mid[1] + (AuraPainter.rnd(k, 3) - 0.5) * 2 * half + half * 1.4 * u * u, mid[2] + Math.sin(a + u * 2) * half * (0.5 + 0.9 * u) * AuraPainter.rnd(k, 6)};
            s.bone(MODEL, "ceniza", mul(move(at), mul(turn(u * 6, k, u * 4), scale(PX * half * 2.0 * (1 - u)))), AuraPainter.mix(MASK, own, k % 3 == 0 ? 0.6F : 0.15F), rgb, 0);
            if (k % 4 == 0) fleck(s, c.dyed(own), add(at, new double[] {0, 1, 0}, 0.1), 0.16 * half / 0.5, (float) (1 - u));
        }
    }

    // ── Salvarse ─────────────────────────────────────────────────────────────

    private static void saves(Stage s, Cast c) {
        int own = colour(c, c.front), rgb = AuraPainter.tone(own, true);
        Cast tinted = c.dyed(own);
        double[][] b = back(c);
        double ground = s.floor(c.feet[0], c.feet[2]), last = 0;
        int grown = 0;
        for (double w : GROWS) if (c.t >= w) { last = 1 - span(c.t, w, w + 0.45); grown++; }
        double[] chest = c.mine ? add(add(s.eye(), s.up(), -0.55), s.ahead(), 0.7) : at(c.body[1], new double[] {0, 5, -2.6});
        // Te apagas, y la raya se queda plana alrededor.
        if (!c.mine && (c.t < GROWS[0] || c.t < GROWS[0] + 0.5 && Math.floorMod((int) (c.t * 16), 2) == 0)) coat(s, c, c.t < GROWS[0] ? 0x120A10 : AuraPainter.mix(rgb, 0xFFFFFF, 0.5F));
        pulse(s, c, b, rgb, grown, last);
        // El corazón da la vuelta por encima del hombro, se le abre la máscara y entra.
        if (c.t < ENTERS + 0.05) {
            double go = smooth(span(c.t, COMES, ENTERS)), open = snap(span(c.t, COMES + 0.05, COMES + 0.25));
            double[] from = c.mine ? add(add(s.eye(), s.right(), 1.1), s.ahead(), 0.5) : slot(c, b, c.front), front = add(chest, c.mine ? s.ahead() : b[1], 0.95), p = bend(from, add(add(from, new double[] {0, 1, 0}, 0.5), b[2], -0.9), add(front, new double[] {0, 1, 0}, 0.4), chest, go * go * (1.5 - 0.5 * go));
            double size = (c.mine ? 0.5 : 1.05) * (1 - 0.7 * span(c.t, ENTERS - 0.10, ENTERS + 0.04));
            heart(s, c, mul(facing(p, lerp(b[1], scaled(b[1], -1), 0), 0), scale(PX * size)), c.front, own, go > 0 ? 0.6 : 0, open, c.t < ENTERS - 0.12, c.t < COMES ? 0.7 : 0);
            if (go > 0) bulb(s, p, 0.10 * go, rgb, 1);
        }
        if (c.t > ENTERS - 0.14 && c.t < ENTERS + 0.6) ripple(s, add(chest, b[1], 0.05), b[1], (c.mine ? 0.25 : 0.55) * smooth(span(c.t, ENTERS - 0.14, ENTERS + 0.2)), c.t, rgb, 1 - span(c.t, ENTERS + 0.2, ENTERS + 0.6));
        // Tres latidos, y con cada uno el árbol crece un tercio.
        for (int k = 0; k < grown; k++) {
            double ago = c.t - GROWS[k];
            if (ago > 0.8) continue;
            wave(s, tinted, new double[] {c.feet[0], ground + 0.03, c.feet[2]}, 2.6 + 1.2 * k, ago);
            if (!c.mine) flash(s, tinted, chest, 1.0 + 0.5 * k, 0.4, 3 + k, ago);
            if (k == 2 && ago < 0.5) pillar(s, tinted, new double[] {c.feet[0], ground, c.feet[2]}, c.mine ? 0.01 : 0.9, 7, 4, (float) (1 - ago / 0.5));
        }
        if (grown == 0) return;
        double grow = 0;
        for (int k = 0; k < grown; k++) grow += 0.34 * snap(span(c.t, GROWS[k], GROWS[k] + 0.22));
        double fade = 1 - span(c.t, FALLS, FALLS + 0.45), alpha = (0.70 + 0.30 * last) * fade;
        if (c.mine) { // por tus ojos, te suben por las esquinas
            for (int e = -1; e <= 1; e += 2) vein(s, add(add(add(s.eye(), s.ahead(), 0.9), s.right(), 0.98 * e), s.up(), -0.66), s.right(), s.up(), -0.25 * e, 0.42, 0.012, 2, Math.min(1, grow), rgb, alpha, 17 + 40 * e);
            return;
        }
        double[] root = add(at(c.body[1], new double[] {0, 7, 2.2}), b[1], -0.12);
        double sway = 0.05 * Math.sin(c.clock * 2);
        for (int e = -1; e <= 1; e += 2) {
            vein(s, root, b[2], b[3], 0.20 * e + sway, 2.7 * Math.min(1, grow), 0.10, 3, Math.min(1, grow * 1.2), rgb, alpha, 60 + 9 * e);
            vein(s, root, b[2], b[3], 0.95 * e - sway, 2.0 * Math.min(1, grow), 0.075, 2, Math.min(1, grow), rgb, alpha, 90 + 9 * e);
            vein(s, root, b[2], b[3], 2.65 * e, 1.1 * Math.min(1, grow), 0.05, 1, Math.min(1, grow), rgb, alpha, 130 + 9 * e); // las raíces, al suelo
        }
        // Se le caen las hojas: la vida que sobraba.
        double own2 = c.t - FALLS + 0.1;
        if (own2 > 0) for (int k = 0; k < 60; k++) {
            double x = (AuraPainter.rnd(k, 1) - 0.5) * 4.6, y = 1.6 + 2.8 * AuraPainter.rnd(k, 2) * (1 - 0.35 * Math.abs(x) / 2.3), mine = own2 - 0.25 * AuraPainter.rnd(k, 3);
            if (mine < 0 || mine > 0.95) continue;
            double[] at = add(add(add(c.feet, b[2], x + 0.18 * Math.sin(mine * 7 + k)), b[3], Math.max(0.05, y - 1.5 * mine * mine - 0.6 * mine)), b[1], -0.5 + 0.5 * AuraPainter.rnd(k, 4) + 0.4 * mine);
            fleck(s, k % 5 == 0 ? c : tinted, at, 0.16 + 0.10 * AuraPainter.rnd(k, 6), (float) (1 - smooth(mine / 0.95)));
        }
    }

    /** La raya del pulso, en redondo a la altura del pecho: plana mientras estás muerto, y con cada latido da el salto. */
    private static void pulse(Stage s, Cast c, double[][] b, int rgb, int grown, double last) {
        double come = smooth(span(c.t, 0.04, 0.30)), fade = 1 - span(c.t, FALLS - 0.2, FALLS + 0.2), radius = 2.3 * come + (grown > 0 ? 0.25 * grown : 0), tall = (c.mine ? 0.30 : 0.95) * last;
        if (fade <= 0 || come <= 0) return;
        double y = c.feet[1] + (c.mine ? 0.55 : 1.05);
        double[][] path = new double[97][];
        for (int i = 0; i <= 96; i++) {
            double a = i * 6.2832 / 96, x = i / 96.0 * 4 + c.t * 0.9, h = jump(x - Math.floor(x));
            path[i] = new double[] {c.feet[0] + Math.cos(a) * radius, y + h * tall, c.feet[2] + Math.sin(a) * radius};
        }
        int tint = grown == 0 ? 0xE8E4EA : rgb;
        line(s, path, 0.040 + 0.03 * last, tint, 0.9 * fade);
        line(s, path, 0.015, 0xFFFFFF, fade);
    }

    /** El salto de un latido, como se pinta en un monitor. */
    private static double jump(double u) {
        double[][] knots = {{0, 0}, {0.30, 0}, {0.36, 0.16}, {0.42, 0}, {0.46, -0.20}, {0.51, 1}, {0.56, -0.42}, {0.60, 0}, {0.70, 0.24}, {0.78, 0}, {1, 0}};
        for (int i = 1; i < knots.length; i++) if (u <= knots[i][0]) return knots[i - 1][1] + (knots[i][1] - knots[i - 1][1]) * (u - knots[i - 1][0]) / (knots[i][0] - knots[i - 1][0]);
        return 0;
    }
}
