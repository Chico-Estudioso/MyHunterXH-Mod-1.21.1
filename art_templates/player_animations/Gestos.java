import com.google.gson.*;
import com.myhunterxh.client.pose.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.IntStream;
import java.util.zip.ZipFile;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Los gestos del jugador, dibujados fuera del juego: los mueve {@code PoseRig}, que es quien los mueve en él, y el arma va en la mano por donde la pone Minecraft. Lo llama ensenar.py.
 * Uso: repositorio, jar de texturas, salida y, después, de ocho en ocho: nombre ancho alto giro inclinación piel arma fotos. Cada foto, separada de la siguiente por «;», es capa+capa+…@alto, y una capa,
 * archivo:animación:segundos. Las piernas y la raíz las pone la última capa que las tenga.
 */
public final class Gestos {

    private static final double TALL = 1.0;
    private static Map<String, Map<String, PoseClip>> clips = new HashMap<>();
    private static ZipFile jar;

    public static void main(String[] a) throws Exception {
        File repo = new File(a[0]), out = new File(a[2]), assets = new File(repo, "src/main/resources/assets/myhunterxh");
        jar = new ZipFile(a[1]);
        for (File f : Objects.requireNonNull(new File(assets, "player_animations").listFiles()))
            clips.put(f.getName().replace(".animation.json", ""), PoseClip.parseAll(JsonParser.parseString(Files.readString(f.toPath())).getAsJsonObject()));
        for (int n = 3; n < a.length; n += 8) {
            String name = a[n], item = a[n + 6];
            int w = Integer.parseInt(a[n + 1]) * 2, h = Integer.parseInt(a[n + 2]) * 2;
            double turn = Math.toRadians(Double.parseDouble(a[n + 3])), tilt = Math.toRadians(Double.parseDouble(a[n + 4]));
            Escena.Tex skin = Escena.Tex.read(new File(assets, "textures/entity/" + a[n + 5] + ".png"));
            double[][] arm = held(item);
            Escena.Tex look = arm == null ? null : icon(item);
            String[] shots = a[n + 7].split(";");
            IntStream.range(0, shots.length).parallel().forEach(i -> {
                try { ImageIO.write(draw(w, h, turn, tilt, skin, item, arm, look, shots[i]), "png", new File(out, "%s_%03d.png".formatted(name, i))); }
                catch (Exception e) { throw new RuntimeException(e); }
            });
        }
    }

    private static BufferedImage draw(int w, int h, double turn, double tilt, Escena.Tex skin, String item, double[][] arm, Escena.Tex look, String shot) {
        String[] cut = shot.split("@");
        double lift = Double.parseDouble(cut[1]), far = arm == null ? 5.2 : 5.9, ahead = arm == null ? 0 : 0.4; // con un arma, sitio para ella
        Escena s = new Escena(w, h, Escena.Place.DAY);
        double mid = TALL + lift * 0.8;
        s.camera(new double[] {-far * Math.sin(turn) * Math.cos(tilt), mid + far * Math.sin(tilt), ahead + far * Math.cos(turn) * Math.cos(tilt)}, new double[] {0, mid - 0.08, ahead}, 33);
        s.ground = (x, z) -> 0;
        s.ground(s.ground, 0, 0, 6);
        s.shadow(s.ground, 0, 0, 0.5);
        float[][] parts = Escena.stand();
        String[] layers = cut[0].split("\\+");
        Pose[] poses = new Pose[layers.length];
        int legs = -1;
        for (int i = 0; i < layers.length; i++) {
            String[] l = layers[i].split(":");
            PoseClip clip = clips.get(l[0]).get(l[1]);
            if (clip == null) throw new IllegalArgumentException("No está " + layers[i]);
            poses[i] = clip.sample(Float.parseFloat(l[2]));
            if (poses[i].weight(PoseBone.RIGHT_LEG) > 0) legs = i;
        }
        for (int i = 0; i < poses.length; i++) PoseRig.solve(parts, poses[i], 1, i == legs || legs < 0 ? 1 : 0, 0);
        double[][] body = Escena.placed(parts, 0, lift, 0, 0);
        s.person(body, skin, 0xFFFFFF);
        if (arm != null) for (double[] box : arm) s.block(mul(body[2], box), color(look, item, box), 0xFFFFFF);
        return s.done();
    }

    // ── El arma en la mano: ItemInHandLayer y el «display» de su modelo ──

    private static double[] deg(double x, double y, double z) { double k = Math.PI / 180; return mul(mul(turn(x * k, 0, 0), turn(0, y * k, 0)), turn(0, 0, z * k)); }
    private static double[] shown(double[] r, double[] t, double k) {
        double[] hand = mul(mul(scale(16), mul(turn(-Math.PI / 2, 0, 0), turn(0, Math.PI, 0))), move(1 / 16.0, 0.125, -0.625));
        return mul(mul(mul(hand, move(t[0] / 16, t[1] / 16, t[2] / 16)), deg(r[0], r[1], r[2])), mul(scale(k), move(-0.5, -0.5, -0.5)));
    }

    /** Los cubos del arma en el espacio del brazo derecho, en píxeles. La última fila de cada uno guarda de qué píxel sale. */
    private static double[][] held(String item) throws Exception {
        if (item.equals("-")) return null;
        if (item.equals("trident")) {
            double[] m = mul(shown(new double[] {0, 60, 0}, new double[] {11, 17, -2}, 1), scale(1 / 16.0, -1 / 16.0, -1 / 16.0));
            double[][] boxes = {{-0.5, 2, -0.5, 1, 25, 1}, {-1.5, 0, -0.5, 3, 2, 1}, {-2.5, -3, -0.5, 1, 4, 1}, {-0.5, -4, -0.5, 1, 4, 1}, {1.5, -3, -0.5, 1, 4, 1}};
            return Arrays.stream(boxes).map(b -> mul(m, mul(move(b[0] + b[3] / 2, b[1] + b[4] / 2, b[2] + b[5] / 2), scale(b[3] / 2, b[4] / 2, b[5] / 2)))).toArray(double[][]::new);
        }
        double[] m = item.startsWith("bow") ? shown(new double[] {-80, 260, -40}, new double[] {-1, -2, 2.5}, 0.9)
                : item.equals("mace") ? shown(new double[] {0, -90, 55}, new double[] {0, 4, 1}, 1) : shown(new double[] {0, -90, 55}, new double[] {0, 4, 0.5}, 0.85);
        Escena.Tex t = icon(item);
        List<double[]> out = new ArrayList<>();
        for (int i = 0; i < 256; i++) if (t.p()[i] >>> 24 > 100) {
            double[] box = mul(m, mul(move((i % 16 + 0.5) / 16, 1 - (i / 16 + 0.5) / 16, 0.5), scale(1 / 32.0)));
            out.add(Arrays.copyOf(box, 13));
            out.get(out.size() - 1)[12] = i;
        }
        return out.toArray(double[][]::new);
    }

    private static Escena.Tex icon(String item) throws Exception {
        if (item.equals("trident")) return Escena.Tex.flat(0xFF4E8A80);
        BufferedImage i = ImageIO.read(jar.getInputStream(jar.getEntry("assets/minecraft/textures/item/" + item + ".png")));
        return new Escena.Tex(16, 16, i.getRGB(0, 0, 16, 16, null, 0, 16));
    }

    private static Escena.Tex color(Escena.Tex look, String item, double[] box) { return box.length < 13 ? look : Escena.Tex.flat(look.p()[(int) box[12]]); }
}
