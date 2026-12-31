package com.myhunterxh.client.hatsu;

import java.util.Map;

/** Qué dibujo le toca a cada técnica. Las que no estén aquí se siguen viendo como antes. La misma lista, para el servidor, en {@code hatsu/HatsuLook}. */
public final class Looks {

    private Looks() {}

    private static final Map<String, HatsuFx> ALL = Map.ofEntries(Map.entry("jajanken_rock", new RockFx()), Map.entry("jajanken_scissors", new ScissorsFx()), Map.entry("aura_burst", new DomeFx()),
            Map.entry("big_bang_impact", new BigBangFx()), Map.entry("lightning_palm", new BoltPalmFx()), Map.entry("rhythm_echo", new DragonFx()), Map.entry("judgment_chain", new JudgmentFx()), Map.entry("nen_chain", new BindFx()),
            Map.entry("dowsing_chain", new DowsingFx()), Map.entry("bungee_gum", new GumFx()), Map.entry("bungee_pull", new GumPullFx()),
            Map.entry("deme_chan", new VacuumFx()), Map.entry("deep_purple", new DeepPurpleFx()), Map.entry("smoke_clone", new SmokeCloneFx()), Map.entry("fake_double", new FakeDoubleFx()), Map.entry("nen_barrier", new BarrierFx()),
            Map.entry("nen_shield", new ShieldFx()), Map.entry("aura_sense", new CrystalFx()), Map.entry("gravity_well", new GravityFx()), Map.entry("doctor_blythe", new BlytheFx()), Map.entry("terpsichora", new PuppetFx()),
            Map.entry("smoky_jail", new JailFx()));

    /** Null si todavía no tiene el suyo. */
    public static HatsuFx of(String technique) { return ALL.get(technique); }

    public static java.util.Set<String> all() { return ALL.keySet(); }
}
