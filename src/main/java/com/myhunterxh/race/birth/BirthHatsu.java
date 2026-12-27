package com.myhunterxh.race.birth;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuCategory;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.piece.Change;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * El Hatsu con el que nace una raza. No es de ningún tipo de Nen, así que a nadie le cuesta de más, y nadie puede enseñarlo, copiarlo ni
 * robarlo. Algunos no se pagan con aura. Cuándo se despierta y quién lo tiene, en {@link Births}.
 */
public abstract class BirthHatsu extends HatsuTechnique {

    /** De qué raza es. */
    public final Race race;

    /** El tipo solo decide con qué voz suena. */
    BirthHatsu(String id, Race race, NenType voice) {
        super(id, voice, MentorRank.PRINCIPIANTE, 0, 0, 0);
        this.race = race;
    }

    static NenConfig cfg() { return NenConfig.COMMON; }

    /** Lo que se paga por usarlo, dicho con palabras. */
    public Component price(INenCapability cap) { return Component.translatable("birth.myhunterxh." + id() + ".price", priceArgs(cap)); }

    Object[] priceArgs(INenCapability cap) { return new Object[] {Math.round(usualCost(cap))}; }

    /** Lo que se escribe en su ranura si se paga con algo más que aura: en vez de ella, o en la otra esquina si cuesta las dos cosas. */
    public String mark(INenCapability cap) { return ""; }

    /** ¿Tiene ahora con qué pagarlo, aparte del aura? Vale igual en el cliente. */
    public boolean canPay(Player p, INenCapability cap) { return true; }

    /** Segundos de espera, sin contar lo que cambien las piezas. */
    abstract int rest();

    @Override
    public final int cooldownTicks() { return rest() * 20; }

    @Override
    public int restTicks(INenCapability cap) { return (int) Math.round(cooldownTicks() * (1 + cap.race().worth(Change.NATAL_TARDA))); }

    @Override
    public final float costFor(NenType playerType) { return baseNenCost(); }

    @Override
    public HatsuCategory category() { return HatsuCategory.EXTRA; }

    @Override
    public boolean hasType() { return false; }

    @Override
    public boolean isCopyable() { return false; }

    /** Por cuánto se multiplica lo que se paga cuando no es aura: menos con maestría, y nada si le toca salir gratis. */
    final float payment(INenCapability cap) { return HatsuMastery.costMult(cap, id()); }

    /** Lo lejos que llega, con la pieza que lo alarga. */
    static double farther(INenCapability cap) { return 1 + cap.race().worth(Change.NATAL_LEJOS); }

    /** Paga con vida sin pasar nunca de un corazón. */
    static void bleed(Player p, float life) {
        if (life > 0) p.setHealth(Math.max(Math.min(p.getHealth(), cfg().birthLastLife.get().floatValue()), p.getHealth() - life));
    }

    /** ¿Le queda vida que pagar? */
    static boolean canBleed(Player p) { return p.getHealth() > cfg().birthLastLife.get(); }
}
