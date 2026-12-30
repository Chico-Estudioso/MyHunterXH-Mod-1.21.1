package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.Map;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Roca del Jajanken. Cargar: el aura del cuerpo se va entera al puño, y las losas llegan de una en una y encajan a tirones. Lanzar: sale estirada, con el dorso arriba. Golpear: se aplasta, se para
 * un instante y revienta con el suelo. Desaparecer: los trozos caen, botan y vuelven a ser aura.
 */
public final class RockFx extends HatsuFx {

    static final String MODEL = "jajanken_rock";
    /** Cuándo sale del puño, cuándo llega y cuándo se rompe, en segundos desde que se suelta. */
    public static final float LEAVE = 0.07F, HIT = 0.15F, BREAK = 0.29F;
    /** Los trozos vuelven a ser aura entre estos dos momentos. */
    public static final float FADE = 0.85F, GONE = 1.35F;
    /** El radio del puño entero, en bloques, sin contar los picos. */
    public static final float RADIUS = 0.82F;
    /** En primera persona se ve a esta parte de su tamaño, para no tapar la mira. */
    static final double SMALL = 0.36;
    /** Toda alrededor de la Roca, y casi sin velo por delante para que se vea la piedra. En primera persona, con puntas cortas: no se come la pantalla. */
    static final AuraPainter.Shape AROUND = new AuraPainter.Shape(0, 0, 0.62F, 1, 0, 0, 0, 0), NEAR = new AuraPainter.Shape(0, 0, 0.30F, 1, 0, 0, 0, 0);

    @Override public double ends(Cast c) { return 1.9; }
    @Override public boolean turns() { return true; }
    @Override public double hands() { return 0.74; }
    @Override public double shock(Cast c) { return c.struck == null || c.t < HIT ? 0 : (0.45 + 0.55 * c.charge) * Math.max(0, 1 - (c.t - HIT) / 0.5); }
    @Override public java.util.List<Cue> cues() { return CUES; }

    /** Cada tirón de la carga, el puñetazo, el choque y el suelo que se rompe. */
    private static final java.util.List<Cue> CUES = java.util.List.of(
            new Cue(When.CHARGE, 0.31, "block.deepslate.place", 0.9F, 0.8F), new Cue(When.CHARGE, 0.63, "block.deepslate.place", 1.0F, 0.65F), new Cue(When.CHARGE, 0.97, "block.deepslate.break", 1.1F, 0.5F),
            new Cue(When.LOOSE, LEAVE, "entity.player.attack.sweep", 0.8F, 0.6F), new Cue(When.HIT, HIT, "entity.player.attack.crit", 1.0F, 0.5F),
            new Cue(When.HIT, BREAK, "entity.generic.explode", 0.9F, 0.8F), new Cue(When.LOOSE, BREAK, "block.deepslate.break", 1.2F, 0.7F));

    @Override public void draw(Stage s, Cast c) {
        float size = size(c.charge, c.over), jolt = c.t < 0 ? jolt(c.charge, c.over) : 0, r = RADIUS * size;
        double reach = 9 + 19 * (size - 0.46), full = c.charge;
        double[] arm = c.body[2], held = mul(mul(arm, move(-1, reach, 0)), new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0}), fist = at(arm, new double[] {-1, reach, 0});
        boolean air = c.struck == null; // no hay nadie delante: sale, se para y se cae a trozos
        double[] goal = air ? new double[] {2.4 * c.aim[0], 1.3 + 2.4 * c.aim[1], 2.4 * c.aim[2]}
                : new double[] {c.target[0], c.struck[1] + c.tall + Math.min(0, c.target[1] - c.struck[1]), c.target[2] - (c.wide - 0.05) - 0.55 * RADIUS * size};
        if (c.mine) {
            held = inView(s, c, size, jolt);
            fist = new double[] {held[3], held[7], held[11]};
        }
        int tint = AuraPainter.mix(0xD6D0C8, c.rgb, 0.14F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.25F + 0.45F * jolt);
        s.held(c.mine && c.t < LEAVE);
        if (c.since >= 0 && c.t < BREAK) fist = whole(s, c, held, fist, goal, size, jolt, tint, shine);
        else if (c.t >= BREAK && c.t < GONE) broken(s, c, goal, size, tint, shine);

        if (c.mine && c.since >= 0 && c.t < LEAVE) around(s, c, fist, (r + 0.30 + 0.10 * jolt) * Math.min(1, c.charge / 0.12F), r);
        if (c.since >= 0 && c.t < 0) {
            Pieces.gather(s, c, fist, (float) (c.mine ? r * SMALL : r), c.mine ? SMALL : 1);
            s.held(false);
            Pieces.stones(s, c);
            if (c.charge > 0.3) Pieces.cracks(s, c, 0, 0, 4.5, 3, Math.min(1, 0.25F + 0.85F * (c.charge - 0.3F) / 0.7F), c.charge >= 1 ? 0.8F : 0, 0.95);
            if (jolt > 0) Pieces.ring(s, c.feet, 9, 0.7, 0.9, 0.34, 0x9A8C78, (int) (size * 100), 1 - jolt);
        }
        if (c.t >= LEAVE && c.t < BREAK + 0.10) {
            double[] from = c.mine ? add(add(add(s.eye(), s.right(), 0.2 * c.side), s.up(), -0.4), s.ahead(), 1.2) : at(arm, new double[] {-1, 9, 0});
            Pieces.trail(s, c, from, c.t < BREAK ? fist : goal, r * 1.25, (float) Math.min(1, (BREAK + 0.10 - c.t) / 0.16));
        }
        if (c.t < HIT || air) return;

        // El golpe: el fogonazo del choque y otro al reventar, las grietas, una onda por el suelo y otra de pie, y el cráter.
        double strong = 0.45 + 0.55 * full, broke = c.t - BREAK;
        Pieces.flash(s, c, goal, 1.5 * strong, 1.1, 1, c.t - HIT);
        Pieces.flash(s, c, goal, 2.5 * strong, 1.1, 51, broke);
        int open = c.crater > 0 ? c.crater : 3;
        if (c.spot != null) Pieces.cracks(s, c, c.spot[0], c.spot[2], Math.min(20, 2 * open), 0, (float) Math.min(1, (c.t - HIT) / 0.16), (float) Math.max(0, 1 - Math.max(0, broke - 0.1) / 0.6), 1 - smooth((c.t - 0.75) / 0.6));
        if (broke < 0) return;
        double far = open / 4.0;
        if (c.spot != null) Pieces.wave(s, c, new double[] {c.struck[0], s.floor(c.spot[0], c.spot[2]) + 0.25, c.struck[2]}, new double[] {4.5 * far, 0, 0}, new double[] {0, 0, 4.5 * far}, broke, 1);
        Pieces.wave(s, c, goal, new double[] {3.4 * strong, 0, 0}, new double[] {0, 3.4 * strong, 0}, broke, 0.9);
        if (c.spot != null && c.crater > 0) Pieces.crater(s, c, broke, full);
        else if (c.spot != null) Pieces.dust(s, c, c.spot, open, 24, 0xA8977F, broke, full);
    }

    /** Entera: en el puño, por el aire o aplastada contra quien la recibe. */
    private double[] whole(Stage s, Cast c, double[] m, double[] fist, double[] goal, float size, float jolt, int tint, int shine) {
        float t = (float) c.t, st = stretch(t), seen = t < 0 ? c.charge : Math.max(c.charge, 0.32F);
        if (t >= LEAVE) {
            double shake = t > HIT ? 0.05 : 0;
            fist = lerp(fist, goal, flight(t));
            m = mul(move(fist[0] + shake * Math.sin(c.t * 200), fist[1] + shake * Math.cos(c.t * 170), fist[2]), mul(turn(0, Math.PI, 0), scale(PX * (c.mine ? SMALL + (1 - SMALL) * flight(t) : 1))));
        }
        double wide = size * Math.pow(st, -0.5), swell = t > HIT ? 1 + 0.10 * (t - HIT) / (BREAK - HIT) : 1;
        m = mul(m, scale(wide, wide, size * st));
        float glow = t < 0 ? 0.35F + 0.45F * c.charge + 0.4F * jolt : 1;
        for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            float[] p = b.getValue();
            Slab k = held(b.getKey(), p, seen, c.over >= 0 && t < 0 ? c.over : t >= HIT ? 0 : -1, (float) c.since);
            if (k != null) s.bone(MODEL, b.getKey(), mul(m, mul(move(p[0] * swell + k.x, (p[1] - 16) * swell + k.y, p[2] * swell + k.z), mul(turn(k.rx, k.ry, k.rz), scale(k.size)))), tint, shine, Math.min(1, glow));
        }
        return fist;
    }

    private void broken(Stage s, Cast c, double[] goal, float size, int tint, int shine) {
        for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            String bone = b.getKey();
            if (bone.equals("core") || when(bone) > Math.max(c.charge, 0.32)) continue;
            float[] p = b.getValue(), v = fling(bone, p, c.seed);
            float k = (0.75F + 0.25F * size) * (c.struck == null ? 0.3F : 1);
            Pieces.shard(s, c, MODEL, bone, new double[] {goal[0] - p[0] * PX * size, goal[1] + (p[1] - 16) * PX * size, goal[2] - p[2] * PX * size}, new float[] {-v[0] * k, v[1] * k, -v[2] * k}, size, (float) (c.t - BREAK), left(bone, c.seed, (float) c.t), tint, shine);
        }
    }

    /** En primera persona: el brazo sale de abajo a la derecha y al soltar va derecho a la mira. La Roca coge su tamaño de verdad por el camino. */
    private double[] inView(Stage s, Cast c, float size, float jolt) {
        double t = c.t, wind = smooth(c.since / 0.35), go = t < 0 ? 0 : 1 - Math.pow(1 - Math.min(1, t / 0.08), 3), back = smooth((t - 0.34) / 0.4), shake = c.over >= 0 && t < 0 ? 0.008 : 0;
        double[] v = lerp(new double[] {0.60 * c.side, -1.15 + 0.42 * wind + 0.10 * c.charge - 0.03 * jolt, 1.15 - 0.1 * c.charge}, new double[] {0.22 * c.side, -0.34, 1.45}, go);
        v = add(v, new double[] {shake * Math.sin(t * 190), shake * Math.cos(t * 160) - 1.2 * back, 0}, 1);
        double[] at = add(add(add(s.eye(), s.right(), v[0]), s.up(), v[1]), s.ahead(), v[2]);
        double[] way = norm(add(add(s.ahead(), s.right(), -0.42 * c.side * (1 - go)), s.up(), 0.30 * (1 - go))), x = norm(cross(way, add(s.up(), s.right(), 0.25 * c.side * (1 - go)))), own = axes(x, cross(x, way), way, at);
        // El brazo, con la mano dentro de la Roca.
        if (c.since < 0 || back < 1) s.arm(mul(mul(own, scale(PX * 0.62)), mul(new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0}, move(c.side, -9 - 9 * size, 0))));
        return mul(own, scale(PX * SMALL));
    }

    /** El aura alrededor de la Roca en la propia mano: el mismo dibujo que por fuera, puesto delante y detrás de ella. */
    private void around(Stage s, Cast c, double[] at, double size, double r) {
        double k = SMALL / AuraPainter.DENSITY, wide = Pieces.notch(size, 32), up = (AuraPainter.HEIGHT / 2.0 - AuraPainter.FEET) * k - 1.6 * SMALL;
        for (int n = 0; n < 2; n++) {
            boolean back = n == 0;
            s.sheet(add(add(at, s.up(), up), s.ahead(), (back ? 1 : -1) * r * SMALL), scaled(s.right(), AuraPainter.WIDTH / 2.0 * k), scaled(s.up(), -AuraPainter.HEIGHT / 2.0 * k),
                    new Print(java.util.List.of(back ? "behind" : "around", c.rgb, c.seed, c.beat, wide), AuraPainter.WIDTH, AuraPainter.HEIGHT, p -> {
                        AuraPainter a = new AuraPainter();
                        a.paint(NEAR, c.rgb, c.seed, c.beat, 0, 0, new AuraPainter.Focus(0, 1.6F, 0, 0, 1.6F, 0, (float) wide));
                        System.arraycopy(back ? a.back : a.front, 0, p, 0, p.length);
                    }), 0xFFFFFF, 1);
        }
    }

    /** Se va entera al puño, sale con la Roca y vuelve poco a poco. */
    @Override public Look aura(Cast c) {
        if (c.since < 0) return new Look(c.feet, c.stance, 0);
        if (c.t >= LEAVE) return c.t <= 0.75 ? null : new Look(c.feet, AuraPainter.Shape.mix(AuraPainter.Shape.NONE, c.stance, (float) ((c.t - 0.75) / 0.4)), 0);
        float size = size(c.charge, c.over), jolt = c.t < 0 ? jolt(c.charge, c.over) : 0, r = RADIUS * size, k = Math.min(1, c.charge / 0.85F);
        double out = Math.min(1, c.charge / 0.12F) * (r + 0.24 + 0.10 * jolt);
        double[] hand = {-1, 9 + 19 * (size - 0.46), 0};
        if (k < 1) return new Look(c.feet, new AuraPainter.Shape(3.45F - 1.35F * k, 1 - 0.1F * k, 1 - 0.75F * k, 1, 0.35F, 1 - 0.7F * k, 0, 0), r, c.focus(c.body[2], hand, out));
        // Sin aura en el cuerpo, el dibujo se centra en la Roca: si no, se sale por un lado.
        double[] fist = at(c.body[2], hand);
        float high = (float) (fist[1] - c.feet[1]);
        return new Look(new double[] {fist[0], c.feet[1], fist[2]}, AROUND, r, new AuraPainter.Focus(0, high, 0, 0, high, 0, (float) (out + 0.10)));
    }

    // ── Cómo se mueve ────────────────────────────────────────────────────────

    /** Una losa: lo que se aparta de su sitio, en píxeles del modelo, lo que gira de más, en radianes, y su tamaño. */
    private record Slab(float x, float y, float z, float rx, float ry, float rz, float size) {}

    /** Con qué carga llega cada losa. Primero el puño, luego la muñeca y el antebrazo, y los picos al final. */
    private static float when(String bone) {
        int k = Math.max(0, bone.charAt(bone.length() - 1) - '1');
        return switch (bone.replaceAll("_\\d$", "")) {
            case "core" -> -1.0F;
            case "finger" -> 0.02F + 0.03F * k;
            case "back" -> 0.08F + 0.03F * k;
            case "side_right" -> 0.10F;
            case "side_left" -> 0.13F;
            case "thumb" -> 0.15F;
            case "palm" -> 0.16F + 0.02F * k;
            case "wrist" -> 0.34F + 0.015F * k;
            case "arm" -> 0.52F + 0.02F * k;
            case "spike" -> 0.68F + 0.03F * k;
            default -> 0.84F + 0.02F * k;
        };
    }

    /** El tamaño, de 0,46 recién nacida a 1. Crece a tirones: a un tercio, a dos tercios y al llenarse. {@code full}: segundos que lleva llena. */
    public static float size(float charge, float full) {
        float c = charge + Math.max(0, full) / 2;
        return 0.46F + 0.15F * jump(c, 0.31F) + 0.17F * jump(c, 0.63F) + 0.22F * jump(c, 0.97F);
    }

    /** El último tirón, de 1 a 0: cuánto acaba de crecer. */
    private static float jolt(float charge, float full) {
        float c = charge + Math.max(0, full) / 2, last = 0;
        for (float at : new float[] {0.31F, 0.63F, 0.97F}) if (c >= at) last = Math.max(last, 1 - (c - at) / 0.12F);
        return Math.max(0, last);
    }

    private static float jump(float c, float at) {
        float t = Math.max(0, Math.min(1, (c - at) / 0.07F)), u = t - 1;
        return 1 + 2.9F * u * u * u + 1.9F * u * u;
    }

    /** Una losa mientras la Roca está entera. Llega girando desde fuera y encaja de golpe; con la carga llena, tiembla. {@code time}, en segundos. */
    private static Slab held(String bone, float[] pivot, float charge, float full, float time) {
        float in = Math.min(1, (charge - when(bone)) / 0.10F);
        if (in <= 0) return null;
        if (bone.equals("core")) return new Slab(0, 0, 0, 0, 0, 0, Math.min(1, Math.max(0, charge) / 0.16F));
        int key = bone.hashCode();
        float left = (1 - in) * (1 - in), far = 30 * left, shake = full >= 0 ? 0.35F : 0;
        float dx = pivot[0], dy = pivot[1] - 16, dz = pivot[2], l = Math.max(0.01F, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        int beat = (int) (time * 24);
        if (bone.startsWith("orbit")) { // da vueltas alrededor del antebrazo
            float a = time * 2.6F, c = (float) Math.cos(a), s = (float) Math.sin(a);
            return new Slab(dx * c - dy * s - dx + dx / l * far, dx * s + dy * c - dy + dy / l * far, 0, a, a * 1.3F, 0, Math.min(1, in * 3));
        }
        return new Slab(dx / l * far + shake * (AuraPainter.rnd(key, beat) - 0.5F), dy / l * far + shake * (AuraPainter.rnd(key + 1, beat) - 0.5F), dz / l * far + shake * (AuraPainter.rnd(key + 2, beat) - 0.5F),
                left * 5 * (AuraPainter.rnd(key, 5) - 0.5F), left * 6 * (AuraPainter.rnd(key, 6) - 0.5F), left * 5 * (AuraPainter.rnd(key, 7) - 0.5F), Math.min(1, in * 3));
    }

    /** Por dónde va entre la mano, 0, y el golpe, 1. */
    private static float flight(float seconds) {
        float t = Math.max(0, Math.min(1, (seconds - LEAVE) / (HIT - LEAVE)));
        return t * t;
    }

    /** Lo que se estira hacia delante: larga en el aire, aplastada al dar y otra vez en su sitio. */
    private static float stretch(float seconds) {
        if (seconds < LEAVE) return 1;
        if (seconds < HIT) return 1.35F;
        float t = Math.min(1, (seconds - HIT) / (BREAK - HIT));
        return 0.74F + 0.26F * t;
    }

    /** Cómo sale despedida una losa al romperse: hacia fuera, hacia arriba y un poco adelante. En bloques por segundo y en los ejes del modelo. */
    private static float[] fling(String bone, float[] pivot, int seed) {
        int key = bone.hashCode() * 31 + seed;
        float dx = pivot[0], dy = pivot[1] - 16, dz = pivot[2] * 0.6F, l = Math.max(1, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), v = 4.2F + 4.0F * AuraPainter.rnd(key, 1);
        return new float[] {dx / l * v, dy / l * v + 3.2F + 3.0F * AuraPainter.rnd(key, 2), dz / l * v - 1.2F};
    }

    /** Lo que queda de un trozo cuando empieza a volver a ser aura, de 1 a 0. */
    private static float left(String bone, int seed, float seconds) {
        float from = FADE + 0.28F * AuraPainter.rnd(bone.hashCode() + seed, 8);
        return Math.max(0, Math.min(1, 1 - (seconds - from) / (GONE - FADE - 0.28F)));
    }
}
