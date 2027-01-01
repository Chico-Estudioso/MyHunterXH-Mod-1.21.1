package com.myhunterxh.weapon;

import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hunt.Wound;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Las cuatro armas de Nen. Ninguna pega más que una espada de diamante: se llevan por lo que hace cada una con el Shu puesto. Lo que hace vive en
 * {@link ArmItem} y {@link ArmEvents}; sus números, en {@code NenConfig}, sección {@code arms}.
 */
public enum Arm {
    /** Lenta y larga: cada corte deja sangrando a todo el que pille. */
    GUADANA("war_scythe", 10, 0.85, 1, 900, Wound.BLADE, 0x9C2A3A),
    /** Rápida. Quien para un golpe a tiempo suelta el siguiente corte a distancia. */
    KATANA("katana", 6, 1.8, 0, 700, Wound.BLADE, 0xD8E4F4),
    /** Engancha de lejos y trae; agachado, le quita a uno lo que lleve en la mano. */
    CADENA("weighted_chain", 6, 1.2, 1.5, 800, Wound.BLUNT, 0xA8B0C4),
    /** Aparta a varios, devuelve lo que le tiran y, abierto, frena la caída. */
    ABANICO("war_fan", 5, 1.7, 0, 600, Wound.BLUNT, 0xF0C050);

    public final String id;
    /** El daño de un golpe entero y los que da por segundo, como salen en su ficha. */
    public final double damage, speed;
    /** Bloques que llega de más. */
    public final double reach;
    public final int uses;
    public final Wound wound;
    public final int color;

    Arm(String id, double damage, double speed, double reach, int uses, Wound wound, int color) {
        this.id = id;
        this.damage = damage;
        this.speed = speed;
        this.reach = reach;
        this.uses = uses;
        this.wound = wound;
        this.color = color;
    }

    public Item item() { return ModItems.ARMS.get(this).get(); }

    public Component label() { return Component.translatable("item.myhunterxh." + id); }

    public static @Nullable Arm of(ItemStack stack) { return stack.getItem() instanceof ArmItem item ? item.arm : null; }

    /** ¿Ha sabido ya hacer lo suyo con ella? */
    public boolean isUsed(INenCapability cap) { return (cap.getArmsUsed() & 1 << ordinal()) != 0; }

    /** La que empuña con el aura puesta, o null: sin Shu es un arma corriente. */
    public static @Nullable Arm awake(Player p) { return of(p.getMainHandItem()) instanceof Arm arm && ArmItem.isCoated(p, p.getMainHandItem()) ? arm : null; }
}
