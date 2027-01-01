package com.myhunterxh.race.form.kit;

import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.Shift;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** Las dos que llevan a alguien encima. Se sube con clic derecho y se baja agachándose; quien lo lleva también puede bajarlo. */
public abstract class Carrier extends Traveller {

    @Nullable private Entity rider;

    Carrier(Shift s) { super(s); }

    /** ¿Puede subirse {@code who} a {@code to}? Vale también en la pantalla de quien lo intenta. */
    public static boolean fits(Player who, Entity to) {
        return Forms.worn(to) instanceof Form f && f.carries() && !to.isVehicle() && !who.isPassenger() && !who.isVehicle() && !who.isSecondaryUseActive() && !who.isSpectator()
                && !Forms.isBusy(who);
    }

    public static boolean mount(ServerPlayer who, Entity to) { return fits(who, to) && Forms.of(to) != null && who.startRiding(to, true); }

    @Override
    protected void tick() {
        super.tick();
        tell();
    }

    /** A los demás se lo cuenta Minecraft; a quien lleva a alguien, no. */
    private void tell() {
        Entity now = p.getFirstPassenger();
        if (now == rider) return;
        rider = now;
        p.connection.send(new ClientboundSetPassengersPacket(p));
        if (now != null) s.sound("entity.horse.saddle", 0.5F, 1.1F);
    }

    /** Lo baja. */
    @Override
    protected void use() {
        p.ejectPassengers();
        tell();
    }

    @Override
    protected void end() {
        super.end();
        p.ejectPassengers();
        tell();
    }
}
