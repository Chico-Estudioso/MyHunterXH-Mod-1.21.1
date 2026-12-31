// PLANTILLA · Un uso de Shu. Hay dos maneras, según lo que lleve en la mano: copia UNA.
// Sale de: events/ShuShovel.java · AUTO_PATH   (herramienta: responde a un evento)
//          shu/ShuSword.java · BLEED           (espada: una rama más. El mazo es igual, en shu/ShuMace.java)
// Guía:    docs/AMPLIAR-EL-MOD.md. Lo marcado con ◆ se cambia. Esto no se compila: está para copiarlo.
//
// Antes, su línea en shu/ShuApp.java, con las de su arma:   MI_USO(ShuCategory.SHOVEL, true),
// Y sus textos, en los dos idiomas:                         shu.myhunterxh.app.mi_uso   ·   shu.myhunterxh.app.mi_uso.desc
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.shu.ShuApp;
import com.myhunterxh.shu.ShuCategory;
import com.myhunterxh.shu.ShuEffects;
import com.myhunterxh.shu.ShuMastery;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
final class ShuUso {
    // ✂ A · HERRAMIENTA. En events/Shu<Herramienta>.java, desde aquí
    /** ◆ Qué hace, en una frase. */
    @SubscribeEvent
    public static void onRightClick(final PlayerInteractEvent.RightClickBlock event) { // ◆ el evento que toque
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack held = event.getItemStack();
        if (!ShuEffects.has(player, held, ShuApp.MI_USO)) return; // has, no active: una herramienta puede llevar dos usos

        ServerLevel level = player.serverLevel();
        BlockPos at = event.getPos();
        if (!level.getBlockState(at).is(Blocks.GRASS_BLOCK)) return; // ◆ si no sirve de nada, no cuenta
        level.setBlock(at, Blocks.DIRT_PATH.defaultBlockState(), 3); // ◆ lo que hace
        level.playSound(null, at, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);
        ShuMastery.record(player, ShuCategory.SHOVEL); // ◆ su categoría. Solo cuando ha servido: a los 200 da el Emblema
        event.setCanceled(true); // ◆ solo si no quieres además lo de Minecraft
    }
    // ✂ hasta aquí

    static float onHit(ServerPlayer attacker, LivingEntity target, ItemStack weapon, ShuApp app, float amount) {
        switch (app) {
            // ✂ B · ESPADA. En el switch de ShuSword.onHit, desde aquí. El Emblema ya lo cuenta CombatNenEvents
            case MI_USO -> {
                // ◆ Lo que hace. No sube el daño: el Shu da maña, no fuerza. Si hiere a otros, que no vuelva a entrar aquí (mira ringing, en ShuMace)
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
            }
            // ✂ hasta aquí
            default -> { }
        }
        return amount;
    }
}
