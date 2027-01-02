package com.myhunterxh.race.gift;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.race.Flesh;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Eres lo que comes, de los caníbales: la carne les presta un rato algo de quien era. Una cosa cada vez, y la última es la que cuenta. Cuanto mejor la
 * carne, más dura. <b>Nada de esto pega más fuerte.</b> Lo que hace cada una está en {@link GiftEvents}, y en quien pregunta por ella.
 */
public enum Taste {
    /** No se quema. Es también lo que presta cualquier criatura a la que no le hace nada el fuego. */
    FUEGO(0xFF7A30, "zombified_piglin", "zoglin", "ghast"),
    AGUA(0x4FA8FF, "drowned", "guardian", "elder_guardian"),
    TREPAR(0x8A6A5A, "spider"),
    VENENO(0x7FC83A, "cave_spider", "witch"),
    CAIDA(0x9AB0E0, "phantom"),
    NOCHE(0xB070FF, "enderman"),
    EXPLOSION(0x6ED66E, "creeper"),
    FIRMEZA(0xA08468, "ravager", "hoglin", "piglin", "piglin_brute", "warden"),
    /** La de quien lleva Nen, sea quien sea. */
    AURA(0xFFD23C, "evoker", "illusioner"),
    /** La de gente corriente. */
    LIGERO(0xE8ECFF, "villager", "wandering_trader", "pillager", "vindicator"),
    /** La de un muerto, que nunca se sacia, y la de cualquier monstruo de otro mod. */
    HAMBRE(0xB08A5A, "zombie", "husk", "zombie_villager");

    public final int color;
    private final List<String> from;

    Taste(int color, String... from) {
        this.color = color;
        this.from = Arrays.stream(from).map(id -> "minecraft:" + id).toList();
    }

    public String id() { return "taste_" + name().toLowerCase(Locale.ROOT); }

    /** Lo que da, en una línea. Es también el nombre del efecto. */
    public Component text() { return Component.translatable("effect.myhunterxh." + id()); }

    public DeferredHolder<MobEffect, MobEffect> effect() { return ModEffects.TASTES.get(this); }

    /** Lo que presta la carne de esa criatura, por su nombre de registro. Siempre hay algo. */
    public static Taste of(String who, Flesh kind) {
        for (Taste t : values()) if (t.from.contains(who)) return t;
        ResourceLocation id = ResourceLocation.tryParse(who);
        if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id) && BuiltInRegistries.ENTITY_TYPE.get(id).fireImmune()) return FUEGO;
        return switch (kind) {
            case NEN -> AURA;
            case PERSON -> LIGERO;
            case MONSTER -> HAMBRE;
        };
    }

    /** Un trozo de alguien que la presta. */
    public ItemStack sample(Grade grade) {
        String who = from.getFirst();
        return Flesh.all().get(who).piece(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(who)), grade);
    }

    /** Las que ya conoce quien ha probado a esos. */
    public static int known(Collection<String> tasted) {
        return (int) tasted.stream().map(who -> Flesh.all().get(who) instanceof Flesh kind ? of(who, kind) : null).filter(Objects::nonNull).distinct().count();
    }

    /** Lo que dura con esa nota. */
    public static int ticks(@Nullable Grade grade) {
        int worst = NenConfig.COMMON.raceMealWorst.get(), best = NenConfig.COMMON.raceMealBest.get(), last = Grade.values().length - 1;
        return 20 * (worst + (best - worst) * (grade == null ? 0 : grade.ordinal()) / last);
    }

    /** Se la acaba de comer. */
    public static void eat(Player p, String who, Flesh kind, @Nullable Grade grade) {
        Taste now = of(who, kind);
        clear(p);
        p.addEffect(new MobEffectInstance(now.effect(), ticks(grade), 0, false, false, true));
        if (now == VENENO) p.removeEffect(MobEffects.POISON);
        p.displayClientMessage(Component.translatable("race.myhunterxh.taste.now", now.text()), true);
    }

    /** Ya no le queda nada de nadie. */
    public static void clear(Player p) { for (Taste t : values()) p.removeEffect(t.effect()); }

    public boolean isOn(LivingEntity who) { return who.hasEffect(effect()); }

    /** Lo que lleva prestado ahora mismo, o null. */
    public static @Nullable Taste on(LivingEntity who) {
        for (Taste t : values()) if (t.isOn(who)) return t;
        return null;
    }
}
