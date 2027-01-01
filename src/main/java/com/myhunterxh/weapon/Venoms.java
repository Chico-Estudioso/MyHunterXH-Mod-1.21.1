package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** El veneno que lleva un arma, y el que lleva alguien dentro. El arma se queda impregnada unos golpes, y solo cuentan los que van enteros. */
public final class Venoms {

    private static final String KEY = "myhunterxh_venom", HITS = "myhunterxh_venom_hits";

    /** Un veneno lento que ya ha entrado y aún no se ha notado. */
    private record Late(ServerPlayer by, long at) {}

    private static final Map<LivingEntity, Late> LATE = new WeakHashMap<>();
    /** Cuándo puede volver a entrarle cada uno a cada cual. */
    private static final Map<LivingEntity, Map<Venom, Long>> AGAIN = new WeakHashMap<>();

    private Venoms() {}

    // ── El arma ───────────────────────────────────────────────────────────────

    /** ¿Es algo con lo que se hiere? Vale cualquier arma que pegue, sea del mod que sea. */
    public static boolean takes(ItemStack stack) {
        return stack.getMaxStackSize() == 1 && !(stack.getItem() instanceof VenomItem)
                && stack.getAttributeModifiers().modifiers().stream().anyMatch(e -> e.attribute().is(Attributes.ATTACK_DAMAGE));
    }

    /** La impregna. Lo que llevara antes se va. */
    public static void coat(ItemStack weapon, Venom venom) { set(weapon, venom, NenConfig.COMMON.venomHits.get()); }

    private static void set(ItemStack weapon, Venom venom, int hits) {
        CustomData.update(DataComponents.CUSTOM_DATA, weapon, tag -> {
            tag.remove(KEY);
            tag.remove(HITS);
            if (hits <= 0) return;
            tag.putString(KEY, venom.id);
            tag.putInt(HITS, hits);
        });
    }

    public static @Nullable Venom on(ItemStack weapon) {
        CustomData data = weapon.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(KEY) ? Venom.byId(data.copyTag().getString(KEY)) : null;
    }

    public static int hitsLeft(ItemStack weapon) {
        CompoundTag tag = weapon.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getInt(HITS);
    }

    // ── El golpe ──────────────────────────────────────────────────────────────

    /** Un golpe entero de {@code by}. Si el veneno no puede entrarle todavía, o nunca, el golpe no lo gasta. */
    static void strike(ServerPlayer by, LivingEntity e, ItemStack weapon) {
        Venom venom = on(weapon);
        if (venom == null || !enter(by, e, venom)) return;
        int left = hitsLeft(weapon) - 1;
        set(weapon, venom, left);
        if (left <= 0) by.displayClientMessage(Component.translatable("venom.myhunterxh.dry", weapon.getHoverName()), true);
    }

    /** True si le ha entrado. */
    public static boolean enter(ServerPlayer by, LivingEntity e, Venom venom) {
        long now = e.level().getGameTime();
        double share = Venom.share(e);
        Map<Venom, Long> again = AGAIN.computeIfAbsent(e, who -> new EnumMap<>(Venom.class));
        if (share <= 0 || again.getOrDefault(venom, 0L) > now) return false;
        again.put(venom, now + venom.rest);
        if (venom.isLate()) LATE.put(e, new Late(by, now + NenConfig.COMMON.venomWait.get()));
        else show(e, venom, share);
        ArmEvents.used(by, venom);
        return true;
    }

    private static void show(LivingEntity e, Venom venom, double share) {
        venom.bite(e, share);
        if (e.level() instanceof ServerLevel level) level.sendParticles(Dust.of(venom.color, 1.1F), e.getX(), e.getY(0.6), e.getZ(), venom.isLate() ? 30 : 10, 0.25, 0.35, 0.25, 0);
        if (e instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("venom.myhunterxh.in_you", venom.label()), true);
    }

    /** ¿Lleva dentro uno que todavía no ha notado? */
    public static boolean isWaiting(LivingEntity e) { return LATE.containsKey(e); }

    static void tick() {
        if (LATE.isEmpty()) return;
        for (LivingEntity e : List.copyOf(LATE.keySet())) {
            Late late = LATE.get(e);
            if (late == null) continue;
            if (!e.isAlive() || e.isRemoved()) LATE.remove(e);
            else if (e.level().getGameTime() >= late.at) {
                LATE.remove(e);
                show(e, Venom.LENTO, Venom.share(e));
                if (!late.by.hasDisconnected()) late.by.displayClientMessage(Component.translatable("venom.myhunterxh.late", e.getDisplayName()), true);
            }
        }
    }

    /** El linaje Zoldyck crece tomándolo. */
    static boolean isUsedTo(LivingEntity e) {
        INenCapability cap = NenCapabilityProvider.getOrNull(e);
        return cap != null && cap.getHunterClan() != null && cap.getHunterClan().getPassive() == HunterClan.Passive.POISON_WARD;
    }

    static void clear() {
        LATE.clear();
        AGAIN.clear();
    }
}
