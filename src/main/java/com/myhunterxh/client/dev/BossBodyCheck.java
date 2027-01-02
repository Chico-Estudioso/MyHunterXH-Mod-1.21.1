package com.myhunterxh.client.dev;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.Act;
import com.myhunterxh.entity.NenMentor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;

/**
 * Los siete jefes de Greed Island con su cuerpo, fuera de la arena y a la vez: quietos, andando, con el aviso y el golpe de uno de sus ataques, sus posturas, la segunda fase y vencidos; en una
 * pantalla; y, con los efectos en 3D apagados, con el de todos. En su combate salen en las fotos {@code jefe-*}.
 */
final class BossBodyCheck {

    /** Delante cuatro, y detrás, entre los huecos, los tres más grandes. */
    private static final String[] WHO = {"hisoka", "illumi", "pouf", "neferpitou", "razor", "uvogin", "meruem"};
    /** Un ataque de cada uno, y lo que dura su aviso. */
    private static final String[] BLOWS = {"gum_punch", "needle_fan", "scales", "pounce", "serve", "big_bang", "tail_sweep"};
    private static final int[] WINDUPS = {13, 18, 14, 13, 22, 32, 21};
    private static final int ROW = 4, WIND = 20;
    private static final List<NenMentor> HERE = new ArrayList<>();

    private BossBodyCheck() {}

    static void plan(Minecraft mc) {
        put(mc, 180, it -> it.setNoAi(true));
        still(mc, "jefes-delante");
        // Todos avisan lo mismo para la foto, aunque en el combate cada ataque tenga su tiempo: así sale también lo de estirar el gesto.
        ClientCheck.then(1, () -> each((it, i) -> it.act(new Act("wind_" + BLOWS[i], "", WINDUPS[i], WIND))));
        ClientCheck.then(WIND - 2, () -> ClientCheck.photo(mc, "jefes-avisan"));
        ClientCheck.then(2, () -> each((it, i) -> it.act(new Act("hit_" + BLOWS[i], ""))));
        ClientCheck.then(5, () -> ClientCheck.photo(mc, "jefes-golpean"));
        // Con los efectos en 3D apagados, el mismo mensaje hace el gesto de todos.
        ClientCheck.then(45, () -> NenConfig.COMMON.enable3dModels.set(false));
        ClientCheck.then(2, () -> each((it, i) -> it.act(new Act("wind_" + BLOWS[i], "wind_slam"))));
        ClientCheck.then(12, () -> ClientCheck.photo(mc, "jefes-sin-3d"));
        ClientCheck.then(1, () -> NenConfig.COMMON.enable3dModels.set(true));
        ClientCheck.then(5, () -> each((it, i) -> {
            it.act(new Act("neutral", ""));
            it.setPosture(switch (WHO[i]) {
                case "illumi" -> Posture.HIDDEN;
                case "neferpitou" -> Posture.DANCE;
                case "razor" -> Posture.RALLY;
                default -> Posture.NONE;
            });
        }));
        ClientCheck.then(20, () -> ClientCheck.photo(mc, "jefes-posturas"));
        ClientCheck.then(1, () -> each((it, i) -> {
            it.setPosture(Posture.NONE);
            it.act(new Act("phase2", ""));
        }));
        ClientCheck.then(15, () -> ClientCheck.photo(mc, "jefes-segunda-fase"));
        ClientCheck.then(30, () -> each((it, i) -> it.fall(new Act("death", ""))));
        ClientCheck.then(20, () -> ClientCheck.photo(mc, "jefes-caen"));
        ClientCheck.then(45, () -> ClientCheck.photo(mc, "jefes-vencidos"));
        put(mc, 20, it -> it.setNoAi(true));
        still(mc, "jefes-detras");
        // Andando de lado a lado: entre una foto y la siguiente, el pie que está en el suelo no se mueve del sitio.
        put(mc, -90, it -> {
            it.goalSelector.removeAllGoals(g -> true);
            it.targetSelector.removeAllGoals(g -> true); // alguno iría a por quien mira
        });
        ClientCheck.then(20, () -> each((it, i) -> it.getNavigation().moveTo(it.getX() + 12, it.getY(), it.getZ(), 1)));
        ClientCheck.then(14, () -> ClientCheck.photo(mc, "jefes-andan"));
        ClientCheck.then(3, () -> ClientCheck.photo(mc, "jefes-andan-2"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> clear()));
        ClientCheck.screen(mc, "jefes-retratos", () -> new BodyCheck.Wall(WHO, true));
        ClientCheck.screen(mc, "jefes-enteros", () -> new BodyCheck.Wall(WHO, false));
    }

    private static void still(Minecraft mc, String name) {
        ClientCheck.then(20, () -> ClientCheck.look(mc, new Vec3(0, 2.8, -0.7), new Vec3(0, 1.1, 5)));
        ClientCheck.then(10, () -> ClientCheck.photo(mc, name));
    }

    private static void put(Minecraft mc, float yaw, Consumer<NenMentor> how) {
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            clear();
            for (int i = 0; i < WHO.length; i++) {
                if (!(BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(WHO[i])).create(p.serverLevel()) instanceof NenMentor it)) continue;
                it.moveTo(p.getX() + 3.4 - i % ROW * 2.3 - i / ROW * 1.1, p.getY(), p.getZ() + 4.5 + i / ROW * 2.4, yaw, 0);
                it.yBodyRot = it.yHeadRot = yaw;
                how.accept(it);
                p.serverLevel().addFreshEntity(it);
                HERE.add(it);
            }
        }));
    }

    private static void each(ObjIntConsumer<NenMentor> what) { ClientCheck.server(p -> { for (int i = 0; i < HERE.size(); i++) what.accept(HERE.get(i), i); }); }

    private static void clear() {
        HERE.forEach(NenMentor::discard);
        HERE.clear();
    }
}
