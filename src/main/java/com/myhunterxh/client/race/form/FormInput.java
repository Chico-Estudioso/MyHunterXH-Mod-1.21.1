package com.myhunterxh.client.race.form;

import com.mojang.blaze3d.platform.InputConstants;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.NenKeyMappings;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.FormActionPacket;
import com.myhunterxh.network.NenBeastPacket;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Lo que se pulsa para transformarse y con otra forma. No tiene tecla propia: es la de la bestia, mantenida. A quien tiene una forma, un toque le saca
 * la bestia al soltar; a quien no la tiene, no le cambia nada. Transformado, un toque lo devuelve a su cuerpo.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FormInput {

    /** Hasta aquí es un toque. Más es querer transformarse. */
    static final int TAP = 10;
    /** Cada cuántos ticks se repite el golpe con el clic apretado. */
    private static final int AGAIN = 4;

    private static final boolean[] DOWN = new boolean[Form.SLOTS];
    /** Ticks que lleva la tecla apretada, o -1 si no cuenta. */
    private static int heldFor = -1;
    /** Ya ha hecho lo suyo y sigue apretada: el juego repite la pulsación mientras no se suelta. */
    private static boolean spent;
    private static int strikeFor;
    private static boolean using;

    private FormInput() {}

    private static void send(int what, boolean down) {
        if (Minecraft.getInstance().getConnection() != null) PacketDistributor.sendToServer(new FormActionPacket(what, down));
    }

    // ── La tecla de la bestia ─────────────────────────────────────────────────

    /** Ha pulsado la tecla. True si es cosa de su forma; si no, hace lo de siempre. */
    public static boolean takes(Minecraft mc) {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null || mc.screen != null) return false;
        if (spent || heldFor >= 0) return true;
        if (cap.form().worn() != null || cap.form().isTurning()) { // cambiando sin la tecla es que ha empezado con el botón
            send(cap.form().worn() != null ? Forms.BACK : Forms.CUT, true);
            spent = true;
            return true;
        }
        if (mc.player.isShiftKeyDown() || Forms.offered(cap) == null) return false;
        heldFor = 0;
        return true;
    }

    private static int hold() { return Math.max(TAP + 1, (int) Math.round(20 * NenConfig.COMMON.formHold.get())); }

    /** Cuánto lleva de los segundos que hay que mantenerla, de 0 a 1, o 0 si aún puede ser un toque. */
    static float held() { return heldFor <= TAP ? 0 : Math.min(1, heldFor / (float) hold()); }

    private static void beast(Minecraft mc) {
        if (!NenKeyMappings.NEN_BEAST.isDown()) spent = false;
        if (heldFor < 0) return;
        if (mc.screen == null && mc.player.isAlive() && NenKeyMappings.NEN_BEAST.isDown()) {
            heldFor++;
            if (heldFor == TAP + 1) send(Forms.ASK, true);
            if (heldFor == hold()) send(Forms.TURN, true);
            return;
        }
        if (heldFor <= TAP) PacketDistributor.sendToServer(new NenBeastPacket(NenBeastPacket.Action.TOGGLE));
        else if (heldFor >= hold()) send(Forms.CUT, true); // si ya ha terminado, el servidor no hace caso
        heldFor = -1;
    }

    /** El botón del menú de Hatsus. */
    public static void button() { send(ClientForm.isWorn() ? Forms.BACK : Forms.TURN, true); }

    // ── Con otra forma ────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        ClientForm.tick(mc);
        if (mc.player == null || mc.level == null) {
            heldFor = -1;
            return;
        }
        beast(mc);
        Form form = ClientForm.worn();
        boolean on = form != null && mc.screen == null && mc.player.isAlive(), fights = on && !form.travels;
        for (int i = 0; i < Form.SLOTS; i++) {
            boolean down = fights && isDown(mc, mc.options.keyHotbarSlots[i]);
            if (down != DOWN[i]) send(i, down);
            DOWN[i] = down;
        }
        if (fights) for (KeyMapping key : mc.options.keyHotbarSlots) while (key.consumeClick()) { /* que no cambie de objeto */ }
        if (fights && mc.options.keyAttack.isDown()) {
            if (strikeFor++ % AGAIN == 0) send(Forms.STRIKE, true);
        } else {
            strikeFor = 0;
        }
        boolean uses = on && form.travels && mc.options.keyUse.isDown();
        if (uses && !using) send(Forms.USE, true);
        using = uses;
    }

    /** La tecla de verdad: el juego ya no mira la suya, porque se la hemos quitado para que no cambie de objeto. */
    private static boolean isDown(Minecraft mc, KeyMapping key) {
        InputConstants.Key k = key.getKey();
        return k.getType() == InputConstants.Type.KEYSYM && k.getValue() != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(mc.getWindow().getWindow(), k.getValue());
    }

    /** Ni pega con lo que lleve en la mano ni lo usa. */
    @SubscribeEvent
    public static void onClick(final InputEvent.InteractionKeyMappingTriggered event) {
        if (!ClientForm.isWorn() || event.isPickBlock()) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }
}
