package com.myhunterxh.client.screen;

import com.myhunterxh.story.FirstStep;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

/** La Solicitud del Examen, abierta: las primeras misiones y hacia dónde está el Examinador. */
public final class MissionsScreen extends PickScreen {

    private final MissionPanel missions = new MissionPanel(this, null);

    public MissionsScreen() {
        super(Component.translatable("item.myhunterxh.exam_sheet"));
        select(missions.now());
    }

    /** Abierta por una de las primeras misiones. */
    public MissionsScreen at(FirstStep step) {
        select(missions.count() - FirstStep.values().length + step.ordinal());
        return this;
    }

    @Override protected int listW() { return 186; }
    @Override protected int count() { return missions.count(); }
    @Override protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) { missions.row(g, i, x, y, w, h, on, hover); }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) { missions.detail(g, i, x, y, w, h, mouseX, mouseY); }

    @Override
    protected List<Act> acts() { return missions.acts(sel, detailX(), listY() + bodyH() - 18, detailW()); }
}
