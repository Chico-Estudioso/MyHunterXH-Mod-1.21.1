package com.myhunterxh.client.dev;

import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.CarcassEntity;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.hunt.alpha.AlphaEntity;
import com.myhunterxh.hunt.alpha.AlphaKind;
import com.myhunterxh.hunt.alpha.AlphaMove;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.Comparator;
import java.util.function.BiConsumer;

/**
 * Las seis alfas con su cuerpo: de pie, echadas y cazadas; cada una tres veces, con cada uno de sus golpes justo cuando se llena el aviso; y sueltas, que es donde se ve si patinan, si
 * saltan a tiempo y si el gusano sale donde tiene que salir.
 */
final class AlphaCheck {

    /** Los golpes de una misma foto caen todos a la vez: el que más avisa empieza primero. */
    private static final int LONGEST = 30;

    private AlphaCheck() {}

    static void plan(Minecraft mc) {
        all(mc, "caza-alfas", 30, (p, kind) -> put(p, kind, 0).setNoAi(true));
        all(mc, "caza-alfas-echadas", 30, (p, kind) -> {
            AlphaEntity it = put(p, kind, 0);
            it.setNoAi(true);
            it.setResting(true);
        });
        all(mc, "caza-alfas-cuerpos", 30, (p, kind) -> {
            AlphaEntity dead = ModEntities.ALPHAS.get(kind).get().create(p.serverLevel());
            dead.yBodyRot = 205;
            CarcassEntity.leave(p.serverLevel(), dead, PreyBook.byId("myhunterxh:" + kind.id), 60, p, spot(p, kind), 1);
        });
        for (AlphaKind kind : AlphaKind.values()) moves(mc, kind);

        loose(mc, AlphaKind.TIGER, new Vec3(-10, 0, 10), it -> it.getNavigation().moveTo(it.getX() + 20, it.getY(), it.getZ(), 1.15));
        ClientCheck.then(26, () -> ClientCheck.photo(mc, "caza-tigre-corre"));
        loose(mc, AlphaKind.WOLF, new Vec3(-7, 0, 11), it -> it.show((net.minecraft.server.level.ServerLevel) it.level(), AlphaMove.LEAP, it.position().add(10, 0, -2), 0));
        ClientCheck.then(16, () -> ClientCheck.photo(mc, "caza-lobo-salta"));
        ClientCheck.then(6, () -> ClientCheck.photo(mc, "caza-lobo-cae"));
        loose(mc, AlphaKind.WORM, new Vec3(-6, 0, 12), it -> it.show((net.minecraft.server.level.ServerLevel) it.level(), AlphaMove.BURROW, it.position().add(10, 0, -3), 0));
        ClientCheck.then(15, () -> ClientCheck.photo(mc, "caza-gusano-cava"));
        ClientCheck.then(17, () -> ClientCheck.photo(mc, "caza-gusano-sale"));
        ClientCheck.then(8, () -> ClientCheck.photo(mc, "caza-gusano-fuera"));
        ClientCheck.then(1, () -> ClientCheck.server(AlphaCheck::clear));
    }

    /** Las seis, en dos filas. */
    private static void all(Minecraft mc, String name, int wait, BiConsumer<ServerPlayer, AlphaKind> what) {
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            clear(p);
            for (AlphaKind kind : AlphaKind.values()) what.accept(p, kind);
        }));
        ClientCheck.then(wait, () -> ClientCheck.look(mc, new Vec3(0, 7.5, -4), new Vec3(0, 0.6, 9)));
        ClientCheck.then(20, () -> ClientCheck.photo(mc, name));
    }

    /** La misma tres veces, una por golpe. */
    private static void moves(Minecraft mc, AlphaKind kind) {
        AlphaMove[] moves = AlphaMove.of(kind);
        AlphaEntity[] three = new AlphaEntity[moves.length];
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            clear(p);
            for (int i = 0; i < three.length; i++) {
                three[i] = put(p, kind, 0);
                three[i].moveTo(p.getX() - 7.5 + i * 7.5, p.getY(), p.getZ() + 9, 200, 0);
                three[i].setNoAi(true);
            }
        }));
        ClientCheck.then(12, () -> ClientCheck.look(mc, new Vec3(0, 5, -3), new Vec3(0, 1.2, 9)));
        Integer[] order = {0, 1, 2};
        Arrays.sort(order, Comparator.comparingInt(i -> -moves[i].windup));
        int at = 0;
        for (int i : order) {
            int start = LONGEST - moves[i].windup;
            ClientCheck.then(start - at, () -> ClientCheck.server(p -> {
                Vec3 from = three[i].position(), to = new Vec3(0.35, 0, -0.94);
                three[i].show(p.serverLevel(), moves[i], from.add(to.scale(moves[i] == AlphaMove.BURROW ? 0.01 : 5)), 0);
            }));
            at = start;
        }
        ClientCheck.then(LONGEST - at + 1, () -> ClientCheck.photo(mc, "caza-" + kind.id.replace('_', '-')));
    }

    /** Una suelta, como la de una trama: hace lo que se le diga y nada más. */
    private static void loose(Minecraft mc, AlphaKind kind, Vec3 from, java.util.function.Consumer<AlphaEntity> what) {
        AlphaEntity[] it = new AlphaEntity[1];
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            clear(p);
            it[0] = put(p, kind, 0);
            it[0].moveTo(p.getX() + from.x, p.getY() + from.y, p.getZ() + from.z, -90, 0);
            it[0].yBodyRot = it[0].yHeadRot = -90;
            it[0].stage(60);
        }));
        ClientCheck.then(16, () -> ClientCheck.look(mc, new Vec3(0, 4, -2), new Vec3(0, 1, 10)));
        ClientCheck.then(6, () -> ClientCheck.server(p -> what.accept(it[0])));
    }

    private static Vec3 spot(ServerPlayer p, AlphaKind kind) {
        int n = kind.ordinal();
        return p.position().add(-7.5 + n % 3 * 7.5, 0, 5 + n / 3 * 8);
    }

    private static AlphaEntity put(ServerPlayer p, AlphaKind kind, float pitch) {
        AlphaEntity it = ModEntities.ALPHAS.get(kind).get().create(p.serverLevel());
        Vec3 at = spot(p, kind);
        it.moveTo(at.x, at.y, at.z, 205, pitch);
        it.yBodyRot = it.yHeadRot = 205;
        it.tune(60);
        p.serverLevel().addFreshEntity(it);
        return it;
    }

    private static void clear(ServerPlayer p) {
        p.serverLevel().getEntitiesOfClass(Entity.class, p.getBoundingBox().inflate(40), e -> e instanceof LivingEntity && !(e instanceof ServerPlayer) || e instanceof CarcassEntity).forEach(Entity::discard);
    }
}
