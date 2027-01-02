package com.myhunterxh.race;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.InHandler;
import com.myhunterxh.nen.system.ClanAttributes;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.network.RaceLookPacket;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.race.gift.BloodDebt;
import com.myhunterxh.race.gift.Moon;
import com.myhunterxh.race.gift.Puddles;
import com.myhunterxh.race.gift.Taste;
import com.myhunterxh.race.gift.WaterWalk;
import com.myhunterxh.race.piece.Change;
import com.myhunterxh.race.piece.Pieces;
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

    private static final ResourceLocation STRIDE = MyHunterXH.id("race_stride"), LIGHT = MyHunterXH.id("race_light"), SWIM = MyHunterXH.id("race_swim");
    /** La visión de quien ve a oscuras. Se renueva antes de que Minecraft empiece a hacerla parpadear. */
    private static final int SIGHT = 300, SIGHT_EVERY = 40;

    private Races() {}

    public static Race of(LivingEntity who) { return who instanceof Player p ? NenCapabilityProvider.get(p).race().race() : Race.HUMANA; }

    // ── Cambiar de raza ───────────────────────────────────────────────────────

    /** Pasa a ser de esa raza. Solo las personas tienen linaje: cualquier otra se queda sin él. */
    public static void become(ServerPlayer p, Race race, HunterClan clan) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.race().is(race)) {
            Births.forget(p, cap);
            Taste.clear(p);
        }
        List<String> bar = List.copyOf(cap.getEquippedHatsus());
        cap.race().setRace(race);
        // Un autómata lleva nueve. Quien deja de serlo pierde la novena ranura, no el Hatsu: lo sigue sabiendo.
        cap.setEquippedHatsus(bar.subList(0, Math.min(bar.size(), Loadout.slots(cap))));
        cap.setHunterClan(race == Race.HUMANA ? clan : HunterClan.NONE);
        ClanAttributes.apply(p, cap.getHunterClan());
        // A cada raza se le dan mejor y peor unos atributos.
        NenProgression.recalculate(cap);
        cap.setCurrentAura(Math.min(cap.getCurrentAura(), cap.getMaxAura()));
        HunterAttributes.apply(p, cap);
        NenCapabilityProvider.sync(p);
        refresh(p);
    }

    /** Ha cambiado algo de su cuerpo: se le nota ya, y se lo cuenta a todos. */
    public static void refresh(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        attributes(p, cap.race());
        see(p, cap);
        share(p, false);
    }

    /** Lo mismo, sin tocarle el cuerpo: ha cambiado algo que se le ve. */
    public static void share(ServerPlayer p) { share(p, false); }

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
    public static boolean isDaylight(Level level) {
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
        RaceState s = cap.race();
        double own = switch (s.race()) {
            case VAMPIRO -> isInSun(p) ? eased(c.raceSunAura.get(), s.worth(Change.PIEL)) : 1;
            case AGUA -> s.wet() > 0 ? c.raceWetAura.get() : isDry(p) ? eased(c.raceDryAura.get(), s.worth(Change.HUMEDAD)) : 1;
            case CANIBAL -> Taste.AURA.isOn(p) ? c.raceMealAura.get() : 1;
            default -> 1;
        };
        return (float) (own * Pieces.auraFactor(p, s));
    }

    /** Lo que queda de una pega cuando una pieza la suaviza. */
    private static double eased(double factor, double by) { return 1 - (1 - factor) * (1 - by); }

    /** ¿Le vuelve la vida sola con el estómago lleno? */
    public static boolean healsAlone(Player p) {
        Race race = of(p);
        return race != Race.AUTOMATA && !(race == Race.VAMPIRO && isInSun(p)) && !p.hasEffect(ModEffects.TORN);
    }

    /** ¿Le resbala ese efecto? */
    static boolean refuses(LivingEntity who, Holder<MobEffect> effect) {
        return of(who) == Race.AUTOMATA && (effect.is(MobEffects.POISON) || effect.is(MobEffects.HUNGER)) || effect.is(MobEffects.POISON) && Taste.VENENO.isOn(who);
    }

    /** ¿Respira bajo el agua? */
    static boolean hasNoNeedOfAir(LivingEntity who) {
        Race race = of(who);
        return race == Race.AUTOMATA || race == Race.AGUA || Taste.AGUA.isOn(who);
    }

    /** Un hombre lobo con luna llena no puede esconder su aura. Se lo dice si lo intenta. */
    public static boolean cannotHide(LivingEntity who, INenCapability cap) {
        if (!(who instanceof ServerPlayer p) || !cap.race().is(Race.LOBO) || !isFullMoon(p.level())) return false;
        if (cap.race().worth(Change.LUNA) > 0 && cap.race().canHideFromMoon(p.level().getGameTime())) return false;
        p.displayClientMessage(Component.translatable("race.myhunterxh.moon.cannot_hide"), true);
        return true;
    }

    // ── Comer ─────────────────────────────────────────────────────────────────

    /**
     * Lo que le alimenta de verdad eso que se está comiendo. Lo que se come aunque no haya hambre (una manzana dorada, un preparado) es un
     * remedio, no una comida: a nadie le cambia.
     */
    public static FoodProperties meal(Player p, ItemStack stack, FoodProperties food) {
        RaceState s = NenCapabilityProvider.get(p).race();
        Race race = s.race();
        if (race != Race.LOBO && race != Race.CANIBAL || food.canAlwaysEat()) return food;
        if (stack.getItem() instanceof FleshItem) return part(food, 1 - s.worth(Change.CARNE_MENOS));
        NenConfig c = NenConfig.COMMON;
        if (race == Race.LOBO) return part(food, stack.is(MEAT) ? 1 + s.worth(Change.CARNIVORO) : c.raceWolfMeal.get() * (1 - s.worth(Change.RESTO)));
        if (stack.is(Items.ROTTEN_FLESH)) return new FoodProperties(food.nutrition(), food.saturation(), false, food.eatSeconds(), food.usingConvertsTo(), List.of());
        int sick = c.raceSickSeconds.get() * 20;
        if (sick > 0 && !p.level().isClientSide()) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, sick, 0, false, true));
        return part(food, eased(c.raceCannibalMeal.get(), s.worth(Change.ESTOMAGO)));
    }

    private static FoodProperties part(FoodProperties food, double part) {
        if (part == 1) return food;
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
        if (race == Race.VAMPIRO) BloodDebt.tick(p, state);
        if (race == Race.AGUA) {
            WaterWalk.tick(p, state);
            Puddles.tick(p, state);
        }
        if (p.tickCount % SIGHT_EVERY == 0) {
            see(p, cap);
            double part = Pieces.mends(p, state);
            if (part > 0 && p.getHealth() < p.getMaxHealth()) p.heal((float) (p.getMaxHealth() * part));
        }
        if (p.tickCount % 20 != 0) return;
        state.stand(p.position());
        Births.tick(p, cap);
        attributes(p, state);
        if (race == Race.AGUA) soak(p, state);
        if (race == Race.LOBO) Moon.tick(p, state);
        if (race == Race.LOBO && isFullMoon(p.level())) unveil(p, cap);
        if (state.takeDirty()) PacketDistributor.sendToPlayer(p, RaceLookPacket.own(p, false));
    }

    /** Se empapa en el agua y bajo la lluvia, y luego se va secando; en un sitio seco, tres veces antes. */
    private static void soak(ServerPlayer p, RaceState state) {
        if (p.isInWaterRainOrBubble() || WaterWalk.isOn(p)) state.setWet(RaceState.SOAKED);
        else if (state.wet() > 0) state.setWet(state.wet() - RaceState.SOAKED / (double) NenConfig.COMMON.raceWetSeconds.get() * (isDry(p) ? 3 : 1));
    }

    /** Sale la luna y estaba escondido: deja de estarlo, o aguanta lo que le dé su pieza. */
    private static void unveil(ServerPlayer p, INenCapability cap) {
        RaceState state = cap.race();
        long now = p.level().getGameTime();
        int rest = NenConfig.COMMON.racePieceMoonRest.get() * 20;
        if (!ZetsuHandler.isSuppressed(cap) && !InHandler.isReady(cap)) {
            state.leaveMoon(now, rest);
            return;
        }
        double most = state.worth(Change.LUNA);
        if (most > 0 && state.hideFromMoon((int) Math.round(most), now, rest)) return;
        boolean hidden = ZetsuHandler.deactivate(p, cap);
        if (InHandler.isReady(cap)) hidden |= InHandler.toggle(p, cap);
        if (!hidden) return;
        p.displayClientMessage(Component.translatable("race.myhunterxh.moon.rises"), true);
        NenCapabilityProvider.sync(p);
    }

    /** Un vampiro lejos del sol ve a oscuras, y quien haya comido carne de enderman o lleve una pieza de ver, mientras le quede aura. */
    private static void see(ServerPlayer p, INenCapability cap) {
        double least = cap.race().worth(Change.VER);
        boolean sees = cap.race().is(Race.VAMPIRO) && !isInSun(p) || Taste.NOCHE.isOn(p) || least > 0 && cap.getCurrentAura() > cap.getMaxAura() * least;
        if (sees) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, SIGHT, 0, true, false, false));
        else forgetSight(p);
    }

    /** Quita la visión que dan la raza y sus piezas, y solo esa. */
    private static void forgetSight(ServerPlayer p) {
        MobEffectInstance sight = p.getEffect(MobEffects.NIGHT_VISION);
        if (sight != null && sight.isAmbient() && !sight.isVisible() && sight.getDuration() <= SIGHT) p.removeEffect(MobEffects.NIGHT_VISION);
    }

    /** Lo que cambia de su cuerpo. Se puede llamar las veces que se quiera. */
    static void attributes(ServerPlayer p, RaceState state) {
        NenConfig c = NenConfig.COMMON;
        set(p, Attributes.MOVEMENT_SPEED, STRIDE, state.is(Race.LOBO) ? c.raceStride.get() + Moon.stride(p) : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(p, Attributes.MOVEMENT_SPEED, LIGHT, Taste.LIGERO.isOn(p) ? c.raceMealStride.get() : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(p, NeoForgeMod.SWIM_SPEED, SWIM, state.is(Race.AGUA) ? c.raceSwim.get() : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        for (Pieces.Body b : Pieces.BODY) set(p, b.what(), b.id(), state.worth(b.change()) * b.factor(), b.how());
        set(p, Attributes.STEP_HEIGHT, Pieces.STEP, state.worth(Change.ORUGAS) > 0 ? Pieces.STEP_MORE : 0, AttributeModifier.Operation.ADD_VALUE);
    }

    /** Le deja ese cambio con ese nombre, y solo uno; con 0, se lo quita. */
    public static void set(ServerPlayer p, Holder<Attribute> what, ResourceLocation id, double amount, AttributeModifier.Operation how) {
        AttributeInstance own = p.getAttribute(what);
        if (own == null) return;
        AttributeModifier was = own.getModifier(id);
        if ((was == null ? 0 : was.amount()) == amount) return;
        own.removeModifier(id);
        if (amount != 0) own.addTransientModifier(new AttributeModifier(id, amount, how));
    }
}
