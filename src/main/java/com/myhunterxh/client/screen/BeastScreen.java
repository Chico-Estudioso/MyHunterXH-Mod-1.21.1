package com.myhunterxh.client.screen;

import com.myhunterxh.beast.BeastBook;
import com.myhunterxh.client.NenKeyMappings;
import com.myhunterxh.client.fusion.FusionBar;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.gacha.Gacha;
import com.myhunterxh.network.BeastActionPacket;
import com.myhunterxh.network.BeastActionPacket.Kind;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** La colección del Gacha también se puede consultar sin llevar fichas. */
public final class BeastScreen extends PickScreen {
    private static final Pair[] PAIRS = Pair.values();
    private final Screen parent;
    private CompoundTag view = new CompoundTag();
    private Pair confirm;
    private int age;
    private boolean preview;

    public BeastScreen(Screen parent) {
        super(tr("title"));
        this.parent = parent;
    }

    public static BeastScreen sample(CompoundTag data, boolean warning) {
        BeastScreen screen = new BeastScreen(null);
        screen.preview = true;
        screen.update(data);
        if (warning) screen.confirm = PAIRS[screen.sel];
        return screen;
    }

    private static Component tr(String id, Object... args) {
        return Component.translatable("beasts.myhunterxh." + id, args);
    }

    @Override protected void init() { if (!preview) send(Kind.VIEW); }

    @Override public void tick() {
        if (!preview && ++age % 40 == 0 && confirm == null) send(Kind.VIEW);
    }

    public static void receive(CompoundTag tag) {
        if (Minecraft.getInstance().screen instanceof BeastScreen screen && !screen.preview) screen.update(tag);
    }

    private void update(CompoundTag tag) {
        Pair focus = Pair.byId(tag.getString(view.isEmpty() ? "selected" : "prize"));
        view = tag;
        if (focus != null) select(focus.ordinal());
    }

    private void send(Kind action) {
        confirm = null;
        PacketDistributor.sendToServer(new BeastActionPacket(action, PAIRS[sel].id));
    }

    @Override protected String backLabel() { return parent == null ? closeLabel() : Component.translatable("screen.myhunterxh.back").getString(); }
    @Override protected void back() { minecraft.setScreen(parent); }
    @Override protected int count() { return PAIRS.length; }
    @Override protected int headH() { return HEAD + 18; }
    @Override protected int rowH() { return 19; }
    @Override protected int listW() { return 142; }
    @Override protected int footH() { return 30; }
    @Override protected void picked(int i, int button, boolean again) { confirm = null; }
    @Override protected void select(int i) { super.select(i); confirm = null; }

    private int tokens() { return minecraft.player == null ? 0 : Gacha.tokens(minecraft.player); }
    private boolean is(Pair pair, String key) { return pair.id.equals(view.getString(key)); }
    private boolean task(Pair pair) { return is(pair, "asking") && view.getString("request").equals("ACTIVE"); }
    private static void icon(GuiGraphics g, Pair pair, int x, int y, int side) {
        NenUI.image(g, FusionBar.icon(pair.skill(Pair.POWER).id()), x, y, side, side, 0, 0, side, side, side, side, 0xFFFFFFFF);
    }

    @Override
    protected void head(GuiGraphics g, int x, int y, int w, int mx, int my) {
        g.drawString(font, tr("count", view.getInt("count"), count()), x, y + 2, GOLD, false);
        Component token = Component.translatable("screen.myhunterxh.gacha.tokens", tokens());
        g.drawString(font, token, x + w - font.width(token), y + 2, tokens() > 0 ? GOLD : DIM, false);
    }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        Pair pair = PAIRS[i];
        boolean own = view.contains(pair.id);
        int color = 0xFF000000 | pair.color;
        cell(g, x, y, w, h, on, hover, own ? color : OFF);
        if (own) icon(g, pair, x + 4, y + 1, 14);
        NenUI.fitText(g, font, Component.translatable(pair.key()), x + 22, y + 4, w - 61, !own ? DIM : on ? GOLD : TEXT);
        String score = own ? (is(pair, "selected") ? "✔ " : "") + view.getInt(pair.id) : "—";
        g.drawString(font, score, x + w - font.width(score) - 5, y + 4, own ? color : OFF, false);
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mx, int my) {
        Pair pair = PAIRS[i];
        boolean own = view.contains(pair.id);
        int value = view.getInt(pair.id), color = own ? pair.color : OFF;
        stage(g, x, y, w, 44, color);
        NenUI.glow(g, x + 24, y + 22, 21, color, 100, 8);
        icon(g, pair, x + 8, y + 6 + Math.round((float) Math.sin(Util.getMillis() / 420.0)), 32);
        g.drawString(font, Component.translatable(pair.key()), x + 50, y + 6, GOLD, false);
        if (own) {
            g.drawString(font, tr("affection", value), x + 50, y + 19, TEXT, false);
            bar(g, x + 50, y + 32, w - 60, 5, value / 100F, 0xFF000000 | color);
        } else {
            lines(g, tr("unknown"), x + 50, y + 20, w - 56, 2, DIM);
            lines(g, tr("draw_info", count() - view.getInt("count")), x, y + 56, w, 4, TEXT);
            lines(g, tr("how"), x, y + 103, w, 4, DIM);
            return;
        }
        Component status = is(pair, "selected") ? tr(view.getBoolean("active") ? "out" : "selected", NenKeyMappings.NEN_BEAST.getTranslatedKeyMessage())
                : tr(view.getBoolean("active") ? "dismiss_first" : "available");
        if (view.getInt("wait_" + pair.id) > 0 && !view.getBoolean("active")) status = tr("wait", (view.getInt("wait_" + pair.id) + 19) / 20);
        NenUI.fitText(g, font, status, x, y + 50, w, GOOD);
        g.drawString(font, tr("goal"), x, y + 65, GOLD, false);
        lines(g, mission(pair, value), x, y + 77, w, 3, TEXT);
        Component daily = tr(task(pair) ? "accepted" : "daily");
        if (task(pair)) {
            daily = switch (view.getString("task")) {
                case "task.bloop", "task.quiet" -> tr("silence", view.getInt("quiet"));
                case "task.grifo" -> tr("hits", view.getInt("hits"));
                case "task.pegaso" -> tr("time", view.getInt("minutes"));
                default -> daily;
            };
        }
        NenUI.fitText(g, font, daily, x, y + 110, w, GOLD);
        lines(g, request(pair), x, y + 122, w, 2, DIM);
    }

    private Component mission(Pair pair, int value) {
        if (confirm == pair) return tr("warning");
        Pair bound = Pair.byId(view.getString("pledged"));
        if (bound != null) return tr("chosen", Component.translatable(bound.key()));
        Pair testing = Pair.byId(view.getString("testing"));
        if (testing != null) {
            if (testing != pair) return tr("testing", Component.translatable(testing.key()));
            return view.getInt("wins") >= BeastBook.GOAL ? tr("passed") : tr("progress", view.getInt("wins"), BeastBook.GOAL);
        }
        if (value < BeastBook.INTRO) return tr("first", BeastBook.INTRO);
        if (value < BeastBook.TRIAL) return tr("intro");
        return tr(view.getBoolean("reborn") ? "ready" : "later");
    }

    private Component request(Pair pair) {
        if (!view.contains("asking")) return tr("meditate");
        if (view.getString("request").equals("DONE")) return tr("done");
        if (view.getString("request").equals("REFUSED")) return tr("refused");
        if (!is(pair, "asking")) return tr("other", Component.translatable(Pair.byId(view.getString("asking")).key()));
        if (view.contains("nemesis")) {
            var enemy = net.minecraft.world.entity.EntityType.byString(view.getString("nemesis"));
            if (enemy.isPresent()) return tr("revenge", enemy.get().getDescription());
        }
        return tr(view.getString("task"));
    }

    @Override
    protected List<Act> acts() {
        List<Act> out = new ArrayList<>();
        Pair pair = PAIRS[sel];
        int x = detailX(), y = listY() + bodyH() - 19, w = detailW(), half = (w - 4) / 2;
        boolean active = view.getBoolean("active"), chosen = is(pair, "selected");
        boolean full = view.getInt("count") == count();
        boolean can = view.getBoolean("unlocked");
        if (confirm == pair) {
            out.add(new Act(tr("yes"), x, y, half, 18, true, () -> send(Kind.CONFIRM)));
            out.add(new Act(tr("back"), x + half + 4, y, half, 18, true, () -> confirm = null));
            out.add(new Act(tr("cancel"), x, top() + H - 24, w, 18, true, () -> send(Kind.CANCEL)));
            return out;
        }
        out.add(new Act(tr(full ? "full" : "draw", Gacha.ROLL_COST), listX(), top() + H - 24, listW(), 18,
                can && !full && tokens() >= Gacha.ROLL_COST, () -> send(Kind.DRAW)));
        if (!view.contains(pair.id)) return out;
        out.add(new Act(tr(active ? "dismiss" : chosen ? "picked" : "choose"), x, top() + H - 24, half, 18,
                can && (active || !chosen), () -> send(active ? Kind.DISMISS : Kind.SELECT)));
        if (!chosen || !can) return out;
        if (is(pair, "testing")) {
            boolean passed = view.getInt("wins") >= BeastBook.GOAL;
            out.add(new Act(tr(passed ? "confirm" : "cancel"), x + half + 4, top() + H - 24, half, 18, true,
                    () -> { if (passed) confirm = pair; else send(Kind.CANCEL); }));
        } else if (!view.contains("testing") && !view.contains("pledged") && view.getBoolean("reborn") && view.getInt(pair.id) >= BeastBook.TRIAL) {
            out.add(new Act(tr("start"), x + half + 4, top() + H - 24, half, 18, true, () -> send(Kind.START)));
        }
        if (is(pair, "asking") && view.getString("request").equals("OFFERED")) {
            out.add(new Act(tr("accept"), x, y, half, 18, true, () -> send(Kind.ACCEPT)));
            out.add(new Act(tr("refuse"), x + half + 4, y, half, 18, true, () -> send(Kind.REFUSE)));
        } else if (task(pair) && view.getString("task").equals("task.dragon")) {
            out.add(new Act(tr("gift"), x, y, half, 18, minecraft.player.getInventory().countItem(Items.DIAMOND) > 0, () -> send(Kind.GIFT)));
        } else if (task(pair) && view.getString("task").equals("task.cerbero")) {
            out.add(new Act(tr("left"), x, y, half, 18, true, () -> send(Kind.LEFT)));
            out.add(new Act(tr("right"), x + half + 4, y, half, 18, true, () -> send(Kind.RIGHT)));
        }
        return out;
    }
}
