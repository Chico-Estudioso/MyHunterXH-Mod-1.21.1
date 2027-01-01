package com.myhunterxh.letter;

import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.expedition.Vow;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.HatsuCastMode;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.InHandler;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.system.NenCombat;
import com.myhunterxh.nen.technique.Stances;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * El pergamino de técnica: un Hatsu ya pagado, que lanza quien lo abre, de un toque y sin cargar. Sale con la fuerza de quien lo escribió y según su nota. Una
 * recarga común a todos los pergaminos hace que no se puedan lanzar seguidos.
 */
public final class Written {

    /** La recarga de todos, entre las del jugador: se guarda y pasa la muerte. */
    public static final String REST = "letter_scroll";

    private Written() {}

    // ── Cuáles valen ──────────────────────────────────────────────────────────

    /** Esa técnica, si se puede escribir, o null. Fuera las de nacimiento, las del Creador, las que no se copian, las que se mantienen y las que lo digan en su ficha. */
    public static @Nullable HatsuTechnique writable(String id) {
        HatsuTechnique tech = HatsuRegistry.get(id);
        return tech != null && tech.hasType() && tech.isCopyable() && tech.castMode() != HatsuCastMode.CHANNELED && HatsuSheets.get(id) instanceof HatsuSheets.Sheet sheet && sheet.isWritable() ? tech : null;
    }

    /** Por qué no la puede escribir ahora, con la clave de su texto, o null. */
    static @Nullable String whyNot(INenCapability cap, HatsuTechnique tech) {
        if (!cap.hasLearnedHatsu(tech.id()) || Vow.sleeps(cap, tech)) return "no_technique";
        return cap.getHatsuCooldown(tech.id()) > 0 ? "resting" : null;
    }

    // ── Lo que lleva escrito ──────────────────────────────────────────────────

    /** {@code by}, quién lo escribió; {@code power}, lo que multiplica su daño; {@code full}, si está por lanzar. */
    public record Spell(String technique, int note, float power, String by, boolean full) {

        public static @Nullable Spell on(ItemStack stack) {
            CompoundTag tag = Ink.tag(stack);
            return tag.contains("tech") ? new Spell(tag.getString("tech"), tag.getInt("note"), tag.getFloat("power"), tag.getString("by"), tag.getBoolean("full")) : null;
        }

        private ItemStack write(ItemStack stack) {
            new Ink(Glyph.ART, note, 0).write(stack);
            CompoundTag tag = Ink.tag(stack);
            tag.putString("tech", technique);
            tag.putFloat("power", power);
            tag.putString("by", by);
            tag.putBoolean("full", full);
            Ink.write(stack, tag);
            return stack;
        }

        private boolean isPerfect() { return new Ink(Glyph.ART, note, 0).isPerfect(); }
    }

    private static float power(INenCapability cap, HatsuTechnique tech, int note) { return HatsuTechnique.powerOf(cap, tech) * Letters.quality(note); }

    static ItemStack scroll(ServerPlayer p, INenCapability cap, HatsuTechnique tech, int note) {
        return scroll(tech.id(), note, power(cap, tech, note), p.getGameProfile().getName());
    }

    /** Uno ya escrito, sin que nadie lo pague: para el inventario creativo, las órdenes y las pruebas. */
    public static ItemStack scroll(String technique, int note, float power, String by) { return new Spell(technique, note, power, by, true).write(new ItemStack(ModItems.ART_SCROLL.get())); }

    // ── Abrirlo ───────────────────────────────────────────────────────────────

    /** Lo lanza o, si está vacío, lo recarga quien sepa esa técnica. True si ha hecho algo. */
    public static boolean use(ServerPlayer p, ItemStack scroll) {
        Spell spell = Spell.on(scroll);
        HatsuTechnique tech = spell == null ? null : writable(spell.technique);
        INenCapability cap = NenCapabilityProvider.get(p);
        if (tech == null) return say(p, "faded");
        if (!cap.isNenUnlocked()) return say(p, "no_nen");
        if (Clashes.holds(p)) return false;
        return spell.full ? cast(p, cap, scroll, spell, tech) : refill(p, cap, scroll, spell, tech);
    }

    private static boolean cast(ServerPlayer p, INenCapability cap, ItemStack scroll, Spell spell, HatsuTechnique tech) {
        if (!tech.rank().canTrain(cap.getHunterRank())) return say(p, "rank", tech.rank().getMinHunterRank().getDisplayName());
        if (Vow.sleeps(cap, tech)) {
            p.displayClientMessage(Vow.why(cap, tech), true);
            return false;
        }
        if (NenCombat.isLockedOut(cap)) return say(p, "no_aura");
        if (cap.getHatsuCooldown(REST) > 0) return say(p, "scroll_rest", (cap.getHatsuCooldown(REST) + 19) / 20);

        Stances.wake(p, cap);
        boolean done, hidden = InHandler.hides(p, cap, tech, 0);
        Minds.launching(p, tech.id(), hidden);
        HatsuTechnique.beginCast(spell.power, tech.id());
        HatsuTechnique.beginPrimeCheck(false);
        try {
            done = Unseen.during(hidden ? p : null, () -> tech.execute(p, cap));
        } finally {
            HatsuTechnique.endCast();
        }
        HatsuTechnique.consumePrimed(); // ninguna de las que se escriben pide un segundo toque: lo mira LetterTests
        if (!done) return false; // no había a quién: ni se gasta ni recarga
        if (hidden) InHandler.spent(p, cap, tech);
        int rest = Math.max(Letters.cfg().letterScrollRest.get(), tech.cooldownTicks());
        cap.setHatsuCooldown(REST, rest);
        p.getCooldowns().addCooldown(scroll.getItem(), rest);
        if (spell.isPerfect()) new Spell(spell.technique, spell.note, spell.power, spell.by, false).write(scroll);
        else scroll.shrink(1);
        NenCapabilityProvider.sync(p);
        Unseen.by(hidden ? p : null, () -> {
            CastAnim.release(p, tech, false);
            CastAnim.voice(p, tech);
        });
        return true;
    }

    /** Vuelve a pagarlo quien sepa la técnica, con su aura y su recarga. La nota es la misma; la fuerza, la suya de ahora. */
    private static boolean refill(ServerPlayer p, INenCapability cap, ItemStack scroll, Spell spell, HatsuTechnique tech) {
        String why = whyNot(cap, tech);
        if (why == null && (NenCombat.isLockedOut(cap) || cap.getCurrentAura() < tech.usualCost(cap))) why = "no_aura";
        if (why != null) return say(p, why);
        Stances.wake(p, cap);
        cap.consumeAura(tech.usualCost(cap), false);
        HatsuTechnique.applyCooldown(cap, tech);
        new Spell(spell.technique, spell.note, power(cap, tech, spell.note), p.getGameProfile().getName(), true).write(scroll);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.4F);
        say(p, "refilled", Component.translatable(tech.nameKey()));
        NenCapabilityProvider.sync(p);
        return true;
    }

    private static boolean say(ServerPlayer p, String key, Object... args) {
        p.displayClientMessage(Component.translatable("letter.myhunterxh.why." + key, args), true);
        return false;
    }
}
