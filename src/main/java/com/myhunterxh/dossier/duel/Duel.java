package com.myhunterxh.dossier.duel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.dossier.Rogue;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.plot.Cast;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * El combate contra quien muerde el cebo, con su regla. Pelea como un enemigo corriente de los que le tocan a quien caza, y la regla decide cuánto le quita cada
 * golpe. Sin saberla se le puede ganar igual, y cuesta alrededor del doble: lo mide {@code DossierTests}.
 */
public abstract class Duel {

    /** A qué distancia del cebo aparece quien viene. */
    protected static final double ARRIVES = 10;
    /** Lo que tarda en repetirse el mismo aviso. */
    private static final int SILENCE = 50;

    protected final Ambush in;
    protected final ServerLevel level;
    protected final RandomSource random;
    protected final Rogue rogue;
    protected final List<CastEntity> foes = new ArrayList<>();
    protected int age;
    private int hinted = -SILENCE;

    protected Duel(Ambush in) {
        this.in = in;
        level = in.level();
        random = in.random();
        rogue = in.rogue();
    }

    // ── Lo que cambia de uno a otro ───────────────────────────────────────────

    /** Llegan. Por defecto, uno solo y a pelear. */
    public void begin(ServerPlayer p, int danger) {
        for (Cast cast : rogue.who) enter(p, cast, danger).setNoAi(false);
    }

    protected void turn(ServerPlayer p) {}

    /** Cuánto le quita ese golpe. */
    public abstract float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount);

    /** Ha caído un golpe avisado en el suelo, y ha dado o no. */
    public void fell(ServerPlayer p, boolean caught) {}

    /** En qué momento está, para las pruebas y las fotos. */
    public String phase() { return ""; }

    // ── Lo que comparten ──────────────────────────────────────────────────────

    public final void tick(ServerPlayer p) {
        age++;
        foes.removeIf(f -> f.isRemoved() || f.isDeadOrDying());
        if (!foes.isEmpty()) turn(p);
    }

    public final boolean isWon() { return age > 0 && foes.isEmpty(); }
    public final List<CastEntity> foes() { return List.copyOf(foes); }
    protected final CastEntity foe() { return foes.getFirst(); }

    protected final CastEntity enter(ServerPlayer p, Cast cast, int danger) {
        CastEntity c = in.put(p, cast, ARRIVES);
        NenType type = rogue.type;
        c.measure(p, danger, type, random);
        c.toughen(NenConfig.COMMON.dossierHealth.get(), NenConfig.COMMON.dossierDamage.get());
        foes.add(c);
        return c;
    }

    /** Va a por quien juega. */
    protected final void chase(ServerPlayer p, CastEntity c) { if (age % 10 == 0 && !p.isCreative()) c.setTarget(p); }

    /** Lo que se ve cuando un golpe no hace lo que debería. No dice la regla: la enseña. */
    protected final void hint(ServerPlayer p, CastEntity c, String part) {
        in.ring(SoundEvents.SHIELD_BLOCK, c.position(), 1.3F);
        if (age - hinted < SILENCE) return;
        hinted = age;
        p.displayClientMessage(rogue.tr(part), true);
    }

    /** Hacia dónde mira quien juega desde ahí, en horizontal. */
    protected static Vec3 flat(Vec3 v) {
        Vec3 f = v.multiply(1, 0, 1);
        return f.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : f.normalize();
    }
}
