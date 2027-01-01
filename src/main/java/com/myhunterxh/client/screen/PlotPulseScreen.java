package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.client.ui.PulseStrip;
import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Cogerle la mano a alguien y tomarle el pulso, fuera de la carpa: en la fiesta, en la sala de espera y, toda una noche, a Mina. */
public class PlotPulseScreen extends NenScreen {

    private static final int W = 360, H = 190, FACE = 104, STRIP_H = 62;
    private static final int COLD = 0xBFE3FF;

    private final int who;
    private final @Nullable Cast cast;
    private final Pulse pulse;
    private final String beat;
    private final GuiActor actor = new GuiActor().greets("greet");
    private final PulseStrip strip = new PulseStrip();
    private boolean known;

    public PlotPulseScreen(int who) {
        super(Plot.CUENTA.tr("pulse"));
        this.who = who;
        INenCapability cap = ClientNenData.localPlayer();
        PlotState s = cap == null ? new PlotState() : Plot.CUENTA.state(cap);
        List<Cast> people = LaMismaCuenta.people(s.beat());
        beat = s.beat();
        cast = who >= 0 && who < people.size() ? people.get(who) : null;
        pulse = LaMismaCuenta.pulse(s, who);
        known = picks() && LaMismaCuenta.isFelt(s, who);
        if (!known) strip.start(pulse);
    }

    /** ¿Hay que decir de quién es, o basta con seguirlo? */
    private boolean picks() { return beat.equals(LaMismaCuenta.VILLAGE) || beat.equals(LaMismaCuenta.WAITING); }

    private int l() { return (this.width - W) / 2; }
    private int t() { return (this.height - H) / 2; }
    private int stripX() { return l() + FACE + 22; }
    private int stripY() { return t() + 66; }
    private int stripW() { return W - FACE - 34; }

    @Override
    public void tick() {
        super.tick();
        if (cast == null) onClose();
        if (known || !strip.isKnown()) return;
        known = true;
        send(beat.equals(LaMismaCuenta.NIGHT) ? "hold" : "felt:" + who);
        if (!picks()) onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        frame(g, l(), t(), W, H, this.title, closeLabel(), mouseX, mouseY);
        if (cast != null) {
            int x = l() + 10, y = t() + HEAD + 4, h = H - HEAD - 16;
            stage(g, x, y, FACE, h, COLD);
            g.enableScissor(x, y, x + FACE, y + h);
            actor.bust(g, cast.actor(), x, y + 26, x + FACE, y + h, mouseX - x - FACE / 2F, mouseY - y - 60F);
            g.disableScissor();
            NenUI.fitText(g, this.font, cast.label(), x + 5, y + 5, FACE - 10, TEXT);
            lines(g, Plot.CUENTA.tr(beat.equals(LaMismaCuenta.NIGHT) ? "pulse.night" : "pulse.how"), stripX(), t() + HEAD + 6, stripW(), 3, DIM);
            strip.render(g, stripX(), stripY(), stripW(), STRIP_H);
            if (known) lines(g, Plot.CUENTA.tr("pulse.is." + pulse.id()), stripX(), stripY() + STRIP_H + 6, stripW(), 2, pulse == Pulse.HIS ? 0xFFBFE3FF : GOLD);
            drawActs(g, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    protected List<Act> acts() {
        List<Act> out = new ArrayList<>();
        if (known && picks()) out.add(new Act(Plot.CUENTA.tr(beat.equals(LaMismaCuenta.VILLAGE) ? "pulse.odd" : "pulse.same"), stripX(), t() + H - 30, stripW(), 18, true, () -> {
            send("this:" + who);
            onClose();
        }));
        return out;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, l() + 6, t() + 3, closeLabel())) {
            onClose();
            return true;
        }
        if (press(mx, my)) return true;
        if (strip.isOn() && hit(mx, my, stripX(), stripY(), stripW(), STRIP_H)) {
            strip.tap();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key != GLFW.GLFW_KEY_SPACE || !strip.isOn()) return super.keyPressed(key, scan, mods);
        strip.tap();
        return true;
    }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket("plot:" + action)); }
}
