package com.myhunterxh.dossier.duel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.HatsuTechnique;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

/** «Dos Veces»: lo que le das dos veces seguidas ya no le hace daño, hasta que lo olvida. Se le gana sin repetir nunca. */
public final class TwiceDuel extends Duel {

    /** Un Hatsu que da varios golpes seguidos cuenta como uno. */
    private static final int SAME = 8;

    private String last = "";
    private int since = -SAME;

    public TwiceDuel(Ambush in) { super(in); }

    @Override
    protected void turn(ServerPlayer p) { chase(p, foe()); }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        String now = with(p, source);
        int gone = age - since;
        if (now.equals(last) && gone < NenConfig.COMMON.dossierForget.get()) {
            if (gone < SAME) return amount;
            hint(p, who, "hint");
            in.puff(ParticleTypes.ENCHANTED_HIT, who.position().add(0, 1.2, 0), 10, 0.3);
            return 0;
        }
        last = now;
        since = age;
        return amount;
    }

    /** Con qué se le ha pegado: ese Hatsu, eso que lleva en la mano o lo que haya volado hasta él. */
    static String with(ServerPlayer p, DamageSource source) {
        if (HatsuTechnique.isCasting()) return "hatsu:" + HatsuTechnique.casting();
        if (source.getDirectEntity() != null && source.getDirectEntity() != p) return "flies:" + BuiltInRegistries.ENTITY_TYPE.getKey(source.getDirectEntity().getType());
        return "hand:" + BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem());
    }

    @Override
    public String phase() { return last; }
}
