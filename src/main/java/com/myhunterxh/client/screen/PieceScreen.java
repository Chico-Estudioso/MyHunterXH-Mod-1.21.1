package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.race.RaceLooks;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PieceActionPacket;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Pieces;
import com.myhunterxh.race.piece.Slot;
import com.myhunterxh.race.piece.Worn;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Lo que llevas en el cuerpo: los cinco sitios, y en cada uno las dos piezas que caben, con lo bueno y su pega para la nota que se mire. En la mesa
 * de tu raza ({@code bench}) se hacen; desde el carnet se miran, y un autómata además las cambia.
 */
public class PieceScreen extends NenScreen {

    private static final int W = 420, H = 262;
    private static final int BODY_W = 150, TOP = HEAD + 22, BODY_H = H - TOP - 8;
    private static final int CHIP = 26, CHIP_GAP = 10;
    private static final int CARD_X = 8 + BODY_W + 10, CARD_W = W - CARD_X - 8, CARD_H = 88;
    private static final int LETTER = 17, BUTTON = 86;
    /** A qué altura del cuerpo queda cada sitio, de la cabeza a los pies. */
    private static final double[] HEIGHT = {0.17, 0.44, 0.36, 0.78, 0.40};
    private static final int[] SIDE = {0, -22, 6, -8, 0};

    private final Screen parent;
    private final boolean bench;
    private Slot slot = Slot.CABEZA;
    /** La nota que se está mirando de cada pieza. Sin elegir ninguna, la que venga al caso. */
    private final Map<Piece, Grade> looking = new EnumMap<>(Piece.class);

    public PieceScreen(Screen parent, boolean bench) {
        super(Component.translatable("screen.myhunterxh.race.title"));
        this.parent = parent;
        this.bench = bench;
    }

    /** Para las fotos: abre por ese sitio. */
    public PieceScreen at(Slot which) {
        slot = which;
        return this;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("piece.myhunterxh." + key, args); }

    /** Cómo se llaman las piezas de esa raza: injertos, aguas, trofeos… */
    static Component tab(Race race) { return tr("tab." + race.id); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int cardY(int i) { return top() + TOP + i * (CARD_H + 4); }
    private int chipY(int i) { return top() + TOP + 8 + i * (CHIP + CHIP_GAP); }
    private String back() { return parent == null ? closeLabel() : "« " + Component.translatable("gui.back").getString(); }

    private static @Nullable RaceState state() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? null : cap.race();
    }

    /** Las dos que caben en el sitio elegido. */
    private List<Piece> pieces(RaceState s) { return Piece.of(s.race()).stream().filter(p -> p.slot == slot).toList(); }

    private static @Nullable Grade wornGrade(RaceState s, Piece piece) {
        Worn on = s.worn(piece.slot);
        return on != null && on.piece() == piece ? on.grade() : null;
    }

    private Grade grade(RaceState s, Piece piece) {
        Grade chosen = looking.get(piece), on = wornGrade(s, piece);
        if (chosen != null) return chosen;
        Grade best = bench && this.minecraft != null && this.minecraft.player != null ? Pieces.best(this.minecraft.player, piece) : null;
        if (best != null && (on == null || !on.atLeast(best))) return best;
        return on != null ? on : s.spare(piece) != null ? s.spare(piece).grade() : Grade.D;
    }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        RaceState s = state();
        LocalPlayer me = this.minecraft.player;
        if (s == null || me == null) return;
        Race race = s.race();
        int l = left(), t = top(), color = 0xFF000000 | race.color;
        frame(g, l, t, W, H, bench ? ModBlocks.RACE_TABLES.get(race).get().getName() : race.card(), back(), mouseX, mouseY);
        g.fill(l, t + HEAD - 5, l + W, t + HEAD - 4, color);
        if (bench) g.drawCenteredString(this.font, tr("bench"), l + W / 2, t + HEAD + 6, DIM);
        else tabs(g, List.of(RaceScreen.tab(), tab(race)), 1, l + 8, t + HEAD + 2, W - 16, mouseX, mouseY);

        List<Piece> two = pieces(s);
        Piece over = null;
        for (int i = 0; i < two.size(); i++) if (hit(mouseX, mouseY, l + CARD_X, cardY(i), CARD_W, CARD_H)) over = two.get(i);
        RaceLooks.tryOn(over == null ? null : new Worn(over, grade(s, over)));
        body(g, s, color, l + 8, t + TOP, mouseX, mouseY);
        for (int i = 0; i < two.size(); i++) card(g, s, me, two.get(i), l + CARD_X, cardY(i), mouseX, mouseY);
        lines(g, foot(s, over), l + CARD_X + 2, cardY(2) + 1, CARD_W - 4, 2, bench && s.worn(slot) != null && over == null && !Pieces.keeps(s) ? BAD : DIM);
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partial);
    }

    /** Tu cuerpo y sus cinco sitios, cada uno unido a la parte que es. */
    private void body(GuiGraphics g, RaceState s, int color, int x, int y, int mouseX, int mouseY) {
        stage(g, x, y, BODY_W, BODY_H, color);
        int cx = x + CHIP + (BODY_W - CHIP) / 2 + 4;
        NenUI.glow(g, cx, y + BODY_H / 2, 46, color & 0xFFFFFF, 60, 6);
        NenUI.playerIn(g, x + CHIP + 8, y + 8, x + BODY_W, y + BODY_H - 6, 78, mouseX, mouseY);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200); // por delante del cuerpo
        for (Slot each : Slot.values()) {
            int i = each.ordinal(), cy = chipY(i);
            boolean on = each == slot, hover = hit(mouseX, mouseY, x + 5, cy, CHIP, CHIP);
            Worn worn = s.worn(each);
            int tone = worn == null ? on ? GOLD : OFF : 0xFF000000 | worn.grade().color;
            int px = cx + SIDE[i], py = y + 8 + (int) ((BODY_H - 14) * HEIGHT[i]);
            if (on || hover) {
                NenUI.line(g, x + 5 + CHIP, cy + CHIP / 2, px, py, NenUI.withAlpha(tone, 0xB0));
                NenUI.disc(g, px, py, 3, tone);
            }
            g.fill(x + 5, cy, x + 5 + CHIP, cy + CHIP, tone);
            g.fill(x + 6, cy + 1, x + 4 + CHIP, cy + CHIP - 1, on || hover ? CELL_ON : CELL);
            if (worn == null) g.drawCenteredString(this.font, "+", x + 5 + CHIP / 2, cy + CHIP / 2 - 4, tone);
            else {
                item(g, worn.piece().need.icon(), x + 10, cy + 5, 16);
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.drawString(this.font, worn.grade().name(), x + 3 + CHIP - this.font.width(worn.grade().name()), cy + CHIP - 9, tone);
                g.pose().popPose();
            }
            if (hover) g.renderTooltip(this.font, worn == null ? each.label() : worn.piece().label(), mouseX, mouseY);
        }
        g.pose().popPose();
    }

    private void card(GuiGraphics g, RaceState s, LocalPlayer me, Piece piece, int x, int y, int mouseX, int mouseY) {
        Grade grade = grade(s, piece), on = wornGrade(s, piece);
        Worn spare = s.spare(piece);
        cell(g, x, y, CARD_W, CARD_H, on != null, false, on != null ? 0xFF000000 | on.color : spare != null ? EDGE : OFF);
        item(g, piece.need.icon(), x + 7, y + 5, 16);
        Component how = on != null ? tr("worn", on.name()) : spare != null ? tr("spare", spare.grade().name()) : Component.empty();
        int wide = this.font.width(how);
        NenUI.fitText(g, this.font, piece.label(), x + 28, y + 5, CARD_W - 40 - wide, on != null ? GOLD : TEXT);
        g.drawString(this.font, how, x + CARD_W - 6 - wide, y + 5, on != null ? 0xFF000000 | on.color : DIM, false);
        cost(g, me, piece, grade, x + 28, y + 15, CARD_W - 34);
        int ty = change(g, "+", piece.good.text(grade), GOOD, x + 7, y + 27);
        change(g, "–", piece.bad.text(grade), BAD, x + 7, ty);
        if (piece.waits()) {
            g.drawString(this.font, tr("waits"), x + 7, y + CARD_H - 13, DIM, false);
            return;
        }
        for (Grade each : Grade.values()) {
            int lx = letterX(x, each), ly = y + CARD_H - 17;
            boolean chosen = each == grade, hover = hit(mouseX, mouseY, lx, ly, LETTER - 2, 13);
            boolean can = bench && Pieces.canMake(me, piece, each);
            g.fill(lx, ly, lx + LETTER - 2, ly + 13, chosen || hover ? CELL_ON : 0xFF100D17);
            if (chosen) g.fill(lx, ly + 12, lx + LETTER - 2, ly + 13, 0xFF000000 | each.color);
            g.drawCenteredString(this.font, each.name(), lx + LETTER / 2 - 1, ly + 3, chosen || can || !bench ? 0xFF000000 | each.color : OFF);
        }
    }

    private static int letterX(int x, Grade grade) { return x + 7 + grade.ordinal() * LETTER; }

    /** Lo que cuesta con esa nota, y cuánto se lleva encima. */
    private void cost(GuiGraphics g, LocalPlayer me, Piece piece, Grade grade, int x, int y, int w) {
        int have = Pieces.count(me, piece, grade), need = NenConfig.COMMON.racePieceCost.get(), iron = Pieces.iron(piece);
        Component text = tr("cost", piece.need.label(), grade.name(), have, need);
        boolean met = have >= need;
        if (iron > 0) {
            text = text.copy().append(" · ").append(tr("cost.iron", new ItemStack(Items.IRON_INGOT).getHoverName(), Pieces.ironOf(me), iron));
            met &= Pieces.ironOf(me) >= iron;
        }
        NenUI.fitText(g, this.font, text, x, y, w, met ? GOOD : DIM);
    }

    private int change(GuiGraphics g, String sign, Component text, int color, int x, int y) {
        g.drawString(this.font, sign, x, y, color, false);
        return lines(g, text, x + 9, y, CARD_W - 22, 2, color) + 1;
    }

    /** Debajo de las dos: de dónde sale la que se mira, o lo que hay que saber antes de cambiar nada. */
    private Component foot(RaceState s, @Nullable Piece over) {
        if (over != null) return over.need.where();
        if (Pieces.keeps(s)) return tr("foot.keeps");
        return bench ? tr(s.worn(slot) == null ? "foot.empty" : "foot.lost") : tr("foot.table", ModBlocks.RACE_TABLES.get(s.race()).get().getName());
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        RaceState s = state();
        List<Act> out = new ArrayList<>();
        if (s == null || this.minecraft.player == null) return out;
        List<Piece> two = pieces(s);
        for (int i = 0; i < two.size(); i++) {
            Piece piece = two.get(i);
            if (piece.waits()) continue;
            int x = left() + CARD_X + CARD_W - BUTTON - 5, y = cardY(i) + CARD_H - 18;
            Grade grade = grade(s, piece), on = wornGrade(s, piece);
            Worn spare = s.spare(piece);
            if (bench && (on == null || !on.atLeast(grade)) && (spare == null || !spare.grade().atLeast(grade))) {
                boolean can = Pieces.canMake(this.minecraft.player, piece, grade);
                out.add(new Act(tr(on == null ? "make" : "better"), x, y, BUTTON, 14, can, () -> {
                    looking.remove(piece);
                    send(PieceActionPacket.Kind.MAKE, piece.id + ":" + grade.name());
                }));
            } else if (on != null) {
                if (bench || Pieces.keeps(s)) out.add(new Act(tr("off"), x, y, BUTTON, 14, true, () -> send(PieceActionPacket.Kind.OFF, slot.id)));
            } else if (spare != null) {
                out.add(new Act(tr("swap"), x, y, BUTTON, 14, true, () -> send(PieceActionPacket.Kind.SWAP, piece.id)));
            }
        }
        if (Pieces.holdRows(s) > 0) {
            out.add(new Act(tr("hold"), left() + 8 + BODY_W - 66, top() + H - 26, 62, 14, true, () -> send(PieceActionPacket.Kind.HOLD, "")));
        }
        return out;
    }

    private static void send(PieceActionPacket.Kind kind, String arg) { PacketDistributor.sendToServer(new PieceActionPacket(kind, arg)); }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int l = left(), t = top();
        if (inBackChip(mx, my, l + 6, t + 3, back())) {
            onClose();
            return true;
        }
        if (!bench && tabAt(2, l + 8, t + HEAD + 2, W - 16, mx, my) == 0) {
            click();
            this.minecraft.setScreen(new RaceScreen(parent));
            return true;
        }
        for (Slot each : Slot.values()) {
            if (!hit(mx, my, l + 13, chipY(each.ordinal()), CHIP, CHIP)) continue;
            click();
            slot = each;
            return true;
        }
        if (press(mx, my)) return true;
        RaceState s = state();
        List<Piece> two = s == null ? List.of() : pieces(s);
        for (int i = 0; i < two.size(); i++) {
            for (Grade each : Grade.values()) {
                if (two.get(i).waits() || !hit(mx, my, letterX(l + CARD_X, each), cardY(i) + CARD_H - 17, LETTER - 2, 13)) continue;
                click();
                looking.put(two.get(i), each);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void removed() {
        RaceLooks.tryOn((Worn) null);
        super.removed();
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }
}
