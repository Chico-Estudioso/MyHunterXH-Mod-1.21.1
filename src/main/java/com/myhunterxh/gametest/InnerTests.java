package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.gametest.MatterTests.Spot;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.element.Element;
import com.myhunterxh.hatsu.element.Elements;
import com.myhunterxh.hatsu.inner.LifeThread;
import com.myhunterxh.hatsu.inner.Lord;
import com.myhunterxh.hatsu.inner.Pulse;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Wolf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Los tres Hatsus que antes eran habilidades natas ({@code hatsu/inner}), en lo que les hacen a los demás: el elemento que prestan, el latido y el nudo. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InnerTests {

    private static final String FLOOR = "test_floor";

    /** Señor del elemento se lo presta a los Hatsus que no tienen ninguno, y a nada más. */
    @GameTest(template = FLOOR, batch = "dentro_elemento", timeoutTicks = 100)
    public static void lordLendsHisElement(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        s.check(Elements.of(Lord.ID, s.cap()) == Element.FUEGO, "Sin elegir nada, no es el fuego");
        s.cap().learnHatsu(Lord.ID);
        s.cap().setShape(Lord.ID, "ice");
        s.cap().setCurrentAura(s.cap().getMaxAura());
        Mob foe = s.put(EntityType.HUSK, s.at(0, 0, 2));
        s.check(Lord.lends(s.p(), s.cap(), "nen_chain") == null, "Presta antes de lanzarlo");
        HatsuTests.press(s.p(), HatsuRegistry.get(Lord.ID), false);
        s.check(Element.HIELO.isOn(foe), "El estallido no deja el elemento elegido");
        s.check(Lord.lends(s.p(), s.cap(), "nen_chain") == Element.HIELO, "No se lo presta a un Hatsu sin elemento");
        s.check(Lord.lends(s.p(), s.cap(), "flame_field") == null, "Le cambia el elemento a uno que ya tiene el suyo");
        s.check(Lord.lends(s.p(), s.cap(), Elements.SOURCE) == null, "Se lo presta a una combinación: encadenaría sola");

        Mob next = s.put(EntityType.HUSK, s.at(1, 0, 2));
        HatsuTechnique.asHatsu("nen_chain", () -> next.hurt(s.p().damageSources().playerAttack(s.p()), 4));
        s.check(Element.HIELO.isOn(next), "Un golpe de ese Hatsu no lo deja");
        s.p().removeEffect(ModEffects.ELEMENT_LORD);
        s.check(Lord.lends(s.p(), s.cap(), "nen_chain") == null, "Sigue prestando al acabarse");
        s.done();
    }

    /** En el latido sale gratis y pega más; fuera, cuesta lo de siempre. */
    @GameTest(template = FLOOR, batch = "dentro_latido", timeoutTicks = 200)
    public static void thePulseIsFree(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        HatsuTechnique chain = HatsuRegistry.get("nen_chain");
        s.check(!Pulse.isOnBeat(s.p(), chain), "Late sin haberlo lanzado");
        s.check(Pulse.power(true) > 1 && Pulse.power(false) == 1, "El latido no pega más, o pega más siempre");
        s.cap().learnHatsu(chain.id());
        Mob foe = s.put(EntityType.HUSK, s.at(0, 0, 3));
        Pulse.open(s.p());
        int every = NenConfig.COMMON.pulseEvery.get();
        boolean[] done = {false, false};
        helper.onEachTick(() -> {
            if (done[0] && done[1]) return;
            long phase = Math.floorMod(s.level().getGameTime(), (long) every);
            boolean beat = phase == 0, off = phase == every / 2;
            if (!(beat && !done[0] || off && !done[1])) return;
            s.cap().setCurrentAura(s.cap().getMaxAura());
            s.cap().setHatsuCooldown(chain.id(), 0);
            s.look(foe.getEyePosition());
            HatsuTests.press(s.p(), chain, false);
            float spent = s.cap().getMaxAura() - s.cap().getCurrentAura();
            s.check(s.cap().getHatsuCooldown(chain.id()) > 0, "No sale");
            s.check(beat ? spent <= 0 : spent > 1, (beat ? "En el latido gasta " : "Fuera del latido gasta ") + spent);
            done[beat ? 0 : 1] = true;
            if (done[0] && done[1]) s.done();
        });
    }

    /** El hilo cose, sujeta una vez a quien iba a morir y se rompe. A quien no es de los tuyos, ni lo toca. */
    @GameTest(template = FLOOR, batch = "dentro_hilo", timeoutTicks = 100)
    public static void theThreadHolds(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        Wolf pet = s.pet(s.at(1, 0, 2));
        Mob stranger = s.put(EntityType.HUSK, s.at(-1, 0, 2));
        pet.setHealth(5);
        stranger.setHealth(5);
        s.cast(LifeThread.ID, false, 0);
        s.check(pet.getHealth() > 5 && pet.hasEffect(ModEffects.LIFE_THREAD), "No cose a tu mascota");
        s.check(stranger.getHealth() == 5 && !stranger.hasEffect(ModEffects.LIFE_THREAD), "Cose a un enemigo");

        pet.hurt(s.level().damageSources().generic(), 1000);
        s.check(pet.isAlive() && pet.getHealth() > 1, "No sujeta a quien está atado");
        s.check(s.cap().getHatsuCooldown(LifeThread.ID) >= NenConfig.COMMON.threadSpent.get(), "Sujetar a alguien no cuesta la recarga larga");
        s.check(!s.p().hasEffect(ModEffects.LIFE_THREAD), "El hilo no se rompe al sujetar");
        pet.removeAllEffects();
        pet.invulnerableTime = 0;
        pet.hurt(s.level().damageSources().generic(), 1000);
        s.check(!pet.isAlive(), "Sujeta dos veces");

        s.cast(LifeThread.ID, false, 0);
        s.p().hurt(s.level().damageSources().generic(), 1000);
        s.check(s.p().isAlive() && s.p().getHealth() > 1, "No se sujeta quien lo lanza");
        s.done();
    }

    private InnerTests() {}
}
