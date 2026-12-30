import com.google.gson.*;
import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;
import com.myhunterxh.client.pose.*;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.IntStream;

/** La Roca del Jajanken, de principio a fin. Ver dibujar.py. */
public final class Roca {

    /** Lo que tarda en llenarse, y lo que se espera antes de soltar, en segundos. */
    static final double FILL = 2.0, HOLD = 0.35;
    static final double TARGET = 4.6;

    final Escena.Tex skin, foe;
    final Escena.Modelo rock;
    final PoseClip charge, release;
    final Escena.Place place;
    final int rgb, seed = 8;
    final double full;
    /** En primera persona: se ve por los ojos de quien la lanza. */
    boolean mine;

    Roca(File skins, File models, File gestures, Escena.Place place, int rgb, double full, String who) throws Exception {
        skin = Escena.Tex.read(new File(skins, who + ".png"));
        foe = Escena.Tex.read(new File(skins, "cazador_renegado.png"));
        rock = new Escena.Modelo(models, "jajanken_rock");
        Map<String, PoseClip> clips = PoseClip.parseAll(JsonParser.parseString(Files.readString(gestures.toPath())).getAsJsonObject());
        charge = clips.get("rock.charge");
        release = clips.get("rock.release");
        this.place = place; this.rgb = rgb; this.full = full;
    }

    double start() { return -(full * FILL + (full >= 1 ? HOLD : 0)); }

    /** Toda alrededor de la Roca, y casi sin velo por delante para que se vea la piedra. */
    static final AuraPainter.Shape AROUND = new AuraPainter.Shape(0, 0, 0.62F, 1, 0, 0, 0, 0);

    /** En primera persona, con puntas cortas: no se come la pantalla. */
    static final AuraPainter.Shape NEAR = new AuraPainter.Shape(0, 0, 0.30F, 1, 0, 0, 0, 0);

    interface Camera { void aim(Escena s, double t); }

    /** Desde su lado derecho: cerca mientras carga, y de lejos para ver el golpe. */
    static void side(Escena s, double t) {
        double k = smooth((t + 0.45) / 0.5), hit = Math.max(0, 1 - Math.abs(t - RockFx.BREAK - 0.18) / 0.35) * (t > RockFx.HIT ? 1 : 0);
        double[] jolt = {0, 0.14 * hit * Math.sin(t * 90), 0.10 * hit * Math.cos(t * 77)};
        double[] eye = Escena.lerp(new double[] {-6.0, 1.9, 0.6}, new double[] {-9.8, 3.0, 0.3}, k), look = Escena.lerp(new double[] {0, 1.15, -0.45}, new double[] {0, 1.15, 2.2}, k);
        s.camera(Escena.add(eye, jolt, 1), Escena.add(look, jolt, 1), 40);
    }
    static void close(Escena s, double t) { s.camera(new double[] {-5.3, 2.0, 1.4}, new double[] {-0.2, 1.15, -0.75}, 42); }
    static double smooth(double t) { t = Math.max(0, Math.min(1, t)); return t * t * (3 - 2 * t); }

    Escena draw(int w, int h, double t, Camera cam) {
        Escena s = new Escena(w, h, place);
        cam.aim(s, t);
        double since = t - start();
        float c = (float) Math.max(0, Math.min(full, since / FILL)), over = full >= 1 ? (float) (since - FILL) : -1;
        int beat = (int) Math.floor(t * AuraPainter.BEATS) + 400, radius = 4 + (int) (full * 6), vivid = AuraPainter.tone(rgb, true), pale = AuraPainter.mix(vivid, 0xFFFFFF, 0.6F);
        boolean open = t >= RockFx.BREAK;
        Escena.Ground ground = (x, z) -> open && Math.hypot(x, z - (int) TARGET) <= radius + 0.5 ? -1 : 0;
        s.ground(ground, 0, 2, 22);

        // Quien la lanza
        double y = fallen(ground.high(0, 0), t - RockFx.BREAK);
        float[][] parts = Escena.stand();
        if (t < 0) { if (since >= 0) PoseRig.solve(parts, charge.sample((float) since), 1, 1, 0); }
        else PoseRig.solve(parts, release.sample((float) t), 1 - (float) smooth((t - 0.8) / 0.1) * 0, 1, 0);
        double[][] me = Escena.placed(parts, 0, y, 0, 0);
        if (!mine) { s.shadow(ground, 0, 0, 0.5); s.person(me, skin, 0xFFFFFF); }

        // Quien la recibe
        double after = t - RockFx.HIT, push = after < 0 ? 0 : (1.0 + 2.6 * full) * (1 - Math.exp(-after * 4.5));
        double fz = TARGET + push, fy = after < 0 ? 0 : Math.max(ground.high(0, (int) Math.floor(fz)), RockFx.fall(0, (float) (3 + 1.5 * full), ground.high(0, (int) Math.floor(fz)), (float) after)[0]);
        float[][] his = Escena.stand();
        if (after >= 0) {
            Pose hurt = new Pose();
            float k = (float) (Math.min(1, after / 0.05) * (1 - smooth((after - 0.9) / 0.5)));
            float[][] v = {{0, 0, 0, 0, 0, 0}, {-34, 0, 0, 0, 0, 0}, {20, 0, 0, 0, 0, 0}, {0, 0, 0, 0, 0, 0}, {-50, 10, 18, 0, 0, 0}, {-58, -10, -18, 0, 0, 0}, {-34, 0, 5, 0, 0, 0}, {-18, 0, -5, 0, 0, 0}};
            for (PoseBone b : PoseBone.values()) { System.arraycopy(v[b.ordinal()], 0, hurt.of(b), 0, 6); hurt.weight[b.ordinal()] = 1; }
            PoseRig.solve(his, hurt, k, 1, 0);
        }
        s.shadow(ground, 0, fz, 0.5);
        s.person(Escena.placed(his, 0, fy, fz, Math.PI), foe, after >= 0 && after < 0.4 ? 0xFF9090 : 0xFFFFFF);

        // La Roca
        float size = RockFx.size(c, over), seen = t < 0 ? c : Math.max(c, 0.32F), reach = (float) (9 + 19 * (size - 0.46)), jolt = t < 0 ? RockFx.jolt(c, over) : 0;
        double[] arm = me[2], hand = {-1, reach, 0};
        double[] held = Escena.mul(Escena.mul(arm, Escena.move(hand[0], hand[1], hand[2])), new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0});
        double[] fist = Escena.at(arm, hand), goal = {0, 1.05 + Math.min(0, fy), Math.max(TARGET, fz) - 0.25 - 0.55 * RockFx.RADIUS * size};
        double[] own = null;
        if (mine) {
            // El brazo sale de abajo a la derecha; al soltar va derecho a la mira, y la Roca coge su tamaño de verdad por el camino.
            double wind = smooth(since / 0.35), go = t < 0 ? 0 : 1 - Math.pow(1 - Math.min(1, t / 0.08), 3), back = smooth((t - 0.34) / 0.4), shake = over >= 0 && t < 0 ? 0.008 : 0;
            double[] v = Escena.lerp(new double[] {0.60, -1.15 + 0.42 * wind + 0.10 * c - 0.03 * jolt, 1.15 - 0.1 * c}, new double[] {0.22, -0.34, 1.45}, go);
            v = Escena.add(v, new double[] {shake * Math.sin(t * 190), shake * Math.cos(t * 160) - 1.2 * back, 0}, 1);
            fist = Escena.add(Escena.add(Escena.add(s.eye, s.right, v[0]), s.up, v[1]), s.ahead, v[2]);
            // Los ejes de la Roca: su derecha, su dorso y lo de detrás.
            double[] way = Escena.norm(Escena.add(Escena.add(s.ahead, s.right, -0.42 * (1 - go)), s.up, 0.30 * (1 - go))), x = Escena.norm(Escena.cross(way, Escena.add(s.up, s.right, 0.25 * (1 - go)))), up = Escena.cross(x, way);
            own = new double[] {x[0], up[0], -way[0], fist[0], x[1], up[1], -way[1], fist[1], x[2], up[2], -way[2], fist[2]};
            held = Escena.mul(own, Escena.scale(Escena.PX * SMALL));
            // El brazo, con la mano dentro de la Roca.
            double[] sleeve = Escena.mul(Escena.mul(own, Escena.scale(Escena.PX * 0.62)), Escena.mul(new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0}, Escena.move(1, -9 - 9 * size, 0)));
            if (since < 0 || back < 1) s.limb(sleeve, 2, skin, 0xFFFFFF);
        }
        int stone = AuraPainter.mix(0xD6D0C8, rgb, 0.14F), heat = AuraPainter.mix(vivid, 0xFFFFFF, 0.25F + 0.45F * jolt);
        if (since >= 0 && t < RockFx.BREAK) {
            double[] m = held;
            float st = RockFx.stretch((float) t);
            if (t >= RockFx.LEAVE) {
                double[] at = Escena.lerp(fist, goal, RockFx.flight((float) t));
                double shake = t > RockFx.HIT ? 0.05 : 0;
                // Sale mirando hacia donde se pega, con el dorso arriba.
                m = Escena.mul(Escena.move(at[0] + shake * Math.sin(t * 200), at[1] + shake * Math.cos(t * 170), at[2]), Escena.mul(Escena.turn(0, Math.PI, 0), Escena.scale(Escena.PX * (mine ? SMALL + (1 - SMALL) * RockFx.flight((float) t) : 1))));
                fist = at;
            }
            double wide = size * Math.pow(st, -0.5);
            m = Escena.mul(m, Escena.scale(wide, wide, size * st));
            float glow = t < 0 ? 0.35F + 0.45F * c + 0.4F * jolt : 1;
            for (String bone : rock.pivot.keySet()) {
                if (bone.equals("root")) continue;
                float[] p = pivot(bone);
                RockFx.Slab k = RockFx.held(bone, p, seen, over >= 0 && t < 0 ? over : t >= RockFx.HIT ? 0 : -1, (float) since);
                if (k == null) continue;
                double swell = t > RockFx.HIT ? 1 + 0.10 * (t - RockFx.HIT) / (RockFx.BREAK - RockFx.HIT) : 1;
                s.model(rock, bone, Escena.mul(m, Escena.mul(Escena.move(p[0] * swell + k.x(), (p[1] - 16) * swell + k.y(), p[2] * swell + k.z()), Escena.mul(Escena.turn(k.rx(), k.ry(), k.rz()), Escena.scale(k.size())))), stone, heat, Math.min(1, glow));
            }
        } else if (open && t < RockFx.GONE) {
            for (String bone : rock.pivot.keySet()) {
                if (bone.equals("root") || bone.equals("core") || RockFx.when(bone) > Math.max(full, 0.32)) continue;
                float[] p = pivot(bone), v = RockFx.fling(bone, p, seed);
                float ago = (float) (t - RockFx.BREAK), left = RockFx.left(bone, seed, (float) t), k = 0.75F + 0.25F * size;
                double px = -p[0] * Escena.PX * size, py = goal[1] + (p[1] - 16) * Escena.PX * size, pz = goal[2] - p[2] * Escena.PX * size;
                float[] f = RockFx.fall((float) py, v[1] * k, ground.high(0, 4) + 0.12F, ago);
                double[] at = {px - v[0] * k * f[1], f[0], pz - v[2] * k * f[1]};
                double spin = f[1] * (3 + 7 * AuraPainter.rnd(bone.hashCode(), 3));
                if (left > 0) s.model(rock, bone, Escena.mul(Escena.move(at[0], at[1], at[2]), Escena.mul(Escena.turn(spin, Math.PI + spin * 0.6, spin * 0.3), Escena.scale(Escena.PX * size * (0.35 + 0.65 * left)))), stone, heat, Math.min(1, 1.3 - left * 0.8));
                if (left < 1) for (int n = 0; n < 5; n++) {
                    float r = AuraPainter.rnd(bone.hashCode() + n, 21), up = (1 - left) * (0.5F + 0.9F * r);
                    fleck(s, new double[] {at[0] + 0.5 * (AuraPainter.rnd(bone.hashCode() + n, 22) - 0.5), at[1] + up, at[2] + 0.5 * (AuraPainter.rnd(bone.hashCode() + n, 23) - 0.5)}, 0.30 * (0.6 + 0.6 * r), Math.max(0, 1 - (1 - left) * (0.7F + 0.3F * r)));
                }
            }
        }

        // El aura: se va entera al puño, sale con la Roca y vuelve poco a poco
        AuraPainter.Shape ren = AuraPainter.Shape.REN;
        float r = RockFx.RADIUS * size;
        if (mine) { if (since >= 0 && t < RockFx.LEAVE) around(s, fist, (r + 0.30 + 0.10 * jolt) * Math.min(1, c / 0.12F), r, beat); }
        else if (since < 0) s.aura(0, y, 0, 0, ren, rgb, seed, beat, 0);
        else if (t < RockFx.LEAVE) {
            float k = Math.min(1, c / 0.85F), big = Math.min(1, c / 0.12F);
            AuraPainter.Shape body = k >= 1 ? AROUND : new AuraPainter.Shape(3.45F - 1.35F * k, 1 - 0.1F * k, 1 - 0.75F * k, 1, 0.35F, 1 - 0.7F * k, 0, 0);
            double out = big * (r + 0.24 + 0.10 * jolt);
            // Sin aura en el cuerpo, el dibujo se centra en la Roca: si no, se sale por un lado.
            if (body.bare()) s.aura(fist[0], y, fist[2], 0, body, rgb, seed, beat, r, new AuraPainter.Focus(0, (float) (fist[1] - y), 0, 0, (float) (fist[1] - y), 0, (float) (out + 0.10)));
            else s.aura(0, y, 0, 0, body, rgb, seed, beat, r, Escena.focus(arm, hand, 0, y, 0, 0, out));
        } else if (t > 0.75) s.aura(0, y, 0, 0, AuraPainter.Shape.mix(AuraPainter.Shape.NONE, AuraPainter.Shape.TEN, (float) ((t - 0.75) / 0.4)), rgb, seed, beat, 0);

        if (since >= 0 && t < 0) gathering(s, since, c, jolt, beat, mine ? fist : Escena.at(arm, hand), (float) (mine ? r * SMALL : r), pale, ground);
        if (t >= RockFx.LEAVE && t < RockFx.BREAK + 0.10) { // la estela, de la mano a la Roca
            int[] p = new int[FxPainter.TRAIL * FxPainter.TRAIL_HIGH];
            float left = (float) Math.min(1, (RockFx.BREAK + 0.10 - t) / 0.16);
            FxPainter.trail(p, rgb, seed, beat, left);
            double[] from = mine ? Escena.add(Escena.add(Escena.add(s.eye, s.right, 0.2), s.up, -0.4), s.ahead, 1.2) : Escena.at(arm, new double[] {-1, 9, 0}), to = t < RockFx.BREAK ? fist : goal, along = Escena.sub(to, from), mid = Escena.lerp(from, to, 0.5);
            double[] high = Escena.norm(Escena.cross(Escena.sub(s.eye, mid), along));
            if (high[1] < 0) high = new double[] {-high[0], -high[1], -high[2]};
            s.glow(new double[][] {Escena.add(from, high, r * 1.25), Escena.add(to, high, r * 1.25), Escena.add(to, high, -r * 1.25), Escena.add(from, high, -r * 1.25)}, Escena.FULL, new Escena.Tex(FxPainter.TRAIL, FxPainter.TRAIL_HIGH, p), 0xFFFFFF, 1);
        }
        if (after >= 0) impact(s, t, goal, radius, ground, vivid);
        return s;
    }

    /** En primera persona la Roca se ve a esta parte de su tamaño, para no tapar la mira. */
    static final double SMALL = 0.36;

    /** El aura alrededor de la Roca en la propia mano: el mismo dibujo, puesto delante y detrás de ella. */
    private void around(Escena s, double[] at, double size, double r, int beat) {
        AuraPainter painter = new AuraPainter();
        painter.paint(NEAR, rgb, seed, beat, 0, 0, new AuraPainter.Focus(0, 1.6F, 0, 0, 1.6F, 0, (float) size));
        double k = SMALL / AuraPainter.DENSITY, up = (AuraPainter.HEIGHT / 2.0 - AuraPainter.FEET) * k - 1.6 * SMALL;
        for (int n = 0; n < 2; n++) s.sheet(Escena.add(Escena.add(at, s.up, up), s.ahead, (n == 0 ? 1 : -1) * r * SMALL), scaled(s.right, AuraPainter.WIDTH / 2.0 * k), scaled(s.up, -AuraPainter.HEIGHT / 2.0 * k),
                new Escena.Tex(AuraPainter.WIDTH, AuraPainter.HEIGHT, (n == 0 ? painter.back : painter.front).clone()), 0xFFFFFF, 1);
    }

    /** Por sus ojos. Al abrirse el suelo cae con él. */
    static void eyes(Escena s, double t) {
        double hit = t > RockFx.HIT ? Math.max(0, 1 - (t - RockFx.HIT) / 0.5) : 0, y = 1.62 + fallen(-1, t - RockFx.BREAK), dip = 0.05 * smooth((t + 2) / 2) * (t < 0 ? 1 : 0);
        s.camera(new double[] {0.06 * hit * Math.sin(t * 95), y - dip + 0.07 * hit * Math.cos(t * 83), 0}, new double[] {0, y - 0.55 + 0.05 * hit * Math.sin(t * 71), 4.6}, 70);
    }

    private float[] pivot(String bone) { double[] p = rock.pivot.get(bone); return new float[] {(float) p[0], (float) p[1], (float) p[2]}; }

    /** Mientras se carga: lo que acude al puño, las piedrecitas que suben y el suelo que cede bajo el peso. */
    private void gathering(Escena s, double since, float c, float jolt, int beat, double[] hand, float r, int pale, Escena.Ground ground) {
        double near = mine ? SMALL : 1;
        for (int k = 0; k < 16; k++) {
            int key = seed * 53 + k * 131, life = 4 + (int) (AuraPainter.rnd(key, 1) * 3), when = beat + (int) (AuraPainter.rnd(key, 2) * life), turn = Math.floorDiv(when, life);
            double age = Math.floorMod(when, life) / (double) life, a = AuraPainter.rnd(key, turn + 3) * 6.2832, b = AuraPainter.rnd(key, turn + 4) * 2.6 - 1.0, far = r + 0.25 * near + near * (1.0 + 0.7 * AuraPainter.rnd(key, turn + 5)) * (1 - age) * (1 - age);
            double[] dir = Escena.norm(new double[] {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}), at = Escena.add(hand, dir, far);
            if (at[1] < 0.1) continue;
            streak(s, at, Escena.add(at, dir, near * (0.12 + 0.34 * (1 - age))), 0.02 * near, pale, 0.9);
        }
        for (int k = 0; k < 14; k++) {
            float[] p = AuraPainter.stone(seed, k, (int) (since * 12));
            if (p != null) s.cube(new double[] {p[0], p[1], p[2]}, new double[] {k + since * 3, k * 2 + since * 4, 0}, p[3], k % 3 == 0 ? Escena.DIRT : Escena.STONE, 0xFFFFFF);
        }
        if (c > 0.3) {
            int side = 72;
            int[] p = new int[side * side];
            FxPainter.cracks(p, side, rgb, seed + 3, Math.min(1, 0.25F + 0.85F * (c - 0.3F) / 0.7F), c >= 1 ? 0.8F : 0);
            s.decal(ground, 0, 0, new Escena.Tex(side, side, p), 0.95);
        }
        if (jolt > 0) {
            int age = (int) ((1 - jolt) * FxPainter.PUFF_LIFE);
            for (int k = 0; k < 9; k++) { double a = k * 0.7 + c * 9, far = 0.7 + 0.9 * (1 - jolt); puff(s, new double[] {Math.cos(a) * far, 0.2, Math.sin(a) * far}, 0.34, 0x9A8C78, k + (int) (c * 90), age); }
        }
    }

    private void impact(Escena s, double t, double[] goal, int radius, Escena.Ground ground, int vivid) {
        double strong = 0.45 + 0.55 * full, broke = t - RockFx.BREAK;
        // El fogonazo del choque, y otro al reventar.
        for (int n = 0; n < 2; n++) {
            int age = (int) Math.floor((t - (n == 0 ? RockFx.HIT : RockFx.BREAK)) * 12);
            int[] p = new int[FxPainter.STAR * FxPainter.STAR];
            FxPainter.star(p, rgb, seed + 50 * n + 1, age);
            double big = (n == 0 ? 1.5 : 2.5) * strong;
            double[] near = Escena.add(goal, Escena.norm(Escena.sub(s.eye, goal)), 1.1);
            s.sheet(near, scaled(s.right, big), scaled(s.up, big), new Escena.Tex(FxPainter.STAR, FxPainter.STAR, p), 0xFFFFFF, 1);
        }
        int side = Math.min(20, 2 * radius) * 16;
        int[] c = new int[side * side];
        double sink = 1 - smooth((t - 0.75) / 0.6);
        FxPainter.cracks(c, side, rgb, seed, (float) Math.min(1, (t - RockFx.HIT) / 0.16), (float) Math.max(0, 1 - Math.max(0, broke - 0.1) / 0.6));
        s.decal(ground, 0.5, (int) TARGET + 0.5, new Escena.Tex(side, side, c), sink);
        if (broke < 0) return;
        // La onda por el suelo y otra de pie, hacia donde iba el golpe.
        int age = (int) (broke * 12);
        int[] w = new int[AuraPainter.GROUND * AuraPainter.GROUND];
        AuraPainter.wave(w, rgb, seed, age);
        Escena.Tex wave = new Escena.Tex(AuraPainter.GROUND, AuraPainter.GROUND, w);
        double far = radius / 4.0;
        s.sheet(new double[] {0, ground.high(0, 4) + 0.25, TARGET}, new double[] {4.5 * far, 0, 0}, new double[] {0, 0, 4.5 * far}, wave, 0xFFFFFF, 1);
        s.sheet(goal, new double[] {3.4 * strong, 0, 0}, new double[] {0, 3.4 * strong, 0}, wave, 0xFFFFFF, 0.9);
        // El borde del cráter se levanta y vuelve a caer.
        int many = radius * 4;
        for (int k = 0; k < many; k++) {
            double a = (k + 0.6 * AuraPainter.rnd(seed + k, 60)) / many * 6.2832, d = radius + 0.1, wait = 0.05 + 0.08 * AuraPainter.rnd(seed + k, 61), rise = smooth((broke - wait) / 0.09) * (1 - smooth((broke - 0.95 - wait) / 0.3)), big = 0.75 + 0.5 * AuraPainter.rnd(seed + k, 62);
            if (rise > 0) s.cube(new double[] {0.5 + Math.cos(a) * d, -0.65 + 0.85 * rise, 4.5 + Math.sin(a) * d}, new double[] {Math.sin(a) * 0.6, k, -Math.cos(a) * 0.6}, big, k % 3 == 0 ? Escena.GRASS : Escena.DIRT, 0xFFFFFF);
        }
        // Tierra por los aires.
        for (int k = 0; k < 16 + radius * 5; k++) {
            int key = seed * 7 + k * 17;
            double a = AuraPainter.rnd(key, 1) * 6.2832, d = radius * 0.75 * Math.sqrt(AuraPainter.rnd(key, 2)), big = 0.10 + 0.26 * AuraPainter.rnd(key, 3) * AuraPainter.rnd(key, 4) + 0.05 * full;
            float v = (float) ((3.5 + 7.5 * AuraPainter.rnd(key, 5)) * (0.75 + 0.25 * full));
            double out = 1.0 + 3.0 * AuraPainter.rnd(key, 6), x = 0.5 + Math.cos(a) * d, z = 4.5 + Math.sin(a) * d;
            float[] f = RockFx.fall(0, v, -1 + (float) big / 2, (float) broke);
            double gone = 1 - smooth((broke - 0.9 - 0.4 * AuraPainter.rnd(key, 7)) / 0.2);
            if (gone > 0) s.cube(new double[] {x + Math.cos(a) * out * f[1], f[0], z + Math.sin(a) * out * f[1]}, new double[] {k + f[1] * 9, k * 2 + f[1] * 7, 0}, big * gone, k % 4 == 0 ? Escena.GRASS : k % 4 == 1 ? Escena.STONE : Escena.DIRT, 0xFFFFFF);
        }
        // El polvo corre por el suelo hacia fuera.
        for (int k = 0; k < 18 + 5 * radius; k++) {
            int key = seed * 11 + k * 29, wait = (int) (3 * AuraPainter.rnd(key, 1)), old = age - wait;
            double a = (k + AuraPainter.rnd(key, 2)) / (18 + 5 * radius) * 6.2832, d = 0.8 + (radius - 0.8) * (1 - Math.pow(1 - Math.min(1, (old + 1) / 9.0), 2)) * (0.7 + 0.35 * AuraPainter.rnd(key, 3));
            puff(s, new double[] {0.5 + Math.cos(a) * d, -0.55 + 0.10 * old + 0.5 * AuraPainter.rnd(key, 4), 4.5 + Math.sin(a) * d}, 0.32 + 0.34 * AuraPainter.rnd(key, 5) + 0.14 * full, 0xA8977F, key, old);
        }
    }

    private void puff(Escena s, double[] at, double half, int color, int key, int age) {
        if (age < 0 || age >= FxPainter.PUFF_LIFE) return;
        int[] p = new int[FxPainter.PUFF * FxPainter.PUFF];
        FxPainter.puff(p, Escena.times(color, 0xFFFFFF, s.ambient()), key, age);
        s.sheet(at, scaled(s.right, half), scaled(s.up, half), new Escena.Tex(FxPainter.PUFF, FxPainter.PUFF, p), 0xFFFFFF, 1);
    }

    private void fleck(Escena s, double[] at, double high, float left) {
        if (left <= 0) return;
        int[] p = new int[15];
        for (int i = 0; i < 15; i++) p[i] = FxPainter.fleck(i % 3, i / 3, rgb, left);
        s.sheet(at, scaled(s.right, high * 0.3), scaled(s.up, high * 0.5), new Escena.Tex(3, 5, p), 0xFFFFFF, 1);
    }

    private static void streak(Escena s, double[] a, double[] b, double wide, int rgb, double alpha) {
        double[] n = Escena.norm(Escena.cross(Escena.sub(b, a), Escena.sub(s.eye, a)));
        s.glow(new double[][] {Escena.add(a, n, wide), Escena.add(b, n, 0.01), Escena.add(b, n, -0.01), Escena.add(a, n, -wide)}, Escena.FULL, Escena.Tex.flat(0xFF000000 | rgb), 0xFFFFFF, alpha);
    }

    private static double[] scaled(double[] v, double k) { return new double[] {v[0] * k, v[1] * k, v[2] * k}; }
    private static double fallen(double floor, double t) { return t < 0 ? 0 : Math.max(floor, -RockFx.GRAVITY * t * t / 2); }

    /** La Roca sola, girándola, para ver el modelo. */
    Escena alone(int w, int h, double turn, double tilt) {
        Escena s = new Escena(w, h, place);
        s.camera(new double[] {-3.6 * Math.sin(turn) * Math.cos(tilt), 1 + 3.6 * Math.sin(tilt), 3.6 * Math.cos(turn) * Math.cos(tilt)}, new double[] {0, 1, 0}, 40);
        double[] m = Escena.mul(Escena.move(0, 1, 0), Escena.mul(Escena.turn(0, Math.PI, 0), Escena.scale(Escena.PX)));
        for (String bone : rock.pivot.keySet()) if (!bone.equals("root")) {
            float[] p = pivot(bone);
            s.model(rock, bone, Escena.mul(m, Escena.move(p[0], p[1] - 16, p[2])), AuraPainter.mix(0xD6D0C8, rgb, 0.14F), AuraPainter.mix(AuraPainter.tone(rgb, true), 0xFFFFFF, 0.25F), 0.8);
        }
        return s;
    }

    /** Uso: pieles modelos gestos salida nombre ancho alto DAY|NIGHT color carga piel cámara tiempo… Con la cámara «sola», los tiempos son grados. */
    public static void main(String[] a) throws Exception {
        Roca r = new Roca(new File(a[0]), new File(a[1]), new File(a[2]), Escena.Place.valueOf(a[7]), Integer.parseInt(a[8], 16), Double.parseDouble(a[9]), a[10]);
        int w = Integer.parseInt(a[5]) * 2, h = Integer.parseInt(a[6]) * 2;
        Camera cam = a[11].equals("cerca") ? Roca::close : a[11].equals("ojos") ? Roca::eyes : Roca::side;
        r.mine = a[11].equals("ojos");
        IntStream.range(12, a.length).parallel().forEach(i -> {
            try { double t = Double.parseDouble(a[i]);
                ImageIO.write((a[11].equals("sola") ? r.alone(w, h, Math.toRadians(t % 1000), Math.toRadians(t >= 1000 ? 60 : 14)) : r.draw(w, h, t, cam)).done(), "png", new File(a[3], "%s_%03d.png".formatted(a[4], i - 12))); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
    }
}
