package com.myhunterxh.race;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.InHandler;
import com.myhunterxh.nen.system.ClanAttributes;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.network.RaceLookPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Lo que hace cada raza. Todas las reglas viven aquí: quien las aplica ({@link RaceEvents}, la comida, el aura) solo pregunta. Cambian cuándo y
 * cómo se juega, nunca cuánto se pega.
 */
public final class Races {

    /** Sitios donde la gente del agua lo pasa mal. */
    public static final TagKey<Biome> DRY = TagKey.create(Registries.BIOME, MyHunterXH.id("dry"));
    /** Lo que un hombre lobo come a gusto. */
    public static final TagKey<Item> MEAT = TagKey.create(Registries.ITEM, MyHunterXH.id("wolf_food"));

    private static final ResourceLocation STRIDE = MyHunterXH.id("race_stride"), SWIM = MyHunterXH.id("race_swim");
    /** La visión de quien ve a oscuras. Se renueva antes de que Minecraft empiece a hacerla parpadear. */
    private static final int SIGHT = 300, SIGHT_EVERY = 40;

    private Races() {}

    public static Race of(LivingEntity who) { return who instanceof Player p ? NenCapabilityProvider.get(p).race().race() : Race.HUMANA; }

    // ── Cambiar de raza ───────────────────────────────────────────────────────

    /** Pasa a ser de esa raza. Solo las personas tienen linaje: cualquier otra se queda sin él. */
    public static void become(ServerPlayer p, Race race, HunterClan clan) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.race().setRace(race);
        cap.setHunterClan(race == Race.HUMANA ? clan : HunterClan.NONE);
        ClanAttributes.apply(p, cap.getHunterClan());
        attributes(p, race);
        forgetSight(p);
        share(p, false);
    }

    /** Se lo cuenta a su dueño, con todo lo suyo, y a quien lo ve. */
    static void share(ServerPlayer p, boolean open) {
        NenCapabilityProvider.get(p).race().takeDirty();
        PacketDistributor.sendToPlayersTrackingEntity(p, RaceLookPacket.seen(p));
        PacketDistributor.sendToPlayer(p, RaceLookPacket.own(p, open));
    }

    /** Le abre su carnet. */
    public static void showCard(ServerPlayer p) { PacketDistributor.sendToPlayer(p, RaceLookPacket.own(p, true)); }

    // ── El cielo ──────────────────────────────────────────────────────────────

    /** ¿Es de día, también donde el sol no se mueve? */
    private static boolean isDaylight(Level level) {
        float turn = level.getTimeOfDay(1.0F); // 0 es mediodía
        return level.dimensionType().hasSkyLight() && (turn < 0.25F || turn > 0.75F);
    }

    /** ¿Le está dando el sol? Vale igual en el servidor y en su cliente. */
    public static boolean isInSun(Player p) {
        Level level = p.level();
        return isDaylight(level) && !level.isRaining() && level.canSeeSky(BlockPos.containing(p.getX(), p.getEyeY(), p.getZ()));
    }

    /** ¿Hay luna llena ahora mismo? Donde no pasan los días, nunca. */
    public static boolean isFullMoon(Level level) {
        return level.dimensionType().hasSkyLight() && !level.dimensionType().hasFixedTime() && level.getMoonPhase() == 0 && !isDaylight(level);
    }

    /** Noches que faltan para la luna llena; cero es esta. */
    public static int nightsToFullMoon(Level level) { return (8 - level.getMoonPhase()) % 8; }

    public static boolean isDry(Player p) { return p.level().getBiome(p.blockPosition()).is(DRY); }

    // ── Preguntas ─────────────────────────────────────────────────────────────

    /** Por cuánto se multiplica el aura que recupera. */
    public static float auraFactor(LivingEntity who, INenCapability cap) {
        if (!(who instanceof Player p)) return 1.0F;
        NenConfig c = NenConfig.COMMON;
        return switch (cap.race().race()) {
            case VAMPIRO -> isInSun(p) ? c.raceSunAura.get().floatValue() : 1.0F;
            case AGUA -> cap.race().wet() > 0 ? c.raceWetAura.get().floatValue() : isDry(p) ? c.raceDryAura.get().floatValue() : 1.0F;
            default -> 1.0F;
        };
    }

    /** ¿Le vuelve la vida sola con el estómago lleno? */
    public static boolean healsAlone(Player p) {
        Race race = of(p);
        return race != Race.AUTOMATA && !(race == Race.VAMPIRO && isInSun(p));
    }

    /** ¿Le resbala ese efecto? */
    static boolean refuses(LivingEntity who, Holder<MobEffect> effect) {
        return of(who) == Race.AUTOMATA && (effect.is(MobEffects.POISON) || effect.is(MobEffects.HUNGER));
    }

    /** ¿Respira bajo el agua? */
    static boolean hasNoNeedOfAir(LivingEntity who) {
        Race race = of(who);
        return race == Race.AUTOMATA || race == Race.AGUA;
    }

    /** Un hombre lobo con luna llena no puede esconder su aura. Se lo dice si lo intenta. */
    public static boolean cannotHide(LivingEntity who, INenCapability cap) {
        if (!(who instanceof ServerPlayer p) || !cap.race().is(Race.LOBO) || !isFullMoon(p.level())) return false;
        p.displayClientMessage(Component.translatable("race.myhunterxh.moon.cannot_hide"), true);
        return true;
    }

    // ── Comer ─────────────────────────────────────────────────────────────────

    /**
     * Lo que le alimenta de verdad eso que se está comiendo. Lo que se come aunque no haya hambre (una manzana dorada, un preparado) es un
     * remedio, no una comida: a nadie le cambia.
     */
    public static FoodProperties meal(Player p, ItemStack stack, FoodProperties food) {
        Race race = of(p);
        if (race != Race.LOBO && race != Race.CANIBAL || food.canAlwaysEat() || stack.getItem() instanceof FleshItem) return food;
        NenConfig c = NenConfig.COMMON;
        if (race == Race.LOBO) return stack.is(MEAT) ? food : part(food, c.raceWolfMeal.get());
        if (stack.is(Items.ROTTEN_FLESH)) return new FoodProperties(food.nutrition(), food.saturation(), false, food.eatSeconds(), food.usingConvertsTo(), List.of());
        int sick = c.raceSickSeconds.get() * 20;
        if (sick > 0 && !p.level().isClientSide()) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, sick, 0, false, true));
        return part(food, c.raceCannibalMeal.get());
    }

    private static FoodProperties part(FoodProperties food, double part) {
        return new FoodProperties(Math.max(1, (int) Math.round(food.nutrition() * part)), (float) (food.saturation() * part), food.canAlwaysEat(),
                food.eatSeconds(), food.usingConvertsTo(), food.effects());
    }

    // ── Repararse ─────────────────────────────────────────────────────────────

    /** Parte de la vida que le devuelve a un autómata ese metal; cero si no sirve. */
    static double repairs(ItemStack stack) {
        return stack.is(Items.IRON_INGOT) ? NenConfig.COMMON.raceRepairIron.get() : stack.is(Items.COPPER_INGOT) ? NenConfig.COMMON.raceRepairCopper.get() : 0;
    }

    // ── A cada tick ───────────────────────────────────────────────────────────

    static void tick(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        RaceState state = cap.race();
        Race race = state.race();
        // No come: la barra está siempre llena, y así corre y salta como cualquiera.
        if (race == Race.AUTOMATA && p.getFoodData().getFoodLevel() < 20) p.getFoodData().setFoodLevel(20);
        if (race == Race.LOBO) Scent.tick(p);
        if (race == Race.VAMPIRO && p.tickCount % SIGHT_EVERY == 0) {
            if (isInSun(p)) forgetSight(p);
            else p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, SIGHT, 0, true, false, false));
        }
        if (p.tickCount % 20 != 0) return;
        attributes(p, race);
        if (race == Race.AGUA) soak(p, state);
        if (race == Race.LOBO && isFullMoon(p.level())) unveil(p, cap);
        if (state.takeDirty()) PacketDistributor.sendToPlayer(p, RaceLookPacket.own(p, false));
    }

    /** Se empapa en el agua y bajo la lluvia, y luego se va secando; en un sitio seco, tres veces antes. */
    private static void soak(ServerPlayer p, RaceState state) {
        if (p.isInWaterRainOrBubble()) state.setWet(RaceState.SOAKED);
        else if (state.wet() > 0) state.setWet(state.wet() - RaceState.SOAKED / (double) NenConfig.COMMON.raceWetSeconds.get() * (isDry(p) ? 3 : 1));
    }

    /** Sale la luna y estaba escondido: deja de estarlo. */
    private static void unveil(ServerPlayer p, INenCapability cap) {
        boolean hidden = ZetsuHandler.deactivate(p, cap);
        if (InHandler.isReady(cap)) hidden |= InHandler.toggle(p, cap);
        if (!hidden) return;
        p.displayClientMessage(Component.translatable("race.myhunterxh.moon.rises"), true);
        NenCapabilityProvider.sync(p);
    }

    /** Quita la visión que da la raza, y solo esa. */
    private static void forgetSight(ServerPlayer p) {
        MobEffectInstance sight = p.getEffect(MobEffects.NIGHT_VISION);
        if (sight != null && sight.isAmbient() && !sight.isVisible() && sight.getDuration() <= SIGHT) p.removeEffect(MobEffects.NIGHT_VISION);
    }

    /** Lo que cambia de su cuerpo. Se puede llamar las veces que se quiera. */
    static void attributes(ServerPlayer p, Race race) {
        NenConfig c = NenConfig.COMMON;
        set(p, Attributes.MOVEMENT_SPEED, STRIDE, race == Race.LOBO ? c.raceStride.get() : 0);
        set(p, NeoForgeMod.SWIM_SPEED, SWIM, race == Race.AGUA ? c.raceSwim.get() : 0);
    }

    private static void set(ServerPlayer p, Holder<Attribute> what, ResourceLocation id, double amount) {
        AttributeInstance own = p.getAttribute(what);
        if (own == null) return;
        AttributeModifier was = own.getModifier(id);
        if ((was == null ? 0 : was.amount()) == amount) return;
        own.removeModifier(id);
        if (amount != 0) own.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }
}
