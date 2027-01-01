package com.myhunterxh.village.tale;

import com.myhunterxh.company.Member;
import com.myhunterxh.nen.NenType;

import java.util.Arrays;
import java.util.UUID;

/** Bilina, cuando por fin sale por la puerta y se queda en el clan de quien la dejó: una más, con su propia cara. */
public final class Wanderer {

    public static final String NAME = "Bilina";
    /** De aquí sale su cara, y por aquí se la reconoce. */
    public static final long SEED = 0x42_696C_696E_61L;
    private static final int STRONG = 45, STARS = 1;

    private Wanderer() {}

    public static Member figure(UUID owner) {
        Member m = new Member(new UUID(owner.getMostSignificantBits() ^ SEED, owner.getLeastSignificantBits() ^ SEED), NAME, SEED);
        Arrays.fill(m.attributes, STRONG);
        m.stars = STARS;
        m.type = NenType.EMITTER;
        return m;
    }
}
