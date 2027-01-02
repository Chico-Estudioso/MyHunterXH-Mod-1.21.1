package com.myhunterxh.dossier.duel;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.CastEntity;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;

/** «La Segunda»: todo lo que le das vuelve un momento después al sitio desde el que se lo diste. Si aún estás ahí, te da a ti y a ella se le quita. */
public final class EchoDuel extends Duel {

    private static final int APART = 8;
    private static final double WIDE = 1.9;

    private int last = -APART;
    /** Lo que le quitó de verdad cada golpe que aún no ha vuelto, en el orden en que vuelven: entre uno y su eco caben otros dos. */
    private final Deque<Float> owed = new ArrayDeque<>();
    /** La vida que tenía la última vez que se miró. */
    private float life;

    public EchoDuel(Ambush in) { super(in); }

    @Override
    public void begin(ServerPlayer p, int danger) {
        super.begin(p, danger);
        foe().plant(); // si cada puñetazo la apartara, quien la sigue saldría del sitio sin saber por qué
        life = foe().getHealth();
    }

    @Override
    protected void turn(ServerPlayer p) {
        count(foe());
        chase(p, foe());
    }

    /** Lo que ha perdido desde la última vez es del último golpe, sea un puñetazo o un Hatsu. */
    private void count(CastEntity she) {
        float now = she.getHealth();
        if (now < life && !owed.isEmpty()) owed.addLast(owed.removeLast() + life - now);
        life = now;
    }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        count(who);
        if (age - last < APART) return amount;
        last = age;
        owed.addLast(0F);
        in.mark(p, CueArea.circle(p.position(), WIDE), NenConfig.COMMON.dossierEcho.get(), NenConfig.COMMON.dossierEchoShare.get());
        return amount;
    }

    @Override
    public void fell(ServerPlayer p, boolean caught) {
        if (foes.isEmpty()) return;
        count(foe());
        float back = owed.isEmpty() ? 0 : owed.removeFirst();
        if (!caught) return;
        foe().heal((float) (back * NenConfig.COMMON.dossierEchoHeals.get()));
        life = foe().getHealth();
        hint(p, foe(), "hint");
        in.ring(SoundEvents.AMETHYST_BLOCK_CHIME, p.position(), 0.5F);
    }
}
