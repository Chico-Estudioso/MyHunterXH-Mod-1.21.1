package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.NenKeyMappings;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.expedition.Vow;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.birth.BirthHatsu;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** La pestaña de los Hatsus del carnet: el de nacimiento y el de la aldea, uno abierto con todo lo suyo y el otro en una línea, y la forma: si la tiene, cómo se llama y cómo se usa. */
public class BirthScreen extends NenScreen {

    private static final int W = 420, H = 250;
    private static final int BODY_W = 150, BODY_H = 142;
    private static final int LIST_X = 8 + BODY_W + 10, LIST_W = W - LIST_X - 8;
    private static final int TOP = HEAD + 22, CARD_H = 134, ROW_H = 31, LATER_H = 23, EQUIP_W = 54;

    private final Screen parent;
    /** El que está abierto es el de la aldea. */
    private boolean village;

    public BirthScreen(Screen parent) { this(parent, false); }

    public BirthScreen(Screen parent, boolean village) {
        super(Component.translatable("screen.myhunterxh.race.title"));
        this.parent = parent;
        this.village = village;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("birth.myhunterxh." + key, args); }

    static Component tab() { return tr("tab"); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private static BirthHatsu hatsu(Race race, boolean village) { return village ? Births.villageOf(race) : Births.of(race); }
    private static boolean has(RaceState s, boolean village) { return village ? s.isTaught() : s.isAwake(); }
    /** Dónde empieza cada uno: el abierto ocupa más. */
    private int rowY(boolean second) { return top() + TOP + (second ? (village ? ROW_H : CARD_H) + 3 : 0); }
    private String back() { return parent == null ? closeLabel() : "« " + Component.translatable("gui.back").getString(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        INenCapability cap = ClientNenData.localPlayer();
        LocalPlayer me = this.minecraft.player;
        if (cap == null || me == null) return;
        RaceState s = cap.race();
        Race race = s.race();
        int l = left(), t = top(), y = t + TOP, color = 0xFF000000 | race.color;
        frame(g, l, t, W, H, race.card(), back(), mouseX, mouseY);
        g.fill(l, t + HEAD - 5, l + W, t + HEAD - 4, color);
        tabs(g, RaceScreen.tabs(race), 2, l + 8, t + HEAD + 2, W - 16, mouseX, mouseY);

        stage(g, l + 8, y, BODY_W, BODY_H, color);
        NenUI.glow(g, l + 8 + BODY_W / 2, y + BODY_H / 2, 40, race.color, has(s, village) ? 90 : 30, 6);
        NenUI.playerIn(g, l + 8, y + 6, l + 8 + BODY_W, y + BODY_H - 4, 60, mouseX, mouseY);
        g.fill(l + 8, y + BODY_H + 5, l + 8 + BODY_W, t + H - 8, CELL);
        g.fill(l + 8, y + BODY_H + 5, l + 10, t + H - 8, color);
        state(g, cap, s, race, l + 16, y + BODY_H + 10, BODY_W - 14);

        int x = l + LIST_X;
        for (boolean each : new boolean[] {false, true}) {
            if (each == village) card(g, cap, hatsu(race, each), has(s, each), x, rowY(each), color);
            else row(g, hatsu(race, each), has(s, each), x, rowY(each), color, hit(mouseX, mouseY, x, rowY(each), LIST_W, ROW_H));
        }
        y += CARD_H + ROW_H + 6;
        form(g, cap, x, y, color);
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partial);
        if (Form.of(race).hasBody() && hit(mouseX, mouseY, x, y, LIST_W, LATER_H)) {
            List<FormattedCharSequence> tip = new ArrayList<>(this.font.split(Form.of(race).about(), 200));
            tip.addAll(this.font.split(Form.of(race).cost().copy().withStyle(ChatFormatting.GRAY), 200));
            g.renderTooltip(this.font, tip, mouseX, mouseY);
        }
    }

    /** La forma de su raza, en una línea. Las que aún no se pueden dibujar llegarán más adelante. */
    private void form(GuiGraphics g, INenCapability cap, int x, int y, int color) {
        Form form = Form.of(cap.race().race());
        boolean has = Forms.owns(cap, form);
        cell(g, x, y, LIST_W, LATER_H, false, false, has && form.hasBody() ? color : OFF);
        Component name = form.hasBody() ? tr("form.named", form.label()) : tr("form");
        Component how = !form.hasBody() ? tr("later") : has ? tr("form.how", NenKeyMappings.NEN_BEAST.getTranslatedKeyMessage()) : tr("form.none");
        int room = this.font.width(how);
        NenUI.fitText(g, this.font, name, x + 8, y + 8, LIST_W - 24 - room, has && form.hasBody() ? GOLD : DIM);
        g.drawString(this.font, how, x + LIST_W - 8 - room, y + 8, has ? DIM : OFF, false);
    }

    /** El abierto: qué hace, qué cuesta y cómo se usa. */
    private void card(GuiGraphics g, INenCapability cap, BirthHatsu own, boolean has, int x, int y, int color) {
        cell(g, x, y, LIST_W, CARD_H, has, false, color);
        stage(g, x + 8, y + 7, 36, 36, color);
        HatsuIcons.draw(g, own, x + 10, y + 9, 32);
        if (!has) g.fill(x + 10, y + 9, x + 42, y + 41, 0xA0100D17);
        NenUI.fitText(g, this.font, Component.translatable(own.nameKey()), x + 51, y + 7, LIST_W - 51 - EQUIP_W - 10, has ? GOLD : TEXT);
        NenUI.fitText(g, this.font, own.price(cap), x + 51, y + 19, LIST_W - 58, color);
        NenUI.fitText(g, this.font, tr("rest", Component.translatable("screen.myhunterxh.hatsu_loadout.mode." + own.castMode().name().toLowerCase(Locale.ROOT)),
                Math.round(own.restTicks(cap) / 20.0F)), x + 51, y + 31, LIST_W - 58, DIM);
        int ty = lines(g, Component.translatable(own.descKey()), x + 8, y + 49, LIST_W - 16, 5, TEXT);
        lines(g, Component.translatable(own.descKey().replace(".desc", ".howto")), x + 8, ty + 4, LIST_W - 16, 3, DIM);
    }

    /** El otro, en una línea: cómo se llama y lo que cuesta o, si no lo tiene, cómo se consigue. */
    private void row(GuiGraphics g, BirthHatsu own, boolean has, int x, int y, int color, boolean hover) {
        cell(g, x, y, LIST_W, ROW_H, false, hover, color);
        HatsuIcons.draw(g, own, x + 8, y + 5, 20);
        if (!has) g.fill(x + 8, y + 5, x + 28, y + 25, 0xA0100D17);
        NenUI.fitText(g, this.font, Component.translatable(own.nameKey()), x + 35, y + 6, LIST_W - 43, hover ? GOLD : TEXT);
        Component how = has ? own.price(ClientNenData.localPlayer()) : tr(village ? "asleep.at" : "village.how", Births.level());
        NenUI.fitText(g, this.font, how, x + 35, y + 17, LIST_W - 43, has ? color : DIM);
    }

    /** Debajo del cuerpo: cómo se consigue el que está abierto o, si ya es suyo, con qué se paga. */
    private void state(GuiGraphics g, INenCapability cap, RaceState s, Race race, int x, int y, int w) {
        if (village && !s.isTaught()) {
            g.drawString(this.font, tr("village"), x, y, DIM, false);
            lines(g, tr("village.how"), x, y + 12, w, 3, TEXT);
            return;
        }
        if (!village && !s.isAwake()) {
            g.drawString(this.font, tr("asleep"), x, y, DIM, false);
            Component how = tr("asleep.level", cap.getHunterLevel(), Births.level());
            g.drawString(this.font, how, x + w - this.font.width(how), y, TEXT, false);
            bar(g, x, y + 12, w, 5, Math.min(1, (float) cap.getHunterLevel() / Births.level()), 0xFF000000 | race.color);
            lines(g, tr(cap.isNenUnlocked() ? "asleep.text" : "asleep.nen"), x, y + 21, w, 2, DIM);
            return;
        }
        if (Vow.sleeps(cap, hatsu(race, village))) {
            lines(g, Component.translatable("screen.myhunterxh.hatsu_loadout.vow"), x, y, w, 4, DIM);
            return;
        }
        if (village || race != Race.VAMPIRO) {
            g.drawString(this.font, tr(village ? "village.known" : "awake"), x, y, GOOD, false);
            lines(g, tr(village ? "village.text" : "awake.text"), x, y + 12, w, 3, DIM);
            return;
        }
        int all = Births.vials(s);
        g.drawString(this.font, tr("vials"), x, y, DIM, false);
        String have = s.blood() + "/" + all;
        g.drawString(this.font, have, x + w - this.font.width(have), y, s.blood() > 0 ? GOOD : BAD, false);
        ItemStack full = new ItemStack(ModItems.BLOOD_VIAL.get()), empty = new ItemStack(ModItems.CRYSTAL_VIAL.get());
        for (int i = 0; i < all && i * 15 < w - 14; i++) item(g, i < s.blood() ? full : empty, x + i * 15, y + 9, 14);
        lines(g, tr("vials.text"), x, y + 25, w, 1, DIM);
    }

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null || !has(cap.race(), village)) return List.of();
        return List.of(new Act(tr("bar"), left() + LIST_X + LIST_W - EQUIP_W - 5, rowY(village) + 4, EQUIP_W, 13, true, () -> this.minecraft.setScreen(new HatsuLoadoutScreen())));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, back())) {
            onClose();
            return true;
        }
        int at = RaceScreen.tabAt(left() + 8, top() + HEAD + 2, W - 16, mx, my);
        if (at >= 0 && at != 2) {
            click();
            this.minecraft.setScreen(RaceScreen.tab(at, parent));
            return true;
        }
        if (hit(mx, my, left() + LIST_X, rowY(!village), LIST_W, ROW_H)) {
            click();
            village = !village;
            return true;
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }
}
