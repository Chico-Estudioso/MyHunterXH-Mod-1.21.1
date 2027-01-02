package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.HatsuTree;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.hatsu.umbrella.HatsuUpgrades;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.BuyUpgradePacket;
import com.myhunterxh.network.LearnUmbrellaNodePacket;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Árbol de Hatsu. Primero los maestros de tu tipo, cada uno con su paraguas; al abrir uno se ven sus técnicas unidas entre sí y,
 * debajo, la cadena de mejoras. Lo que pinches se explica a la derecha, con lo que te falta marcado. Una rama cerrada también se
 * puede abrir, para leerla antes de ir a por ella.
 */
public class UmbrellaTreeScreen extends NenScreen {

    private static final int W = 440;
    private static final int H = 245;
    private static final int SHEET_W = 152;
    private static final int UPGRADE = 0xFFB07CFF;

    private final List<NenType> types = new ArrayList<>();
    private final Map<String, GuiActor> actors = new HashMap<>();
    /** Maestros que caben a la vez con su nombre entero. */
    private static final int ROW = 4;

    private int tab;
    /** El primero que se ve, cuando un tipo tiene más de los que caben. */
    private int from;
    private HatsuUmbrellas.Umbrella open;
    private String chosen = "";

    public UmbrellaTreeScreen() {
        super(Component.translatable("screen.myhunterxh.hatsu_tree"));
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("screen.myhunterxh.tree." + key, args);
    }

    /** Abre directamente el paraguas de un mentor. */
    public UmbrellaTreeScreen open(String mentorId) {
        open = HatsuUmbrellas.forMentor(mentorId);
        if (open != null && open.isBare()) open = null; // no enseña ningún Hatsu: no tiene árbol
        chosen = open == null ? "" : open.rootTechniqueId();
        return this;
    }

    /** Y deja elegida una técnica suya o una mejora. */
    public UmbrellaTreeScreen open(String mentorId, String id) {
        open(mentorId);
        chosen = id;
        return this;
    }

    @Override
    protected void init() {
        types.clear();
        INenCapability cap = ClientNenData.localPlayer();
        types.addAll(HatsuTree.accessibleTypes(cap));
        tab = Math.min(tab, Math.max(0, types.size() - 1));
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private static int color(NenType type) { return 0xFF000000 | type.getColor(); }
    private static String back() { return Component.translatable("screen.myhunterxh.back").getString(); }

    private void mentor(GuiGraphics g, String id, int x1, int y1, int x2, int y2, int mouseX, int mouseY) {
        actors.computeIfAbsent(id, k -> new GuiActor()).render(g, id, x1, y1, x2, y2, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        INenCapability cap = ClientNenData.localPlayer();
        int l = left(), t = top();
        frame(g, l, t, W, H, open == null ? this.title : Component.translatable(open.nameKey()), back(), mouseX, mouseY);
        if (cap != null) {
            if (open == null) teachers(g, cap, mouseX, mouseY);
            else umbrella(g, cap, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    // ── Los maestros ──────────────────────────────────────────────────────────

    private static boolean creatorOpen(INenCapability cap) { return cap != null && cap.getCustomHatsuSlots() > 0; }

    private static String creator(INenCapability cap) { return tr(creatorOpen(cap) ? "creator" : "creator_closed").getString(); }

    private int creatorX(INenCapability cap) { return left() + W - 6 - backChipWidth(creator(cap)); }

    private List<HatsuUmbrellas.Umbrella> shown() {
        List<HatsuUmbrellas.Umbrella> all = all();
        from = Math.max(0, Math.min(from, all.size() - ROW));
        return all.subList(from, Math.min(all.size(), from + ROW));
    }

    private List<HatsuUmbrellas.Umbrella> all() { return types.isEmpty() ? List.of() : HatsuUmbrellas.forType(types.get(tab)); }

    /** Las flechas de los lados: a la izquierda, los de antes; a la derecha, los que faltan. */
    private boolean turns(int side) { return side < 0 ? from > 0 : from + ROW < all().size(); }

    private int arrowX(int side) { return side < 0 ? left() + 1 : left() + W - 13; }

    private boolean onArrow(int side, double mx, double my) { return turns(side) && hit(mx, my, arrowX(side), top() + HEAD + 62, 12, 22); }

    private void turn(int side) { from = Math.max(0, Math.min(all().size() - ROW, from + side)); }

    private int cardW(int count) { return Math.min(170, (W - 16 - (count - 1) * 5) / count); }

    private int cardX(int i, int count) {
        int w = cardW(count), all = w * count + 5 * (count - 1);
        return left() + (W - all) / 2 + i * (w + 5);
    }

    private void teachers(GuiGraphics g, INenCapability cap, int mouseX, int mouseY) {
        int l = left(), t = top();
        drawBackChip(g, creatorX(cap), t + 3, mouseX, mouseY, creator(cap));
        if (types.isEmpty()) {
            g.drawCenteredString(this.font, Component.translatable("screen.myhunterxh.hatsu_tree.no_type"), l + W / 2, t + H / 2, DIM);
            return;
        }
        tabs(g, types.stream().map(n -> (Component) Component.translatable("nen.myhunterxh.type." + n.getSerialName())).toList(),
                tab, l + 8, t + HEAD, W - 16, mouseX, mouseY);
        int each = (W - 16) / types.size();
        for (int i = 0; i < types.size(); i++) g.fill(l + 8 + i * each, t + HEAD + 13, l + 6 + (i + 1) * each, t + HEAD + 14, color(types.get(i)));

        List<HatsuUmbrellas.Umbrella> all = shown();
        for (int i = 0; i < all.size(); i++) {
            int w = cardW(all.size()), x = cardX(i, all.size()), y = t + HEAD + 20, h = H - HEAD - 28;
            teacher(g, cap, all.get(i), x, y, w, h, hit(mouseX, mouseY, x, y, w, h), mouseX, mouseY);
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 280);
        for (int side = -1; side <= 1; side += 2) {
            if (!turns(side)) continue;
            int x = arrowX(side), y = t + HEAD + 62;
            g.fill(x, y, x + 12, y + 22, onArrow(side, mouseX, mouseY) ? CELL_ON : CELL);
            g.renderOutline(x, y, 12, 22, GOLD);
            g.drawCenteredString(this.font, side < 0 ? "‹" : "›", x + 6, y + 7, GOLD);
        }
        g.pose().popPose();
        if (!creatorOpen(cap) && inBackChip(mouseX, mouseY, creatorX(cap), t + 3, creator(cap))) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.renderTooltip(this.font, this.font.split(Component.translatable("hatsu.myhunterxh.custom.creator_closed"), 190), mouseX, mouseY);
            g.pose().popPose();
        }
    }

    private void teacher(GuiGraphics g, INenCapability cap, HatsuUmbrellas.Umbrella u, int x, int y, int w, int h,
                         boolean hover, int mouseX, int mouseY) {
        boolean mine = cap.hasUnlockedUmbrella(u.id());
        int color = mine ? color(u.type()) : OFF, tall = 100;
        g.fill(x, y, x + w, y + h, hover ? CELL_ON : CELL);
        stage(g, x, y, w, tall, color);
        mentor(g, u.mentorId(), x + 4, y + 15, x + w - 4, y + tall - 4, mouseX, mouseY);
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        if (!mine) g.fill(x, y, x + w, y + tall - 1, 0xA00B0B12);
        Component rank = Component.translatable(u.rank().getTranslationKey());
        g.drawString(this.font, rank, x + 5, y + 5, mine ? color : DIM, true);
        g.pose().popPose();
        if (hover) g.renderOutline(x, y, w, h, GOLD);

        NenUI.fitText(g, this.font, Component.translatable(u.nameKey()), x + 6, y + tall + 6, w - 12, mine ? color : TEXT);
        NenUI.fitText(g, this.font, ContractScreen.foe(u.mentorId()), x + 6, y + tall + 18, w - 12, DIM);
        if (mine) {
            int known = (int) u.nodes().stream().filter(n -> cap.hasLearnedHatsu(n.techniqueId())).count();
            int bought = (int) HatsuUpgrades.forUmbrella(u.id()).stream().filter(up -> cap.hasLearnedUpgrade(up.id())).count();
            int upgrades = HatsuUpgrades.forUmbrella(u.id()).size();
            NenUI.fitText(g, this.font, tr("techniques", known, u.nodes().size()), x + 6, y + tall + 34, w - 12, TEXT);
            bar(g, x + 6, y + tall + 45, w - 12, 4, known / (float) u.nodes().size(), color);
            NenUI.fitText(g, this.font, tr("upgrades", bought, upgrades), x + 6, y + tall + 54, w - 12, TEXT);
            bar(g, x + 6, y + tall + 65, w - 12, 4, bought / (float) upgrades, UPGRADE);
        } else {
            lines(g, Bonds.hint(this.minecraft.player, cap, Teacher.byId(u.mentorId())), x + 6, y + tall + 32, w - 12, 5, BAD);
            NenUI.fitText(g, this.font, tr("look"), x + 6, y + h - 9, w - 12, hover ? GOLD : EDGE);
        }
    }

    // ── Un paraguas ───────────────────────────────────────────────────────────

    /** Un nodo ya colocado: una técnica o una mejora. */
    private record Spot(String id, HatsuUmbrellas.Node node, HatsuUpgrades.Upgrade upgrade, int x, int y, int r) {}

    private int areaW() { return W - 24 - SHEET_W; }

    /** Dónde va cada técnica, en veinticuatroavos del ancho y píxeles desde arriba: la raíz, las dos de al lado y, si la hay, la cuarta al final, por encima de la tercera. */
    private static final int[][] THREE = {{12, 40}, {4, 40}, {20, 40}}, FOUR = {{9, 40}, {3, 40}, {15, 56}, {21, 26}};

    /**
     * La raíz con sus ramas a los lados y su mejora propia encima; debajo, la cadena de mejoras en dos filas, la segunda de vuelta.
     * Acaba en la más grande.
     */
    private List<Spot> spots() {
        List<Spot> out = new ArrayList<>();
        int l = left() + 8, t = top() + HEAD, w = areaW(), step = w / 5;
        int[][] at = open.nodes().size() > THREE.length ? FOUR : THREE;
        for (int i = 0; i < Math.min(at.length, open.nodes().size()); i++) {
            HatsuUmbrellas.Node n = open.nodes().get(i);
            out.add(new Spot(n.techniqueId(), n, null, l + w * at[i][0] / 24, t + at[i][1], i == 0 ? 20 : 17));
        }
        int link = 0;
        for (HatsuUpgrades.Upgrade up : HatsuUpgrades.forUmbrella(open.id())) {
            if (!up.targetTech().isEmpty()) {
                out.add(new Spot(up.id(), null, up, l + w * at[0][0] / 24 + 34, t + 16, 9));
                continue;
            }
            int row = link / 5, col = row % 2 == 0 ? link % 5 : 4 - link % 5;
            out.add(new Spot(up.id(), null, up, l + step / 2 + col * step, t + 112 + row * 52, link == 8 ? 15 : 12));
            link++;
        }
        return out;
    }

    private static String parent(Spot s) { return s.node() != null ? s.node().parentTechniqueId() : s.upgrade().parentId(); }

    private static boolean owned(INenCapability cap, Spot s) {
        return s.node() != null ? cap.hasLearnedHatsu(s.id()) : cap.hasLearnedUpgrade(s.id());
    }

    private boolean ready(INenCapability cap, Spot s) {
        if (owned(cap, s)) return false;
        if (s.node() == null) return HatsuUpgrades.canBuy(cap, s.upgrade());
        return Learning.ready(this.minecraft.player, cap, open, s.node());
    }

    private static ItemStack icon(HatsuUpgrades.Upgrade up) {
        if (up.id().endsWith(":capstone")) return new ItemStack(Items.NETHER_STAR);
        return new ItemStack(switch (up.kind()) {
            case DAMAGE -> Items.IRON_SWORD;
            case AURA -> ModItems.AURA_GEM.get();
            case COOLDOWN -> Items.CLOCK;
            case MAX_AURA -> ModItems.AURA_CORE.get();
            case REGEN -> ModItems.NEN_ESSENCE.get();
        });
    }

    private static Component name(Spot s) {
        if (s.upgrade() != null) return Component.literal(s.upgrade().label());
        HatsuTechnique tech = HatsuRegistry.get(s.id());
        return tech == null ? Component.literal(s.id()) : Component.translatable(tech.nameKey());
    }

    private void umbrella(GuiGraphics g, INenCapability cap, int mouseX, int mouseY) {
        int l = left(), t = top(), color = color(open.type());
        Component points = tr("points", HatsuUpgrades.pointsAvailable(cap));
        g.drawString(this.font, points, l + W - 8 - this.font.width(points), t + 6, UPGRADE, false);
        stage(g, l + 8, t + HEAD, areaW(), H - HEAD - 8, color);
        mentor(g, open.mentorId(), l + 6, t + HEAD + 142, l + 58, t + H - 22, mouseX, mouseY);

        List<Spot> spots = spots();
        Map<String, Spot> byId = new HashMap<>();
        for (Spot s : spots) byId.put(s.id(), s);
        for (Spot s : spots) {
            Spot from = byId.get(parent(s));
            if (from != null) link(g, from, s, owned(cap, s) ? s.node() != null ? color : UPGRADE : 0xFF3C3A50);
        }
        boolean blink = Util.getMillis() / 500 % 2 == 0;
        for (Spot s : spots) {
            boolean owned = owned(cap, s), ready = ready(cap, s), on = s.id().equals(chosen);
            boolean hover = over(s, mouseX, mouseY);
            int edge = owned ? s.node() != null ? color : UPGRADE : ready ? blink ? GOLD : EDGE : 0xFF4A4858;
            if (owned) NenUI.glow(g, s.x(), s.y(), s.r(), edge, 60, 5);
            NenUI.disc(g, s.x(), s.y(), s.r(), on || hover ? 0xFF302A44 : 0xFF14121C);
            NenUI.ring(g, s.x(), s.y(), s.r(), on ? 3 : 2, on ? 0xFFFFFFFF : edge);
            int size = s.r() * 6 / 5;
            if (s.node() != null) HatsuIcons.draw(g, HatsuRegistry.get(s.id()), s.x() - size / 2, s.y() - size / 2, size);
            else item(g, icon(s.upgrade()), s.x() - size / 2, s.y() - size / 2, size);
            if (!owned && !ready) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                NenUI.disc(g, s.x(), s.y(), s.r() - 2, 0x90101018);
                g.pose().popPose();
            }
            if (s.r() == 9) continue; // la mejora propia de la raíz es pequeña: su nombre va en la ficha
            Component name = s.node() != null ? name(s) : Component.literal(gain(s.upgrade()));
            int room = s.node() == null ? areaW() / 5 - 4 : areaW() / Math.max(THREE.length, open.nodes().size()) - 6;
            label(g, name.getString(), s.x(), s.y() + s.r() + 4, room, owned ? TEXT : ready ? GOLD : DIM);
        }
        boolean mine = cap.hasUnlockedUmbrella(open.id());
        g.drawCenteredString(this.font, mine ? bonus(cap) : tr("closed"), l + 8 + areaW() / 2, t + H - 20, mine ? DIM : BAD);

        for (Spot s : spots) if (s.id().equals(chosen)) sheet(g, cap, s);
        drawActs(g, mouseX, mouseY);
        for (Spot s : spots) {
            if (s.upgrade() == null || !over(s, mouseX, mouseY)) continue;
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.renderTooltip(this.font, name(s), mouseX, mouseY);
            g.pose().popPose();
        }
    }

    /** El nombre de un nodo, centrado debajo. Si no cabe, en dos líneas. */
    private void label(GuiGraphics g, String name, int cx, int y, int room, int color) {
        int cut = 0, least = this.font.width(name);
        if (least > room) for (int i = name.indexOf(' '); i > 0; i = name.indexOf(' ', i + 1)) {
            int wide = Math.max(this.font.width(name.substring(0, i)), this.font.width(name.substring(i + 1)));
            if (wide >= least) continue;
            least = wide;
            cut = i;
        }
        for (String line : cut == 0 ? List.of(name) : List.of(name.substring(0, cut), name.substring(cut + 1))) {
            NenUI.fitText(g, this.font, Component.literal(line), cx - Math.min(room, this.font.width(line)) / 2, y, room, color);
            y += 9;
        }
    }

    private static boolean over(Spot s, double mx, double my) {
        double dx = mx - s.x(), dy = my - s.y();
        return dx * dx + dy * dy <= (s.r() + 2) * (s.r() + 2);
    }

    /** Línea de dos píxeles entre los bordes de dos nodos. */
    private static void link(GuiGraphics g, Spot a, Spot b, int color) {
        if (a.x() == b.x()) { // de una fila a la siguiente: por debajo del texto del primero
            g.fill(a.x() - 1, a.y() + a.r() + 14, a.x() + 1, b.y() - b.r(), color);
            return;
        }
        double dx = b.x() - a.x(), dy = b.y() - a.y(), d = Math.max(1, Math.sqrt(dx * dx + dy * dy));
        int x0 = a.x() + (int) (dx / d * a.r()), y0 = a.y() + (int) (dy / d * a.r());
        int x1 = b.x() - (int) (dx / d * b.r()), y1 = b.y() - (int) (dy / d * b.r());
        NenUI.line(g, x0, y0, x1, y1, color);
        NenUI.line(g, x0, y0 + 1, x1, y1 + 1, color);
    }

    private static String percent(float f) { return Math.round(f * 100) + " %"; }

    private static String amount(HatsuUpgrades.Upgrade up) {
        return up.kind() == HatsuUpgrades.Kind.MAX_AURA ? "" + Math.round(up.magnitude()) : percent(up.magnitude());
    }

    /** Lo que da una mejora, en corto: es lo que se lee debajo de su icono. */
    private static String gain(HatsuUpgrades.Upgrade up) {
        boolean less = up.kind() == HatsuUpgrades.Kind.AURA || up.kind() == HatsuUpgrades.Kind.COOLDOWN;
        return (less ? "-" : "+") + amount(up);
    }

    /** Lo que suman ya las mejoras compradas de este paraguas. */
    private Component bonus(INenCapability cap) {
        float damage = 0, aura = 0, wait = 0;
        for (HatsuUpgrades.Upgrade up : HatsuUpgrades.forUmbrella(open.id())) {
            if (!cap.hasLearnedUpgrade(up.id()) || !up.targetTech().isEmpty()) continue;
            switch (up.kind()) {
                case DAMAGE -> damage += up.magnitude();
                case AURA -> aura += up.magnitude();
                case COOLDOWN -> wait += up.magnitude();
                default -> { }
            }
        }
        return tr("bonus", percent(damage), percent(aura), percent(wait));
    }

    // ── La ficha ──────────────────────────────────────────────────────────────

    private int sheetX() { return left() + W - 8 - SHEET_W; }

    private void sheet(GuiGraphics g, INenCapability cap, Spot s) {
        int x = sheetX(), y = top() + HEAD, w = SHEET_W, color = s.node() != null ? color(open.type()) : UPGRADE;
        stage(g, x, y, w, 46, color);
        if (s.node() != null) HatsuIcons.draw(g, HatsuRegistry.get(s.id()), x + 7, y + 7, 32);
        else item(g, icon(s.upgrade()), x + 7, y + 7, 32);
        lines(g, name(s), x + 46, y + 9, w - 50, 3, color);
        y += 53;
        int limit = top() + H - 30;
        boolean mine = cap.hasUnlockedUmbrella(open.id());
        Teacher teacher = Teacher.byId(open.mentorId());
        if (s.upgrade() != null) {
            HatsuUpgrades.Upgrade up = s.upgrade();
            String amount = amount(up);
            y = lines(g, tr("effect." + up.kind().name().toLowerCase(java.util.Locale.ROOT), amount), x, y, w, 3, TEXT);
            y = lines(g, tr(!up.targetTech().isEmpty() ? "only_root" : switch (up.kind()) {
                case MAX_AURA, REGEN -> "always";
                default -> "whole";
            }), x, y + 2, w, 3, DIM) + 6;
            if (!owned(cap, s)) {
                if (!mine) y = need(g, tr("need.branch", teacher.display()), "", false, x, y, w);
                if (!HatsuUpgrades.parentMet(cap, up)) y = need(g, tr("need.previous"), "", false, x, y, w);
                need(g, tr("need.points"), HatsuUpgrades.pointsAvailable(cap) + "/" + up.cost(), HatsuUpgrades.pointsAvailable(cap) >= up.cost(), x, y, w);
            }
        } else {
            HatsuTechnique tech = HatsuRegistry.get(s.id());
            if (tech == null) return;
            y = lines(g, Component.translatable(tech.descKey()), x, y, w, 6, TEXT) + 6;
            if (owned(cap, s)) return;
            if (!mine) { // sin la rama, las cuentas no dicen nada: qué pedirá y por dónde se empieza
                y = need(g, tr("need.branch", teacher.display()), "", false, x, y, w) + 3;
                y = lines(g, Learning.summary(open, s.node()), x, y, w, 4, DIM) + 5;
                lines(g, Bonds.hint(this.minecraft.player, cap, teacher), x, y, w, Math.max(0, (limit - y) / 10), TEXT);
                return;
            }
            for (Learning.Need need : Learning.needs(this.minecraft.player, cap, open, s.node())) y = need(g, need.what(), need.amount(), need.met(), x, y, w);
            if (Learning.lacksUses(cap, s.node())) lines(g, tr("need.uses.tip"), x, y + 2, w, Math.max(0, (limit - y) / 10), DIM);
        }
    }

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        if (open == null || cap == null) return List.of();
        for (Spot s : spots()) {
            if (!s.id().equals(chosen)) continue;
            boolean owned = owned(cap, s), tech = s.node() != null;
            Component label = tr(owned ? tech ? "learned" : "bought" : tech ? "learn" : "buy");
            return List.of(new Act(label, sheetX(), top() + H - 26, SHEET_W, 18, ready(cap, s), () ->
                    PacketDistributor.sendToServer(tech ? new LearnUmbrellaNodePacket(open.id(), s.id()) : new BuyUpgradePacket(s.id()))));
        }
        return List.of();
    }

    // ── Ratón y teclado ───────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int l = left(), t = top();
        INenCapability cap = ClientNenData.localPlayer();
        if (inBackChip(mx, my, l + 6, t + 3, back())) {
            click();
            onClose();
            return true;
        }
        if (open != null) {
            if (press(mx, my)) return true;
            for (Spot s : spots()) {
                if (!over(s, mx, my)) continue;
                click();
                chosen = s.id();
                return true;
            }
            return super.mouseClicked(mx, my, button);
        }
        if (creatorOpen(cap) && inBackChip(mx, my, creatorX(cap), t + 3, creator(cap))) {
            click();
            this.minecraft.setScreen(new HatsuCreatorScreen());
            return true;
        }
        int next = types.isEmpty() ? -1 : tabAt(types.size(), l + 8, t + HEAD, W - 16, mx, my);
        if (next >= 0) {
            click();
            tab = next;
            from = 0;
            return true;
        }
        for (int side = -1; side <= 1; side += 2) {
            if (!onArrow(side, mx, my)) continue;
            click();
            turn(side);
            return true;
        }
        List<HatsuUmbrellas.Umbrella> all = shown();
        for (int i = 0; i < all.size(); i++) {
            if (!hit(mx, my, cardX(i, all.size()), t + HEAD + 20, cardW(all.size()), H - HEAD - 28)) continue;
            click();
            open(all.get(i).mentorId());
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    /** Del paraguas se vuelve a los maestros, y de ahí al reparto de Hatsus. */
    @Override
    public void onClose() {
        if (open != null) open = null;
        else this.minecraft.setScreen(new HatsuLoadoutScreen());
    }
}
