package com.myhunterxh.phone;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.underworld.UnderworldStory;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Llamar a Netero. Primero te encarga el arco de las mafias. Después abre cada rango de instructores: te presenta al primero del
 * siguiente cuando alguno del anterior te tiene confianza. Y mientras quede alguien por conocer, cada persona nueva que te la tenga
 * vale otro número.
 */
public final class NeteroStory {

    private NeteroStory() {}

    public static void call(ServerPlayer sp) {
        INenCapability cap = NenCapabilityProvider.get(sp);
        if (cap.getStoryStage() < NenConfig.COMMON.phoneNeteroStoryStage.get() || cap.getNenType() == NenType.UNKNOWN) {
            say(sp, "not_yet");
            return;
        }
        if (cap.getStoryStage() < UnderworldStory.START_STAGE) {
            if (cap.getHunterRank().ordinal() < HunterRank.STAR_1.ordinal()) {
                say(sp, "forge", HunterRank.STAR_1.getDisplayName());
                return;
            }
            say(sp, "job_1");
            say(sp, "job_2");
            cap.setStoryStage(UnderworldStory.START_STAGE);
            NenCapabilityProvider.sync(sp);
            sp.sendSystemMessage(Component.translatable("phone.myhunterxh.new_contact", PhoneContacts.Contact.CORREDOR.label()));
            return;
        }
        introduce(sp, cap);
    }

    /** Abre el rango que toca o, si aún no se puede, da otro número por cada persona que le tenga confianza. «Ya no queda nadie» solo se dice cuando es verdad. */
    private static void introduce(ServerPlayer sp, INenCapability cap) {
        HunterRank star = cap.getHunterRank();
        MentorRank closed = Arrays.stream(MentorRank.values()).filter(r -> Bonds.known(cap, r).noneMatch(t -> t.gate != Teacher.Gate.BOSS)).findFirst().orElse(null);
        MentorRank before = closed == null || closed == MentorRank.PRINCIPIANTE ? null : MentorRank.values()[closed.ordinal() - 1];
        if (closed != null && closed.canTrain(star) && (before == null || Bonds.known(cap, before).anyMatch(t -> Bonds.is(cap, t, Bonds.Level.DISCIPULO)))) {
            Teacher opener = before == null ? null : Bonds.voucher(cap, before);
            if (opener != null) cap.bonds().vouch(opener);
            // Si quien más sabe de su tipo está en la isla, que lo sepa: es la razón de que le presente a otro.
            Arrays.stream(Teacher.values()).filter(o -> o.rank() == closed && o.type() == cap.getNenType() && o.gate == Teacher.Gate.BOSS
                    && !Bonds.knows(cap, o)).findFirst().ifPresent(o -> say(sp, "on_island"));
            present(sp, cap, Bonds.next(cap, closed));
            return;
        }
        Teacher voucher = Bonds.voucher(cap, null), more = voucher == null ? null : Bonds.another(cap, voucher.rank());
        if (more != null) {
            cap.bonds().vouch(voucher);
            say(sp, "vouched", voucher.display());
            present(sp, cap, more);
            return;
        }
        List<Teacher> left = Bonds.strangers(cap).toList();
        if (left.isEmpty()) {
            say(sp, "all");
            return;
        }
        if (left.stream().anyMatch(t -> t.rank().canTrain(star))) {
            Arrays.stream(Teacher.values()).filter(t -> Bonds.knows(cap, t) && !Bonds.is(cap, t, Bonds.Level.DISCIPULO)).max(Comparator.comparingInt(t -> Bonds.points(cap, t)))
                    .ifPresent(t -> say(sp, "bond", Bonds.Level.DISCIPULO.label(), t.display(), Bonds.points(cap, t), Bonds.Level.DISCIPULO.need()));
        }
        left.stream().map(Teacher::rank).filter(r -> !r.canTrain(star)).min(Comparator.naturalOrder())
                .ifPresent(r -> say(sp, "rank", Component.translatable(r.getTranslationKey()), r.getMinHunterRank().getDisplayName()));
    }

    private static void present(ServerPlayer sp, INenCapability cap, Teacher t) {
        say(sp, "present", t.display(), t.where());
        Bonds.meet(sp, cap, t);
        NenCapabilityProvider.sync(sp);
    }

    private static void say(ServerPlayer sp, String key, Object... args) {
        Speech.tell(sp, Component.translatable("phone.myhunterxh.netero", Component.translatable("phone.myhunterxh.netero." + key, args)));
    }
}
