package com.myhunterxh.race.form;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Dust;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Los segundos que se tarda en transformarse: quieto, envuelto en lo suyo. Si algo lo corta, no se gasta nada. */
final class Turning {

    final ServerPlayer p;
    final Form form;
    private final Vec3 at;
    private final int most;
    private int age;

    Turning(ServerPlayer p, Form form) {
        this.p = p;
        this.form = form;
        this.at = p.position();
        this.most = (int) Math.round(20 * NenConfig.COMMON.formTurn.get());
    }

    boolean isDone() { return age >= most; }

    /** Se ha ido de donde estaba. Caerse un poco no cuenta: puede empezar en el aire de un salto. */
    boolean hasMoved() {
        double still = NenConfig.COMMON.formStill.get();
        return p.position().subtract(at).horizontalDistanceSqr() > still * still || Math.abs(p.getY() - at.y) > still + 1.25;
    }

    void tick() {
        age++;
        double part = Math.min(1.0, age / (double) Math.max(1, most));
        wrap(p, form, 1 + (int) (part * 7), 0.35 + 0.25 * part);
        if (age % 20 == 1) sound(p, pulse(form), 0.35F + 0.5F * (float) part, 0.7F + 0.5F * (float) part);
    }

    CompoundTag snapshot() {
        CompoundTag tag = new CompoundTag();
        tag.putString("turning", form.id);
        tag.putInt("age", age);
        tag.putInt("most", most);
        return tag;
    }

    // ── Lo que se ve ──────────────────────────────────────────────────────────

    /** Plumas, bruma, agua, pelo, vapor o mollogones girando alrededor de su cuerpo. */
    static void wrap(ServerPlayer p, Form form, int count, double spread) {
        double turn = p.tickCount * 0.45;
        for (int i = 0; i < count; i++) {
            double a = turn + Math.PI * 2 * i / count, y = (p.tickCount * 0.07 + i / (double) count) % 1.0;
            p.serverLevel().sendParticles(stuff(form, i), p.getX() + Math.cos(a) * 0.8, p.getY() + y * p.getBbHeight(), p.getZ() + Math.sin(a) * 0.8, 1, spread * 0.3, 0.1, spread * 0.3, 0.01);
        }
    }

    /** De golpe: al cambiar y al volver. */
    static void burst(ServerPlayer p, Form form) {
        for (int i = 0; i < 2; i++) p.serverLevel().sendParticles(stuff(form, i), p.getX(), p.getY(0.5), p.getZ(), 22, 0.5, 0.5, 0.5, 0.08);
    }

    private static ParticleOptions stuff(Form form, int i) {
        boolean even = i % 2 == 0;
        return switch (form) {
            case CUERVO -> even ? new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)) : Dust.of(0x15151C, 1.1F);
            case MURCIELAGO -> even ? ParticleTypes.CLOUD : Dust.of(form.race.color, 1.0F);
            case ORCA -> even ? ParticleTypes.SPLASH : ParticleTypes.FALLING_WATER;
            case LOBO -> new BlockParticleOption(ParticleTypes.BLOCK, (even ? Blocks.BROWN_WOOL : Blocks.LIGHT_GRAY_WOOL).defaultBlockState());
            case ARMAZON -> even ? ParticleTypes.CLOUD : ParticleTypes.ELECTRIC_SPARK;
            case RAMPAGE -> Dust.of(even ? form.race.color : 0xF0A4C4, 1.5F);
        };
    }

    private static String pulse(Form form) {
        return switch (form) {
            case CUERVO -> "entity.phantom.flap";
            case MURCIELAGO -> "entity.bat.loop";
            case ORCA -> "entity.player.swim";
            case LOBO -> "entity.wolf.growl";
            case ARMAZON -> "block.piston.extend";
            case RAMPAGE -> "entity.slime.squish";
        };
    }

    /** La voz de cada una, al acabar de cambiar. */
    static String voice(Form form) {
        return switch (form) {
            case CUERVO -> "entity.phantom.flap";
            case MURCIELAGO -> "entity.bat.takeoff";
            case ORCA -> "entity.dolphin.splash";
            case LOBO -> "entity.wolf.howl";
            case ARMAZON -> "entity.iron_golem.repair";
            case RAMPAGE -> "entity.ravager.roar";
        };
    }

    static void sound(ServerPlayer p, String id, float volume, float pitch) {
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla(id), SoundSource.PLAYERS, volume, pitch);
    }
}
