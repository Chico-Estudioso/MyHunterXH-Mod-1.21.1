package com.myhunterxh.client.screen;

import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.village.tale.Tales;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * La visión, la primera vez que renaces: negro y alas, una plaza de piedra con gente de espaldas, una puerta enorme que se cierra, alguien que se vuelve, y la
 * voz. Dura unos segundos y se va sola. Todo sale del tiempo que lleva abierta, así que se puede parar en un instante para la foto.
 */
public class TaleVisionScreen extends NenScreen {

    /** Cuándo se ve la plaza, cuándo empieza a cerrarse la puerta, cuándo se vuelve, cuándo se queda en negro y cuándo se acaba. En segundos. */
    private static final float PLACE = 2, CLOSING = 3.4F, TURNS = 5.6F, DARK = 7.4F, SPEAKS = 8, ENDS = 12;
    private static final int SKY = 0xFF1B1F38, DUSK = 0xFF4A3550, STONE = 0xFF2A2832, LIT = 0xFF6B6270, WALL = 0xFF17151F, LIGHT = 0xFFFFE2A0, INK = 0xFF08070C, EYES = 0xFFCFE6FF;
    private static final float PX = 4;
    /** Dónde está cada uno, de lado, y lo cerca que queda. El último es quien se vuelve. */
    private static final float[][] PEOPLE = {{-96, 0.72F}, {-66, 0.84F}, {62, 0.8F}, {98, 0.7F}, {-124, 1.05F}, {126, 1.1F}, {-34, 1.02F}, {38, 1.06F}, {0, 1.2F}};

    private final long start = Util.getMillis();
    private final String home;
    private final float still;
    private int heard;
    private boolean sent;

    public TaleVisionScreen(String home) { this(home, -1); }

    /** Parada en ese segundo. Para las fotos. */
    public TaleVisionScreen(String home, float still) {
        super(Tales.tr("screen.vision"));
        this.home = home;
        this.still = still;
    }

    private float time() { return still >= 0 ? still : (Util.getMillis() - start) / 1000F; }

    private static float ease(float t, float from, float to) {
        float f = Math.clamp((t - from) / (to - from), 0, 1);
        return f * f * (3 - 2 * f);
    }

    @Override
    public void tick() {
        super.tick();
        float t = time();
        if (still < 0) {
            sound(0, t >= 0.1F, SoundEvents.PARROT_FLY, 0.6F);
            sound(1, t >= 0.7F, SoundEvents.PHANTOM_FLAP, 0.7F);
            sound(2, t >= 1.3F, SoundEvents.PARROT_FLY, 0.5F);
            sound(3, t >= CLOSING, SoundEvents.PISTON_EXTEND, 0.4F);
            sound(4, t >= DARK, SoundEvents.IRON_DOOR_CLOSE, 0.4F);
            if (t >= ENDS) onClose();
        }
    }

    private void sound(int which, boolean now, SoundEvent what, float pitch) {
        if (!now || (heard & 1 << which) != 0) return;
        heard |= 1 << which;
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(what, pitch, 0.7F));
    }

    // ── Dibujar ───────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        float t = time();
        g.fill(0, 0, this.width, this.height, 0xFF000000);
        float seen = ease(t, PLACE, PLACE + 1);
        if (seen > 0 && t < DARK) {
            place(g, t);
            int dark = (int) (255 * (1 - seen));
            if (dark > 3) g.fill(0, 0, this.width, this.height, dark << 24);
        }
        if (t < PLACE + 1.2F) wings(g, t);
        if (t >= SPEAKS) voice(g, t);
        super.render(g, mouseX, mouseY, partial);
    }

    /** Muchas alas, de un lado a otro, tan cerca que no se ve de quién son. */
    private void wings(GuiGraphics g, float t) {
        float away = 1 - ease(t, PLACE + 0.4F, PLACE + 1.2F);
        if (away <= 0) return;
        for (int i = 0; i < 26; i++) {
            float speed = 0.5F + i % 5 * 0.16F, at = (i * 0.37F + t * speed) % 1.3F - 0.15F;
            int x = (int) ((i % 2 == 0 ? at : 1 - at) * this.width), y = (int) ((i * 53 % 97) / 97F * this.height + Math.sin(t * 5 + i) * 10);
            int size = 16 + i * 7 % 30;
            double flap = Math.sin(t * 14 + i * 1.7) * 0.9;
            int color = NenUI.withAlpha(NenUI.lerp(0xFF14121C, 0xFF34304A, (i * 31 % 10) / 10F), (int) (235 * away));
            for (int side = -1; side <= 1; side += 2) feathers(g, x, y, side, size, flap, color);
        }
    }

    private static void feathers(GuiGraphics g, int x, int y, int side, int size, double flap, int color) {
        for (int k = 0; k < size; k++) {
            double f = k / (double) size;
            int cx = x + side * k, cy = y - (int) Math.round(Math.sin(f * Math.PI * 0.6) * size * flap * 0.6);
            g.fill(cx, cy, cx + 1, cy + Math.max(1, (int) ((1 - f * f) * size * 0.34) + (k % 5 == 0 ? -2 : 0)), color);
        }
    }

    private void place(GuiGraphics g, float t) {
        int cx = this.width / 2, horizon = (int) (this.height * 0.56F);
        g.fillGradient(0, 0, this.width, horizon, SKY, DUSK);
        // Las peñas de alrededor, y la pared con la puerta en medio.
        for (int x = 0; x < this.width; x += 8) {
            int up = 34 + (x * 37 / 8 % 11) * 4 + Math.abs(x - cx) / 6;
            g.fill(x, horizon - up, x + 8, horizon, WALL);
        }
        int w = 52, h = 104, top = horizon - h + 10;
        g.fill(cx - w - 10, top - 12, cx + w + 10, horizon + 10, 0xFF0F0E16);
        float shut = ease(t, CLOSING, DARK);
        int gap = Math.round(w * (1 - shut));
        if (gap > 0) {
            NenUI.glow(g, cx, horizon - 30, 30 + gap, LIGHT, (int) (90 * (1 - shut * 0.6F)), 6);
            g.fillGradient(cx - gap, top, cx + gap, horizon + 10, LIGHT, 0xFFFFB45A);
        }
        for (int side = -1; side <= 1; side += 2) leaf(g, cx + side * gap, cx + side * w, top, horizon + 10);
        // El suelo de losas, y la luz que queda en él.
        g.fillGradient(0, horizon, this.width, this.height, LIT, STONE);
        for (int i = 1; i < 7; i++) {
            int y = horizon + i * i * (this.height - horizon) / 46;
            g.fill(0, y, this.width, y + 1, 0x50000000);
        }
        for (int i = -9; i <= 9; i++) NenUI.line(g, cx + i * 18, horizon, cx + i * 74, this.height, 0x40000000);
        if (gap > 0) for (int i = 0; i < 30; i++) {
            int y = horizon + 10 + i * 4, half = gap + i * 3;
            g.fill(cx - half, y, cx + half, y + 4, NenUI.withAlpha(LIGHT, (int) (70 * (1 - i / 30F) * (1 - shut * 0.5F))));
        }
        for (int i = 0; i < PEOPLE.length; i++) {
            boolean one = i == PEOPLE.length - 1;
            person(g, cx + Math.round(PEOPLE[i][0]), horizon + Math.round(PEOPLE[i][1] * 62), PEOPLE[i][1], i, one ? ease(t, TURNS, TURNS + 0.5F) : 0);
        }
    }

    /** Una hoja de la puerta, con sus refuerzos. */
    private static void leaf(GuiGraphics g, int in, int out, int top, int bottom) {
        int a = Math.min(in, out), b = Math.max(in, out);
        if (b - a < 1) return;
        g.fillGradient(a, top, b, bottom, 0xFF2E2A36, 0xFF1C1A24);
        for (int y = top + 12; y < bottom; y += 26) g.fill(a, y, b, y + 3, 0xFF4A4456);
        g.fill(in < out ? a : b - 1, top, in < out ? a + 1 : b, bottom, 0xFF6A5A48);
    }

    /** Alguien a contraluz, con su pluma negra. {@code turned}: lo que se ha vuelto, de 0 a 1. */
    private static void person(GuiGraphics g, int x, int feet, float near, int which, float turned) {
        g.pose().pushPose();
        g.pose().translate(x, feet, 0);
        g.pose().scale(near, near, 1);
        int u = (int) PX, body = NenUI.lerp(0xFF0D0C13, 0xFF1D1A28, which % 3 / 2F), head = NenUI.lerp(body, 0xFFFFFFFF, 0.05F);
        int tall = which % 4 == 2 ? 2 : 0;
        g.fill(-2 * u, -9 * u, -1, 0, body);
        g.fill(1, -9 * u, 2 * u, 0, body);
        g.fill(-2 * u, -(15 + tall) * u, 2 * u, -8 * u, body);
        g.fill(-3 * u, -(15 + tall) * u, -2 * u, -9 * u, NenUI.lerp(body, 0xFF000000, 0.4F));
        g.fill(2 * u, -(15 + tall) * u, 3 * u, -9 * u, NenUI.lerp(body, 0xFF000000, 0.4F));
        g.fill(-2 * u, -(19 + tall) * u, 2 * u, -(15 + tall) * u, head);
        // La pluma, tiesa por detrás de la cabeza.
        int side = which % 2 == 0 ? 1 : -1;
        for (int k = 0; k < 11; k++) g.fill(side * (4 + k / 3) - 1, -(19 + tall) * u - k, side * (4 + k / 3) + (k > 8 ? 1 : 2), -(19 + tall) * u - k + 1, INK);
        g.fill(2 * u - 1, -(15 + tall) * u, 2 * u, -8 * u, 0x50FFD890); // el filo de luz de la puerta
        if (turned > 0) {
            int eye = NenUI.withAlpha(EYES, (int) (255 * turned)), y = -(17 + tall) * u - 1;
            g.fill(-u - 1, y, -u + 2, y + 2, eye);
            g.fill(u - 2, y, u + 1, y + 2, eye);
        }
        g.pose().popPose();
    }

    private void voice(GuiGraphics g, float t) {
        Component line = Tales.tr(home + ".vision.line");
        String whole = line.getString(), said = whole.substring(0, Math.clamp((int) ((t - SPEAKS) * 16), 0, whole.length()));
        int y = this.height / 2;
        g.drawCenteredString(this.font, Tales.tr("voice"), this.width / 2, y - 22, GOLD);
        g.pose().pushPose();
        g.pose().translate(this.width / 2F, y, 0);
        g.pose().scale(1.5F, 1.5F, 1);
        g.drawString(this.font, said, -this.font.width(whole) / 2, -4, 0xFFF4F0FF, false);
        g.pose().popPose();
        if (t > SPEAKS + 2) g.drawCenteredString(this.font, Tales.tr("screen.skip"), this.width / 2, this.height - 22, OFF);
    }

    // ── Cerrar ────────────────────────────────────────────────────────────────

    /** Antes de que hable la voz no se salta con un clic: se cierra con Escape. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (time() > SPEAKS + 1) onClose();
        return true;
    }

    @Override
    public void removed() {
        super.removed();
        if (sent || still >= 0) return;
        sent = true;
        PacketDistributor.sendToServer(new PhoneActionPacket("origin:woke"));
    }
}
