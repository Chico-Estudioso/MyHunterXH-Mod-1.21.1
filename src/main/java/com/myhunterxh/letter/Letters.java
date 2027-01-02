package com.myhunterxh.letter;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.hunt.game.Recording;
import com.myhunterxh.letter.Glyph.Surface;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.InHandler;
import com.myhunterxh.nen.system.NenCombat;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.network.LetterResultPacket;
import com.myhunterxh.network.OpenLetterPacket;
import com.myhunterxh.story.Tutorial;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Las letras de Nen: cuánto cuesta escribir una, con qué nota sale y qué se aprende. El cliente manda el trazo; la nota la pone el servidor repitiéndolo
 * ({@link TraceGame}). Lo que hace cada una está en {@link LetterStrike}, {@link Traps}, {@link Sealing} y {@link Written}.
 */
public final class Letters {

    /** Lo que alguien tiene delante: dónde escribiría en el suelo, si va escondido con In y desde cuándo. */
    private record Desk(@Nullable BlockPos ground, boolean hidden, long since) {
        Desk again() { return new Desk(ground, hidden, Util.getMillis()); }
    }

    /** Lo que se perdona entre el reloj de quien escribe y el del servidor, en milisegundos. */
    private static final int SLACK = 250;

    private static final Map<UUID, Desk> DESKS = new HashMap<>();

    private Letters() {}

    static NenConfig cfg() { return NenConfig.COMMON; }

    static void forget(Player p) { DESKS.remove(p.getUUID()); }

    // ── La nota ───────────────────────────────────────────────────────────────

    /** Qué parte de su efecto hace una letra con esa nota: lo mínimo con la que justo vale, y entero con un cien. */
    public static float quality(int note) {
        float learn = cfg().letterLearn.get(), least = cfg().letterLeast.get().floatValue();
        return least + (1 - least) * Math.clamp((note - learn) / Math.max(1, 100 - learn), 0.0F, 1.0F);
    }

    /** La nota con la que sale una copia: algo menos que la mejor, y nunca tan mala que no valga. */
    public static int copyNote(int best) { return Math.max(cfg().letterLearn.get(), (int) Math.round(best * cfg().letterCopyPart.get())); }

    /** Lo que se tarda en copiarla. */
    public static int copyTicks(Glyph g) { return g.isScroll() ? cfg().letterCopyScrollTicks.get() : cfg().letterCopyTicks.get(); }

    // ── Lo que cuesta ─────────────────────────────────────────────────────────

    public static int paper(Glyph g) { return g.isScroll() ? cfg().letterScrollPaper.get() : cfg().letterPaper.get(); }

    /** El aura de escribirla. En un pergamino de técnica, lo que cueste ese Hatsu. */
    public static float aura(INenCapability cap, Glyph g, @Nullable HatsuTechnique tech) {
        if (g == Glyph.ART) return tech == null ? 0 : tech.usualCost(cap);
        return (g == Glyph.STORE ? cfg().letterStoreAura : cfg().letterAura).get().floatValue();
    }

    public static int papers(Player p) { return p.hasInfiniteMaterials() ? 999 : p.getInventory().countItem(Items.PAPER); }

    /** Una de cada, con un cien: para el inventario creativo y las órdenes. */
    public static List<ItemStack> samples() {
        List<ItemStack> out = new ArrayList<>();
        for (Glyph g : Glyph.values()) if (g.fits(Surface.WEAPON)) out.add(new Ink(g, 100, 0).write(new ItemStack(ModItems.LETTER_TALISMAN.get())));
        out.add(new Ink(Glyph.STORE, 100, 0).write(new ItemStack(ModItems.STORAGE_SCROLL.get())));
        out.add(Written.scroll("nen_ball", 100, 1, "Razor"));
        return out;
    }

    // ── Escribir ──────────────────────────────────────────────────────────────

    /** Abre la pantalla. {@code ground}, el hueco encima del bloque que mira, o null. Con el In preparado, lo que se escriba en el suelo sale escondido. */
    public static void open(ServerPlayer p, @Nullable BlockPos ground) {
        INenCapability cap = NenCapabilityProvider.get(p);
        BlockPos at = ground != null && Traps.fits(p.serverLevel(), ground) ? ground.immutable() : null;
        boolean hidden = at != null && InHandler.isReady(cap);
        DESKS.put(p.getUUID(), new Desk(at, hidden, Util.getMillis()));
        PacketDistributor.sendToPlayer(p, new OpenLetterPacket(at != null, hidden));
    }

    /** Lo que llega de la pantalla. {@code samples}, el trazo; vacío, una copia. */
    public static void write(ServerPlayer p, String glyph, int surface, String technique, int[] samples) {
        Desk desk = DESKS.get(p.getUUID());
        Glyph g = Glyph.byId(glyph);
        if (desk == null || g == null) return;
        long took = Util.getMillis() - desk.since + SLACK;
        DESKS.put(p.getUUID(), desk.again());
        boolean copies = samples.length == 0;
        if (took < (copies ? copyTicks(g) * 50L : Math.round(samples.length * Recording.STEP * 1000))) return; // ni le ha dado tiempo a hacerla
        int note = copies ? copyNote(NenCapabilityProvider.get(p).letters().best(g)) : Recording.replay(new TraceGame(g), samples);
        LetterResultPacket result = write(p, g, Surface.of(surface), technique, note, copies, desk.ground, desk.hidden);
        if (result.written() && Surface.of(surface) == Surface.GROUND) DESKS.put(p.getUUID(), new Desk(desk.ground, false, Util.getMillis())); // el In preparado vale para una
        PacketDistributor.sendToPlayer(p, result);
    }

    /** Lo escribe, si puede. Lo que se pregunta aquí lo enseña también la pantalla, antes de empezar. */
    public static LetterResultPacket write(ServerPlayer p, Glyph g, Surface where, String technique, int note, boolean copies, @Nullable BlockPos ground, boolean hidden) {
        INenCapability cap = NenCapabilityProvider.get(p);
        HatsuTechnique tech = g == Glyph.ART ? Written.writable(technique) : null;
        boolean fits = ground != null && ground.closerToCenterThan(p.position(), 8) && Traps.fits(p.serverLevel(), ground);
        String why = whyNot(p, cap, g, where, tech, copies, fits, hidden);
        if (why != null) return LetterResultPacket.failed(g, why);

        LetterState mine = cap.letters();
        boolean first = !mine.knows(g), good = note >= cfg().letterLearn.get();
        if (!p.hasInfiniteMaterials()) p.getInventory().clearOrCountMatchingItems(s -> s.is(Items.PAPER), paper(g), p.inventoryMenu.getCraftSlots());
        if (!good) {
            p.level().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 0.6F);
            return new LetterResultPacket(g.id, note, mine.best(g), false, false, false, "");
        }
        boolean improved = !copies && mine.record(g, note);
        float cost = aura(cap, g, tech);
        Stances.wake(p, cap);
        cap.consumeAura(cost, false);
        if (tech != null) HatsuTechnique.applyCooldown(cap, tech);
        switch (where) {
            case GROUND -> {
                Traps.of(p.server).put(p, cap, ground, g, note, hidden);
                if (hidden) InHandler.spent(p, cap, cost);
            }
            case WEAPON -> give(p, new Ink(g, note, 0).write(new ItemStack(ModItems.LETTER_TALISMAN.get())));
            case SCROLL -> give(p, tech != null ? Written.scroll(p, cap, tech, note) : new Ink(g, note, 0).write(new ItemStack(ModItems.STORAGE_SCROLL.get())));
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.INK_SAC_USE, SoundSource.PLAYERS, 0.9F, first ? 1.3F : 1.0F);
        NenCapabilityProvider.sync(p);
        if (first) Tutorial.once(p, "letter", "tutorial.myhunterxh.letter");
        return new LetterResultPacket(g.id, note, mine.best(g), true, first, improved, "");
    }

    /** Por qué no puede escribirla ahora, con la clave de su texto, o null. Lo preguntan igual el servidor y la pantalla. {@code ground}, si tiene un suelo delante. */
    public static @Nullable String whyNot(Player p, INenCapability cap, Glyph g, Surface where, @Nullable HatsuTechnique tech, boolean copies, boolean ground, boolean hidden) {
        if (!cap.isNenUnlocked()) return "no_nen";
        if (Clashes.holds(p) || !holdsBrush(p)) return "no_brush";
        if (!g.fits(where) || copies && !cap.letters().knows(g)) return "unknown";
        if (NenCombat.isLockedOut(cap)) return "no_aura";
        if (where == Surface.GROUND && !ground) return "no_ground";
        if (g == Glyph.ART) {
            String no = tech == null ? "no_technique" : Written.whyNot(cap, tech);
            if (no != null) return no;
        }
        if (papers(p) < paper(g)) return "no_paper";
        return cap.getCurrentAura() < aura(cap, g, tech) * (hidden && where == Surface.GROUND ? InHandler.costMult(cap) : 1) ? "no_aura" : null;
    }

    private static boolean holdsBrush(Player p) { return p.getMainHandItem().is(ModItems.NEN_BRUSH.get()) || p.getOffhandItem().is(ModItems.NEN_BRUSH.get()); }

    /** A la mochila, o al suelo si no cabe. */
    static void give(ServerPlayer p, ItemStack made) { if (!p.getInventory().add(made)) p.drop(made, false); }

    // ── Para probarlas ────────────────────────────────────────────────────────

    /** Lo de {@code /hxh letra}: el pincel; todas sabidas y una de cada; ninguna; o una trampa donde mira. False si no es nada de eso. */
    public static boolean demo(ServerPlayer p, String how) {
        INenCapability cap = NenCapabilityProvider.get(p);
        switch (how) {
            case "" -> {
                give(p, new ItemStack(ModItems.NEN_BRUSH.get()));
                give(p, new ItemStack(Items.PAPER, 32));
            }
            case "todas" -> {
                for (Glyph g : Glyph.values()) cap.letters().record(g, 100);
                samples().forEach(made -> give(p, made));
            }
            case "olvidar" -> {
                cap.letters().forget();
                Traps.of(p.server).clear(p.getUUID());
            }
            case "trampa", "escondida" -> {
                BlockPos at = BlockPos.containing(Aim.ground(p, 12).add(0, 0.1, 0));
                if (!Traps.fits(p.serverLevel(), at)) return false;
                Traps.of(p.server).put(p, cap, at, Glyph.BURST, 100, how.equals("escondida"));
            }
            default -> { return false; }
        }
        NenCapabilityProvider.sync(p);
        return true;
    }
}
