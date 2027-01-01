package com.myhunterxh.race.form;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.fusion.Brawl;
import com.myhunterxh.fusion.Hush;
import com.myhunterxh.nen.system.Weight;
import com.myhunterxh.network.FormLookPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/** Alguien con otra forma: lo que le queda, sus recargas y todo lo que ha soltado y sigue vivo. Existe solo mientras dura. */
public final class Shift extends Brawl {

    /** Con qué nombre cuentan sus golpes: no son cuerpo a cuerpo, así que ni gastan el Ko ni llevan la fuerza del arma. */
    public static final String SOURCE = "form";

    public final Form form;
    final FormKit kit;
    private double left;
    private int total;
    private final int[] rest = new int[Form.SLOTS], restOf = new int[Form.SLOTS];
    private int held = -1, heldFor;
    private boolean changed = true;

    Shift(ServerPlayer p, Form form) {
        super(p, form.race.color);
        this.form = form;
        this.left = this.total = form.length();
        this.kit = FormKits.make(this);
    }

    @Override
    protected double scale() { return NenConfig.COMMON.formDamage.get(); }

    @Override
    protected String source() { return SOURCE; }

    /** Un golpe sin técnica, el del clic: contra quien domina el Nen pesa como un puño, igual que en su cuerpo. */
    public void strike(LivingEntity e, double base) { Weight.bare(() -> hurt(e, base)); }

    @Override
    protected void struck(LivingEntity target) { kit.struck(target); }

    /** El lobo sí se hace daño al caer, desde muy alto. */
    @Override
    protected boolean fallsSoftly() { return form != Form.LOBO; }

    public int left() { return (int) Math.ceil(left); }

    /** Le quita o le da ticks, sin pasar de {@code most} en total desde que empezó. */
    public void spend(double ticks) {
        left -= ticks;
        changed = true;
    }

    public void gain(int ticks, int most) {
        left = Math.max(left, Math.min(left + ticks, most - age()));
        total = Math.max(total, left());
        changed = true;
    }

    // ── El turno ──────────────────────────────────────────────────────────────

    /** False: se ha acabado. */
    boolean tick() {
        left -= kit.spends();
        for (int i = 0; i < rest.length; i++) if (rest[i] > 0) rest[i]--;
        turn();
        if (held >= 0) {
            if (kit.hold(held, heldFor++) && heldFor < skill(held).hold()) changed |= heldFor % 4 == 0;
            else letGo();
        }
        kit.tick();
        return left > 0;
    }

    /** Se recoge todo lo que siga suelto. */
    void close() {
        drop();
        kit.end();
    }

    // ── La barra ──────────────────────────────────────────────────────────────

    private FormSkill skill(int slot) { return FormKits.skills(form).get(slot); }

    void handle(int what, boolean down) {
        if (what == Forms.USE) {
            if (down && form.travels) kit.use();
        } else if (form.travels) {
            return;
        } else if (what == Forms.STRIKE) {
            if (down && held < 0) kit.strike();
        } else if (what >= 0 && what < Form.SLOTS) {
            if (down) press(what);
            else if (held == what) letGo();
        }
    }

    private void press(int slot) {
        if (held >= 0 || rest[slot] > 0) return;
        if (Hush.covers(p)) {
            Forms.say(p, "muffled");
            return;
        }
        changed = true;
        if (skill(slot).hold() > 0) {
            held = slot;
            heldFor = 0;
        } else if (kit.press(slot)) {
            rest(slot, skill(slot).seconds());
        }
    }

    private void letGo() {
        int slot = held, ticks = heldFor;
        held = -1;
        heldFor = 0;
        kit.release(slot, ticks);
        rest(slot, skill(slot).seconds());
    }

    /** La casilla que tiene pulsada, o -1. */
    public int held() { return held; }

    public void rest(int slot, double seconds) {
        rest[slot] = restOf[slot] = (int) Math.round(seconds * 20);
        changed = true;
    }

    public boolean isResting(int slot) { return rest[slot] > 0; }

    /** Vuelve a mandar la barra. */
    public void refresh() { changed = true; }

    /** El gesto que hace, para quien lo esté viendo. */
    public void show(FormLookPacket.Act act) { PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new FormLookPacket(p.getId(), form.id, act)); }

    // ── Al cliente ────────────────────────────────────────────────────────────

    boolean takeChanged() {
        boolean was = changed || age() % 20 == 0;
        changed = false;
        return was;
    }

    CompoundTag snapshot() {
        CompoundTag tag = new CompoundTag();
        tag.putString("form", form.id);
        tag.putDouble("speed", form.speed() / 20);
        tag.putInt("left", left());
        tag.putInt("total", total);
        if (!form.travels) {
            tag.putIntArray("rest", rest);
            tag.putIntArray("rest_of", restOf);
            tag.putInt("held", held);
            tag.putInt("held_for", heldFor);
            int[] open = new int[Form.SLOTS];
            for (int i = 0; i < open.length; i++) open[i] = Math.round(100 * kit.open(i));
            tag.putIntArray("open", open);
        }
        kit.write(tag);
        return tag;
    }

    void error(Exception e) { MyHunterXH.LOGGER.error("La forma {} de {} ha fallado", form.id, p.getScoreboardName(), e); }
}
