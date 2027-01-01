package com.myhunterxh.client.race.form;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.entity.Puppets;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.kit.Armazon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * El cuerpo de quien lleva otra forma, igual para todos los que lo miran. <b>Aquí se enchufa cada modelo de Blockbench</b>: cuando llegue
 * {@code form_crow}, {@code form_bat}, {@code form_orca}, {@code form_wolf}, {@code form_frame} o {@code form_rampage}, su línea de {@link #LOOKS}
 * pasa a ser un {@link Look} que lo dibuje con {@link FormLooks#gesture} para saber qué gesto toca. Mientras, son animales de Minecraft agrandados.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FormBodies {

    /** Cómo se dibuja un cuerpo. {@code pose} está en sus pies, sin girar. */
    interface Look {
        void draw(AbstractClientPlayer p, float partial, PoseStack pose, MultiBufferSource buffer, int light);
    }

    private static final Map<Form, Look> LOOKS = new EnumMap<>(Form.class);
    static {
        LOOKS.put(Form.CUERVO, new Loan(EntityType.PARROT, "Variant", 4, 1.25F, 0x33333F));
        LOOKS.put(Form.MURCIELAGO, new Loan(EntityType.BAT, "", 0, 1.3F, 0xFFFFFF));
        LOOKS.put(Form.ORCA, new Loan(EntityType.DOLPHIN, "", 0, 1.7F, 0x5A6070));
        LOOKS.put(Form.LOBO, new Loan(EntityType.WOLF, "variant", "minecraft:woods", 1.95F, 0xFFFFFF));
        LOOKS.put(Form.ARMAZON, new Loan(EntityType.IRON_GOLEM, "", 0, 1.04F, 0xFFFFFF)); // solo para probarlo: sin su modelo no se ofrece
    }

    /** A cuánto se va la cámara de las grandes, en tercera persona. */
    private static final float BACK = 1.7F;
    /** Hasta dónde se lee el nombre de alguien, y agachado. */
    private static final double NAME = 64, NAME_LOW = 32;

    private FormBodies() {}

    /** Antes que nadie: si se dibuja otro cuerpo, al suyo no hay nada que esconderle ni que ponerle. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDraw(final RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer p) || !(Forms.worn(p) instanceof Form form) || !(LOOKS.get(form) instanceof Look look)) return;
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        if (!p.isInvisibleTo(Minecraft.getInstance().player)) {
            pose.pushPose();
            look.draw(p, event.getPartialTick(), pose, event.getMultiBufferSource(), event.getPackedLight());
            pose.popPose();
        }
        name(p, pose, event.getMultiBufferSource(), event.getPackedLight());
    }

    /** Su nombre encima, con las reglas de siempre: el propio no, y de lejos tampoco. */
    private static void name(Player p, PoseStack pose, MultiBufferSource buffer, int light) {
        Minecraft mc = Minecraft.getInstance();
        double far = mc.getEntityRenderDispatcher().distanceToSqr(p), most = p.isDiscrete() ? NAME_LOW : NAME;
        if (!Minecraft.renderNames() || p == mc.getCameraEntity() || mc.player == null || p.isInvisibleTo(mc.player) || far > most * most) return;
        Component text = p.getDisplayName();
        float x = -mc.font.width(text) / 2.0F;
        int back = (int) (mc.options.getBackgroundOpacity(0.25F) * 255) << 24;
        pose.pushPose();
        pose.translate(0, p.getBbHeight() + 0.5, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(0.025F, -0.025F, 0.025F);
        boolean through = !p.isDiscrete();
        mc.font.drawInBatch(text, x, 0, 0x20FFFFFF, false, pose.last().pose(), buffer, through ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, back, light);
        if (through) mc.font.drawInBatch(text, x, 0, 0xFFFFFFFF, false, pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
    }

    /** En primera persona no hay manos. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHand(final RenderHandEvent event) { if (ClientForm.worn() instanceof Form f && LOOKS.containsKey(f)) event.setCanceled(true); }

    @SubscribeEvent
    public static void onCamera(final CalculateDetachedCameraDistanceEvent event) {
        Form form = Forms.worn(event.getCamera().getEntity());
        if (form != null && !form.flies()) event.setDistance(event.getDistance() * BACK);
    }

    /** Encerrado en el Armazón no se anda, y Minecraft acercaría la vista como si llevara una lentitud encima. */
    @SubscribeEvent
    public static void onFov(final ComputeFovModifierEvent event) { if (ClientForm.worn() == Form.ARMAZON && ClientForm.held(Armazon.SHUT) > 0) event.setNewFovModifier(1.0F); }

    // ── Prestados ─────────────────────────────────────────────────────────────

    /** Un animal de Minecraft con ese aspecto, agrandado hasta lo que mide la forma y teñido. */
    private static final class Loan implements Look {

        private final EntityType<?> animal;
        private final CompoundTag coat = new CompoundTag();
        private final float scale;
        private final int tint;
        private final Map<Player, LivingEntity> bodies = new WeakHashMap<>();

        private Loan(EntityType<?> animal, String key, int coat, float scale, int tint) {
            this.animal = animal;
            this.scale = scale;
            this.tint = tint;
            if (!key.isEmpty()) this.coat.putInt(key, coat);
        }

        private Loan(EntityType<?> animal, String key, String coat, float scale, int tint) {
            this(animal, "", 0, scale, tint);
            this.coat.putString(key, coat);
        }

        @Override
        public void draw(AbstractClientPlayer p, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
            LivingEntity body = bodies.get(p);
            if (body == null || body.level() != p.level()) {
                body = Puppets.create(animal, coat);
                if (body == null) return;
                bodies.put(p, body);
            }
            Puppets.mimic(p, body, scale / 1.6F, partial);
            body.setPos(p.getX(), p.getY(), p.getZ());
            body.setOnGround(p.onGround());
            settle(p, body, partial, pose);
            pose.scale(scale, scale, scale);
            Puppets.draw(body, partial, pose, tint == 0xFFFFFF ? buffer : Puppets.tinted(buffer, tint), light);
        }

        /** Lo que cada animal necesita para moverse, que en el mundo lo lleva él solo. */
        private static void settle(Player p, LivingEntity body, float partial, PoseStack pose) {
            boolean rises = p.getY() - p.yo > 0.02;
            if (body instanceof Parrot bird) {
                bird.flapSpeed = bird.oFlapSpeed = p.onGround() ? 0 : rises ? 1.0F : 0.22F;
                bird.flap = bird.oFlap = (p.tickCount + partial) * 1.1F;
            } else if (body instanceof Bat bat) {
                bat.setResting(false);
                bat.flyAnimationState.startIfStopped(bat.tickCount);
            } else if (body instanceof Dolphin fish) {
                boolean moves = p.position().distanceToSqr(p.xo, p.yo, p.zo) > 1.0E-4;
                fish.setDeltaMovement(moves ? new Vec3(0.1, 0, 0) : Vec3.ZERO);
                // Nadando va a media altura de su cuerpo; varada, con la panza en el suelo.
                pose.translate(0, Mth.clamp(p.getFluidHeight(FluidTags.WATER) * 0.6, 0, 0.65), 0);
            }
        }
    }
}
