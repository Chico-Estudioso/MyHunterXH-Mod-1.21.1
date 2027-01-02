package com.myhunterxh.beast;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.NenBeasts;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.gacha.Gacha;
import com.myhunterxh.gametest.MockPlayers;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.network.BeastActionPacket.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BeastTests {
    @GameTest(template = "test_floor")
    public static void collection(GameTestHelper h) {
        var p = MockPlayers.connect(h.getLevel());
        try {
            p.setGameMode(GameType.SURVIVAL);
            p.moveTo(h.absoluteVec(new Vec3(2.5, 2, 2.5)));
            var cap = (NenCapability) NenCapabilityProvider.get(p);
            var book = cap.beasts();
            int size = Pair.values().length;
            p.getInventory().add(new ItemStack(ModItems.GACHA_TOKEN.get(), size + 1));
            cap.setNenUnlocked(false);
            h.assertTrue(BeastBonds.draw(p) == null && Gacha.tokens(p) == size + 1, "Tirada sin Nen");
            cap.setNenUnlocked(true);
            cap.setNenType(NenType.CONJURER);
            cap.setNenActivated(true);
            cap.setMaxAura(500);
            cap.setCurrentAura(500);
            for (int i = 1; i <= size; i++) {
                h.assertTrue(book.owns(BeastBonds.draw(p)) && book.count() == i, "Bestia repetida");
            }
            h.assertTrue(BeastBonds.draw(p) == null && Gacha.tokens(p) == 1, "Cobró una tirada de más");
            book.choose(Pair.BLOOP);
            var objective = MissionLog.Bond.of(cap);
            h.assertTrue(objective.id().equals(Pair.BLOOP.id) && objective.wins() < 0, "Falta la misión de afecto");
            NenBeasts.toggle(p);
            var beast = NenBeasts.active(p);
            h.assertTrue(beast != null && beast.getForm() == Pair.BLOOP && !book.choose(Pair.FENIX), "Cambio sin despedir");
            cap.fusion().setHarmony(Pair.BLOOP, 90);
            cap.innate().setRebirths(1);
            BeastBonds.act(p, Kind.START, Pair.BLOOP.id);
            var foe = h.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
            foe.hurt(p.damageSources().playerAttack(p), 2);
            foe.invulnerableTime = 0;
            foe.hurt(p.damageSources().mobAttack(beast), 1000);
            h.assertTrue(book.victories() == 1 && cap.fusion().harmony(Pair.BLOOP) == 91, "Victoria conjunta");
            var live = new MissionLog.Live(null, null, null, false, 0, net.minecraft.network.chat.CommonComponents.EMPTY,
                    false, false, 0, MissionLog.Bond.of(cap));
            cap.setFollowed(MissionLog.Kind.BEASTS.id());
            var pinned = MissionLog.followed(cap, live);
            h.assertTrue(pinned != null && pinned.have() == 1 && pinned.need() == BeastBook.GOAL, "No se sigue la prueba");
            NenBeasts.toggle(p);
            NenBeasts.toggle(p);
            h.assertTrue(book.active() == null && !beast.isAlive(), "Se saltó el descanso");
            var tag = Rebirth.reborn(cap.serializeNBT(p.registryAccess()), "", 0.5, p.registryAccess());
            cap.deserializeNBT(p.registryAccess(), tag);
            h.assertTrue(cap.beasts().count() == size && cap.beasts().victories() == 1
                    && cap.fusion().harmony(Pair.BLOOP) == 91, "Olvidó la colección al renacer");
        } finally {
            NenBeasts.dismiss(p);
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "test_floor")
    public static void beastRequests(GameTestHelper h) {
        var p = MockPlayers.connect(h.getLevel());
        try {
            var cap = NenCapabilityProvider.get(p);
            cap.setNenUnlocked(true);
            var b = cap.beasts();
            for (Pair ignored : Pair.values()) b.draw(p.getRandom());
            b.choose(Pair.DRAGON);
            p.getInventory().add(new ItemStack(Items.DIAMOND, 2));
            BeastBonds.meditate(p, cap);
            BeastBonds.act(p, Kind.GIFT, Pair.DRAGON.id);
            h.assertTrue(p.getInventory().countItem(Items.DIAMOND) == 2, "Cobro sin aceptar");
            BeastBonds.act(p, Kind.ACCEPT, Pair.DRAGON.id);
            BeastBonds.act(p, Kind.GIFT, Pair.DRAGON.id);
            BeastBonds.act(p, Kind.GIFT, Pair.DRAGON.id);
            BeastBonds.meditate(p, cap);
            h.assertTrue(p.getInventory().countItem(Items.DIAMOND) == 1 && cap.fusion().harmony(Pair.DRAGON) == 3
                    && b.request == BeastBook.Request.DONE, "Doble cobro o recompensa");
            b.today(b.day + 1);
            b.choose(Pair.PEGASO);
            BeastBonds.meditate(p, cap);
            BeastBonds.act(p, Kind.ACCEPT, Pair.PEGASO.id);
            b.together = 1199;
            b.today(b.day + 1);
            BeastBonds.tick(p, cap);
            h.assertTrue(cap.fusion().harmony(Pair.PEGASO) == 3, "Pegaso olvidó el tiempo al amanecer");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "test_floor")
    public static void bond(GameTestHelper h) {
        BeastBook b = new BeastBook();
        var random = RandomSource.create(17);
        Pair first = b.draw(random), second = b.draw(random);
        b.nemesis = "minecraft:zombie";
        b.summoned(UUID.randomUUID());
        b.dismissed(50);
        h.assertTrue(b.waitTicks(first, 249) == 1 && b.waitTicks(first, 250) == 0
                && b.waitTicks(second, 6049) == 1 && b.waitTicks(second, 6050) == 0, "Descanso");
        for (int day = 0; day < 3; day++) {
            b.today(day);
            h.assertTrue(b.offer() && !b.alternate && !b.answer(second, true)
                    && b.answer(first, false) && !b.offer(), "Petición repetida o de otra bestia");
        }
        b.load(b.save());
        b.today(3);
        h.assertTrue(b.offer() && b.alternate && b.answer(first, true), "No recordó las negativas");
        h.assertTrue(!b.startTrial(first, 89, 1) && !b.startTrial(first, 100, 0)
                && b.startTrial(first, 90, 1), "Umbral de la prueba");
        h.assertTrue(b.victory("a", false) == 1 && b.victory("a", false) == 0, "Afecto repetido");
        b.victory("b", false);
        h.assertTrue(!b.confirm(first), "Contó un rival repetido");
        b.victory("c", false);
        b.load(b.save());
        h.assertTrue(!b.confirm(second) && b.confirm(first), "Confirmación de la pareja");
        b.load(b.save());
        h.assertTrue(b.pledged() == first && b.choose(second) && !b.startTrial(second, 100, 2), "Doble vínculo");
        h.succeed();
    }
}
