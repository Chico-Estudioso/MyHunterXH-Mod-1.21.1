package com.myhunterxh.nen.system;

import com.myhunterxh.coliseum.ColiseumTravel;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.foe.Schools;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Coliseo del Cielo (Heavens Arena): combates por pisos contra retadores generados.
 * Reutiliza el duelo no letal de {@link NenMentor} (KO sin muerte) y, al ganar, sube de
 * piso y paga Jenny + XP de Cazador. Toda la logica es de servidor.
 */
public final class HeavensArena {

    private HeavensArena() {}

    /** Un luchador del Coliseo: quién es y de quién toma el tipo, el rango y la manera de pelear. Su nombre está en {@code arena.myhunterxh.fighter.<id>} y su skin, en {@code coliseo/<id>.png}. */
    private record Fighter(String id, Supplier<EntityType<MentorEntity>> like) {
        String skin() { return SKINS + id; }
        Component name() { return Component.translatable("arena.myhunterxh.fighter." + id); }
    }

    /** Dónde están sus skins, dentro de {@code textures/entity}. */
    public static final String SKINS = "coliseo/";

    private static final List<Fighter> TIER1 = List.of(
            new Fighter("pecho_palomo", ModEntities.GON),
            new Fighter("talon_de_aquiles", ModEntities.KILLUA),
            new Fighter("bigote_manillar", ModEntities.LEORIO),
            new Fighter("don_cejon", ModEntities.KURAPIKA),
            new Fighter("don_desparejado", ModEntities.ILLUMI),
            new Fighter("trenza_kilometrica", ModEntities.PAIRO));
    private static final List<Fighter> TIER2 = List.of(
            new Fighter("patillas_de_hacha", ModEntities.BISCUIT),
            new Fighter("nariz_faro", ModEntities.HISOKA),
            new Fighter("cresta_en_llamas", ModEntities.RAZOR),
            new Fighter("barba_escoba", ModEntities.SHIZUKU),
            new Fighter("musculo_y_medio", ModEntities.POUF));
    private static final List<Fighter> TIER3 = List.of(
            new Fighter("puno_sandia", ModEntities.UVOGIN),
            new Fighter("conde_dienton", ModEntities.SILVA),
            new Fighter("rodillas_de_oro", ModEntities.MOREL),
            new Fighter("ojo_de_plato", ModEntities.NEFERPITOU));

    /** Contra quién toca en ese piso: siempre el mismo para cada cual, y nunca dos veces seguidas. Null es Hisoka, en persona. */
    private static Fighter pickOpponent(UUID who, int floor) {
        NenConfig cfg = NenConfig.COMMON;
        if (floor == cfg.arenaNenFloor.get()) return null;
        List<Fighter> tier = floor >= cfg.arenaNenFloor.get() ? TIER3 : floor >= cfg.arenaTier2Floor.get() ? TIER2 : TIER1;
        return tier.get(Math.floorMod(who.hashCode() + floor, tier.size()));
    }

    /** Quien espera en un piso: cómo se pide para dibujarlo en una pantalla ({@code GuiActor}) y su nombre. */
    public record Rival(String face, Component name) {}

    /** Los quince, para las fotos y las pruebas. */
    public static List<Rival> fighters() { return Stream.of(TIER1, TIER2, TIER3).flatMap(List::stream).map(HeavensArena::shown).toList(); }

    private static Rival shown(Fighter f) { return new Rival(BuiltInRegistries.ENTITY_TYPE.getKey(f.like.get()).getPath() + "#" + f.skin(), f.name()); }

    public static Rival rival(UUID who, int floor) {
        Fighter f = pickOpponent(who, floor);
        return f == null ? new Rival("hisoka", ModEntities.HISOKA.get().getDescription()) : shown(f);
    }

    /** Lo que paga ese piso: Jenny y experiencia. */
    public static int jenny(int floor) { return NenConfig.COMMON.arenaJennyBase.get() + floor * NenConfig.COMMON.arenaJennyPerFloor.get(); }
    public static int xp(int floor) { return NenConfig.COMMON.arenaXpBase.get() + floor * NenConfig.COMMON.arenaXpPerFloor.get(); }

    /** Lo que cuenta un piso: hasta {@code late_from} uno cada uno, y a partir de ahí, una parte. Si subiera siempre igual, arriba no habría quien aguantara un golpe. */
    private static double climb(int floor) {
        int from = NenConfig.COMMON.arenaLateFrom.get();
        return Math.min(floor, from) + Math.max(0, floor - from) * NenConfig.COMMON.arenaLate.get();
    }

    /** Por cuánto se multiplican la vida y el golpe de quien espera en ese piso. */
    public static double health(int floor) { return healthFor(climb(floor)); }
    public static double blow(int floor) { return blowFor(climb(floor)); }

    private static double healthFor(double steps) { return NenConfig.COMMON.arenaHpBase.get() * (1.0 + steps * NenConfig.COMMON.arenaHpPerFloor.get()); }
    private static double blowFor(double steps) { return NenConfig.COMMON.arenaDmgBase.get() * (1.0 + steps * NenConfig.COMMON.arenaDmgPerFloor.get()); }

    /** Lo mismo para un duelo con un instructor: lo que pediría el Coliseo a alguien de ese nivel. */
    public static double healthAt(int level) { return healthFor(steps(level)); }
    public static double blowAt(int level) { return blowFor(steps(level)); }
    private static double steps(int level) { return Math.max(0, level - NenConfig.COMMON.rivalFrom.get()) * NenConfig.COMMON.rivalStep.get(); }

    /** Piso que el jugador disputaria en el proximo combate (el siguiente al superado). */
    public static int nextFloor(INenCapability cap) {
        return Math.max(1, cap.getArenaFloor() + 1);
    }

    /** Pide un combate: hay que estar en el Coliseo. Quien administra el mundo puede pelear donde quiera con {@code /arena fight}. */
    public static void requestBout(ServerPlayer player) {
        NenConfig cfg = NenConfig.COMMON;
        INenCapability cap = NenCapabilityProvider.get(player);
        if (!cap.isNenUnlocked()) {
            player.displayClientMessage(Component.translatable("arena.myhunterxh.need_nen"), true);
            return;
        }
        if (Sparring.isSparring(player)) {
            player.displayClientMessage(Component.translatable("arena.myhunterxh.in_combat"), true);
            return;
        }
        if (cap.getSparCooldownTicks() > 0) {
            int secs = (cap.getSparCooldownTicks() + 19) / 20;
            player.displayClientMessage(Component.translatable("arena.myhunterxh.cooldown", secs), true);
            return;
        }
        int floor = nextFloor(cap);
        if (floor > cfg.arenaMaxFloor.get()) {
            player.displayClientMessage(Component.translatable("arena.myhunterxh.summit"), true);
            return;
        }
        boolean useNen = floor >= cfg.arenaNenFloor.get();
        // Pisos de Nen (200+): solo Cazadores titulados pueden competir.
        if (useNen && cap.getHunterRank().ordinal() < HunterRank.HUNTER.ordinal()) {
            player.displayClientMessage(Component.translatable("arena.myhunterxh.nen_floors",
                    cfg.arenaNenFloor.get()), true);
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) return;
        BlockPos pos = player.blockPosition().relative(player.getDirection(), 3);
        if (ColiseumTravel.isInside(player)) {
            pos = ColiseumTravel.toRing(player);
            if (pos == null) {
                player.displayClientMessage(Component.translatable("arena.myhunterxh.full"), true);
                return;
            }
        } else if (!player.hasPermissions(2)) {
            player.displayClientMessage(Component.translatable("arena.myhunterxh.come"), true);
            return;
        }

        // Al llegar a los pisos de Nen espera Hisoka, en persona. Los demás son luchadores de la casa.
        Fighter fighter = pickOpponent(player.getUUID(), floor);
        MentorEntity opp = (fighter == null ? ModEntities.HISOKA : fighter.like).get().spawn(level, pos, MobSpawnType.EVENT);
        if (opp != null && fighter != null) opp.disguise(fighter.skin(), fighter.name());
        if (opp == null) {
            player.displayClientMessage(Component.translatable("arena.myhunterxh.no_space"), true);
            return;
        }
        opp.school(Schools.floor(floor, fighter == null ? null : fighter.id()), fighter == null ? null : Schools.habits(fighter.id()));
        if (!opp.startArenaBout(player, health(floor), blow(floor), useNen)) {
            opp.discard();
            return;
        }
        Component suffix = useNen ? Component.translatable("arena.myhunterxh.nen_user_suffix")
                : Component.empty();
        player.displayClientMessage(Component.translatable("arena.myhunterxh.bout_start",
                floor, opp.getDisplayName(), suffix), false);
        level.playSound(null, player.blockPosition(),
                ModSounds.vanilla("ui.toast.challenge_complete"), SoundSource.PLAYERS, 0.5F, 0.8F);
    }

    /** Resuelve el fin de un combate de arena: aplica cooldown y, si gano, sube de piso y paga. */
    public static void onBoutEnd(ServerPlayer player, NenMentor opp, boolean win, int durationTicks) {
        NenConfig cfg = NenConfig.COMMON;
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.setSparCooldownTicks(cfg.arenaCooldownTicks.get());
        Component foe = opp.getDisplayName();

        if (win) {
            cap.addArenaFloor(1);
            HunterAttributes.train(player, cap, com.myhunterxh.nen.HunterAttribute.RESISTENCIA,
                    cfg.attrEffortArena.get());
            int floor = cap.getArenaFloor();
            int jenny = jenny(floor);
            cap.addJenny(jenny);
            int xp = cap.addHunterXP(xp(floor));
            NenProgression.recalculate(cap);
            player.displayClientMessage(Component.translatable("arena.myhunterxh.win",
                    foe, floor, jenny, xp), false);
            player.level().playSound(null, player.blockPosition(),
                    ModSounds.vanilla("ui.toast.challenge_complete"), SoundSource.PLAYERS, 0.8F, 1.2F);
        } else {
            player.setHealth(Math.max(player.getHealth(), player.getMaxHealth() * cfg.arenaLoserHealth.get().floatValue()));
            player.displayClientMessage(Component.translatable("arena.myhunterxh.lose",
                    foe, nextFloor(cap)), false);
        }
        ColiseumTravel.scored(player, cap, win);
        NenCapabilityProvider.sync(player);
    }

    /** Muestra el estado del Coliseo (piso superado y recompensa del proximo combate). */
    public static void sendStatus(ServerPlayer player) {
        NenConfig cfg = NenConfig.COMMON;
        INenCapability cap = NenCapabilityProvider.get(player);
        int floor = cap.getArenaFloor();
        int next = floor + 1;
        if (next > cfg.arenaMaxFloor.get()) {
            player.displayClientMessage(Component.translatable("arena.myhunterxh.status_summit", floor), false);
            return;
        }
        player.displayClientMessage(Component.translatable("arena.myhunterxh.status", floor, next, jenny(next), xp(next)), false);
    }
}
