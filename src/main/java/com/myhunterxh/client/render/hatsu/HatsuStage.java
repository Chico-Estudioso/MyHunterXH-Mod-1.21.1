package com.myhunterxh.client.render.hatsu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.myhunterxh.client.hatsu.Print;
import com.myhunterxh.client.hatsu.Stage;
import com.myhunterxh.client.render.NenRenderTypes;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * El escenario de un Hatsu dentro del juego. Lo macizo se dibuja en cuanto se pide, con la luz del sitio; lo que es luz se guarda y se pinta al final, de lejos a cerca.
 * Lo que se lleva en la propia mano va aparte, por delante del mundo y con el ángulo de siempre, como la mano de Minecraft.
 */
final class HatsuStage implements Stage {

    /** Hasta dónde se busca el suelo por debajo, en bloques. */
    private static final int DEEP = 8;
    /** La parte de la profundidad que se guarda para lo que va en la mano. */
    private static final double HAND_DEPTH = 0.05;
    /** El ángulo con el que Minecraft dibuja la mano, en tangentes. */
    private static final double HAND_ANGLE = Math.tan(Math.toRadians(35));

    private static final MultiBufferSource.BufferSource WORLD = MultiBufferSource.immediate(new ByteBufferBuilder(64 * 1024)), HAND = MultiBufferSource.immediate(new ByteBufferBuilder(16 * 1024));

    /** Luz que espera su turno. {@code uv}, en el mismo orden que las esquinas. */
    private record Late(double far, boolean hand, ResourceLocation tex, float[] at, float[] uv, int rgb, float alpha) {}

    /** Lo que va pegado a algo macizo o al suelo, antes que lo demás. */
    private final List<Late> skins = new ArrayList<>(), lights = new ArrayList<>();
    private final Map<Long, Double> floors = new HashMap<>();
    private final Minecraft mc = Minecraft.getInstance();

    private Vec3 origin = Vec3.ZERO, cam = Vec3.ZERO;
    private double cos = 1, sin;
    private double[] eye, right, up, ahead;
    private AbstractClientPlayer who;
    private int side;
    private boolean inHand;
    private BlockState[] ground;
    private double brightness;

    // ── Preparar y acabar ────────────────────────────────────────────────────

    /** Lo de la imagen anterior ya no vale. */
    void clear() {
        skins.clear();
        lights.clear();
    }

    void newTick() { floors.clear(); }

    /** @param ground lo que hay arriba, debajo y al fondo del suelo donde pasa */
    void set(Camera camera, Vec3 origin, double yaw, AbstractClientPlayer who, int side, BlockState[] ground) {
        if (!origin.equals(this.origin)) floors.clear();
        this.origin = origin;
        this.who = who;
        this.side = side;
        this.ground = ground;
        cam = camera.getPosition();
        cos = Math.cos(yaw);
        sin = Math.sin(yaw);
        inHand = false;
        eye = in(cam);
        right = turned(new Vector3f(camera.getLeftVector()).negate());
        up = turned(camera.getUpVector());
        ahead = turned(camera.getLookVector());
        BlockPos at = BlockPos.containing(origin.add(0, 1, 0));
        float sky = mc.level.getBrightness(LightLayer.SKY, at) / 15.0F * (mc.level.getSkyDarken(1) - 0.2F) / 0.8F, block = mc.level.getBrightness(LightLayer.BLOCK, at) / 15.0F;
        brightness = 0.35 + 0.65 * Mth.clamp(Math.max(sky, block), 0, 1);
    }

    /** Del mundo a donde lo ve el Hatsu. */
    double[] in(Vec3 world) {
        double x = world.x - origin.x, z = world.z - origin.z;
        return new double[] {x * cos + z * sin, world.y - origin.y, z * cos - x * sin};
    }

    Vec3 out(double[] p) { return new Vec3(origin.x + p[0] * cos - p[2] * sin, origin.y + p[1], origin.z + p[0] * sin + p[2] * cos); }

    private double[] turned(Vector3f v) { return new double[] {v.x() * cos + v.z() * sin, v.y(), v.z() * cos - v.x() * sin}; }

    /** Lo macizo, ya. */
    void finishSolid(Matrix4f projection) {
        WORLD.endBatch();
        inHand(projection, HAND::endBatch);
    }

    /** Y la luz, encima de todo. */
    void finishLight(Matrix4f projection) {
        skins.forEach(this::draw);
        lights.sort(Comparator.comparingDouble(Late::far).reversed());
        for (Late l : lights) if (!l.hand) draw(l);
        WORLD.endBatch();
        for (Late l : lights) if (l.hand) draw(l);
        inHand(projection, HAND::endBatch);
        clear();
    }

    /** Con la profundidad de lo que está pegado a los ojos, y el mismo ángulo se juegue con el que se juegue. */
    private static void inHand(Matrix4f projection, Runnable draw) {
        float lens = (float) (1 / projection.m11() / HAND_ANGLE);
        Matrix4f before = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting sorting = RenderSystem.getVertexSorting();
        RenderSystem.setProjectionMatrix(new Matrix4f().scaling(lens, lens, 1).mul(projection), sorting);
        GL11.glDepthRange(0, HAND_DEPTH);
        try {
            draw.run();
        } finally {
            GL11.glDepthRange(0, 1);
            RenderSystem.setProjectionMatrix(before, sorting);
        }
    }

    private void draw(Late l) {
        VertexConsumer vc = (l.hand ? HAND : WORLD).getBuffer(l.hand ? NenRenderTypes.auraHand(l.tex) : NenRenderTypes.aura(l.tex));
        int alpha = Mth.clamp((int) (255 * l.alpha), 0, 255);
        for (int i = 0; i < l.at.length / 3; i++) {
            vc.addVertex(l.at[3 * i], l.at[3 * i + 1], l.at[3 * i + 2]).setColor(l.rgb >> 16 & 255, l.rgb >> 8 & 255, l.rgb & 255, alpha).setUv(l.uv[2 * i], l.uv[2 * i + 1])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    /** Un punto, desde la cámara. */
    private void put(float[] out, int i, double[] p) {
        out[3 * i] = (float) (origin.x - cam.x + p[0] * cos - p[2] * sin);
        out[3 * i + 1] = (float) (origin.y - cam.y + p[1]);
        out[3 * i + 2] = (float) (origin.z - cam.z + p[0] * sin + p[2] * cos);
    }

    // ── Lo que pide el Hatsu ─────────────────────────────────────────────────

    @Override public double[] eye() { return eye; }
    @Override public double[] right() { return right; }
    @Override public double[] up() { return up; }
    @Override public double[] ahead() { return ahead; }
    @Override public double light() { return brightness; }
    @Override public void held(boolean inHand) { this.inHand = inHand; }

    @Override
    public Map<String, float[]> bones(String model) {
        HatsuModels.Model m = HatsuModels.of(model);
        return m == null ? Map.of() : m.pivots();
    }

    @Override
    public void bone(String model, String bone, double[] m, int tint, int shine, double glow) {
        HatsuModels.Model of = HatsuModels.of(model);
        if (of == null) return;
        VertexConsumer vc = (inHand ? HAND : WORLD).getBuffer(RenderType.entityCutoutNoCull(of.skin()));
        int light = lightAt(new double[] {m[3], m[7], m[11]});
        List<HatsuModels.Face> faces = of.faces().get(bone);
        float[] at = new float[12 * faces.size()], uv = new float[8 * faces.size()];
        int n = 0;
        for (HatsuModels.Face f : faces) {
            double[] normal = com.myhunterxh.client.hatsu.Space.norm(com.myhunterxh.client.hatsu.Space.way(m, f.normal()));
            float nx = (float) (normal[0] * cos - normal[2] * sin), ny = (float) normal[1], nz = (float) (normal[0] * sin + normal[2] * cos);
            for (int i = 0; i < 4; i++, n++) {
                put(at, n, com.myhunterxh.client.hatsu.Space.at(m, f.at()[i]));
                uv[2 * n] = f.uv()[i][0];
                uv[2 * n + 1] = f.uv()[i][1];
                vc.addVertex(at[3 * n], at[3 * n + 1], at[3 * n + 2]).setColor(tint >> 16 & 255, tint >> 8 & 255, tint & 255, 255).setUv(uv[2 * n], uv[2 * n + 1])
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            }
        }
        if (glow > 0) (inHand ? lights : skins).add(new Late(1e6, inHand, of.light(), at, uv, shine, (float) glow));
    }

    private int lightAt(double[] p) {
        BlockPos pos = BlockPos.containing(out(p));
        if (mc.level.getBlockState(pos).isSolidRender(mc.level, pos)) pos = inHand && who != null ? BlockPos.containing(who.getEyePosition()) : pos.above();
        return LevelRenderer.getLightColor(mc.level, pos);
    }

    private static final float[] FULL = {0, 0, 1, 0, 1, 1, 0, 1};

    @Override
    public void glow(double[][] at, Print print, int tint, double alpha) {
        ResourceLocation tex = alpha <= 0 ? null : HatsuPrints.of(print);
        if (tex == null) return;
        float[] points = new float[12];
        double far = 0;
        for (int i = 0; i < 4; i++) {
            put(points, i, at[i]);
            far += ((at[i][0] - eye[0]) * ahead[0] + (at[i][1] - eye[1]) * ahead[1] + (at[i][2] - eye[2]) * ahead[2]) / 4;
        }
        lights.add(new Late(far, inHand, tex, points, FULL, tint, (float) alpha));
    }

    /** Bloque a bloque, para que baje con el terreno. */
    @Override
    public void decal(Print print, double x, double z, double alpha) {
        ResourceLocation tex = alpha <= 0 ? null : HatsuPrints.of(print);
        if (tex == null) return;
        Vec3 mid = out(new double[] {x, 0, z});
        double half = print.w() / 32.0;
        int x0 = Mth.floor(mid.x - half), x1 = Mth.ceil(mid.x + half), z0 = Mth.floor(mid.z - half), z1 = Mth.ceil(mid.z + half), n = 0;
        float[] at = new float[(x1 - x0) * (z1 - z0) * 12], uv = new float[(x1 - x0) * (z1 - z0) * 8];
        for (int bx = x0; bx < x1; bx++) {
            for (int bz = z0; bz < z1; bz++) {
                double y = top(bx, bz);
                if (Double.isNaN(y)) continue;
                double fromX = Math.max(bx, mid.x - half), toX = Math.min(bx + 1, mid.x + half), fromZ = Math.max(bz, mid.z - half), toZ = Math.min(bz + 1, mid.z + half);
                for (int i = 0; i < 4; i++, n++) {
                    double px = i == 1 || i == 2 ? toX : fromX, pz = i < 2 ? fromZ : toZ;
                    at[3 * n] = (float) (px - cam.x);
                    at[3 * n + 1] = (float) (y + 0.012 - cam.y);
                    at[3 * n + 2] = (float) (pz - cam.z);
                    uv[2 * n] = (float) ((px - mid.x + half) / (2 * half));
                    uv[2 * n + 1] = (float) ((pz - mid.z + half) / (2 * half));
                }
            }
        }
        if (n > 0) skins.add(new Late(1e6, false, tex, java.util.Arrays.copyOf(at, 3 * n), java.util.Arrays.copyOf(uv, 2 * n), 0xFFFFFF, (float) alpha));
    }

    @Override
    public void bit(double[] at, double[] turn, double size, Bit what) {
        if (size <= 0.01) return;
        PoseStack pose = placed(com.myhunterxh.client.hatsu.Space.mul(com.myhunterxh.client.hatsu.Space.move(at), com.myhunterxh.client.hatsu.Space.turn(turn[0], turn[1], turn[2])));
        pose.scale((float) size, (float) size, (float) size);
        pose.translate(-0.5F, -0.5F, -0.5F);
        mc.getBlockRenderer().renderSingleBlock(ground[what.ordinal()], pose, WORLD, lightAt(at), OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
    }

    @Override
    public void arm(double[] m) {
        if (who == null || who.isInvisible()) return;
        PoseStack pose = placed(m);
        pose.scale(16, 16, 16);
        // El modelo trae el hombro puesto en su sitio del cuerpo: se deshace para que gire desde aquí.
        pose.translate(side * 5.0F / 16.0F, -2.0F / 16.0F, 0.0F);
        PlayerRenderer renderer = (PlayerRenderer) mc.getEntityRenderDispatcher().<AbstractClientPlayer>getRenderer(who);
        int light = mc.getEntityRenderDispatcher().getPackedLightCoords(who, 1);
        if (side > 0) renderer.renderRightHand(pose, HAND, light, who);
        else renderer.renderLeftHand(pose, HAND, light, who);
    }

    /** {@code m}, puesta en el mundo y desde la cámara. */
    private PoseStack placed(double[] m) {
        PoseStack pose = new PoseStack();
        double[] row0 = new double[4], row2 = new double[4];
        for (int c = 0; c < 4; c++) {
            row0[c] = m[c] * cos - m[8 + c] * sin;
            row2[c] = m[c] * sin + m[8 + c] * cos;
        }
        pose.last().pose().set((float) row0[0], (float) m[4], (float) row2[0], 0, (float) row0[1], (float) m[5], (float) row2[1], 0, (float) row0[2], (float) m[6], (float) row2[2], 0,
                (float) (row0[3] + origin.x - cam.x), (float) (m[7] + origin.y - cam.y), (float) (row2[3] + origin.z - cam.z), 1);
        // Para la luz solo cuenta hacia dónde mira cada cara.
        Matrix3f normal = new Matrix3f(pose.last().pose());
        Vector3f x = normal.getColumn(0, new Vector3f()).normalize(), y = normal.getColumn(1, new Vector3f()).normalize(), z = normal.getColumn(2, new Vector3f()).normalize();
        pose.last().normal().set(x, y, z);
        return pose;
    }

    // ── El suelo ─────────────────────────────────────────────────────────────

    @Override
    public double floor(double x, double z) {
        Vec3 at = out(new double[] {x, 0, z});
        double y = top(Mth.floor(at.x), Mth.floor(at.z));
        return Double.isNaN(y) ? -DEEP : y - origin.y;
    }

    /** La altura del suelo en esa columna, cerca de donde pasa todo, o NaN si no lo hay. */
    private double top(int x, int z) { return floors.computeIfAbsent(BlockPos.asLong(x, 0, z), k -> top(mc.level, x, origin.y + 2.5, z, DEEP + 2)); }

    static double top(net.minecraft.world.level.Level level, int x, double from, int z, int deep) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(from), end = y - deep; y > end; y--) {
            VoxelShape shape = level.getBlockState(pos.set(x, y, z)).getCollisionShape(level, pos);
            if (!shape.isEmpty()) return y + shape.max(Direction.Axis.Y);
        }
        return Double.NaN;
    }
}
