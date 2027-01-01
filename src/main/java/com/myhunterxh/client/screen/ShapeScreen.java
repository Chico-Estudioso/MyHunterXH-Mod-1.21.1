package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.matter.Shape;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PickShapePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Qué sale de un Hatsu que sabe hacer varias cosas ({@link Shape}). Se abre lanzándolo agachado, y lo elegido se queda puesto. */
public class ShapeScreen extends PickScreen {

    private final HatsuTechnique technique;
    private final List<Shape> shapes;

    public ShapeScreen(HatsuTechnique technique) {
        super(Component.translatable(technique.nameKey()));
        this.technique = technique;
        this.shapes = Shape.of(technique.id());
        this.sel = Math.max(0, shapes.indexOf(worn()));
    }

    private Shape worn() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? null : Shape.chosen(cap, technique.id());
    }

    private int color() { return 0xFF000000 | technique.type().getColor(); }

    @Override
    protected int count() { return shapes.size(); }

    @Override
    protected int rowH() { return 30; }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        Shape shape = shapes.get(i);
        cell(g, x, y, w, h, on, hover, color());
        item(g, shape.icon(), x + 6, y + (h - 18) / 2, 18);
        boolean worn = shape == worn();
        NenUI.fitText(g, this.font, Component.translatable(shape.nameKey()), x + 32, y + h / 2 - 4, w - 38 - (worn ? 12 : 0), TEXT);
        if (worn) g.drawString(this.font, "✔", x + w - 12, y + h / 2 - 4, GOOD, false);
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        Shape shape = shapes.get(i);
        int tall = 92;
        stage(g, x, y, w, tall, color());
        showcase(g, shape.icon(), x + w / 2, y + tall / 2, 56, color());
        int ty = y + tall + 8;
        g.drawString(this.font, Component.translatable(shape.nameKey()), x, ty, color(), false);
        ty = lines(g, Component.translatable(shape.nameKey() + ".desc"), x, ty + 13, w, 4, TEXT);
        lines(g, Component.translatable("screen.myhunterxh.shape.how"), x, ty + 5, w, 2, DIM);
    }

    /** Pinchar otra vez la que ya se está mirando es lo mismo que el botón. */
    @Override
    protected void picked(int i, int button, boolean again) { if (again) wear(); }

    private void wear() {
        PacketDistributor.sendToServer(new PickShapePacket(technique.id(), shapes.get(sel).id()));
        onClose();
    }

    @Override
    protected List<Act> acts() {
        boolean worn = shapes.get(sel) == worn();
        return List.of(new Act(Component.translatable("screen.myhunterxh.shape." + (worn ? "worn" : "wear")), detailX(), listY() + bodyH() - 18, detailW(), 18, !worn, this::wear));
    }
}
