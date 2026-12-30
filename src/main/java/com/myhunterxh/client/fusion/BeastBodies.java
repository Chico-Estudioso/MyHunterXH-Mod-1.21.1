package com.myhunterxh.client.fusion;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.pose.PoseClip;
import com.myhunterxh.client.render.Pixels;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.fusion.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.GeckoLibCache;

import java.io.InputStream;
import java.io.Reader;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Los cuerpos hechos en Blockbench de cada pareja: la bestia ({@code <id>}) y las piezas que te salen fundido ({@code <id>_fusion}). La que
 * todavía no tenga los suyos se queda como antes, sin que haya que apuntarlo en ningún sitio.
 */
public final class BeastBodies {

    /** Cómo se coloca el cuerpo del jugador mientras se funde: los seis huesos suyos que hay en {@code fuse}. */
    private static final Map<Pair, PoseClip> FUSE = new EnumMap<>(Pair.class);
    /** Las texturas que ya están pintadas a color: esas no se tiñen. */
    private static final Set<String> PAINTED = new HashSet<>();

    private BeastBodies() {}

    static String pieces(Pair pair) { return pair.id + "_fusion"; }

    public static ResourceLocation model(String id) { return MyHunterXH.id("geo/entity/" + id + ".geo.json"); }
    public static ResourceLocation animation(String id) { return MyHunterXH.id("animations/entity/" + id + ".animation.json"); }
    public static ResourceLocation texture(String id) { return MyHunterXH.id("textures/entity/" + id + ".png"); }

    /** ¿Hay modelo, y están encendidos los efectos en 3D? */
    public static boolean has(String id) { return NenConfig.COMMON.enable3dModels.get() && GeckoLibCache.getBakedModels().containsKey(model(id)); }

    public static boolean has(@Nullable Pair pair) { return pair != null && has(pair.id); }

    /** Con qué se tiñe: el aura de quien la lleva, un poco lavada para que no se coma las luces. Pintada a color, con nada. */
    public static int tint(String id, int aura) { return PAINTED.contains(id) ? 0xFFFFFFFF : FastColor.ARGB32.lerp(0.4F, 0xFF000000 | aura, 0xFFFFFFFF); }

    @Nullable
    static PoseClip fuse(Pair pair) { return FUSE.get(pair); }

    public static void reload(ResourceManager resources) {
        FUSE.clear();
        PAINTED.clear();
        for (Pair pair : Pair.values()) {
            look(resources, pair.id);
            look(resources, pieces(pair));
            Optional<Resource> file = resources.getResource(animation(pieces(pair)));
            if (file.isEmpty()) continue;
            try (Reader in = file.get().openAsReader()) {
                JsonObject fuse = JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("animations").getAsJsonObject("fuse");
                // En el modelo, el tronco gira por la cadera y arrastra cabeza y brazos: eso aquí es la cintura.
                JsonObject bones = fuse.getAsJsonObject("bones");
                if (bones.has("body")) bones.add("waist", bones.remove("body"));
                JsonObject all = new JsonObject(), only = new JsonObject();
                only.add("fuse", fuse);
                all.add("animations", only);
                FUSE.put(pair, PoseClip.parseAll(all).get("fuse"));
            } catch (Exception e) {
                MyHunterXH.LOGGER.error("No se puede leer la animación de fundirse de {}", pair.id, e);
            }
        }
    }

    /** ¿Tiene color, o sigue en grises? Con que lo tenga una parte pequeña, está pintada. */
    private static void look(ResourceManager resources, String id) {
        Optional<Resource> file = resources.getResource(texture(id));
        if (file.isEmpty()) return;
        try (InputStream in = file.get().open(); NativeImage image = NativeImage.read(in)) {
            int seen = 0, colored = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int c = Pixels.get(image, x, y), r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
                    if (c >>> 24 < 128) continue;
                    seen++;
                    if (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) > 24) colored++;
                }
            }
            if (colored * 20 > seen) PAINTED.add(id);
        } catch (Exception e) {
            MyHunterXH.LOGGER.error("No se puede mirar la textura de {}", id, e);
        }
    }
}
