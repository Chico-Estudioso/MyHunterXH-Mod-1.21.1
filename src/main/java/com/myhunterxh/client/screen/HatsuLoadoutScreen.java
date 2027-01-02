package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.NenKeyMappings;
import com.myhunterxh.client.race.form.ClientForm;
import com.myhunterxh.client.race.form.FormBar;
import com.myhunterxh.client.race.form.FormInput;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.expedition.Vow;
import com.myhunterxh.hatsu.HatsuCategory;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.element.Element;
import com.myhunterxh.hatsu.element.Elements;
import com.myhunterxh.hatsu.custom.HatsuLookup;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.network.SetLoadoutPacket;
import com.myhunterxh.race.birth.BirthHatsu;
import com.myhunterxh.race.form.Form;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Tus Hatsus y las ranuras de combate: ocho, o nueve si eres un autómata. Se elige una técnica en la lista, a la derecha se ve qué hace, y se equipa con el
 * botón, pinchándola otra vez o pulsando el número de la ranura. Clic derecho en una ranura la vacía. Se guarda al momento. Quien tiene la forma de su
 * raza, se transforma desde aquí: arriba, junto al de cerrar.
 */
public class HatsuLoadoutScreen extends PickScreen {

    private static final int SLOT_H = 32;

    /** Las otras pantallas de técnicas, desde la cabecera. */
    private record Link(String key, java.util.function.Supplier<Screen> open) {}
    private static final List<Link> LINKS = List.of(new Link("mau", MauSelectScreen::new), new Link("shu", ShuSelectScreen::new),
            new Link("tree", UmbrellaTreeScreen::new));

    /** Una por ranura. Se rellena al abrirla: hasta entonces no se sabe cuántas son. */
    private String[] equipped = {};
    private final List<HatsuCategory> pages = new ArrayList<>();
    private List<HatsuTechnique> list = List.of();
    private int page;
    private int slot = -1;

    public HatsuLoadoutScreen() {
        super(Component.translatable("screen.myhunterxh.hatsu_loadout"));
    }

    @Override
    protected void init() {
        INenCapability cap = ClientNenData.localPlayer();
        equipped = cap == null ? Collections.nCopies(Loadout.USUAL, "").toArray(String[]::new) : cap.getEquippedHatsus().toArray(String[]::new);
        pages.clear();
        for (HatsuCategory c : HatsuCategory.values()) if (!learned(c).isEmpty()) pages.add(c);
        page = Math.min(page, Math.max(0, pages.size() - 1));
        list = pages.isEmpty() ? List.of() : learned(pages.get(page));
    }

    /** Lo que sabes de una categoría: las del juego en su orden y luego las tuyas. */
    private static List<HatsuTechnique> learned(HatsuCategory category) {
        List<HatsuTechnique> out = new ArrayList<>();
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return out;
        for (HatsuTechnique t : HatsuRegistry.all()) if (t.category() == category && cap.hasLearnedHatsu(t.id())) out.add(t);
        for (String id : cap.getCustomHatsus().keySet()) {
            HatsuTechnique t = cap.hasLearnedHatsu(id) ? HatsuLookup.resolve(cap, id) : null;
            if (t != null && t.category() == category) out.add(t);
        }
        return out;
    }

    private static int color(HatsuCategory c) { return 0xFF000000 | c.getColor(); }

    private int slotOf(String id) {
        for (int i = 0; i < equipped.length; i++) if (id.equals(equipped[i])) return i;
        return -1;
    }

    /** La ranura donde caería la próxima técnica: la elegida, o la primera vacía. */
    private int target() {
        if (slot >= 0) return slot;
        for (int i = 0; i < equipped.length; i++) if (equipped[i].isEmpty()) return i;
        return 0;
    }

    private void put(String id, int at) {
        int before = slotOf(id);
        if (before >= 0) equipped[before] = "";
        equipped[at] = id;
        slot = (at + 1) % equipped.length;
        save();
    }

    private void clear(int at) {
        equipped[at] = "";
        slot = at;
        save();
    }

    private void toggle(HatsuTechnique t) {
        int at = slotOf(t.id());
        if (at >= 0) clear(at);
        else put(t.id(), target());
    }

    private void save() {
        PacketDistributor.sendToServer(new SetLoadoutPacket(List.of(equipped)));
    }

    // ── Lista y ficha ─────────────────────────────────────────────────────────

    @Override
    protected int count() { return list.size(); }

    @Override
    protected int headH() { return HEAD + 20; }

    @Override
    protected int footH() { return SLOT_H + 14; }

    @Override
    protected int listW() { return 200; }

    @Override
    protected int rowH() { return 22; }

    @Override
    protected void head(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
        if (pages.isEmpty()) {
            Component empty = Component.translatable("screen.myhunterxh.hatsu_loadout.empty");
            int room = Math.min(w, this.font.width(empty));
            NenUI.fitText(g, this.font, empty, x + (w - room) / 2, y + 70, room, DIM);
        } else {
            tabs(g, pages.stream().map(c -> (Component) Component.translatable(c.getTranslationKey())).toList(), page, x, y, w, mouseX, mouseY);
            int each = w / pages.size();
            for (int i = 0; i < pages.size(); i++) g.fill(x + i * each, y + 13, x + (i + 1) * each - 2, y + 14, color(pages.get(i)));
        }
        for (int i = 0; i < LINKS.size(); i++) drawBackChip(g, linkX(i), top() + 3, mouseX, mouseY, link(i));
        evolution(g, mouseX, mouseY);
        slots(g, mouseX, mouseY);
    }

    // ── La forma de su raza ───────────────────────────────────────────────────

    private int evolutionX() { return left() + 10 + backChipWidth(backLabel()); }

    /** Lo que pone en el botón: transformarse, lo que falta para poder, o volver. */
    private static String evolutionText() {
        INenCapability cap = ClientNenData.localPlayer();
        if (ClientForm.isWorn()) return Component.translatable("form.myhunterxh.button.back").getString();
        int wait = cap == null ? 0 : cap.form().waitTicks();
        return (wait > 0 ? Component.translatable("form.myhunterxh.button.wait", (wait + 19) / 20) : Component.translatable("form.myhunterxh.button")).getString();
    }

    /** Solo le sale a quien tiene una forma. Lo que le falta para repetir se va llenando por debajo. */
    private void evolution(GuiGraphics g, int mouseX, int mouseY) {
        Form form = ClientForm.offered();
        if (form == null) return;
        String text = evolutionText();
        int x = evolutionX(), y = top() + 3, w = backChipWidth(text), color = 0xFF000000 | form.race.color;
        drawBackChip(g, x, y, mouseX, mouseY, text);
        g.fill(x, y + 12, x + w, y + 13, 0xFF3A3448);
        g.fill(x, y + 12, x + Math.round(w * ClientForm.waitDone(ClientNenData.localPlayer().form())), y + 13, color);
    }

    private boolean overEvolution(double mx, double my) { return ClientForm.offered() != null && inBackChip(mx, my, evolutionX(), top() + 3, evolutionText()); }

    /** Se cierra para que se vea: los cinco segundos se pasan quieto y mirando. Si aún le falta, lo dice el propio botón. */
    private void evolve() {
        if (ClientForm.isTurning() || !ClientForm.isWorn() && ClientNenData.localPlayer().form().waitTicks() > 0) return;
        FormInput.button();
        onClose();
    }

    private static String link(int i) {
        return Component.translatable("screen.myhunterxh.hatsu_loadout." + LINKS.get(i).key()).getString();
    }

    private int linkX(int i) {
        int x = left() + W - 6;
        for (int k = LINKS.size() - 1; k >= i; k--) x -= backChipWidth(link(k)) + (k == LINKS.size() - 1 ? 0 : 4);
        return x;
    }

    @Override
    protected boolean headClick(double mx, double my) {
        if (overEvolution(mx, my)) {
            click();
            evolve();
            return true;
        }
        for (int i = 0; i < LINKS.size(); i++) {
            if (!inBackChip(mx, my, linkX(i), top() + 3, link(i))) continue;
            click();
            this.minecraft.setScreen(LINKS.get(i).open().get());
            return true;
        }
        int tab = pages.isEmpty() ? -1 : tabAt(pages.size(), left() + 8, top() + HEAD, W - 16, mx, my);
        if (tab < 0) return false;
        click();
        page = tab;
        sel = scroll = 0;
        list = learned(pages.get(page));
        return true;
    }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        HatsuTechnique t = list.get(i);
        INenCapability cap = ClientNenData.localPlayer();
        int at = slotOf(t.id()), mastery = cap == null ? 0 : HatsuMastery.level(cap.getAbilityUsage(t.id()));
        cell(g, x, y, w, h, on, hover, at >= 0 ? GOOD : color(t.category()));
        HatsuIcons.draw(g, t, x + 5, y + 2, 15);
        String stars = mastery > 0 ? "★" + mastery : "";
        int room = w - 30 - this.font.width(stars) - (at >= 0 ? 16 : 4);
        NenUI.fitText(g, this.font, Component.translatable(t.nameKey()), x + 24, y + 6, room, on ? GOLD : TEXT);
        if (mastery > 0) g.drawString(this.font, stars, x + 26 + room, y + 6, GOLD, false);
        if (at >= 0) {
            g.fill(x + w - 14, y + 3, x + w - 3, y + h - 3, 0xFF21402A);
            g.drawString(this.font, "" + (at + 1), x + w - 11, y + 6, GOOD, false);
        }
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        HatsuTechnique t = list.get(i);
        INenCapability cap = ClientNenData.localPlayer();
        int color = color(t.category());
        stage(g, x, y, 48, 48, color);
        HatsuIcons.draw(g, t, x + 8, y + 8, 32);
        lines(g, Component.translatable(t.nameKey()), x + 56, y + 1, w - 56, 2, color);
        Component mode = Component.translatable("screen.myhunterxh.hatsu_loadout.mode." + t.castMode().name().toLowerCase(Locale.ROOT));
        g.drawString(this.font, mode, x + 56, y + 24, DIM, false);
        int at = x + 62 + this.font.width(mode);
        for (Element e : Elements.of(t, cap)) at = g.drawString(this.font, Component.literal("● ").append(e.title()), at, y + 24, 0xFF000000 | e.color, false) + 5;
        if (cap != null) {
            int rest = Math.round(t.restTicks(cap) / 20.0F);
            Component cost = t instanceof BirthHatsu birth ? Component.translatable("screen.myhunterxh.hatsu_loadout.cost_birth", birth.price(cap), rest)
                    : Component.translatable("screen.myhunterxh.hatsu_loadout.cost", Math.round(t.usualCost(cap)), rest);
            NenUI.fitText(g, this.font, cost, x + 56, y + 36, w - 56, GOLD);
        }
        boolean asleep = cap != null && Vow.sleeps(cap, t);
        Component about = !asleep ? Component.translatable(t.descKey()) : Recall.sleeps(cap, t) ? Vow.why(cap, t) : Component.translatable("screen.myhunterxh.hatsu_loadout.vow");
        lines(g, about, x, y + 55, w, 5, asleep ? DIM : TEXT);
        if (cap == null) return;
        int uses = cap.getAbilityUsage(t.id()), level = HatsuMastery.level(uses), next = HatsuMastery.usesForNext(level);
        int my = y + h - 40;
        // Lo que ya da por dominarla o, si todavía no, lo que dará.
        int perk = level < HatsuMastery.FAR ? HatsuMastery.FAR : HatsuMastery.MAX_LEVEL;
        boolean has = level >= perk;
        NenUI.fitText(g, this.font, has ? HatsuMastery.perk(perk) : Component.translatable("mastery.myhunterxh.next", perk, HatsuMastery.perk(perk)), x, my - 12, w, has ? GOOD : DIM);
        g.drawString(this.font, Component.translatable("screen.myhunterxh.hatsu_loadout.mastery", level), x, my, DIM, false);
        Component left = next < 0 ? Component.literal("✔") : Component.translatable("screen.myhunterxh.hatsu_loadout.uses", uses, next);
        g.drawString(this.font, left, x + w - this.font.width(left), my, DIM, false);
        bar(g, x, my + 11, w, 4, next < 0 ? 1 : uses / (float) next, GOLD);
    }

    @Override
    protected void picked(int i, int button, boolean again) {
        if (again || button == 1) toggle(list.get(i));
    }

    @Override
    protected List<Act> acts() {
        if (list.isEmpty()) return List.of();
        HatsuTechnique t = list.get(Math.min(sel, list.size() - 1));
        boolean worn = slotOf(t.id()) >= 0;
        Component label = worn ? Component.translatable("screen.myhunterxh.hatsu_loadout.remove")
                : Component.translatable("screen.myhunterxh.hatsu_loadout.put", target() + 1);
        return List.of(new Act(label, detailX(), listY() + bodyH() - 18, detailW(), 18, true, () -> toggle(t)));
    }

    // ── Ranuras ───────────────────────────────────────────────────────────────

    private int slotW() { return (W - 16) / equipped.length; }
    private int slotX(int i) { return left() + 8 + i * slotW(); }
    private int slotY() { return top() + H - SLOT_H - 7; }

    private void slots(GuiGraphics g, int mouseX, int mouseY) {
        int y = slotY(), w = slotW() - 3;
        for (int i = 0; i < equipped.length; i++) {
            int x = slotX(i);
            HatsuTechnique t = equipped[i].isEmpty() ? null : HatsuLookup.resolve(ClientNenData.localPlayer(), equipped[i]);
            boolean on = i == target(), hover = hit(mouseX, mouseY, x, y, w, SLOT_H);
            g.fill(x, y, x + w, y + SLOT_H, on ? TAB_ON : hover ? CELL_ON : CELL);
            g.renderOutline(x, y, w, SLOT_H, on ? GOLD : 0xFF3A3448);
            g.drawString(this.font, "" + (i + 1), x + 4, y + 4, on ? GOLD : DIM, false);
            if (t == null) continue;
            g.fill(x + 1, y + SLOT_H - 3, x + w - 1, y + SLOT_H - 1, color(t.category()));
            HatsuIcons.draw(g, t, x + (w - 24) / 2 + 2, y + 3, 24);
        }
    }

    @Override
    protected void late(GuiGraphics g, int over, int mouseX, int mouseY) {
        if (overEvolution(mouseX, mouseY)) {
            Form form = ClientForm.offered();
            List<FormattedCharSequence> tip = new ArrayList<>(this.font.split(form.label().copy().withStyle(ChatFormatting.BOLD), 200));
            tip.addAll(FormBar.tip(this.font, form, 200));
            tip.addAll(this.font.split(Component.translatable("form.myhunterxh.button.how", NenKeyMappings.NEN_BEAST.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY), 200));
            g.renderTooltip(this.font, tip, mouseX, mouseY);
        }
        for (int i = 0; i < equipped.length; i++) {
            if (!hit(mouseX, mouseY, slotX(i), slotY(), slotW() - 3, SLOT_H) || equipped[i].isEmpty()) continue;
            HatsuTechnique t = HatsuLookup.resolve(ClientNenData.localPlayer(), equipped[i]);
            if (t != null) g.renderTooltip(this.font, Component.translatable(t.nameKey()), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < equipped.length; i++) {
            if (!hit(mx, my, slotX(i), slotY(), slotW() - 3, SLOT_H)) continue;
            click();
            if (button == 1) clear(i);
            else slot = i;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        int i = key - GLFW.GLFW_KEY_1;
        if (i >= 0 && i < equipped.length && !list.isEmpty()) {
            click();
            put(list.get(sel).id(), i);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
