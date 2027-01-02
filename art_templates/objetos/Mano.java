import com.google.gson.*;
import com.myhunterxh.client.pose.*;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.IntStream;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Enseña un objeto tal como lo coloca Minecraft 1.21.1: en la mano por tus ojos, en la mano de otro, en un marco y suelto, girando. Lee el modelo que se va a usar en el juego. El escenario y la gente son
 * los de los Hatsus (Escena).
 */
public final class Mano {

    private record Face(double[][] at, double[][] uv, Escena.Tex[] film, double[] normal, boolean clear) {}
    private record Element(double[] turn, boolean lit, List<Face> faces) {}

    private final List<Element> elements = new ArrayList<>();
    private final JsonObject display;

    Mano(File model, File art) throws Exception {
        JsonObject json = JsonParser.parseString(Files.readString(model.toPath())).getAsJsonObject();
        display = json.getAsJsonObject("display");
        Map<String, Escena.Tex[]> films = new HashMap<>();
        for (var e : json.getAsJsonObject("textures").entrySet()) {
            Escena.Tex sheet = Escena.Tex.read(new File(art, e.getValue().getAsString().replaceAll(".*/", "") + ".png"));
            int many = sheet.h() / sheet.w();
            films.put("#" + e.getKey(), IntStream.range(0, many).mapToObj(k -> new Escena.Tex(sheet.w(), sheet.w(), Arrays.copyOfRange(sheet.p(), k * sheet.w() * sheet.w(), (k + 1) * sheet.w() * sheet.w()))).toArray(Escena.Tex[]::new));
        }
        for (JsonElement el : json.getAsJsonArray("elements")) {
            JsonObject e = el.getAsJsonObject();
            double[] a = three(e.get("from")), b = three(e.get("to")), turn = scale(1);
            if (e.has("rotation")) {
                JsonObject r = e.getAsJsonObject("rotation");
                double k = Math.toRadians(r.get("angle").getAsDouble());
                double[] o = three(r.get("origin"));
                turn = mul(mul(move(o), switch (r.get("axis").getAsString()) { case "x" -> x(k); case "y" -> y(k); default -> z(k); }), move(-o[0], -o[1], -o[2]));
            }
            List<Face> faces = new ArrayList<>();
            for (var f : e.getAsJsonObject("faces").entrySet()) {
                JsonObject face = f.getValue().getAsJsonObject();
                JsonArray uv = face.getAsJsonArray("uv");
                double u0 = uv.get(0).getAsDouble() / 16, v0 = uv.get(1).getAsDouble() / 16, u1 = uv.get(2).getAsDouble() / 16, v1 = uv.get(3).getAsDouble() / 16;
                // Vista desde fuera: arriba a la izquierda, arriba a la derecha, abajo a la derecha, abajo a la izquierda.
                double[][] at = switch (f.getKey()) {
                    case "south" -> new double[][] {{a[0], b[1], b[2]}, {b[0], b[1], b[2]}, {b[0], a[1], b[2]}, {a[0], a[1], b[2]}};
                    case "north" -> new double[][] {{b[0], b[1], a[2]}, {a[0], b[1], a[2]}, {a[0], a[1], a[2]}, {b[0], a[1], a[2]}};
                    case "east" -> new double[][] {{b[0], b[1], b[2]}, {b[0], b[1], a[2]}, {b[0], a[1], a[2]}, {b[0], a[1], b[2]}};
                    case "west" -> new double[][] {{a[0], b[1], a[2]}, {a[0], b[1], b[2]}, {a[0], a[1], b[2]}, {a[0], a[1], a[2]}};
                    case "up" -> new double[][] {{a[0], b[1], a[2]}, {b[0], b[1], a[2]}, {b[0], b[1], b[2]}, {a[0], b[1], b[2]}};
                    default -> new double[][] {{a[0], a[1], b[2]}, {b[0], a[1], b[2]}, {b[0], a[1], a[2]}, {a[0], a[1], a[2]}};
                };
                double[] n = switch (f.getKey()) { case "south" -> new double[] {0, 0, 1}; case "north" -> new double[] {0, 0, -1}; case "east" -> new double[] {1, 0, 0}; case "west" -> new double[] {-1, 0, 0}; case "up" -> new double[] {0, 1, 0}; default -> new double[] {0, -1, 0}; };
                Escena.Tex[] film = films.get(face.get("texture").getAsString());
                boolean clear = Arrays.stream(film).anyMatch(t -> { for (int y = (int) (v0 * t.h()); y < v1 * t.h(); y++) for (int x = (int) (u0 * t.w()); x < u1 * t.w(); x++) { int alpha = t.p()[y * t.w() + x] >>> 24; if (alpha > 8 && alpha < 250) return true; } return false; });
                faces.add(new Face(at, new double[][] {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}}, film, n, clear));
            }
            elements.add(new Element(turn, e.has("neoforge_data"), faces));
        }
    }

    private static double[] three(JsonElement a) { JsonArray j = a.getAsJsonArray(); return new double[] {j.get(0).getAsDouble(), j.get(1).getAsDouble(), j.get(2).getAsDouble()}; }
    private static double[] x(double k) { double c = Math.cos(k), s = Math.sin(k); return new double[] {1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0}; }
    private static double[] y(double k) { double c = Math.cos(k), s = Math.sin(k); return new double[] {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0}; }
    private static double[] z(double k) { double c = Math.cos(k), s = Math.sin(k); return new double[] {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0}; }

    /** Lo de la pestaña Display, como lo aplica Minecraft, y el modelo centrado. */
    private double[] put(double[] base, String slot) {
        double[] m = base;
        if (slot != null && display.has(slot)) {
            JsonObject d = display.getAsJsonObject(slot);
            double[] r = d.has("rotation") ? three(d.get("rotation")) : new double[3], t = d.has("translation") ? three(d.get("translation")) : new double[3], s = d.has("scale") ? three(d.get("scale")) : new double[] {1, 1, 1};
            m = mul(m, mul(move(t[0] / 16, t[1] / 16, t[2] / 16), mul(mul(mul(x(Math.toRadians(r[0])), y(Math.toRadians(r[1]))), z(Math.toRadians(r[2]))), scale(s[0], s[1], s[2]))));
        }
        return mul(m, mul(move(-0.5, -0.5, -0.5), scale(1 / 16.0)));
    }

    private void draw(Escena s, double[] base, String slot, double t) {
        double[] m = put(base, slot);
        for (Element e : elements) {
            double[] own = mul(m, e.turn);
            for (Face f : e.faces) {
                double[][] at = new double[4][];
                for (int i = 0; i < 4; i++) at[i] = at(own, f.at[i]);
                double[] n = norm(way(own, f.normal));
                if (dot(n, sub(at[0], s.eye())) > 0) continue; // de espaldas no se pinta, como en el juego
                Escena.Tex tex = f.film[(int) (t * f.film.length) % f.film.length];
                double light = e.lit ? Math.min(1, s.lit(n) / s.ambient()) : s.lit(n);
                if (f.clear) s.glow(at, f.uv, tex, 0xFFFFFF, 1);
                else s.solid(at, f.uv, tex, 0xFFFFFF, light);
            }
        }
    }

    /** De dónde a dónde llega, en unidades del modelo. */
    private double[][] bounds() {
        double[][] b = {{1e9, 1e9, 1e9}, {-1e9, -1e9, -1e9}};
        for (Element e : elements) for (Face f : e.faces) for (double[] p : f.at) { double[] q = at(e.turn, p); for (int k = 0; k < 3; k++) { b[0][k] = Math.min(b[0][k], q[k]); b[1][k] = Math.max(b[1][k], q[k]); } }
        return b;
    }

    private static double[] view(Escena s) { return axes(s.right(), s.up(), s.ahead(), s.eye()); }

    /** Uso: repositorio, carpeta de los modelos, la de sus texturas, salida, ancho, alto, y después tandas de tres: id vista tiempo. Vistas: ojos, noche, otro, marco, y un número: los grados a los que se ve suelto. Con «@alto x veces» detrás, de cerca. */
    public static void main(String[] a) throws Exception {
        File repo = new File(a[0]), from = new File(a[1]), art = new File(a[2]), out = new File(a[3]);
        int w = Integer.parseInt(a[4]) * 2, h = Integer.parseInt(a[5]) * 2;
        Escena.Tex skin = Escena.Tex.read(new File(repo, "src/main/resources/assets/myhunterxh/textures/entity/gon.png"));
        out.mkdirs();
        IntStream.range(0, (a.length - 6) / 3).parallel().forEach(i -> {
            String id = a[6 + 3 * i], how = a[7 + 3 * i];
            double t = Double.parseDouble(a[8 + 3 * i]);
            try {
                Mano it = new Mano(new File(from, id + ".json"), art);
                Escena s = new Escena(w, h, how.equals("noche") ? Escena.Place.NIGHT : Escena.Place.DAY);
                Escena.Ground flat = (x, z) -> 0;
                switch (how) {
                    case "ojos", "noche" -> {
                        s.camera(new double[] {0, 1.62, 0}, new double[] {0, 1.55, 4}, 70);
                        s.ground(flat, 0, 6, 14);
                        double[] m = view(s);
                        it.draw(s, mul(m, move(0.56, -0.52, -0.72)), "firstperson_righthand", t);
                        double[] mid = add(s.eye(), s.ahead(), 1); // la mira
                        for (double[] arm : new double[][] {s.right(), s.up()}) {
                            double[] side = arm == s.right() ? s.up() : s.right();
                            s.glow(new double[][] {add(add(mid, arm, -0.022), side, -0.003), add(add(mid, arm, 0.022), side, -0.003), add(add(mid, arm, 0.022), side, 0.003), add(add(mid, arm, -0.022), side, 0.003)}, Escena.FULL, Escena.Tex.flat(0xFFFFFFFF), 0xFFFFFF, 1);
                        }
                    }
                    case "otro" -> {
                        double[][] size = it.bounds();
                        double back = Math.max(1, (size[1][1] - size[0][1]) / 20), ahead = 0.35 * (back - 1); // lo grande, desde más lejos
                        s.camera(new double[] {-0.28 - 1.47 * back, 1.02 + 0.73 * back, 0.22 + 1.68 * back + ahead}, new double[] {-0.28, 1.02, 0.22 + ahead}, 34);
                        s.ground(flat, 0, 0, 10);
                        s.shadow(flat, 0, 0, 0.5);
                        float[][] parts = Escena.stand();
                        parts[2][3] = (float) -Math.PI / 10; // el brazo, como lo levanta quien lleva algo
                        double[][] body = Escena.placed(parts, 0, 0, 0, 0);
                        s.person(body, skin, 0xFFFFFF);
                        it.draw(s, mul(mul(mul(mul(body[2], scale(16)), x(-Math.PI / 2)), y(Math.PI)), move(1 / 16.0, 0.125, -0.625)), "thirdperson_righthand", t);
                    }
                    case "marco" -> {
                        s.camera(new double[] {-0.75, 1.75, 1.35}, new double[] {0, 1.5, 0}, 42);
                        Escena.Tex plank = Escena.noise(0x9C7A4A, 0xA98654, 0x8A6A3E, 5), back = Escena.noise(0xB9A27A, 0xC2AB84, 0xAE9870, 6);
                        for (int x = -2; x < 2; x++) for (int y = 0; y < 3; y++) s.solid(new double[][] {{x, y + 1, 0}, {x + 1, y + 1, 0}, {x + 1, y, 0}, {x, y, 0}}, Escena.FULL, plank, 0xFFFFFF, 0.8);
                        double r = 0.375;
                        s.solid(new double[][] {{-r, 1.5 + r, 0.03}, {r, 1.5 + r, 0.03}, {r, 1.5 - r, 0.03}, {-r, 1.5 - r, 0.03}}, Escena.FULL, back, 0x8A6240, 0.75);
                        it.draw(s, mul(mul(move(0, 1.5, 0.0625), y(Math.PI)), scale(0.5)), "fixed", t);
                    }
                    default -> {
                        String[] near = how.split("@"); // «20@4x3»: a 20 grados, de cerca: lo que está a 4 unidades de alto, tres veces más grande
                        double turn = Math.toRadians(Double.parseDouble(near[0])), tilt = Math.toRadians(18), far = 2.85;
                        s.camera(new double[] {far * Math.sin(turn) * Math.cos(tilt), far * Math.sin(tilt), far * Math.cos(turn) * Math.cos(tilt)}, new double[] {0, 0, 0}, 27);
                        double[][] box = it.bounds();
                        double over = Math.max(1, Math.max(box[1][1] - box[0][1], Math.hypot(box[1][0] - box[0][0], box[1][2] - box[0][2])) / 17); // lo que no cabe en un bloque se ve entero: centrado y más lejos
                        if (near.length > 1) {
                            String[] v = near[1].split("x");
                            it.draw(s, mul(scale(Double.parseDouble(v[1]) / over), move(0.5 - (box[0][0] + box[1][0]) / 32, -Double.parseDouble(v[0]) / 16, 0.5 - (box[0][2] + box[1][2]) / 32)), null, t);
                        } else if (over > 1.6) { // lo largo, tumbado: si no, se queda en un palito
                            double[] mid = {(box[0][0] + box[1][0]) / 32 - 0.5, (box[0][1] + box[1][1]) / 32 - 0.5, (box[0][2] + box[1][2]) / 32 - 0.5};
                            it.draw(s, mul(mul(mul(mul(y(turn), z(Math.toRadians(-52))), y(-turn)), scale(1.62 / over)), move(-mid[0], -mid[1], -mid[2])), null, t);
                        } else it.draw(s, over == 1 ? scale(1) : mul(scale(1 / over), move(0.5 - (box[0][0] + box[1][0]) / 32, 0.5 - (box[0][1] + box[1][1]) / 32, 0.5 - (box[0][2] + box[1][2]) / 32)), null, t);
                    }
                }
                ImageIO.write(s.done(), "png", new File(out, "%s_%s_%03d.png".formatted(id, how, i)));
            } catch (Exception e) { throw new RuntimeException(id + " " + how, e); }
        });
    }
}
