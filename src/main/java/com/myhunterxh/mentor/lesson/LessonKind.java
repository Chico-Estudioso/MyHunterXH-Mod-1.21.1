package com.myhunterxh.mentor.lesson;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.nen.HunterAttribute;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.skills.SkillTree;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

/** Las lecciones, al menos una por atributo. Cada instructor da una. */
public enum LessonKind {
    GOLPES(HunterAttribute.FUERZA, BlowsLesson::new),
    AGUANTE(HunterAttribute.RESISTENCIA, StandLesson::new),
    PILLA(HunterAttribute.AGILIDAD, TagLesson::new),
    POSTURAS(HunterAttribute.CONTROL, StanceLesson::new),
    DESCARGA(HunterAttribute.AURA, FocusLesson::new),
    SOMBRAS(HunterAttribute.PERCEPCION, ShadesLesson::new),
    OCULTO(HunterAttribute.PERCEPCION, VeiledLesson::new, SkillTree.GYO);

    public final String id = name().toLowerCase(java.util.Locale.ROOT);
    public final HunterAttribute attribute;
    private final BiFunction<ServerPlayer, AbstractNenNpc, Lesson> maker;
    /** Sin esto no se puede hacer. Null: vale desde el primer día. */
    public final @Nullable SkillTree skill;

    LessonKind(HunterAttribute attribute, BiFunction<ServerPlayer, AbstractNenNpc, Lesson> maker) { this(attribute, maker, null); }

    LessonKind(HunterAttribute attribute, BiFunction<ServerPlayer, AbstractNenNpc, Lesson> maker, @Nullable SkillTree skill) {
        this.attribute = attribute;
        this.maker = maker;
        this.skill = skill;
    }

    /** ¿Sabe ya lo que hace falta para hacerla? */
    public boolean isWithin(INenCapability cap) { return skill == null || skill.isUnlocked(cap); }

    Lesson create(ServerPlayer p, AbstractNenNpc teacher) { return maker.apply(p, teacher); }

    /** Lo que hay que conseguir para bronce, plata y oro. */
    public ModConfigSpec.IntValue[] marks() { return NenConfig.COMMON.lessonMarks[ordinal()]; }

    public Component label() { return Component.translatable("lesson.myhunterxh." + id); }
    /** Qué hay que hacer, en una frase. */
    public Component how() { return Component.translatable("lesson.myhunterxh." + id + ".how"); }

    /** 0 nada, 1 bronce, 2 plata, 3 oro. */
    int grade(int score) {
        for (int g = 3; g >= 1; g--) if (score >= marks()[g - 1].get()) return g;
        return 0;
    }
}
