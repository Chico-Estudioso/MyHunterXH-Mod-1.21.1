package com.myhunterxh.client.screen;

import com.myhunterxh.client.race.RaceLooks;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.exam.PersonalityTest;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.network.StoryChoicePacket;
import com.myhunterxh.network.EyeRowPacket;
import com.myhunterxh.network.SubmitCharacterPacket;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Trait;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Creación de personaje: test de personalidad (solo orientativo, no decide tu Nen), raza, linaje si es humana, resumen y si quieres
 * seguir la historia. Tu personaje está delante todo el rato, con lo que se le nota de la raza que se mira.
 */
public class CharacterCreationScreen extends NenScreen {

    private static final int W = 440;
    private static final int H = 268;
    private static final int STAGE_W = 126;
    private static final HunterClan[] CLANS = HunterClan.selectable();

    private static final Race[] RACES = Race.values();

    private enum Phase { TEST, RACE, CLAN, SUMMARY, STORY }

    private Phase phase = Phase.TEST;
    private final int[] answers = new int[PersonalityTest.size()];
    private final GuiActor gon = new GuiActor();
    private final GuiActor netero = new GuiActor();
    private int question;
    private int race;
    private int clan;
    private int eyes;

    public CharacterCreationScreen() {
        super(Component.translatable("character.myhunterxh.title"));
        java.util.Arrays.fill(answers, -1);
    }

    /** Para las fotos: la abre en otro paso (0 test, 1 raza, 2 linaje, 3 resumen, 4 camino) con esa raza y ese linaje ya mirados. */
    public CharacterCreationScreen step(int index, Race who, int lineage) {
        phase = Phase.values()[index];
        race = who.ordinal();
        clan = lineage;
        return this;
    }

    private Race race() { return RACES[race]; }

    /** Solo las personas eligen linaje: a las demás, ese paso se les salta. */
    private boolean hasLineage() { return race() == Race.HUMANA; }

    /** Los pasos de quien ha elegido esta raza. */
    private List<Phase> path() {
        return hasLineage() || phase.ordinal() <= Phase.RACE.ordinal() ? List.of(Phase.values()) : List.of(Phase.TEST, Phase.RACE, Phase.SUMMARY, Phase.STORY);
    }

    @Override
    public void removed() {
        RaceLooks.tryOn((Race) null);
        super.removed();
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("screen.myhunterxh.creation." + key, args);
    }

    private static int color(HunterClan c) {
        return switch (c) {
            case ZOLDYCK -> 0xFF8F7BFF;
            case FREECS -> 0xFF6FCF6A;
            case NOSTRADE -> 0xFFE88BC4;
            case KRUEGER -> 0xFFFF5040;
            case LUCILFER -> 0xFF7F8CFF;
            case HUI_GUO_ROU -> 0xFFE8C24A;
            case NETERO -> 0xFFF2E2B0;
            case PARISTON -> 0xFFFFA545;
            case KRUEGER_BISC -> 0xFFFF9FC0;
            case NONE -> OFF;
        };
    }

    private static ItemStack emblem(HunterClan c) {
        return new ItemStack(switch (c) {
            case ZOLDYCK -> Items.IRON_SWORD;
            case FREECS -> Items.FISHING_ROD;
            case NOSTRADE -> Items.AMETHYST_SHARD;
            case KRUEGER -> Items.CHAIN;
            case LUCILFER -> Items.BOOK;
            case HUI_GUO_ROU -> Items.GOLDEN_HELMET;
            case NETERO -> Items.BELL;
            case PARISTON -> Items.WRITABLE_BOOK;
            case KRUEGER_BISC -> Items.COOKIE;
            case NONE -> Items.BARRIER;
        });
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int bodyY() { return top() + HEAD + 20; }
    private int bodyH() { return H - HEAD - 28; }
    private int textX() { return left() + 8 + STAGE_W + 12; }
    private int textW() { return W - STAGE_W - 28; }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        int l = left(), t = top();
        NenUI.cardPanel(g, l, t, W, H);
        g.drawCenteredString(this.font, this.title, l + W / 2, t + 6, GOLD);
        RaceLooks.preview(phase == Phase.TEST ? Race.HUMANA : race(), eyes);
        // Los pasos, con el que toca encendido.
        List<Phase> path = path();
        int each = (W - 16) / path.size();
        for (Phase p : path) {
            int x = l + 8 + path.indexOf(p) * each;
            boolean on = p == phase, done = p.ordinal() < phase.ordinal();
            g.fill(x, t + HEAD, x + each - 3, t + HEAD + 14, on ? TAB_ON : CELL);
            g.fill(x, t + HEAD + 13, x + each - 3, t + HEAD + 14, on || done ? GOLD : 0xFF3A3448);
            g.drawCenteredString(this.font, tr("step", path.indexOf(p) + 1, tr("step." + p.name().toLowerCase(java.util.Locale.ROOT))), x + (each - 3) / 2, t + HEAD + 3,
                    on ? GOLD : done ? TEXT : DIM);
        }
        switch (phase) {
            case TEST -> test(g, mouseX, mouseY);
            case RACE -> races(g, mouseX, mouseY);
            case CLAN -> clans(g, mouseX, mouseY);
            case SUMMARY -> summary(g, mouseX, mouseY);
            case STORY -> story(g, mouseX, mouseY);
        }
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partial);
    }

    private void you(GuiGraphics g, int color, int mouseX, int mouseY) {
        int x = left() + 8, y = bodyY();
        int h = phase == Phase.RACE ? bodyH() - 28 : bodyH();
        stage(g, x, y, STAGE_W, h, color);
        NenUI.glow(g, x + STAGE_W / 2, y + h / 2, 40, color, 60, 6);
        NenUI.playerIn(g, x, y + 8, x + STAGE_W, y + h - 6, phase == Phase.RACE ? 63 : 74, mouseX, mouseY);
        if (phase == Phase.RACE) EyeRow.draw(g, minecraft.player, x, y + h + 4, eyes);
    }

    private static final int ROW = 24;

    private int answerY(int i) { return bodyY() + 40 + i * ROW; }

    private void test(GuiGraphics g, int mouseX, int mouseY) {
        you(g, GOLD, mouseX, mouseY);
        PersonalityTest.Question q = PersonalityTest.questions().get(question);
        int x = textX(), y = bodyY(), w = textW();
        g.drawString(this.font, tr("question", question + 1, PersonalityTest.size()), x, y + 2, DIM, false);
        lines(g, Component.translatable("personality.myhunterxh." + q.key()), x, y + 16, w, 2, GOLD);
        for (int i = 0; i < q.answers().size(); i++) {
            boolean hover = hit(mouseX, mouseY, x, answerY(i), w, ROW - 3);
            cell(g, x, answerY(i), w, ROW - 3, false, hover, hover ? GOLD : EDGE);
            g.drawString(this.font, "" + (i + 1), x + 8, answerY(i) + 7, hover ? GOLD : DIM, false);
            NenUI.fitText(g, this.font, Component.translatable("personality.myhunterxh." + q.key() + "." + q.answers().get(i).key()),
                    x + 20, answerY(i) + 7, w - 26, hover ? GOLD : TEXT);
        }
    }

    private static final int RACE_COLS = 3, RACE_H = 18;

    private int raceW() { return (textW() - (RACE_COLS - 1) * 3) / RACE_COLS; }
    private int raceX(int i) { return textX() + i % RACE_COLS * (raceW() + 3); }
    private int raceY(int i) { return bodyY() + i / RACE_COLS * (RACE_H + 3); }

    private void races(GuiGraphics g, int mouseX, int mouseY) {
        Race r = race();
        you(g, 0xFF000000 | r.color, mouseX, mouseY);
        for (int i = 0; i < RACES.length; i++) {
            int x = raceX(i), y = raceY(i), w = raceW();
            boolean on = i == race, hover = hit(mouseX, mouseY, x, y, w, RACE_H);
            cell(g, x, y, w, RACE_H, on, hover, NenUI.withAlpha(RACES[i].color, on ? 0xFF : 0x70));
            item(g, RACES[i].emblem(), x + 5, y + 1, 16);
            NenUI.fitText(g, this.font, RACES[i].label(), x + 24, y + 5, w - 27, on ? 0xFF000000 | RACES[i].color : hover ? GOLD : TEXT);
        }
        int x = textX(), w = textW(), y = raceY(RACES.length - 1) + RACE_H + 6;
        y = lines(g, r.about(), x, y, w, 2, DIM) + 4;
        traits(g, r, x, y, w);
    }

    /** Lo que se le da mejor y peor: los atributos en una línea y lo demás, una cosa detrás de otra. */
    private int traits(GuiGraphics g, Race r, int x, int y, int w) {
        if (r.worse != null) {
            g.drawString(this.font, r.gains(), x, y, GOOD, false);
            g.drawString(this.font, r.loses(), x + w - this.font.width(r.loses()), y, BAD, false);
            y += 12;
        }
        for (Trait t : r.traits()) {
            g.drawString(this.font, t.good ? "+" : "-", x, y, t.good ? GOOD : BAD, false);
            y = lines(g, Component.empty().append(t.label().copy().withColor(t.good ? GOOD : BAD)).append(" · ").append(t.text()), x + 9, y, w - 9, 2, TEXT) + 1;
        }
        return y;
    }

    private static final int CLAN_COLS = 5;
    private static final int CLAN_W = 54;
    private static final int CLAN_H = 48;

    private int clanX(int i) { return textX() + i % CLAN_COLS * (CLAN_W + 3); }
    private int clanY(int i) { return bodyY() + i / CLAN_COLS * (CLAN_H + 3); }

    private void clans(GuiGraphics g, int mouseX, int mouseY) {
        HunterClan c = CLANS[clan];
        you(g, color(c), mouseX, mouseY);
        for (int i = 0; i < CLANS.length; i++) {
            int x = clanX(i), y = clanY(i);
            boolean on = i == clan, hover = hit(mouseX, mouseY, x, y, CLAN_W, CLAN_H);
            g.fill(x, y, x + CLAN_W, y + CLAN_H, on || hover ? CELL_ON : CELL);
            g.fill(x, y + CLAN_H - 2, x + CLAN_W, y + CLAN_H, on ? color(CLANS[i]) : NenUI.withAlpha(color(CLANS[i]), 0x60));
            item(g, emblem(CLANS[i]), x + CLAN_W / 2 - 11, y + 3, 22);
            List<net.minecraft.util.FormattedCharSequence> name = this.font.split(Component.translatable(CLANS[i].getTranslationKey()), CLAN_W - 2);
            for (int k = 0; k < Math.min(2, name.size()); k++) {
                g.drawString(this.font, name.get(k), x + (CLAN_W - this.font.width(name.get(k))) / 2, y + (name.size() > 1 ? 27 + k * 9 : 32),
                        on ? color(CLANS[i]) : TEXT, false);
            }
        }
        int x = textX(), w = textW(), y = clanY(CLANS.length - 1) + CLAN_H + 9;
        g.drawString(this.font, Component.translatable(c.getTranslationKey()), x, y, color(c), false);
        lines(g, Component.translatable(c.getBonusKey()), x, y + 13, w, 4, TEXT);
    }

    private void summary(GuiGraphics g, int mouseX, int mouseY) {
        HunterClan c = CLANS[clan];
        you(g, hasLineage() ? color(c) : 0xFF000000 | race().color, mouseX, mouseY);
        int x = textX(), y = bodyY(), w = textW();
        g.pose().pushPose();
        g.pose().translate(x, y + 2, 0);
        g.pose().scale(2, 2, 1);
        g.drawString(this.font, this.minecraft.getUser().getName(), 0, 0, TEXT, false);
        g.pose().popPose();
        if (!hasLineage()) {
            Race r = race();
            stage(g, x, y + 28, 40, 40, 0xFF000000 | r.color);
            showcase(g, r.emblem(), x + 20, y + 48, 26, r.color);
            g.drawString(this.font, r.label(), x + 48, y + 31, 0xFF000000 | r.color, false);
            lines(g, r.about(), x + 48, y + 44, w - 48, 3, TEXT);
            traits(g, r, x, y + 76, w);
            return;
        }
        stage(g, x, y + 28, 52, 52, color(c));
        showcase(g, emblem(c), x + 26, y + 54, 32, color(c));
        g.drawString(this.font, Component.translatable(c.getTranslationKey()), x + 60, y + 31, color(c), false);
        lines(g, Component.translatable(c.getBonusKey()), x + 60, y + 44, w - 60, 4, TEXT);
        lines(g, Component.translatable("character.myhunterxh.summary_flavor"), x, y + 98, w, 4, DIM);
    }

    private int pathW() { return (W - 22) / 2; }

    /** Dos caminos, uno al lado del otro: con Gon y Netero, o por libre. */
    private void story(GuiGraphics g, int mouseX, int mouseY) {
        int y = bodyY(), w = pathW(), tall = 104;
        for (int i = 0; i < 2; i++) {
            int x = left() + 8 + i * (w + 6);
            stage(g, x, y, w, tall, i == 0 ? GOLD : 0xFF66D8FF);
            if (i == 0) {
                gon.render(g, "gon", x + 14, y + 6, x + w / 2 + 8, y + tall - 4, mouseX, mouseY);
                netero.render(g, "netero", x + w / 2 - 8, y + 6, x + w - 14, y + tall - 4, mouseX, mouseY);
            } else {
                NenUI.playerIn(g, x, y + 6, x + w, y + tall - 4, 44, mouseX, mouseY);
            }
            lines(g, tr(i == 0 ? "story.text" : "free.text"), x, y + tall + 8, w, 4, TEXT);
        }
        g.drawCenteredString(this.font, tr("story.note"), left() + W / 2, top() + H - 40, DIM);
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        int l = left(), y = top() + H - 26, x = textX();
        List<Act> out = new ArrayList<>();
        switch (phase) {
            case TEST -> {
                if (question > 0) out.add(new Act(tr("back"), l + W - 78, bodyY() - 1, 70, 14, true, () -> question--));
            }
            case RACE -> {
                out.add(EyeRow.button(l + 8, bodyY() + bodyH() - 24, eyes, () -> eyes = EyeRow.next(eyes)));
                int w = textW(), third = (w - 8) / 3;
                out.add(new Act(tr("back"), x, y, third, 18, true, () -> phase = Phase.TEST));
                out.add(new Act(tr("random"), x + third + 4, y, third, 18, true, () -> race = new java.util.Random().nextInt(RACES.length)));
                out.add(new Act(tr("choose_race"), x + 2 * (third + 4), y, third, 18, true, () -> phase = hasLineage() ? Phase.CLAN : Phase.SUMMARY));
            }
            case CLAN -> {
                int w = textW(), third = (w - 8) / 3;
                out.add(new Act(tr("back"), x, y, third, 18, true, () -> phase = Phase.RACE));
                out.add(new Act(tr("random"), x + third + 4, y, third, 18, true, () -> clan = new java.util.Random().nextInt(CLANS.length)));
                out.add(new Act(tr("choose"), x + 2 * (third + 4), y, third, 18, true, () -> phase = Phase.SUMMARY));
            }
            case SUMMARY -> {
                int half = (textW() - 4) / 2;
                out.add(new Act(tr(hasLineage() ? "change_clan" : "change_race"), x, y, half, 18, true, () -> phase = hasLineage() ? Phase.CLAN : Phase.RACE));
                out.add(new Act(Component.translatable("character.myhunterxh.confirm"), x + half + 4, y, half, 18, true, () -> {
                    List<Integer> list = new ArrayList<>(answers.length);
                    for (int a : answers) list.add(a);
                    PacketDistributor.sendToServer(new SubmitCharacterPacket(list, race().id, hasLineage() ? CLANS[clan].getSerialName() : HunterClan.NONE.getSerialName()));
                    PacketDistributor.sendToServer(new EyeRowPacket(eyes));
                    phase = Phase.STORY;
                }));
            }
            case STORY -> {
                for (int i = 0; i < 2; i++) {
                    boolean follow = i == 0;
                    out.add(new Act(tr(follow ? "story" : "free"), l + 8 + i * (pathW() + 6), y, pathW(), 18, true, () -> {
                        PacketDistributor.sendToServer(new StoryChoicePacket(follow));
                        onClose();
                    }));
                }
            }
        }
        return out;
    }

    private void reply(int i) {
        click();
        answers[question] = i;
        if (question < PersonalityTest.size() - 1) question++;
        else phase = Phase.RACE;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (press(mx, my)) return true;
        if (phase == Phase.TEST) {
            for (int i = 0; i < PersonalityTest.questions().get(question).answers().size(); i++) {
                if (!hit(mx, my, textX(), answerY(i), textW(), ROW - 3)) continue;
                reply(i);
                return true;
            }
        } else if (phase == Phase.RACE) {
            for (int i = 0; i < RACES.length; i++) {
                if (!hit(mx, my, raceX(i), raceY(i), raceW(), RACE_H)) continue;
                click();
                race = i;
                return true;
            }
        } else if (phase == Phase.CLAN) {
            for (int i = 0; i < CLANS.length; i++) {
                if (!hit(mx, my, clanX(i), clanY(i), CLAN_W, CLAN_H)) continue;
                click();
                clan = i;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        int i = key - GLFW.GLFW_KEY_1;
        if (phase == Phase.TEST && i >= 0 && i < PersonalityTest.questions().get(question).answers().size()) {
            reply(i);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    /** No se cierra con ESC sin querer durante la creación inicial. */
    @Override
    public boolean shouldCloseOnEsc() { return phase == Phase.SUMMARY || phase == Phase.STORY; }
}
