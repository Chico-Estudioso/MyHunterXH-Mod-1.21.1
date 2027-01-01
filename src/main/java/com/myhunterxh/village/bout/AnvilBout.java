package com.myhunterxh.village.bout;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * No se mueve del centro y casi no le duele nada. Lo que le tiran, lo devuelve. Solo da ella si la dejan: mientras la estén golpeando se cubre. Su golpe alcanza
 * toda la piedra, y después tarda en volver a levantar el yunque.
 */
public final class AnvilBout extends Bout {

    private static final int BLOW = 80, WARN = 26, CALM = 26, PUSH = 4;
    private static final float WIDE = 3;

    private int struck = -CALM, last, open, hits;
    /** Ya viene el suyo por el aire. */
    private boolean coming;

    public AnvilBout(Call call) { super(call); }

    @Override
    protected void begin(ServerPlayer p) {
        super.begin(p);
        CastEntity she = foe();
        she.moveTo(mid.x, mid.y, mid.z);
        she.face(p.position());
        she.alone();
        var firm = she.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (firm != null) firm.setBaseValue(1);
    }

    @Override
    protected void turn(ServerPlayer p) {
        CastEntity she = foe();
        if (isDown(she)) return;
        if (open > 0) {
            if (--open == 0) {
                she.setPosture(Posture.NONE);
                last = age;
                sound(she.position(), SoundEvents.ANVIL_LAND, 1.3F);
            }
            return;
        }
        she.getLookControl().setLookAt(p);
        if (age - last < BLOW || age - struck < CALM) return;
        last = age;
        she.triggerAnim("attack");
        sound(she.position(), SoundEvents.ANVIL_PLACE, 0.5F);
        coming = true;
        mark(p, CueArea.circle(feet(p), WIDE), WARN, NenConfig.COMMON.tourneyBlow.get());
    }

    @Override
    protected void fell(ServerPlayer p, CueField.Strike hit, boolean caught) {
        if (!coming || hit.area().a() != WIDE) return;
        coming = false;
        CastEntity she = foe();
        if (isDown(she)) return;
        open = NenConfig.COMMON.tourneyOpenTicks.get();
        she.setPosture(Posture.KNEEL);
        sound(new Vec3(hit.area().x(), hit.area().y(), hit.area().z()), SoundEvents.ANVIL_LAND, 0.5F);
        burst(ParticleTypes.LARGE_SMOKE, she.position().add(0, 0.5, 0), 14, 0.4, 0.02);
    }

    @Override
    protected float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (open > 0) return amount * NenConfig.COMMON.tourneyOpen.get().floatValue();
        struck = age;
        hint(p, who);
        if (isFar(p, who, source)) { // lo que vuela vuelve por donde ha venido
            Vec3 from = who.position().add(0, 1.2, 0), to = p.position().add(0, 1, 0);
            for (int i = 0; i <= 10; i++) burst(ParticleTypes.ENCHANTED_HIT, from.lerp(to, i / 10.0), 1, 0.02, 0);
            mark(p, CueArea.circle(feet(p), 1.8), 18, NenConfig.COMMON.tourneyStone.get());
            return 0;
        }
        if (++hits % PUSH == 0) {
            who.triggerAnim("attack");
            mark(p, CueArea.circle(mid, 3.2), 18, NenConfig.COMMON.tourneyStone.get());
        }
        return amount * NenConfig.COMMON.tourneyGuard.get().floatValue();
    }

    @Override
    protected String how() { return open > 0 ? "open" : coming ? "blow" : "shut"; }
}
