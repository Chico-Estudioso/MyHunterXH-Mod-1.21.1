package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.letter.GlyphArt;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hunt.game.MiniGame;
import com.myhunterxh.hunt.game.Recording;
import com.myhunterxh.letter.Glyph;
import com.myhunterxh.letter.Glyph.Surface;
import com.myhunterxh.letter.Letters;
import com.myhunterxh.letter.TraceGame;
import com.myhunterxh.letter.Written;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.in.InHandler;
import com.myhunterxh.network.LetterResultPacket;
import com.myhunterxh.network.OpenLetterPacket;
import com.myhunterxh.network.WriteLetterPacket;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Escribir letras de Nen: a la izquierda, las seis; en medio, el papel; a la derecha, dónde va y lo que cuesta. Se traza con el ratón, con el clic apretado, o se
 * copia una que ya se sepa. El trazo se graba y se manda entero: la nota la pone el servidor.
 */
public class LetterScreen extends NenScreen {

    private static final int W = 460, H = 250, LIST_W = 100, ROW = 36, SIDE_W = 96, ICON = 18, ACROSS = 5, DOWN = 4;
    private static final int PAPER = 0xFFE9DDBE, PAPER_EDGE = 0xFFB99F6C, GUIDE = 0xFFD0BD94, GUIDE_ON = 0xFFB0904F, INK = 0xFF2A1E2C, INK_OFF = 0xFF8A4A1E, INK_BAD = 0xFFB8302C;
    /** Grueso del trazo de la muestra, y del que va dejando quien escribe. */
    private static final float THICK = 0.075F;
    private static final double TRAIL = 6.5;

    private enum Step { CHOOSING, READY, PLAYING, COPYING, WAITING, RESULT }

    private final OpenLetterPacket data;
    private Glyph glyph = Glyph.BURST;
    private Surface surface;
    private String technique = "";
    private int page;
    private Step step = Step.CHOOSING;
    private Recording play;
    private boolean down;
    private long last, copyFrom, resultAt;
    private double owed, wasX, wasY;
    private LetterResultPacket result;
    /** Para las fotos de la CI: todo se queda parado donde esté. */
    private boolean frozen;

    public LetterScreen(OpenLetterPacket data) {
        super(tr("title"));
        this.data = data;
        this.surface = data.ground() ? Surface.GROUND : Surface.WEAPON;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("letter.myhunterxh.screen." + key, args); }

    private static INenCapability cap() { return ClientNenData.localPlayer(); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int boardX() { return left() + 8 + LIST_W + 6; }
    private int boardY() { return top() + HEAD; }
    private int sideX() { return boardX() + MiniGame.W + 6; }

    /** Dónde se escribe de verdad la elegida: las de pergamino no dan a elegir. */
    private Surface where() { return glyph.isScroll() ? Surface.SCROLL : surface; }

    /** Las técnicas suyas que caben en un pergamino, siempre en el mismo orden. */
    private List<HatsuTechnique> techniques() {
        return cap().getLearnedHatsu().stream().map(Written::writable).filter(Objects::nonNull)
                .sorted(Comparator.comparing((HatsuTechnique t) -> t.rank()).thenComparing(HatsuTechnique::type).thenComparing(HatsuTechnique::id)).toList();
    }

    private @Nullable HatsuTechnique picked() { return glyph == Glyph.ART ? Written.writable(technique) : null; }

    private @Nullable String whyNot(boolean copies) { return Letters.whyNot(this.minecraft.player, cap(), glyph, where(), picked(), copies, data.ground(), data.hidden()); }

    // ── Escribir ──────────────────────────────────────────────────────────────

    private void trace() {
        play = new Recording(new TraceGame(glyph));
        step = Step.READY;
        down = false;
    }

    /** El primer clic ya cuenta: si cae en la punta, empieza a pintar. */
    private void start() {
        step = Step.PLAYING;
        down = true;
        last = Util.getMillis();
        owed = 0;
        wasX = mouseX();
        wasY = mouseY();
    }

    private void copy() {
        step = Step.COPYING;
        copyFrom = Util.getMillis();
    }

    private void send(int[] samples) {
        step = Step.WAITING;
        PacketDistributor.sendToServer(new WriteLetterPacket(glyph.id, where().ordinal(), technique, samples));
    }

    /** Lo que dice el servidor. Con algo en el suelo ya no hay nada más que hacer aquí: se ve al cerrar. */
    public void result(LetterResultPacket said) {
        result = said;
        resultAt = Util.getMillis();
        step = Step.RESULT;
    }

    private void closeResult() {
        boolean done = result != null && result.written() && where() == Surface.GROUND;
        step = Step.CHOOSING;
        play = null;
        result = null;
        if (done) onClose();
    }

    private double mouseX() { return this.minecraft.mouseHandler.xpos() * this.width / Math.max(1, this.minecraft.getWindow().getScreenWidth()) - boardX(); }
    private double mouseY() { return this.minecraft.mouseHandler.ypos() * this.height / Math.max(1, this.minecraft.getWindow().getScreenHeight()) - boardY(); }

    private float copied() { return Math.min(1, (Util.getMillis() - copyFrom) / (Letters.copyTicks(glyph) * 50.0F)); }

    /** Avanza al ritmo del reloj, a pasos iguales: así el servidor puede repetirlo. */
    private void advance() {
        if (frozen) return;
        if (step == Step.COPYING && copied() >= 1) send(new int[0]);
        if (step != Step.PLAYING) return;
        long now = Util.getMillis();
        owed = Math.min(0.25, owed + (now - last) / 1000.0);
        last = now;
        int steps = (int) (owed / Recording.STEP);
        double x = mouseX(), y = mouseY();
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) steps;
            play.step(wasX + (x - wasX) * t, wasY + (y - wasY) * t, down);
        }
        if (steps > 0) {
            owed -= steps * Recording.STEP;
            wasX = x;
            wasY = y;
        }
        if (play.game().isOver()) send(play.samples());
    }

    /** Dejarla a medias gasta el papel, como si hubiera salido mal. */
    @Override
    public void removed() {
        if (step == Step.PLAYING && !frozen && !((TraceGame) play.game()).ink().isEmpty()) send(play.samples());
        super.removed();
    }

    // ── Para las fotos ────────────────────────────────────────────────────────

    /** Con esa letra delante, y esa técnica si es la de técnica. */
    public LetterScreen at(Glyph g, String tech) {
        glyph = g;
        technique = tech;
        return this;
    }

    /** Trazada hasta esa parte por alguien a quien le tiembla la mano eso, en píxeles. */
    public LetterScreen traced(double part, double shake) {
        trace();
        step = Step.PLAYING;
        frozen = true;
        TraceGame game = (TraceGame) play.game();
        for (int i = 0; i < Recording.MAX && !game.isOver() && (game.stroke() + game.done() / (double) game.line(game.stroke()).length) / game.strokes() < part; i++) {
            double[] at = game.ideal();
            play.step(at[0] + Math.sin(i * 0.7) * shake, at[1] + Math.cos(i * 0.45) * shake, at[2] > 0);
        }
        return this;
    }

    public LetterScreen copying(float part) {
        copy();
        copyFrom -= Math.round(Letters.copyTicks(glyph) * 50 * part);
        frozen = true;
        return this;
    }

    public LetterScreen ended(LetterResultPacket said) {
        result(said);
        return this;
    }

    // ── Entrada ───────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (step == Step.PLAYING) {
            down = true;
            return true;
        }
        if (step == Step.WAITING || cap() == null) return true;
        if (step == Step.RESULT) {
            if (Util.getMillis() - resultAt > 350) closeResult();
            return true;
        }
        if (inBackChip(mx, my, left() + 6, top() + 3, closeLabel())) {
            onClose();
            return true;
        }
        if (step == Step.READY && hit(mx, my, boardX(), boardY(), MiniGame.W, MiniGame.H)) {
            start();
            return true;
        }
        for (Glyph g : Glyph.values()) {
            if (!hit(mx, my, left() + 8, rowY(g), LIST_W, ROW - 2)) continue;
            glyph = g;
            return chosen();
        }
        int tab = glyph.isScroll() ? -1 : tabAt(2, sideX(), boardY() + 13, SIDE_W + 2, mx, my);
        if (tab >= 0) {
            surface = Surface.of(tab);
            return chosen();
        }
        if (glyph == Glyph.ART) {
            List<HatsuTechnique> all = techniques();
            for (int i = page * ACROSS * DOWN; i < Math.min(all.size(), (page + 1) * ACROSS * DOWN); i++) {
                if (!hit(mx, my, iconX(i), iconY(i), ICON, ICON)) continue;
                technique = all.get(i).id();
                return chosen();
            }
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }

    /** Cambiar de idea antes de empezar vuelve al principio: lo que se pide se mira otra vez. */
    private boolean chosen() {
        click();
        step = Step.CHOOSING;
        play = null;
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        down = false;
        return super.mouseReleased(mx, my, button);
    }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    private int rowY(Glyph g) { return top() + HEAD + g.ordinal() * ROW; }
    private int iconX(int i) { return sideX() + 3 + i % ACROSS * ICON; }
    private int iconY(int i) { return top() + HEAD + 14 + i / ACROSS % DOWN * ICON; }

    @Override
    protected List<Act> acts() {
        if (step == Step.PLAYING || step == Step.WAITING || step == Step.RESULT) return List.of();
        int x = sideX(), y = top() + H - 52;
        List<Act> out = new ArrayList<>();
        out.add(new Act(tr("trace"), x, y, SIDE_W, 20, step == Step.CHOOSING && whyNot(false) == null, this::trace));
        out.add(new Act(tr("copy"), x, y + 23, SIDE_W, 20, step == Step.CHOOSING && whyNot(true) == null, this::copy));
        if (glyph == Glyph.ART && techniques().size() > ACROSS * DOWN) {
            int pages = (techniques().size() + ACROSS * DOWN - 1) / (ACROSS * DOWN);
            out.add(new Act(Component.literal(page + 1 + "/" + pages + " »"), x + SIDE_W - 30, boardY() - 1, 30, 12, true, () -> page = (page + 1) % pages));
        }
        return out;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        frame(g, left(), top(), W, H, this.title, closeLabel(), mouseX, mouseY);
        if (cap() != null) {
            advance();
            for (Glyph each : Glyph.values()) renderRow(g, each, mouseX, mouseY);
            renderBoard(g);
            renderFoot(g, boardX(), boardY() + MiniGame.H + 5);
            renderSide(g, mouseX, mouseY);
            drawActs(g, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderRow(GuiGraphics g, Glyph each, int mouseX, int mouseY) {
        int x = left() + 8, y = rowY(each), best = cap().letters().best(each);
        boolean free = step == Step.CHOOSING || step == Step.READY || step == Step.COPYING;
        cell(g, x, y, LIST_W, ROW - 2, each == glyph, free && hit(mouseX, mouseY, x, y, LIST_W, ROW - 2), each == glyph ? GOLD : 0xFF000000 | each.color);
        GlyphArt.draw(g, each, x + 7, y + 4, 26, best > 0 ? 0xFF000000 | each.color : OFF, 0.1F);
        NenUI.fitText(g, this.font, Component.translatable(each.key()), x + 39, y + 8, LIST_W - 43, each == glyph ? GOLD : TEXT);
        Component note = best > 0 ? tr("best", best) : tr("new");
        NenUI.fitText(g, this.font, note, x + 39, y + 19, LIST_W - 43, best >= NenConfig.COMMON.letterPerfect.get() ? GOOD : DIM);
    }

    private void renderBoard(GuiGraphics g) {
        int x = boardX(), y = boardY();
        g.fill(x, y, x + MiniGame.W, y + MiniGame.H, PAPER_EDGE);
        g.fillGradient(x + 1, y + 1, x + MiniGame.W - 1, y + MiniGame.H - 1, PAPER, NenUI.lerp(PAPER, PAPER_EDGE, 0.25F));
        float gx = x + (float) TraceGame.LEFT, gy = y + (float) TraceGame.TOP;
        if (step == Step.COPYING) {
            GlyphArt.draw(g, glyph, gx, gy, TraceGame.SIDE, GUIDE, THICK);
            GlyphArt.draw(g, glyph, gx, gy, TraceGame.SIDE, INK, THICK, copied());
            return;
        }
        if (play == null) {
            GlyphArt.draw(g, glyph, gx, gy, TraceGame.SIDE, step == Step.RESULT && result != null && result.written() ? INK : GUIDE, THICK);
            for (int s = 0; s < glyph.strokes(); s++) number(g, s, gx, gy, INK_OFF);
        } else {
            TraceGame game = (TraceGame) play.game();
            GlyphArt.draw(g, glyph, gx, gy, TraceGame.SIDE, GUIDE, THICK);
            if (!game.isOver()) {
                double[][] line = glyph.stroke(game.stroke());
                GlyphArt.stroke(g, line, gx, gy, TraceGame.SIDE, GUIDE_ON, THICK, game.done(), line.length);
            }
            g.enableScissor(x + 1, y + 1, x + MiniGame.W - 1, y + MiniGame.H - 1);
            GlyphArt.ink(g, game, x, y, TRAIL, INK, INK_OFF, INK_BAD);
            g.disableScissor();
            if (!game.isOver()) tip(g, game, x, y);
        }
        if (step == Step.READY && Util.getMillis() / 500 % 2 == 0) g.drawCenteredString(this.font, tr("start"), x + MiniGame.W / 2, y + MiniGame.H - 11, GOLD);
    }

    /** El número de un trazo, junto a su punta. */
    private void number(GuiGraphics g, int s, float gx, float gy, int color) {
        double[] tip = glyph.stroke(s)[0], next = glyph.stroke(s)[Math.min(6, glyph.stroke(s).length - 1)];
        double dx = tip[0] - next[0], dy = tip[1] - next[1], far = Math.max(0.01, Math.hypot(dx, dy));
        g.drawString(this.font, String.valueOf(s + 1), Math.round(gx + (float) (tip[0] * TraceGame.SIDE + dx / far * 9) - 2), Math.round(gy + (float) (tip[1] * TraceGame.SIDE + dy / far * 9) - 4), color, false);
    }

    /** Dónde hay que apoyar el pincel, o por dónde va. */
    private void tip(GuiGraphics g, TraceGame game, int x, int y) {
        double[] at = game.line(game.stroke())[game.done()];
        int cx = x + (int) Math.round(at[0]), cy = y + (int) Math.round(at[1]);
        NenUI.glow(g, cx, cy, 5, glyph.color, 130, 4);
        NenUI.disc(g, cx, cy, 3, 0xFF000000 | glyph.color);
        NenUI.disc(g, cx, cy, 1, 0xFFFFFFFF);
        if (game.done() == 0) number(g, game.stroke(), x + (float) TraceGame.LEFT, y + (float) TraceGame.TOP, INK_BAD);
    }

    /** Cómo ha quedado, debajo del papel: así se ve la letra entera. */
    private void renderResult(GuiGraphics g, int x, int y, int h) {
        boolean refused = !result.why().isEmpty(), good = result.written();
        cell(g, x, y, MiniGame.W, h, true, false, good ? GOOD : BAD);
        int tx = x + 8;
        if (!refused) {
            String note = String.valueOf(result.note());
            g.pose().pushPose();
            g.pose().translate(x + 10, y + 13, 0);
            g.pose().scale(3, 3, 1);
            g.drawString(this.font, note, 0, 0, good ? GOLD : BAD, false);
            g.pose().popPose();
            tx = x + 18 + this.font.width(note) * 3;
        }
        Component said = refused ? Component.translatable("letter.myhunterxh.why." + result.why())
                : !good ? tr("failed", NenConfig.COMMON.letterLearn.get()) : result.learned() ? tr("learned") : result.improved() ? tr("improved") : tr("written");
        lines(g, said, tx, y + 10, x + MiniGame.W - 6 - tx, 3, TEXT);
        if (Util.getMillis() / 500 % 2 == 0) g.drawString(this.font, tr("go_on"), tx, y + h - 13, DIM, false);
    }

    /** Debajo del papel: lo que hace ahí donde se va a escribir, o cómo va el trazo. */
    private void renderFoot(GuiGraphics g, int x, int y) {
        int h = top() + H - 8 - y;
        if (step == Step.RESULT && result != null) {
            renderResult(g, x, y, h);
            return;
        }
        cell(g, x, y, MiniGame.W, h, false, false, 0xFF000000 | glyph.color);
        if (play != null && step == Step.PLAYING) {
            MiniGame game = play.game();
            float part = (float) game.timePart();
            bar(g, x + 8, y + 8, MiniGame.W - 16, 4, part, part < 0.25 ? BAD : 0xFF5FC8FF);
            int going = game.heading(), learn = NenConfig.COMMON.letterLearn.get();
            g.drawString(this.font, tr("going", going), x + 8, y + 18, going < learn ? BAD : GOOD, false);
            lines(g, tr("how"), x + 8, y + 31, MiniGame.W - 14, 3, DIM);
            return;
        }
        HatsuTechnique tech = picked();
        Component name = tech != null ? Component.translatable(tech.nameKey()) : Component.translatable(glyph.key());
        NenUI.fitText(g, this.font, name, x + 8, y + 6, MiniGame.W - 14, GOLD);
        int ty = lines(g, Component.translatable(glyph.key() + "." + where().name().toLowerCase(Locale.ROOT)), x + 8, y + 18, MiniGame.W - 14, 3, TEXT);
        String why = step == Step.CHOOSING ? whyNot(false) : null;
        if (why != null) lines(g, Component.translatable("letter.myhunterxh.why." + why), x + 8, Math.min(ty + 1, y + h - 11), MiniGame.W - 14, 1, BAD);
        else if (data.hidden() && where() == Surface.GROUND) lines(g, tr("hidden"), x + 8, Math.min(ty + 1, y + h - 11), MiniGame.W - 14, 1, 0xFFB79CFF);
    }

    /** Dónde se escribe o qué técnica, y lo que cuesta. Las pestañas van en el orden de {@link Surface}. */
    private void renderSide(GuiGraphics g, int mouseX, int mouseY) {
        int x = sideX(), y = boardY();
        g.drawString(this.font, tr(glyph == Glyph.ART ? "which" : "where"), x, y + 1, DIM, false);
        int ny = y + 36;
        if (glyph == Glyph.STORE) tabs(g, List.of(tr("scroll")), 0, x, y + 13, SIDE_W + 2, mouseX, mouseY);
        else if (!glyph.isScroll()) tabs(g, List.of(tr("weapon"), tr("ground")), surface.ordinal(), x, y + 13, SIDE_W + 2, mouseX, mouseY);
        else {
            List<HatsuTechnique> all = techniques();
            if (all.isEmpty()) lines(g, tr("none"), x, y + 16, SIDE_W, 6, DIM);
            for (int i = page * ACROSS * DOWN; i < Math.min(all.size(), (page + 1) * ACROSS * DOWN); i++) {
                int ix = iconX(i), iy = iconY(i);
                boolean on = all.get(i).id().equals(technique), resting = cap().getHatsuCooldown(all.get(i).id()) > 0;
                if (on || hit(mouseX, mouseY, ix, iy, ICON, ICON)) g.fill(ix, iy, ix + ICON, iy + ICON, on ? GOLD : OFF);
                HatsuIcons.draw(g, all.get(i), ix + 1, iy + 1);
                if (resting) g.fill(ix + 1, iy + 1, ix + ICON - 1, iy + ICON - 1, 0xA0000000);
            }
            ny = y + 14 + DOWN * ICON + 6;
        }
        HatsuTechnique tech = picked();
        int paper = Letters.paper(glyph), have = Letters.papers(this.minecraft.player);
        ny = need(g, tr("paper"), Math.min(have, 99) + "/" + paper, have >= paper, x, ny, SIDE_W);
        if (glyph == Glyph.ART && tech == null) return;
        float aura = Letters.aura(cap(), glyph, tech) * (data.hidden() && where() == Surface.GROUND ? InHandler.costMult(cap()) : 1);
        ny = need(g, tr("aura"), String.valueOf(Math.round(aura)), cap().getCurrentAura() >= aura, x, ny, SIDE_W);
        int best = cap().letters().best(glyph);
        if (best > 0) lines(g, tr("copies_at", Letters.copyNote(best)), x, ny + 3, SIDE_W, 2, DIM);
    }
}
