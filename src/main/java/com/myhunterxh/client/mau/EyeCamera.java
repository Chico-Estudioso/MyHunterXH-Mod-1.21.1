package com.myhunterxh.client.mau;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.network.ActivateMauPacket;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * La cámara del Ojo suelto: se mira desde donde se ha posado y se gira con el ratón, y el cuerpo se queda quieto donde estaba (Minecraft no mueve a quien no
 * lleva la cámara). Vuelve cuando lo dice el servidor; si algo va mal (muere, cambia de mundo, sale, o el aviso no llega), vuelve ella sola.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class EyeCamera {

    /** Lo que se espera al servidor cuando ya tendría que haber vuelto. */
    private static final int GRACE = 40;

    private static @Nullable ArmorStand stand;
    private static @Nullable LocalPlayer owner;
    private static CameraType before = CameraType.FIRST_PERSON;
    private static int left;
    private static float bodyYaw, bodyPitch, yaw, pitch;
    private static boolean asked, free;

    private EyeCamera() {}

    /** ¿Está mirando desde el ojo? */
    public static boolean isOut() { return stand != null; }

    public static void out(Vec3 at, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || !p.isAlive()) return;
        if (isOut()) back();
        // Un cuerpo que solo existe aquí y que no está en el mundo: nadie lo ve ni le pega.
        ArmorStand eye = new ArmorStand(mc.level, at.x, at.y, at.z);
        eye.absMoveTo(at.x, at.y - eye.getEyeHeight(), at.z, p.getYRot(), p.getXRot());
        stand = eye;
        owner = p;
        left = ticks + GRACE;
        bodyYaw = yaw = p.getYRot();
        bodyPitch = pitch = p.getXRot();
        asked = free = false;
        before = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(eye);
        mc.gui.setOverlayMessage(Component.translatable("mau.myhunterxh.loose_eye.hint"), false);
    }

    /** A su cuerpo, si sigue siendo el mismo. */
    public static void back() {
        if (stand == null) return;
        Minecraft mc = Minecraft.getInstance();
        boolean mine = mc.getCameraEntity() == stand;
        stand = null;
        owner = null;
        mc.options.setCameraType(before);
        if (mine && mc.player != null) mc.setCameraEntity(mc.player);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onTick(final ClientTickEvent.Pre event) {
        if (stand == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player != owner || !mc.player.isAlive() || mc.level != stand.level() || mc.getCameraEntity() != stand || !mc.isPaused() && --left < 0) {
            back();
            return;
        }
        // Ni anda ni salta: sin la cámara, Minecraft deja el último paso a medio dar.
        owner.xxa = owner.zza = 0;
        owner.setJumping(false);
        // Ni los objetos ni los Hatsus: con el ojo fuera, las teclas de la barra no cambian nada.
        for (KeyMapping key : mc.options.keyHotbarSlots) while (key.consumeClick()) { /* drenar */ }
        // Lo trae de vuelta la 9, agacharse o un clic; pero no lo que aún se tenga pulsado de haberlo lanzado.
        KeyMapping[] keys = {mc.options.keyHotbarSlots[8], mc.options.keyShift, mc.options.keyUse, mc.options.keyAttack};
        boolean down = false;
        for (KeyMapping key : keys) down |= key.isDown();
        if (!down) free = true;
        else if (mc.screen == null) ask();
    }

    /** Pide volver, una sola vez: quien lo trae es el servidor. */
    private static void ask() {
        if (asked || !free) return;
        asked = true;
        PacketDistributor.sendToServer(new ActivateMauPacket("loose_eye", false));
    }

    /** El ratón gira el ojo, no el cuerpo: lo que haya girado el jugador desde la última vez se le pasa al ojo. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAngles(final ViewportEvent.ComputeCameraAngles event) {
        if (stand == null || owner == null || event.getCamera().getEntity() != stand) return;
        yaw += Mth.wrapDegrees(owner.getYRot() - bodyYaw);
        pitch = Mth.clamp(pitch + owner.getXRot() - bodyPitch, -90, 90);
        owner.setYRot(bodyYaw);
        owner.setXRot(bodyPitch);
        owner.yRotO = bodyYaw;
        owner.xRotO = bodyPitch;
        stand.setYRot(yaw);
        stand.setXRot(pitch);
        stand.yRotO = yaw;
        stand.xRotO = pitch;
        stand.yHeadRot = stand.yHeadRotO = yaw;
        event.setYaw(yaw);
        event.setPitch(pitch);
        event.setRoll(0);
    }

    /** Un clic no pega ni usa nada. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClick(final InputEvent.InteractionKeyMappingTriggered event) {
        if (stand == null) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    /** Las manos se han quedado con el cuerpo. */
    @SubscribeEvent
    public static void onHand(final RenderHandEvent event) { if (stand != null) event.setCanceled(true); }

    @SubscribeEvent
    public static void onLeave(final ClientPlayerNetworkEvent.LoggingOut event) { back(); }
}
