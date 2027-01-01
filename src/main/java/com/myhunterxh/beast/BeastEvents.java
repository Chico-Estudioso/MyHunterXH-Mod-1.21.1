package com.myhunterxh.beast;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.NenBeastEntity;
import com.myhunterxh.entity.NenBeasts;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.nameless.Echoes;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Los dos tienen que haber participado con la misma invocación en los últimos veinte segundos. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class BeastEvents {
    private BeastEvents() {}

    private static final class Hits {
        long owner = -1, beast = -1;
    }

    private static final Map<LivingEntity, Map<UUID, Hits>> fights = new WeakHashMap<>();

    private static ServerPlayer owner(Entity source) {
        if (source instanceof ServerPlayer p) return p;
        if (source instanceof NenBeastEntity beast && !beast.isLent() && beast.getOwner() instanceof ServerPlayer p
                && NenBeasts.active(p) == beast) return p;
        return null;
    }

    static boolean foe(Entity e) {
        return e instanceof Enemy || e instanceof WorldNpcEntity npc && npc.isHostile()
                || e instanceof NenMentor mentor && mentor.isBoss();
    }

    private static String kind(Entity e) { return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(); }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || event.getNewDamage() <= 0) return;
        Entity source = event.getSource().getEntity();
        if (victim instanceof ServerPlayer player) {
            BeastBook b = BeastBonds.current(player);
            if (b.doing(Pair.GRIFO)) b.hits++;
        }
        if (victim instanceof NenBeastEntity beast && source instanceof Mob mob && mob.getTarget() instanceof ServerPlayer player
                && owner(beast) == player) protect(player);
        if (!foe(victim) || Echoes.isEcho(victim)) return;
        ServerPlayer p = owner(source);
        if (p == null) return;
        BeastBook book = NenCapabilityProvider.get(p).beasts();
        if (book.selected() == null || book.active() == null) return;
        Hits hits = fights.computeIfAbsent(victim, k -> new HashMap<>()).computeIfAbsent(book.active(), k -> new Hits());
        if (source == p) hits.owner = p.server.overworld().getGameTime();
        else hits.beast = p.server.overworld().getGameTime();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void shield(LivingShieldBlockEvent event) {
        if (!event.isCanceled() && event.getBlocked() && event.getEntity() instanceof ServerPlayer p
                && event.getDamageSource().getEntity() instanceof Mob mob && mob.getTarget() instanceof NenBeastEntity beast
                && owner(beast) == p) protect(p);
    }

    private static void protect(ServerPlayer p) {
        BeastBook b = BeastBonds.current(p);
        if (b.selected() != null && b.protect()) BeastBonds.gain(p, b.selected(), 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.isCanceled()) return;
        Entity source = event.getSource().getEntity();
        if (target instanceof ServerPlayer fallen) {
            if (foe(source)) BeastBonds.current(fallen).nemesis = kind(source);
            NenBeasts.dismiss(fallen);
            return;
        }
        Map<UUID, Hits> team = fights.remove(target);
        ServerPlayer p = owner(source);
        if (p == null || !foe(target) || Echoes.isEcho(target)) return;
        BeastBook book = BeastBonds.current(p);
        if (book.selected() == null) return;
        String id = kind(target);
        if (!book.alternate && source == p) {
            if (book.doing(Pair.HIDRA) && id.equals(book.nemesis)) BeastBonds.finish(p, book);
            if (book.doing(Pair.KRAKEN) && !target.getMainHandItem().isEmpty()
                    && p.getMainHandItem().is(target.getMainHandItem().getItem())) BeastBonds.finish(p, book);
        }
        Hits hits = team == null ? null : team.get(book.active());
        if (hits == null || hits.beast < 0 || hits.owner < 0 || p.server.overworld().getGameTime() - Math.min(hits.beast, hits.owner) > 400) return;
        int progress = book.victories();
        BeastBonds.gain(p, book.selected(), book.victory(id, target instanceof NenMentor m && m.isBoss()));
        if (book.alternate) BeastBonds.finish(p, book);
        if (progress < book.victories()) BeastBonds.progress(p, book);
    }

    @SubscribeEvent
    public static void repair(AnvilRepairEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getLeft().isDamaged()
                && event.getOutput().is(event.getLeft().getItem()) && event.getLeft().getDamageValue() > event.getOutput().getDamageValue()) {
            BeastBook b = BeastBonds.current(p);
            if (!b.alternate && b.doing(Pair.FENIX)) BeastBonds.finish(p, b);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) NenBeasts.dismiss(p);
    }

    @SubscribeEvent
    public static void travel(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) NenBeasts.dismiss(p);
    }
}
