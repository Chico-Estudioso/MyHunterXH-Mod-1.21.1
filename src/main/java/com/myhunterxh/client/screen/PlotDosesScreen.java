package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.clinic.Dose;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.cuenta.Doses;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Once males a la vez. Los seis remedios los apagan todos, pero unos deshacen lo que han hecho otros: lo que pone en la tapa del maletín dice cuáles. */
public class PlotDosesScreen extends NenScreen {

    private static final int W = 430, H = 236, FACE = 112, DOSE_W = 92, DOSE_H = 34, GAP = 4;
    private static final int LIT = 0xFFFF8A3C, LID = 0xFF3A2A1C, CHALK = 0xFFE9DEC4;

    private final GuiActor actor = new GuiActor().posed(Posture.SIT);

    public PlotDosesScreen() { super(Plot.CUENTA.tr("5.doses")); }

    private int l() { return (this.width - W) / 2; }
    private int t() { return (this.height - H) / 2; }
    private int doseX(int i) { return l() + FACE + 22 + i % 3 * (DOSE_W + GAP); }
    private int doseY(int i) { return t() + 40 + i / 3 * (DOSE_H + GAP); }

    private static int note(String key) {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? 0 : Plot.CUENTA.state(cap).note(key);
    }

    /** Ya están todos apagados. */
    @Override
    public void tick() {
        super.tick();
        if (Doses.isDone(note(LaMismaCuenta.STEP))) onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int l = l(), t = t(), given = note(LaMismaCuenta.STEP), x = l + FACE + 22, w = W - FACE - 34;
        frame(g, l, t, W, H, this.title, closeLabel(), mouseX, mouseY);
        List<Ill> lit = Doses.lit(given);
        stage(g, l + 10, t + HEAD + 4, FACE, 96, lit.isEmpty() ? 0x8FE6A0 : 0xFF8A3C);
        actor.render(g, Cast.LAZARO.actor(), l + 20, t + HEAD + 8, l + FACE, t + HEAD + 98, mouseX, mouseY);
        int ly = t + HEAD + 106;
        for (int i = 0; i < Ill.CURABLE.size(); i++) {
            Ill ill = Ill.CURABLE.get(i);
            boolean on = lit.contains(ill);
            int ix = l + 10 + i / 6 * (FACE / 2 + 1), iy = ly + i % 6 * 15;
            g.fill(ix, iy + 2, ix + 4, iy + 6, on ? LIT : 0xFF3A4A3E);
            NenUI.fitText(g, this.font, ill.label(), ix + 7, iy, FACE / 2 - 9, on ? TEXT : OFF);
        }
        NenUI.fitText(g, this.font, Plot.CUENTA.tr("5.doses.how"), x, t + HEAD + 4, w, DIM);
        for (Dose dose : Dose.values()) {
            int i = dose.ordinal(), dx = doseX(i), dy = doseY(i);
            boolean has = Doses.has(given, dose), hover = hit(mouseX, mouseY, dx, dy, DOSE_W, DOSE_H);
            cell(g, dx, dy, DOSE_W, DOSE_H, has, hover, has ? GOOD : 0xFF5A5466);
            item(g, new ItemStack(dose.item()), dx + 7, dy + 8, 18);
            NenUI.fitText(g, this.font, dose.label(), dx + 29, dy + 7, DOSE_W - 33, has ? GOOD : TEXT);
            NenUI.fitText(g, this.font, Plot.CUENTA.tr(has ? "5.doses.on" : "5.doses.off"), dx + 29, dy + 19, DOSE_W - 33, has ? GOOD : DIM);
        }
        // La tapa del maletín, con lo que escribió Leorio por dentro.
        int ry = t + 40 + 2 * (DOSE_H + GAP) + 6;
        g.fill(x, ry, x + w, t + H - 10, LID);
        g.renderOutline(x, ry, w, t + H - 10 - ry, 0xFF6A4E34);
        NenUI.fitText(g, this.font, Plot.CUENTA.tr("5.doses.lid"), x + 8, ry + 6, w - 16, GOLD);
        List<Doses.Rule> rules = Doses.rules(note(LaMismaCuenta.SEED));
        for (int i = 0; i < rules.size(); i++) NenUI.fitText(g, this.font, Plot.CUENTA.tr("5.doses.rule", rules.get(i).breaks().label(), rules.get(i).what().label()), x + 8, ry + 20 + i * 14, w - 16, CHALK);
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, l() + 6, t() + 3, closeLabel())) {
            onClose();
            return true;
        }
        for (Dose dose : Dose.values()) if (hit(mx, my, doseX(dose.ordinal()), doseY(dose.ordinal()), DOSE_W, DOSE_H)) {
            click();
            PacketDistributor.sendToServer(new PhoneActionPacket("plot:dose:" + dose.id()));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
}
