package com.myhunterxh.mentor;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas.Node;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas.Umbrella;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.EpicUnlockPacket;
import com.myhunterxh.quimera.Essences;
import com.myhunterxh.story.Tutorial;
import com.myhunterxh.weapon.Drill;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lo que hace falta para aprender una técnica. Es el <b>único sitio</b> que lo dice: el servidor lo comprueba y las pantallas lo
 * enseñan con la misma lista.
 */
public final class Learning {

    /** Una cosa que se pide. {@code amount}: la cuenta que se enseña, o "" si solo es sí o no. */
    public record Need(Component what, String amount, boolean met) {
        private static Need of(Component what, int have, int want) {
            return new Need(what, Math.min(have, want) + "/" + want, have >= want);
        }
    }

    private Learning() {}

    private static MutableComponent tr(String key, Object... args) { return Component.translatable("screen.myhunterxh.tree.need." + key, args); }

    private static int gems(MentorRank rank) { return rank == MentorRank.PRINCIPIANTE ? 0 : rank == MentorRank.AVANZADO ? 2 : 3; }

    private static int fragments(MentorRank rank) { return rank == MentorRank.MAESTRO ? 1 : 0; }

    /** Todo lo que pide un nodo. La raíz viene con la rama: solo pide que el instructor la abra. */
    public static List<Need> needs(Player p, INenCapability cap, Umbrella u, Node node) {
        List<Need> out = path(p, cap, u, node);
        HatsuTechnique tech = HatsuRegistry.get(node.techniqueId());
        if (tech == null || node.isRoot()) return out;
        carried(out, p, ModItems.NEN_GEM.get(), gems(tech.rank()));
        carried(out, p, ModItems.STAR_FRAGMENT.get(), fragments(tech.rank()));
        out.add(Need.of(tr("aura"), (int) cap.getCurrentAura(), Math.round(tech.trainingCost())));
        return out;
    }

    /** Lo que solo se consigue jugando: los usos, el vínculo y el rango. Ni lo que se lleva encima ni el aura, que van y vienen. */
    public static List<Need> path(INenCapability cap, Umbrella u, Node node) { return path(null, cap, u, node); }

    private static List<Need> path(@Nullable Player p, INenCapability cap, Umbrella u, Node node) {
        List<Need> out = new ArrayList<>();
        HatsuTechnique tech = HatsuRegistry.get(node.techniqueId());
        Teacher teacher = Teacher.byId(u.mentorId());
        if (tech == null || teacher == null) return out;
        if (!cap.hasUnlockedUmbrella(u.id())) out.add(new Need(tr("branch", teacher.display()), "", false));
        if (cap.getNenType().isOpposite(tech.type())) {
            out.add(Need.of(tr("opposite"), cap.getHunterLevel(), HatsuTechnique.OPPOSITE_TYPE_MIN_LEVEL));
        }
        if (node.isRoot()) return out;
        if (!cap.isHatsuTreeUnlocked()) out.add(new Need(tr("tree"), "", false));
        if (!tech.rank().canTrain(cap.getHunterRank())) out.add(new Need(rank(u, tech), "", false));
        HatsuTechnique before = HatsuRegistry.get(node.parentTechniqueId());
        Component name = before == null ? Component.empty() : Component.translatable(before.nameKey());
        // Un Hatsu copiado también cuenta usos: hay que saberse la anterior de verdad.
        if (!cap.hasLearnedHatsu(node.parentTechniqueId())) out.add(new Need(tr("before", name), "", false));
        else if (p != null && lacksUses(cap, node) && Essences.carriesStatue(p, tech.type(), tech.rank())) out.add(new Need(tr("statue"), "", true));
        else out.add(Need.of(tr("uses", name), cap.getAbilityUsage(node.parentTechniqueId()), uses(node)));
        out.add(Need.of(tr("loyalty"), Bonds.points(cap, teacher), bond(node)));
        return out;
    }

    public static int uses(Node node) { return NenConfig.COMMON.branchUses.get() * node.depth(); }

    public static int bond(Node node) { return NenConfig.COMMON.branchBond.get() * node.depth(); }

    /** Una técnica puede ser más difícil que su rama: se dice, que si no parece un fallo. */
    private static Component rank(Umbrella u, HatsuTechnique tech) {
        String key = tech.rank() == u.rank() ? "rank" : "rank." + tech.rank().name().toLowerCase(Locale.ROOT);
        return tr(key, tech.rank().getMinHunterRank().getDisplayName());
    }

    /** Lo que pedirá una técnica, dicho de corrido y sin mirar por dónde va: para leerla antes de abrir su rama. */
    public static Component summary(Umbrella u, Node node) {
        HatsuTechnique tech = HatsuRegistry.get(node.techniqueId()), before = HatsuRegistry.get(node.parentTechniqueId());
        if (tech == null || before == null) return tr("sum.root");
        MutableComponent out = tr("sum", uses(node), Component.translatable(before.nameKey()), bond(node));
        for (ItemStack each : List.of(new ItemStack(ModItems.NEN_GEM.get(), gems(tech.rank())), new ItemStack(ModItems.STAR_FRAGMENT.get(), fragments(tech.rank())))) {
            if (!each.isEmpty()) out.append(tr("sum.item", each.getCount(), each.getHoverName()));
        }
        return tech.rank() == u.rank() ? out : out.append(" · ").append(rank(u, tech));
    }

    /** ¿Le faltan usos de la técnica anterior? Es lo que ahorra una estatua de esencia. */
    public static boolean lacksUses(INenCapability cap, Node node) { return cap.getAbilityUsage(node.parentTechniqueId()) < uses(node); }

    private static void carried(List<Need> out, Player p, Item item, int count) {
        if (count > 0) out.add(Need.of(new ItemStack(item).getHoverName(), p.getInventory().countItem(item), count));
    }

    public static boolean ready(Player p, INenCapability cap, Umbrella u, Node node) {
        if (cap.hasLearnedHatsu(node.techniqueId())) return false;
        if (node.isRoot() && !cap.hasUnlockedUmbrella(u.id())) return false;
        return needs(p, cap, u, node).stream().allMatch(Need::met);
    }

    /** ¿Puede abrir ya la rama de este instructor? Hay que tenerlo delante. */
    public static boolean canOpen(Player p, INenCapability cap, Teacher t) {
        Umbrella u = t.umbrella();
        return !cap.hasUnlockedUmbrella(u.id()) && Bonds.passed(cap, t) && Bonds.refusal(p, cap, t) == null && !isTooFar(cap, t);
    }

    /** El tipo opuesto al suyo pide mucho nivel. */
    public static boolean isTooFar(INenCapability cap, Teacher t) {
        return cap.getNenType().isOpposite(t.type()) && cap.getHunterLevel() < HatsuTechnique.OPPOSITE_TYPE_MIN_LEVEL;
    }

    /** Abre la rama y enseña su primera técnica. Nobunaga no tiene ninguna: enseña a llevar un arma. */
    public static void open(ServerPlayer p, INenCapability cap, Teacher t) {
        if (!canOpen(p, cap, t)) return;
        Umbrella u = t.umbrella();
        cap.unlockUmbrella(u.id());
        if (!u.isBare()) Loadout.learn(cap, u.rootTechniqueId());
        Bonds.meet(p, cap, t);
        NenCapabilityProvider.sync(p);
        HatsuTechnique first = HatsuRegistry.get(u.rootTechniqueId());
        if (first != null) {
            Loadout.tell(p, cap, first);
            Tutorial.once(p, "first_hatsu", "tutorial.myhunterxh.first_hatsu");
        } else Drill.begin(p);
        PacketDistributor.sendToPlayer(p, new EpicUnlockPacket(u.id(), t.type().getColor()));
    }

    /** Aprende una técnica de una rama abierta. Se puede hacer desde el árbol, sin tener delante a quien la enseña. */
    public static void learn(ServerPlayer p, String umbrellaId, String techniqueId) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Umbrella u = HatsuUmbrellas.byId(umbrellaId);
        HatsuTechnique tech = HatsuRegistry.get(techniqueId);
        if (u == null || tech == null || !cap.isNenUnlocked()) return;
        Node node = u.nodes().stream().filter(n -> n.techniqueId().equals(techniqueId)).findFirst().orElse(null);
        if (node == null || !ready(p, cap, u, node)) return;

        if (!node.isRoot()) {
            take(p, ModItems.NEN_GEM.get(), gems(tech.rank()));
            take(p, ModItems.STAR_FRAGMENT.get(), fragments(tech.rank()));
            if (lacksUses(cap, node)) take(p, Essences.statue(tech.type(), tech.rank()), 1);
            cap.consumeAura(tech.trainingCost(), false);
        }
        Loadout.learn(cap, techniqueId);
        Teacher t = Teacher.byId(u.mentorId());
        if (t != null) Bonds.add(p, cap, t, NenConfig.COMMON.bondBranch.get());
        NenCapabilityProvider.sync(p);
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla("item.totem.use"), SoundSource.PLAYERS, 0.7F, 1.3F);
        Loadout.tell(p, cap, tech);
    }

    private static void take(ServerPlayer p, Item item, int count) {
        if (count > 0) p.getInventory().clearOrCountMatchingItems(s -> s.is(item), count, p.inventoryMenu.getCraftSlots());
    }
}
