package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.matter.Loan;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import com.myhunterxh.network.LooseEyePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Ojo suelto, del Especialista. El servidor dice dónde se posa y cuándo vuelve; la cámara la mueve la pantalla de quien lo lanza ({@code client/mau/EyeCamera}). El cuerpo
 * no se mueve de su sitio, y cualquier golpe, o irse de ahí, lo trae de vuelta.
 */
public final class LooseEye {

    /** Lo que se queda del bloque en el que se posa, lo que se puede mover el cuerpo, y cada cuánto enseña a quien ve. */
    private static final double OFF = 0.35, STAYS = 2;
    private static final int LOOKS = 10, SHOWN = 30;

    private static final Map<UUID, Eye> OUT = new HashMap<>();

    private LooseEye() {}

    /** ¿Está mirando desde el ojo? */
    public static boolean isOut(ServerPlayer p) { return OUT.containsKey(p.getUUID()); }

    /** Vuelve ya. */
    public static void back(ServerPlayer p) { if (OUT.get(p.getUUID()) instanceof Eye eye) eye.close(); }

    static Result throwsIt(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (SpecialistMaus.isBarred(p)) return SpecialistMaus.says(p, "not_here");
        Vec3 from = p.getEyePosition(), look = p.getLookAngle();
        BlockHitResult wall = level.clip(new ClipContext(from, from.add(look.scale(NenConfig.COMMON.mauEyeRange.get())), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 at = wall.getType() == HitResult.Type.MISS ? wall.getLocation() : wall.getLocation().add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(OFF));
        // Ni se posa en un sitio guardado ni se mete dentro de nada.
        if (Loan.isKept(level, BlockPos.containing(at))) return SpecialistMaus.says(p, "not_here");
        if (at.distanceTo(from) < 1.5 || level.getBlockState(BlockPos.containing(at)).isViewBlocking(level, BlockPos.containing(at))) return SpecialistMaus.says(p, "loose_eye.room");
        Eye eye = new Eye(p, at);
        OUT.put(p.getUUID(), eye);
        MauEffects.add(eye);
        MauSparks.line(level, MauSparks.glow(MauSparks.VEIL, 0.4F), from.add(look), at, 0.5);
        MauSparks.sound(level, from, "entity.ender_eye.launch", 0.8F, 1.3F);
        PacketDistributor.sendToPlayer(p, new LooseEyePacket(at, NenConfig.COMMON.mauEyeTicks.get()));
        return Result.DONE;
    }

    private static final class Eye implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final Vec3 at, body;
        private int age;

        Eye(ServerPlayer p, Vec3 at) {
            this.p = p;
            this.at = at;
            level = p.serverLevel();
            body = p.position();
        }

        @Override
        public boolean tick() {
            if (OUT.get(p.getUUID()) != this) return false;
            if (++age > NenConfig.COMMON.mauEyeTicks.get() || !p.isAlive() || p.hasDisconnected() || p.level() != level || p.position().distanceTo(body) > STAYS || age % LOOKS == 0 && SpecialistMaus.isBarred(p)) {
                close();
                return false;
            }
            if (age % LOOKS == 1) {
                for (LivingEntity e : MauHits.near(p, at, NenConfig.COMMON.mauEyeReach.get())) {
                    if (sees(e)) e.addEffect(new MobEffectInstance(MobEffects.GLOWING, SHOWN, 0, false, false));
                }
            }
            if (age % 5 == 1) draw();
            return true;
        }

        private boolean sees(LivingEntity e) {
            return level.clip(new ClipContext(at, e.getEyePosition(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
        }

        /** Un ojo pequeño con tres pestañas que le sirven de patas. A quien mira desde él no se le pinta: lo tendría delante. */
        private void draw() {
            for (ServerPlayer o : level.players()) {
                if (o == p) continue;
                dot(o, MauSparks.glow(MauSparks.WHITE, 0.6F), at);
                dot(o, MauSparks.glow(MauSparks.VEIL, 0.9F), at.add(0, 0.02, 0));
                for (int i = 0; i < 3; i++) dot(o, MauSparks.dust(MauSparks.VEIL, 0.5F), at.add(Math.cos(i * 2.1) * 0.2, -0.22, Math.sin(i * 2.1) * 0.2));
            }
        }

        private void dot(ServerPlayer to, ParticleOptions what, Vec3 where) { level.sendParticles(to, what, false, where.x, where.y, where.z, 1, 0, 0, 0, 0); }

        /** Vuelve, pase lo que pase: a quien siga aquí se le devuelve la cámara. */
        @Override
        public void close() {
            if (!OUT.remove(p.getUUID(), this) || p.hasDisconnected()) return;
            PacketDistributor.sendToPlayer(p, LooseEyePacket.BACK);
            MauSparks.sound(p.serverLevel(), p.getEyePosition(), "entity.ender_eye.death", 0.6F, 1.5F);
        }
    }
}
