package com.myhunterxh.race.gift;

import com.myhunterxh.MyHunterXH;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Alguien a quien un vampiro ha hecho sangre: quién es, por dónde anda y hasta cuándo se le sabe el sitio.
 *
 * @param name   su nombre, o la clave con la que se traduce
 * @param person si es otro jugador
 * @param until  el momento del mundo en el que se acaba
 */
public record Debt(UUID who, String name, boolean person, ResourceKey<Level> where, BlockPos at, long until) {

    static Debt of(LivingEntity who, long until) {
        Component name = who.getName();
        String told = name.getContents() instanceof TranslatableContents t && t.getArgs().length == 0 ? t.getKey() : name.getString();
        return new Debt(who.getUUID(), told, who instanceof Player, who.level().dimension(), who.blockPosition(), until);
    }

    /** La misma deuda, con el sitio donde está ahora. */
    Debt at(LivingEntity who) { return new Debt(this.who, name, person, who.level().dimension(), who.blockPosition(), until); }

    /** Una clave se traduce y un nombre propio se queda como está. */
    public Component label() { return Component.translatable(name); }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("who", who);
        tag.putString("name", name);
        tag.putBoolean("person", person);
        tag.putString("where", where.location().toString());
        tag.putLong("at", at.asLong());
        tag.putLong("until", until);
        return tag;
    }

    public static @Nullable Debt load(CompoundTag tag) {
        ResourceLocation where = ResourceLocation.tryParse(tag.getString("where"));
        if (!tag.hasUUID("who") || where == null) {
            MyHunterXH.LOGGER.warn("Una deuda de sangre no se entiende: {}", tag);
            return null;
        }
        return new Debt(tag.getUUID("who"), tag.getString("name"), tag.getBoolean("person"), ResourceKey.create(Registries.DIMENSION, where), BlockPos.of(tag.getLong("at")), tag.getLong("until"));
    }
}
