package com.myhunterxh.entity;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.foe.Habit;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.nen.NenType;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Entidad mentor generica y data-driven: su rango, tipo y textura los define un {@link ModEntities.MentorDef} asociado a su
 * EntityType, y lo que ensena, su rama ({@link HatsuUmbrellas}). Asi, anadir un mentor nuevo es solo registrar su EntityType + def
 * (sin clase nueva por mentor).
 */
public class MentorEntity extends NenMentor {

    /** Cara prestada: la de un luchador del Coliseo. Vacío = la suya. */
    private static final EntityDataAccessor<String> GUISE =
            SynchedEntityData.defineId(MentorEntity.class, EntityDataSerializers.STRING);

    public MentorEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractNenNpc.createBaseAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GUISE, "");
    }

    private String mentorName() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
    }

    /** Lo convierte en otra persona: con otra cara y otro nombre. */
    public void disguise(String texture, Component name) {
        entityData.set(GUISE, texture);
        setCustomName(name);
    }

    /** Lo que sabe cuando va en serio. En el Coliseo no hay adónde irse. */
    @Override
    public Set<Habit> habits() { return ownHabits() != null ? ownHabits() : isSparring() ? Habits.staying(mentorName()) : Habits.of(mentorName()); }

    @Override
    public void beTwinOf(AbstractNenNpc real) {
        super.beTwinOf(real);
        if (real instanceof MentorEntity m) entityData.set(GUISE, m.entityData.get(GUISE));
    }

    private ModEntities.MentorDef def() {
        return ModEntities.mentorDef(mentorName());
    }

    @Override
    public MentorRank getMentorRank() {
        return def().rank();
    }

    @Override
    public NenType getMentorType() {
        return def().type();
    }

    @Override
    public List<String> getTaughtTechniqueIds() {
        return HatsuUmbrellas.forMentor(mentorName()).nodes().stream().map(HatsuUmbrellas.Node::techniqueId).toList();
    }

    @Override
    public ResourceLocation getTextureLocation() {
        String guise = entityData.get(GUISE);
        return guise.isEmpty() ? def().texture() : MyHunterXH.id("textures/entity/" + guise + ".png");
    }

    @Override
    protected ModEntities.CombatProfile getCombatProfile() {
        return ModEntities.combatProfile(mentorName());
    }
}
