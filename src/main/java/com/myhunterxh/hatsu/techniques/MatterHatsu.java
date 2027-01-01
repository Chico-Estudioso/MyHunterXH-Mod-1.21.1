package com.myhunterxh.hatsu.techniques;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.matter.Branches;
import com.myhunterxh.hatsu.matter.Gold;
import com.myhunterxh.hatsu.matter.Iron;
import com.myhunterxh.hatsu.matter.Mist;
import com.myhunterxh.hatsu.matter.Model;
import com.myhunterxh.hatsu.matter.Sea;
import com.myhunterxh.hatsu.matter.Shape;
import com.myhunterxh.hatsu.matter.Thorns;
import com.myhunterxh.hatsu.matter.Web;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Los del bloque grande que hacen cosas: hilos, púas, oro, madera, hierro, niebla y agua. Lo que hace cada uno está en {@code hatsu/matter/}. */
public final class MatterHatsu {

    private MatterHatsu() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    public static void register() {
        // ── TRANSMUTER ──
        HatsuRegistry.register(new HatsuTechnique("aura_web", NenType.TRANSMUTER, MentorRank.AVANZADO, 24F, 140, 80F) {
            // Un toque ata a quien miras o te engancha a un bloque. Agachado tiende un hilo. Con la tecla mantenida, corta.
            @Override public int maxChargeTicks() { return cfg().hatsuChargeMaxTicks.get(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0F); }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                float tie = scaled(cfg().webTieDamage.get().floatValue());
                if (pct >= Web.CUTS) Web.cut(p, scaledCharged(cfg().webCutDamage.get().floatValue(), pct), pct);
                else if (p.isShiftKeyDown()) Web.trap(p, tie);
                else if (!Web.shoot(p, tie)) return fail(p, "cable");
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("bone_thorns", NenType.TRANSMUTER, MentorRank.AVANZADO, 26F, 160, 80F) {
            // De pie, púas que crecen hacia donde miras. Agachado te salen del cuerpo y, con más carga, te quedas una en la mano.
            @Override public int maxChargeTicks() { return cfg().hatsuChargeMaxTicks.get(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0F); }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                if (!p.isShiftKeyDown()) Thorns.grow(p, scaledCharged(cfg().thornDamage.get().floatValue(), pct), pct);
                else if (pct < Thorns.BLADE) Thorns.wear(p, scaled(cfg().thornBody.get().floatValue()), scaled(cfg().thornPrick.get().floatValue()));
                else if (!Thorns.draw(p)) return fail(p, "no_room");
                return true;
            }
        });

        // ── CONJURER ──
        HatsuRegistry.register(new HatsuTechnique("spider_gold", NenType.CONJURER, MentorRank.MAESTRO, 45F, 400, 115F) {
            // Agachado se elige qué sale (client/screen/ShapeScreen). Cuanta más carga, más duro y más rato.
            @Override public int maxChargeTicks() { return cfg().hatsuChargeMaxTicks.get(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0F); }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                String why = Gold.make(p, Shape.chosen(cap, id()), pct);
                return why == null || fail(p, why);
            }
        });
        HatsuRegistry.register(new HatsuTechnique("scale_model", NenType.CONJURER, MentorRank.AVANZADO, 30F, 300, 80F) {
            // Agachado se elige qué se construye.
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return Model.raise(p, Shape.chosen(cap, id())) || fail(p, "protected"); }
        });
        HatsuRegistry.register(new HatsuTechnique("branches", NenType.CONJURER, MentorRank.AVANZADO, 30F, 240, 80F) {
            // A quien miras lo agarran y lo estampan. Agachado te suben. Sin nadie delante te ponen el suelo.
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                LivingEntity t = p.isShiftKeyDown() ? null : Aim.target(p, cfg().branchReach.get());
                if (t != null) Branches.grab(p, t, scaled(cfg().branchDamage.get().floatValue()));
                else if (!p.isShiftKeyDown()) Branches.walk(p);
                else if (!Branches.rise(p)) return fail(p, "no_way");
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("mist_field", NenType.CONJURER, MentorRank.AVANZADO, 34F, 500, 80F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                Mist.open(p);
                return true;
            }
        });
        HatsuRegistry.register(new HatsuTechnique("open_sea", NenType.CONJURER, MentorRank.MAESTRO, 60F, 800, 120F) {
            // Abierto, el mismo Hatsu lanza olas: cada una con su precio y su espera. La recarga larga llega al acabarse (Sea.finish).
            @Override public float costNow(INenCapability cap) {
                float whole = costFor(cap.getNenType());
                return Sea.isOpen(cap) ? whole / baseNenCost() * (Sea.isRaising(cap) ? cfg().seaRaiseAura : cfg().seaWaveAura).get().floatValue() : whole;
            }
            @Override public int restTicks(INenCapability cap) { return Sea.isOpen(cap) ? cfg().seaWaveRest.get() : cooldownTicks(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                Sea sea = Sea.of(p);
                float wave = scaled(cfg().seaWaveDamage.get().floatValue());
                if (sea == null) {
                    if (Sea.forget(p, cap)) return false;
                    String why = Sea.hindrance(p);
                    if (why != null) return fail(p, why);
                    Sea.open(p, wave);
                    return true;
                }
                String why = sea.use(wave);
                return why == null || fail(p, why);
            }
        });

        // ── MANIPULATOR ──
        HatsuRegistry.register(new HatsuTechnique("iron_dust", NenType.MANIPULATOR, MentorRank.AVANZADO, 28F, 180, 80F) {
            // Un toque agarra y aprieta; cargado, púas del suelo. Agachado, un escudo; agachado y cargado, arena que sujeta.
            @Override public int maxChargeTicks() { return cfg().hatsuChargeMaxTicks.get(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0F); }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                boolean heavy = pct >= Iron.HEAVY;
                if (p.isShiftKeyDown()) {
                    if (heavy) Iron.jail(p);
                    else Iron.shield(p);
                    return true;
                }
                if (heavy) {
                    Iron.spikes(p, scaledCharged(cfg().ironSpike.get().floatValue(), pct), pct);
                    return true;
                }
                LivingEntity t = Aim.target(p, cfg().ironReach.get());
                if (t == null) return fail(p, "target");
                Iron.arm(p, t, scaled(cfg().ironPress.get().floatValue()));
                return true;
            }
        });
    }
}
