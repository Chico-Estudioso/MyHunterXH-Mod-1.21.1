package com.myhunterxh.client.race.form;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.FormFistPacket;
import com.myhunterxh.network.FormLookPacket;
import com.myhunterxh.network.FormLookPacket.Act;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Qué forma se le ve a cada uno y qué gesto está haciendo. Lo manda el servidor con {@link FormLookPacket}. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FormLooks {

    /** El último gesto y cuándo empezó. */
    record Gesture(Act act, long at) {}

    /** Por dónde va el puño suelto de un Armazón, por dónde iba un tick antes y cuándo se supo. */
    private record Fist(Vec3 was, Vec3 at, long when) {}

    private static final Map<Integer, Gesture> GESTURES = new HashMap<>();
    private static final Map<Integer, Fist> FISTS = new HashMap<>();
    /** Sin noticias suyas en estos ticks, ya no está. */
    private static final int LOST = 5;
    private static long ticks;

    private FormLooks() {}

    public static void receive(FormLookPacket look) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(look.entityId()) instanceof Player seen)) return;
        if (look.act() == Act.LEAVE || look.act() == Act.CATCH) FISTS.remove(look.entityId());
        if (look.act() == Act.LEAVE) GESTURES.remove(look.entityId());
        else GESTURES.put(look.entityId(), new Gesture(look.act(), ticks));
        if (seen == mc.player) return; // de la suya avisa ClientForm
        Form form = look.act() == Act.LEAVE ? null : Form.byId(look.form());
        if (Forms.worn(seen) == form) return;
        NenCapabilityProvider.get(seen).form().wear(form, 0);
        Forms.reshape(seen);
    }

    public static void fist(FormFistPacket p) {
        Fist before = FISTS.get(p.entityId());
        FISTS.put(p.entityId(), new Fist(before == null ? p.at() : before.at, p.at(), ticks));
    }

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            GESTURES.clear();
            FISTS.clear();
            return;
        }
        if (mc.isPaused()) return;
        ticks++;
        GESTURES.keySet().removeIf(id -> mc.level.getEntity(id) == null);
        FISTS.values().removeIf(f -> ticks - f.when > LOST);
    }

    /** El reloj de los cuerpos, en ticks. */
    static double now(float partial) { return ticks + partial; }

    /** Dónde está el puño que ha soltado, o null si lo lleva puesto. */
    @Nullable
    static Vec3 fist(int id, float partial) { return FISTS.get(id) instanceof Fist f ? f.was.lerp(f.at, Math.clamp(ticks - f.when + partial, 0, 1)) : null; }

    /** El gesto que está haciendo, o null. Con él elige su animación cada cuerpo. */
    @Nullable
    static Gesture gesture(Player p) { return GESTURES.get(p.getId()); }

    /** Ticks que lleva con ese gesto. */
    static float age(Gesture g, float partial) { return ticks - g.at() + partial; }
}
