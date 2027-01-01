package com.myhunterxh.client.dev;

import com.myhunterxh.client.screen.NenScreen;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.MyHunterXH;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Los doce de la serie con su cuerpo: de frente, de espaldas, andando, pegando y lanzando; en una pantalla; y, con los efectos en 3D apagados, con el de siempre. */
final class BodyCheck {

    private static final String[] WHO = {"gon", "killua", "kurapika", "leorio", "netero", "biscuit", "silva", "ging", "morel", "shizuku", "kortopi", "pairo"};
    private static final int ROW = 6;
    private static final List<AbstractNenNpc> HERE = new ArrayList<>();

    private BodyCheck() {}

    static void plan(Minecraft mc) {
        put(mc, 180, it -> it.setNoAi(true));
        still(mc, "serie-delante");
        ClientCheck.then(1, () -> ClientCheck.server(p -> HERE.forEach(it -> it.triggerAnim("attack"))));
        ClientCheck.then(7, () -> ClientCheck.photo(mc, "serie-pega"));
        ClientCheck.then(20, () -> ClientCheck.server(p -> HERE.forEach(it -> it.triggerAnim("cast"))));
        ClientCheck.then(11, () -> ClientCheck.photo(mc, "serie-lanza"));
        ClientCheck.then(20, () -> NenConfig.COMMON.enable3dModels.set(false));
        ClientCheck.then(6, () -> ClientCheck.photo(mc, "serie-sin-3d"));
        ClientCheck.then(1, () -> NenConfig.COMMON.enable3dModels.set(true));
        put(mc, 20, it -> it.setNoAi(true));
        still(mc, "serie-detras");
        // Andando de lado a lado: entre una foto y la siguiente, el pie que está en el suelo no se mueve del sitio.
        put(mc, -90, it -> { });
        ClientCheck.then(20, () -> ClientCheck.server(p -> HERE.forEach(it -> {
            it.goalSelector.removeAllGoals(g -> true);
            it.getNavigation().moveTo(it.getX() + 12, it.getY(), it.getZ(), 1);
        })));
        ClientCheck.then(14, () -> ClientCheck.photo(mc, "serie-anda"));
        ClientCheck.then(3, () -> ClientCheck.photo(mc, "serie-anda-2"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> clear()));
        ClientCheck.screen(mc, "serie-retratos", () -> new Wall(WHO, true));
        ClientCheck.screen(mc, "serie-enteros", () -> new Wall(WHO, false));
    }

    private static void still(Minecraft mc, String name) {
        ClientCheck.then(20, () -> ClientCheck.look(mc, new Vec3(0, 2.6, -0.5), new Vec3(0, 1, 5)));
        ClientCheck.then(10, () -> ClientCheck.photo(mc, name));
    }

    /** Los doce, en dos filas: la de atrás, entre los huecos. */
    private static void put(Minecraft mc, float yaw, Consumer<AbstractNenNpc> how) {
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            clear();
            for (int i = 0; i < WHO.length; i++) {
                if (!(BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(WHO[i])).create(p.serverLevel()) instanceof AbstractNenNpc it)) continue;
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
        private final GuiActor[] actors;

        Wall(String[] who, boolean faces) {
            super(Component.literal("Serie"));
            this.who = who;
            actors = new GuiActor[who.length];
            this.faces = faces;
            for (int i = 0; i < actors.length; i++) actors[i] = new GuiActor().greets("neutral");
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
            renderBackground(g, mouseX, mouseY, partial);
            int w = Math.min(76, width / ROW), h = Math.min(120, height / ((who.length + ROW - 1) / ROW) - 6), x0 = (width - w * ROW) / 2;
            for (int i = 0; i < who.length; i++) {
                int x = x0 + i % ROW * w, y = 4 + i / ROW * (h + 4);
                g.fill(x + 1, y, x + w - 1, y + h, 0x40FFFFFF);
                if (faces) actors[i].bust(g, who[i], x + 1, y, x + w - 1, y + h, 0, 0);
                else actors[i].render(g, who[i], x + 1, y, x + w - 1, y + h, x + w / 2, y + h / 2);
            }
            super.render(g, mouseX, mouseY, partial);
        }
    }
}
