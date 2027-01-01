package com.myhunterxh.village.tale;

import com.myhunterxh.boss.Bosses;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.company.Clan;
import com.myhunterxh.company.Clans;
import com.myhunterxh.company.Recruiting;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Pieces;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.robe.RobeDesign;
import com.myhunterxh.robe.Sticker;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.Tourney;
import com.myhunterxh.village.Villages;
import com.myhunterxh.village.tale.Tale.Once;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;

/**
 * Lo que se habla en la aldea: la puerta, una pregunta por otra, la ropa, la piedra, el medallón y lo que se decide después mandando en ella. Lo que dice cada
 * uno es el guion, palabra por palabra; aquí está cuándo.
 */
public final class Elder {

    /** De dónde sale quien manda y hasta dónde llega, y dónde se juntan a mirar. */
    private static final BlockPos COMES = new BlockPos(0, 1, -24), WAITS = new BlockPos(0, 1, -41), LOOK = new BlockPos(0, 1, -34);
    /** Delante de la piedra, con quien ha perdido de rodillas en medio. */
    private static final BlockPos STONE = new BlockPos(1, 1, 3), BEATEN = new BlockPos(0, 1, 1);
    /** A esta distancia se para y habla. */
    public static final double NEAR = 6;
    /** Lo que se le espera como mucho, en segundos. */
    private static final int PATIENCE = 25, CALL = 12;
    private static final int FEATHERS = 0x15151C;

    /** A cuántos segundos de aparecer está cada cosa que se espera: que llegue ella, y que se pueda poner la escena de la piedra. */
    private static final Map<UUID, Integer> WALKS = new HashMap<>(), CROWNS = new HashMap<>();

    private Elder() {}

    private static INenCapability cap(ServerPlayer p) { return NenCapabilityProvider.get(p); }
    private static Tale tale(ServerPlayer p, Hollow home) { return cap(p).village().tale(home); }

    /** Le falta algo de la misión para poder pelear. Quien está de visita, para probar, no la lleva. */
    private static boolean isTold(ServerPlayer p, Hollow home) { return Tales.has(p, home, Beat.TALK); }

    // ── Cada segundo ──────────────────────────────────────────────────────────

    static void second(ServerPlayer p, INenCapability cap, Hollow home, Tale t) {
        if (t.is(Beat.CHIEF) && t.has(Once.FREED) && !t.has(Once.JOINED)) join(p, t);
        if (Villages.where(p) != home) {
            WALKS.remove(p.getUUID());
            return;
        }
        if (t.is(Beat.TALK) && !t.isTold()) arrive(p, home, t);
        Integer left = WALKS.get(p.getUUID());
        if (left != null) {
            CastEntity she = Villages.one(home, Kin.ELDER);
            boolean near = she != null && she.distanceTo(p) < NEAR;
            if (near) stand(home); // aunque aún estén hablando los demás
            if (!StoryDialogue.isPlaying(p)) {
                if (near || left <= 0) talk(p, home);
                else WALKS.put(p.getUUID(), left - 1);
            }
        }
        Integer crown = CROWNS.get(p.getUUID());
        if (crown == null || Tourney.of(p) != null || StoryDialogue.isPlaying(p)) return;
        if (crown > 0 && (Villages.one(home, Kin.HOST) == null || Villages.one(home, Kin.ELDER) == null)) CROWNS.put(p.getUUID(), crown - 1);
        else {
            CROWNS.remove(p.getUUID());
            medal(p, home);
        }
    }

    // ── La puerta ─────────────────────────────────────────────────────────────

    /** En cuanto están: quien guarda da el alto, los demás salen a mirar y quien manda llega andando despacio. */
    private static void arrive(ServerPlayer p, Hollow home, Tale t) {
        CastEntity guard = Villages.one(home, Kin.GUARD);
        if (guard == null || Villages.one(home, Kin.ELDER) == null) return;
        t.tell();
        Tales.share(p);
        guard.getLookControl().setLookAt(p, 60, 30);
        Villages.send(home, Kin.ELDER, Villages.at(home, COMES.getX(), COMES.getY(), COMES.getZ()), Villages.at(home, WAITS.getX(), WAITS.getY(), WAITS.getZ()));
        Villages.gather(home, Villages.at(home, LOOK.getX(), LOOK.getY(), LOOK.getZ()));
        Tales.say(p, home, null, "door.1", "door.2");
        WALKS.put(p.getUUID(), PATIENCE);
    }

    /** Quien manda se para donde esté. Hasta que se acabe de hablar no vuelve a lo suyo. */
    private static void stand(Hollow home) {
        CastEntity she = Villages.one(home, Kin.ELDER);
        if (she != null) Villages.send(home, Kin.ELDER, null, she.blockPosition());
    }

    /** ¿Está alguien hablando con quien manda en la aldea? */
    public static boolean isTalking(ServerLevel level, Hollow home) {
        return level.players().stream().anyMatch(p -> home.from(p.getX(), p.getZ()) < Hollow.REACH && (StoryChoices.openTicket(p) != 0 || StoryDialogue.isPlaying(p)));
    }

    // ── Una por otra ──────────────────────────────────────────────────────────

    /** Lo que toque hablar con quien manda en la aldea. */
    public static void talk(ServerPlayer p, Hollow home) {
        if (StoryChoices.openTicket(p) != 0 || StoryDialogue.isPlaying(p) || Tourney.of(p) != null) return;
        if (WALKS.remove(p.getUUID()) != null) stand(home);
        if (!isTold(p, home)) {
            stone(p, home);
            return;
        }
        Tale t = tale(p, home);
        if (!t.is(Beat.TALK)) stone(p, home);
        else if (!t.has(Once.MET)) who(p, home);
        else if (!t.has(Once.CAME)) {
            if (t.questionsLeft() == Tale.QUESTIONS) ask(p, home);
            else why(p, home);
        } else clothes(p, home);
    }

    private static StoryChoices.Option option(Hollow home, String id, String key) { return new StoryChoices.Option(id, Tales.tr(home.id() + "." + key), Component.empty()); }

    /** Pregunta quien manda. Si se cierra sin contestar, se puede volver a hablar con ella. */
    private static void question(ServerPlayer p, Hollow home, String text, List<StoryChoices.Option> options, java.util.function.BiConsumer<ServerPlayer, String> pick) {
        question(p, home, Tales.tr(home.id() + "." + text), options, pick);
    }

    private static void question(ServerPlayer p, Hollow home, Component text, List<StoryChoices.Option> options, java.util.function.BiConsumer<ServerPlayer, String> pick) {
        var who = Kin.ELDER.who(home, 0);
        StoryChoices.ask(p, who.actor(), who.label(), text, options, pick, () -> Villages.settle(home));
    }

    private static void who(ServerPlayer p, Hollow home) {
        question(p, home, "who", List.of(option(home, "nobody", "who.nobody"), option(home, "unknown", "who.unknown")), (q, pick) -> {
            tale(q, home).mark(Once.MET);
            Tales.share(q);
            Tales.say(q, home, r -> ask(r, home), "who." + pick + ".answer", "who.told#3");
        });
    }

    /** Las que aún no se le han hecho. Después de la primera se puede parar: las demás esperan a otro día. */
    private static void ask(ServerPlayer p, Hollow home) {
        Tale t = tale(p, home);
        if (t.questionsLeft() == 0) {
            enough(p, home);
            return;
        }
        List<StoryChoices.Option> out = new ArrayList<>();
        for (int i = 0; i < Tale.QUESTIONS; i++) if (!t.isAsked(i)) out.add(option(home, String.valueOf(i), "ask." + (i + 1)));
        boolean first = t.questionsLeft() == Tale.QUESTIONS;
        if (!first || !t.is(Beat.TALK)) out.add(new StoryChoices.Option("enough", Tales.tr("enough"), Component.empty()));
        question(p, home, first && t.is(Beat.TALK) ? Tales.tr(home.id() + ".ask") : Tales.tr("ask.more"), out, (q, pick) -> {
            if (pick.equals("enough")) {
                enough(q, home);
                return;
            }
            int which = Integer.parseInt(pick);
            tale(q, home).ask(which);
            Tales.share(q);
            Tales.say(q, home, r -> ask(r, home), "ask." + (which + 1) + ".answer");
        });
    }

    private static void enough(ServerPlayer p, Hollow home) {
        Tale t = tale(p, home);
        if (!t.is(Beat.TALK)) return;
        if (t.has(Once.CAME)) clothes(p, home);
        else why(p, home);
    }

    private static void why(ServerPlayer p, Hollow home) {
        question(p, home, "why", List.of(option(home, "answers", "why.answers"), option(home, "again", "why.again"), option(home, "strong", "why.strong")), (q, pick) -> {
            tale(q, home).mark(Once.CAME);
            Tales.share(q);
            Tales.say(q, home, r -> clothes(r, home), "why." + pick + ".answer");
        });
    }

    // ── La ropa ───────────────────────────────────────────────────────────────

    /** Los enemigos que se cosen en una túnica, del que menos cuesta vencer al que más. */
    private static final List<Sticker> FOES = List.of(Sticker.CORAZON, Sticker.ILLUMI, Sticker.HISOKA, Sticker.RAZOR, Sticker.POUF, Sticker.UVOGIN, Sticker.NEFERPITOU, Sticker.MERUEM,
            Sticker.BRION, Sticker.HELLBELL, Sticker.AI, Sticker.PAP, Sticker.ZOBAE, Sticker.TIZNE, Sticker.NUMA, Sticker.NANA);

    /** De las que lleva puestas, la de quien más cuesta vencer, o null si no lleva ninguna de un enemigo. */
    public static @Nullable Sticker hardest(RobeDesign design) {
        return design.stickers().stream().map(RobeDesign.Placed::sticker).filter(FOES::contains).max(Comparator.comparingInt(FOES::indexOf)).orElse(null);
    }

    /** Cómo se llama el enemigo de esa pegatina. */
    public static Component foe(Sticker s) {
        if (s == Sticker.CORAZON) return Component.translatable("entity.myhunterxh.carmesi_corazon");
        BossDef boss = Bosses.byId(s.id());
        return boss != null ? boss.type().get().getDescription() : Component.translatable("calamity.myhunterxh." + s.id());
    }

    private static void clothes(ServerPlayer p, Hollow home) {
        INenCapability cap = cap(p);
        Tale t = tale(p, home);
        if (!t.is(Beat.TALK)) return;
        if (!cap.robe().isWorn()) {
            Tales.say(p, home, q -> Villages.settle(home), "robe.none");
            return;
        }
        t.go(Beat.STONE, 0);
        Tales.share(p);
        Sticker best = hardest(cap.robe().design());
        List<Component> lines = new ArrayList<>();
        if (best == null) lines.add(Tales.tr(home.id() + ".robe.bare"));
        else {
            lines.add(Tales.tr(home.id() + ".robe.seen.1", foe(best)));
            for (int i = 2; i <= 3; i++) lines.add(Tales.tr(home.id() + ".robe.seen." + i));
        }
        StoryDialogue.speak(p, lines, q -> {
            Births.teach(q);
            q.sendSystemMessage(Tales.tr("stone"));
            Villages.settle(home);
        });
    }

    // ── La piedra, y después ──────────────────────────────────────────────────

    private static boolean isGiftReady(ServerPlayer p, Tale t) { return t.is(Beat.CHIEF) && Tales.day(p) - t.gift() >= NenConfig.COMMON.taleGift.get(); }

    /** Lo que se puede hacer con quien manda cuando ya no hay nada que aclarar: pelear, preguntar lo que quede y recoger lo que guardan. */
    private static void stone(ServerPlayer p, Hollow home) {
        boolean told = isTold(p, home);
        Tale t = tale(p, home);
        if (told && t.is(Beat.STONE) && cap(p).village().isChief(home)) { // ya había ganado el torneo antes de que se fiaran
            crown(p, home);
            return;
        }
        Component no = Tourney.refusal(p, home);
        Round next = cap(p).village().next(home);
        if (told && t.is(Beat.CHIEF) && !Tales.carries(p, ModItems.RAVEN_MEDALLION.get())) {
            Tales.provide(p, ModItems.RAVEN_MEDALLION.get());
            p.displayClientMessage(Tales.tr("medal.again"), true);
        }
        List<StoryChoices.Option> out = new ArrayList<>();
        if (no == null && next != null) out.add(new StoryChoices.Option("fight", Tourney.tr("offer.fight"), Tourney.tr("offer.fight.detail")));
        if (told && isGiftReady(p, t)) out.add(new StoryChoices.Option("gift", Tales.tr("gift"), Component.empty()));
        if (told && t.questionsLeft() > 0) out.add(new StoryChoices.Option("ask", Tales.tr("ask.option"), Component.empty()));
        if (out.isEmpty()) {
            p.displayClientMessage(told && t.is(Beat.CHIEF) ? Tales.tr("gift.wait", Tales.days(Math.max(1, NenConfig.COMMON.taleGift.get() - (Tales.day(p) - t.gift())))) : no == null ? Tourney.tr("chief") : no, true);
            return;
        }
        out.add(new StoryChoices.Option("later", Tourney.tr("offer.later"), Component.empty()));
        Component text = next == null ? Tales.tr("chief.offer") : no != null ? no : Tourney.tr("offer", next.ordinal() + 1, Round.values().length, next.label(home));
        question(p, home, text, out, (q, pick) -> {
            switch (pick) {
                case "fight" -> fight(q, home, next);
                case "gift" -> gift(q, home);
                case "ask" -> ask(q, home);
                default -> { }
            }
        });
    }

    /** El último, antes de la primera vez, dice algo. */
    private static void fight(ServerPlayer p, Hollow home, Round next) {
        Tale t = tale(p, home);
        if (next != Round.CLOUD || !isTold(p, home) || t.has(Once.HOST)) {
            Tourney.start(p, home);
            return;
        }
        t.mark(Once.HOST);
        Tales.share(p);
        Tales.say(p, home, q -> Tourney.start(q, home), "host#2");
    }

    // ── El medallón ───────────────────────────────────────────────────────────

    /** Ha ganado el torneo. Lo que gana se guarda ya; lo que se dice, cuando se levante quien ha perdido. */
    public static void crown(ServerPlayer p, Hollow home) {
        Tale t = tale(p, home);
        if (!Tales.has(p, home, Beat.STONE) || t.is(Beat.CHIEF)) return;
        t.go(Beat.CHIEF, 0);
        t.receive(Tales.day(p));
        Tales.provide(p, ModItems.RAVEN_MEDALLION.get());
        Forms.grant(p, Form.of(Villages.race(home)));
        CROWNS.put(p.getUUID(), CALL);
    }

    private static void medal(ServerPlayer p, Hollow home) {
        BlockPos beaten = Villages.at(home, BEATEN.getX(), BEATEN.getY(), BEATEN.getZ()), stone = Villages.at(home, STONE.getX(), STONE.getY(), STONE.getZ());
        Villages.send(home, Kin.HOST, beaten, beaten);
        Villages.send(home, Kin.ELDER, null, stone);
        CastEntity he = Villages.one(home, Kin.HOST);
        if (he != null) {
            he.setPosture(Posture.KNEEL);
            he.face(p.position());
        }
        Tales.say(p, home, q -> pass(q, home), "medal.passes");
        Tales.say(p, home, q -> {
            CastEntity him = Villages.one(home, Kin.HOST);
            if (him != null) him.setPosture(Posture.NONE);
        }, "medal.host.1");
        Tales.say(p, home, q -> {
            q.sendSystemMessage(Tales.tr("chief.now", Villages.label(home)));
            Form form = Form.of(Villages.race(home));
            if (form.hasBody()) q.sendSystemMessage(Tales.tr("chief.form", form.label(), Component.keybind("key.myhunterxh.nen_beast"), Loadout.equipKey()));
            Villages.settle(home);
        }, "medal.host.2", "medal.elder#2");
    }

    /** Algo negro, con alas, pasa de él a la plata, y de la plata a ti. */
    private static void pass(ServerPlayer p, Hollow home) {
        ServerLevel level = p.serverLevel();
        CastEntity he = Villages.one(home, Kin.HOST);
        Vec3 from = he == null ? p.position().add(0, 1, 2) : he.position().add(0, 1.2, 0), to = p.position().add(0, 1.2, 0);
        Vec3 way = to.subtract(from);
        for (int i = 0; i <= 24; i++) {
            double f = i / 24.0, wing = Math.sin(f * Math.PI * 5) * 0.7;
            Vec3 at = from.add(way.scale(f)).add(0, Math.sin(f * Math.PI) * 1.6, 0), side = new Vec3(-way.z, 0, way.x).normalize();
            for (int s = -1; s <= 1; s++) {
                Vec3 x = at.add(side.scale(s * (0.5 + Math.abs(wing)))).add(0, s == 0 ? 0 : wing * 0.5, 0);
                level.sendParticles(Dust.of(FEATHERS, 2), x.x, x.y, x.z, 3, 0.08, 0.08, 0.08, 0);
            }
        }
        level.sendParticles(ParticleTypes.SQUID_INK, to.x, to.y, to.z, 30, 0.3, 0.6, 0.3, 0.04);
        level.playSound(null, p.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.2F, 0.6F);
        level.playSound(null, p.blockPosition(), SoundEvents.PARROT_FLY, SoundSource.PLAYERS, 1, 0.5F);
    }

    // ── Mandar en ella ────────────────────────────────────────────────────────

    /** Lo que le guardaban: lo que pide una de las piezas de su raza, de buena nota. Y, de paso, una cosa que decidir. */
    private static void gift(ServerPlayer p, Hollow home) {
        Tale t = tale(p, home);
        if (!isGiftReady(p, t)) return;
        t.receive(Tales.day(p));
        List<Piece> any = Piece.of(cap(p).race().race());
        if (!any.isEmpty()) {
            ItemStack what = Pieces.sample(any.get(p.getRandom().nextInt(any.size())), Grade.values()[NenConfig.COMMON.taleGiftGrade.get()]);
            p.sendSystemMessage(Tales.tr("gift.got", what.getCount(), what.getHoverName()));
            Pouch.give(p, what);
        }
        Tales.share(p);
        if (!t.has(Once.FREED)) question(p, home, "out", List.of(option(home, "yes", "out.yes"), option(home, "no", "out.no")), (q, pick) -> {
            if (!pick.equals("yes")) return;
            tale(q, home).mark(Once.FREED);
            Tales.share(q);
            q.sendSystemMessage(Tales.tr("out.freed"));
        });
    }

    /** ¿Se ha ido ya a ver mundo, para todos los que la verían? */
    public static boolean hasLeft(ServerLevel level, Hollow home) {
        List<ServerPlayer> near = level.players().stream().filter(p -> home.from(p.getX(), p.getZ()) < Hollow.REACH).toList();
        return !near.isEmpty() && near.stream().allMatch(p -> tale(p, home).has(Once.JOINED));
    }

    /** Quien guardaba la puerta se apunta a su clan en cuanto haya sitio. Si no tiene clan, espera. */
    private static void join(ServerPlayer p, Tale t) {
        Clan clan = Clans.of(p.server).owned(p);
        if (clan == null || clan.banner == null || Recruiting.noRoom(clan) != null) return;
        Recruiting.welcome(clan, Wanderer.figure(p.getUUID()));
        t.mark(Once.JOINED);
        p.sendSystemMessage(Tales.tr("out.joined", Wanderer.NAME));
        Tales.share(p);
    }

    static void forget(ServerPlayer p) {
        WALKS.remove(p.getUUID());
        CROWNS.remove(p.getUUID());
    }

    static void forgetAll() {
        WALKS.clear();
        CROWNS.clear();
    }
}
