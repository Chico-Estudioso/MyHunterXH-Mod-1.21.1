package com.myhunterxh.client.race.form;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.NenKeyMappings;
import com.myhunterxh.client.hud.SkillCell;
import com.myhunterxh.client.speech.SpeechOverlay;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.FormKits;
import com.myhunterxh.race.form.FormSkill;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Lo que se ve de la forma en pantalla: lo que falta para transformarse, lo que queda y, en las de pelea, su barra de cuatro casillas. */
public final class FormBar implements LayeredDraw.Layer {

    /** Lo que mide la barra de transformarse, y ticks que se enseña el nombre al cambiar. */
    private static final int TURN_W = 120, NAME_TICKS = 120;
    /** Lo que cabe entre la esfera del aura y el reloj de la derecha. */
    private static final int HINT_W = 220;

    public static ResourceLocation icon(String id) { return MyHunterXH.id("textures/gui/form/" + id + ".png"); }

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
        Form form = ClientForm.worn();
        float partial = delta.getGameTimeDeltaPartialTick(false);
        if (form != null) worn(g, mc, form, partial);
        else if (ClientForm.isTurning() || FormInput.held() > 0) turning(g, mc, partial);
    }

    /** Hasta dónde sube, desde abajo, lo que se cuenta de una forma recién puesta, si llega hasta esa {@code x}; si no, {@code rest}. Va y viene poco a poco. */
    public static int tall(Minecraft mc, int x, int rest) {
        Form form = ClientForm.worn();
        int clock = ClientForm.wornFor();
        if (form == null || clock >= NAME_TICKS) return rest;
        List<String> hint = hint(mc.font, form);
        int wide = hint.stream().mapToInt(mc.font::width).max().orElse(0), tall = 82 + 10 * (hint.size() - 1);
        if (mc.getWindow().getGuiScaledWidth() / 2 + wide / 2 < x) return rest;
        return rest + Math.round((Math.max(rest, tall) - rest) * Math.clamp(Math.min(clock / 6.0F, (NAME_TICKS - clock) / 12.0F), 0, 1));
    }

    // ── Transformarse ─────────────────────────────────────────────────────────

    /** Primero, los segundos con la tecla apretada; después, los de cambiar, que ya piden estarse quieto. */
    private static void turning(GuiGraphics g, Minecraft mc, float partial) {
        Font font = mc.font;
        boolean turns = ClientForm.isTurning();
        Form form = turns ? ClientForm.turning() : ClientForm.offered();
        if (form == null) return;
        Component what = turns ? Component.translatable("form.myhunterxh.hud.still") : Component.translatable("form.myhunterxh.hud.hold", NenKeyMappings.NEN_BEAST.getTranslatedKeyMessage());
        int color = 0xFF000000 | form.race.color, y = g.guiHeight() / 2 + 46, half = TURN_W / 2, mid = SpeechOverlay.center(mc, Math.max(TURN_W, font.width(what)), y - 12, y + 18, partial), x = mid - half;
        g.drawCenteredString(font, form.label(), mid, y - 12, color);
        g.fill(x - 1, y - 1, x + TURN_W + 1, y + 6, 0xCC0B0B12);
        g.fill(x, y, x + Math.round(half * (turns ? 1 : FormInput.held())), y + 5, 0xFF8A8698);
        if (turns) g.fill(x + half, y, x + half + Math.round(half * ClientForm.turned()), y + 5, color);
        g.fill(x + half, y - 1, x + half + 1, y + 6, 0xFFFFFFFF);
        g.drawCenteredString(font, what, mid, y + 9, turns ? 0xFFFFFFFF : 0xFFB0B0C0);
    }

    // ── Con otra forma ────────────────────────────────────────────────────────

    private static void worn(GuiGraphics g, Minecraft mc, Form form, float partial) {
        Font font = mc.font;
        int color = 0xFF000000 | form.race.color, clock = ClientForm.wornFor();
        boolean ending = ClientForm.left() < 100;
        SkillCell.left(g, font, ClientForm.left(), ClientForm.leftPart(), ending && clock / 5 % 2 == 0 ? 0xFFFF5050 : color);
        if (!form.travels) bar(g, font, form, color, clock);
        int dry = ClientForm.extra("dry") - ClientForm.since();
        if (dry > 0) {
            Component what = Component.translatable("form.myhunterxh.hud.dry", (dry + 19) / 20);
            int y = g.guiHeight() / 2 + 34;
            g.drawCenteredString(font, what, SpeechOverlay.center(mc, font.width(what), y, y + 9, partial), y, clock / 5 % 2 == 0 ? 0xFFFF7A4A : 0xFFFFFFFF);
        }
        if (clock < NAME_TICKS) {
            int alpha = Math.min(255, (NAME_TICKS - clock) * 12);
            if (alpha <= 8) return;
            List<String> hint = hint(font, form);
            int y = g.guiHeight() - 66 - 10 * (hint.size() - 1);
            g.drawCenteredString(font, form.label(), g.guiWidth() / 2, y - 12, NenUI.withAlpha(form.race.color, alpha));
            for (String line : hint) {
                g.drawCenteredString(font, line, g.guiWidth() / 2, y, NenUI.withAlpha(0xD8D4E4, alpha));
                y += 10;
            }
        }
    }

    /** Lo que se puede hacer, en las líneas que hagan falta y sin partir ninguna cosa por la mitad. */
    private static List<String> hint(Font font, Form form) {
        List<String> out = new ArrayList<>();
        for (String part : Component.translatable("form.myhunterxh." + form.id + ".hint", NenKeyMappings.NEN_BEAST.getTranslatedKeyMessage()).getString().split(" · ")) {
            String longer = out.isEmpty() ? part : out.getLast() + " · " + part;
            if (!out.isEmpty() && font.width(longer) <= HINT_W) out.set(out.size() - 1, longer);
            else out.add(part);
        }
        return out;
    }

    /** Lo que se cuenta de una forma al pasar por encima: qué hace, su pega y, si es de pelear, sus cuatro casillas. */
    public static List<FormattedCharSequence> tip(Font font, Form form, int width) {
        List<FormattedCharSequence> out = new ArrayList<>(font.split(form.about(), width));
        out.addAll(font.split(form.cost().copy().withStyle(ChatFormatting.GRAY), width));
        int i = 0;
        for (FormSkill skill : FormKits.skills(form)) {
            out.addAll(font.split(Component.literal(++i + " · ").append(Component.translatable(skill.key())).withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(" ")).append(Component.translatable(skill.descKey()).withStyle(ChatFormatting.WHITE)), width));
        }
        return out;
    }

    private static void bar(GuiGraphics g, Font font, Form form, int color, int clock) {
        List<FormSkill> skills = FormKits.skills(form);
        int x = (g.guiWidth() - skills.size() * (SkillCell.SIDE + SkillCell.GAP) + SkillCell.GAP) / 2, y = g.guiHeight() - SkillCell.SIDE - 1;
        for (int i = 0; i < skills.size(); i++) {
            SkillCell.draw(g, font, icon(skills.get(i).id()), x + i * (SkillCell.SIDE + SkillCell.GAP), y, i, color, true, null, ClientForm.rest(i), ClientForm.restPart(i), ClientForm.held(i),
                    ClientForm.open(i), clock);
        }
    }
}
