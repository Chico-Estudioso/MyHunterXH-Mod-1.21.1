package com.myhunterxh.tomb;

import com.myhunterxh.tomb.TombPlan.Gallery;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Lo que dice un papel sobre una galería. Lo lee del plano, así que siempre es verdad. */
public final class Notes {

    /** Cuántas maneras hay de decir lo mismo. */
    private static final int WAYS = 2;
    private static final String[] SIDE = {"left", "middle", "right"};

    private Notes() {}

    /** Por dónde se pasa esa galería. */
    public static MutableComponent of(Gallery g, int way) {
        String key = "note." + g.kind.id() + (g.kind == TombPlan.Kind.SLABS || g.kind == TombPlan.Kind.AIR ? g.answer(0) == g.answer(1) ? ".one" : ".two" : "") + "." + (1 + Math.floorMod(way, WAYS));
        return switch (g.kind) {
            case SLABS, AIR -> g.answer(0) == g.answer(1) ? Tombs.tr(key, by(g.answer(0))) : Tombs.tr(key, by(g.answer(0)), by(g.answer(1)));
            case DARTS -> Tombs.tr(key, dart(g, 0), dart(g, 1), dart(g, 2));
            case DOORS -> Tombs.tr(key, Tombs.tr("door." + SIDE[g.answer(0)]));
            case CUBE -> Tombs.tr(key, nook(g, 0), nook(g, 1), nook(g, 2));
            case BARE -> Tombs.tr("note.bare");
        };
    }

    private static Component by(int side) { return Tombs.tr("by." + SIDE[side]); }
    private static Component dart(Gallery g, int i) { return Tombs.tr(g.answer(i) == 1 ? "do.crouch" : "do.jump"); }
    private static Component nook(Gallery g, int i) { return Tombs.tr("nook." + (g.answer(i) == 0 ? "left" : "right")); }
}
