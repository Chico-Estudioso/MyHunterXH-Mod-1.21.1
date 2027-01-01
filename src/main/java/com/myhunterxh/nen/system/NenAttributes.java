package com.myhunterxh.nen.system;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.NenTier;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * <b>Bonus pasivo de combate por ser usuario de Nen.</b> Por fin "ser Cazador con Nen" te hace más
 * fuerte de base, no solo al usar técnicas. Escala con el <b>Tier</b> (nivel) y con la <b>fracción de
 * aura</b> actual: pleno con el aura llena, reducido (con un suelo del 30%) cuando el aura está baja —
 * premia mantener el aura cargada.
 *
 * <ul>
 *   <li><b>Vida máxima</b>: depende SOLO del tier (estable, no oscila con el aura).</li>
 *   <li><b>Daño, armadura, dureza y resistencia a empuje</b>: escalan con tier × fracción de aura.</li>
 *   <li><b>Puño</b>: con la mano vacía y en Ten, Ryu o Ren, lo que diga {@link Weight#fist}.</li>
 * </ul>
 *
 * <p>Se actualiza por tick (servidor) con modificadores de id estable; solo re-aplica cuando el valor
 * cambia de forma apreciable, así que el coste es mínimo y la vida no parpadea.
 */
public final class NenAttributes {

    private NenAttributes() {}

    private static final ResourceLocation HP_ID = MyHunterXH.id("nen_passive_health");
    private static final ResourceLocation DMG_ID = MyHunterXH.id("nen_passive_damage");
    private static final ResourceLocation ARMOR_ID = MyHunterXH.id("nen_passive_armor");
    private static final ResourceLocation TOUGH_ID = MyHunterXH.id("nen_passive_toughness");
    private static final ResourceLocation KB_ID = MyHunterXH.id("nen_passive_knockback");
    /** Lo que suma el aura al puñetazo de quien juega. */
    private static final ResourceLocation FIST_ID = MyHunterXH.id("nen_fist");

    /** Recalcula y aplica el bonus pasivo (o lo quita si no hay Nen). Barato si nada cambia. */
    public static void update(LivingEntity entity, INenCapability cap) {
        if (cap == null || !cap.isNenUnlocked()) {
            clear(entity);
            return;
        }
        int tier = NenTier.fromLevel(cap.getHunterLevel()).ordinal() + 1; // 1..4
        float maxA = cap.getMaxAura();
        float frac = maxA > 0 ? Math.max(0f, Math.min(1f, cap.getCurrentAura() / maxA)) : 0f;
        double scale = 0.30 + 0.70 * frac; // suelo 30%, pleno 100%

        // Vida: solo por tier (estable, sin parpadeo al variar el aura).
        set(entity, Attributes.MAX_HEALTH, HP_ID, tier * 2.0);
        // Ofensiva/defensiva: tier × fracción de aura.
        set(entity, Attributes.ATTACK_DAMAGE, DMG_ID, tier * 0.5 * scale);
        set(entity, Attributes.ARMOR, ARMOR_ID, tier * 1.5 * scale);
        set(entity, Attributes.ARMOR_TOUGHNESS, TOUGH_ID, tier * 1.0 * scale);
        set(entity, Attributes.KNOCKBACK_RESISTANCE, KB_ID, tier * 0.05 * scale);
        // El puño: con la mano vacía y una postura que lleve aura al golpe.
        if (entity instanceof Player p && p.getMainHandItem().isEmpty() && Weight.hasAuraInFists(cap)) set(entity, Attributes.ATTACK_DAMAGE, FIST_ID, Weight.fist(cap.getHunterLevel()));
        else remove(entity, Attributes.ATTACK_DAMAGE, FIST_ID);
    }

    /** Lo que le está sumando ahora mismo el aura a sus puños: nada si lleva algo en la mano. */
    static double fistNow(LivingEntity entity) {
        AttributeInstance hits = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeModifier fist = hits == null ? null : hits.getModifier(FIST_ID);
        return fist == null ? 0 : fist.amount();
    }

    /** Lo que quitaría de un puñetazo entero con aura, lleve lo que lleve ahora en la mano. */
    static double punch(Player p, INenCapability cap) {
        AttributeInstance hits = p.getAttribute(Attributes.ATTACK_DAMAGE);
        if (hits == null) return 0;
        double flat = hits.getBaseValue() + Weight.fist(cap.getHunterLevel()), more = 1, whole = 1;
        for (AttributeModifier m : hits.getModifiers()) {
            if (m.is(Item.BASE_ATTACK_DAMAGE_ID) || m.is(FIST_ID)) continue;
            switch (m.operation()) {
                case ADD_VALUE -> flat += m.amount();
                case ADD_MULTIPLIED_BASE -> more += m.amount();
                case ADD_MULTIPLIED_TOTAL -> whole *= 1 + m.amount();
            }
        }
        return flat * more * whole;
    }

    /** Quita todos los modificadores pasivos del Nen (logout, pérdida de Nen). */
    public static void clear(LivingEntity entity) {
        remove(entity, Attributes.MAX_HEALTH, HP_ID);
        remove(entity, Attributes.ATTACK_DAMAGE, DMG_ID);
        remove(entity, Attributes.ATTACK_DAMAGE, FIST_ID);
        remove(entity, Attributes.ARMOR, ARMOR_ID);
        remove(entity, Attributes.ARMOR_TOUGHNESS, TOUGH_ID);
        remove(entity, Attributes.KNOCKBACK_RESISTANCE, KB_ID);
    }

    /** Pone el modificador {@code id} al valor {@code amount} (ADD_VALUE), solo si cambió de forma apreciable. */
    private static void set(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id, double amount) {
        AttributeInstance inst = entity.getAttribute(attr);
        if (inst == null) return;
        AttributeModifier existing = inst.getModifier(id);
        if (existing != null) {
            if (Math.abs(existing.amount() - amount) < 0.04) return; // sin cambio relevante
            inst.removeModifier(id);
        }
        inst.addPermanentModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
    }

    private static void remove(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id) {
        AttributeInstance inst = entity.getAttribute(attr);
        if (inst != null) inst.removeModifier(id);
    }
}
