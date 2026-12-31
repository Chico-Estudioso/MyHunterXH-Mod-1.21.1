package com.myhunterxh.worldgen.site;

import com.myhunterxh.dimension.ShapeNoise;
import com.myhunterxh.dimension.continent.Brush.Paint;
import com.myhunterxh.worldgen.site.CalderaShape.Column;

import static com.myhunterxh.worldgen.site.SitePen.eave;
import static com.myhunterxh.worldgen.site.SitePen.of;
import static com.myhunterxh.worldgen.site.SitePen.stair;

/**
 * De qué está hecha la montaña de La Caldera, y lo que hay por ella: faroles en el sendero, el mirador y las dos bocas del túnel. La forma es de
 * {@link CalderaShape}. Sin clases de Minecraft.
 */
public final class CalderaGround {

    /** Dónde acaba una columna. Las alturas son las del plano. */
    public interface Sink {
        void set(int y, String block);

        /** Quita lo que haya desde ahí hasta {@code high} bloques más arriba. */
        void clear(int y, int high);
    }

    /** Hasta dónde llega el terreno en un punto. */
    public interface Height {
        int NOWHERE = Integer.MIN_VALUE;

        /** {@link #NOWHERE} si no se sabe todavía: ese trozo no toca ahora. */
        int at(int x, int z);
    }

    /** Capas de arriba que se cambian aunque el terreno ya estuviera. */
    private static final int SKIN = 4;
    /** Lo que se despeja encima del pueblo, por si algo había crecido ahí. */
    private static final int SKY = 47;
    /** Hasta dónde sube la hierba y desde dónde hay nieve. Dentro, el calor de la fábrica la derrite. */
    private static final int GREEN = 31, SNOW = 47, SNOW_INSIDE = 60;

    private static final Paint PATH = of("packed_mud", "gravel", "packed_mud", "gravel", "cobblestone", "gravel");
    private static final Paint LINING = of("bricks", "bricks", "bricks", "stone_bricks", "bricks", "cracked_stone_bricks");

    private CalderaGround() {}

    // ── La roca ───────────────────────────────────────────────────────────────

    /** Pinta una columna. {@code ground}: el último bloque del terreno que había, contado desde el suelo del pueblo. */
    public static void draw(CalderaShape shape, int x, int z, int ground, Sink out) {
        double r = Math.hypot(x, z);
        if (r > CalderaShape.REACH) return;
        Column c = shape.column(x, z, ground);
        boolean rail = x >= -1 && x <= 1 && z > CalderaShape.VALLEY && z <= CalderaShape.REACH - 6;
        boolean same = c.top == ground && !c.path && !c.valley && c.hollow == 0 && c.water <= c.bed && r > CalderaShape.VALLEY + 30;
        for (int y = ground; y > c.top; y--) out.set(y, SitePen.AIR);
        if (c.valley) out.clear(Math.max(c.top, ground) + 1, SKY);
        if (!same) {
            for (int y = Math.min(ground, c.top) - SKIN + 1; y <= c.top; y++) out.set(y, c.top - y < SKIN ? skin(c, x, y, z, r) : rock(x, y, z, r));
            if (c.path && c.step) out.set(c.top + 1, SitePen.chance(x, 1, z) < 0.6 ? "cobblestone_slab" : "andesite_slab");
        }
        hollow(shape, c, x, z, out);
        for (int y = c.bed; y <= c.water && c.water > c.bed; y++) out.set(y, y == c.bed ? "gravel" : "water");
        if (c.falls) for (int y = 1; y <= shape.fall(); y++) out.set(y, "water[level=8]");
        if (rail) rail(shape, x, z, out);
    }

    /** Lo que se ve: hierba abajo, pedregal, roca pelada donde es pared, y nieve arriba. */
    private static String skin(Column c, int x, int y, int z, double r) {
        if (c.path) return PATH.at(x, y, z);
        if (c.valley) return "stone";
        double rough = ShapeNoise.fbm(x / 13.0, z / 13.0, 2, 77) * 9, luck = SitePen.chance(x, y, z);
        boolean inside = r < 80, first = y == c.top;
        double snow = (inside ? SNOW_INSIDE : SNOW) + rough;
        if (y > snow && (c.slope < 2.2 || luck < 0.3 + (y - snow) * 0.03)) return "snow_block";
        if (c.slope > 1.9) return rock(x, y, z, r);
        double green = GREEN + rough;
        if (y < green && (c.slope < 1.5 || luck < 0.6)) return first ? luck < 0.05 && !inside ? "coarse_dirt" : "grass_block" : "dirt";
        if (y < green + 14 && luck < 0.5 && c.slope < 1.4) return first && luck < 0.2 ? "grass_block" : "coarse_dirt";
        return luck < 0.35 ? "gravel" : luck < 0.6 ? "cobblestone" : rock(x, y, z, r);
    }

    /** En vetas inclinadas. Por dentro es más oscura: es la chimenea de un volcán muy viejo. */
    private static String rock(int x, int y, int z, double r) {
        double band = Math.sin(y * 0.42 + x * 0.06 + ShapeNoise.fbm(x / 21.0, z / 21.0, 2, 31) * 5), luck = SitePen.chance(z, y, x);
        if (r < 80) return luck < 0.08 ? "basalt" : band > 0.45 ? "tuff" : band > -0.2 ? "cobbled_deepslate" : band > -0.75 ? "deepslate" : "stone";
        return luck < 0.06 ? "cobblestone" : band > 0.55 ? "andesite" : band > -0.6 ? "stone" : luck < 0.6 ? "tuff" : "stone";
    }

    // ── Por dentro ────────────────────────────────────────────────────────────

    private static void hollow(CalderaShape shape, Column c, int x, int z, Sink out) {
        if (c.hollow == 0 || c.roof <= c.floor) return;
        if (c.hollow == 'w') {
            boolean rib = Math.floorMod(z, 8) == 0;
            for (int y = c.floor; y <= c.roof; y++) out.set(y, rib ? "polished_deepslate" : y == c.floor + 1 ? "deepslate_bricks" : LINING.at(x, y, z));
            return;
        }
        for (int y = c.floor + 1; y < c.roof; y++) out.set(y, SitePen.AIR);
        if (c.hollow != 't') {
            if (c.water <= c.bed) out.set(c.floor, SitePen.chance(x, 4, z) < 0.45 ? "gravel" : SitePen.chance(x, 6, z) < 0.3 ? "mossy_cobblestone" : "tuff");
            return;
        }
        out.set(c.floor, Math.abs(x) == 2 ? "cobbled_deepslate" : "gravel");
        out.set(c.roof, Math.floorMod(z, 8) == 0 ? "polished_deepslate" : LINING.at(x, c.roof, z));
        if (Math.abs(x) == 2) out.set(c.roof - 1, eave("brick_stairs", x < 0 ? "west" : "east"));
        if (x == 0 && Math.floorMod(z, 8) == 0) out.set(c.roof - 1, "lantern[hanging=true]");
    }

    private static void rail(CalderaShape shape, int x, int z, Sink out) {
        int f = shape.tunnelFloor(z);
        out.set(f, Math.floorMod(z, 2) == 0 ? "spruce_planks" : "gravel");
        if (x != 0) return;
        if (z == CalderaShape.REACH - 6) out.set(f + 1, "polished_blackstone");
        else out.set(f + 1, "rail[shape=" + (shape.tunnelFloor(z + 1) > f ? "ascending_south" : shape.tunnelFloor(z - 1) > f ? "ascending_north" : "north_south") + "]");
    }

    // ── Lo que hay por ella ───────────────────────────────────────────────────

    /** Faroles, el mirador y la boca de fuera. Se dibuja entero en cada trozo; quien lo recibe se queda con lo suyo. */
    public static void furnish(CalderaShape shape, SitePen p, Height ground) {
        for (int side = 0; side < 2; side++) for (int i = 0; i <= 11; i++) {
            int[] at = shape.trail(side == 0, (i + 0.3) / 12);
            double r = Math.hypot(at[0], at[2]), out = (r + (side == 0 ? 3 : -3)) / r;
            lamp(p, (int) Math.round(at[0] * out), (int) Math.round(at[2] * out), ground);
        }
        portal(p, shape.portal(), shape.tunnelFloor(shape.portal()));
        lookout(shape, p);
    }

    private static void lamp(SitePen p, int x, int z, Height ground) {
        int y = ground.at(x, z);
        if (y == Height.NOWHERE) return;
        p.set(x, y, z, "cobblestone");
        p.set(x, y + 1, z, "cobblestone_wall");
        p.set(x, y + 2, z, "spruce_fence");
        p.set(x, y + 3, z, "lantern");
    }

    /** La boca de fuera, con el sello gastado. */
    private static void portal(SitePen p, int z, int floor) {
        for (int x = -5; x <= 5; x++) for (int y = 0; y <= 9; y++) {
            int wide = Math.abs(x);
            if (wide <= 2 && y <= 5) {
                if (wide == 2 && y == 5) p.set(x, floor + y, z + 1, eave("polished_deepslate_stairs", x < 0 ? "west" : "east"));
                continue;
            }
            if (wide + Math.max(0, y - 6) > 6) continue;
            boolean frame = wide == 3 && y <= 6 || y == 6 && wide <= 3;
            for (int d = 0; d <= 1; d++) p.set(x, floor + y, z + d, frame ? "polished_deepslate" : y == 0 ? "deepslate_bricks" : LINING.at(x, y, d));
        }
        p.box(-1, floor + 7, z + 1, 1, floor + 9, z + 1, (x, y, d) -> x == 0 && y == floor + 8 ? "raw_gold_block" : "waxed_weathered_copper");
        for (int x = -4; x <= 4; x += 8) p.set(x, floor + 4, z + 2, "lantern[hanging=true]");
        p.set(-4, floor + 5, z + 2, "polished_deepslate");
        p.set(4, floor + 5, z + 2, "polished_deepslate");
    }

    /** Arriba del sendero: de un lado, el camino que has hecho; del otro, el pueblo entero. */
    private static void lookout(CalderaShape shape, SitePen p) {
        int[] at = shape.lookout();
        int cx = at[0], y = at[1], cz = at[2];
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            double r = Math.hypot(x, z);
            if (r > 4.3) continue;
            boolean path = shape.column(cx + x, cz + z, 0).path;
            p.box(cx + x, y - 5, cz + z, cx + x, y - 1, cz + z, "stone_bricks");
            p.set(cx + x, y, cz + z, path ? "polished_andesite" : SitePen.chance(x, y, z) < 0.3 ? "mossy_stone_bricks" : "stone_bricks");
            p.clear(cx + x, y + 1, cz + z, cx + x, y + 5, cz + z);
            if (r > 3.4 && !path) p.set(cx + x, y + 1, cz + z, "stone_brick_wall");
        }
        // Un banco que mira al pueblo y una lumbre.
        double far = Math.hypot(cx, cz);
        int dx = (int) Math.round(cx / far * 2.4), dz = (int) Math.round(cz / far * 2.4);
        String look = Math.abs(cx) > Math.abs(cz) ? cx > 0 ? "east" : "west" : cz > 0 ? "south" : "north";
        boolean along = look.equals("east") || look.equals("west");
        for (int i = 0; i <= 1; i++) p.set(cx + dx + (along ? 0 : i), y + 1, cz + dz + (along ? i : 0), stair("spruce_stairs", look));
        p.set(cx - dz, y + 1, cz + dx, "campfire");
        p.set(cx + dz, y + 1, cz - dx, "barrel[facing=up]");
        p.set(cx + dz, y + 2, cz - dx, "lantern");
    }
}
