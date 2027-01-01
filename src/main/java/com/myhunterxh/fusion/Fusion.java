package com.myhunterxh.fusion;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.network.FusionLookPacket;
import com.myhunterxh.particle.GlowParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/** Una fusión en marcha: lo que le queda, sus recargas y todo lo que se ha soltado y sigue vivo. Existe solo mientras dura. */
public final class Fusion extends Brawl {

    /** Con qué nombre cuentan sus golpes: no son cuerpo a cuerpo, así que ni gastan el Ko ni llevan la fuerza del arma. */
    public static final String SOURCE = "fusion";

    public final Pair pair;
    public final int harmony;
    final PairKit kit;
    final Strikes strikes;
    private final int total;
    private int left, leftBefore, finishing = -1;
    private final int[] rest = new int[Pair.SLOTS], restOf = new int[Pair.SLOTS];
    private int held = -1, heldFor;
    private int leapRest;
    private boolean changed = true;

    Fusion(ServerPlayer p, Pair pair, int harmony) {
        super(p, pair.color);
        this.pair = pair;
        this.harmony = harmony;
        this.total = this.left = FusionState.length(harmony);
        this.kit = pair.kit(this);
        this.strikes = new Strikes(this);
    }

    @Override
    protected double scale() { return NenConfig.COMMON.fusionDamage.get(); }

    @Override
    protected String source() { return SOURCE; }

    @Override
    protected void struck(LivingEntity target) { kit.struck(target); }

    public int left() { return left; }
    public boolean isFinishing() { return finishing >= 0; }

    // ── El turno ──────────────────────────────────────────────────────────────

    /** False: se ha acabado. */
    boolean tick() {
        left--;
        for (int i = 0; i < rest.length; i++) if (rest[i] > 0) rest[i]--;
        if (leapRest > 0) leapRest--;
        turn();
        if (held >= 0) {
            Skill skill = pair.skill(held);
            if (kit.hold(held, heldFor++) && heldFor < skill.hold()) changed |= heldFor % 4 == 0;
            else letGo(held);
        }
        strikes.tick();
        kit.tick();
        if (age() % 6 == 0) show(new GlowParticleOptions(pair.color, 0.35F), p.position().add(0, p.getBbHeight() * 0.6, 0), 2, 0.35, 0);
        return left > 0;
    }

    /** Se recoge todo lo que siga suelto. */
    void close() {
        strikes.close();
        drop();
        kit.end();
    }

    // ── La barra ──────────────────────────────────────────────────────────────

    void press(int slot) {
        if (slot < 0 || slot >= Pair.SLOTS || held >= 0) return;
        if (strikes.isLocked() || finishing >= 0) return;
        if (!FusionState.opens(slot, harmony)) {
            say("harmony", FusionState.needs(slot));
            return;
        }
        if (rest[slot] > 0) return;
        if (slot != Pair.GRAB && slot != Pair.POWER && isMuffled()) {
            say("muffled");
            return;
        }
        changed = true;
        if (slot == Pair.GRAB) {
            strikes.stop();
            if (strikes.grab()) rest(slot);
            return;
        }
        if (slot == Pair.FINISH) {
            int ticks = kit.finish();
            if (ticks <= 0) return;
            strikes.stop();
            finishing = age();
            leftBefore = left;
            left = ticks;
            sound("entity.ender_dragon.growl", 0.5F, 1.6F);
            wave(p.position().add(0, 1, 0), 4.0F);
            return;
        }
        Skill skill = pair.skill(slot);
        strikes.stop();
        if (skill.hold() > 0) {
            held = slot;
            heldFor = 0;
        } else if (kit.press(slot)) {
            rest(slot);
        }
    }

    /** Le han cortado el remate mientras lo cargaba: la fusión sigue por donde iba y puede volver a intentarlo dentro de un rato. */
    public void cutFinish(double seconds) {
        if (finishing < 0) return;
        left = Math.max(1, leftBefore - (age() - finishing));
        finishing = -1;
        rest(Pair.FINISH, seconds);
        say("cut");
    }

    void release(int slot) {
        if (held == slot) letGo(slot);
    }

    private void letGo(int slot) {
        int ticks = heldFor;
        held = -1;
        heldFor = 0;
        kit.release(slot, ticks);
        rest(slot);
    }

    /** ¿Tiene una casilla pulsada? */
    public boolean isHolding() { return held >= 0; }

    /** La casilla empieza a recargarse. */
    public void rest(int slot) { rest(slot, pair.skill(slot).seconds()); }

    public void rest(int slot, double seconds) {
        rest[slot] = restOf[slot] = (int) Math.round(seconds * 20 * NenConfig.COMMON.fusionRest.get());
        changed = true;
    }

    /** Han pasado de golpe esos ticks: a todo le falta menos. */
    public void hurry(int ticks) {
        for (int i = 0; i < rest.length; i++) rest[i] = Math.max(0, rest[i] - ticks);
        changed = true;
    }

    public boolean isResting(int slot) { return rest[slot] > 0; }

    /** Vuelve a mandar la barra: ha cambiado un número o una casilla abierta. */
    public void refresh() { changed = true; }

    /** Lo que hace la bestia, para quien lo esté viendo. */
    void show(FusionLookPacket.Act act) { PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, FusionLookPacket.of(p, pair, act)); }

    void leap() {
        if (strikes.isLocked() || finishing >= 0 && left < 10 || strikes.bounce()) return;
        if (leapRest > 0 || p.onGround()) return;
        kit.leap();
    }

    /** El movimiento de la pareja no se repite hasta dentro de esos ticks. */
    public void restLeap(int ticks) { leapRest = ticks; }

    // ── Lo que solo es suyo ───────────────────────────────────────────────────

    /** Un jefe aguanta: lo que lo para, lo mueve o le deja algo encima le dura una parte. */
    public static boolean isBoss(LivingEntity e) { return Ailment.isBoss(e); }

    /** Ticks que le dura a ese enemigo. */
    public static int lasting(LivingEntity e, int ticks) { return Ailment.lasting(e, ticks); }

    /** Le quita justo eso: ya se contó al pegar. */
    public void settle(LivingEntity e, float amount) { Blow.exact(p, e, amount); }

    /** Está dentro del silencio de alguien: tampoco puede lanzar nada. */
    private boolean isMuffled() { return Hush.covers(p); }

    public void say(String key, Object... args) {
        p.displayClientMessage(Component.translatable("fusion.myhunterxh.no." + key, args), true);
    }

    // ── Al cliente ────────────────────────────────────────────────────────────

    boolean takeChanged() {
        boolean was = changed || age() % 20 == 0;
        changed = false;
        return was;
    }

    /** El número de una casilla: golpes guardados, plumas… */
    public int count(int slot) { return kit.count(slot); }

    /** Lo que necesita la barra. */
    CompoundTag snapshot() {
        CompoundTag tag = new CompoundTag();
        tag.putString("pair", pair.id);
        tag.putInt("harmony", harmony);
        tag.putInt("left", left);
        tag.putInt("total", finishing >= 0 ? Math.max(1, left) : total);
        tag.putBoolean("finishing", finishing >= 0);
        tag.putIntArray("rest", rest);
        tag.putIntArray("rest_of", restOf);
        tag.putInt("held", held);
        tag.putInt("held_for", heldFor);
        int[] open = new int[Pair.SLOTS], count = new int[Pair.SLOTS];
        for (int i = 0; i < Pair.GRAB; i++) {
            open[i] = Math.round(100 * kit.open(i));
            count[i] = kit.count(i);
        }
        open[Pair.GRAB] = strikes.isGrabbing() ? 100 : 0;
        tag.putIntArray("open", open);
        tag.putIntArray("count", count);
        tag.putInt("rush_rest", strikes.rushRest());
        tag.putLong("clash", strikes.clashStart());
        kit.write(tag);
        return tag;
    }

    void error(Exception e) { MyHunterXH.LOGGER.error("La fusión de {} con {} ha fallado", p.getScoreboardName(), pair.id, e); }
}
