package com.myhunterxh.client.race.form;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.FormKits;
import com.myhunterxh.race.form.FormState;
import com.myhunterxh.race.form.Forms;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/** Lo que este cliente sabe de su propia forma. Aquí no se decide nada: lo que cambia, lo manda el servidor. */
public final class ClientForm {

    /** Lo último que mandó el servidor, vacío si está en su cuerpo, y los ticks que han pasado desde entonces. */
    private static CompoundTag live = new CompoundTag();
    private static int since, wornFor;

    private ClientForm() {}

    // ── Lo que llega ──────────────────────────────────────────────────────────

    public static void apply(CompoundTag state, CompoundTag now) {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return;
        FormState mine = cap.form();
        Form was = mine.worn(), is = Form.byId(now.getString("form"));
        mine.load(state);
        mine.wear(is, now.getDouble("speed"));
        mine.setTurning(now.contains("turning"));
        live = now;
        since = 0;
        if (is == was) return;
        wornFor = 0;
        Forms.reshape(Minecraft.getInstance().player);
    }

    static void tick(Minecraft mc) {
        INenCapability cap = ClientNenData.localPlayer();
        if (mc.level == null || cap == null) {
            live = new CompoundTag();
            return;
        }
        if (mc.isPaused()) return;
        cap.form().rest();
        since++;
        wornFor++;
    }

    // ── Lo que se pregunta ────────────────────────────────────────────────────

    /** La que lleva puesta, o null. */
    @Nullable
    public static Form worn() { return Forms.worn(Minecraft.getInstance().player); }

    public static boolean isWorn() { return worn() != null; }

    /** Con una de las de pelea: la barra es la suya. */
    public static boolean isFighting() { return worn() instanceof Form f && !f.travels; }

    /** La que puede tomar, o null si no tiene. */
    @Nullable
    public static Form offered() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? null : Forms.offered(cap);
    }

    /** Ticks que le faltan para repetir, y qué parte lleva hecha. */
    public static int wait(FormState state) { return state.waitTicks(); }
    public static float waitDone(FormState state) { return 1 - state.waitTicks() / (float) Math.max(1, state.waitOf()); }

    public static boolean isTurning() { return live.contains("turning"); }

    /** En qué se está transformando, o null. */
    @Nullable
    static Form turning() { return Form.byId(live.getString("turning")); }

    /** Lo que lleva de transformarse, de 0 a 1. */
    static float turned() { return Math.min(1, (live.getInt("age") + since) / (float) Math.max(1, live.getInt("most"))); }

    static int wornFor() { return wornFor; }
    static int left() { return Math.max(0, live.getInt("left") - since); }
    static float leftPart() { return Math.min(1, left() / (float) Math.max(1, live.getInt("total"))); }

    private static int at(String key, int slot) {
        int[] all = live.getIntArray(key);
        return slot < all.length ? all[slot] : 0;
    }

    static int rest(int slot) { return Math.max(0, at("rest", slot) - since); }
    static float restPart(int slot) { return rest(slot) / (float) Math.max(1, at("rest_of", slot)); }
    static float open(int slot) { return at("open", slot) / 100.0F; }

    /** Cuánto lleva cargada la casilla, de 0 a 1, o 0 si no es la que mantiene pulsada. */
    static float held(int slot) {
        Form form = worn();
        if (form == null || form.travels || live.getInt("held") != slot) return 0;
        return Math.min(1, (live.getInt("held_for") + since + 1) / (float) Math.max(1, FormKits.skills(form).get(slot).hold()));
    }

    /** Ticks desde lo último que mandó el servidor. */
    static int since() { return since; }

    // Datos sueltos de los que apunta la propia forma.
    static int extra(String key) { return live.getInt(key); }
    static int[] list(String key) { return live.getIntArray(key); }
}
