import com.google.gson.*;
import com.myhunterxh.client.hatsu.Space;
import com.myhunterxh.client.pose.PoseClip;

import java.io.*;
import java.nio.file.Files;
import java.util.*;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Una criatura del taller con sus animaciones, para ensayar los Hatsus que sacan alguna. En el juego la dibuja su entidad; aquí, esto, con los mismos huesos y los mismos fotogramas.
 */
final class Bicho {

    private final Escena.Modelo model;
    private final Map<String, String> parent = new LinkedHashMap<>();
    private final JsonObject clips;
    /** Dónde ha quedado cada hueso la última vez, de sus píxeles a su sitio. */
    final ThreadLocal<Map<String, double[]>> placed = ThreadLocal.withInitial(HashMap::new); // de cada foto la suya: se dibujan varias a la vez

    Bicho(File dir, String id) throws IOException {
        model = new Escena.Modelo(dir, id);
        JsonObject o = JsonParser.parseString(Files.readString(new File(dir, id + ".json").toPath())).getAsJsonObject();
        for (JsonElement e : o.getAsJsonArray("bones")) {
            JsonObject b = e.getAsJsonObject();
            parent.put(b.get("name").getAsString(), b.get("parent").isJsonNull() ? null : b.get("parent").getAsString());
        }
        clips = o.getAsJsonObject("animations");
    }

    /** @param m de sus píxeles, con el cero en sus pies, al sitio */
    void draw(Escena s, double[] m, String clip, double t, int tint, int shine, double glow) {
        JsonObject anim = clips.getAsJsonObject(clip), bones = anim.getAsJsonObject("bones");
        double l = anim.get("length").getAsDouble(), at = anim.has("loop") && "true".equals(anim.get("loop").getAsString()) ? t - Math.floor(t / l) * l : Math.min(t, l);
        Map<String, double[]> full = new HashMap<>();
        parent.forEach((name, of) -> { // cada uno, después del que lo lleva
            JsonObject b = bones.has(name) ? bones.getAsJsonObject(name) : new JsonObject();
            double[] p = model.pivot.get(name), r = model.rest.get(name), turn = track(b, "rotation", at, 0), off = track(b, "position", at, 0), big = track(b, "scale", at, 1);
            double[] own = mul(mul(move(p[0] + off[0], p[1] + off[1], p[2] + off[2]), turn(Math.toRadians(r[0] + turn[0]), Math.toRadians(r[1] + turn[1]), Math.toRadians(r[2] + turn[2]))), mul(scale(big[0], big[1], big[2]), move(-p[0], -p[1], -p[2])));
            full.put(name, mul(of == null ? m : full.get(of), own));
            placed.get().put(name, full.get(name));
            if (Math.abs(big[0] * big[1] * big[2]) > 1e-6) s.faces(model, name, full.get(name), tint, shine, glow);
        });
    }

    /** Una pista en un momento: [[segundo, [x, y, z], curva con la que llega]…]. «smooth», la de Blockbench, que pasa suave por todos. */
    private static double[] track(JsonObject bone, String what, double t, double none) {
        if (!bone.has(what)) return new double[] {none, none, none};
        JsonArray keys = bone.getAsJsonArray(what);
        int k = 0, last = keys.size() - 1;
        while (k < last && when(keys, k + 1) <= t) k++;
        double[] a = value(keys, k);
        if (k == last || t <= when(keys, k)) return a;
        double[] b = value(keys, k + 1), out = new double[3];
        double u = clamp((t - when(keys, k)) / (when(keys, k + 1) - when(keys, k)));
        String ease = curve(keys, k + 1);
        boolean soft = ease.equals("smooth") || curve(keys, k).equals("smooth");
        double[] before = value(keys, Math.max(0, k - 1)), after = value(keys, Math.min(last, k + 2));
        if (!soft) u = PoseClip.ease(ease, (float) u);
        for (int i = 0; i < 3; i++) out[i] = !soft ? a[i] + (b[i] - a[i]) * u
                : 0.5 * (2 * a[i] + (b[i] - before[i]) * u + (2 * before[i] - 5 * a[i] + 4 * b[i] - after[i]) * u * u + (3 * a[i] - before[i] - 3 * b[i] + after[i]) * u * u * u);
        return out;
    }

    private static double when(JsonArray keys, int k) { return keys.get(k).getAsJsonArray().get(0).getAsDouble(); }
    private static String curve(JsonArray keys, int k) { JsonArray a = keys.get(k).getAsJsonArray(); return a.size() > 2 && !a.get(2).isJsonNull() ? a.get(2).getAsString() : "linear"; }
    private static double[] value(JsonArray keys, int k) { JsonArray v = keys.get(k).getAsJsonArray().get(1).getAsJsonArray(); return new double[] {v.get(0).getAsDouble(), v.get(1).getAsDouble(), v.get(2).getAsDouble()}; }
}
