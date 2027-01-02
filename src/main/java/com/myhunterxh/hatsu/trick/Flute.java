package com.myhunterxh.hatsu.trick;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.ConjuredEntity.Kind;
import com.myhunterxh.entity.ConjuredEntity.Script;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenCombat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Flauta de las tres bestias. Quieto y tocando se las lleva una a una: cada vez que se pulsa, la siguiente va a por quien se mira (o adonde se mira) y hace
 * lo suyo. En cuanto quien toca da un paso se pierde eso y solo entienden órdenes para las tres: proteger, atacar o quietas. Agachado, se guardan.
 * Se corta cortándole el Nen a quien toca o acabando con las tres.
 */
public final class Flute extends Ongoing {

    public static final String ID = "three_beast_flute";

    /** Lo que entienden cuando quien toca se mueve. Por este orden van cambiando. */
    private enum Order { GUARD, ATTACK, STAY }

    private static final Kind[] BEASTS = {Kind.CERBERUS, Kind.HYDRA, Kind.GRIFFIN};
    /** Lo que se puede mover sin dejar de tocar, y los ticks quieto que hacen falta para volver a llevarlas una a una. */
    private static final double STEP = 0.35;
    private static final int STILL = 10;
    /** Entre dos golpes de la que se lleva a mano, y entre dos mordiscos de las demás. */
    private static final int REST = 100, BITE_REST = 30;
    /** Ticks que avisa antes de su golpe grande: gruñe y se queda clavada. */
    private static final int WARNING = 12;
    private static final int VENOM = 0x6FBF3F;
    private static final double RANGE = 32, HUNT = 16, NEAR = 7, SPIT = 14, DIVE = 9, MOUTHS = 2.5;

    private final List<Beast> beasts = new ArrayList<>();
    private final float power;
    private Order order = Order.GUARD;
    private Vec3 stood;
    private int still = STILL, next;

    private Flute(ServerPlayer p, float power) {
        super(p, ID, NenConfig.COMMON.trickFluteTicks.get());
        this.power = power;
        this.stood = p.position();
    }

    /** Primera vez: salen las tres. */
    public static void play(ServerPlayer p, float power) {
        Flute flute = new Flute(p, power);
        flute.begin();
        INenCapability cap = NenCapabilityProvider.get(p);
        double health = NenConfig.COMMON.trickFluteHealth.get() + cap.getHunterLevel() * NenConfig.COMMON.trickFluteHealthLevel.get();
        for (int i = 0; i < BEASTS.length; i++) {
            Beast beast = flute.new Beast(BEASTS[i]);
            beast.body = ConjuredEntity.summon(p, BEASTS[i], Tricks.beside(p, i * 70 - 70, 2.6, 1.4F, 1.6F), health, flute.left + 20, beast);
            if (beast.body == null) continue;
            flute.beasts.add(beast);
        }
        HatsuLook.blow(p, ID).out(flute.beasts.stream().map(b -> b.body).toList()).lasts(flute.left).send();
        flute.note(1.0F);
        Tricks.say(p, "flute");
    }

    /** Las siguientes veces: una orden. */
    public void press() {
        if (p.isShiftKeyDown()) {
            end();
            return;
        }
        if (still < STILL) {
            order = Order.values()[(order.ordinal() + 1) % Order.values().length];
            HatsuLook.blow(p, ID).mode(1 + BEASTS.length + order.ordinal()).lasts(left).again().send();
            Tricks.say(p, "flute_" + order.name().toLowerCase(Locale.ROOT));
            note(0.8F);
            return;
        }
        for (int i = 0; i < beasts.size(); i++) {
            Beast beast = beasts.get(next++ % beasts.size());
            if (!beast.body.isAlive()) continue;
            beast.foe = Aim.target(p, RANGE);
            beast.place = beast.foe == null ? Aim.ground(p, RANGE) : null;
            HatsuLook.Blow sent = HatsuLook.blow(p, ID).mode(1 + List.of(BEASTS).indexOf(beast.kind)).lasts(left).again();
            (beast.foe == null ? sent.at(beast.place) : sent.on(beast.foe)).send();
            Component who = Component.translatable("trick.myhunterxh.beast." + beast.kind.name().toLowerCase(Locale.ROOT));
            if (beast.foe == null) Tricks.say(p, "flute_goes", who);
            else Tricks.say(p, "flute_hunts", who, beast.foe.getDisplayName());
            note(1.0F + 0.2F * (next % 3));
            return;
        }
    }

    private void note(float pitch) { Tricks.sound(p, "block.note_block.flute", 1.2F, pitch); }

    @Override
    protected boolean tick() {
        beasts.removeIf(b -> b.body.isRemoved() || !b.body.isAlive());
        if (beasts.isEmpty() || NenControl.isSilenced(p) || NenCombat.isLockedOut(NenCapabilityProvider.get(p))) return false;
        if (p.position().distanceToSqr(stood) > STEP * STEP) {
            if (still >= STILL && beasts.stream().anyMatch(Beast::isLed)) Tricks.say(p, "flute_lost");
            stood = p.position();
            still = 0;
            beasts.forEach(Beast::free);
        } else if (++still >= STILL && left % 25 == 0) { // se oye que está tocando
            note(new float[] {1.0F, 1.2F, 1.5F, 1.33F}[left / 25 % 4]);
            HatsuLook.sparks(ID, () -> p.serverLevel().sendParticles(ParticleTypes.NOTE, p.getX(), p.getEyeY() + 0.4, p.getZ(), 1, 0.2, 0.1, 0.2, 1));
        }
        return true;
    }

    @Override
    protected void close() {
        beasts.forEach(b -> b.body.vanish());
        HatsuLook.over(p, ID);
        Tricks.sound(p, "block.note_block.flute", 1.0F, 0.5F);
    }

    /** Una de las tres. */
    private final class Beast implements Script {

        private final Kind kind;
        private ConjuredEntity body;
        @Nullable private LivingEntity foe;
        @Nullable private Vec3 place;
        private int rest, warning;

        private Beast(Kind kind) { this.kind = kind; }

        private boolean isLed() { return foe != null || place != null; }

        private void free() {
            foe = null;
            place = null;
            warning = 0;
        }

        /** Se para, gruñe y, medio segundo después, true: ahí cae el golpe. */
        private boolean isReady(String voice) {
            if (rest > 0) return false;
            if (warning == 0) {
                warning = WARNING;
                body.windUp();
                Tricks.sound(body, voice, 1.0F, 0.7F);
            }
            body.getNavigation().stop();
            return --warning == 0;
        }

        @Override
        public boolean tick(ConjuredEntity body, ServerPlayer owner) {
            if (rest > 0) rest--;
            if (foe != null && (!foe.isAlive() || foe.level() != body.level())) free();
            if (foe != null) hunt(foe);
            else if (place != null) {
                if (body.position().distanceToSqr(place) > 4) body.getNavigation().moveTo(place.x, place.y, place.z, 1.5);
            } else pack();
            return true;
        }

        /** La llevas tú: cada una a su manera. Todas avisan: dos gruñen antes y la tercera se ve caer. */
        private void hunt(LivingEntity t) {
            float damage = NenConfig.COMMON.trickFluteSpecial.get().floatValue() * power;
            switch (kind) {
                case HYDRA -> { // escupe veneno de lejos: una bola que se puede esquivar
                    if (body.distanceTo(t) > SPIT || !body.hasLineOfSight(t)) {
                        warning = 0;
                        body.runTo(t, 1.5);
                        return;
                    }
                    body.getLookControl().setLookAt(t, 30, 30);
                    if (!isReady("entity.llama.angry")) return;
                    rest = REST;
                    spit(t, damage);
                }
                case GRIFFIN -> { // cae desde arriba y lo levanta del suelo
                    body.runTo(t, 1.7);
                    if (rest == 0 && body.onGround() && body.distanceTo(t) < DIVE && !body.reaches(t, 0.8)) {
                        Vec3 way = t.position().subtract(body.position()).scale(0.14);
                        body.setDeltaMovement(way.x, 0.55, way.z);
                    }
                    if (rest > 0 || !body.reaches(t, 0.8)) return;
                    rest = REST;
                    body.windUp();
                    if (body.strike(t, ID, damage) && !Boss.is(t)) {
                        t.setDeltaMovement(t.getDeltaMovement().add(0, 0.65, 0));
                        t.hurtMarked = true;
                    }
                }
                default -> { // tres bocas: muerde a quien le mandas y a dos más que tenga al lado
                    if (!body.reaches(t, 1)) {
                        warning = 0;
                        body.runTo(t, 1.7);
                        return;
                    }
                    if (!isReady("entity.wolf.growl")) return;
                    rest = REST;
                    body.strike(t, ID, damage);
                    Aim.near(p.serverLevel(), body.position(), MOUTHS, p).stream().filter(e -> e != t && Aim.hostile(e)).limit(2).forEach(e -> body.strike(e, ID, damage * 0.6F));
                }
            }
            Ink.draw(body, t, p);
        }

        private void spit(LivingEntity t, float damage) {
            Vec3 mouth = body.position().add(0, body.getBbHeight() * 0.8, 0), way = t.getBoundingBox().getCenter().subtract(mouth).normalize();
            body.swing(InteractionHand.MAIN_HAND, true);
            Tricks.sound(body, "entity.llama.spit", 1.0F, 0.7F);
            HatsuTechnique.asHatsu(ID, () -> NenProjectile.spawnAt(p, NenType.MANIPULATOR, damage, mouth.add(way), way.scale(0.9), false).setTypeless(true)
                    .setColorRgb(VENOM).onStrike(hit -> hit.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0))));
        }

        /** Las tres a una, con mordiscos flojos. */
        private void pack() {
            LivingEntity prey = switch (order) {
                case STAY -> null;
                case ATTACK -> nearest(HUNT);
                case GUARD -> nearest(NEAR);
            };
            if (prey == null) {
                if (order != Order.STAY && body.distanceTo(p) > 4) body.runTo(p, 1.4);
                else body.getNavigation().stop();
                return;
            }
            body.runTo(prey, 1.5);
            if (order == Order.GUARD) Ink.draw(body, prey, p); // se pone delante
            if (rest > 0 || !body.reaches(prey, 0.7)) return;
            rest = BITE_REST;
            body.strike(prey, ID, NenConfig.COMMON.trickFluteBite.get().floatValue() * power);
        }

        @Nullable
        private LivingEntity nearest(double range) {
            return Aim.near(p, range).stream().filter(e -> Aim.hostile(e) && Tricks.mayTouch(p, e)).min(Comparator.comparingDouble(body::distanceToSqr)).orElse(null);
        }
    }
}
