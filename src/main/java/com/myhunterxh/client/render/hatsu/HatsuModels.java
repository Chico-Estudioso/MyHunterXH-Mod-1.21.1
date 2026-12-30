package com.myhunterxh.client.render.hatsu;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.hatsu.Space;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Los modelos del taller que mueve un Hatsu, hueso a hueso. Los lee GeckoLib de {@code geo/hatsu/} con lo demás; aquí solo se dejan sus caras en píxeles y con el pivote del
 * hueso en el cero, como las usa el ensayo.
 */
final class HatsuModels {

    private HatsuModels() {}

    /** Una cara: sus cuatro puntos, sus cuatro sitios en la textura y hacia dónde mira. */
    record Face(double[][] at, float[][] uv, double[] normal) {}

    /** @param pivots el pivote de cada hueso, en orden y sin la raíz */
    record Model(BakedGeoModel baked, Map<String, float[]> pivots, Map<String, List<Face>> faces, ResourceLocation skin, ResourceLocation light) {}

    private static final Map<String, Model> KNOWN = new HashMap<>();

    /** Null si no está. */
    static Model of(String id) {
        BakedGeoModel baked = GeckoLibCache.getBakedModels().get(MyHunterXH.id("geo/hatsu/" + id + ".geo.json"));
        Model known = KNOWN.get(id);
        if (known != null && known.baked == baked) return known;
        if (baked == null) return null;
        Model model = new Model(baked, new LinkedHashMap<>(), new HashMap<>(), MyHunterXH.id("textures/hatsu/" + id + ".png"), MyHunterXH.id("textures/hatsu/" + id + "_glowmask.png"));
        baked.topLevelBones().forEach(b -> read(b, model));
        KNOWN.put(id, model);
        return model;
    }

    private static void read(GeoBone bone, Model out) {
        if (!bone.getName().equals("root")) {
            double[] rest = Space.mul(Space.turn(bone.getRotX(), bone.getRotY(), bone.getRotZ()), Space.move(-bone.getPivotX(), -bone.getPivotY(), -bone.getPivotZ()));
            List<Face> faces = new ArrayList<>();
            for (GeoCube cube : bone.getCubes()) {
                double[] pivot = {cube.pivot().x, cube.pivot().y, cube.pivot().z}, away = {-pivot[0], -pivot[1], -pivot[2]};
                double[] m = Space.mul(rest, Space.mul(Space.mul(Space.move(pivot), Space.turn(cube.rotation().x, cube.rotation().y, cube.rotation().z)), Space.move(away)));
                for (GeoQuad quad : cube.quads()) {
                    if (quad == null) continue;
                    double[][] at = new double[4][];
                    float[][] uv = new float[4][];
                    for (int i = 0; i < 4; i++) {
                        GeoVertex v = quad.vertices()[i];
                        at[i] = Space.at(m, new double[] {v.position().x() * 16, v.position().y() * 16, v.position().z() * 16});
                        uv[i] = new float[] {v.texU(), v.texV()};
                    }
                    faces.add(new Face(at, uv, Space.norm(Space.way(m, new double[] {quad.normal().x(), quad.normal().y(), quad.normal().z()}))));
                }
            }
            out.pivots.put(bone.getName(), new float[] {bone.getPivotX(), bone.getPivotY(), bone.getPivotZ()});
            out.faces.put(bone.getName(), faces);
        }
        bone.getChildBones().forEach(b -> read(b, out));
    }
}
