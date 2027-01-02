package com.myhunterxh.client.dev;

import com.myhunterxh.client.screen.NenScreen;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.Citizen;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.system.HeavensArena;
import com.myhunterxh.plot.Cast;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

/** Los doce de la serie, los enemigos nuevos, los instructores que llegaron después y la gente de las tramas, también en sus otras versiones, con su cuerpo: de frente, de espaldas, andando, pegando y lanzando; en una pantalla; y, con los efectos en 3D apagados, con el de siempre. Y quien solo tiene skin, quieto: también las veinte caras de los cazadores furtivos, la gente corriente, los quince del Coliseo, las que trajo el tercer lote y las que dan variedad a quien sale varias veces. */
final class BodyCheck {

    private static final String[] WHO = {"gon", "killua", "kurapika", "leorio", "netero", "biscuit", "silva", "ging", "morel", "shizuku", "kortopi", "pairo"};
    /** Con el Primero, que flota. */
    private static final String[] FOES = {"despierta_contigo", "perseguidor_nen", "tirador_nen", "veterano_mafia", "escudo_nen", "el_primero"};
    private static final String[] PLOTS = {"personaje#vesna", "personaje#abel", "personaje#hugo", "personaje#dalia", "personaje#osvaldo", "personaje#lazaro", "personaje#ala_huesped",
            "personaje#ala_mayor"};
    /** Los instructores que llegaron después. Komonrra, con skin y el cuerpo de todos. */
    private static final String[] TEACHERS = {"machi", "kalluto", "melody", "nobunaga", "komonrra", "kuin_lila", "porporoncho_sharp", "quilate", "virsical", "ronoban", "sosta", "infernal"};
    /** Cada persona, al lado de sus otras versiones. */
    private static final String[] VERSIONS = {"personaje#vesna", "personaje#vesna_joven", "personaje#abel", "personaje#abel_joven", "personaje#hugo", "personaje#hugo_joven",
            "personaje#dalia", "personaje#dalia_cara", "personaje#osvaldo", "personaje#osvaldo_hoy", "personaje#osvaldo_gafas"};
    /** Con la skin del autor y el cuerpo de un jugador: los tres mercaderes y los dos caníbales. */
    private static final String[] SKINS = {"comerciante_ambulante", "mercader_tematico", "mercado_negro", "personaje#boca_vecino", "personaje#boca_vecina"};
    /** Las del tercer lote: quienes compartían cara… */
    private static final String[] OWN = {"cazador_renegado", "delincuente_nen", "cazador_elite", "cazador_novel", "guardia_mafia", "examiner", "comerciante_ambulante#carretero", "mercado_negro#subastador"};
    /** …y la gente de las tramas que ya no la lleva hecha por un programa. */
    private static final String[] SECONDARY = Stream.of(Cast.ALDANA, Cast.IMPRESOR, Cast.PELL, Cast.OSCOS, Cast.HAZE, Cast.BRUNO, Cast.BLAS, Cast.BENITO, Cast.ROEN, Cast.MERK, Cast.TESTIGO,
            Cast.MATON, Cast.SEGUNDA, Cast.NORA, Cast.ELVIRA, Cast.FERMIN, Cast.CLARA, Cast.JULIO, Cast.BALTASAR, Cast.OVIDIO, Cast.GUARDIA, Cast.FUNCIONARIO, Cast.LADRON, Cast.DUENO)
            .map(Cast::actor).toArray(String[]::new);
    /** Las veinte de los cazadores furtivos, en dos tandas: novatos y veteranos, y élite y mandos. */
    private static final String[] POACHERS = {"furtivo_novato#0", "furtivo_novato#1", "furtivo_novato#2", "furtivo_novato#3", "furtivo_novato#4",
            "furtivo_trampero#0", "furtivo_trampero#1", "furtivo_trampero#2", "furtivo_rastreador#0", "furtivo_rastreador#1"};
    private static final String[] POACHER_CHIEFS = {"furtivo_tirador#0", "furtivo_medico#0", "furtivo_duelista#0", "furtivo_duelista#1",
            "furtivo_mando#0", "furtivo_mando#1", "furtivo_mando#2", "furtivo_mando#3", "furtivo_mando#4", "furtivo_mando#5"};
    /** La gente corriente, cada oficio con su skin: los vecinos, quien vigila, los de mala vida y el naipe. Los de La Caldera salen en su foto, {@code caldera-gente}, y el carretero y el subastador, en la suya. */
    private static final String[] CITIZENS = Arrays.stream(Citizen.values()).filter(c -> !c.isSteam() && !c.isMore() && c != Citizen.CARRETERO && c != Citizen.SUBASTADOR).map(c -> "aldeano_cazador#" + c.id()).toArray(String[]::new);
    /** Las caras de más de quien sale varias veces a la vez: matones, ladrones, los de la Imprenta, cabezas de familia, mafiosos armados y delincuentes con Nen, por ese orden. */
    private static final String[] MORE = Arrays.stream(Citizen.values()).filter(Citizen::isMore).map(c -> "maton_callejero#" + c.id()).toArray(String[]::new);
    /** Los quince luchadores del Coliseo, con el cuerpo de un jugador. */
    private static final String[] FIGHTERS = HeavensArena.fighters().stream().map(HeavensArena.Rival::face).toArray(String[]::new);
    /** Por fila: en el mundo y en una pantalla con pocos. Con muchos, en una pantalla caben diez. */
    private static final int ROW = 6, CROWD = 10;
    private static final List<AbstractNenNpc> HERE = new ArrayList<>();

    private BodyCheck() {}

    static void plan(Minecraft mc) {
        plan(mc, WHO, "serie");
        plan(mc, FOES, "gente-enemigos");
        plan(mc, TEACHERS, "gente-instructores");
        plan(mc, PLOTS, "gente-trama");
        plan(mc, VERSIONS, "gente-trama-versiones");
        skins(mc, SKINS, "gente-skins");
        skins(mc, POACHERS, "gente-furtivos");
        skins(mc, POACHER_CHIEFS, "gente-furtivos-mandos");
        skins(mc, FIGHTERS, "gente-coliseo");
        skins(mc, OWN, "gente-con-la-suya");
        crowd(mc, CITIZENS, "gente-ciudadanos");
        crowd(mc, SECONDARY, "gente-secundarios");
        crowd(mc, MORE, "gente-variedad");
    }

    /** Cuando son muchos: en el mundo, de doce en doce y de frente; en una pantalla, todos juntos. */
    private static void crowd(Minecraft mc, String[] who, String name) {
        for (int i = 0; i < who.length; i += ROW * 2) {
            put(mc, Arrays.copyOfRange(who, i, Math.min(who.length, i + ROW * 2)), 180, it -> it.setNoAi(true));
            still(mc, name + "-" + (i / ROW / 2 + 1));
        }
        ClientCheck.then(1, () -> ClientCheck.server(p -> clear()));
        ClientCheck.screen(mc, name, () -> new Wall(who, false));
    }

    private static void skins(Minecraft mc, String[] who, String name) {
        put(mc, who, 180, it -> it.setNoAi(true));
        still(mc, name + "-delante");
        put(mc, who, 20, it -> it.setNoAi(true));
        still(mc, name + "-detras");
        ClientCheck.then(1, () -> ClientCheck.server(p -> clear()));
        ClientCheck.screen(mc, name + "-retratos", () -> new Wall(who, true));
    }

    private static void plan(Minecraft mc, String[] who, String name) {
        put(mc, who, 180, it -> it.setNoAi(true));
        still(mc, name + "-delante");
        ClientCheck.then(1, () -> ClientCheck.server(p -> HERE.forEach(it -> it.triggerAnim("attack"))));
        ClientCheck.then(7, () -> ClientCheck.photo(mc, name + "-pega"));
        ClientCheck.then(20, () -> ClientCheck.server(p -> HERE.forEach(it -> it.triggerAnim("cast"))));
        ClientCheck.then(11, () -> ClientCheck.photo(mc, name + "-lanza"));
        ClientCheck.then(20, () -> NenConfig.COMMON.enable3dModels.set(false));
        ClientCheck.then(6, () -> ClientCheck.photo(mc, name + "-sin-3d"));
        ClientCheck.then(1, () -> NenConfig.COMMON.enable3dModels.set(true));
        put(mc, who, 20, it -> it.setNoAi(true));
        still(mc, name + "-detras");
        // Andando de lado a lado: entre una foto y la siguiente, el pie que está en el suelo no se mueve del sitio.
        put(mc, who, -90, it -> { });
        ClientCheck.then(20, () -> ClientCheck.server(p -> HERE.forEach(it -> it.getNavigation().moveTo(it.getX() + 12, it.getY(), it.getZ(), 1))));
        ClientCheck.then(14, () -> ClientCheck.photo(mc, name + "-anda"));
        ClientCheck.then(3, () -> ClientCheck.photo(mc, name + "-anda-2"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> clear()));
        ClientCheck.screen(mc, name + "-retratos", () -> new Wall(who, true));
        ClientCheck.screen(mc, name + "-enteros", () -> new Wall(who, false));
    }

    private static void still(Minecraft mc, String name) {
        ClientCheck.then(20, () -> ClientCheck.look(mc, new Vec3(0, 2.6, -0.5), new Vec3(0, 1, 5)));
        ClientCheck.then(10, () -> ClientCheck.photo(mc, name));
    }

    /** En filas de seis: la de atrás, entre los huecos. */
    private static void put(Minecraft mc, String[] who, float yaw, Consumer<AbstractNenNpc> how) {
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            clear();
            for (int i = 0; i < who.length; i++) {
                String[] parts = who[i].split("#", 2);
                if (!(BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(parts[0])).create(p.serverLevel()) instanceof AbstractNenNpc it)) continue;
                if (parts.length > 1) GuiActor.dress(it, parts[1]);
                it.goalSelector.removeAllGoals(g -> true); // que nadie vaya a por quien hace la foto
                it.targetSelector.removeAllGoals(g -> true);
                it.moveTo(p.getX() + 3.75 - i % ROW * 1.5 - i / ROW * 0.7, p.getY(), p.getZ() + 4.5 + i / ROW * 2.2, yaw, 0);
                it.yBodyRot = it.yHeadRot = yaw;
                how.accept(it);
                p.serverLevel().addFreshEntity(it);
                HERE.add(it);
            }
        }));
    }

    private static void clear() {
        HERE.forEach(AbstractNenNpc::discard);
        HERE.clear();
    }

    /** Cómo quedan en una pantalla: el retrato de las llamadas o de cuerpo entero. */
    static final class Wall extends NenScreen {

        private final String[] who;
        private final boolean faces;
        private final int row;
        private final GuiActor[] actors;

        Wall(String[] who, boolean faces) {
            super(Component.literal("Serie"));
            this.who = who;
            actors = new GuiActor[who.length];
            this.faces = faces;
            row = who.length > ROW * 3 ? CROWD : ROW;
            for (int i = 0; i < actors.length; i++) actors[i] = new GuiActor().greets("neutral");
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
            renderBackground(g, mouseX, mouseY, partial);
            int w = Math.min(76, width / row), h = Math.min(120, height / ((who.length + row - 1) / row) - 6), x0 = (width - w * row) / 2;
            for (int i = 0; i < who.length; i++) {
                int x = x0 + i % row * w, y = 4 + i / row * (h + 4);
                g.fill(x + 1, y, x + w - 1, y + h, 0x40FFFFFF);
                if (faces) actors[i].bust(g, who[i], x + 1, y, x + w - 1, y + h, 0, 0);
                else actors[i].render(g, who[i], x + 1, y, x + w - 1, y + h, x + w / 2, y + h / 2);
            }
            super.render(g, mouseX, mouseY, partial);
        }
    }
}
