package com.myhunterxh.client.screen;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.story.ExamKit;
import com.myhunterxh.story.StoryGuide;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** El Examen explicado: sus cuatro pruebas y si vas preparado. Lo enseñan el Examinador y la lista de misiones. */
final class ExamPanel {

    private record Trial(String key, Item icon, Object... numbers) {}

    private final NenScreen in;

    ExamPanel(NenScreen in) { this.in = in; }

    static Component tr(String key, Object... args) { return Component.translatable("exam.myhunterxh." + key, args); }

    private static Trial[] trials() {
        NenConfig c = NenConfig.COMMON;
        int waves = c.examArenaWaves.get(), foes = 0;
        for (int i = 1; i <= waves; i++) foes += c.examArenaBaseMobsPerWave.get() + i;
        return new Trial[] {new Trial("quiz", Items.BOOK, c.examQuizQuestions.get(), c.examQuizMinCorrect.get()),
                new Trial("arena", Items.IRON_SWORD, waves, foes),
                new Trial("workshop", Items.CRAFTING_TABLE, Math.max(1, c.examCraftingSeconds.get() / 60)),
                new Trial("netero", Items.TOTEM_OF_UNDYING, c.examFinalDuelSeconds.get())};
    }

    /** Las cuatro pruebas, una celda cada una, y lo que pasa si se falla. Devuelve la altura siguiente. */
    int trials(GuiGraphics g, int x, int y, int w, int rowH) {
        for (Trial t : trials()) {
            NenScreen.cell(g, x, y, w, rowH - 3, false, false, StoryGuide.EXAM);
            NenScreen.item(g, new ItemStack(t.icon), x + 6, y + (rowH - 19) / 2, 16);
            in.lines(g, tr(t.key), x + 28, y + 3, w - 32, 1, NenScreen.GOLD);
            in.lines(g, tr(t.key + ".text", t.numbers), x + 28, y + 13, w - 32, 2, NenScreen.TEXT);
            y += rowH;
        }
        return in.lines(g, tr("fail", NenConfig.COMMON.examRetryMinutes.get()), x, y + 1, w, 3, NenScreen.DIM);
    }

    /** Lo que conviene llevar, marcado si ya se lleva, y el consejo. */
    int kit(GuiGraphics g, Player p, int x, int y, int w) {
        for (ExamKit.Row r : ExamKit.of(p)) y = in.need(g, r.what(), r.amount(), r.isMet(), x, y, w);
        return in.lines(g, ExamKit.advice(p), x, y + 2, w, 5, ExamKit.verdict(p) == ExamKit.Verdict.LISTO ? NenScreen.GOOD : NenScreen.TEXT);
    }
}
