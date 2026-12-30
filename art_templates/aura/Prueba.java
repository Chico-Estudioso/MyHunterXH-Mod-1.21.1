import com.myhunterxh.client.aura.AuraPainter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** Enseña el aura fuera del juego: un muñeco, un suelo y las dos láminas, con el mismo pintor que usa el mod. Ver probar.py. */
public final class Prueba {

    record Box(double[] at, double[] size, double[] pivot, double rx, double rz, int u, int v, double fat) {}
    /** Alguien en el suelo: dónde está, hacia dónde mira, su piel y su aura. */
    record Who(double x, double z, double turn, BufferedImage skin, int rgb, int seed) {}
    /** Un instante: el aura, dónde se junta, la postura, y los saltos desde que se encendió el Ren (menos de cero, sin onda ni piedras). */
    record Moment(AuraPainter.Shape shape, AuraPainter.Focus focus, double[] pose, int lit) {}
    interface Act { Moment at(int i); }
    enum Place { DAY, NIGHT, GYM }

    static final double PX = 0.9375 / 16;

    static void part(List<Box> body, double x, double y, double z, double w, double h, double d, double px, double py, double rx, double rz, int u, int v, int u2, int v2, double fat) {
        for (int k = 0; k < 2; k++) body.add(new Box(new double[] {x, y, z}, new double[] {w, h, d}, new double[] {px, py, 0}, Math.toRadians(rx), Math.toRadians(rz), k == 0 ? u : u2, k == 0 ? v : v2, k * fat));
    }

    // Una postura: cuánto se inclina la cabeza y, de cada miembro, hacia delante (en negativo) y hacia fuera. Brazo derecho, izquierdo, pierna derecha, izquierda.
    static final double[] GUARD = {8, -14, -24, -14, 24, 0, -14, 0, 14}, REST = {0, 0, -5, 0, 5, 0, -2, 0, 2}, PUNCH = {4, -62, -44, 24, 22, 18, -10, -20, 8},
            KICK = {4, 20, -34, -34, 38, -46, -58, 6, 8}, HIP = {6, 34, -18, -40, -14, 24, -8, -26, 8}, HIT = {2, -92, 6, 40, 18, 32, -4, -36, 4};

    static List<Box> body(double[] p) {
        List<Box> all = new ArrayList<>();
        part(all, -4, 24, -4, 8, 8, 8, 0, 24, p[0], 0, 0, 0, 32, 0, 0.5);
        part(all, -4, 12, -2, 8, 12, 4, 0, 12, 0, 0, 16, 16, 16, 32, 0.25);
        part(all, -8, 12, -2, 4, 12, 4, -5, 22, p[1], p[2], 40, 16, 40, 32, 0.25);
        part(all, 4, 12, -2, 4, 12, 4, 5, 22, p[3], p[4], 32, 48, 48, 48, 0.25);
        part(all, -4, 0, -2, 4, 12, 4, -2, 12, p[5], p[6], 0, 16, 0, 32, 0.25);
        part(all, 0, 0, -2, 4, 12, 4, 2, 12, p[7], p[8], 16, 48, 0, 48, 0.25);
        return all;
    }

    static double[] mix(double[] a, double[] b, double t) {
        double[] out = new double[a.length];
        t = Math.max(0, Math.min(1, t));
        for (int i = 0; i < out.length; i++) out[i] = a[i] + (b[i] - a[i]) * t;
        return out;
    }

    /** El aura en la mano derecha o en el pie derecho de esa postura. */
    static AuraPainter.Focus arm(double[] pose, double size) { return focus(-5, 22, pose[1], pose[2], -1, -9, size); }
    static AuraPainter.Focus leg(double[] pose, double size) { return focus(-2, 12, pose[5], pose[6], 0, -9.5, size); }

    static AuraPainter.Focus focus(double px, double py, double rx, double rz, double x, double y, double size) {
        double a = Math.toRadians(rx), b = Math.toRadians(rz), down = y * Math.cos(a), z = y * Math.sin(a);
        return new AuraPainter.Focus((float) (px * PX), (float) (py * PX), 0, (float) ((px + x * Math.cos(b) - down * Math.sin(b)) * PX), (float) ((py + x * Math.sin(b) + down * Math.cos(b)) * PX), (float) (z * PX), (float) size);
    }

    final int w, h;
    final Place place;
    final double[] eye, look;
    final double fov;

    Prueba(int w, int h, Place place, double[] eye, double[] look, double fov) {
        this.w = w; this.h = h; this.place = place; this.eye = eye; this.look = look; this.fov = fov;
    }

    private List<Box> doll;
    private int lit;
    private final int[] wave = new int[AuraPainter.GROUND * AuraPainter.GROUND];

    BufferedImage draw(List<Who> people, Moment now, int beat) {
        doll = body(now.pose);
        lit = now.lit;
        AuraPainter.wave(wave, people.getFirst().rgb, people.getFirst().seed, lit);
        double[] f = norm(sub(look, eye)), r = norm(cross(f, Math.abs(f[1]) > 0.999 ? new double[] {0, 0, -1} : new double[] {0, 1, 0})), up = cross(r, f);
        List<Card> cards = new ArrayList<>();
        for (Who p : people) {
            double[] mid = {p.x, 1.2, p.z}, to = sub(eye, mid);
            double flat = Math.hypot(to[0], to[2]), pitch = Math.atan2(to[1], flat);
            AuraPainter painter = new AuraPainter();
            painter.paint(now.shape, p.rgb, p.seed, beat, (float) Math.max(0, pitch), (float) Math.atan2(to[0], to[2]), now.focus == null ? new AuraPainter.Focus[0] : new AuraPainter.Focus[] {now.focus});
            double[] cr = flat < 0.02 ? r : new double[] {to[2] / flat, 0, -to[0] / flat}, away = norm(new double[] {-to[0], -to[1], -to[2]}), cu = cross(cr, away);
            double dist = Math.sqrt(dot(to, to));
            boolean fist = now.shape.height() == 0;
            cards.add(new Card(p, painter.front, cr, cu, away, Math.max(0.25, (dist - (fist ? painter.ahead + 0.4 : 1.6)) / dist)));
            cards.add(new Card(p, painter.back, cr, cu, away, (dist - (fist ? painter.ahead - 0.3 : -0.35)) / dist));
        }
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        double t = Math.tan(Math.toRadians(fov) / 2);
        IntStream.range(0, h).parallel().forEach(y -> {
            for (int x = 0; x < w; x++) {
                double sx = (2 * (x + 0.5) / w - 1) * t * w / h, sy = (1 - 2 * (y + 0.5) / h) * t;
                out.setRGB(x, y, ray(people, cards, norm(new double[] {f[0] + r[0] * sx + up[0] * sy, f[1] + r[1] * sx + up[1] * sy, f[2] + r[2] * sx + up[2] * sy})));
            }
        });
        return out;
    }

    /** Una lámina que mira a la cámara, acercada o alejada sin que cambie su tamaño a la vista. */
    record Card(Who who, int[] pixels, double[] right, double[] up, double[] away, double near) {}

    int ray(List<Who> people, List<Card> cards, double[] d) {
        double best = 1e9;
        int rgb = sky(d);
        if (d[1] < 0) {
            double t = -eye[1] / d[1];
            double x = eye[0] + d[0] * t, z = eye[2] + d[2] * t;
            if (place != Place.GYM || z > -4) {
                best = t;
                rgb = floor(x, z, people);
                int gx = (int) Math.floor((x - people.getFirst().x) * 16) + AuraPainter.GROUND / 2, gz = (int) Math.floor((z - people.getFirst().z) * 16) + AuraPainter.GROUND / 2;
                if (gx >= 0 && gz >= 0 && gx < AuraPainter.GROUND && gz < AuraPainter.GROUND) { int c = wave[gz * AuraPainter.GROUND + gx]; rgb = blend(rgb, c, (c >>> 24) / 255.0); }
            }
        }
        for (Who p : people) for (Box b : doll) {
            double[] hit = box(p, b, d, best);
            if (hit != null) { best = hit[0]; rgb = (int) hit[1]; }
        }
        if (lit >= 0) for (int k = 0; k < 14; k++) {
            float[] s = AuraPainter.stone(people.getFirst().seed, k, lit);
            if (s == null) continue;
            double in = 0, out = best;
            int axis = 1;
            double[] low = {people.getFirst().x + s[0] - s[3] / 2, s[1], people.getFirst().z + s[2] - s[3] / 2};
            for (int n = 0; n < 3; n++) {
                double lo = (low[n] - eye[n]) / d[n], hi = (low[n] + s[3] - eye[n]) / d[n];
                if (Math.min(lo, hi) > in) { in = Math.min(lo, hi); axis = n; }
                out = Math.min(out, Math.max(lo, hi));
            }
            if (in < out && in > 0) { best = in; rgb = blend(0, k % 3 == 0 ? 0x86603F : 0x8C8C8C, (axis == 1 ? 1 : axis == 2 ? 0.82 : 0.66) * (place == Place.NIGHT ? 0.5 : 1)); }
        }
        double[][] over = new double[cards.size()][];
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            // El plano pasa por los pies y se mueve hacia la cámara.
            double[] o = sub(new double[] {c.who.x, 0, c.who.z}, eye);
            for (int k = 0; k < 3; k++) o[k] *= c.near;
            double t = dot(o, c.away) / dot(d, c.away);
            if (t <= 0 || t >= best) continue;
            double[] q = {d[0] * t - o[0], d[1] * t - o[1], d[2] * t - o[2]};
            int px = (int) Math.floor(dot(q, c.right) / c.near * AuraPainter.DENSITY + AuraPainter.WIDTH / 2.0), py = (int) Math.floor(dot(q, c.up) / c.near * AuraPainter.DENSITY + AuraPainter.FEET);
            if (px < 0 || py < 0 || px >= AuraPainter.WIDTH || py >= AuraPainter.HEIGHT) continue;
            over[i] = new double[] {t, c.pixels[py * AuraPainter.WIDTH + px]};
        }
        java.util.Arrays.sort(over, (a, b) -> Double.compare(b == null ? -1 : b[0], a == null ? -1 : a[0]));
        for (double[] o : over) if (o != null) { int c = (int) o[1]; rgb = blend(rgb, c, (c >>> 24) / 255.0); }
        return rgb;
    }

    double[] box(Who p, Box b, double[] d, double limit) {
        double cs = Math.cos(-p.turn), sn = Math.sin(-p.turn), ox = eye[0] - p.x, oz = eye[2] - p.z;
        double[] o = {(ox * cs + oz * sn) / PX, eye[1] / PX, (-ox * sn + oz * cs) / PX}, v = {d[0] * cs + d[2] * sn, d[1], -d[0] * sn + d[2] * cs};
        for (int k = 0; k < 3; k++) o[k] -= b.pivot[k];
        turn(o, b); turn(v, b);
        for (int k = 0; k < 3; k++) o[k] += b.pivot[k];
        double in = -1e9, out = 1e9;
        int axis = 0;
        for (int k = 0; k < 3; k++) {
            double lo = (b.at[k] - b.fat - o[k]) / v[k], hi = (b.at[k] + b.size[k] + b.fat - o[k]) / v[k];
            if (lo > hi) { double s = lo; lo = hi; hi = s; }
            if (lo > in) { in = lo; axis = k; }
            out = Math.min(out, hi);
        }
        if (in > out || in <= 0 || in * PX >= limit) return null;
        double[] q = new double[3];
        for (int k = 0; k < 3; k++) q[k] = Math.max(0, Math.min(0.9999, (o[k] + v[k] * in - b.at[k] + b.fat) / (b.size[k] + 2 * b.fat)));
        int bw = (int) b.size[0], bh = (int) b.size[1], bd = (int) b.size[2], tu, tv;
        double light;
        if (axis == 2) { boolean fr = v[2] < 0; tu = fr ? bd + (int) (q[0] * bw) : 2 * bd + bw + (int) ((1 - q[0]) * bw * 0.9999); tv = bd + (int) ((1 - q[1]) * bh * 0.9999); light = 0.82; }
        else if (axis == 0) { boolean right = v[0] > 0; tu = right ? (int) (q[2] * bd) : bd + bw + (int) ((1 - q[2]) * bd * 0.9999); tv = bd + (int) ((1 - q[1]) * bh * 0.9999); light = 0.66; }
        else { boolean top = v[1] < 0; tu = (top ? bd : bd + bw) + (int) (q[0] * bw); tv = (int) (q[2] * bd); light = top ? 1 : 0.5; }
        int c = p.skin.getRGB(b.u + tu, b.v + tv);
        if (c >>> 24 < 128) return null;
        return new double[] {in * PX, blend(0, c, light * (place == Place.NIGHT ? 0.42 : place == Place.GYM ? 0.9 : 1))};
    }

    static void turn(double[] v, Box b) {
        double c = Math.cos(-b.rz), s = Math.sin(-b.rz), x = v[0] * c - v[1] * s, y = v[0] * s + v[1] * c;
        c = Math.cos(-b.rx); s = Math.sin(-b.rx);
        v[0] = x; v[1] = y * c - v[2] * s; v[2] = y * s + v[2] * c;
    }

    int sky(double[] d) {
        double t = Math.max(0, Math.min(1, d[1] * 1.6 + 0.1));
        return switch (place) {
            case DAY -> blend(0xBFD8FF, 0x6FA4F5, t);
            case NIGHT -> blend(0x141A2A, 0x070A14, t);
            case GYM -> { double z = (-4 - eye[2]) / d[2], x = eye[0] + d[0] * z, y = eye[1] + d[1] * z; yield blend(0x3A372B, 0x24231C, Math.floorMod((int) Math.floor(x * 0.8), 2) * 0.35 + (Math.floorMod((int) Math.floor(y * 16), 24) == 0 ? 0.5 : 0)); }
        };
    }

    int floor(double x, double z, List<Who> people) {
        int px = (int) Math.floor(x * 16), pz = (int) Math.floor(z * 16), c;
        java.util.Random rnd = new java.util.Random(px * 341873128712L + pz * 132897987541L);
        rnd.nextInt();
        double n = rnd.nextDouble();
        if (place == Place.GYM) c = blend(0xC79A4B, Math.floorMod(px, 8) == 0 ? 0x7A5524 : 0xA87C36, Math.floorMod(px, 8) == 0 ? 0.6 : n * 0.5);
        else c = blend(0x5E8E3C, 0x86B455, n);
        double shadow = 1;
        for (Who p : people) { double r = Math.hypot(x - p.x, z - p.z); if (r < 0.5) shadow = 0.72; }
        double far = Math.min(1, Math.hypot(x - eye[0], z - eye[2]) / 60);
        c = blend(0, c, shadow * (place == Place.NIGHT ? 0.22 : 0.92));
        return place == Place.GYM ? c : blend(c, place == Place.DAY ? 0xBFD8FF : 0x141A2A, far * far);
    }

    static int blend(int a, int b, double t) {
        int out = 0;
        for (int s = 16; s >= 0; s -= 8) out |= (int) Math.max(0, Math.min(255, (a >> s & 255) * (1 - t) + (b >> s & 255) * t)) << s;
        return out;
    }

    static double[] sub(double[] a, double[] b) { return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]}; }
    static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    static double[] cross(double[] a, double[] b) { return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }
    static double[] norm(double[] a) { double l = Math.sqrt(dot(a, a)); return new double[] {a[0] / l, a[1] / l, a[2] / l}; }

    static final int[] TYPES = {0xFFD700, 0x1E90FF, 0xFF2020, 0x32CD32, 0x9B30FF, 0xFF69B4};
    static final String[] FACES = {"gon", "killua", "leorio", "kurapika", "illumi", "pairo"};
    static final double[] FRONT = {0, 2.1, 7.4}, SIDE = {7.4, 2.1, 0}, TOP = {0, 8.6, 1.9};

    record Shot(String name, Prueba view, Act act, List<Who> people, int late) {
        Shot(String name, Prueba view, AuraPainter.Shape shape, List<Who> people) { this(name, view, i -> new Moment(shape, null, GUARD, -1), people, 0); }
    }


    /** Uso: pieles salida fotogramas tamaño primero escena. Escenas: ren, tecnicas, colores, reparto y tiempos. */
    public static void main(String[] args) throws Exception {
        String skins = args[0], out = args[1], scene = args[5];
        int frames = Integer.parseInt(args[2]), k = Integer.parseInt(args[3]), first = Integer.parseInt(args[4]);
        BufferedImage[] skin = new BufferedImage[FACES.length];
        for (int i = 0; i < skin.length; i++) skin[i] = ImageIO.read(new File(skins, FACES[i] + ".png"));
        List<Who> gold = List.of(new Who(0, 0, 0, skin[0], TYPES[0], 8));
        List<Shot> shots = new ArrayList<>();
        AuraPainter.Shape ren = AuraPainter.Shape.REN;
        if (scene.equals("ren")) {
            shots.add(new Shot("gym", new Prueba(634 * k, 360 * k, Place.GYM, new double[] {0, 2.05, 9.2}, new double[] {0, 1.55, 0}, 25), ren, List.of(new Who(-1.62, 0, 0, skin[1], 0xFFFFFF, 3), new Who(1.62, 0, 0, skin[0], 0xFFFFFF, 8))));
            shots.add(new Shot("front", view(420, 480, k, Place.DAY, FRONT), ren, gold));
            shots.add(new Shot("side", view(420, 480, k, Place.DAY, SIDE), ren, gold));
            shots.add(new Shot("top", new Prueba(420 * k, 480 * k, Place.DAY, TOP, new double[] {0, 0.9, 0}, 36), ren, gold));
        } else if (scene.equals("tecnicas")) {
            AuraPainter.Shape[] all = {AuraPainter.Shape.TEN, ren, AuraPainter.Shape.KEN};
            for (int i = 0; i < 3; i++) for (int j = 0; j < 4; j++) shots.add(new Shot("t" + i + j, view(300, 330, k, j < 2 ? Place.DAY : Place.NIGHT, j % 2 == 0 ? FRONT : SIDE), all[i], gold));
        } else if (scene.equals("reparto")) {
            // En la lámina, el momento en que más se junta.
            boolean still = frames == 1;
            double[] right = {-7.4, 2.1, 0};
            Act[] all = {i -> ryu(still ? 14 : i, false), i -> ryu(still ? 14 : i, true), i -> ko(still ? 5 : i)};
            for (int i = 0; i < 3; i++) for (int j = 0; j < 4; j++) shots.add(new Shot("r" + i + j, view(300, 330, k, j < 2 ? Place.DAY : Place.NIGHT, j % 2 == 0 ? FRONT : right), all[i], gold, 0));
        } else if (scene.equals("tiempos")) {
            int[][] steps = {{0, 1, 2, 4, 8, 17}, {0, 3, 5, 6, 8, 10}};
            for (int i = 0; i < 4; i++) for (int j = 0; j < (frames == 1 ? 6 : 1); j++) {
                boolean burst = i < 2;
                int at = steps[i / 2][j];
                Act act = frames == 1 ? n -> burst ? burst(at) : zetsu(at) : n -> burst ? burst(n - 7) : zetsu(n - 12);
                shots.add(new Shot("m" + i + j, new Prueba(300 * k, 360 * k, i % 2 == 0 ? Place.DAY : Place.NIGHT, new double[] {0, 2.5, 9.6}, new double[] {0, 1.95, 0}, 36), act, gold, frames == 1 ? at : 0));
            }
        } else {
            for (int i = 0; i < 2; i++) for (int j = 0; j < 6; j++) shots.add(new Shot("c" + i + j, view(300, 330, k, i == 0 ? Place.DAY : Place.NIGHT, FRONT), ren, List.of(new Who(0, 0, 0, skin[j], TYPES[j], 3 + j * 5))));
        }
        for (int i = 0; i < frames; i++) for (Shot s : shots) ImageIO.write(s.view.draw(s.people, s.act.at(i), 40 + first + i + s.late), "png", new File(out, "%s_%02d.png".formatted(s.name, i)));
    }

    /** Ryu: en guardia va repartida; al pegar corre al brazo, y al dar una patada, a la pierna. */
    static Moment ryu(int i, boolean kick) {
        int n = i % 24;
        double[] hit = kick ? KICK : PUNCH, pose = n < 7 ? GUARD : n < 10 ? mix(GUARD, hit, (n - 6) / 3.0) : n < 18 ? hit : mix(hit, GUARD, (n - 17) / 5.0);
        double there = n < 4 ? 0.3 : n < 10 ? 0.3 + 0.7 * (n - 3) / 6 : n < 18 ? 1 : 1 - 0.7 * (n - 17) / 6, size = (kick ? 0.44 : 0.40) * there;
        return new Moment(AuraPainter.Shape.RYU, kick ? leg(pose, size) : arm(pose, size), pose, -1);
    }

    /** Ko: el puño en la cadera, cargado; pega, y se gasta. */
    static Moment ko(int i) {
        double[] pose = i < 24 ? HIP : i < 26 ? mix(HIP, HIT, (i - 23) / 2.0) : HIT;
        double size = i < 27 ? 0.27 : i < 30 ? 0.27 * (30 - i) / 3 : 0;
        return new Moment(size > 0 ? AuraPainter.Shape.KO : AuraPainter.Shape.NONE, size > 0 ? arm(pose, size) : null, pose, -1);
    }

    static Moment burst(int age) {
        return new Moment(age < 0 ? AuraPainter.Shape.NONE : AuraPainter.Shape.burst(age), null, mix(REST, GUARD, (age + 1) / 2.0), age);
    }

    static Moment zetsu(int age) {
        return new Moment(age < 0 ? AuraPainter.Shape.REN : AuraPainter.Shape.gather(AuraPainter.Shape.REN, age), null, mix(GUARD, REST, (age + 1) / 7.0), -1);
    }

    static Prueba view(int w, int h, int k, Place place, double[] eye) { return new Prueba(w * k, h * k, place, eye, new double[] {0, 1.65, 0}, 36); }
}
