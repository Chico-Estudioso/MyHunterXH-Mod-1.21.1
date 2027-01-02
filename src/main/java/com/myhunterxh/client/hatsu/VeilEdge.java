package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.Map;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El borde rosa de la Mano ajena (Mau del Especialista). Se le pone a un escenario, y todo lo que se dibuje en él sale con su material y su color de siempre, pero ribeteado de velo:
 * lo macizo lleva por detrás su propia silueta en rosa, y lo que brillaba en blanco ({@code rim_}) brilla en rosa claro. Vale para cualquier dibujo sin tocarlo.
 */
public final class VeilEdge implements Stage {

    /** El rosa del Especialista. */
    public static final int ROSE = 0xFF69B4;
    /** Lo que asoma la silueta: un poco más cuanto más lejos, o no se vería. */
    private static final double OUT = 0.016, FAR = 0.0032, MOST = 0.06, BEHIND = 0.10;

    private final Stage to;

    public VeilEdge(Stage to) { this.to = to; }

    @Override public void bone(String model, String bone, double[] m, int tint, int shine, double glow) {
        boolean rim = bone.startsWith("rim_");
        int pale = AuraPainter.mix(ROSE, 0xFFFFFF, 0.62F);
        to.bone(model, bone, m, rim ? pale : tint, rim ? pale : shine, glow);
        double[] at = {m[3], m[7], m[11]}, away = sub(at, eye());
        double far = length(away), out = Math.min(MOST, OUT + FAR * far);
        if (far < 0.3) return;
        for (int k = 0; k < 4; k++) { // la silueta, corrida hacia los cuatro lados y metida por detrás: solo se le ve el canto
            double[] off = add(add(scaled(away, BEHIND / far), right(), (k % 2 == 0 ? 1 : -1) * out), up(), (k < 2 ? 1 : -1) * out), w = m.clone();
            w[3] += off[0];
            w[7] += off[1];
            w[11] += off[2];
            to.bone(model, bone, w, ROSE, ROSE, 1);
        }
    }

    @Override public double[] eye() { return to.eye(); }
    @Override public double[] right() { return to.right(); }
    @Override public double[] up() { return to.up(); }
    @Override public double[] ahead() { return to.ahead(); }
    @Override public Map<String, float[]> bones(String model) { return to.bones(model); }
    @Override public void glow(double[][] at, Print print, int tint, double alpha) { to.glow(at, print, tint, alpha); }
    @Override public void decal(Print print, double x, double z, double alpha) { to.decal(print, x, z, alpha); }
    @Override public void bit(double[] at, double[] turn, double size, Bit what) { to.bit(at, turn, size, what); }
    @Override public void arm(double[] m) { to.arm(m); }
    @Override public void limb(int piece, double[] m, int tint) { to.limb(piece, m, tint); }
    @Override public void item(double[] m, int tint) { to.item(m, tint); }
    @Override public int[] icon() { return to.icon(); }
    @Override public double floor(double x, double z) { return to.floor(x, z); }
    @Override public boolean isWet(double[] at) { return to.isWet(at); }
    @Override public double[] stop(double[] from, double[] dest) { return to.stop(from, dest); }
    @Override public double light() { return to.light(); }
    @Override public void held(boolean inHand) { to.held(inHand); }
    @Override public void sheet(double[] mid, double[] r, double[] u, Print print, int tint, double alpha) { to.sheet(mid, r, u, print, tint, alpha); }
    @Override public void part(Print print, double u0, double v0, double u1, double v1, double[] mid, double[] r, double[] u, double alpha) { to.part(print, u0, v0, u1, v1, mid, r, u, alpha); }
}
