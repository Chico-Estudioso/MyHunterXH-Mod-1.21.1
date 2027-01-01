package com.myhunterxh.hatsu.strike;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.dimension.ArenaProtection;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.element.Element;
import com.myhunterxh.hatsu.element.Elements;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.system.AttributeBonuses;
import com.myhunterxh.prestige.PrestigeEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Puños de brasa: con las manos vacías, cada puñetazo cargado que da sube el calor un escalón, quema más y prende. Sin pegar se enfrían, y en el
 * agua se apagan. Una mena que se funda, de un puñetazo, suelta ya el lingote.
 */
public final class Embers implements MauEffects.Active {

    private static final Map<UUID, Embers> LIT = new HashMap<>();

    private final ServerPlayer p;
    private final ServerLevel level;
    private final float step;
    private int age, cold, heat;
    private int struck = -1, struckAt; // a quién le dio el último que calentó, y cuándo

    private Embers(ServerPlayer p, float step) {
        this.p = p;
        this.level = p.serverLevel();
        this.step = step;
    }

    /** @param step lo que suma cada escalón */
    public static void light(ServerPlayer p, float step) {
        Embers e = new Embers(p, step);
        LIT.put(p.getUUID(), e);
        MauEffects.add(e);
    }

    private static @Nullable Embers of(@Nullable Entity who) { return who instanceof ServerPlayer p && !LIT.isEmpty() && p.getMainHandItem().isEmpty() ? LIT.get(p.getUUID()) : null; }

    /** Cuánto calor lleva, de 0 al tope. */
    public static int heat(ServerPlayer p) { return LIT.containsKey(p.getUUID()) ? LIT.get(p.getUUID()).heat : 0; }

    @Override
    public boolean tick() {
        if (LIT.get(p.getUUID()) != this) return false;
        boolean wet = p.isInWater();
        if (!p.isAlive() || p.hasDisconnected() || p.level() != level || wet || ++age >= NenConfig.COMMON.strikeEmberTicks.get()) {
            LIT.remove(p.getUUID(), this);
            HatsuLook.over(p, "ember_fists");
            if (wet || p.isAlive() && !p.hasDisconnected()) HatsuLook.sound(level, p.position(), SoundEvents.FIRE_EXTINGUISH, 0.7F, 1.1F);
            return false;
        }
        if (heat > 0 && ++cold >= NenConfig.COMMON.strikeEmberCool.get()) heat = cold = 0;
        if (age % 3 == 0 && p.getMainHandItem().isEmpty()) HatsuLook.sparks("ember_fists", () -> {
            Vec3 hand = NenFlavor.handPos(p);
            level.sendParticles(ParticleTypes.SMALL_FLAME, hand.x, hand.y, hand.z, 1 + heat, 0.12, 0.1, 0.12, 0.005);
            if (heat > 2) level.sendParticles(ParticleTypes.LAVA, hand.x, hand.y, hand.z, 1, 0.05, 0.05, 0.05, 0);
        });
        return true;
    }

    // ── Pegar ─────────────────────────────────────────────────────────────────

    /** Lo que suma este golpe, si es un puñetazo de verdad y cargado. Cuenta como parte del golpe: lo multiplica lo mismo que a él, menos el Ko, que ya va aparte. */
    static float burn(LivingEntity target, DamageSource source) {
        Embers e = of(source.getEntity());
        return e == null || !AttributeBonuses.isMelee(e.p, target, source) || !AttributeBonuses.isCharged(e.p) ? 0 : e.step * e.heatOn(target);
    }

    /** El calor con el que le da: un escalón más, salvo que se le acabe de dar. Lo que mira es el puñetazo de antes, y no si le ha hecho daño otra cosa: arder no cuenta. */
    private int heatOn(LivingEntity target) {
        boolean again = struck == target.getId() && age - struckAt < target.invulnerableDuration / 2;
        return Math.min(NenConfig.COMMON.strikeEmberMost.get(), again ? heat : heat + 1);
    }

    /** Ha dado: se calientan y prende. El que no llega a hacerle nada no cuenta. */
    static void landed(LivingEntity target, DamageSource source) {
        Embers e = of(source.getEntity());
        if (e == null || !AttributeBonuses.isMelee(e.p, target, source) || !AttributeBonuses.isCharged(e.p)) return;
        int now = e.heatOn(target);
        if (now > e.heat || e.struck != target.getId()) {
            e.struck = target.getId();
            e.struckAt = e.age;
        }
        e.cold = 0;
        e.heat = now;
        Elements.touch(e.p, target, Element.FUEGO);
        HatsuLook.blow(e.p, "ember_fists").on(target).lasts(NenConfig.COMMON.strikeEmberTicks.get() - e.age).mode(e.heat).again().send();
        HatsuLook.sparks("ember_fists", () -> {
            e.level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY(0.6), target.getZ(), 4 + 4 * e.heat, 0.25, 0.3, 0.25, 0.02 + 0.01 * e.heat);
            HatsuLook.sound(e.level, target.position(), SoundEvents.FIRECHARGE_USE, 0.5F, 0.8F + 0.12F * e.heat);
        });
    }

    // ── Fundir ────────────────────────────────────────────────────────────────

    /** Un puñetazo a una mena: si lo que suelta se funde, cae ya fundido. True si la ha roto. */
    static boolean melt(ServerPlayer p, BlockPos at) {
        Embers e = of(p);
        if (e == null || p.isCreative() || p.isSpectator() || !(p.level() instanceof ServerLevel level)) return false;
        BlockState state = level.getBlockState(at);
        if (!state.is(Tags.Blocks.ORES) && !state.is(ModBlocks.NEN_ORE.get())) return false;
        // La Fortuna la pone el pico de la otra mano. Sin él, es como picar con uno de hierro.
        ItemStack tool = p.getOffhandItem().isCorrectToolForDrops(state) ? p.getOffhandItem() : new ItemStack(Items.IRON_PICKAXE);
        if (!tool.isCorrectToolForDrops(state)) return false;
        List<ItemStack> raw = Block.getDrops(state, level, at, level.getBlockEntity(at), p, tool), made = raw.stream().map(s -> PrestigeEvents.smelt(level, s)).toList();
        boolean melts = false;
        for (int i = 0; i < raw.size(); i++) melts |= !made.get(i).is(raw.get(i).getItem());
        INenCapability cap = NenCapabilityProvider.get(p);
        float cost = NenConfig.COMMON.strikeEmberOre.get().floatValue(), hard = state.getDestroySpeed(level, at);
        if (!melts || hard < 0 || hard > NenConfig.COMMON.impactMaxBlockHardness.get() || cap.getCurrentAura() < cost || p.blockActionRestricted(level, at, p.gameMode.getGameModeForPlayer())
                || ArenaProtection.isProtected(level, at) || !level.mayInteract(p, at) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, at, state, p)).isCanceled()) return false;
        if (!level.destroyBlock(at, false, p)) return false;
        made.forEach(s -> Block.popResource(level, at, s));
        cap.consumeAura(cost, false);
        NenCapabilityProvider.sync(p);
        e.cold = 0;
        p.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
        p.causeFoodExhaustion(0.005F);
        level.sendParticles(ParticleTypes.LAVA, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 8, 0.25, 0.25, 0.25, 0);
        HatsuLook.sound(level, Vec3.atCenterOf(at), ModSounds.vanilla("block.lava.extinguish"), 0.6F, 1.4F);
        return true;
    }

    static void clear() { LIT.clear(); }
}
