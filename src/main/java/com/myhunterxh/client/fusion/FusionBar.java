package com.myhunterxh.client.fusion;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.NenKeyMappings;
import com.myhunterxh.client.hud.SkillCell;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.fusion.FusionState;
import com.myhunterxh.fusion.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Fundido, la barra es la de la pareja: tres ataques, el poder, el remate y agarrar. Encima, lo que queda de fusión. */
public final class FusionBar {

    private static final int CELL = SkillCell.SIDE, GAP = SkillCell.GAP;

    private FusionBar() {}

    public static ResourceLocation icon(String id) { return MyHunterXH.id("textures/gui/fusion/" + id + ".png"); }

    private static void icon(GuiGraphics g, String id, int x, int y) { NenUI.image(g, icon(id), x, y, 16, 16, 0, 0, 16, 16, 16, 16, 0xFFFFFFFF); }

    public static void draw(GuiGraphics g, Font font) {
        Pair pair = ClientFusion.pair();
        if (pair == null) return;
        int color = 0xFF000000 | pair.color, x0 = (g.guiWidth() - Pair.SLOTS * CELL - (Pair.SLOTS - 1) * GAP) / 2, y = g.guiHeight() - CELL - 1;

        // Lo que queda, en el sitio de la barra de experiencia.
        int fill = ClientFusion.isFinishing() ? 0xFFFFFFFF : ClientFusion.left() < 100 && ClientFusion.fusedFor() / 5 % 2 == 0 ? 0xFFFF5050 : color;
        SkillCell.left(g, font, ClientFusion.left(), ClientFusion.leftPart(), fill);

        for (int i = 0; i < Pair.SLOTS; i++) cell(g, font, pair, i, x0 + i * (CELL + GAP), y, color);

        // La ráfaga, que va en el clic y no tiene casilla. A la derecha: a la izquierda está el aura.
        side(g, font, x0 + Pair.SLOTS * (CELL + GAP) + 10, y + 11, ClientFusion.rushRest(), (int) (NenConfig.COMMON.fusionRushRest.get() * 20), color);

        if (ClientFusion.fusedFor() < 60) {
            Component name = Component.translatable(pair.key());
            int alpha = Math.min(255, (60 - ClientFusion.fusedFor()) * 12);
            if (alpha > 8) g.drawCenteredString(font, name, g.guiWidth() / 2, g.guiHeight() - 67, NenUI.withAlpha(pair.color, alpha));
        }
        if (ClientFusion.clash() > 0) clash(g, font, color);
    }

    private static void cell(GuiGraphics g, Font font, Pair pair, int slot, int x, int y, int color) {
        boolean opened = FusionState.opens(slot, ClientFusion.harmony());
        int rest = ClientFusion.rest(slot), edge = !opened ? 0xFF33333C : slot == Pair.FINISH ? NenUI.GOLD : slot == Pair.GRAB ? 0xFF8A8698 : color;
        SkillCell.draw(g, font, icon(pair.skill(slot).id()), x, y, slot, edge, slot != Pair.GRAB, opened ? null : String.valueOf(FusionState.needs(slot)), rest, ClientFusion.restPart(slot),
                ClientFusion.held(slot), ClientFusion.open(slot), ClientFusion.fusedFor());
        if (slot == Pair.POWER && opened) g.renderOutline(x - 1, y - 1, CELL + 2, CELL + 2, NenUI.withAlpha(color, rest > 0 ? 60 : 150));
        int count = ClientFusion.count(slot);
        if (opened && count > 0) {
            String n = String.valueOf(count);
            g.drawString(font, n, x + CELL - font.width(n) - 1, y + CELL - 9, 0xFFFFFFFF, true);
        }
    }

    private static void side(GuiGraphics g, Font font, int cx, int cy, int rest, int of, int color) {
        NenUI.disc(g, cx, cy, 9, 0xB0100E18);
        NenUI.ring(g, cx, cy, 9, 2, rest > 0 ? 0xFF3A3648 : color);
        if (rest > 0) NenUI.arc(g, cx, cy, 9, 2, 0, 1 - Mth.clamp(rest / (float) Math.max(1, of), 0, 1), color);
        icon(g, "rafaga", cx - 8, cy - 8);
        if (rest > 0) {
            String secs = String.valueOf((rest + 19) / 20);
            g.drawString(font, secs, cx - font.width(secs) / 2, cy - 4, 0xFFFFFFFF, true);
        }
    }

    /** El compás del choque: un aro que se cierra. Hay que pulsar cuando llega. */
    private static void clash(GuiGraphics g, Font font, int color) {
        Minecraft mc = Minecraft.getInstance();
        int every = NenConfig.COMMON.fusionClashBeat.get(), cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        float t = mc.level.getGameTime() - ClientFusion.clash() + mc.getTimer().getGameTimeDeltaPartialTick(false), phase = Mth.positiveModulo(t, every) / every;
        boolean now = phase > 0.75F || phase < 0.25F;
        com.myhunterxh.client.clash.ClashOverlay.ring(g, cx, cy, 1 - phase, now, color & 0xFFFFFF);
        g.drawCenteredString(font, Component.translatable("fusion.myhunterxh.clash"), cx, cy + 22, now ? 0xFFFFFFFF : color);
    }

    /** Fuera de la fusión, el aro de la tecla: con quién, y cuánto falta para volver a fundirse. */
    public static void ring(GuiGraphics g, Font font, FusionState state, int cx, int cy, int r) {
        Pair pair = state.pair();
        int wait = state.waitTicks(), color = 0xFF000000 | pair.color;
        boolean ready = wait <= 0 && state.harmony() >= NenConfig.COMMON.fusionHarmony.get();
        NenUI.disc(g, cx, cy, r, 0xB0100E18);
        if (wait > 0) {
            NenUI.ring(g, cx, cy, r, 2, 0xFF3A3648);
            NenUI.arc(g, cx, cy, r, 2, 0, 1 - Mth.clamp(wait / (20.0F * Math.max(1, NenConfig.COMMON.fusionWait.get())), 0, 1), color);
            g.drawCenteredString(font, String.valueOf((wait + 19) / 20), cx, cy - 4, 0xFFB0B0C0);
        } else {
            NenUI.ring(g, cx, cy, r, 2, ready ? color : 0xFF6A6676);
            g.drawCenteredString(font, NenKeyMappings.INNATE.getTranslatedKeyMessage(), cx, cy - 4, ready ? 0xFFFFFFFF : 0xFF8A8698);
        }
        g.drawString(font, state.harmony() + "%", cx + r + 4, cy - 4, ready ? color : 0xFF8A8698, true);
    }
}
