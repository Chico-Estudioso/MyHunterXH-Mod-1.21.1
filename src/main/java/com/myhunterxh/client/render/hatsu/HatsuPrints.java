package com.myhunterxh.client.render.hatsu;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.hatsu.Print;
import com.myhunterxh.client.render.Pixels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lo que un Hatsu pinta a píxeles, ya subido a la tarjeta. Lo pequeño se pinta en el momento; lo grande, en otro hilo, para que el juego no se pare a esperarlo, y mientras
 * llega se sigue viendo el dibujo anterior. Las hojas se reutilizan.
 */
final class HatsuPrints {

    private HatsuPrints() {}

    /** Hasta estos píxeles se pinta en el momento. */
    private static final int SMALL = 6000;
    /** Lo que se guarda uno que ya no se usa, en ticks. */
    private static final int KEEP = 200;

    private static final class Sheet extends AbstractTexture {
        private static int made;
        final ResourceLocation id = MyHunterXH.id("hatsu_print/" + made++);
        final int w, h;
        int used;

        Sheet(int w, int h) {
            this.w = w;
            this.h = h;
            TextureUtil.prepareImage(getId(), w, h);
            Minecraft.getInstance().getTextureManager().register(id, this);
        }

        void upload(NativeImage image) {
            bind();
            image.upload(0, 0, 0, false);
            image.close();
        }

        @Override
        public void load(ResourceManager resources) {}
    }

    private record Done(Print print, NativeImage image) {}

    private static final ExecutorService PAINTING = Executors.newSingleThreadExecutor(run -> {
        Thread t = new Thread(run, "MyHunterXH hatsu");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });
    private static final ConcurrentLinkedQueue<Done> DONE = new ConcurrentLinkedQueue<>();
    private static final Set<Object> ASKED = new HashSet<>();
    private static final Map<Object, Sheet> READY = new HashMap<>();
    /** El último de cada clase: lo que se ve mientras llega el siguiente. */
    private static final Map<Object, Sheet> LAST = new HashMap<>();
    private static final Map<Long, Deque<Sheet>> FREE = new HashMap<>();
    private static int ticks;

    /** La textura de {@code print}, o null si todavía no hay nada que enseñar. */
    static ResourceLocation of(Print print) {
        Sheet sheet = READY.get(print.key());
        if (sheet == null) {
            if (print.w() * print.h() <= SMALL) {
                sheet = put(print, paint(print));
            } else {
                if (ASKED.add(print.key())) {
                    PAINTING.execute(() -> {
                        try {
                            DONE.add(new Done(print, paint(print)));
                        } catch (RuntimeException e) {
                            MyHunterXH.LOGGER.error("No se ha podido pintar {}", print.key(), e);
                        }
                    });
                }
                sheet = LAST.get(family(print));
                if (sheet == null) return null;
            }
        } else {
            LAST.put(family(print), sheet);
        }
        sheet.used = ticks;
        return sheet.id;
    }

    /** Su nombre y su semilla: lo que no cambia de un salto a otro. */
    private static Object family(Print print) {
        return print.key() instanceof List<?> l && l.size() > 2 ? List.of(l.get(0), l.get(2), print.w()) : print.key();
    }

    private static NativeImage paint(Print print) {
        int[] pixels = print.pixels();
        NativeImage image = new NativeImage(print.w(), print.h(), false);
        for (int y = 0; y < print.h(); y++) for (int x = 0; x < print.w(); x++) Pixels.set(image, x, y, pixels[y * print.w() + x]);
        return image;
    }

    private static Sheet put(Print print, NativeImage image) {
        Deque<Sheet> free = FREE.get(size(print.w(), print.h()));
        Sheet sheet = free == null || free.isEmpty() ? new Sheet(print.w(), print.h()) : free.pop();
        sheet.upload(image);
        sheet.used = ticks;
        READY.put(print.key(), sheet);
        LAST.put(family(print), sheet);
        return sheet;
    }

    private static long size(int w, int h) { return (long) w << 32 | h; }

    /** Antes de dibujar: sube lo que ya esté pintado. */
    static void collect() {
        for (Done d = DONE.poll(); d != null; d = DONE.poll()) {
            ASKED.remove(d.print.key());
            put(d.print, d.image);
        }
    }

    static void tick() {
        if (++ticks % 20 != 0) return;
        for (Iterator<Sheet> it = READY.values().iterator(); it.hasNext(); ) {
            Sheet sheet = it.next();
            if (ticks - sheet.used < KEEP) continue;
            it.remove();
            LAST.values().removeIf(s -> s == sheet);
            FREE.computeIfAbsent(size(sheet.w, sheet.h), k -> new ArrayDeque<>()).push(sheet);
        }
    }

    static int count() { return READY.size(); }
}
