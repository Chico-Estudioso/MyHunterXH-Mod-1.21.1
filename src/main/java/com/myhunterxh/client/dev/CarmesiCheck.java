package com.myhunterxh.client.dev;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.NpcFeat;
import com.myhunterxh.entity.WorldNpcEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Los seis Guardianes, los dos rasos y los cinco del Corazón Carmesí con su cuerpo: quietos, andando, con cada gesto suyo en lo mejor, y cayendo. */
final class CarmesiCheck {

    /** Delante, los rasos y dos Guardianes; detrás, los otros cuatro. */
    private static final String[] PLAIN = {"carmesi_purpura", "porpora_titiritero", "porpora_conjurador", "carmesi_verdugo", "porpora_centinela", "porpora_alquimista", "porpora_espectro", "porpora_vidente"};
    private static final String[] NAMED = {"carmesi_corazon", "carmesi_arteria", "carmesi_vena", "carmesi_sangrador", "forzado"};
    private static final String[] EVERYONE = {"porpora_centinela", "porpora_alquimista", "porpora_espectro", "porpora_conjurador", "porpora_titiritero", "porpora_vidente",
            "carmesi_purpura", "carmesi_verdugo", "carmesi_corazon", "carmesi_arteria", "carmesi_vena", "carmesi_sangrador", "forzado"};
    private static final List<WorldNpcEntity> HERE = new ArrayList<>();

    private CarmesiCheck() {}

    static void plan(Minecraft mc) {
        // Los de una línea: las animaciones de todos, con las suyas.
        put(mc, PLAIN, 4, 180, true);
        ClientCheck.then(30, () -> ClientCheck.photo(mc, "guardianes-delante"));
        gestures(mc, "guardianes-pega", all("attack"), same(3));
        gestures(mc, "guardianes-lanza", all("cast"), same(10));
        ClientCheck.then(1, () -> ClientCheck.server(p -> HERE.forEach(it -> it.setPosture(Posture.KNEEL))));
        ClientCheck.then(14, () -> ClientCheck.photo(mc, "guardianes-de-rodillas"));
        walk(mc, PLAIN, 4, "guardianes-anda");

        // Los cinco con nombre.
        put(mc, NAMED, 5, 180, true);
        ClientCheck.then(30, () -> ClientCheck.photo(mc, "carmesi-delante"));
        gestures(mc, "carmesi-gestos-1", new String[] {NpcFeat.ROOTS_WARN.clip, "cast", NpcFeat.CHARGE.clip, NpcFeat.BROKEN.clip, NpcFeat.BURST.clip}, new int[] {24, 10, 22, 5, 16});
        gestures(mc, "carmesi-gestos-2", new String[] {NpcFeat.TALISMAN.clip, NpcFeat.LIGHTS.clip, NpcFeat.DASH.clip, NpcFeat.ALONE.clip, "attack"}, new int[] {21, 12, 4, 23, 3});
        gestures(mc, "carmesi-raices", new String[] {NpcFeat.ROOTS.clip, "attack", "attack", "attack", "cast"}, new int[] {6, 3, 3, 3, 10});
        ClientCheck.then(1, () -> NenConfig.COMMON.enable3dModels.set(false));
        ClientCheck.then(6, () -> ClientCheck.photo(mc, "carmesi-sin-3d"));
        ClientCheck.then(1, () -> NenConfig.COMMON.enable3dModels.set(true));
        walk(mc, NAMED, 5, "carmesi-anda");
        // Vencidos: cayendo, y ya de rodillas.
        put(mc, NAMED, 5, 180, true);
        ClientCheck.then(20, () -> ClientCheck.server(p -> HERE.forEach(it -> {
            it.kill();
            it.setPosture(Posture.FALLEN); // la Arteria de la calle deja cuerpo que despiezar, y cae como todos; la de la subasta, así
        })));
        ClientCheck.then(50, () -> ClientCheck.photo(mc, "carmesi-caen"));
        ClientCheck.then(62, () -> ClientCheck.photo(mc, "carmesi-de-rodillas"));

        // El Corazón, tres veces: con los nodos abiertos, antes de clavarse el talismán y con ellos cerrados.
        String[] heart = {NAMED[0], NAMED[0], NAMED[0]};
        put(mc, heart, 3, 180, true);
        ClientCheck.then(1, () -> ClientCheck.server(p -> nodes()));
        ClientCheck.then(30, () -> ClientCheck.photo(mc, "carmesi-corazon-nodos"));
        walk(mc, heart, 3, "carmesi-corazon-nodos-anda");
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            clear();
            p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(20)).forEach(ItemEntity::discard);
        }));
        ClientCheck.screen(mc, "carmesi-retratos", () -> new BodyCheck.Wall(EVERYONE, true));
        ClientCheck.screen(mc, "carmesi-enteros", () -> new BodyCheck.Wall(EVERYONE, false));
    }

    private static String[] all(String clip) {
        String[] out = new String[PLAIN.length];
        Arrays.fill(out, clip);
        return out;
    }

    private static int[] same(int at) {
        int[] out = new int[PLAIN.length];
        Arrays.fill(out, at);
        return out;
    }

    private static void nodes() {
        if (HERE.size() != 3) return;
        HERE.get(0).setPosture(Posture.OPEN);
        HERE.get(2).setPosture(Posture.SHUT);
    }

    /** Cada uno con su gesto, empezado cuando toca para que en la foto estén todos en lo mejor del suyo: el tick que dice {@code best}. */
    private static void gestures(Minecraft mc, String name, String[] clips, int[] best) {
        int longest = Arrays.stream(best).max().orElse(0);
        for (int i = longest; i >= 0; i--) {
            int left = i;
            ClientCheck.then(i == longest ? 30 : 1, () -> ClientCheck.server(p -> {
                for (int k = 0; k < HERE.size() && k < clips.length; k++) if (best[k] == left) HERE.get(k).triggerAnim(clips[k]);
            }));
        }
        ClientCheck.then(3, () -> ClientCheck.photo(mc, name));
        ClientCheck.then(20, () -> { });
    }

    /** Andando de lado: entre una foto y la siguiente, el pie que está en el suelo no se mueve del sitio. */
    private static void walk(Minecraft mc, String[] who, int row, String name) {
        put(mc, who, row, -90, false);
        ClientCheck.then(20, () -> ClientCheck.server(p -> {
            nodes();
            HERE.forEach(it -> it.getNavigation().moveTo(it.getX() + 12, it.getY(), it.getZ(), 1));
        }));
        ClientCheck.then(14, () -> ClientCheck.photo(mc, name));
        ClientCheck.then(3, () -> ClientCheck.photo(mc, name + "-2"));
    }

    /** En filas de {@code row}: la de atrás, entre los huecos. Y la cámara delante. */
    private static void put(Minecraft mc, String[] who, int row, float yaw, boolean still) {
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            clear();
            for (int i = 0; i < who.length; i++) {
                if (!(BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(who[i])).create(p.serverLevel()) instanceof WorldNpcEntity it)) continue;
                it.moveTo(p.getX() + (row - 1) * 1.1 - i % row * 2.2 - i / row * 1.1, p.getY(), p.getZ() + 4.5 + i / row * 2.4, yaw, 0);
                it.yBodyRot = it.yHeadRot = yaw;
                it.setNoAi(still);
                it.goalSelector.removeAllGoals(g -> true); // que nadie vaya a por quien hace la foto
                it.targetSelector.removeAllGoals(g -> true);
                p.serverLevel().addFreshEntity(it);
                HERE.add(it);
            }
        }));
        ClientCheck.then(1, () -> ClientCheck.look(mc, new Vec3(0, 2.6, -1.5), new Vec3(0, 1.1, 5)));
    }

    private static void clear() {
        HERE.forEach(WorldNpcEntity::discard);
        HERE.clear();
    }
}
