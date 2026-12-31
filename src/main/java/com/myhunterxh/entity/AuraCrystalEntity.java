package com.myhunterxh.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.Level;

/** El cuerpo del Cristal. Se comporta como uno del End; lo que hace lo lleva {@code hatsu/AuraCrystal} y lo dibuja {@code client/hatsu/CrystalFx}. */
public class AuraCrystalEntity extends EndCrystal {

    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(AuraCrystalEntity.class, EntityDataSerializers.INT), LIFE = SynchedEntityData.defineId(AuraCrystalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> BORN = SynchedEntityData.defineId(AuraCrystalEntity.class, EntityDataSerializers.LONG);

    private final Presence presence = new Presence();

    public AuraCrystalEntity(EntityType<? extends EndCrystal> type, Level level) { super(type, level); }

    /** @param life lo que va a durar, en ticks */
    public void begin(int color, int life) {
        setShowBottom(false);
        entityData.set(COLOR, color);
        entityData.set(LIFE, life);
        entityData.set(BORN, level().getGameTime());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOR, 0xFF69B4);
        builder.define(LIFE, 600);
        builder.define(BORN, 0L);
    }

    public int color() { return entityData.get(COLOR); }
    /** Lo que dura y lo que lleva, en segundos. */
    public double lasts() { return entityData.get(LIFE) / 20.0; }
    public double age(float partial) { return presence.age(this, entityData.get(BORN), partial); }
}
