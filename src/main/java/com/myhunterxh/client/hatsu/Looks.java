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
            Map.entry("smoky_jail", new JailFx()),
            Map.entry("nen_ball", new BallFx()), Map.entry("nen_punch_ranged", new PunchFx()), Map.entry("nen_volley", new VolleyFx()), Map.entry("star_rain", new StarRainFx()), Map.entry("rose_bomb", new RoseFx()),
            Map.entry("blood_lance", new LanceFx()), Map.entry("ripper_cyclotron", new DiscFx()), Map.entry("double_orb", new OrbsFx()), Map.entry("nen_wave", new WaveFx()), Map.entry("aura_radiation", new SunFx()),
            Map.entry("flame_field", new FlameFx()), Map.entry("nen_absorption", new AbsorbFx()), Map.entry("medical_nen", new MedicalFx()), Map.entry("devils_gallery", new GalleryFx()),
            Map.entry("skin_fortification", new MountainFx()), Map.entry("nen_roar", new RoarFx()), Map.entry("aura_ward", new BarrageFx()), Map.entry("chain_lightning", new ChainFx()), Map.entry("frost_nova", new FrostFx()),
            Map.entry("muscle_reinforce", new MuscleFx()), Map.entry("cookie_heal", new CookieFx()), Map.entry("nen_regen_boost", new CuffsFx()), Map.entry("electric_dash", new DashFx()), Map.entry("speed_burst", new SpeedFx()),
            Map.entry("blink_step", new BlinkFx()),
            Map.entry("pin_needle", new PinFx()), Map.entry("needle_curse", new NeedleFx()), Map.entry("hypnotic_needle", new HypnoFx()), Map.entry("puppeteer_dance", new StringsFx()), Map.entry("spiritual_message", new GuidedFx()),
            Map.entry("spore_cloud", new SporeFx()), Map.entry("scale_powder", new ScaleFx()), Map.entry("texture_surprise", new VeilFx()), Map.entry("nen_insight", new MidasFx()), Map.entry("nen_vision", new VisionFx()),
            Map.entry("nen_whisper", new VoidFx()), Map.entry("nen_copy", new BookFx()), Map.entry("aura_reading", new ReadFx()), Map.entry("gallery_fake", new BlockFx()), Map.entry("copy_object", new TwinFx()),
            Map.entry("rayo_vital", new LifeRayFx()), Map.entry("control_sangre", new BloodFx()), Map.entry("brazo_cable", new CableFx()), Map.entry("marea", new TideFx()), Map.entry("aullido", new HowlFx()), Map.entry("bandada", new FlockFx()),
            Map.entry("niebla_roja", new MistFx()), Map.entry("canon_nucleo", new CannonFx()), Map.entry("burbuja", new BubbleFx()), Map.entry("desgarro", new RendFx()), Map.entry("dentellada", new BiteFx()), Map.entry("mollogones", new LimbsFx()),
            Map.entry("whirl_kick", new WhirlKickFx()), Map.entry("ember_fists", new EmberFx()), Map.entry("eight_nodes", new NodesFx()), Map.entry("node_fist", new NodeFistFx()), Map.entry("sixty_four", new SeriesFx()),
            Map.entry("aura_whirl", new WhirlFx()), Map.entry("aura_scalpel", new ScalpelFx()), Map.entry("perfect_pulse", new PulseFx()),
            Map.entry("aura_web", new WebFx()), Map.entry("bone_thorns", new ThornsFx()), Map.entry("iron_dust", new IronFx()), Map.entry("spider_gold", new GoldFx()), Map.entry("scale_model", new ModelFx()), Map.entry("branches", new BranchesFx()),
            Map.entry("mist_field", new MistFieldFx()), Map.entry("open_sea", new OpenSeaFx()), Map.entry("element_lord", new ElementLordFx()), Map.entry("life_thread", new LifeThreadFx()), Map.entry("mole", new MoleFx()), Map.entry("mirages", new MiragesFx()),
            Map.entry("living_ink", new LivingInkFx()), Map.entry("paper_folding", new PaperFoldingFx()), Map.entry("three_beast_flute", new BeastFluteFx()),
            Map.entry("two_in_one", new TwoInOneFx()), Map.entry("blood_rite", new BloodRiteFx()), Map.entry("five_hearts", new FiveHeartsFx()));

    /** Null si todavía no tiene el suyo. */
    public static HatsuFx of(String technique) { return ALL.get(technique); }

    public static java.util.Set<String> all() { return ALL.keySet(); }
}
