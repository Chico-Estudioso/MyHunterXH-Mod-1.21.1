package com.myhunterxh.foe;

import com.mojang.serialization.Codec;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.skills.SkillTree;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lo que sabe de pelear cualquier enemigo corriente, sin que nadie se lo apunte: a cada nivel, lo mismo que sabría quien juega con ese nivel. Cuándo lo
 * usa lo decide {@link Tactics}. A quien le pegue otra cosa se le pone una línea en {@code data/myhunterxh/data_maps/entity_type/foe_tactics.json}, con el
 * nivel desde el que sabe cada una, o {@link #NEVER}; lo que no se diga, sigue como siempre.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public enum Tactic implements StringRepresentable {
    /** Entra y sale: pega y se aparta, y no se queda quieto delante de un golpe cargado. */
    STEPS("pasos"),
    /** Castiga un fallo: si das al aire, o te pones a comer, se te echa encima. */
    LUNGE("embestida"),
    /** Usa la técnica de su tipo cuando sirve, y no al tuntún. */
    TIMING("momento"),
    /** Aprieta cuando te quedas sin guardia o casi sin aura. */
    REN("ren"),
    /** Si le das con algo escondido, mira. */
    GYO("gyo"),
    /** Con poca aura y sin nadie a la vista, la apaga para recuperarse. */
    ZETSU("zetsu"),
    /** Se cubre cuando le caen varios golpes seguidos o ve venir uno cargado, y contesta. */
    KEN("ken"),
    /** Un golpe muy fuerte que se ve venir. */
    KO("ko"),
    /** Le coge el compás a quien pega siempre igual y para el golpe justo cuando llega. Solo unos pocos instructores y luchadores ({@link Schools}): los corrientes, no. */
    PARRY("parada");

    /** En el archivo, que ese no lo sabe nunca. */
    public static final int NEVER = -1;

    /** Lo que se cambia para un tipo de enemigo: una línea por cada uno. */
    public static final DataMapType<EntityType<?>, Map<Tactic, Integer>> KNOWN = DataMapType.builder(MyHunterXH.id("foe_tactics"), Registries.ENTITY_TYPE,
            Codec.unboundedMap(StringRepresentable.fromEnum(Tactic::values), Codec.intRange(NEVER, 100))).build();

    public final String id;

    Tactic(String id) { this.id = id; }

    @Override
    public String getSerializedName() { return id; }

    public Component title() { return Component.translatable("tactic.myhunterxh." + id); }
    /** Cuándo lo hace y cómo se le gana, en una línea o dos. */
    public Component about() { return Component.translatable("tactic.myhunterxh." + id + ".text"); }

    /** Postura o golpe de aura de los que se ven en mitad de la pelea. */
    public boolean isStance() { return this == REN || this == KEN || this == KO || this == PARRY; }

    public static Tactic byId(String id) {
        for (Tactic t : values()) if (t.id.equals(id)) return t;
        return null;
    }

    /** Lo que no es aura lo sabe también quien no tiene Nen. */
    public boolean needsNen() { return this != STEPS && this != LUNGE; }

    /** Desde qué nivel lo sabe cualquiera: el mismo que pide a quien juega. */
    public int usual() {
        NenConfig c = NenConfig.COMMON;
        return switch (this) {
            case STEPS -> c.tacticSteps.get();
            case LUNGE -> c.tacticLunge.get();
            case TIMING -> c.tacticTiming.get();
            case REN -> SkillTree.REN.getRequiredLevel();
            case GYO -> SkillTree.GYO.getRequiredLevel();
            case ZETSU -> SkillTree.ZETSU.getRequiredLevel();
            case KEN -> SkillTree.KEN.getRequiredLevel();
            case KO -> SkillTree.KO.getRequiredLevel();
            case PARRY -> NEVER;
        };
    }

    /** Desde qué nivel lo sabe ese tipo de enemigo, o {@link #NEVER}. */
    public int from(EntityType<?> type) {
        Map<Tactic, Integer> own = BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).getData(KNOWN);
        Integer at = own == null ? null : own.get(this);
        if (at != null) return at;
        if (usual() == NEVER) return NEVER;
        return Math.max(0, usual() + NenConfig.COMMON.tacticLater.get());
    }

    public boolean isKnown(EntityType<?> type, int level, boolean nen) {
        int from = from(type);
        return from != NEVER && level >= from && (nen || !needsNen());
    }

    /** Lo que sabe ese tipo de enemigo a ese nivel, sin contar dónde esté ni con quién. */
    public static Set<Tactic> of(EntityType<?> type, int level, boolean nen, boolean shoots) {
        Set<Tactic> out = EnumSet.noneOf(Tactic.class);
        for (Tactic t : values()) if (t.isKnown(type, level, nen)) out.add(t);
        if (shoots) { // de lejos, ni se te echa encima ni tiene con qué darte de cerca
            out.remove(LUNGE);
            out.remove(KO);
        }
        return out;
    }

    public static int mask(Set<Tactic> some) {
        int mask = 0;
        for (Tactic t : some) mask |= 1 << t.ordinal();
        return mask;
    }

    public static List<Tactic> read(int mask) {
        List<Tactic> out = new ArrayList<>();
        for (Tactic t : values()) if ((mask & 1 << t.ordinal()) != 0) out.add(t);
        return out;
    }

    @SubscribeEvent
    public static void onRegister(final RegisterDataMapTypesEvent event) { event.register(KNOWN); }
}
