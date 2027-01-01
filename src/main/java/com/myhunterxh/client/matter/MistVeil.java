package com.myhunterxh.client.matter;

import com.mojang.blaze3d.shaders.FogShape;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import com.myhunterxh.hatsu.matter.Mist;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.network.MistPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Campo de niebla en la pantalla de cada uno. A quien está dentro se le cierra la niebla de Minecraft, la misma que pinta lo lejano: no se dibuja nada
 * nuevo ni se toca lo que comparten los demás mods. Quien la ha lanzado ve como siempre y solo nota por dónde va el borde.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class MistVeil {

    /** Lo que ve dentro quien lleva En o Gyo. */
    private static final float SEEING = 16;
    /** Ticks que tarda en cerrarse o en abrirse. */
    private static final float EASE = 12;

    private record Cloud(Vec3 center, float radius, float sight, int caster, long until) {
        boolean holds(Vec3 at) { return Math.abs(at.y - center.y) <= radius * 0.7 + 2 && Math.hypot(at.x - center.x, at.z - center.z) <= radius; }
    }

    private static final Map<Integer, Cloud> CLOUDS = new HashMap<>();
    private static float was, now, sight = SEEING;

    private MistVeil() {}

    public static void receive(MistPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || packet.left() <= 0) CLOUDS.remove(packet.id());
        else CLOUDS.put(packet.id(), new Cloud(packet.center(), packet.radius(), packet.sight(), packet.caster(), mc.level.getGameTime() + packet.left() + 10));
    }

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        was = now;
        if (mc.level == null || mc.player == null) {
            CLOUDS.clear();
            now = 0;
            return;
        }
        if (mc.isPaused()) return;
        CLOUDS.values().removeIf(c -> mc.level.getGameTime() > c.until);
        Cloud in = null;
        for (Cloud c : CLOUDS.values()) {
            if (c.caster != mc.player.getId() && c.holds(mc.gameRenderer.getMainCamera().getPosition())) in = c;
            puff(mc, c);
        }
        if (in != null) sight = Mth.lerp(0.25F, sight, Unseen.looks(mc.player) ? SEEING : in.sight);
        now = Mth.clamp(now + (in != null ? 1 : -1) / EASE, 0, 1);
    }

    /** Por dentro, para quien la ve de fuera. A quien la ha lanzado, solo el borde. Si se la dibuja {@code MistFieldFx}, nada. */
    private static void puff(Minecraft mc, Cloud c) {
        if (HatsuRenderer.isShowing(c.caster, Mist.ID)) return;
        RandomSource rnd = mc.level.random;
        boolean mine = c.caster == mc.player.getId();
        for (int i = 0; i < (mine ? 3 : 14); i++) {
            double turn = rnd.nextDouble() * Math.TAU, far = mine ? c.radius : c.radius * Math.sqrt(rnd.nextDouble());
            double up = mine ? 0.2 : rnd.nextDouble() * 3.2;
            mc.level.addParticle(ParticleTypes.CLOUD, c.center.x + Math.cos(turn) * far, c.center.y + up, c.center.z + Math.sin(turn) * far, 0, 0.002, 0);
        }
    }

    private static float shown(double partial) { return Mth.lerp((float) partial, was, now); }

    @SubscribeEvent
    public static void onFog(final ViewportEvent.RenderFog event) {
        float shown = shown(event.getPartialTick());
        if (shown <= 0) return;
        // Un poco más allá de lo que se ve, porque la niebla se cierra poco a poco. De lejos a cerca sin salto, por eso no va en línea recta.
        float far = Math.max(1, event.getFarPlaneDistance()), to = Math.min(far, sight * 1.5F);
        event.setFarPlaneDistance((float) (far * Math.pow(to / far, shown)));
        event.setNearPlaneDistance(Mth.lerp(shown, event.getNearPlaneDistance(), 0));
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onColor(final ViewportEvent.ComputeFogColor event) {
        float shown = shown(event.getPartialTick());
        Minecraft mc = Minecraft.getInstance();
        if (shown <= 0 || mc.level == null) return;
        float light = 0.12F + 0.7F * (mc.level.getSkyDarken(1) - 0.2F) / 0.8F; // de noche no brilla
        event.setRed(Mth.lerp(shown, event.getRed(), light));
        event.setGreen(Mth.lerp(shown, event.getGreen(), light * 1.02F));
        event.setBlue(Mth.lerp(shown, event.getBlue(), light * 1.06F));
    }

    /** Quien está dentro no se ve desde fuera, ni su nombre. */
    @SubscribeEvent
    public static void onLiving(final RenderLivingEvent.Pre<?, ?> event) {
        LocalPlayer me = Minecraft.getInstance().player;
        if (CLOUDS.isEmpty() || me == null || event.getEntity() == me) return;
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), at = event.getEntity().position();
        for (Cloud c : CLOUDS.values()) {
            if (c.caster == me.getId() || !c.holds(at) && !c.holds(eye)) continue;
            if (eye.distanceTo(at) > (Unseen.looks(me) ? SEEING : c.sight) + 1.5) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onLeave(final ClientPlayerNetworkEvent.LoggingOut event) { CLOUDS.clear(); }
}
