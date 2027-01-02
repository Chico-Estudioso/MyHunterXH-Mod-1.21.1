package com.myhunterxh.mentor.lesson;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.nen.technique.Mastery;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>Posturas.</b> Hacer lo que pide antes de que se acabe el tiempo, cada vez con menos. Solo pide las posturas que ya se dominan. Quien aún sabe pocas juega
 * también con encender y apagar el aura, que se puede desde el primer día: así siempre hay algo que pedir, aunque el Ren esté descansando.
 */
public final class StanceLesson extends Lesson {

    private static final int ASKS = 10;
    /** Ticks para la primera, y lo que se quita a cada una. Con solo dos cosas que pedir se sabe cuál viene: se aprieta más. */
    private static final int FIRST = 56, LESS = 3, LESS_OF_TWO = 5;
    private Order asked;
    private int until, asks, practised;

    /** Lo que puede pedir: una postura o, si no la hay, el aura encendida o apagada. */
    public record Order(@Nullable Answer stance, boolean on) {
        static final Order ON = new Order(null, true), OFF = new Order(null, false);

        static Order of(Answer stance) { return new Order(stance, true); }

        public boolean isHeld(INenCapability cap) { return stance == null ? cap.isNenActivated() == on : stance.isHeld(cap); }

        Component label() {
            return stance != null ? stance.label() : Component.translatable("lesson.myhunterxh.posturas." + (on ? "on" : "off"), Component.keybind("key.myhunterxh.toggle_aura"));
        }
    }

    StanceLesson(ServerPlayer player, AbstractNenNpc teacher) { super(player, teacher, LessonKind.POSTURAS); }

    /** Todo lo que se le puede pedir. Nunca hay menos de dos cosas, sin contar el Ren. */
    public static List<Order> orders(INenCapability cap) {
        List<Order> out = new ArrayList<>();
        out.add(SkillTree.TEN.isUnlocked(cap) ? Order.of(Answer.TEN) : Order.ON);
        out.add(SkillTree.ZETSU.isUnlocked(cap) ? Order.of(Answer.ZETSU) : Order.OFF);
        if (SkillTree.REN.isUnlocked(cap)) out.add(Order.of(Answer.REN));
        if (SkillTree.KEN.isUnlocked(cap)) out.add(Order.of(Answer.KEN));
        if (SkillTree.RYU.isUnlocked(cap)) out.add(Order.of(Answer.RYU));
        return out;
    }

    /** Lo que está pidiendo, o null. */
    public @Nullable Order asking() { return asked; }

    private void ask() {
        INenCapability cap = cap();
        List<Order> can = orders(cap);
        int less = can.size() == 2 ? LESS_OF_TWO : LESS;
        can.removeIf(o -> o.isHeld(cap) || o.stance == Answer.REN && cap.getRenCooldownTicks() > 0);
        if (can.isEmpty()) return;
        asked = can.get(random.nextInt(can.size()));
        until = ticks + FIRST - asks * less;
        asks++;
        teacher.triggerAnim("greet");
        sound(SoundEvents.NOTE_BLOCK_PLING.value(), 1.2F);
        tell(cap);
    }

    private void tell(INenCapability cap) {
        player.displayClientMessage(Component.translatable("lesson.myhunterxh.posturas.ask", asked.label(), "|".repeat(Math.max(1, (until - ticks) / 4))), true);
    }

    @Override
    protected void step() {
        face(player.position());
        if (asked == null) {
            if (asks < ASKS && ticks % 12 == 0) ask();
            else if (asks >= ASKS) ticks = length();
            return;
        }
        INenCapability cap = cap();
        if (asked.isHeld(cap)) {
            // Las primeras que acierta le cuentan como usadas en una pelea.
            if (asked.stance != null && practised++ < NenConfig.COMMON.craftEach.get()) Mastery.valueOf(asked.stance.name()).gains(player, cap);
            asked = null;
            point();
        } else if (ticks >= until) {
            asked = null;
            sound(SoundEvents.VILLAGER_NO, 1.0F);
        } else if (ticks % 4 == 0) tell(cap);
    }
}
