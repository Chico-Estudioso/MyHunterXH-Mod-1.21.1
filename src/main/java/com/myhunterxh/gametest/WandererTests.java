package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Blades;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.happening.Wanderer;
import com.myhunterxh.nen.HunterRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Quien vaga sin poder soltar el Arma con voluntad: la pelea jugada dos veces, sin saber cómo se le gana y sabiéndolo, y que la espada sea una para cada uno. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WandererTests {

    private static final String FLOOR = "test_floor";
    private static final int FAR = -124_000, LONG = 12_000, LEVEL = 45;

    private WandererTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Se le puede ganar pegándole sin más; dejando que la espada se lance y se clave, cuesta bastante menos. Ni muere nadie ni salen dos espadas. */
    @GameTest(template = FLOOR, batch = "errante_pelea", timeoutTicks = LONG)
    public static void theSwordDoesTheFighting(GameTestHelper helper) { new Bout(helper).run(); }

    /** Sale desde su nivel y a quien no la tenga. Si se pierde se puede volver a ganar, y la de antes se queda en una espada corriente. */
    @GameTest(template = FLOOR, batch = "errante_espada")
    public static void thereIsOneForEach(GameTestHelper helper) {
        int from = NenConfig.COMMON.happenWandererLevel.get();
        ServerPlayer young = HappeningTests.join(helper, from - 1), p = HappeningTests.join(helper, from), other = HappeningTests.join(helper, from);
        check(helper, !mayMeet(young) && mayMeet(p), "No sale desde el nivel " + from);

        Blades blades = Blades.of(p.server);
        List<ServerPlayer> both = List.of(p, other);
        check(helper, other.getUUID().equals(choose(both, other, blades)), "No elige a quien le ha ganado");
        ItemStack first = give(other, blades.forge(other));
        check(helper, count(other) == 1 && p.getUUID().equals(choose(both, other, blades)), "Elige a quien ya tiene la suya");
        ItemStack old = give(p, blades.forge(p));
        check(helper, choose(both, p, blades) == null, "Hay más de una para cada uno");
        check(helper, !mayMeet(p), "Vuelve a salir a quien la lleva encima");

        // Se le pierde: durante unos días no sale nadie, y después sí.
        old.set(DataComponents.CUSTOM_NAME, Component.literal("vieja"));
        ItemStack kept = old.copy();
        old.setCount(0);
        check(helper, count(p) == 0 && !mayMeet(p), "Sale otra nada más soltarla");
        double days = NenConfig.COMMON.happenWandererLost.get();
        NenConfig.COMMON.happenWandererLost.set(0.0);
        boolean again = mayMeet(p), still = mayMeet(other);
        NenConfig.COMMON.happenWandererLost.set(days);
        check(helper, again, "Quien la pierde se queda sin ella para siempre");
        check(helper, !still, "Sale a quien la lleva encima, aunque haga mucho que no se apunta");

        // La gana otra vez y aparece la de antes: solo vale una, y la vieja no pierde lo que llevara.
        ItemStack mine = give(p, blades.forge(p));
        p.getInventory().setItem(20, kept);
        look(p, kept);
        look(p, mine);
        ItemStack plain = p.getInventory().getItem(20);
        check(helper, plain.is(Items.DIAMOND_SWORD) && plain.getHoverName().getString().equals("vieja") && !plain.has(DataComponents.CUSTOM_DATA), "La vieja se queda en " + plain);
        check(helper, count(p) == 1, "Lleva " + count(p));

        // En manos de otra persona sigue siendo la que era, y así se guarda con el mundo.
        look(other, mine);
        look(p, first);
        check(helper, mine.is(ModItems.WILLFUL_BLADE.get()) && first.is(ModItems.WILLFUL_BLADE.get()), "Prestarla la estropea");
        Blades back = Blades.load(blades.save(new CompoundTag(), p.registryAccess()), p.registryAccess());
        p.getInventory().clearContent();
        check(helper, back.has(p) && !back.has(young), "No se guarda de quién es cada una");

        for (ServerPlayer one : List.of(young, p, other)) p.server.getPlayerList().remove(one);
        helper.succeed();
    }

    private static boolean mayMeet(ServerPlayer p) { return Happenings.pool(p, null).contains(HappeningKind.WANDERER); }
    private static UUID choose(List<ServerPlayer> near, ServerPlayer last, Blades blades) { return Wanderer.choose(near, last.getUUID(), last.position(), blades); }
    private static int count(ServerPlayer p) { return p.getInventory().countItem(ModItems.WILLFUL_BLADE.get()); }

    /** En la primera ranura libre. Devuelve la que se queda en la mochila, que es a la que luego se le pregunta. */
    private static ItemStack give(ServerPlayer p, ItemStack what) {
        int slot = p.getInventory().getFreeSlot();
        p.getInventory().setItem(slot, what);
        return p.getInventory().getItem(slot);
    }

    /** Lo que hace la espada cada segundo en la mochila de alguien. */
    private static void look(ServerPlayer p, ItemStack blade) {
        p.tickCount = 100;
        ModItems.WILLFUL_BLADE.get().inventoryTick(blade, p.level(), p, 0, false);
    }

    /** Las dos peleas, una detrás de otra. */
    private static final class Bout extends Walker {
        boolean knows, fought, open;
        Hand hand;
        int swings, took, opens, first;
        float lost, last;
        /** Cada vez le toca con los números de uno: lo que se compara es lo que se tarda por punto de vida. */
        double life, firstLife;

        Bout(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR), LEVEL, HunterRole.NONE); }

        @Override
        void begin() { start(false); }

        void start(boolean knows) {
            this.knows = knows;
            ticks = swings = took = opens = 0;
            lost = 0;
            fought = open = false;
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
            last = p.getHealth();
            cap().setCurrentAura(cap().getMaxAura());
            if (hand != null) hand.end();
            hand = Hand.aiming(p); // lo que se compara es la regla, y no a cuántos pilla un Hatsu
            stand(0, 14);
            Happenings.open(p, HappeningKind.WANDERER, at, true);
        }

        @Override
        void tick() {
            if (p.getHealth() < last - 0.1F) {
                lost += last - p.getHealth();
                took++;
            }
            p.setHealth(p.getMaxHealth());
            last = p.getHealth();
            if (!(Happenings.of(p) instanceof Wanderer it)) {
                helper.fail("Se acaba sin que gane nadie");
                return;
            }
            CastEntity foe = it.who();
            check(ticks < LONG / 2 - 200, (knows ? "Sabiendo" : "Sin saber") + " no se acaba nunca: " + swings + " golpes y " + hand.casts + " Hatsus, " + it.phase() + (foe == null ? "" : ", con " + foe.getHealth() + " de " + foe.getMaxHealth()));
            if (foe == null) return;
            if (it.isSettled()) {
                over(foe);
                return;
            }
            if (!it.isFighting()) { // aún pasea
                step(foe.position(), 7, WALK);
                return;
            }
            if (it.phase().equals("warns")) return;
            if (!fought) {
                fought = true;
                ticks = 0; // lo que se habla no cuenta
                life = foe.getMaxHealth();
            }
            boolean now = it.phase().equals("open");
            if (now && !open) opens++;
            open = now;
            fight(it, foe);
        }

        void fight(Wanderer it, CastEntity foe) {
            if (it.field().isDanger(p.position(), REACT)) {
                step(way(it.field()), 0);
                return;
            }
            if (knows && !open) { // se separa, y espera a que se lance
                Vec3 off = p.position().subtract(foe.position()).multiply(1, 0, 1);
                Vec3 to = foe.position().add((off.length() < 0.1 ? new Vec3(1, 0, 0) : off.normalize()).scale(7));
                if (off.length() < 6.5) close(it.field(), to, 0);
                return;
            }
            close(it.field(), foe.position(), 2);
            if (hand.play(foe)) swings++;
        }

        void over(CastEntity foe) {
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "SUCESO wanderer nivel %d %s: %d s contra %d de vida, %d golpes y %d Hatsus, se clava %d veces, le dan %d y le quitan %.1f vidas", LEVEL, knows ? "sabiendo" : "sin saber",
                    ticks / 20, Math.round(life), swings, hand.casts, opens, took, lost / p.getMaxHealth()));
            check(foe.isAlive() && foe.getMainHandItem().isEmpty(), "Quien la llevaba muere, o no la suelta");
            hit(foe, 10_000);
            check(foe.isAlive() && foe.getHealth() >= 1, "Después de ganarle se le puede rematar");
            check(count(p) == 1, "Tras ganar lleva " + count(p) + " espadas");
            check(!mayMeet(p), "Le vuelve a salir a quien ya la tiene");
            Happenings.drop(p);
            if (!knows) {
                first = ticks;
                firstLife = life;
                start(true);
                return;
            }
            check(first / firstLife > ticks / life * 1.3, "Saber cómo se le gana casi no ayuda: " + first / 20 + " s sin saber, contra " + Math.round(firstLife) + " de vida, y " + ticks / 20 + " sabiendo, contra " + Math.round(life));
            check(took <= 2, "Quien se aparta a tiempo recibe " + took + " golpes");
            check(ticks > 10 * 20 && ticks < 120 * 20, "Sabiendo dura " + ticks / 20 + " s");
            hand.end();
            finish();
        }
    }
}
