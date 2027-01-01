package com.myhunterxh.client.screen;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.village.tale.Tales;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

/** Tu reflejo en el agua, mirado con el Gyo: en el pecho, la marca que alguien escondió. */
public class TaleMarkScreen extends NenScreen {

    private static final int DEEP = 0xFF06141F, WATER = 0xFF123A52, SHINE = 0xFF9AD6F0, MARK = 0xC9A8FF;
    private static final int BOX = 104, SIZE = 64;
    /** Cuándo empieza a verse la marca y cuándo sale lo escrito, en segundos. */
    private static final float SHOWS = 0.8F, TELLS = 2;

    private final long start = Util.getMillis();
    private final String home;
    private final float still;

    public TaleMarkScreen(String home) { this(home, -1); }

    /** Parada en ese segundo. Para las fotos. */
    public TaleMarkScreen(String home, float still) {
        super(Tales.tr("screen.mark"));
        this.home = home;
        this.still = still;
    }

    private float time() { return still >= 0 ? still : (Util.getMillis() - start) / 1000F; }

    @Override
    protected void init() {
        super.init();
        if (still < 0) this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F, 1));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        float t = time(), lit = Math.clamp((t - SHOWS) / 1.2F, 0, 1);
        int cx = this.width / 2, top = 12, bottom = this.height - 58;
        g.fillGradient(0, 0, this.width, this.height, WATER, DEEP);
        NenUI.glow(g, cx, (top + bottom) / 2, 92, 0x4A8FB0, 90, 8);
        int scale = (int) ((bottom - top) / 1.55F);
        NenUI.playerIn(g, cx - BOX, top, cx + BOX, bottom, scale, cx, top + 50);

        g.pose().pushPose();
        g.pose().translate(0, 0, 400); // por delante de la figura
        g.fill(0, 0, this.width, this.height, 0x6612435E); // se le ve a través del agua, que llega a toda la pantalla
        ripples(g, t, cx, top, bottom);
        if (lit > 0) {
            int y = top + (bottom - top) * 52 / 100, size = 50 + (int) (Math.sin(t * 2.2) * 2);
            NenUI.glow(g, cx, y, 46, MARK, (int) (150 * lit), 7);
            NenUI.image(g, MyHunterXH.id("textures/gui/mark/" + home + ".png"), cx - size / 2, y - size / 2, size, size, 0, 0, SIZE, SIZE, SIZE, SIZE, NenUI.withAlpha(0xFFE9DCFF, (int) (255 * lit)));
        }
        if (t >= TELLS) {
            // En el chat es una acotación, casi negra; aquí, sobre negro, no se leería.
            Component text = Component.literal(Tales.tr(home + ".mark.seen").getString().replaceAll("§.", "")).withStyle(ChatFormatting.ITALIC);
            int y = this.height - 46;
            g.fill(0, y - 8, this.width, this.height, 0xD8000000);
            for (FormattedCharSequence line : this.font.split(text, 380)) {
                g.drawCenteredString(this.font, line, cx, y, 0xFFD8D2E8);
                y += 10;
            }
            g.drawCenteredString(this.font, Tales.tr("screen.skip"), cx, this.height - 14, OFF);
        }
        g.pose().popPose();
        super.render(g, mouseX, mouseY, partial);
    }

    /** Las ondas: rayas de luz que van y vienen, más anchas cuanto más abajo. */
    private void ripples(GuiGraphics g, float t, int cx, int top, int bottom) {
        for (int i = 0; i < 22; i++) {
            int y = top + i * (bottom - top + 40) / 22;
            float shift = (float) Math.sin(t * 1.3 + i * 0.9) * 14;
            int half = 30 + i * 6 + (i * 29 % 23), x = cx + Math.round(shift) + (i % 2 == 0 ? -40 : 34);
            g.fill(x - half, y, x + half, y + 1, NenUI.withAlpha(SHINE, 26 + i * 2));
            if (i % 3 == 0) g.fill(x - half / 2, y + 2, x + half / 2, y + 3, NenUI.withAlpha(SHINE, 18));
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (time() > TELLS) onClose();
        return true;
    }
}
