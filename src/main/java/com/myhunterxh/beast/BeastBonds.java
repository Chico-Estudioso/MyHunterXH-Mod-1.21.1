package com.myhunterxh.beast;

import com.myhunterxh.entity.NenBeasts;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.gacha.Gacha;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.network.BeastActionPacket.Kind;
import com.myhunterxh.network.BeastViewPacket;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/** La misión de la primera bestia es independiente de los encargos del tablón y de la historia principal. */
public final class BeastBonds {
    private BeastBonds() {}

    static BeastBook current(ServerPlayer p) {
        BeastBook book = NenCapabilityProvider.get(p).beasts();
        book.today(p.server.overworld().getDayTime() / 24000L);
        return book;
    }

    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }
    private static String biome(ServerPlayer p) {
        return p.level().getBiome(p.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("");
    }

    private static void say(ServerPlayer p, Pair pair, String key, Object... args) {
        Component name = Component.translatable(pair.key());
        Speaker voice = new Speaker(name.getString(), 0xFF000000 | pair.color, "", Speaker.Kind.VOICE, false);
        Speech.tell(p, voice, Component.literal("§6[").append(name).append("] §f")
                .append(Component.translatable("beasts.myhunterxh." + key, args)));
    }

    /** Una tirada separada. Una colección completa no consume ficha. */
    public static Pair draw(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        BeastBook book = current(p);
        if (!cap.isNenUnlocked() || book.count() == Pair.values().length || !Gacha.consumeTokens(p, Gacha.ROLL_COST)) return null;
        Pair won = book.draw(p.getRandom());
        say(p, won, "hello." + won.id);
        if (book.count() == 1) say(p, won, "first", BeastBook.INTRO);
        return won;
    }

    public static void act(ServerPlayer p, Kind kind, String id) {
        INenCapability cap = NenCapabilityProvider.get(p);
        BeastBook book = current(p);
        Pair pair = Pair.byId(id);
        Pair prize = null;
        if (cap.isNenUnlocked()) {
            if (kind == Kind.DRAW) prize = draw(p);
            else if (kind == Kind.DISMISS && book.active() != null) NenBeasts.dismiss(p);
            else if (kind == Kind.SELECT && pair != book.selected() && book.choose(pair)) {
                if (cap.fusion().harmony(pair) >= 100) say(p, pair, pair == Pair.BLOOP ? "friend" : "max", p.getName());
                else if (pair == Pair.BLOOP && cap.fusion().harmony(pair) >= 80) say(p, pair, "tolerate");
                else say(p, pair, "hello." + pair.id);
            }
            else if (book.owns(pair) && book.selected() == pair) {
                switch (kind) {
                    case ACCEPT, REFUSE -> {
                        if (book.answer(pair, kind == Kind.ACCEPT)) {
                            book.startJobs = cap.getMissionsCompleted();
                            book.biome = biome(p);
                            say(p, pair, kind == Kind.ACCEPT ? requestKey(cap) : "refused");
                        }
                    }
                    case GIFT -> {
                        if (book.doing(Pair.DRAGON) && !book.alternate) {
                            for (var stack : p.getInventory().items) if (stack.is(Items.DIAMOND)) {
                                stack.shrink(1);
                                finish(p, book);
                                break;
                            }
                        }
                    }
                    case LEFT, RIGHT -> {
                        if (book.doing(Pair.CERBERO) && !book.alternate) {
                            say(p, pair, kind == Kind.LEFT ? "left_reply" : "right_reply");
                            finish(p, book);
                        }
                    }
                    case START -> {
                        if (book.startTrial(pair, cap.fusion().harmony(pair), cap.innate().rebirths())) say(p, pair, "challenge");
                    }
                    case CANCEL -> { if (book.testing() == pair) book.cancelTrial(); }
                    case CONFIRM -> {
                        if (cap.innate().rebirths() > 0 && cap.fusion().harmony(pair) >= BeastBook.TRIAL && book.confirm(pair)) say(p, pair, "bonded");
                    }
                    default -> { }
                }
            }
        }
        CompoundTag tag = view(cap, now(p));
        if (prize != null) tag.putString("prize", prize.id);
        PacketDistributor.sendToPlayer(p, new BeastViewPacket(tag));
    }

    /** Solo el dueño recibe la ficha. Las victorias y los datos de otros jugadores se quedan en el servidor. */
    public static CompoundTag view(INenCapability cap, long now) {
        BeastBook book = cap.beasts();
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("unlocked", cap.isNenUnlocked());
        tag.putBoolean("reborn", cap.innate().rebirths() > 0);
        tag.putBoolean("active", book.active() != null);
        for (Pair pair : Pair.values()) if (book.owns(pair)) {
            tag.putInt(pair.id, cap.fusion().harmony(pair));
            tag.putInt("wait_" + pair.id, book.waitTicks(pair, now));
        }
        if (book.selected() != null) tag.putString("selected", book.selected().id);
        if (book.pledged() != null) tag.putString("pledged", book.pledged().id);
        if (book.testing() != null) tag.putString("testing", book.testing().id);
        tag.putInt("wins", book.victories());
        tag.putInt("count", book.count());
        if (book.asking != null) {
            tag.putString("asking", book.asking.id);
            tag.putString("request", book.request.name());
            tag.putString("task", requestKey(cap));
            if (book.asking == Pair.HIDRA && !book.alternate) tag.putString("nemesis", book.nemesis);
            tag.putInt("quiet", book.quiet);
            tag.putInt("hits", book.hits);
            tag.putInt("minutes", (1200 - book.together + 59) / 60);
        }
        return tag;
    }

    private static String requestKey(INenCapability cap) {
        BeastBook book = cap.beasts();
        if (!book.alternate && book.asking == Pair.BLOOP && cap.fusion().harmony(Pair.BLOOP) >= 80) return "task.quiet";
        return book.alternate ? "task.alternate" : "task." + book.asking.id;
    }

    public static void meditate(ServerPlayer p, INenCapability cap) {
        if (cap.beasts().selected() == null) return;
        BeastBook b = current(p);
        if (!b.offer()) return;
        Pair pair = b.asking;
        say(p, pair, requestKey(cap));
        say(p, pair, "reply");
    }

    static void gain(ServerPlayer p, Pair pair, int amount) {
        if (amount <= 0) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        int before = cap.fusion().harmony(pair);
        if (before >= 100) return;
        cap.fusion().setHarmony(pair, before + amount);
        int after = cap.fusion().harmony(pair);
        p.displayClientMessage(Component.translatable("beasts.myhunterxh.gained", Component.translatable(pair.key()), after - before, after), true);
        if (before < BeastBook.INTRO && after >= BeastBook.INTRO) say(p, pair, "intro");
        if (before < BeastBook.TRIAL && after >= BeastBook.TRIAL && cap.beasts().pledged() == null && !cap.innate().isReborn())
            say(p, pair, "later");
        if (pair == Pair.BLOOP && before < 80 && after >= 80) say(p, pair, "tolerate");
        if (after == 100) say(p, pair, pair == Pair.BLOOP ? "friend" : "max", p.getName());
    }

    static void progress(ServerPlayer p, BeastBook b) {
        say(p, b.testing(), b.victories() == BeastBook.GOAL ? "passed" : "progress", b.victories(), BeastBook.GOAL);
    }

    static void finish(ServerPlayer p, BeastBook b) {
        if (b.asking == null || !b.doing(b.asking)) return;
        b.request = BeastBook.Request.DONE;
        say(p, b.asking, "done");
        gain(p, b.asking, 3);
    }

    public static void tick(ServerPlayer p, INenCapability cap) {
        if (cap.beasts().selected() == null) return;
        BeastBook b = current(p);
        if (cap.innate().isReborn() && cap.fusion().harmony(b.selected()) >= BeastBook.TRIAL && b.invite(b.selected()))
            say(p, b.selected(), "ready");
        if (!b.doing(b.selected()) || b.alternate) return;
        switch (b.selected()) {
            case KUKULKAN -> { if (!biome(p).equals(b.biome)) finish(p, b); }
            case BLOOP -> {
                boolean still = ZetsuHandler.isSuppressed(cap) && !p.level().getEntities(p, p.getBoundingBox().inflate(12),
                        e -> BeastEvents.foe(e) && e.isAlive()).isEmpty();
                b.quiet = still ? b.quiet + 1 : 0;
                if (b.quiet >= 60) finish(p, b);
            }
            case GRIFO -> {
                if (cap.getMissionsCompleted() > b.startJobs) {
                    if (b.hits <= 3) finish(p, b);
                    b.hits = 0;
                    b.startJobs = cap.getMissionsCompleted();
                }
            }
            case PEGASO -> {
                if (++b.together >= 1200) finish(p, b);
            }
            default -> { }
        }
    }
}
