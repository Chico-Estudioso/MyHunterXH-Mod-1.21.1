package com.myhunterxh.story;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Race;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TridentItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Con qué ir al Examen, y cómo va quien se presenta. Es un consejo: el Examinador apunta a cualquiera. Que sea verdad lo mira {@code ExamCheck}, que juega
 * el Examen entero con cada equipo: si se toca la arena o un número de {@code exam.kit_*}, mirar sus líneas {@code EXAMEN}.
 */
public final class ExamKit {

    public enum Verdict { LISTO, JUSTO, VERDE }

    /** Una cosa que conviene llevar. {@code why}: para qué, si falta. */
    public record Row(Component what, int have, int need, Component why) {
        public boolean isMet() { return have >= need; }
        public String amount() { return need == 1 ? "" : Math.min(have, need) + "/" + need; }
    }

    private ExamKit() {}

    public static List<Row> of(Player p) {
        NenConfig c = NenConfig.COMMON;
        // Un autómata no come: con lo que se recupera es con hierro, que va más despacio. Con armadura de hierro aprueba una de cada dos veces.
        boolean metal = NenCapabilityProvider.get(p).race().is(Race.AUTOMATA);
        List<Row> rows = new ArrayList<>(List.of(metal ? row("armor.metal", p.getArmorValue(), c.examKitStrongArmor.get()) : row("armor", p.getArmorValue(), c.examKitArmor.get()), row("weapon", count(p, ExamKit::isGoodWeapon), 1),
                metal ? row("iron", count(p, s -> s.is(Items.IRON_INGOT)), c.examKitIron.get())
                        : row("food", count(p, s -> s.has(DataComponents.FOOD) && !isGolden(s)), c.examKitFood.get())));
        // Con hierro se llega a la última oleada, y ahí hace falta algo más. Con diamante, no.
        if (p.getArmorValue() < c.examKitStrongArmor.get()) {
            rows.add(row("shield", count(p, s -> s.getItem() instanceof ShieldItem), 1));
            rows.add(row("golden", count(p, ExamKit::isGolden), c.examKitGolden.get()));
        }
        return rows;
    }

    /** Cómo va. Sin arma, o con la mitad de la armadura, no se pasa de la arena. */
    public static Verdict verdict(Player p) {
        List<Row> all = of(p);
        Row armor = all.get(0);
        if (armor.have * 2 < armor.need || !all.get(1).isMet()) return Verdict.VERDE;
        return all.stream().allMatch(Row::isMet) ? Verdict.LISTO : Verdict.JUSTO;
    }

    /** Lo que más falta le hace, explicado; o que ya puede ir. */
    public static Component advice(Player p) { return of(p).stream().filter(r -> !r.isMet()).findFirst().map(Row::why).orElse(tr("ready")); }

    /** De hierro para arriba, o de las que pegan de lejos. */
    private static boolean isGoodWeapon(ItemStack s) {
        if (s.getItem() instanceof TieredItem t) return (t instanceof SwordItem || t instanceof AxeItem) && t.getTier().getAttackDamageBonus() >= Tiers.IRON.getAttackDamageBonus();
        return s.getItem() instanceof ProjectileWeaponItem || s.getItem() instanceof TridentItem || s.getItem() instanceof MaceItem;
    }

    private static boolean isGolden(ItemStack s) { return s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE); }

    private static int count(Player p, Predicate<ItemStack> which) {
        Inventory bag = p.getInventory();
        int n = 0;
        for (int i = 0; i < bag.getContainerSize(); i++) if (which.test(bag.getItem(i))) n += bag.getItem(i).getCount();
        return n;
    }

    private static Row row(String key, int have, int need) { return new Row(tr(key), have, need, tr(key + ".why")); }

    private static Component tr(String key) { return Component.translatable("mission.myhunterxh.kit." + key); }
}
