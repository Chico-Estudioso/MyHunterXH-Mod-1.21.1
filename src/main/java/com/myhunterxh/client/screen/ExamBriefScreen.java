package com.myhunterxh.client.screen;

import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.network.AcceptExamPacket;
import com.myhunterxh.story.ExamKit;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Lo que dice el Examinador antes de apuntarte: qué pruebas hay, si vas preparado y qué te falta. No se empieza hasta que lo digas. */
public final class ExamBriefScreen extends NenScreen {

    private static final int W = 440, H = 245, LEFT = 252, STAGE_H = 64;

    private final ExamPanel exam = new ExamPanel(this);
    private final GuiActor examiner = new GuiActor();

    public ExamBriefScreen() { super(ExamPanel.tr("title")); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int kitX() { return left() + LEFT + 20; }
    private int kitW() { return W - LEFT - 28; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        int l = left(), t = top(), x = kitX(), w = kitW(), y = t + HEAD;
        frame(g, l, t, W, H, this.title, closeLabel(), mouseX, mouseY);
        exam.trials(g, l + 8, y, LEFT, 40);
        if (this.minecraft != null && this.minecraft.player != null) {
            ExamKit.Verdict how = ExamKit.verdict(this.minecraft.player);
            int color = switch (how) { case LISTO -> GOOD; case JUSTO -> GOLD; case VERDE -> BAD; };
            stage(g, x, y, w, STAGE_H, color);
            examiner.render(g, "examiner", x + w / 2 - 40, y + 3, x + w / 2 + 40, y + STAGE_H - 2, mouseX, mouseY);
            g.drawString(this.font, ExamPanel.tr("verdict." + how.name().toLowerCase(java.util.Locale.ROOT)), x, y + STAGE_H + 6, color, false);
            exam.kit(g, this.minecraft.player, x, y + STAGE_H + 19, w);
        }
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    protected List<Act> acts() {
        int half = (kitW() - 4) / 2, y = top() + H - 26;
        return List.of(new Act(ExamPanel.tr("go"), kitX(), y, half, 18, true, () -> {
            PacketDistributor.sendToServer(new AcceptExamPacket());
            onClose();
        }), new Act(ExamPanel.tr("later"), kitX() + half + 4, y, half, 18, true, this::onClose));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, closeLabel())) {
            click();
            onClose();
            return true;
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }
}
