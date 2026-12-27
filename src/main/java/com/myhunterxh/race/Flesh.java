package com.myhunterxh.race;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.items.HuntGrade;
import com.myhunterxh.nameless.Echoes;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * La carne de la que viven los caníbales: de quién sale y cuánto alimenta. Alimenta más la de quien lleva Nen, luego la de cualquier persona y,
 * lo que menos, la de un monstruo. A nadie de la historia, ni a su clan, ni a un eco se le come: no están en la lista.
 */
public enum Flesh {
    MONSTER, PERSON, NEN;

    private static final List<String> PEOPLE = List.of("villager", "wandering_trader", "pillager", "vindicator", "evoker", "illusioner", "witch");
    private static final List<String> MONSTERS = List.of("zombie", "husk", "drowned", "zombie_villager", "zombified_piglin", "piglin", "piglin_brute", "creeper",
            "spider", "cave_spider", "enderman", "phantom", "guardian", "elder_guardian", "hoglin", "zoglin", "ravager", "ghast", "warden");
    /** Quien no lleva Nen en el mod. Los que sí, salen de {@link PreyBook}: son los mismos a los que se registra. */
    private static final List<String> COMMONERS = List.of("aldeano_cazador", "comerciante_ambulante", "mercader_tematico", "mercado_negro", "periodista",
            "estudiante_medicina", "maton_callejero", "mafioso_armado", "guardia_mafia");

    private static Map<String, Flesh> all;

    /** Todas las criaturas de las que se saca, por su nombre de registro. */
    public static Map<String, Flesh> all() {
        if (all == null) {
            Map<String, Flesh> out = new LinkedHashMap<>();
            for (String id : MONSTERS) out.put("minecraft:" + id, MONSTER);
            for (String id : PEOPLE) out.put("minecraft:" + id, PERSON);
            for (String id : COMMONERS) if (ModWorldNpcs.npcDef(id) != null) out.put("myhunterxh:" + id, PERSON);
            for (Prey prey : PreyBook.all()) if (prey.kind() == Prey.Kind.PERSON) out.put(prey.id(), NEN);
            all = Collections.unmodifiableMap(out);
        }
        return all;
    }

    /** La que da, o null. Un monstruo de otro mod da la de monstruo, aunque no cuente para la lista. */
    public static Flesh of(LivingEntity who) {
        if (StoryEncounters.belongsToStory(who) || Echoes.isEcho(who)) return null;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(who.getType());
        Flesh known = all().get(id.toString());
        if (known != null) return known;
        boolean foreign = !id.getNamespace().equals("minecraft") && !id.getNamespace().equals("myhunterxh");
        return foreign && who instanceof Monster ? MONSTER : null;
    }

    public Item item() {
        Supplier<? extends Item> own = switch (this) {
            case MONSTER -> ModItems.FLESH_MONSTER;
            case PERSON -> ModItems.FLESH_PERSON;
            case NEN -> ModItems.FLESH_NEN;
        };
        return own.get();
    }

    /** Un trozo, que recuerda de quién era y lo que valía. */
    public ItemStack piece(EntityType<?> from, Grade grade) {
        ItemStack stack = new ItemStack(item());
        FleshItem.setFrom(stack, BuiltInRegistries.ENTITY_TYPE.getKey(from).toString());
        HuntGrade.set(stack, grade);
        return stack;
    }

    /** Alguien que lleve Nen. */
    public static EntityType<?> someone() {
        for (Map.Entry<String, Flesh> e : all().entrySet()) if (e.getValue() == NEN) return BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(e.getKey()));
        throw new IllegalStateException("Nadie lleva Nen");
    }

    /** Parte de la vida que devuelve comérsela. */
    public double heal() {
        NenConfig c = NenConfig.COMMON;
        return (switch (this) {
            case MONSTER -> c.raceFleshMonster;
            case PERSON -> c.raceFleshPerson;
            case NEN -> c.raceFleshNen;
        }).get();
    }

    /** Cómo se llama esa criatura. */
    static Component nameOf(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? Component.literal(id)
                : BuiltInRegistries.ENTITY_TYPE.getOptional(key).map(EntityType::getDescription).orElse(Component.literal(id));
    }
}
