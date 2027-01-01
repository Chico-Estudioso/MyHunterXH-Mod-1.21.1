package com.myhunterxh.village.bout;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.village.Kin;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * A ratos pelea de frente, a medias hecho plumas, y casi todo lo atraviesa. A ratos se deshace en una nube: seis iguales que dan vueltas. A cinco se les caen
 * plumas al aletear; el que no pierde ninguna es él, y darle ahí le deja sin defensa. Al que falla se le deja caer encima.
 */
public final class CloudBout extends Bout {

    private static final int WALK = 150, CLOUD = 200, MANY = 6, FLAP = 7, FEATHER = 0x15151C;
    private static final double WIDE = 6.2;

    /** Los que dan vueltas, cada uno en su sitio. Vacío, donde ya han reventado uno. */
    private final CastEntity[] ring = new CastEntity[MANY];
    private boolean cloud;
    private int since, open, wrong;
    private double turned;

    public CloudBout(Call call) { super(call); }

    @Override
    protected void turn(ServerPlayer p) {
        CastEntity he = foe();
        if (isDown(he)) {
            scatter();
            return;
        }
        if (open > 0) {
            if (--open == 0) {
                he.setPosture(Posture.NONE);
                since = age;
            }
            return;
        }
        if (!cloud) {
            chase(p, he);
            if (age % FLAP == 0) feathers(he, 2);
            if (age - since > WALK) gather(p, he);
            return;
        }
        fly(p, he);
        if (age - since > CLOUD || wrong >= NenConfig.COMMON.tourneyWrong.get()) dive(p, he);
    }

    /** No le han encontrado: cae de golpe encima y se acaba la nube. */
    private void dive(ServerPlayer p, CastEntity he) {
        scatter();
        land(he, p);
        he.triggerAnim("attack");
        mark(p, CueArea.circle(feet(p), 3.4), 24, NenConfig.COMMON.tourneyDive.get());
        since = age;
    }

    private void gather(ServerPlayer p, CastEntity he) {
        cloud = true;
        since = age;
        wrong = 0;
        he.setTarget(null);
        he.getNavigation().stop();
        he.setNoAi(true);
        smoke(he.position());
        sound(mid, SoundEvents.PARROT_FLY, 0.5F);
        int place = random.nextInt(MANY);
        turned = random.nextDouble() * Math.PI;
        for (int i = 0; i < MANY; i++) {
            ring[i] = he;
            if (i == place) continue;
            CastEntity c = place(cast(Kin.HOST), mid, p.position());
            c.measure(p, round.danger, round.type, random);
            c.alone();
            for (EquipmentSlot slot : EquipmentSlot.values()) c.setItemSlot(slot, he.getItemBySlot(slot).copy());
            ring[i] = c;
        }
        fly(p, he);
    }

    /** Dan vueltas alrededor del centro de la piedra, mirando a quien juega. */
    private void fly(ServerPlayer p, CastEntity he) {
        turned += 0.022;
        for (int i = 0; i < MANY; i++) {
            CastEntity c = ring[i];
            if (c == null || c.isRemoved()) continue;
            double a = turned + i * Math.PI * 2 / MANY;
            Vec3 at = mid.add(Math.cos(a) * WIDE, 0.35 + Math.sin(age * 0.09 + i) * 0.2, Math.sin(a) * WIDE);
            c.setPos(at.x, at.y, at.z);
            c.face(p.position());
            if (c != he && (age + i * 3) % FLAP == 0) {
                feathers(c, 3);
                if (i % 2 == 0) sound(at, SoundEvents.PARROT_FLY, 0.6F);
            }
        }
        // Solo él hace daño: el golpe sale de donde está.
        if ((age - since) % 55 != 40) return;
        Vec3 way = flat(p.position().subtract(he.position()));
        mark(p, CueArea.line(new Vec3(he.getX(), mid.y, he.getZ()), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), 13, 2), 24, NenConfig.COMMON.tourneyStone.get());
    }

    private void feathers(CastEntity c, int many) { burst(Dust.of(FEATHER, 1.5F), c.position().add(0, 1.2, 0), many, 0.45, 0); }

    private void land(CastEntity he, ServerPlayer p) {
        Vec3 to = inside(he.position());
        he.setPos(to.x, to.y, to.z);
        he.setNoAi(false);
        he.face(p.position());
    }

    private void scatter() {
        cloud = false;
        for (int i = 0; i < MANY; i++) {
            if (ring[i] != null && ring[i] != foe()) pop(ring[i]);
            ring[i] = null;
        }
    }

    private void pop(CastEntity c) {
        for (int i = 0; i < MANY; i++) if (ring[i] == c) ring[i] = null;
        burst(Dust.of(FEATHER, 1.8F), c.position().add(0, 1, 0), 24, 0.5, 0.1);
        remove(c);
    }

    @Override
    protected float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (who != foe()) {
            sound(who.position(), SoundEvents.PARROT_FLY, 0.9F);
            hint(p, who);
            pop(who);
            wrong++;
            return 0;
        }
        if (open > 0) return amount * NenConfig.COMMON.tourneyOpen.get().floatValue();
        if (!cloud) return amount * NenConfig.COMMON.tourneyFeathers.get().floatValue();
        scatter();
        land(who, p);
        open = NenConfig.COMMON.tourneyOpenTicks.get();
        who.setPosture(Posture.KNEEL);
        sound(who.position(), SoundEvents.SHIELD_BREAK, 0.8F);
        burst(ParticleTypes.CRIT, who.position().add(0, 1, 0), 20, 0.4, 0.2);
        p.displayClientMessage(com.myhunterxh.village.Tourney.tr("found"), true);
        return amount * NenConfig.COMMON.tourneyOpen.get().floatValue();
    }

    /** Los que vuelan ahora mismo, con él entre ellos. Para quien lo juega en la CI. */
    public List<CastEntity> flock() { return Arrays.stream(ring).filter(Objects::nonNull).toList(); }

    @Override
    protected String how() { return open > 0 ? "open" : cloud ? "cloud" : "walk"; }
}
