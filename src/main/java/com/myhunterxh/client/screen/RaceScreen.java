package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.network.EyeRowPacket;
import com.myhunterxh.network.QuickUsePacket;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.Trait;
import com.myhunterxh.race.gift.Moon;
import com.myhunterxh.race.gift.Puddles;
import com.myhunterxh.race.gift.Taste;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** El carnet de tu raza: tu cuerpo, lo que se te da mejor y peor, y cómo estás ahora mismo de lo que solo tienes tú. */
public class RaceScreen extends NenScreen {

    private static final int W = 420, H = 262;
    private static final int BODY_W = 150, BODY_H = 142;
    private static final int LIST_X = 8 + BODY_W + 10, LIST_W = W - LIST_X - 8;
    private static final int ROW_H = 32, TOP = HEAD + 22;

    /** De dónde se viene, o null si se ha abierto con el Perfil. */
    private final Screen parent;

    public RaceScreen() { this(null); }

    public RaceScreen(Screen parent) {
        super(Component.translatable("screen.myhunterxh.race.title"));
        this.parent = parent;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("screen.myhunterxh.race." + key, args); }

    /** Las cuatro pestañas del carnet: el cuerpo, lo que lleva puesto, sus Hatsus y los suyos. */
    static List<Component> tabs(Race race) { return List.of(tr("tab"), PieceScreen.tab(race), BirthScreen.tab(), PeopleScreen.tab()); }

    static int tabAt(int x, int y, int w, double mx, double my) { return tabAt(4, x, y, w, mx, my); }

    static Screen tab(int i, Screen parent) {
        return switch (i) {
            case 1 -> new PieceScreen(parent, false);
            case 2 -> new BirthScreen(parent);
            case 3 -> new PeopleScreen(parent);
            default -> new RaceScreen(parent);
        };
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private String back() { return parent == null ? closeLabel() : "« " + Component.translatable("gui.back").getString(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        INenCapability cap = ClientNenData.localPlayer();
        LocalPlayer me = this.minecraft.player;
        if (cap == null || me == null) return;
        Race race = cap.race().race();
        int l = left(), t = top(), y = t + TOP, color = 0xFF000000 | race.color;
        frame(g, l, t, W, H, race.card(), back(), mouseX, mouseY);
        g.fill(l, t + HEAD - 5, l + W, t + HEAD - 4, color);
        tabs(g, tabs(race), 0, l + 8, t + HEAD + 2, W - 16, mouseX, mouseY);

        stage(g, l + 8, y, BODY_W, BODY_H, color);
        NenUI.glow(g, l + 8 + BODY_W / 2, y + BODY_H / 2, 40, race.color, 60, 6);
        NenUI.playerIn(g, l + 8, y + 6, l + 8 + BODY_W, y + BODY_H - 4, 60, mouseX, mouseY);
        g.fill(l + 8, y + BODY_H + 5, l + 8 + BODY_W, t + H - 8, CELL);
        g.fill(l + 8, y + BODY_H + 5, l + 10, t + H - 8, color);
        own(g, cap, race, me, l + 16, y + BODY_H + 10, BODY_W - 14);

        if (race.worse != null) {
            g.drawString(this.font, race.gains(), l + LIST_X + 2, y, GOOD, false);
            g.drawString(this.font, race.loses(), l + W - 8 - this.font.width(race.loses()), y, BAD, false);
            y += 12;
        }
        for (Trait trait : race.traits()) {
            int x = l + LIST_X, tone = trait.good ? GOOD : BAD;
            cell(g, x, y, LIST_W, ROW_H, false, false, tone);
            item(g, trait.icon(), x + 7, y + ROW_H / 2 - 8, 16);
            g.drawString(this.font, trait.label(), x + 29, y + 2, tone, false);
            lines(g, trait.text(), x + 29, y + 12, LIST_W - 33, 2, TEXT);
            y += ROW_H + 2;
        }
        if (race.traits().size() < 3) lines(g, race.about(), l + LIST_X + 2, y + 4, LIST_W - 4, 3, DIM);
        EyeRow.draw(g, me, l + LIST_X, t + H - 30, cap.race().eyeOffset());
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partial);
    }

    /** Lo que solo tiene esta raza, debajo del cuerpo. */
    private void own(GuiGraphics g, INenCapability cap, Race race, LocalPlayer me, int x, int y, int w) {
        switch (race) {
            case HUMANA -> {
                HunterClan clan = cap.getHunterClan();
                fact(g, tr("lineage"), Component.translatable(clan.getTranslationKey()), GOLD, x, y, w);
                if (clan != HunterClan.NONE) lines(g, Component.translatable(clan.getBonusKey()), x, y + 12, w, 3, DIM);
            }
            case VAMPIRO -> {
                boolean sun = Races.isInSun(me);
                fact(g, tr("sun"), tr(sun ? "sun.on" : "sun.off"), sun ? BAD : GOOD, x, y, w);
                lines(g, tr(sun ? "sun.on.text" : "sun.off.text"), x, y + 12, w, 2, DIM);
                int owing = cap.race().debts().size();
                fact(g, tr("debts"), Component.literal(String.valueOf(owing)), owing > 0 ? GOLD : TEXT, x, y + 35, w);
            }
            case AUTOMATA -> {
                float part = me.getHealth() / Math.max(1, me.getMaxHealth());
                fact(g, tr("shape"), Component.literal(Math.round(part * 100) + " %"), part > 0.5F ? GOOD : BAD, x, y, w);
                bar(g, x, y + 12, w, 5, part, 0xFF000000 | race.color);
                lines(g, tr(part < 1 ? "shape.repair" : "shape.fine"), x, y + 21, w, 2, DIM);
            }
            case AGUA -> {
                float part = (float) cap.race().wet() / RaceState.SOAKED;
                boolean dry = Races.isDry(me);
                fact(g, tr("wet"), tr(part > 0 ? "wet.on" : dry ? "wet.dry" : "wet.off"), part > 0 ? GOOD : dry ? BAD : TEXT, x, y, w);
                bar(g, x, y + 12, w, 5, part, 0xFF000000 | race.color);
                int marked = cap.race().puddles().size();
                fact(g, tr("puddles"), tr("tasted.count", marked, Puddles.MOST), marked == Puddles.MOST ? GOLD : TEXT, x, y + 20, w);
            }
            case LOBO -> {
                int nights = Races.nightsToFullMoon(me.level());
                fact(g, tr("moon"), nights == 0 ? tr("moon.full") : nights == 1 ? tr("moon.tomorrow") : tr("moon.left", nights), nights == 0 ? BAD : TEXT, x, y, w);
                moon(g, me.level().getMoonPhase(), x + 9, y + 23);
                Moon now = Moon.of(me.level());
                if (now == null) return;
                g.drawString(this.font, now.label(), x + 24, y + 12, GOOD, false);
                lines(g, now.text(), x + 24, y + 22, w - 24, 2, DIM);
            }
            case CANIBAL -> {
                float part = me.getFoodData().getFoodLevel() / 20.0F;
                fact(g, tr("hunger"), Component.literal(Math.round(part * 100) + " %"), part > 0.3F ? GOOD : BAD, x, y, w);
                bar(g, x, y + 12, w, 5, part, 0xFF000000 | race.color);
                long tasted = cap.race().tasted().stream().filter(Flesh.all()::containsKey).count();
                fact(g, tr("tasted"), tr("tasted.count", tasted, Flesh.all().size()), GOLD, x, y + 20, w);
                Taste lent = Taste.on(me);
                int left = lent == null || !(me.getEffect(lent.effect()) instanceof MobEffectInstance e) ? 0 : e.getDuration() / 20;
                fact(g, lent == null ? tr("lent") : lent.text(), lent == null ? tr("lent.none") : Component.literal(String.format("%d:%02d", left / 60, left % 60)), lent == null ? TEXT : GOLD, x, y + 32, w);
            }
        }
    }

    /** Qué es, a la izquierda, y cómo va, a la derecha. */
    private void fact(GuiGraphics g, Component what, Component how, int color, int x, int y, int w) {
        g.drawString(this.font, what, x, y, DIM, false);
        int room = w - this.font.width(what) - 6, wide = Math.min(room, this.font.width(how));
        NenUI.fitText(g, this.font, how, x + w - wide, y, room, color);
    }

    /** La luna de esta noche: llena en la fase 0 y nueva en la 4, y menguando entre una y otra. */
    private static void moon(GuiGraphics g, int phase, int cx, int cy) {
        int r = 8;
        NenUI.disc(g, cx, cy, r, 0xFF2A2A38);
        double lit = Math.cos(phase * Math.PI / 4); // 1 llena, -1 nueva
        boolean waning = phase < 4;
        for (int dy = -r + 1; dy < r; dy++) {
            int half = (int) Math.round(Math.sqrt(r * r - dy * dy) - 0.5);
            int edge = (int) Math.round(-half * lit); // hasta dónde llega la sombra
            int x0 = waning ? -half : edge, x1 = waning ? -edge : half;
            if (x1 > x0) g.fill(cx + x0, cy + dy, cx + x1 + 1, cy + dy + 1, 0xFFE8ECFF);
        }
    }

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return List.of();
        int eyes = cap.race().eyeOffset();
        Act row = EyeRow.button(left() + LIST_X, top() + H - 30, eyes, () -> {
            int next = EyeRow.next(eyes);
            cap.race().setEyeOffset(next);
            PacketDistributor.sendToServer(new EyeRowPacket(next));
        });
        if (cap.race().is(Race.HUMANA) && cap.race().worn().isEmpty()) return List.of(row);
        int w = 110;
        List<Act> out = new ArrayList<>(List.of(row, new Act(tr("wardrobe"), left() + W - w - 8, top() + H - 27, w, 18, true,
                () -> this.minecraft.setScreen(new RobeScreen().wardrobe()))));
        // El gesto de marcar charcos se puede apagar, como los demás que salen agachado.
        boolean off = QuickUse.PUDDLE.isOff(cap);
        if (cap.race().is(Race.AGUA)) out.add(new Act(tr(off ? "puddles.off" : "puddles.on"), left() + 15, top() + H - 24, BODY_W - 14, 14, true, () -> {
            QuickUse.PUDDLE.set(cap, !off);
            PacketDistributor.sendToServer(new QuickUsePacket(QuickUse.PUDDLE, !off));
        }));
        return out;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, back())) {
            onClose();
            return true;
        }
        int at = tabAt(left() + 8, top() + HEAD + 2, W - 16, mx, my);
        if (at > 0) {
            click();
            this.minecraft.setScreen(tab(at, parent));
            return true;
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }
}
