package com.myhunterxh.client.entity;

import com.mojang.blaze3d.platform.NativeImage;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.render.Pixels;
import com.myhunterxh.company.Huntmaster;
import com.myhunterxh.company.Job;
import com.myhunterxh.company.Look;
import com.myhunterxh.entity.Citizen;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.village.tale.Wanderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Las caras de la gente del clan: la cabeza de un vecino con la ropa de otro ({@link Look}), cosidas aquí la primera vez que hacen falta. */
public final class MemberSkins {

    private static final ResourceLocation MAURO = MyHunterXH.id("textures/entity/mauro.png");
    private static final Map<Look, ResourceLocation> DONE = new HashMap<>();

    private MemberSkins() {}

    public static ResourceLocation texture(long seed, Job job) {
        // Estos dos ya tenían cara antes de entrar en el clan.
        if (seed == Wanderer.SEED) return Cast.ALA_GUARDIA.texture();
        if (seed == Huntmaster.SEED) return MAURO;
        Look look = Look.of(seed, job);
        return look.head() == look.clothes() ? look.head().texture() : DONE.computeIfAbsent(look, MemberSkins::sewn);
    }

    /** Al salir del mundo: la próxima vez se cosen solo las que hagan falta. */
    public static void clear() {
        DONE.values().forEach(id -> Minecraft.getInstance().getTextureManager().release(id));
        DONE.clear();
    }

    private static ResourceLocation sewn(Look look) {
        int size = Look.SIZE;
        try {
            int[] all = Look.sew(pixels(look.head()), pixels(look.clothes()));
            NativeImage image = new NativeImage(size, size, true);
            for (int i = 0; i < all.length; i++) Pixels.set(image, i % size, i / size, all[i]);
            ResourceLocation id = MyHunterXH.id("clan/" + look.head().id() + "_" + look.clothes().id());
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
            return id;
        } catch (IOException | RuntimeException e) {
            MyHunterXH.LOGGER.error("No se puede vestir a {} con la ropa de {}", look.head(), look.clothes(), e);
            return look.head().texture();
        }
    }

    private static int[] pixels(Citizen who) throws IOException {
        int size = Look.SIZE;
        int[] out = new int[size * size];
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(who.texture()); NativeImage image = NativeImage.read(in)) {
            for (int i = 0; i < out.length; i++) out[i] = Pixels.get(image, i % size, i / size);
        }
        return out;
    }
}
