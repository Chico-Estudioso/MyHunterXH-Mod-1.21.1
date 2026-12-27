package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.expedition.Vow;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.birth.BirthHatsu;
import com.myhunterxh.race.birth.Births;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/** La pestaña de los Hatsus del carnet: el de nacimiento, con lo que cuesta y si ya se ha despertado, y los dos que llegarán más adelante. */
public class BirthScreen extends NenScreen {

    private static final int W = 420, H = 250;
    private static final int BODY_W = 150, BODY_H = 142;
    private static final int LIST_X = 8 + BODY_W + 10, LIST_W = W - LIST_X - 8;
    private static final int TOP = HEAD + 22, CARD_H = 134, LATER_H = 25;

    private final Screen parent;

    public BirthScreen(Screen parent) {
        super(Component.translatable("screen.myhunterxh.race.title"));
        this.parent = parent;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("birth.myhunterxh." + key, args); }

    static Component tab() { return tr("tab"); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private String back() { return parent == null ? closeLabel() : "« " + Component.translatable("gui.back").getString(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        INenCapability cap = ClientNenData.localPlayer();
        LocalPlayer me = this.minecraft.player;
        if (cap == null || me == null) return;
        RaceState s = cap.race();
        Race race = s.race();
        BirthHatsu own = Births.of(race);
        int l = left(), t = top(), y = t + TOP, color = 0xFF000000 | race.color;
        frame(g, l, t, W, H, race.card(), back(), mouseX, mouseY);
        g.fill(l, t + HEAD - 5, l + W, t + HEAD - 4, color);
        tabs(g, RaceScreen.tabs(race), 2, l + 8, t + HEAD + 2, W - 16, mouseX, mouseY);

        stage(g, l + 8, y, BODY_W, BODY_H, color);
        NenUI.glow(g, l + 8 + BODY_W / 2, y + BODY_H / 2, 40, race.color, s.isAwake() ? 90 : 30, 6);
        NenUI.playerIn(g, l + 8, y + 6, l + 8 + BODY_W, y + BODY_H - 4, 60, mouseX, mouseY);
        g.fill(l + 8, y + BODY_H + 5, l + 8 + BODY_W, t + H - 8, CELL);
        g.fill(l + 8, y + BODY_H + 5, l + 10, t + H - 8, color);
        state(g, cap, s, race, l + 16, y + BODY_H + 10, BODY_W - 14);

        int x = l + LIST_X;
        cell(g, x, y, LIST_W, CARD_H, s.isAwake(), false, color);
        stage(g, x + 8, y + 7, 36, 36, color);
        HatsuIcons.draw(g, own, x + 10, y + 9, 32);
        if (!s.isAwake()) g.fill(x + 10, y + 9, x + 42, y + 41, 0xA0100D17);
        g.drawString(this.font, Component.translatable(own.nameKey()), x + 51, y + 7, s.isAwake() ? GOLD : TEXT, false);
        NenUI.fitText(g, this.font, own.price(cap), x + 51, y + 19, LIST_W - 58, color);
        NenUI.fitText(g, this.font, tr("rest", Component.translatable("screen.myhunterxh.hatsu_loadout.mode." + own.castMode().name().toLowerCase(Locale.ROOT)),
                Math.round(own.restTicks(cap) / 20.0F)), x + 51, y + 31, LIST_W - 58, DIM);
        int ty = lines(g, Component.translatable(own.descKey()), x + 8, y + 49, LIST_W - 16, 5, TEXT);
        lines(g, Component.translatable(own.descKey().replace(".desc", ".howto")), x + 8, ty + 4, LIST_W - 16, 3, DIM);
        y += CARD_H + 3;
        for (String each : new String[] {"second", "form"}) {
            cell(g, x, y, LIST_W, LATER_H, false, false, OFF);
            g.drawString(this.font, tr(each), x + 8, y + 9, DIM, false);
            Component later = tr("later");
            g.drawString(this.font, later, x + LIST_W - 8 - this.font.width(later), y + 9, OFF, false);
            y += LATER_H + 3;
        }
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partial);
    }

    /** Debajo del cuerpo: cuánto falta para que se despierte o, despierto, con qué se paga. */
    private void state(GuiGraphics g, INenCapability cap, RaceState s, Race race, int x, int y, int w) {
        if (!s.isAwake()) {
            g.drawString(this.font, tr("asleep"), x, y, DIM, false);
            Component how = tr("asleep.level", cap.getHunterLevel(), Births.level());
            g.drawString(this.font, how, x + w - this.font.width(how), y, TEXT, false);
            bar(g, x, y + 12, w, 5, Math.min(1, (float) cap.getHunterLevel() / Births.level()), 0xFF000000 | race.color);
            lines(g, tr(cap.isNenUnlocked() ? "asleep.text" : "asleep.nen"), x, y + 21, w, 2, DIM);
            return;
        }
        if (Vow.sleeps(cap, Births.of(race))) {
            lines(g, Component.translatable("screen.myhunterxh.hatsu_loadout.vow"), x, y, w, 4, DIM);
            return;
        }
        if (race != Race.VAMPIRO) {
            g.drawString(this.font, tr("awake"), x, y, GOOD, false);
            lines(g, tr("awake.text"), x, y + 12, w, 3, DIM);
            return;
        }
        int all = Births.vials(s);
        g.drawString(this.font, tr("vials"), x, y, DIM, false);
        String have = s.blood() + "/" + all;
        g.drawString(this.font, have, x + w - this.font.width(have), y, s.blood() > 0 ? GOOD : BAD, false);
        ItemStack vial = new ItemStack(ModItems.BLOOD_VIAL.get());
        for (int i = 0; i < all && i * 15 < w - 14; i++) {
            item(g, vial, x + i * 15, y + 9, 14);
            if (i >= s.blood()) g.fill(x + i * 15, y + 9, x + i * 15 + 14, y + 23, 0xC0141019);
        }
        lines(g, tr("vials.text"), x, y + 25, w, 1, DIM);
    }

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null || !cap.race().isAwake()) return List.of();
        return List.of(new Act(tr("bar"), left() + LIST_X + LIST_W - 86, top() + TOP + CARD_H - 19, 80, 14, true, () -> this.minecraft.setScreen(new HatsuLoadoutScreen())));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, back())) {
            onClose();
            return true;
        }
        int at = tabAt(3, left() + 8, top() + HEAD + 2, W - 16, mx, my);
        if (at >= 0 && at != 2) {
            click();
            this.minecraft.setScreen(RaceScreen.tab(at, parent));
            return true;
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }
}
