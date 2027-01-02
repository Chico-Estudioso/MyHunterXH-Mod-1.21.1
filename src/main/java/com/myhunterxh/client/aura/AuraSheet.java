package com.myhunterxh.client.aura;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.aura.AuraPainter.Focus;
import com.myhunterxh.client.aura.AuraPainter.Shape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.system.MemoryUtil;

import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Una hoja en la que se pinta un aura. La pinta otro hilo, para que el juego no se pare a esperarla, y aquí solo se sube ya hecha: mientras no llega la
 * nueva se sigue viendo la anterior. Lleva dos dibujos, uno al lado del otro: el de delante del cuerpo y el de detrás.
 */
final class AuraSheet {

    static final int WIDE = 2 * AuraPainter.WIDTH, HIGH = AuraPainter.HEIGHT;

    /**
     * Lo que hay ahora en la hoja.
     *
     * @param x     dónde empieza lo pintado dentro del lienzo del pintor, y {@code y} igual, contando desde abajo
     * @param w     lo que ocupa cada uno de los dos dibujos; {@code wide}, todo lo que hay que subir a lo ancho
     * @param bare  el cuerpo va sin aura y todo está donde se junta, que es ({@code hotX}, {@code hotY})
     * @param ahead lo que queda ese punto por delante del cuerpo
     */
    record Drawn(int x, int y, int w, int h, int wide, int beat, boolean bare, float hotX, float hotY, float ahead) {}

    private interface Work { Drawn paint(AuraPainter painter, int[] out); }

    private static final Deque<AuraSheet> FREE = new ArrayDeque<>();
    private static final IntBuffer STAGE = MemoryUtil.memAllocInt(WIDE * HIGH);
    private static final ExecutorService PAINTING = Executors.newSingleThreadExecutor(run -> {
        Thread t = new Thread(run, "Nen Reborn aura");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 2);
        return t;
    });
    /** Solo la toca el hilo que pinta. */
    private static final AuraPainter PAINTER = new AuraPainter();
    /** Lo que se lleva gastado en pintar, en nanosegundos, y cuántas veces: lo cuenta la prueba del cliente. */
    static final AtomicLong SPENT = new AtomicLong(), PAINTED = new AtomicLong();
    private static int made;

    private static final class Paper extends AbstractTexture {
        Paper() {
            TextureUtil.prepareImage(getId(), WIDE, HIGH);
            setFilter(false, false); // los píxeles, nítidos
        }

        @Override
        public void load(ResourceManager resources) {}
    }

    final ResourceLocation id = MyHunterXH.id("aura/" + made++);
    private final Paper paper = new Paper();
    private final int[] pixels = new int[WIDE * HIGH];
    private Drawn now;
    private volatile Drawn next;
    private boolean busy;
    /** Para que lo que se estaba pintando para otro no salga en el siguiente. */
    private int owner;
    private volatile int nextOwner;

    private AuraSheet() { Minecraft.getInstance().getTextureManager().register(id, paper); }

    static AuraSheet take() {
        AuraSheet sheet = FREE.poll();
        return sheet == null ? new AuraSheet() : sheet;
    }

    void free() {
        owner++;
        now = null;
        FREE.push(this);
    }

    /** Lo último que ha llegado, o null si todavía no hay nada. */
    Drawn now() {
        Drawn ready = next;
        if (ready != null) {
            next = null;
            busy = false;
            if (nextOwner == owner) {
                if (ready.w > 0) upload(ready.wide, ready.h);
                now = ready;
            }
        }
        return now;
    }

    /** ¿Se puede encargar otra? */
    boolean isFree() {
        now();
        return !busy;
    }

    void body(Shape shape, int rgb, int seed, int beat, float pitch, float yaw, Focus... focus) {
        order((painter, out) -> {
            painter.paint(shape, rgb, seed, Math.floorMod(beat, TURN), pitch, yaw, focus);
            return pack(painter, painter.front, painter.back, 0, 0, out, beat, shape.bare());
        });
    }

    /** Los dos bordes de la pantalla: el izquierdo y, del revés, el derecho. */
    void edges(Shape shape, int rgb, int seed, int beat) {
        order((painter, out) -> {
            painter.edge(shape, rgb, seed, Math.floorMod(beat, TURN));
            int[] left = painter.front.clone();
            painter.edge(shape, rgb, seed + 500, Math.floorMod(beat, TURN));
            return pack(painter, left, painter.front, AuraPainter.RIM, AuraPainter.RIM, out, beat, false);
        });
    }

    /** La onda del suelo, a los {@code age} saltos. */
    void wave(int rgb, int seed, int age) {
        order((painter, out) -> {
            int side = AuraPainter.GROUND;
            int[] ring = new int[side * side];
            AuraPainter.wave(ring, rgb, seed, age);
            for (int i = 0; i < ring.length; i++) out[i] = swap(ring[i]);
            return new Drawn(0, 0, side, side, side, age, false, 0, 0, 0);
        });
    }

    /** Pasadas dos horas y pico vuelve a contar desde cero: con números muy grandes las llamas irían a trompicones. */
    private static final int TURN = 1 << 16;

    private void order(Work work) {
        busy = true;
        int mine = owner;
        PAINTING.execute(() -> {
            long from = System.nanoTime();
            Drawn done;
            try {
                done = work.paint(PAINTER, pixels);
            } catch (RuntimeException e) {
                MyHunterXH.LOGGER.error("No se ha podido pintar un aura", e);
                done = new Drawn(0, 0, 0, 0, 0, 0, false, 0, 0, 0);
            }
            SPENT.addAndGet(System.nanoTime() - from);
            PAINTED.incrementAndGet();
            nextOwner = mine;
            next = done;
        });
    }

    /** Deja en {@code out} solo el recuadro en el que hay algo, con los dos dibujos uno al lado del otro. */
    private static Drawn pack(AuraPainter painter, int[] a, int[] b, int minX, int minY, int[] out, int beat, boolean bare) {
        int wide = AuraPainter.WIDTH, x0 = wide, x1 = 0, y0 = HIGH, y1 = 0;
        for (int y = minY; y < HIGH; y++) {
            for (int x = minX; x < wide; x++) {
                if ((a[y * wide + x] | b[y * wide + x]) >>> 24 == 0) continue;
                x0 = Math.min(x0, x);
                x1 = Math.max(x1, x + 1);
                y0 = Math.min(y0, y);
                y1 = y + 1;
            }
        }
        int w = Math.max(0, x1 - x0), h = Math.max(0, y1 - y0);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = (y0 + y) * wide + x0 + x;
                out[y * 2 * w + x] = swap(a[i]);
                out[y * 2 * w + w + x] = swap(b[i]);
            }
        }
        return new Drawn(x0, y0, w, h, 2 * w, beat, bare, painter.focusX(), painter.focusY(), painter.ahead);
    }

    /** Minecraft guarda el rojo y el azul al revés. */
    private static int swap(int c) { return c & 0xFF00FF00 | c >> 16 & 0xFF | (c & 0xFF) << 16; }

    private void upload(int w, int h) {
        STAGE.clear();
        STAGE.put(pixels, 0, w * h).flip();
        paper.bind();
        GlStateManager._pixelStore(GL12.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._pixelStore(GL12.GL_UNPACK_SKIP_PIXELS, 0);
        GlStateManager._pixelStore(GL12.GL_UNPACK_SKIP_ROWS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
        GlStateManager._texSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, w, h, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, MemoryUtil.memAddress(STAGE));
    }
}
