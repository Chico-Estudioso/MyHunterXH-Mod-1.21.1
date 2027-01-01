package com.myhunterxh.hatsu.trick;

import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Un corazón robado: de quién era y qué Hatsu suyo guarda. {@code from} es la clave de su nombre. */
public record Heart(String from, String technique) {

    public Component owner() { return Component.translatable(from); }

    @Nullable
    public HatsuTechnique hatsu() { return HatsuRegistry.get(technique); }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("from", from);
        tag.putString("technique", technique);
        return tag;
    }

    static Heart load(CompoundTag tag) { return new Heart(tag.getString("from"), tag.getString("technique")); }
}
