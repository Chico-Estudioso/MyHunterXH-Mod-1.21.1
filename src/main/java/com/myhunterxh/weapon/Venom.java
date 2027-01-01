package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Los venenos con los que se impregna un arma. Uno nuevo es una línea aquí, sus dos textos y su dibujo: la receta, el frasco, la misión y las pruebas salen de
 * esta lista. Ninguno quita vida: la pelea la sigue ganando quien pega mejor. {@code share}, en lo que hace cada uno, es la parte que le entra: entera, la
 * mitad a quien esté hecho a los venenos y un pellizco a un jefe.
 */
public enum Venom {
    /** Las piernas le pesan. */
    ESPESO("thick", 0x9A7A3C, 120, () -> Items.SLIME_BALL, (e, share) -> effect(e, MobEffects.MOVEMENT_SLOWDOWN, cfg().venomSlow, share, 2)),
    /** No ve. A un enemigo, eso le hace perderte la pista si no estás encima. */
    TINTA("ink", 0x2E2A48, 200, () -> Items.INK_SAC, (e, share) -> effect(e, MobEffects.BLINDNESS, cfg().venomBlind, share, 0)),
    /** Sin Nen: ni técnicas ni su defensa. A un jefe no hay quien se lo corte. */
    SILENCIO("hush", 0xB8C4E0, 240, () -> Items.ECHO_SHARD, (e, share) -> NenControl.silence(e, (int) (cfg().venomHush.get() * share))),
    /** Se le va el aura. */
    SANGUIJUELA("leech", 0x8C2F5A, 60, () -> Items.FERMENTED_SPIDER_EYE, (e, share) -> {
        INenCapability cap = NenCapabilityProvider.getOrNull(e);
        if (cap != null && cap.isNenUnlocked()) cap.consumeAura((float) Math.min(cap.getCurrentAura(), cap.getMaxAura() * cfg().venomLeech.get() * share), false);
    }),
    /** No nota nada. Al rato, le llegan los otros cuatro a la vez. */
    LENTO("slow", 0x4E8A3A, 600, () -> Items.POISONOUS_POTATO, null);

    /** Lo que hace cuando entra. */
    private interface Bite { void on(LivingEntity e, double share); }

    public final String id;
    public final int color;
    /** Ticks que tarda en poder volver a entrarle a la misma persona. */
    public final int rest;
    private final Supplier<Item> base;
    private final @Nullable Bite bite;

    Venom(String id, int color, int rest, Supplier<Item> base, @Nullable Bite bite) {
        this.id = id;
        this.color = color;
        this.rest = rest;
        this.base = base;
        this.bite = bite;
    }

    private static NenConfig cfg() { return NenConfig.COMMON; }

    private static void effect(LivingEntity e, Holder<MobEffect> what, ModConfigSpec.IntValue ticks, double share, int level) {
        e.addEffect(new MobEffectInstance(what, (int) Math.max(1, ticks.get() * share), level));
    }

    /** ¿Espera su momento en vez de notarse al entrar? */
    public boolean isLate() { return bite == null; }

    /** Le hace lo suyo. Al lento, lo de todos los demás, y más largo. */
    void bite(LivingEntity e, double share) {
        if (bite != null) {
            bite.on(e, share);
            return;
        }
        for (Venom other : values()) if (!other.isLate()) other.bite(e, share * cfg().venomLate.get());
    }

    /** La parte que le entra: nada a quien no tiene sangre, la mitad a quien esté hecho a los venenos y un pellizco a un jefe. */
    public static double share(LivingEntity e) {
        if (!Bleeding.hasBlood(e) || !e.canBeAffected(new MobEffectInstance(MobEffects.POISON, 20))) return 0;
        return (Boss.is(e) ? cfg().hatsuBossControl.get() : 1) * (Venoms.isUsedTo(e) ? cfg().venomUsedTo.get() : 1);
    }

    /** Lo que lleva su receta, además de un frasco y dos ojos de araña. */
    public Item base() { return base.get(); }

    public Item item() { return ModItems.VENOMS.get(this).get(); }

    public Component label() { return Component.translatable("venom.myhunterxh." + id); }

    /** El suyo, detrás de los de las armas. */
    int bit() { return Arm.values().length + ordinal(); }

    /** ¿Se lo ha metido ya a alguien? */
    public boolean isUsed(INenCapability cap) { return (cap.getArmsUsed() & 1 << bit()) != 0; }

    public static @Nullable Venom byId(String id) {
        for (Venom v : values()) if (v.id.equals(id)) return v;
        return null;
    }
}
