package com.myhunterxh.client.ui;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Look;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.WantedEntity;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.plot.Cast;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Un personaje del mod en 3D dentro de una pantalla. Crea la entidad solo en el cliente, la guarda mientras no
 * cambie de personaje y la mantiene animada.
 */
public final class GuiActor {

    private String id = "";
    private LivingEntity entity;
    private boolean failed;
    private AbstractNenNpc.Posture posture = AbstractNenNpc.Posture.NONE;
    /** Con qué se presenta. */
    private String hello = "attack";

    /** Se enseña en esa postura. */
    public GuiActor posed(AbstractNenNpc.Posture value) {
        posture = value;
        return this;
    }

    /** Se presenta con ese gesto en vez de con un golpe. */
    public GuiActor greets(String anim) {
        hello = anim;
        return this;
    }

    /** Hace un gesto, si es de los nuestros. */
    public void play(String anim) { if (entity instanceof AbstractNenNpc npc) npc.triggerAnim(anim); }

    /** Solo de cintura para arriba, llenando la caja. {@code turn} y {@code nod}: hacia dónde mira, en píxeles desde su cara. */
    public boolean bust(GuiGraphics g, String entityId, int x1, int y1, int x2, int y2, float turn, float nod) {
        LivingEntity shown = get(entityId);
        return shown != null && NenUI.bust(g, x1, y1, x2, y2, turn, nod, shown);
    }

    /** Lo dibuja mirando al ratón, ajustado a la caja. Sin espacio de nombres, es del mod. False si no se puede (pinta tú otra cosa). */
    public boolean render(GuiGraphics g, String entityId, int x1, int y1, int x2, int y2, int mouseX, int mouseY) {
        return render(g, entityId, x1, y1, x2, y2, mouseX, mouseY, 0);
    }

    /** {@code spare}: lo que puede salirse por arriba y por abajo sin que se recorte (cuernos, orejas). El tamaño es el de la caja. */
    public boolean render(GuiGraphics g, String entityId, int x1, int y1, int x2, int y2, int mouseX, int mouseY, int spare) {
        LivingEntity shown = get(entityId);
        return shown != null && NenUI.entityModel(g, x1, y1, x2, y2, mouseX, mouseY, shown, spare);
    }

    /**
     * Lo que va detrás de {@code #}: cómo va vestido, en quien se busca en un cartel; quién es, en quien sale en una trama; qué cara lleva, en un furtivo o en gente corriente; o la skin de
     * quién, en un instructor que hace de luchador del Coliseo.
     */
    public static void dress(Entity who, String how) {
        switch (who) {
            case WantedEntity one -> one.dress(Look.unpack(Integer.parseInt(how)));
            case CastEntity one -> one.dress(Cast.byId(how));
            case WorldNpcEntity one -> one.dress(how);
            case MentorEntity one -> one.disguise(how, null);
            case null, default -> throw new IllegalArgumentException(how);
        }
    }

    private LivingEntity get(String wanted) {
        Minecraft mc = Minecraft.getInstance();
        if (!wanted.equals(id)) {
            id = wanted;
            entity = null;
            failed = false;
        }
        if (entity == null && !failed && mc.level != null) {
            try {
                String[] parts = id.split("#", 2);
                if (BuiltInRegistries.ENTITY_TYPE.get(
                        id.indexOf(':') < 0 ? MyHunterXH.id(parts[0]) : ResourceLocation.parse(parts[0]))
                        .create(mc.level) instanceof LivingEntity living) entity = living;
                if (parts.length > 1) dress(entity, parts[1]);
                if (entity instanceof AbstractNenNpc npc) {
                    if (mc.player != null) npc.tickCount = mc.player.tickCount; // un gesto cuenta desde la edad que tenga al empezarlo
                    npc.setPosture(posture);
                    if (posture == AbstractNenNpc.Posture.NONE) npc.triggerAnim(hello);
                }
            } catch (RuntimeException e) {
                MyHunterXH.LOGGER.warn("No se puede mostrar en 3D a {}", id, e);
            }
            failed = entity == null;
        }
        // No está en el mundo, así que nadie le hace avanzar el tiempo: sin esto se queda congelado.
        if (entity != null && mc.player != null) entity.tickCount = mc.player.tickCount;
        return entity;
    }
}
