package com.myhunterxh.race.piece;

import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.PartKind;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.items.BloodVialItem;
import com.myhunterxh.items.HuntGrade;
import com.myhunterxh.items.HuntPartItem;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.FleshItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

/** De qué se hace una pieza. La nota sale de lo que se use: por eso cada cosa sabe también la suya. */
public sealed interface Need {

    /** ¿Vale eso? */
    boolean accepts(ItemStack stack);

    ItemStack icon();

    /** Uno que vale, con esa nota. */
    ItemStack sample(Grade grade);

    Component label();

    /** Dónde se consigue. */
    Component where();

    /** La nota de lo que se use. Lo que no lleve ninguna cuenta como lo peor. */
    static Grade gradeOf(ItemStack stack) {
        Grade own = HuntGrade.of(stack);
        return own == null ? Grade.D : own;
    }

    /** Una parte de una presa. {@code strong}: solo de una presa que se defienda. */
    record Part(PartKind kind, boolean strong) implements Need {

        private static final int STRONG = 20;

        @Override
        public boolean accepts(ItemStack stack) {
            if (!(stack.getItem() instanceof HuntPartItem part) || !kind.accepts(part.kind())) return false;
            return !strong || isStrong(stack);
        }

        /** ¿Es de una presa que se defiende? */
        public static boolean isStrong(ItemStack stack) {
            Prey prey = PreyBook.byId(HuntPartItem.preyOf(stack));
            return prey != null && (prey.big() || prey.level() >= STRONG);
        }

        @Override
        public ItemStack icon() { return new ItemStack(ModItems.HUNT_PARTS.get(kind).get()); }

        /** De la primera presa del cuaderno que la dé y llegue a esa nota. */
        @Override
        public ItemStack sample(Grade grade) {
            for (Prey prey : PreyBook.all()) {
                if (!prey.parts().contains(kind) || strong && !prey.big() && prey.level() < STRONG) continue;
                if (prey.big() || Grade.ceiling(prey.level()).atLeast(grade)) return HuntPartItem.create(kind, prey.id(), grade, 1);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public Component label() { return Component.translatable(kind.key()); }

        @Override
        public Component where() { return Component.translatable("piece.myhunterxh.where.part" + (strong ? ".strong" : "")); }
    }

    /** Un vial de sangre: de un animal o un monstruo, de una persona o de alguien con Nen. La de quien lleva Nen vale por la de cualquier persona. */
    record Blood(Flesh from) implements Need {

        @Override
        public boolean accepts(ItemStack stack) {
            Flesh own = com.myhunterxh.race.Blood.of(stack);
            return own != null && (from == Flesh.MONSTER ? own == Flesh.MONSTER : own.ordinal() >= from.ordinal());
        }

        @Override
        public ItemStack icon() { return new ItemStack(ModItems.BLOOD_VIAL.get()); }

        @Override
        public ItemStack sample(Grade grade) {
            return BloodVialItem.create(from == Flesh.MONSTER ? EntityType.ENDER_DRAGON : from == Flesh.PERSON ? EntityType.VILLAGER : Flesh.someone(), 1, grade);
        }

        @Override
        public Component label() { return Component.translatable("piece.myhunterxh.blood." + (from == Flesh.MONSTER ? "beast" : from == Flesh.PERSON ? "person" : "nen")); }

        @Override
        public Component where() { return Component.translatable("piece.myhunterxh.where.blood"); }
    }

    /** Agua de un sitio concreto. */
    record Spring(Water water) implements Need {

        @Override
        public boolean accepts(ItemStack stack) { return stack.is(water.item()); }

        @Override
        public ItemStack icon() { return new ItemStack(water.item()); }

        @Override
        public ItemStack sample(Grade grade) { return water.bottle(grade); }

        @Override
        public Component label() { return icon().getHoverName(); }

        @Override
        public Component where() { return Component.translatable("origin.myhunterxh.water_" + water.id); }
    }

    /** Un trozo de carne, de esa clase o de una mejor. */
    record Meat(Flesh kind) implements Need {

        @Override
        public boolean accepts(ItemStack stack) { return stack.getItem() instanceof FleshItem meat && meat.kind().ordinal() >= kind.ordinal(); }

        @Override
        public ItemStack icon() { return new ItemStack(kind.item()); }

        @Override
        public ItemStack sample(Grade grade) {
            return kind.piece(kind == Flesh.MONSTER ? EntityType.WARDEN : kind == Flesh.PERSON ? EntityType.VILLAGER : Flesh.someone(), grade);
        }

        @Override
        public Component label() { return icon().getHoverName(); }

        @Override
        public Component where() { return Component.translatable("piece.myhunterxh.where.meat"); }
    }
}
