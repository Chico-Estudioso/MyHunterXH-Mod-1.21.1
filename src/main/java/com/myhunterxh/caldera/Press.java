package com.myhunterxh.caldera;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.company.Clans;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.PartKind;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.items.BloodVialItem;
import com.myhunterxh.items.HuntGrade;
import com.myhunterxh.items.HuntPartItem;
import com.myhunterxh.network.OpenPressPacket;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.race.Blood;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.FleshItem;
import com.myhunterxh.race.piece.Need;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * La Prensa: varias piezas iguales de la misma nota se convierten en una de la nota siguiente, hasta la S. La SS solo se consigue cazando bien. Vale
 * lo que se saca de cazar (partes, sangre y carne); el agua no, que se mejora yendo a un sitio mejor. Tiene un tope al día por persona.
 */
public final class Press {

    /** A cuántos bloques hay que estar para usarla. */
    private static final int NEAR = 6;
    /** Lo mejor que sale de aquí. */
    private static final Grade BEST = Grade.S;

    /** Lo que se puede prensar junto. {@code sample}: la de la presa más floja, que es de quien será la que salga. */
    public record Pile(String id, ItemStack sample, Grade grade, int count) {
        public Grade next() { return Grade.values()[grade.ordinal() + 1]; }

        public boolean isEnough() { return count >= NenConfig.COMMON.pressEach.get(); }

        /** Lo que saldría. */
        public ItemStack better() {
            ItemStack out = sample.copyWithCount(1);
            HuntGrade.set(out, next());
            return out;
        }

        /** Cómo se llama, sin decir de quién era cada una: se pueden mezclar. */
        public Component label() {
            Flesh blood = Blood.of(sample);
            if (blood != null) return new Need.Blood(blood).label();
            MutableComponent name = Component.translatable(sample.getItem().getDescriptionId());
            return isStrong(sample) ? name.append(" · ").append(tr("strong")) : name;
        }
    }

    private Press() {}

    public static Component tr(String key, Object... args) { return Component.translatable("press.myhunterxh." + key, args); }

    // ── Qué se puede prensar ──────────────────────────────────────────────────

    private static boolean isStrong(ItemStack stack) { return stack.getItem() instanceof HuntPartItem && Need.Part.isStrong(stack); }

    /** Lo fuerte que era la presa. Con lo que no es de una, da igual. */
    private static int levelOf(ItemStack stack) {
        Prey prey = PreyBook.byId(HuntPartItem.preyOf(stack));
        return prey == null ? 0 : prey.level();
    }

    /** A qué montón va eso, o "" si no se prensa. Las de presa fuerte van aparte: hay piezas que solo se hacen con ellas. */
    public static String pileOf(ItemStack stack) {
        Grade grade = HuntGrade.of(stack);
        if (grade == null || grade.atLeast(BEST)) return "";
        Flesh blood = Blood.of(stack);
        // Una insignia no es una pieza: se entrega a quien la quiera.
        if (blood == null && !(stack.getItem() instanceof HuntPartItem part && part.kind() != PartKind.BADGE) && !(stack.getItem() instanceof FleshItem)) return "";
        String kind = blood != null ? blood.name() : isStrong(stack) ? "strong" : "";
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath() + ":" + kind + ":" + grade.name();
    }

    /** Lo que lleva encima: primero lo que ya llega, y dentro de eso lo de mejor nota. */
    public static List<Pile> piles(Player p) {
        Map<String, Pile> all = new LinkedHashMap<>();
        for (ItemStack s : Pouch.all(p)) {
            String id = pileOf(s);
            if (!id.isEmpty()) all.merge(id, new Pile(id, s.copyWithCount(1), HuntGrade.of(s), s.getCount()), (a, b) -> new Pile(id, levelOf(b.sample) < levelOf(a.sample) ? b.sample : a.sample, a.grade, a.count + b.count));
        }
        List<Pile> out = new ArrayList<>(all.values());
        out.sort(Comparator.comparing((Pile a) -> !a.isEnough()).thenComparing(a -> -a.grade.ordinal()).thenComparing(Pile::id));
        return out;
    }

    private static @Nullable Pile pile(Player p, String id) {
        for (Pile pile : piles(p)) if (pile.id.equals(id)) return pile;
        return null;
    }

    // ── Usarla ────────────────────────────────────────────────────────────────

    public static void open(ServerPlayer p) { answer(p, false); }

    /** Al tocar esa: en un pueblo ocupado o a oscuras no se puede. */
    public static void open(ServerPlayer p, BlockPos at) {
        Component no = Towns.pressRefusal(p.serverLevel(), at);
        if (no == null) open(p);
        else p.displayClientMessage(no, true);
    }

    private static void answer(ServerPlayer p, boolean worked) {
        PressLog log = PressLog.of(p.server);
        PacketDistributor.sendToPlayer(p, new OpenPressPacket(log.left(p), log.extra(p), cost(p, near(p)), worked));
    }

    /** El carbón que pide esa. Las de los clanes, cuanto mejores, menos; lo que dan al día es lo mismo en todas. */
    public static int cost(ServerPlayer p, @Nullable BlockPos at) {
        int level = at == null || p.level().dimension() != Level.OVERWORLD ? 0 : Clans.of(p.server).pressAt(at);
        return Math.max(1, NenConfig.COMMON.pressCoal.get() - Math.max(0, level - 1) * NenConfig.COMMON.pressSave.get());
    }

    /** Lo que pide la pantalla: un montón, o echarle carbón si no dice ninguno. */
    public static void act(ServerPlayer p, String pile) { answer(p, pile.isEmpty() ? coal(p) : press(p, pile)); }

    /** Prensa ese montón. False si no se puede. */
    public static boolean press(ServerPlayer p, String id) {
        Pile pile = pile(p, id);
        PressLog log = PressLog.of(p.server);
        BlockPos at = near(p);
        if (at == null || pile == null || !pile.isEnough() || log.left(p) <= 0) return false;
        int each = NenConfig.COMMON.pressEach.get();
        Pouch.spend(p, s -> pileOf(s).equals(id), each);
        Pouch.give(p, pile.better());
        // Los viales que sobran vuelven vacíos.
        if (pile.sample.getItem() instanceof BloodVialItem) Pouch.give(p, new ItemStack(ModItems.CRYSTAL_VIAL.get(), each - 1));
        log.use(p);
        p.level().playSound(null, at, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.7F, 0.7F);
        p.serverLevel().sendParticles(ParticleTypes.LAVA, at.getX() + 0.5, at.getY() + 0.9, at.getZ() + 0.5, 8, 0.25, 0.05, 0.25, 0);
        p.serverLevel().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 4, 0.3, 0.1, 0.3, 0.01);
        return true;
    }

    /** Le echa carbón para que hoy dé una vez más. */
    public static boolean coal(ServerPlayer p) {
        PressLog log = PressLog.of(p.server);
        BlockPos at = near(p);
        int cost = cost(p, at);
        if (at == null || log.extra(p) <= 0 || coalOf(p) < cost) return false;
        Pouch.spend(p, s -> s.is(ItemTags.COALS), cost);
        log.stoke(p);
        p.level().playSound(null, at, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.5F, 0.6F);
        p.serverLevel().sendParticles(ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, 16, 0.3, 0.2, 0.3, 0.02);
        return true;
    }

    /** Para probarla: de todo un poco, y como si hoy no la hubiera tocado. */
    public static void stock(ServerPlayer p) {
        PressLog.of(p.server).forget(p);
        Pouch.give(p, HuntPartItem.create(PartKind.FANG, "minecraft:wolf", Grade.B, 7));
        Pouch.give(p, HuntPartItem.create(PartKind.HIDE, "minecraft:wolf", Grade.C, 3));
        Pouch.give(p, HuntPartItem.create(PartKind.HIDE, "minecraft:ravager", Grade.A, 3));
        Pouch.give(p, new Need.Blood(Flesh.PERSON).sample(Grade.B).copyWithCount(4));
        Pouch.give(p, new Need.Meat(Flesh.NEN).sample(Grade.D).copyWithCount(2));
        Pouch.give(p, new ItemStack(net.minecraft.world.item.Items.COAL, 40));
    }

    public static int coalOf(Player p) { return Pouch.count(p, s -> s.is(ItemTags.COALS)); }

    /** La que tiene al lado, o null. */
    private static @Nullable BlockPos near(ServerPlayer p) {
        return BlockPos.findClosestMatch(p.blockPosition(), NEAR, NEAR, at -> p.level().getBlockState(at).is(ModBlocks.CALDERA_PRESS.get()))
                .filter(at -> Towns.pressRefusal(p.serverLevel(), at) == null).orElse(null);
    }
}
