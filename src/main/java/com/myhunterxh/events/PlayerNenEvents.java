package com.myhunterxh.events;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.nen.system.NenCombat;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.NenRegeneration;
import com.myhunterxh.nen.technique.EnHandler;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.nen.technique.Hiding;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.nen.technique.RenHandler;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Eventos por jugador: tick de aura, interrupcion de Ren, comprobacion de Colapso
 * y sincronizacion al entrar/reaparecer. Solo actua en el servidor.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class PlayerNenEvents {

    private PlayerNenEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(final PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        INenCapability cap = NenCapabilityProvider.get(serverPlayer);
        if (!cap.isNenUnlocked()) return;

        boolean changed = false;

        // Duracion/cooldown del buff de Ren.
        changed |= RenHandler.tick(serverPlayer, cap);

        // Cooldown de Ko.
        changed |= KoHandler.tick(serverPlayer, cap);

        // Guardias: el destello del Ko, y el aura que recupera escondido en plena pelea.
        com.myhunterxh.nen.guard.Guard.tick(serverPlayer, cap);

        // Duracion/cooldown de Gyo.
        changed |= GyoHandler.tick(cap);

        // Zetsu: quien lo iba siguiendo lo pierde.
        Hiding.tick(serverPlayer);

        // Ojo de Aura: latido y cierre de los nodos (antes de que bajen las recargas).
        changed |= com.myhunterxh.nen.system.AuraEye.tick(serverPlayer, cap);

        // In preparado: la cuenta atrás para lanzar algo escondido.
        changed |= com.myhunterxh.nen.in.InHandler.tick(serverPlayer, cap);

        // Cooldowns de tecnicas Hatsu (el sync periodico actualiza el HUD/rueda).
        if (!cap.getHatsuCooldowns().isEmpty()) {
            cap.getHatsuCooldowns().replaceAll((id, t) -> t - 1);
            cap.getHatsuCooldowns().values().removeIf(t -> t <= 0);
        }

        // Técnicas en dos toques: ventana, objetivo enganchado y recarga al soltarse.
        changed |= com.myhunterxh.hatsu.TwoStep.tick(serverPlayer, cap);

        // Juramentos "una vez por combate": mantener/reiniciar según el estado de combate.
        com.myhunterxh.hatsu.custom.CustomHatsuCast.tickCombatReset(cap);

        // Casteo en curso (canalizadas / tiempo de conjuro): el servidor procesa el efecto y el aura.
        com.myhunterxh.hatsu.HatsuCasting.serverTick(serverPlayer, cap);

        // Regeneracion/consumo de aura.
        boolean auraMoved = NenRegeneration.tick(serverPlayer, cap);

        // Colapso de aura si el aura activa cae a 0.
        if (cap.isNenActivated() && cap.getCurrentAura() <= 0.0F) {
            NenCombat.checkCollapse(serverPlayer, cap);
            changed = true;
        }

        // El contorno brillante, si está puesto en la configuración.
        com.myhunterxh.nen.system.NenAuraGlow.tick(serverPlayer, cap);

        // El anillo del En.
        com.myhunterxh.nen.system.NenAuraVfx.tick(serverPlayer, cap);

        // En: aplica Glowing a entidades cercanas cada segundo para que el jugador las vea
        // a través de paredes/oscuridad. También visible para otros con Gyo activo.
        if (serverPlayer.tickCount % 20 == 0 && cap.isEnActive()) {
            double enRadius = EnHandler.perceptionRadius(cap);
            for (LivingEntity nearby : serverPlayer.serverLevel().getEntitiesOfClass(
                    LivingEntity.class, serverPlayer.getBoundingBox().inflate(enRadius),
                    e -> e != serverPlayer)) {
                nearby.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
            }
        }

        // Rol de cazador: efectos pasivos por prestigio (Medico regenera, Buscador ve de noche).
        com.myhunterxh.profession.Professions.tick(serverPlayer, cap);

        // Bonus pasivo de combate por ser usuario de Nen (escala con tier y fracción de aura).
        if (serverPlayer.tickCount % 10 == 0) {
            com.myhunterxh.nen.system.NenAttributes.update(serverPlayer, cap);
            com.myhunterxh.nen.system.HunterAttributes.apply(serverPlayer, cap);
            // Gyo: lee al rival que tienes delante (su hexágono y su veredicto) y se lo manda al HUD.
            if (cap.getGyoActiveTicks() > 0) com.myhunterxh.nen.system.RivalSheets.sendReading(serverPlayer, cap);
        }

        // Clan: pasivas tematicas por tick (Zoldyck purga veneno, Biscuit cura, Nostrade percibe).
        com.myhunterxh.nen.system.ClanPassives.tick(serverPlayer, cap);

        // XP por dominio del aura: rellena el presupuesto de XP-por-dano y premia el mantener tecnicas.
        if (serverPlayer.tickCount % 20 == 0) {
            changed |= com.myhunterxh.nen.system.NenXp.tickRefill(cap);
            // Gyo: el aura de los grupos que haya cerca.
            if (cap.getGyoActiveTicks() > 0) com.myhunterxh.nen.system.GroupAuras.send(serverPlayer);
            // Atributos: lo que se entrena con el tiempo, puntos nuevos y aviso de espalda.
            com.myhunterxh.nen.system.AttributeBonuses.tickSecond(serverPlayer, cap);
            com.myhunterxh.nen.skills.SkillNews.check(serverPlayer, cap);
            com.myhunterxh.expedition.ActThree.check(serverPlayer, cap);
            // Pruebas de estrella, y lo que llega con la primera: el estandarte del clan y la túnica.
            changed |= com.myhunterxh.nen.system.StarTrials.check(serverPlayer, cap);
            com.myhunterxh.company.Clans.invite(serverPlayer);
            com.myhunterxh.robe.Robes.gift(serverPlayer);
            com.myhunterxh.story.StoryGuide.check(serverPlayer, cap);
            // Logros de Nen: comprobacion de hitos una vez por segundo.
            changed |= com.myhunterxh.nen.system.NenAchievements.check(serverPlayer, cap);
            // Las Maus que podía llevar cualquiera pasan a las de su tipo, en cuanto se sabe cuál es.
            changed |= com.myhunterxh.nen.mau.MauUnlocks.settle(cap);
            // Ciencia Quimera: entrega de la Mesa de Alquimia al desbloquear el Árbol de Hatsus.
            changed |= com.myhunterxh.quimera.QuimeraGrant.check(serverPlayer, cap);
            // Creador de Hatsus: se abre con uno de los tres primeros jefes; los huecos, por nivel.
            changed |= com.myhunterxh.hatsu.custom.HatsuCreatorUnlock.update(serverPlayer, cap);
            // Renacido: despierta lo que recuerda y el Hatsu que sobrevivió, cada uno con su estrella.
            changed |= Recall.tickSecond(serverPlayer, cap);
            com.myhunterxh.prestige.Keepsakes.tickSecond(serverPlayer, cap);
            com.myhunterxh.quimera.Preps.tickSecond(serverPlayer, cap);
        }
        changed |= com.myhunterxh.nen.system.NenXp.tickSustain(cap, serverPlayer.tickCount);
        // Gon avisa la primera vez que sostienes Ren: también da XP.
        if (cap.getActiveTechnique() == com.myhunterxh.nen.NenTechnique.REN) {
            com.myhunterxh.story.Tutorial.once(serverPlayer, "ren_xp",
                    "§a[Gon] §fMantener el Ren (R) también te da XP de Cazador con el tiempo.");
        }

        // Meditacion sobre la Piedra de Meditacion (agachado y quieto): regen de aura + XP.
        changed |= com.myhunterxh.nen.system.NenMeditation.tick(serverPlayer, cap);

        // Cooldown de sparring (descanso entre duelos).
        if (cap.getSparCooldownTicks() > 0) {
            cap.setSparCooldownTicks(cap.getSparCooldownTicks() - 1);
            if (cap.getSparCooldownTicks() == 0) changed = true;
        }

        // Forajido: la recompensa por su cabeza se enfria con el tiempo (cada 10 s).
        if (serverPlayer.tickCount % 200 == 0
                && com.myhunterxh.nen.system.OutlawBounty.decay(cap)) {
            com.myhunterxh.nen.system.OutlawBounty.apply(serverPlayer, cap);
            changed = true;
        }

        // Fundido con una bestia: lo que tenga en marcha y sus recargas.
        com.myhunterxh.fusion.Fusions.tick(serverPlayer, cap);
        // Con la forma de su raza, o transformándose.
        com.myhunterxh.race.form.Forms.tick(serverPlayer, cap);

        // Bestia de Nen: mantenimiento de aura por segundo mientras esta activa.
        if (serverPlayer.tickCount % 20 == 0) {
            com.myhunterxh.entity.NenBeasts.upkeep(serverPlayer, cap);
            com.myhunterxh.beast.BeastBonds.tick(serverPlayer, cap);
        }

        // Limpia el tinte/imbuición de la mano cuando el aura del item ha expirado.
        net.minecraft.world.item.ItemStack held = serverPlayer.getMainHandItem();
        if (com.myhunterxh.items.NenImbuedItem.hasImbue(held)
                && !com.myhunterxh.items.NenImbuedItem.isImbued(held, serverPlayer.level().getGameTime())) {
            com.myhunterxh.items.NenImbuedItem.clearImbue(held);
        }

        // Shu (周): alcance base + utilidad extra de las armas del mod con Shu activo (genérico).
        com.myhunterxh.nen.system.ShuAttributes.tick(serverPlayer);

        // Ciencia Quimera: carga de viales con Ren (cristal -> tu tipo -> afín) en mano o en el suelo.
        com.myhunterxh.quimera.AuraVialCharging.tick(serverPlayer, cap);

        // Sincroniza periodicamente o cuando hay cambios relevantes.
        // El aura se mueve casi siempre: cinco veces por segundo bastan para verla subir sin mandar todo cada tick.
        if (changed || auraMoved && serverPlayer.tickCount % 4 == 0 || serverPlayer.tickCount % 20 == 0) {
            NenCapabilityProvider.sync(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onLogin(final PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            INenCapability cap = NenCapabilityProvider.get(player);
            com.myhunterxh.nen.system.StarTrials.enroll(cap);
            NenProgression.recalculate(cap);
            // Red de seguridad: un Transmutador sin afinidad (saves antiguos, comandos) despierta una.
            com.myhunterxh.nen.system.NenAssignment.ensureAffinity(cap, player.getRandom());
            // Re-aplica los modificadores de atributo del rol y del clan (no persisten entre sesiones).
            com.myhunterxh.profession.Professions.apply(player, cap);
            com.myhunterxh.nen.system.ClanAttributes.apply(player, cap.getHunterClan());
            com.myhunterxh.nen.system.OutlawBounty.apply(player, cap);
            com.myhunterxh.nen.system.TalismanAttributes.apply(player, cap);
            com.myhunterxh.nen.system.RelicAttributes.apply(player, cap);
            com.myhunterxh.nen.system.NenAttributes.update(player, cap);
            com.myhunterxh.nen.system.HunterAttributes.apply(player, cap);
            NenCapabilityProvider.sync(player);
            com.myhunterxh.network.HuntSyncPacket.send(player);
            com.myhunterxh.network.PrestigeSyncPacket.send(player);
            com.myhunterxh.network.ExpeditionSyncPacket.send(player);
            com.myhunterxh.nameless.NamelessTrip.sync(player, "");
            com.myhunterxh.fusion.Fusions.sync(player);
            com.myhunterxh.race.form.Forms.sync(player);

            // Mundo nuevo / personaje sin crear: abre la creación de personaje automáticamente.
            if (!cap.isCharacterCreated()) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new com.myhunterxh.network.OpenCharacterCreationPacket());
            } else if (Recall.mustChoose(cap)) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, com.myhunterxh.network.RebornPacket.CHOOSE);
            }
        }
    }

    @SubscribeEvent
    public static void onRespawn(final PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // copyOnDeath ya preserva los datos; recalculamos derivados y sincronizamos.
            INenCapability cap = NenCapabilityProvider.get(player);
            NenProgression.recalculate(cap);
            com.myhunterxh.profession.Professions.apply(player, cap);
            com.myhunterxh.nen.system.ClanAttributes.apply(player, cap.getHunterClan());
            com.myhunterxh.nen.system.OutlawBounty.apply(player, cap);
            com.myhunterxh.nen.system.TalismanAttributes.apply(player, cap);
            com.myhunterxh.nen.system.RelicAttributes.apply(player, cap);
            com.myhunterxh.nen.system.NenAttributes.update(player, cap);
            com.myhunterxh.nen.system.HunterAttributes.apply(player, cap);
            NenCapabilityProvider.sync(player);
            com.myhunterxh.network.HuntSyncPacket.send(player);
            com.myhunterxh.network.PrestigeSyncPacket.send(player);
            com.myhunterxh.network.ExpeditionSyncPacket.send(player);
            com.myhunterxh.nameless.NamelessTrip.sync(player, "");
            com.myhunterxh.fusion.Fusions.sync(player);
            com.myhunterxh.race.form.Forms.sync(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            com.myhunterxh.nen.system.NenAuraGlow.clear(player);
            com.myhunterxh.hatsu.CastAnim.forget(player);
        }
    }

    @SubscribeEvent
    public static void onChangeDimension(final PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            NenCapabilityProvider.sync(player);
            com.myhunterxh.network.HuntSyncPacket.send(player);
            com.myhunterxh.network.PrestigeSyncPacket.send(player);
            com.myhunterxh.network.ExpeditionSyncPacket.send(player);
            com.myhunterxh.nameless.NamelessTrip.sync(player, "");
            com.myhunterxh.fusion.Fusions.sync(player);
            com.myhunterxh.race.form.Forms.sync(player);
        }
    }
}
