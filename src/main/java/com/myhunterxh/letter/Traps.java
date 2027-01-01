package com.myhunterxh.letter;

import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Las letras escritas en el suelo. Las guarda el mundo y no ponen ningún bloque. Cada una salta una vez, con el primer enemigo de quien la escribió, y se borra
 * al pasar su tiempo, al romper el suelo o al taparla. Mientras quien la escribió no está en esa dimensión no salta ni se dibuja, pero el tiempo le corre.
 */
public final class Traps extends SavedData {

    private static final String FILE = "myhunterxh_letras";
    /** Lo que mide dibujada, y cada cuántos ticks se repasa: un punto de cada tantos, y otros la vez siguiente. */
    private static final double SIZE = 1.7;
    private static final int PACE = 5, PART = 4;

    /** {@code pos}, el hueco de encima del suelo. {@code hidden}, escrita con In. */
    record Trap(ResourceKey<Level> dim, BlockPos pos, UUID owner, Glyph glyph, int note, float yaw, boolean hidden, int color, long until) {

        AABB box() { return new AABB(pos).deflate(0.1, 0, 0.1).setMaxY(pos.getY() + 0.8); }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("dim", dim.location().toString());
            tag.putLong("pos", pos.asLong());
            tag.putUUID("owner", owner);
            tag.putString("glyph", glyph.id);
            tag.putInt("note", note);
            tag.putFloat("yaw", yaw);
            tag.putBoolean("hidden", hidden);
            tag.putInt("color", color);
            tag.putLong("until", until);
            return tag;
        }
    }

    private final List<Trap> all = new ArrayList<>();

    public static Traps of(MinecraftServer server) { return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Traps::new, Traps::load), FILE); }

    /** ¿Se puede escribir en ese suelo? Firme por arriba y sin nada encima. */
    public static boolean fits(ServerLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) return false;
        BlockState there = level.getBlockState(pos);
        return there.getFluidState().isEmpty() && there.getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    /** Escribe una. Si ya hay otra suya ahí, la tapa; si pasa de las que puede tener, se borra la más vieja. */
    void put(ServerPlayer p, INenCapability cap, BlockPos pos, Glyph g, int note, boolean hidden) {
        ResourceKey<Level> dim = p.level().dimension();
        all.removeIf(t -> t.dim == dim && t.pos.equals(pos) && t.owner.equals(p.getUUID()));
        while (count(p.getUUID()) >= Letters.cfg().letterTraps.get()) {
            for (Trap t : all) {
                if (!t.owner.equals(p.getUUID())) continue;
                all.remove(t);
                break;
            }
        }
        long lasts = Math.round(Letters.cfg().letterTrapSeconds.get() * 20L * (double) Letters.quality(note));
        all.add(new Trap(dim, pos.immutable(), p.getUUID(), g, note, p.getYRot(), hidden, cap.auraColor(), p.level().getGameTime() + lasts));
        setDirty();
    }

    /** Cuántas tiene puestas. */
    public int count(UUID owner) { return (int) all.stream().filter(t -> t.owner.equals(owner)).count(); }

    /** Borra las suyas. */
    public void clear(UUID owner) { if (all.removeIf(t -> t.owner.equals(owner))) setDirty(); }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    void tick(MinecraftServer server) {
        if (all.isEmpty()) return;
        long now = server.overworld().getGameTime();
        List<Runnable> jumped = new ArrayList<>(); // lo que hacen, al acabar de mirarlas todas: puede matar a alguien y traer a otro
        for (Iterator<Trap> i = all.iterator(); i.hasNext(); ) {
            Trap t = i.next();
            ServerLevel level = server.getLevel(t.dim);
            boolean gone = level == null || t.until <= now;
            if (!gone && level.isLoaded(t.pos)) {
                if (!fits(level, t.pos)) gone = true;
                else if (server.getPlayerList().getPlayer(t.owner) instanceof ServerPlayer p && p.level() == level) {
                    LivingEntity who = stepping(level, t, p);
                    if (who != null) {
                        gone = true;
                        jumped.add(() -> spring(level, t, p, who));
                    } else if ((now + t.pos.hashCode()) % PACE == 0) draw(level, t, p, now);
                }
            }
            if (!gone) continue;
            i.remove();
            setDirty();
        }
        jumped.forEach(Runnable::run);
    }

    /** El primer enemigo que la pisa y al que le haría algo. */
    private static @Nullable LivingEntity stepping(ServerLevel level, Trap t, ServerPlayer p) {
        AABB box = t.box();
        for (LivingEntity e : Aim.near(level, t.pos.getBottomCenter(), 1, p)) if (e.getBoundingBox().intersects(box) && Aim.hostile(e) && LetterStrike.works(p, t.glyph, e)) return e;
        return null;
    }

    private static void spring(ServerLevel level, Trap t, ServerPlayer p, LivingEntity who) {
        Unseen.by(t.hidden ? p : null, () -> {
            INenCapability his = NenCapabilityProvider.getOrNull(who);
            LetterStrike.sprung(p, t.glyph, t.note, who, his != null && his.isNenUnlocked() && !Unseen.surprises(who));
        });
        p.displayClientMessage(Component.translatable("letter.myhunterxh.caught", who.getDisplayName(), Component.translatable(t.glyph.key()), Math.round(who.distanceTo(p))), true);
        p.playNotifySound(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.8F, 1.6F);
    }

    /** Mirando hacia donde miraba quien la escribió. Escondida, solo la ve esa persona y quien lleve Gyo o En. */
    private static void draw(ServerLevel level, Trap t, ServerPlayer p, long now) {
        Vec3 ahead = Vec3.directionFromRotation(0, t.yaw), right = Vec3.directionFromRotation(0, t.yaw + 90);
        int from = (int) (now / PACE % PART);
        Unseen.by(t.hidden ? p : null, () -> LetterStrike.draw(level, t.glyph, t.pos.getBottomCenter().add(0, 0.06, 0), right, ahead, SIZE, t.color, 0.55F, PART, from));
    }

    // ── Guardar ───────────────────────────────────────────────────────────────

    private static Traps load(CompoundTag tag, HolderLookup.Provider registries) {
        Traps out = new Traps();
        for (Tag each : tag.getList("traps", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) each;
            Glyph g = Glyph.byId(t.getString("glyph"));
            ResourceLocation dim = ResourceLocation.tryParse(t.getString("dim"));
            if (g == null || dim == null || !t.hasUUID("owner")) continue;
            out.all.add(new Trap(ResourceKey.create(Registries.DIMENSION, dim), BlockPos.of(t.getLong("pos")), t.getUUID("owner"), g, t.getInt("note"), t.getFloat("yaw"),
                    t.getBoolean("hidden"), t.getInt("color"), t.getLong("until")));
        }
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        all.forEach(t -> list.add(t.save()));
        tag.put("traps", list);
        return tag;
    }
}
