package com.myhunterxh.client.screen;

import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.trick.Heart;
import com.myhunterxh.hatsu.trick.Hearts;
import com.myhunterxh.hatsu.trick.Ink;
import com.myhunterxh.hatsu.trick.Mirages;
import com.myhunterxh.hatsu.trick.Paper;
import com.myhunterxh.hatsu.trick.Pick;
import com.myhunterxh.hatsu.trick.Sketch;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.network.OpenTrickPacket;
import com.myhunterxh.network.PickTrickPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;

/**
 * Elegir cómo sale un Hatsu que tiene varias maneras: qué dibuja la tinta (y el cuadro donde pintar la criatura de cada cual), qué figura se dobla y para
 * qué, en qué se engaña o qué corazón va delante. Se abre lanzándolo agachado, y lo elegido se manda al cerrarla.
 */
public class TrickScreen extends PickScreen {

    /** Lado de cada punto del cuadro de dibujo. */
    private static final int DOT = 8, BOARD = Sketch.SIDE * DOT, INK = 14;

    private final String trick;
    private final TrickState state = new TrickState();
    private final byte[] sketch;
    private int use, ink = 1;

    public TrickScreen(OpenTrickPacket said) {
        super(Component.translatable("hatsu.myhunterxh." + said.trick()));
        this.trick = said.trick();
        state.load(said.state());
        state.loadHearts(said.state());
        this.sketch = state.sketch().clone();
        this.use = state.use().ordinal();
        this.sel = switch (trick) {
            case Ink.ID -> state.drawn().ordinal();
            case Paper.ID -> state.figure().ordinal();
            case Mirages.ID -> state.mirage().ordinal();
            default -> state.wornIndex();
        };
    }

    private boolean isHearts() { return trick.equals(Hearts.ID); }
    private boolean isPaper() { return trick.equals(Paper.ID); }
    /** ¿Está delante el cuadro donde se dibuja? */
    private boolean isDrawing() { return trick.equals(Ink.ID) && sel == Pick.Drawn.SKETCH.ordinal(); }

    private static Component tr(String key, Object... args) { return Component.translatable("trick.myhunterxh.screen." + key, args); }

    private Pick[] picks() {
        return switch (trick) {
            case Ink.ID -> Pick.Drawn.values();
            case Paper.ID -> Pick.Figure.values();
            default -> Pick.Mirage.values();
        };
    }

    private static ItemStack icon(Pick pick) {
        Item item = pick instanceof Pick.Drawn d ? switch (d) { case TIGER -> Items.INK_SAC; case BIRD -> Items.FEATHER; case MICE -> Items.RABBIT_FOOT; case SKETCH -> Items.BRUSH; }
                : pick instanceof Pick.Figure f ? switch (f) { case CRANE -> Items.FEATHER; case PLANE -> Items.PAPER; case FROG -> Items.SLIME_BALL; case DOLL -> Items.ARMOR_STAND; }
                : pick instanceof Pick.Use u ? switch (u) { case BURST -> Items.GUNPOWDER; case VENOM -> Items.SPIDER_EYE; case TRACK -> Items.COMPASS; case LISTEN -> Items.NOTE_BLOCK; case CARRY -> Items.BUNDLE; }
                : pick == Pick.Mirage.GROUND ? Items.GRASS_BLOCK : pick == Pick.Mirage.TWINS ? Items.ARMOR_STAND : Items.GOLDEN_APPLE;
        return new ItemStack(item);
    }

    /** Lo elegido, al cerrar, se cierre como se cierre. */
    @Override
    public void removed() {
        super.removed();
        CompoundTag extra = new CompoundTag();
        if (trick.equals(Ink.ID)) extra.putByteArray("sketch", sketch);
        if (this.minecraft != null && this.minecraft.getConnection() != null && count() > 0) PacketDistributor.sendToServer(new PickTrickPacket(trick, sel, use, extra));
    }

    // ── La lista ──────────────────────────────────────────────────────────────

    @Override
    protected int count() { return isHearts() ? state.hearts().size() : picks().length; }

    @Override
    protected int rowH() { return 26; }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        cell(g, x, y, w, h, on, hover, GOLD);
        Component name;
        if (isHearts()) {
            Heart heart = state.hearts().get(i);
            HatsuTechnique tech = heart.hatsu();
            if (tech != null) HatsuIcons.draw(g, tech, x + 5, y + (h - 16) / 2);
            name = heart.owner();
        } else {
            item(g, icon(picks()[i]), x + 5, y + (h - 16) / 2, 16);
            name = picks()[i].label();
        }
        NenUI.fitText(g, this.font, name, x + 27, y + h / 2 - 4, w - 32, TEXT);
    }

    // ── El detalle ────────────────────────────────────────────────────────────

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        if (isHearts()) {
            heart(g, state.hearts().get(i), x, y, w);
            return;
        }
        Pick pick = picks()[i];
        g.drawString(this.font, pick.label(), x, y + 2, GOLD, false);
        int ty = lines(g, pick.text(), x, y + 15, w, isDrawing() ? 2 : 4, TEXT);
        if (isPaper()) uses(g, x, w, mouseX, mouseY);
        else if (isDrawing()) board(g, mouseX, mouseY);
        else stage(g, x, ty + 8, w, 70, 0x2A2440);
        if (!isPaper() && !isDrawing()) showcase(g, icon(pick), x + w / 2, ty + 8 + 35, 48, GOLD);
    }

    private void heart(GuiGraphics g, Heart heart, int x, int y, int w) {
        HatsuTechnique tech = heart.hatsu();
        g.drawString(this.font, heart.owner(), x, y + 2, GOLD, false);
        stage(g, x, y + 16, w, 56, 0x3A1420);
        NenUI.glow(g, x + w / 2, y + 44, 26, 0xC2182B, 90, 6);
        if (tech != null) HatsuIcons.draw(g, tech, x + w / 2 - 16, y + 28, 32);
        int ty = lines(g, tech == null ? tr("heart_empty") : tr("heart_tech", Component.translatable(tech.nameKey())), x, y + 82, w, 3, TEXT);
        ty = lines(g, tr("heart_life"), x, ty + 5, w, 4, DIM);
        if (state.lifeWait() > 0) lines(g, tr("heart_wait", (state.lifeWait() + 1199) / 1200), x, ty + 5, w, 2, BAD);
    }

    /** Sin corazones no hay lista: se dice cómo se consiguen. */
    @Override
    protected void late(GuiGraphics g, int over, int mouseX, int mouseY) { if (count() == 0) lines(g, tr("no_hearts"), listX() + 20, listY() + 40, W - 56, 8, TEXT); }

    // ── Para qué se dobla ─────────────────────────────────────────────────────

    private int usesY() { return listY() + 62; }
    private int useW() { return (detailW() - 4) / 2; }

    private int useAt(double mx, double my) {
        for (int i = 0; isPaper() && i < Pick.Use.values().length; i++) if (hit(mx, my, detailX() + i % 2 * (useW() + 4), usesY() + 12 + i / 2 * 22, useW(), 20)) return i;
        return -1;
    }

    private void uses(GuiGraphics g, int x, int w, int mouseX, int mouseY) {
        g.drawString(this.font, tr("use"), x, usesY(), GOLD, false);
        int over = useAt(mouseX, mouseY);
        for (Pick.Use one : Pick.Use.values()) {
            int i = one.ordinal(), cx = x + i % 2 * (useW() + 4), cy = usesY() + 12 + i / 2 * 22;
            cell(g, cx, cy, useW(), 20, i == use, i == over, GOLD);
            item(g, icon(one), cx + 3, cy + 2, 16);
            NenUI.fitText(g, this.font, one.label(), cx + 23, cy + 6, useW() - 27, TEXT);
        }
        lines(g, Pick.Use.values()[use].text(), x, usesY() + 82, w, 4, TEXT);
    }

    // ── El cuadro ─────────────────────────────────────────────────────────────

    private int boardY() { return listY() + 38; }
    private int inkX() { return detailX() + BOARD + 10; }

    private void board(GuiGraphics g, int mouseX, int mouseY) {
        int x = detailX(), y = boardY();
        g.fill(x - 1, y - 1, x + BOARD + 1, y + BOARD + 1, EDGE);
        for (int i = 0; i < Sketch.SIZE; i++) {
            int px = x + i % Sketch.SIDE * DOT, py = y + i / Sketch.SIDE * DOT;
            int paper = (i + i / Sketch.SIDE) % 2 == 0 ? 0xFFF1EBDA : 0xFFE7E0CC;
            g.fill(px, py, px + DOT, py + DOT, sketch[i] > 0 ? 0xFF000000 | Sketch.rgb(sketch[i]) : paper);
        }
        int dot = dotAt(mouseX, mouseY);
        if (dot >= 0) g.renderOutline(x + dot % Sketch.SIDE * DOT, y + dot / Sketch.SIDE * DOT, DOT, DOT, GOLD);
        for (int k = 1; k <= Sketch.COLORS; k++) {
            int ix = inkX() + (k - 1) % 2 * (INK + 4), iy = y + (k - 1) / 2 * (INK + 4);
            g.fill(ix, iy, ix + INK, iy + INK, k == ink ? GOLD : 0xFF3A3450);
            g.fill(ix + 1, iy + 1, ix + INK - 1, iy + INK - 1, 0xFF000000 | Sketch.rgb(k));
        }
        int inked = Sketch.inked(sketch), ty = y + 4 * (INK + 4) + 4;
        ty = lines(g, tr("help"), inkX(), ty, detailX() + detailW() - inkX(), 4, DIM);
        lines(g, inked < Sketch.LEAST ? tr("more", Sketch.LEAST - inked) : tr("inked", inked * 100 / Sketch.SIZE), inkX(), ty + 3, detailX() + detailW() - inkX(), 3, inked < Sketch.LEAST ? BAD : GOOD);
    }

    private int dotAt(double mx, double my) {
        int x = (int) Math.floor((mx - detailX()) / DOT), y = (int) Math.floor((my - boardY()) / DOT);
        return isDrawing() && x >= 0 && y >= 0 && x < Sketch.SIDE && y < Sketch.SIDE ? y * Sketch.SIDE + x : -1;
    }

    private int inkAt(double mx, double my) {
        for (int k = 1; isDrawing() && k <= Sketch.COLORS; k++) if (hit(mx, my, inkX() + (k - 1) % 2 * (INK + 4), boardY() + (k - 1) / 2 * (INK + 4), INK, INK)) return k;
        return 0;
    }

    /** Pinta con el izquierdo y borra con el derecho. False si no está sobre el cuadro. */
    private boolean paint(double mx, double my, int button) {
        int dot = dotAt(mx, my);
        if (dot < 0) return false;
        sketch[dot] = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT ? 0 : (byte) ink;
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int chosen = inkAt(mx, my), purpose = useAt(mx, my);
        if (chosen > 0 || purpose >= 0) {
            click();
            if (chosen > 0) ink = chosen;
            else use = purpose;
            return true;
        }
        return paint(mx, my, button) || super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        for (double t = 0; t < 1; t += 0.2) paint(mx - dx * t, my - dy * t, button); // deprisa, el ratón salta de un punto a otro
        return paint(mx, my, button) || super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    protected List<Act> acts() {
        int y = listY() + bodyH() - 18, w = isDrawing() ? (detailW() - 6) / 2 : detailW();
        Act done = new Act(tr("done"), detailX(), y, w, 18, true, this::onClose);
        if (!isDrawing()) return count() == 0 ? List.of() : List.of(done);
        return List.of(done, new Act(tr("clear"), detailX() + w + 6, y, w, 18, Sketch.inked(sketch) > 0, () -> Arrays.fill(sketch, (byte) 0)));
    }
}
