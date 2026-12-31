package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.profession.ProfessionState;
import com.myhunterxh.profession.Professions;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Las seis profesiones: que cada una suba con lo suyo, que ninguna pegue más y que no se pierda nada por el camino. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ProfessionTests {

    private static final String FLOOR = "test_floor";

    private ProfessionTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Con lo de otra no se sube, y los grados no se saltan ni bajan. */
    @GameTest(template = FLOOR)
    public static void eachRisesWithItsOwn(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 40);
        INenCapability cap = NenCapabilityProvider.get(p);
        String[] jobs = {"caza", "exterminio", "mafia_caza", "entrega", "exploracion"};
        HunterRole[] whose = {HunterRole.BOUNTY, HunterRole.BOUNTY, HunterRole.OUTLAW, HunterRole.MEDIC, HunterRole.SEEKER};
        for (HunterRole role : HunterRole.values()) {
            if (role == HunterRole.NONE) continue;
            cap.setHunterRole(role);
            check(helper, Professions.grade(cap) == 1, role + " no empieza en el primer grado");
            for (int i = 0; i < jobs.length; i++) {
                int before = cap.getActiveRolePrestige();
                Professions.jobDone(p, jobs[i]);
                check(helper, cap.getActiveRolePrestige() > before == (whose[i] == role), role + " con «" + jobs[i] + "»: " + (cap.getActiveRolePrestige() - before));
            }
        }
        for (int points = 0, last = 1; points < 200; points++) {
            int now = Professions.gradeOf(points);
            check(helper, now >= last && now <= last + 1 && now <= Professions.TOP, "Con " + points + " puntos pasa de " + last + " a " + now);
            last = now;
        }
        check(helper, Professions.gradeOf(200) == Professions.TOP, "Con doscientos puntos no se llega al final");
        cap.setHunterRole(HunterRole.SEEKER);
        int before = cap.getActiveRolePrestige();
        for (int i = 0; i < 3; i++) Professions.arrived(p, new BlockPos(100, 64, 100));
        check(helper, cap.getActiveRolePrestige() - before > 0 && cap.getActiveRolePrestige() - before < 3 * 2, "Volver al mismo sitio cuenta otra vez");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Ni pega más ni aguanta más: con el último grado de cada una, el golpe y la vida son los de quien no tiene ninguna. */
    @GameTest(template = FLOOR)
    public static void noneHitsHarder(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 40);
        INenCapability cap = NenCapabilityProvider.get(p);
        float plain = blow(helper, p);
        double life = p.getMaxHealth(), armor = p.getAttributeValue(Attributes.ARMOR);
        for (HunterRole role : HunterRole.values()) {
            if (role == HunterRole.NONE) continue;
            Professions.choose(p, cap, role);
            cap.addRolePrestige(role, 1000);
            Professions.apply(p, cap);
            float now = blow(helper, p);
            check(helper, Math.abs(now - plain) < 0.01, role + " pega " + now + " y sin profesión " + plain);
            check(helper, p.getMaxHealth() == life && p.getAttributeValue(Attributes.ARMOR) == armor, role + " aguanta más");
        }
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    private static float blow(GameTestHelper helper, ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setCurrentAura(cap.getMaxAura());
        LivingEntity dummy = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(4, 2, 4));
        dummy.hurt(p.damageSources().playerAttack(p), 10);
        float lost = dummy.getMaxHealth() - dummy.getHealth();
        dummy.discard();
        return lost;
    }

    /** Se elige una por vida; al renacer se puede cambiar, y los puntos de la otra siguen ahí. */
    @GameTest(template = FLOOR)
    public static void onePerLife(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 20);
        INenCapability cap = NenCapabilityProvider.get(p);
        check(helper, Professions.canChoose(cap), "No deja elegir la primera");
        Professions.choose(p, cap, HunterRole.OUTLAW);
        double fast = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
        cap.addRolePrestige(HunterRole.OUTLAW, 20);
        check(helper, !Professions.canChoose(cap), "Deja cambiar en la misma vida");
        Professions.choose(p, cap, HunterRole.MEDIC);
        check(helper, cap.getActiveRolePrestige() == 0 && p.getAttributeValue(Attributes.MOVEMENT_SPEED) < fast, "Al cambiar se queda con lo de la otra");
        Professions.choose(p, cap, HunterRole.OUTLAW);
        check(helper, cap.getActiveRolePrestige() == 20, "Los puntos de la otra se han perdido");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Una partida de antes, sin nada de esto, y lo que se le manda a la pantalla. */
    @GameTest(template = FLOOR)
    public static void oldSavesStillLoad(GameTestHelper helper) {
        ProfessionState s = new ProfessionState();
        s.load(new CompoundTag());
        check(helper, s.life() == 0 && !s.bounty().isOpen(), "Una partida de antes empieza a medias");
        CompoundTag tag = s.save();
        tag.putLongArray("found", new long[] {1, 2, 3});
        s.load(tag);
        check(helper, s.save().getLongArray("found").length == 3 && !s.view().contains("found") && s.view().contains("bounty"), "Se guarda o se manda lo que no toca: " + s.view());
        helper.succeed();
    }
}
