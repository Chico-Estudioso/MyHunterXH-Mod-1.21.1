package com.myhunterxh.client.fusion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.NenCombatBar;
import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.client.pose.PoseClip;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.CastPosePacket.Phase;
import com.myhunterxh.network.FusionLookPacket;
import com.myhunterxh.network.FusionLookPacket.Act;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.HashMap;
import java.util.Map;

/**
 * A quién se ve fundido y con qué bestia: las piezas que lleva encima, la bestia cuando sale de él, y su postura mientras se funden. Las
 * manda el servidor con {@link FusionLookPacket}; aquí solo se dibuja.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FusedLooks {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), WALK = RawAnimation.begin().thenLoop("walk"), AIR = RawAnimation.begin().thenLoop("air"),
            RUSHING = RawAnimation.begin().thenLoop("rush"), FUSE = RawAnimation.begin().thenPlayAndHold("fuse"), WIND = RawAnimation.begin().thenPlayAndHold("rush_wind"),
            RUSH = RawAnimation.begin().thenPlayAndHold("rush");

    /** Lo que dura fundirse, y en qué tick la bestia ya está dentro. */
    private static final int FUSE_TICKS = 40, INSIDE = 21;
    /** Cuándo está ya cerrado el yelmo. */
    private static final int HELM_ON = 26;
    /** Lo que tarda en deshacerse al acabar la ráfaga. */
    private static final int FADE = 6;
    /** A cuántos bloques por delante sale: de lejos, justo delante; desde tus ojos, más allá y a un lado, para ver a quién pega. */
    private static final double AHEAD = 1.5, AHEAD_EYES = 3.2, ASIDE_EYES = 1.9;
    /** Y a cuántos por detrás empieza cuando se mete en ti: lo que salta en su {@code fuse}. */
    private static final double BEHIND = 34 / 16.0;

    private static final Map<Integer, Look> LOOKS = new HashMap<>();
    private static long ticks;

    private FusedLooks() {}

    static final class Look {
        final Pair pair;
        final int color;
        final Puppet pieces;
        private final long born = ticks;
        private Act act = Act.STAY;
        private long since = ticks;
        /** La que sale, y cuándo lo hizo. */
        @Nullable private Puppet beast;
        private long out;
        private float yaw;
        /** Cuánto se nota la postura de fundirse: quien se mueve o pega no se queda clavado en ella. */
        private float posed = 1, posedBefore = 1;
        private int airFor;

        Look(Pair pair, int color) {
            this.pair = pair;
            this.color = color;
            pieces = new Puppet(BeastBodies.pieces(pair), color).play(IDLE, 0);
        }

        private void set(Act act) {
            this.act = act;
            since = ticks;
        }

        private void send(RawAnimation what) {
            beast = new Puppet(pair.id, color).play(what, 0);
            out = ticks;
        }
    }

    // ── Lo que llega ──────────────────────────────────────────────────────────

    public static void receive(FusionLookPacket p) {
        Pair pair = Pair.byId(p.pair());
        if (pair == null) {
            LOOKS.remove(p.entityId());
            return;
        }
        Look l = LOOKS.get(p.entityId());
        if (l == null || l.pair != pair || l.color != p.color() || p.act() == Act.FUSE) LOOKS.put(p.entityId(), l = new Look(pair, p.color()));
        l.set(p.act());
        switch (p.act()) {
            case FUSE -> {
                l.send(FUSE);
                if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(p.entityId()) instanceof Player who) l.yaw = who.yBodyRot;
            }
            case WIND -> l.send(WIND);
            case RUSH -> { if (l.beast == null) l.send(RUSH); else l.beast.play(RUSH, 0); }
            case LOCK -> { if (l.beast == null) l.send(RUSHING); else l.beast.play(RUSHING, 0); }
            default -> {}
        }
    }

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            LOOKS.clear();
            return;
        }
        if (mc.isPaused()) return;
        ticks++;
        LOOKS.keySet().removeIf(id -> mc.level.getEntity(id) == null);
        // Al cambiar de dimensión el juego tira a todos y los vuelve a crear: de uno mismo nadie vuelve a avisar.
        if (mc.player != null && ClientFusion.isFused() && ClientFusion.pair() != null && !LOOKS.containsKey(mc.player.getId())) {
            LOOKS.put(mc.player.getId(), new Look(ClientFusion.pair(), NenCapabilityProvider.get(mc.player).auraColor()));
        }
        LOOKS.forEach((id, l) -> {
            if (mc.level.getEntity(id) instanceof Player p) follow(l, p);
        });
    }

    private static void follow(Look l, Player p) {
        long t = ticks - l.since;
        l.airFor = p.onGround() || p.isInWater() || p.isPassenger() || p.onClimbable() ? 0 : l.airFor + 1;
        boolean fusing = l.act == Act.FUSE && t < FUSE_TICKS;
        if (fusing) l.pieces.play(FUSE, 0);
        else if (isRushing(l)) l.pieces.play(RUSHING, 3);
        else if (l.airFor > 3) l.pieces.play(AIR, 4);
        else l.pieces.play(p.walkAnimation.speed() > 0.1F ? WALK : IDLE, 5);
        l.posedBefore = l.posed;
        if (p.swinging || p.hurtTime > 0 || p.isUsingItem()) l.posed = Math.max(0, l.posed - 0.25F);
        if (l.beast != null && (l.act == Act.FUSE && t > INSIDE || l.act == Act.REST && t > FADE || l.act == Act.STAY)) l.beast = null;
    }

    private static boolean isRushing(Look l) { return l.act == Act.WIND || l.act == Act.RUSH || l.act == Act.LOCK; }

    // ── Lo que se pregunta ────────────────────────────────────────────────────

    /** Las piezas que se le ven, puestas al día, o null si no lleva. */
    @Nullable
    static Puppet pieces(Player p, float partial) {
        Look l = LOOKS.get(p.getId());
        if (l == null || !BeastBodies.has(l.pieces.id)) return null;
        l.pieces.age = ticks - l.born + partial;
        return l.pieces;
    }

    /** ¿Pelea con las manos de la bestia? Entonces, lo que llevara en ellas no se ve. */
    public static boolean usesFists(Player p) {
        Look l = LOOKS.get(p.getId());
        return l != null && BeastBodies.has(l.pieces.id) && (p != Minecraft.getInstance().player || NenCombatBar.isActive());
    }

    /** ¿Lleva ya puesta la cabeza de la bestia? El yelmo va abierto por la cara, y el casco de debajo asomaría por ahí. */
    public static boolean wearsHelm(Player p) {
        Look l = LOOKS.get(p.getId());
        return l != null && BeastBodies.has(l.pieces.id) && (l.act != Act.FUSE || ticks - l.since >= HELM_ON);
    }

    /** Su postura mientras se funden, o null. */
    @Nullable
    public static CastPoses.Frame pose(Player p, float partial) {
        Look l = LOOKS.get(p.getId());
        if (l == null || l.act != Act.FUSE || !BeastBodies.has(l.pieces.id)) return null;
        PoseClip clip = BeastBodies.fuse(l.pair);
        float t = ticks - l.since + partial, w = Mth.lerp(partial, l.posedBefore, l.posed);
        if (clip == null || t >= clip.length() * 20 || w <= 0) return null;
        return new CastPoses.Frame(Phase.STOP, CastFocus.BODY, NenType.UNKNOWN, 0, clip.sample(t / 20), null, w, 0, 0, -1, 0, ticks + partial);
    }

    // ── La bestia, cuando sale ────────────────────────────────────────────────

    @SubscribeEvent
    public static void onStage(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || LOOKS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 eye = event.getCamera().getPosition();
        LOOKS.forEach((id, l) -> {
            if (l.beast == null || !BeastBodies.has(l.pair) || !(mc.level.getEntity(id) instanceof Player p) || p.isInvisible() || p.isSpectator()) return;
            boolean fusing = l.act == Act.FUSE, mine = p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
            if (fusing && mine) return; // te entra por la espalda
            float t = ticks - l.since + partial, yaw = fusing ? l.yaw : p.getViewYRot(partial), size = 1;
            Vec3 at = p.getPosition(partial);
            Vec3 front = Vec3.directionFromRotation(0, yaw);
            if (fusing) {
                at = at.subtract(front.scale(BEHIND));
            } else {
                at = at.add(front.scale(mine ? AHEAD_EYES : AHEAD));
                if (mine) at = at.add(new Vec3(-front.z, 0, front.x).scale(ASIDE_EYES));
                if (l.act == Act.REST) size = 1 - Mth.clamp(t / FADE, 0, 1);
            }
            if (size <= 0) return;
            l.beast.age = ticks - l.out + partial;
            l.beast.alpha = mine ? 0.6F * size : l.act == Act.REST ? 0.95F * size : 1;
            int lit = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at.add(0, 1, 0)));
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(at.x - eye.x, at.y - eye.y, at.z - eye.z);
            pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
            float scale = 0.6F + 0.4F * size;
            pose.scale(scale, scale, scale);
            // Es aura: nunca se queda a oscuras del todo.
            PuppetRenderer.IT.whole(l.beast, pose, buffers, LightTexture.pack(Math.max(8, LightTexture.block(lit)), LightTexture.sky(lit)), partial);
            pose.popPose();
            buffers.endBatch(PuppetRenderer.type(l.beast));
        });
    }
}
