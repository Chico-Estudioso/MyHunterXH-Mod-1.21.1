package com.myhunterxh.race;

import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.HuntEvents;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.items.BloodVialItem;
import com.myhunterxh.nameless.Echoes;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** De quién es la sangre de un vial y lo que vale lo que se saca de alguien, sea sangre o carne: tanto como el nivel con el que peleó. */
public final class Blood {

    /** Quien no tiene nivel vale por su vida: un aldeano, casi nada. */
    private static final float LIFE_PER_LEVEL = 4;

    private Blood() {}

    /** De qué clase es la de ese vial, o null si está vacío. La de un animal cuenta como la de un monstruo. */
    public static Flesh of(ItemStack stack) {
        String who = stack.getItem() instanceof BloodVialItem ? BloodVialItem.mob(stack) : "";
        return who.isEmpty() ? null : Flesh.all().getOrDefault(who, Flesh.MONSTER);
    }

    /** ¿Se le puede sacar? A nadie de la historia, ni a un jugador, ni a un eco. */
    public static boolean canDraw(LivingEntity who) { return !(who instanceof Player) && !StoryEncounters.belongsToStory(who) && !Echoes.isEcho(who); }

    /** La nota de lo que se saca de ese. */
    public static Grade gradeOf(LivingEntity who) {
        Prey prey = PreyBook.of(who);
        return Grade.ceiling(prey != null ? HuntEvents.levelOf(who, prey) : Math.max(FoeGrowth.level(who), (int) (who.getMaxHealth() / LIFE_PER_LEVEL)));
    }
}
