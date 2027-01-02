package com.myhunterxh.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.fusion.ClientFusion;
import com.myhunterxh.client.hud.AuraParticleHandler;
import com.myhunterxh.client.mau.EyeCamera;
import com.myhunterxh.client.mau.MauWheel;
import com.myhunterxh.client.screen.HatsuLoadoutScreen;
import com.myhunterxh.common.registry.ModCapabilities;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.technique.EnHandler;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.network.ActivateHatsuPacket;
import com.myhunterxh.network.ChargedHatsuPacket;
import com.myhunterxh.network.NenTechniquePacket;
import com.myhunterxh.network.QuickUsePacket;
import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.client.race.form.ClientForm;
import com.myhunterxh.network.CastPosePacket.Phase;
import com.myhunterxh.network.StartCastPacket;
import com.myhunterxh.network.StartChargePacket;
import com.myhunterxh.network.StopCastPacket;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Eventos de cliente en el bus de juego: lee las teclas del Nen y emite los paquetes
 * de activacion al servidor, y dibuja las particulas de aura (Gyo) de las entidades
 * cercanas.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class NenClientGameEvents {

    private NenClientGameEvents() {}

    /** El rumbo es de esta partida: al volver a entrar lo manda el servidor. */
    @SubscribeEvent
    public static void onLeave(final ClientPlayerNetworkEvent.LoggingOut event) {
        ClientNenData.clearGpsTarget();
        ClientNenData.setStory(null);
        ClientNenData.setSignal(null);
        ClientNenData.setAlarm(null);
        ClientNenData.setTomb(null);
        com.myhunterxh.client.hud.MissionOverlay.forget();
    }

    /** Las teclas de la barra: un Hatsu por cada ranura que tenga y, si sobra la novena, la Mau. */
    private static final int SLOTS = Loadout.MOST;

    /** Estado de teclas de hotbar el tick anterior, para detectar flancos (pulsar/soltar). */
    private static final boolean[] prevSlotDown = new boolean[SLOTS];

    /**
     * En "modo Nen" intercepta las teclas 1-9 ANTES de que Minecraft procese la hotbar
     * (ClientTickEvent.Pre): bloquea el cambio de objeto y lanza el hatsu equipado, o la Mau con la 9 si no lleva ahí otro Hatsu. Las
     * técnicas CARGABLES se mantienen pulsadas para cargar y se lanzan al soltar; las demás
     * se lanzan al instante.
     */
    @SubscribeEvent
    public static void onClientTickPre(final ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            NenCombatBar.stopCharge();
            NenCombatBar.clearArmed();
            return;
        }
        if (mc.player.isAlive()) NenCombatBar.tickArmed();
        else NenCombatBar.clearArmed();
        INenCapability cap = mc.player.getData(ModCapabilities.NEN);
        boolean usable = mc.screen == null && NenCombatBar.isActive() && !ClientFusion.isFused() && !ClientForm.isWorn() // con otro cuerpo, la barra no es la de los Hatsus
                && cap != null && cap.isNenUnlocked() && !EyeCamera.isOut(); // con el Ojo suelto fuera, el cuerpo no hace nada

        // Carga en curso: si se soltó la tecla (o ya no se puede usar) -> lanzar/cancelar.
        if (NenCombatBar.isCharging()) {
            int slot = NenCombatBar.chargingSlot();
            String id = (cap != null && slot < cap.getEquippedHatsus().size())
                    ? cap.getEquippedHatsus().get(slot) : "";
            boolean keyDown = usable && isSlotKeyDown(mc, slot);
            if (!keyDown || id == null || id.isEmpty()) {
                int ticks = NenCombatBar.stopCharge();
                if (usable && id != null && !id.isEmpty()) {
                    PacketDistributor.sendToServer(new ChargedHatsuPacket(id, ticks));
                    CastPoses.awaitServer(mc.player);
                } else {
                    PacketDistributor.sendToServer(new StopCastPacket());
                    CastPoses.stopLocal(mc.player);
                }
            } else {
                NenCombatBar.tickCharge();
            }
        }

        // Casteo en curso (canalizada / tiempo de conjuro).
        if (NenCombatBar.isCasting()) {
            int slot = NenCombatBar.castingSlot();
            String id = (cap != null && slot < cap.getEquippedHatsus().size())
                    ? cap.getEquippedHatsus().get(slot) : "";
            boolean keyDown = usable && isSlotKeyDown(mc, slot);
            if (NenCombatBar.castReachedFull()) {
                // CAST_TIME completada: el servidor la dispara sola; dejamos de reflejarla.
                NenCombatBar.stopCast();
                CastPoses.awaitServer(mc.player);
            } else if (!keyDown || id == null || id.isEmpty()) {
                // Soltar: termina la canalizacion o cancela el conjuro.
                NenCombatBar.stopCast();
                PacketDistributor.sendToServer(new StopCastPacket());
                CastPoses.stopLocal(mc.player);
            } else {
                NenCombatBar.tickCast();
            }
        }

        if (!usable) {
            java.util.Arrays.fill(prevSlotDown, EyeCamera.isOut()); // la tecla que trae el ojo de vuelta no lo lanza otra vez
            return;
        }

        int slots = Math.min(SLOTS, mc.options.keyHotbarSlots.length);
        // Bloquea el cambio de objeto vanilla mientras el modo Nen está activo.
        for (int i = 0; i < slots; i++) {
            while (mc.options.keyHotbarSlots[i].consumeClick()) { /* drenar */ }
        }

        List<String> equipped = cap.getEquippedHatsus();
        boolean charging = NenCombatBar.isCharging();
        boolean casting = NenCombatBar.isCasting();
        for (int i = 0; i < slots; i++) {
            boolean down = isSlotKeyDown(mc, i);
            boolean prev = prevSlotDown[i];
            prevSlotDown[i] = down;
            if (charging || casting || !down || prev) continue; // solo flanco de subida y sin cast activo
            if (i >= equipped.size()) {
                MauWheel.fire(cap);
                continue;
            }

            String id = equipped.get(i);
            if (id == null || id.isEmpty()) continue;
            HatsuTechnique tech = com.myhunterxh.hatsu.custom.HatsuLookup.resolve(cap, id);
            // Agachado, el que sabe hacer varias cosas pregunta cuál: se puede elegir aunque esté en recarga.
            if (tech != null && mc.player.isShiftKeyDown() && !com.myhunterxh.hatsu.matter.Shape.of(id).isEmpty()) {
                mc.setScreen(new com.myhunterxh.client.screen.ShapeScreen(tech));
                return;
            }
            if (tech == null || cap.getHatsuCooldown(id) > 0) continue;

            switch (tech.castMode()) {
                case CHARGE -> {
                    NenCombatBar.startCharge(i, tech.maxChargeTicks());
                    charging = true;
                    PacketDistributor.sendToServer(new StartChargePacket(id));
                    CastPoses.startLocal(mc.player, cap, tech, Phase.CHARGE, tech.maxChargeTicks());
                }
                case CHANNELED -> {
                    int max = tech.maxChannelTicks() > 0
                            ? tech.maxChannelTicks() : NenConfig.COMMON.hatsuChannelMaxTicks.get();
                    NenCombatBar.startCast(i, max, true);
                    casting = true;
                    CastPoses.startLocal(mc.player, cap, tech, Phase.CHANNEL, max);
                    PacketDistributor.sendToServer(new StartCastPacket(id));
                }
                case CAST_TIME -> {
                    int max = tech.castTimeTicks() > 0
                            ? tech.castTimeTicks() : NenConfig.COMMON.hatsuCastTimeTicks.get();
                    NenCombatBar.startCast(i, max, false);
                    casting = true;
                    CastPoses.startLocal(mc.player, cap, tech, Phase.CHARGE, max);
                    PacketDistributor.sendToServer(new StartCastPacket(id));
                }
                default -> PacketDistributor.sendToServer(new ActivateHatsuPacket(id));
            }
        }
    }

    /**
     * En "modo Nen" oculta la hotbar de objetos vanilla: la barra de Hatsus (que dibuja
     * {@code NenHudRenderer}) ocupa su lugar (swap estilo Mine Piece). Solo cancela la capa
     * de la hotbar; vida/hambre/exp siguen visibles.
     */
    @SubscribeEvent
    public static void onRenderGuiLayer(final RenderGuiLayerEvent.Pre event) {
        boolean form = ClientForm.isWorn();
        if (!form && !NenCombatBar.isActive()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        // Con otro cuerpo, en el sitio de la experiencia va lo que queda. De viaje se siguen viendo los objetos, aunque no se usen.
        if (event.getName().equals(VanillaGuiLayers.HOTBAR) && (!form || ClientForm.isFighting()) || (form || ClientFusion.isFused())
                && (event.getName().equals(VanillaGuiLayers.EXPERIENCE_BAR) || event.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL))) {
            event.setCanceled(true);
        }
    }

    /** El chat pasa por encima del medallón de aura en vez de taparlo. Con el chat abierto no hace falta: el medallón se aparta. */
    @SubscribeEvent
    public static void onChatPosition(final net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.Chat event) {
        var window = event.getWindow();
        event.setPosY(com.myhunterxh.client.hud.AuraMedallion.chatBottom(window.getGuiScaledWidth(), window.getGuiScaledHeight(), event.getPosY()));
    }

    /** Enciende o apaga la Mau o el Shu. */
    public static void flip(QuickUse what) {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap != null) PacketDistributor.sendToServer(new QuickUsePacket(what, !what.isOff(cap)));
    }

    /** True si la tecla de hotbar de la ranura {@code i} está físicamente pulsada. */
    private static boolean isSlotKeyDown(Minecraft mc, int i) {
        if (i < 0 || i >= mc.options.keyHotbarSlots.length) return false;
        InputConstants.Key key = mc.options.keyHotbarSlots[i].getKey();
        if (key.getType() != InputConstants.Type.KEYSYM
                || key.getValue() == InputConstants.UNKNOWN.getValue()) {
            return false;
        }
        return InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getValue());
    }

    @SubscribeEvent
    public static void onClientTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        CastPoses.tick(mc);
        com.myhunterxh.client.pose.RestPoses.tick(mc);
        com.myhunterxh.client.render.Trails.tick(mc);
        com.myhunterxh.client.speech.ClientSpeech.tick(mc);
        if (mc.player == null || mc.level == null) return;

        // Agilidad 60: doble toque lateral o atrás para esquivar.
        DodgeInput.tick(mc);
        BootsInput.tick(mc);
        com.myhunterxh.client.render.MineralVeil.tick(mc);

        // Barra de combate de Hatsu: alterna el "modo Nen" de la hotbar (las teclas
        // pasan a lanzar los hatsus equipados). No abre ninguna pantalla -> no bloquea la cámara.
        while (NenKeyMappings.HATSU_BAR.consumeClick()) {
            if (mc.screen == null) {
                INenCapability barCap = mc.player.getData(ModCapabilities.NEN);
                if (barCap != null && barCap.isNenUnlocked()) {
                    NenCombatBar.toggle();
                } else {
                    NenCombatBar.setActive(false);
                }
            }
        }

        // Loadout / Árbol de Hatsus: solo si ya has desbloqueado el Árbol (Nen + progreso).
        while (NenKeyMappings.HATSU_LOADOUT.consumeClick()) {
            if (mc.screen == null) {
                INenCapability loadCap = mc.player.getData(ModCapabilities.NEN);
                if (loadCap != null && loadCap.isNenUnlocked()) {
                    if (loadCap.isHatsuTreeUnlocked()) {
                        mc.setScreen(new HatsuLoadoutScreen());
                    } else {
                        mc.player.displayClientMessage(
                                net.minecraft.network.chat.Component.translatable(
                                        "hatsu.myhunterxh.tree_locked"), true);
                    }
                }
            }
        }

        // Tecla de bestia: sola invoca, con agacharse da una orden y con Control abre la colección.
        // A quien tiene la forma de su raza le vale además para transformarse, manteniéndola.
        while (NenKeyMappings.NEN_BEAST.consumeClick()) {
            if (net.minecraft.client.gui.screens.Screen.hasControlDown()) {
                if (mc.screen == null) mc.setScreen(new com.myhunterxh.client.screen.BeastScreen(null));
                continue;
            }
            if (com.myhunterxh.client.race.form.FormInput.takes(mc)) continue;
            PacketDistributor.sendToServer(new com.myhunterxh.network.NenBeastPacket(
                    mc.player.isShiftKeyDown()
                            ? com.myhunterxh.network.NenBeastPacket.Action.COMMAND_ATTACK
                            : com.myhunterxh.network.NenBeastPacket.Action.TOGGLE));
        }

        // Fundirse con la bestia; agachado, su ficha. Si quedó algo por elegir al renacer, lo abre.
        while (NenKeyMappings.INNATE.consumeClick()) {
            INenCapability innateCap = mc.player.getData(ModCapabilities.NEN);
            if (mc.screen == null && mc.player.isShiftKeyDown() && innateCap.fusion().pair() != null) {
                mc.setScreen(new com.myhunterxh.client.screen.FusionScreen(innateCap.fusion().pair()));
            } else if (mc.screen == null && com.myhunterxh.nen.innate.Recall.mustChoose(innateCap)) mc.setScreen(new com.myhunterxh.client.screen.RecallScreen());
            else PacketDistributor.sendToServer(new com.myhunterxh.network.InnateUsePacket());
        }

        // Equipo del Cazador, y cambiar de barra de Hatsus si se tiene la Memoria de combate.
        while (NenKeyMappings.GEAR.consumeClick()) if (mc.screen == null) com.myhunterxh.client.screen.GearScreen.open(mc);
        while (NenKeyMappings.LOADOUT.consumeClick()) {
            PacketDistributor.sendToServer(new com.myhunterxh.network.PrestigeActionPacket(com.myhunterxh.network.PrestigeActionPacket.Kind.LOADOUT, ""));
        }

        // Teclas (consumiendo el click para evitar repeticiones).
        while (NenKeyMappings.SPEECH_NEXT.consumeClick()) com.myhunterxh.client.speech.ClientSpeech.next();
        while (NenKeyMappings.QUICK_MAU.consumeClick()) flip(QuickUse.MAU);
        while (NenKeyMappings.QUICK_SHU.consumeClick()) flip(QuickUse.SHU);
        while (NenKeyMappings.TOGGLE_AURA.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.TOGGLE_AURA));
        }
        while (NenKeyMappings.TEN.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.TEN));
        }
        while (NenKeyMappings.REN.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.REN));
        }
        while (NenKeyMappings.ZETSU.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.ZETSU));
        }
        while (NenKeyMappings.KO.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.KO));
        }
        while (NenKeyMappings.KEN.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.KEN));
        }
        while (NenKeyMappings.EN.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.EN));
        }
        while (NenKeyMappings.GYO.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.GYO));
        }
        while (NenKeyMappings.RYU.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.RYU));
        }
        while (NenKeyMappings.IN.consumeClick()) {
            PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.IN));
        }

        // Partículas de imbue en el item principal (efecto Haki visual).
        if (mc.level != null) {
            ItemStack held = mc.player.getMainHandItem();
            long gt = mc.level.getGameTime();
            if (NenImbuedItem.isImbued(held, gt) && gt % 3 == 0) {
                NenType nt = NenImbuedItem.imbuedType(held);
                DustParticleOptions dust = Dust.of(nt.getColor(), 0.8F);
                Vec3 pos = mc.player.getEyePosition().subtract(0, 0.6, 0)
                        .add(mc.player.getLookAngle().scale(0.5));
                mc.level.addParticle(dust, pos.x, pos.y, pos.z,
                        (mc.player.getRandom().nextDouble() - 0.5) * 0.15,
                        (mc.player.getRandom().nextDouble() - 0.5) * 0.15,
                        (mc.player.getRandom().nextDouble() - 0.5) * 0.15);
            }
        }

        if (mc.isPaused()) return;
        double radius = 24.0;

        // En: resaltado de percepcion de las entidades con aura dentro del radio (solo este cliente).
        INenCapability localCap = mc.player.getData(ModCapabilities.NEN);
        if (localCap != null && localCap.isEnActive()) {
            double enRadius = EnHandler.perceptionRadius(localCap);
            for (LivingEntity entity : mc.level.getEntitiesOfClass(LivingEntity.class,
                    mc.player.getBoundingBox().inflate(enRadius))) {
                if (entity == mc.player) continue;
                AuraParticleHandler.emitEnHighlight(entity);
            }
        }

        // Gyo: revela auras ocultas (incluido Zetsu) y el tipo de las entidades cercanas.
        if (localCap != null && GyoHandler.isActive(localCap)) {
            for (LivingEntity entity : mc.level.getEntitiesOfClass(LivingEntity.class,
                    mc.player.getBoundingBox().inflate(radius))) {
                if (entity == mc.player || com.myhunterxh.client.aura.AuraRenderer.shows(entity)) continue;
                AuraParticleHandler.emitGyoReveal(entity);
            }
        }
    }
}
