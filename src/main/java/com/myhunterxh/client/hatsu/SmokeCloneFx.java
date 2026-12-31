package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Clon de Humo. Lanzar: el cuerpo entero se vuelve humo y sube dando vueltas. Golpear: durante un instante el humo es un gigante con tu forma, brazos abiertos y ojos encendidos, que se inclina
 * sobre todos. Dura: se encoge de golpe y se queda en tu sitio, de tu tamaño, deshilachándose por los bordes, mientras tú ya no estás. Desaparecer: se deshace hacia arriba.
 */
public final class SmokeCloneFx extends HatsuFx {

    /** Cuándo empieza a crecer, cuándo está arriba del todo y cuándo se ha quedado en tu tamaño. */
    static final double GROW = 0.14, HIGH = 0.52, HOLD = 0.98, SMALL = 1.24, FADE = 0.8, GIANT = 3.1;

    @Override public boolean stays() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.3; }
    @Override public double ends(Cast c) { return c.alive ? 1.9 : c.lasts + FADE; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.fire.extinguish", 0.9F, 0.7F), new Cue(When.LOOSE, GROW, "entity.breeze.inhale", 1.0F, 0.4F), new Cue(When.LOOSE, HIGH - 0.1, "entity.warden.roar", 0.6F, 0.8F),
            new Cue(When.LOOSE, HOLD, "entity.breeze.jump", 1.0F, 0.6F), new Cue(When.LOOSE, SMALL, "entity.breeze.land", 1.0F, 0.6F));

    @Override public double shock(Cast c) { return c.t < HIGH - 0.2 ? 0 : 0.30 * Math.max(0, 1 - (c.t - HIGH + 0.2) / 0.7); }

    @Override public Look aura(Cast c) { return new Look(c.feet, c.t < 0 || c.t > 0.3 ? c.stance : AuraPainter.Shape.REN, 0); }

    /** Lo grande que es en cada momento. */
    static double size(double t) { return t < HOLD ? 1 + (GIANT - 1) * snap(span(t, GROW, HIGH)) : 1 + (GIANT - 1) * Math.pow(1 - span(t, HOLD, SMALL), 2.2); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] feet = c.alive && c.target != null ? c.target : new double[] {0, 0, 0};
        double size = size(c.t), big = clamp((size - 1) / (GIANT - 1)), rise = span(c.t, 0, HIGH), calm = span(c.t, SMALL, SMALL + 0.7);
        // El humo sube dando vueltas alrededor de donde estaba, en dos brazos.
        for (int arm = 0; arm < 2 && calm < 1; arm++) for (int k = 0; k < 15; k++) {
            double u = k / 14.0, on = span(c.t, 0.02 + 0.22 * u, 0.12 + 0.22 * u), a = arm * Math.PI + u * 7.5 + c.t * 4.2, r = (0.55 + 0.9 * u) * (0.5 + 0.55 * size) * (1 - 0.35 * calm);
            double[] at = add(feet, new double[] {Math.sin(a) * r, 0.2 + u * 1.9 * size * (0.35 + 0.65 * rise), Math.cos(a) * r}, 1);
            if (on > 0 && !(c.mine && r < 1.5)) smoke(s, c, at, (0.20 + 0.16 * size) * on * (1 - 0.3 * u), arm * 20 + k, (1 - 0.35 * u) * (1 - calm));
        }
        // Y por el suelo, hacia fuera.
        double flat = span(c.t, 0.05, 0.6);
        for (int k = 0; k < 24 && calm < 1; k++) {
            float r = AuraPainter.rnd(c.seed + k, 3);
            double a = k * 2.399, far = (0.5 + 2.6 * Math.sqrt(r)) * flat;
            double[] at = {feet[0] + Math.sin(a) * far, 0, feet[2] + Math.cos(a) * far};
            at[1] = s.floor(at[0], at[2]) + 0.22;
            if (!(c.mine && far < 1.4)) smoke(s, c, at, 0.30 + 0.30 * r, 60 + k, (1 - calm) * (0.5 + 0.5 * r) * span(c.t, 0, 0.1));
        }
        if (c.t >= HIGH - 0.12) wave(s, c, feet, 5, c.t - HIGH + 0.12);
        if (c.t >= SMALL - 0.03) wave(s, c, feet, 2.6, c.t - SMALL + 0.03);
        if (c.t > 0.30 && c.t < 0.75 && !c.mine) for (int k = 0; k < 3; k++) { double a = k * 2.094 + 0.6; bolt(s, c, add(feet, new double[] {Math.sin(a) * 0.6, 0.6, Math.cos(a) * 0.6}, 1), add(feet, new double[] {Math.sin(a + 0.5) * 1.6, 1.9 * size, Math.cos(a + 0.5) * 1.6}, 1), 0.45, k, 0.35F); }
        if (c.alive && c.t > SMALL + 0.12 || c.mine && length(sub(s.eye(), new double[] {feet[0], s.eye()[1], feet[2]})) < 1.4) return; // desde dentro no se ve
        double left = c.alive ? 1 : 1 - span(c.t, c.lasts, c.lasts + FADE - 0.2);
        clone(s, c, feet, 0, size, big, span(c.t, 0.06, 0.24), left, c.t, 0, 0);
    }

    /**
     * El que se queda. El mismo en el ensayo y en el juego.
     *
     * @param big  lo que tiene de gigante, de 0 a 1: abre los brazos y se inclina
     * @param born cuánto se ve ya, y {@code left}, lo que le queda
     * @param step lo que lleva andado, y {@code go}, cuánto anda
     */
    public static void clone(Stage s, Cast c, double[] at, double yaw, double size, double big, double born, double left, double time, double step, double go) {
        if (born <= 0 || left <= 0) return;
        float[][] p = Doll.guard(time, step, go), q = Doll.stand();
        // De gigante: los brazos en alto y abiertos, y el cuerpo echado hacia delante.
        q[2][3] = -0.55F; q[2][5] = 1.95F; q[3][3] = -0.55F; q[3][5] = -1.95F; q[1][3] = 0.10F; q[0][3] = 0.22F; q[4][5] = 0.16F; q[5][5] = -0.16F;
        for (int i = 0; i < 6; i++) for (int k = 0; k < 6; k++) p[i][k] += (float) ((q[i][k] - p[i][k]) * smooth(big * 1.3));
        double[] feet = {at[0], at[1] + 0.35 * (1 - left), at[2]};
        double[][] body = Doll.person(feet, yaw, size, p);
        int tint = AuraPainter.mix(AuraPainter.mix(0x9C94AC, c.rgb, 0.38F), 0xFFFFFF, 0.10F);
        // La piel es la tuya, gris de humo. De gigante le sale el cuerpo de una columna: sin piernas.
        boolean giant = big > 0.12;
        if (left > 0.45 && born >= 1) for (int i = 0; i < (giant ? 4 : 6); i++) s.limb(i, body[i], tint);
        for (int i = 0; i < 6; i++) { // y se le deshilacha por los bordes
            boolean trunk = i == 1, head = i == 0, leg = i > 3;
            int many = giant ? leg ? 5 : head ? 0 : trunk ? 4 : 5 : 3;
            for (int k = 0; k < many; k++) {
                double run = (time * 0.9 + AuraPainter.rnd(i * 9 + k, 1)) % 1, v = (k + 0.5) / many, u = AuraPainter.rnd(i * 9 + k, 2) < 0.5 ? -0.05 : 1.05;
                double[] m = Doll.spot(body, i, leg && giant ? 0.5 : trunk || head ? u : 0.5, giant && !leg && !trunk ? 0.35 + 0.65 * v : v, head || giant && !leg ? 1.15 : k % 2 == 0 ? 1.1 : 0.0);
                m = add(m, new double[] {0.10 * Math.sin(time * 3 + i + k), 0.36 * run, 0}, giant ? 0.6 + 0.4 * size : 1);
                double wide = (leg && giant ? 0.34 : giant ? 0.24 : 0.19) * size * (leg && giant ? 1 : 1 - 0.45 * run) * (1 + 0.9 * (1 - left));
                smoke(s, c, m, wide * (0.6 + 0.4 * born), i * 31 + k * 5, born * left * (leg && giant ? 1 : 0.95 - 0.8 * run));
            }
        }
        if (giant) for (int k = 0; k < 16; k++) { // el humo del que sale
            double u = 0.62 * k / 15.0, a = k * 2.399 + time * 2.2, r = size * (0.42 - 0.38 * u);
            smoke(s, c, new double[] {at[0] + Math.sin(a) * r, at[1] + 0.15 + 0.86 * size * u, at[2] + Math.cos(a) * r}, size * 0.24, 230 + k, born * left);
        }
        // Los pies no llegan a verse: se le van en humo.
        if (!giant) for (int k = 0; k < 5; k++) smoke(s, c, new double[] {at[0] + 0.34 * Math.sin(k * 1.257 + time * 0.6), at[1] + 0.14, at[2] + 0.34 * Math.cos(k * 1.257 + time * 0.6)}, 0.26, 200 + k, born * left * 0.9);
        // Los ojos.
        double lit = span(born, 0.6, 1) * left * (0.8 + 0.2 * Math.sin(time * 5)), fat = size * (big > 0.35 ? 0.8 : 1);
        for (int k = 0; k < 2 && lit > 0; k++) {
            int side = k == 0 ? -1 : 1;
            double[] in = at(body[0], new double[] {1.0 * side, -3.4, -4.9 - 1.2 * big}), out = at(body[0], new double[] {3.2 * side + 1.0 * side * big, -4.4 - 0.9 * big, -4.9 - 1.2 * big});
            streak(s, in, add(out, sub(out, in), 0.35), 0.055 * fat, c.pale(), lit);
            streak(s, out, in, 0.045 * fat, 0xFFFFFF, lit);
        }
    }
}
