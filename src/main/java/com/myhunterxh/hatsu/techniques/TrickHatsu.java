package com.myhunterxh.hatsu.techniques;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.trick.BloodRite;
import com.myhunterxh.hatsu.trick.Flute;
import com.myhunterxh.hatsu.trick.Heart;
import com.myhunterxh.hatsu.trick.Hearts;
import com.myhunterxh.hatsu.trick.Ink;
import com.myhunterxh.hatsu.trick.Mirages;
import com.myhunterxh.hatsu.trick.Ongoing;
import com.myhunterxh.hatsu.trick.Paper;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.hatsu.trick.Vessel;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.server.level.ServerPlayer;

/**
 * Los del bloque grande que engañan, invocan o piden un precio: tinta, papel, espejismos, flautas, cuerpos y sangre. Lo que hace cada uno, en
 * {@code hatsu/trick/}. Los que tienen varias maneras se eligen lanzándolos agachado; los que siguen en marcha ({@link Ongoing}) reciben órdenes con la
 * misma tecla, sin gastar más aura, y no empiezan su recarga hasta que se acaban.
 */
public final class TrickHatsu {

    /** Cinco corazones: lo que hay que cargar, de cero a uno, para gastar el corazón en vez de robar otro. */
    private static final float HELD = 0.35F;

    private TrickHatsu() {}

    public static void register() {
        HatsuRegistry.register(new HatsuTechnique("living_ink", NenType.CONJURER, MentorRank.AVANZADO, 30F, 240, 75F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (p.isShiftKeyDown()) return Tricks.open(p, id());
                String why = Ink.cast(p, scaled(1));
                return why == null || fail(p, why);
            }
        });

        HatsuRegistry.register(new HatsuTechnique("paper_folding", NenType.MANIPULATOR, MentorRank.AVANZADO, 25F, 200, 70F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (p.isShiftKeyDown()) return Tricks.open(p, id());
                String why = Paper.cast(p, scaled(1));
                return why == null || fail(p, why);
            }
        });

        HatsuRegistry.register(new HatsuTechnique("mirages", NenType.MANIPULATOR, MentorRank.AVANZADO, 32F, 320, 80F) {
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (p.isShiftKeyDown()) return Tricks.open(p, id());
                String why = Mirages.cast(p);
                return why == null || fail(p, why);
            }
        });

        HatsuRegistry.register(new HatsuTechnique("three_beast_flute", NenType.MANIPULATOR, MentorRank.MAESTRO, 70F, 1200, 160F) {
            @Override public float costNow(INenCapability cap) { return cap.tricks().isOut(id()) ? 0 : super.costNow(cap); }
            @Override public int restTicks(INenCapability cap) { return cap.tricks().isOut(id()) ? 0 : super.restTicks(cap); }
            @Override public boolean isCopyable() { return false; }

            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (Ongoing.of(p, id()) instanceof Flute flute) {
                    flute.press();
                    return false;
                }
                Flute.play(p, scaled(1));
                return true;
            }
        });

        HatsuRegistry.register(new HatsuTechnique("two_in_one", NenType.SPECIALIST, MentorRank.AVANZADO, 40F, 500, 85F) {
            @Override public float costNow(INenCapability cap) { return cap.tricks().isOut(id()) ? 0 : super.costNow(cap); }
            @Override public int restTicks(INenCapability cap) { return cap.tricks().isOut(id()) ? 0 : super.restTicks(cap); }
            @Override public boolean isCopyable() { return false; }

            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (Ongoing.of(p, id()) instanceof Vessel vessel) {
                    vessel.end();
                    return false;
                }
                String why = Vessel.enter(p);
                return why == null || fail(p, why);
            }
        });

        HatsuRegistry.register(new HatsuTechnique("blood_rite", NenType.SPECIALIST, MentorRank.MAESTRO, 60F, 1200, 150F) {
            @Override public float costNow(INenCapability cap) { return cap.tricks().isOut(id()) ? 0 : super.costNow(cap); }
            @Override public int restTicks(INenCapability cap) { return cap.tricks().isOut(id()) ? 0 : super.restTicks(cap); }
            @Override public boolean isCopyable() { return false; }

            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                if (Ongoing.of(p, id()) instanceof BloodRite rite) {
                    rite.press();
                    return false;
                }
                String why = BloodRite.draw(p, scaled(1));
                return why == null || fail(p, why);
            }
        });

        HatsuRegistry.register(new HatsuTechnique("five_hearts", NenType.SPECIALIST, MentorRank.MAESTRO, 50F, 300, 160F) {
            @Override public int maxChargeTicks() { return NenConfig.COMMON.hatsuChargeMaxTicks.get(); }
            @Override public boolean isCopyable() { return false; }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0); }

            // Un toque roba; mantenerlo gasta el que llevas delante, a carga entera se suelte cuando se suelte.
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
                TrickState state = cap.tricks();
                if (isSecondTap() && state.open() != null) return Hearts.release(p, cap, state.open());
                if (p.isShiftKeyDown()) return Tricks.open(p, id());
                if (pct < HELD) {
                    String why = Hearts.grab(p, scaled(1));
                    return why == null || fail(p, why);
                }
                Heart heart = state.worn();
                if (heart == null) return fail(p, "no_heart");
                if (heart.hatsu() == null) return fail(p, "empty_heart");
                if (!Hearts.release(p, cap, heart.hatsu())) return false;
                // Si es de dos toques, el segundo es de este mismo corazón: ya está gastado, pero sigue abierto.
                state.setOpen(heart.hatsu());
                Hearts.spend(p, state);
                HatsuLook.blow(p, id()).mode(2).send();
                return true;
            }
        });
    }
}
