package com.myhunterxh.expedition;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.myhunterxh.dimension.continent.ContinentSite;
import com.myhunterxh.dimension.continent.LairPlan;
import com.myhunterxh.entity.CalamityEntity;
import com.myhunterxh.entity.CalamityForm;

/**
 * Las Calamidades, dormidas en su guarida: se las ve desde que se llega, antes de tocar nada. Hay una por guarida, para todo el mundo, y solo mientras ande alguien cerca: ni se guarda
 * ni cuesta nada cuando no hay nadie. La que pelea es la misma: despierta donde dormía ({@link CalamityEntity#rise}) y al acabar se vuelve a dormir ahí.
 */
public final class Sleepers {

    /** Hasta dónde hay que ponerla: más lejos no se llega a ver. */
    private static final double SEEN = 150;

    private Sleepers() {}

    static void tick(ServerLevel island) {
        for (ContinentSite site : ContinentSite.all()) {
            CalamityForm form = site.kind == ContinentSite.Kind.LAIR ? CalamityForm.of(site.realm) : null;
            if (form == null) continue;
            ServerPlayer near = nearest(island, site);
            Vec3 at = place(site);
            if (near == null || !island.isPositionEntityTicking(BlockPos.containing(at))) continue;
            List<CalamityEntity> here = CalamityEntity.at(island, at);
            if (here.isEmpty()) CalamityEntity.doze(island, form, at, near.position());
            for (CalamityEntity it : here) if (it.isDozing()) it.keep();
        }
    }

    private static ServerPlayer nearest(ServerLevel island, ContinentSite site) {
        ServerPlayer best = null;
        double far = SEEN;
        for (ServerPlayer p : island.players()) {
            double d = Math.hypot(p.getX() - site.x, p.getZ() - site.z);
            if (d >= far) continue;
            far = d;
            best = p;
        }
        return best;
    }

    /** Dónde duerme, que es donde se planta al despertar. */
    static Vec3 place(ContinentSite site) { return new Vec3(site.x + 0.5, site.floor, site.z + 0.5); }

    /** La tarima de una guarida. A varias no se les ve el altar, porque duermen encima: con la mano vacía, o con un Aliento, vale tocar donde duermen. */
    static boolean isBed(Player p, BlockPos pos) {
        ContinentSite site = ContinentSite.near(pos.getX(), pos.getZ(), 0);
        if (site == null || site.kind != ContinentSite.Kind.LAIR || pos.getY() < site.floor || pos.getY() >= site.floor + LairPlan.ALTAR_Y) return false;
        ItemStack held = p.getMainHandItem();
        return Math.hypot(pos.getX() - site.x, pos.getZ() - site.z) <= LairPlan.STAGE && (held.isEmpty() || held.is(BreathEncounter.breath(site.realm)));
    }
}
