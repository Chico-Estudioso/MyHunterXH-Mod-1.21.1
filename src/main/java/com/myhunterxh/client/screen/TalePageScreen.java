package com.myhunterxh.client.screen;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.NenKeyMappings;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.NenTechniquePacket;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.village.tale.Tales;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/** La última hoja del libro de la primera expedición. A simple vista, tres palabras; con el Gyo, lo que alguien escribió escondiéndolo. */
public class TalePageScreen extends NenScreen {

    private static final int W = 230, H = 236;
    private static final int PAPER = 0xFFE6D9B8, OLD = 0xFFCDBB90, INK = 0xFF2C2318, FADED = 0xFF8A7A58, HIDDEN = 0xFF7A4FD0;
    private static final int SIZE = 64;
    /** Lo que tarda en verse, en segundos. */
    private static final float SHOWS = 1.6F;

    private final String home;
    private long seen;
    private boolean sent;

    public TalePageScreen(String home) { this(home, false); }

    /** {@code read}: ya leída del todo. Para las fotos. */
    public TalePageScreen(String home, boolean read) {
        super(Tales.tr("screen.page"));
        this.home = home;
        if (read) {
            seen = Util.getMillis() - 60_000;
            sent = true;
        }
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }

    private static boolean isLooking() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap != null && cap.getGyoActiveTicks() > 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (seen == 0 && isLooking()) {
            seen = Util.getMillis();
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F, 1));
        }
        // El servidor lo comprueba con el Gyo todavía puesto: en cuanto se ha visto, se le dice.
        if (seen != 0 && !sent) {
            sent = true;
            PacketDistributor.sendToServer(new PhoneActionPacket("origin:page"));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int l = left(), t = top(), r = l + W, b = t + H;
        // Las hojas de debajo y la última, encima.
        for (int i = 4; i > 0; i--) g.fill(l + i, t + i, r + i, b + i, i % 2 == 0 ? 0xFFB9A67C : 0xFF8F7D56);
        g.fillGradient(l, t, r, b, PAPER, OLD);
        g.fillGradient(l, t, l + 14, b, 0x50402C10, 0x50402C10);
        for (int y = t + 42; y < b - 24; y += 14) g.fill(l + 22, y, r - 14, y + 1, 0x22503A18);
        g.drawString(this.font, this.title, l + 22, t + 12, FADED, false);
        Component number = Tales.tr("screen.number");
        g.drawString(this.font, number, r - 14 - this.font.width(number), b - 16, FADED, false);

        Component plain = Tales.tr(home + ".page.plain");
        g.pose().pushPose();
        g.pose().translate(l + W / 2F + 4, t + 52, 0);
        g.pose().scale(1.5F, 1.5F, 1);
        g.drawString(this.font, plain, -this.font.width(plain) / 2, -4, INK, false);
        g.pose().popPose();

        float shown = seen == 0 ? 0 : Math.clamp((Util.getMillis() - seen) / (SHOWS * 1000), 0, 1);
        if (shown > 0.03F) {
            int color = NenUI.withAlpha(HIDDEN, (int) (255 * shown)), y = t + 82;
            y = lines(g, Tales.tr(home + ".page.hidden.1"), l + 22, y, W - 40, 7, color) + 6;
            lines(g, Tales.tr(home + ".page.hidden.2"), l + 22, y, W - 84, 2, color);
            NenUI.glow(g, r - 40, b - 50, 26, HIDDEN, (int) (70 * shown), 5);
            NenUI.image(g, MyHunterXH.id("textures/gui/mark/" + home + ".png"), r - 62, b - 72, 44, 44, 0, 0, SIZE, SIZE, SIZE, SIZE, color);
        }
        if (seen == 0) NenUI.button(g, this.font, gyo(), l + 22, b - 26, 130, 16, canLook(), hit(mouseX, mouseY, l + 22, b - 26, 130, 16));
        super.render(g, mouseX, mouseY, partial);
    }

    private static boolean canLook() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap != null && cap.getGyoCooldownTicks() <= 0;
    }

    /** El botón dice con qué tecla sale o, si está descansando, cuánto le falta. */
    private static MutableComponent gyo() {
        INenCapability cap = ClientNenData.localPlayer();
        if (!canLook()) return Tales.tr("screen.gyo.wait", cap == null ? 0 : (cap.getGyoCooldownTicks() + 19) / 20);
        return Tales.tr("screen.gyo").append(" [").append(NenKeyMappings.GYO.getTranslatedKeyMessage()).append("]");
    }

    private void look() {
        if (seen == 0 && canLook() && !isLooking()) PacketDistributor.sendToServer(new NenTechniquePacket(NenTechniquePacket.Action.GYO));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (seen == 0 && hit(mx, my, left() + 22, top() + H - 26, 130, 16)) {
            look();
            return true;
        }
        if (!hit(mx, my, left(), top(), W, H)) onClose();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (NenKeyMappings.GYO.matches(key, scan)) {
            look();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
