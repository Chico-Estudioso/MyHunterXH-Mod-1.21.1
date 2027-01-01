package com.myhunterxh.plot.voz;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Donde decía la voz que estaba. No hay nadie: una hoguera apagada hace nada, y cuatro cosas que cuentan quién acaba de irse. */
public final class ColdCamp extends Scene {

    /** Las que ya se han mirado, una por bit. */
    public static final String READ = "read";
    /** Lo que se mira, por orden: las cenizas, las huellas, la piedra y la zarza. */
    public static final List<String> THINGS = List.of("ash", "prints", "stone", "wool");
    private static final int ALL = (1 << THINGS.size()) - 1, CALLS = 30;

    private final Map<BlockPos, Integer> what = new HashMap<>();
    /** Dónde brilla cada una mientras no se mira. */
    private final Vec3[] shines = new Vec3[THINGS.size()];
    private int age, quiet;

    ColdCamp(ServerPlayer p, ServerLevel level) {
        super(p, Plot.VOZ, level, LaVoz.CAMP);
        Vec3 off = p.position().subtract(mid).multiply(1, 0, 1), from = off.lengthSqr() < 0.5 ? new Vec3(1, 0, 0) : off.normalize();
        put(0, mid, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        // Llega por detrás, da vueltas buscando, espera junto a la piedra y se va por el otro lado.
        double start = Math.atan2(-from.z, -from.x);
        for (int i = 0; i < 4; i++) print(Math.cos(start) * (9 - i * 1.6), Math.sin(start) * (9 - i * 1.6));
        for (int i = 0; i < 9; i++) print(Math.cos(start + i * 0.62) * 3.4, Math.sin(start + i * 0.62) * 3.4);
        for (int i = 0; i < 4; i++) print(Math.cos(start + 5.2) * (4.8 + i * 1.6), Math.sin(start + 5.2) * (4.8 + i * 1.6));
        Vec3 stone = ground(Math.cos(start + 2) * 5, Math.sin(start + 2) * 5);
        put(2, stone, Blocks.POLISHED_BASALT.defaultBlockState());
        put(2, stone.add(0, 1, 0), Blocks.POLISHED_BASALT.defaultBlockState());
        for (int i = -1; i <= 1; i++) {
            Vec3 bush = ground(Math.cos(start + 3.6) * 5.5 + i * -Math.sin(start + 3.6), Math.sin(start + 3.6) * 5.5 + i * Math.cos(start + 3.6));
            blocks.set(BlockPos.containing(bush).below(), Blocks.GRASS_BLOCK.defaultBlockState());
            put(3, bush, i == 0 ? Blocks.COBWEB.defaultBlockState() : Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 1));
        }
        shines[1] = ground(Math.cos(start) * 5.8, Math.sin(start) * 5.8);
        shines[3] = ground(Math.cos(start + 3.6) * 5.5, Math.sin(start + 3.6) * 5.5);
    }

    private void put(int thing, Vec3 where, BlockState state) {
        BlockPos pos = BlockPos.containing(where);
        blocks.set(pos, state);
        what.put(pos, thing);
        shines[thing] = where;
    }

    private void print(double dx, double dz) {
        BlockPos pos = BlockPos.containing(ground(dx, dz)).below();
        if (what.containsKey(pos)) return;
        blocks.set(pos, Blocks.COARSE_DIRT.defaultBlockState());
        what.put(pos, 1);
    }

    /** Dónde está esa cosa, para las pruebas. */
    public BlockPos where(int thing) { return thing == 1 ? BlockPos.containing(shines[1]).below() : BlockPos.containing(shines[thing]); }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        age++;
        int read = s.note(READ);
        if (age % 15 == 0) for (int i = 0; i < THINGS.size(); i++) if ((read & 1 << i) == 0) burst(ParticleTypes.WAX_OFF, shines[i].add(0, 0.7, 0), 3, 0.25, 0);
        if (age % 6 == 0 && (read & 1) == 0) burst(ParticleTypes.SMOKE, mid.add(0, 0.5, 0), 1, 0.1, 0.01);
        // Con todo mirado, Estrada llama. Y si se corta, vuelve a llamar.
        quiet = read == ALL && !StoryDialogue.isPlaying(p) && StoryChoices.openTicket(p) == 0 ? quiet + 1 : 0;
        if (quiet < CALLS) return;
        quiet = 0;
        LaVoz.say(p, this::ask, "2.hugo");
    }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        Integer thing = what.get(pos);
        if (thing == null) return;
        sound(shines[thing], thing == 0 ? SoundEvents.FIRE_EXTINGUISH : thing == 2 ? SoundEvents.STONE_HIT : thing == 3 ? SoundEvents.WOOL_HIT : SoundEvents.GRAVEL_HIT, 0.9F);
        s.note(READ, s.note(READ) | 1 << thing);
        NenCapabilityProvider.sync(p);
        LaVoz.say(p, null, "2." + THINGS.get(thing));
        LaVoz.hint(p, "2.read", Integer.bitCount(s.note(READ)), THINGS.size());
    }

    private void ask(ServerPlayer p) {
        if (Plots.of(p) == this) LaVoz.ask(p, Cast.HUGO, "2.ask", ColdCamp::answered, () -> answered(p, "none"), LaVoz.option("none", "2.ask.none"), LaVoz.option("scarf", "2.ask.scarf"));
    }

    private static void answered(ServerPlayer p, String pick) {
        if (!LaVoz.state(p).is(LaVoz.CAMP)) return;
        Plots.rest(p, Plot.VOZ);
        LaVoz.say(p, null, pick.equals("scarf") ? "2.scarf#3" : "2.none");
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {}
}
