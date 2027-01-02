package com.myhunterxh.client.hud;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.MauInput;
import com.myhunterxh.client.NenCombatBar;
import com.myhunterxh.client.mau.MauWheel;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.MauIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenTier;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.nen.technique.GyoHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

import java.util.List;

/**
 * Lo que se ve siempre en pantalla: el medallón de aura y técnicas ({@link AuraMedallion}), la insignia de rango, lo que queda de
 * entrenamiento hoy, las viñetas de Ko y Gyo y la barra de Hatsus del modo Nen.
 */
public final class NenHudRenderer implements LayeredDraw.Layer {

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null || !cap.isNenUnlocked()) return;

        Font font = mc.font;
        int tick = mc.player.tickCount;
        NenType type = cap.getNenType();
        // --- medallón: aura, técnicas y qué hay puesto ---
        AuraMedallion.render(g, mc, cap, delta.getGameTimeDeltaPartialTick(false));

        // --- insignia de rango + tier ---
        drawRankBadge(g, font, cap, type);

        // --- panel de entrenamiento (récord de Ren, meditación del día, cooldowns) ---
        drawTrainingInfo(g, font, cap);

        // --- Ko armado: viñeta dorada pulsante en los bordes ---
        if (cap.isKoArmed()) {
            float p = 0.5f + 0.5f * (float) Math.sin(tick * 0.3);
            int a = (int) (30 + 40 * p);
            edgeVignette(g, NenUI.withAlpha(0xFFD23C, a), 26);
        }

        // --- Gyo: viñeta del color del tipo ---
        if (GyoHandler.isActive(cap)) {
            edgeVignette(g, NenUI.withAlpha(type.getColor(), 0x55), 38);
        }

        // --- Barra de combate de Hatsu (modo Nen): sobre la hotbar, sin bloquear cámara ---
        if (NenCombatBar.isActive() && !com.myhunterxh.client.race.form.ClientForm.isWorn()) { // con otra forma manda la suya
            if (com.myhunterxh.client.fusion.ClientFusion.isFused()) com.myhunterxh.client.fusion.FusionBar.draw(g, font);
            else drawCombatBar(g, font, cap, type);
        }
        if (NenCombatBar.isArmed()) {
            drawArmedHint(g, font, cap);
        }
    }

    /** Marco de 1 píxel. */
    private static void frame(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /**
     * Aviso junto a la mira mientras una técnica de dos toques espera el segundo: icono y tiempo restante.
     * Va aquí y no en la barra de acción porque en combate se mira al centro de la pantalla.
     */
    private void drawArmedHint(GuiGraphics g, Font font, INenCapability cap) {
        HatsuTechnique tech = com.myhunterxh.hatsu.custom.HatsuLookup.resolve(cap, NenCombatBar.armedId());
        if (tech == null) return;
        int x = g.guiWidth() / 2 + 12, y = g.guiHeight() / 2 + 6;
        float left = NenCombatBar.armedPct();
        int col = left > 0.3F ? 0xFFFF4FB0 : 0xFFFF5050;
        g.fill(x - 1, y - 1, x + 17, y + 21, 0x99000000);
        HatsuIcons.draw(g, tech, x, y);
        g.fill(x, y + 17, x + 16, y + 20, 0xFF241420);
        g.fill(x, y + 17, x + Math.round(16 * left), y + 20, col);
        int slot = cap.getEquippedHatsus().indexOf(tech.id());
        if (slot >= 0) g.drawString(font, String.valueOf(slot + 1), x + 20, y + 5, NenUI.GOLD, true);
    }

    /** Las ranuras de los Hatsus equipados, en el sitio de la hotbar en modo Nen, y a su derecha la Mau. */
    private void drawCombatBar(GuiGraphics g, Font font, INenCapability cap, NenType type) {
        List<String> bar = cap.getEquippedHatsus();
        int cells = bar.size();
        final int cw = 20, chh = 22, gap = 2;
        int totalW = cells * cw + (cells - 1) * gap;
        int x0 = (g.guiWidth() - totalW) / 2;
        int y0 = g.guiHeight() - chh - 1; // en el lugar de la hotbar vanilla (oculta en modo Nen)

        // Etiqueta "MODO NEN"
        String label = net.minecraft.network.chat.Component
                .translatable("hud.myhunterxh.nen_mode", cells).getString();
        g.drawString(font, label, (g.guiWidth() - font.width(label)) / 2, y0 - 10,
                0xFF000000 | type.getColor(), true);

        float aura = cap.getCurrentAura();
        for (int i = 0; i < cells; i++) {
            int x = x0 + i * (cw + gap);
            String id = bar.get(i);
            HatsuTechnique tech = com.myhunterxh.hatsu.custom.HatsuLookup.resolve(cap, id);

            g.fill(x, y0, x + cw, y0 + chh, 0xCC0B0B12);
            if (tech == null) {
                g.fill(x, y0, x + cw, y0 + chh, 0x77000000);
                g.drawString(font, String.valueOf(i + 1), x + 2, y0 + 2, 0xFF555566, false);
                NenUI.ring(g, x + cw / 2, y0 + chh / 2, cw / 2, 1, 0xFF333344);
                continue;
            }
            int catColor = 0xFF000000 | (tech.category().getColor() & 0xFFFFFF);
            int cd = cap.getHatsuCooldown(id);
            // Se decide siempre con el coste real; el número que se lee lo es a partir de Control 30.
            float cost = tech.realCost(cap);
            boolean readsCost = com.myhunterxh.nen.system.HunterAttributes.has(
                    cap, com.myhunterxh.nen.HunterAttribute.CONTROL, 1);
            boolean cheap = readsCost && com.myhunterxh.nen.system.HunterAttributes.isNextTechniqueCheap(cap);
            // Los de nacimiento no siempre se pagan con aura: vida, viales o comida.
            com.myhunterxh.race.birth.BirthHatsu birth = tech instanceof com.myhunterxh.race.birth.BirthHatsu b ? b : null;
            boolean paid = aura >= cost && (birth == null || birth.canPay(Minecraft.getInstance().player, cap));
            boolean ready = cd <= 0 && paid && !id.equals(cap.innate().dormantHatsu())
                    && !com.myhunterxh.expedition.Vow.sleeps(cap, tech);

            // icono + marco del color de la categoría (apagado si no se puede lanzar)
            boolean armed = NenCombatBar.isArmed(id);
            HatsuIcons.draw(g, tech, x + 2, y0 + 3);
            com.myhunterxh.hatsu.matter.Shape shape = com.myhunterxh.hatsu.matter.Shape.chosen(cap, id);
            if (shape != null) { // lo que lleva elegido, pequeño, en la esquina libre
                g.pose().pushPose();
                g.pose().translate(x + cw - 10, y0 + 1, -140);
                g.pose().scale(0.56F, 0.56F, 1);
                g.renderItem(shape.icon(), 0, 0);
                g.pose().popPose();
            }
            if (!ready && cd <= 0 && !armed) g.fill(x, y0, x + cw, y0 + chh, 0x99200008); // sin aura
            frame(g, x, y0, cw, chh, ready ? catColor : 0xFF44444E);

            // número de ranura y coste, con sombra para leerse encima del dibujo
            g.drawString(font, String.valueOf(i + 1), x + 2, y0 + 1, NenUI.GOLD, true);
            boolean free = com.myhunterxh.hatsu.HatsuMastery.isFree(cap, id);
            String mark = birth == null || armed || free ? "" : birth.mark(cap);
            boolean both = !mark.isEmpty() && tech.costFor(type) > 0; // aura y algo más: cada cosa en su esquina
            String costText = armed || free ? "0" : mark.isEmpty() || both ? String.valueOf((int) (readsCost ? cost : tech.costFor(type) * Recall.costMult(cap, tech.type()))) : mark;
            g.drawString(font, costText, x + cw - font.width(costText) - 1,
                    y0 + chh - 9, armed || (both ? aura >= cost : paid) ? (cheap || free ? 0xFF8CFF9C : 0xFF9CD2FF) : 0xFFFF6060, true);
            if (both) g.drawString(font, mark, x + cw - font.width(mark) - 1, y0 + 1, birth.canPay(Minecraft.getInstance().player, cap) ? 0xFFFF9C9C : 0xFFFF6060, true);

            // dos toques: preparada, marco que late y tiempo restante bajando
            if (armed) {
                float left = NenCombatBar.armedPct();
                boolean beat = (NenCombatBar.armedTicks() / 4) % 2 == 0;
                frame(g, x, y0, cw, chh, beat ? 0xFFFFFFFF : 0xFFFF4FB0);
                frame(g, x - 1, y0 - 1, cw + 2, chh + 2, 0xFFFF4FB0);
                // El tiempo se vacía dentro de la ranura: encima está el rótulo "MODO NEN".
                int h = Math.round((chh - 2) * left);
                g.fill(x + 1, y0 + chh - 1 - h, x + cw - 1, y0 + chh - 1, left > 0.3F ? 0x66FF4FB0 : 0x66FF5050);
            }

            // cooldown: oscurece y muestra segundos
            if (cd > 0) {
                g.fill(x, y0, x + cw, y0 + chh, 0xAA000000);
                String secs = ((cd + 19) / 20) + "s";
                g.drawString(font, secs, x + cw / 2 - font.width(secs) / 2, y0 + chh / 2 - 4, 0xFFFFFFFF, true);
            }

            // carga en curso: relleno dorado de abajo arriba sobre la ranura que se carga
            if (NenCombatBar.isCharging() && NenCombatBar.chargingSlot() == i) {
                float cp = NenCombatBar.chargePct();
                int fillH = (int) (cp * chh);
                g.fill(x, y0 + chh - fillH, x + cw, y0 + chh, 0x88FFD23C);
                NenUI.ring(g, x + cw / 2, y0 + chh / 2, cw / 2, 1, NenUI.GOLD);
                if (cp >= 1.0F) {
                    g.drawString(font, "MAX", x + cw / 2 - font.width("MAX") / 2, y0 - 9, NenUI.GOLD, true);
                }
            }

            // casteo en curso: barra de conjuro/canalizacion (azul = canalizada, cian = conjuro)
            if (NenCombatBar.isCasting() && NenCombatBar.castingSlot() == i) {
                float cp = NenCombatBar.castPct();
                boolean ch = NenCombatBar.isCastChanneled();
                int fillH = (int) (cp * chh);
                g.fill(x, y0 + chh - fillH, x + cw, y0 + chh, ch ? 0x885AC8FF : 0x8855FFE0);
                NenUI.ring(g, x + cw / 2, y0 + chh / 2, cw / 2, 1, ch ? 0xFF5AC8FF : 0xFF55FFE0);
                String tag = ch ? "CH" : (cp >= 1.0F ? "GO" : "...");
                g.drawString(font, tag, x + cw / 2 - font.width(tag) / 2, y0 - 9,
                        ch ? 0xFF5AC8FF : 0xFF55FFE0, true);
            }
        }
        if (Loadout.hasNinth(cap)) drawMauByHand(g, font, cap, type, x0 + totalW + 8, y0, chh);
        else drawMau(g, font, cap, type, x0 + totalW + 8, y0, cw, chh);
    }

    /** La Mau, en la novena: la elegida, lo que falta para otra y, al lado, un punto por cada una de su tipo. La rueda pasa de una a otra. */
    private static void drawMau(GuiGraphics g, Font font, INenCapability cap, NenType type, int x, int y, int w, int h) {
        MauTechnique mau = MauUnlocks.chosen(cap);
        g.fill(x, y, x + w, y + h, 0xCC0B0B12);
        if (mau == null) { // aún no se sabe de qué tipo es
            g.fill(x, y, x + w, y + h, 0x77000000);
            g.drawString(font, "9", x + 2, y + 2, 0xFF555566, false);
            NenUI.ring(g, x + w / 2, y + h / 2, w / 2, 1, 0xFF333344);
            return;
        }
        int color = 0xFF000000 | type.getColor(), left = MauInput.left();
        float cost = mau.role().aura();
        boolean paid = cap.getCurrentAura() >= cost;
        MauIcons.draw(g, mau, x + 2, y + 3, 16, 0xFFFFFFFF);
        if (left > 0) g.fill(x + 1, y + 1, x + w - 1, y + 1 + Math.round((h - 2) * MauInput.share()), 0xC0050508);
        else if (!paid) g.fill(x, y, x + w, y + h, 0x99200008);
        frame(g, x, y, w, h, left <= 0 && paid ? color : 0xFF44444E);
        g.drawString(font, "9", x + 2, y + 1, NenUI.GOLD, true);
        String corner = String.valueOf(left > 0 ? (left + 19) / 20 : Math.round(cost));
        g.drawString(font, corner, x + w - font.width(corner) - 1, y + h - 9, left > 0 ? 0xFFF0EEE8 : paid ? 0xFF9CD2FF : 0xFFFF6060, true);

        drawWheel(g, font, cap, mau, color, x, y, x + w + 3, h);
    }

    /**
     * La de un autómata: la novena es de un Hatsu, así que va más pequeña, sin tecla y con su gesto al lado, agacharse y el botón derecho. Recarga y se
     * elige igual que las demás.
     */
    private static void drawMauByHand(GuiGraphics g, Font font, INenCapability cap, NenType type, int x, int y, int h) {
        MauTechnique mau = MauUnlocks.chosen(cap);
        final int size = 16;
        int top = y + h - size;
        g.fill(x, top, x + size, y + h, 0xCC0B0B12);
        if (mau == null) { // aún no se sabe de qué tipo es
            g.fill(x, top, x + size, y + h, 0x77000000);
            frame(g, x, top, size, size, 0xFF333344);
            return;
        }
        int color = 0xFF000000 | type.getColor(), left = MauInput.left();
        boolean off = QuickUse.MAU.isOff(cap), paid = cap.getCurrentAura() >= mau.role().aura(), ready = left <= 0 && paid && !off;
        MauIcons.draw(g, mau, x + 1, top + 1, 14, off ? 0xFF50505C : 0xFFFFFFFF);
        if (left > 0) {
            g.fill(x + 1, top + 1, x + size - 1, top + 1 + Math.round((size - 2) * MauInput.share()), 0xC0050508);
            String secs = String.valueOf((left + 19) / 20);
            g.drawString(font, secs, x + size - font.width(secs), y + h - 8, 0xFFF0EEE8, true);
        } else if (!paid) g.fill(x, top, x + size, y + h, 0x99200008);
        frame(g, x, top, size, size, ready ? color : 0xFF44444E);
        drawGesture(g, x + size + 11, y, ready ? color : 0xFF6A6678, off);
        drawWheel(g, font, cap, mau, color, x, y, x + size + 3, h);
    }

    /** Agacharse y el botón derecho del ratón, en 9×22. Tachado, si tiene el gesto apagado. */
    private static void drawGesture(GuiGraphics g, int x, int y, int lit, boolean off) {
        final int line = 0xFFB8B4C6, body = 0xFF1A1822;
        g.fill(x + 3, y, x + 6, y + 4, lit); // una flecha hacia abajo: agáchate
        for (int i = 0; i < 4; i++) g.fill(x + 1 + i, y + 4 + i, x + 8 - i, y + 5 + i, lit);
        g.fill(x + 1, y + 9, x + 8, y + 10, line);
        g.fill(x + 1, y + 21, x + 8, y + 22, line);
        g.fill(x, y + 10, x + 1, y + 21, line);
        g.fill(x + 8, y + 10, x + 9, y + 21, line);
        g.fill(x + 1, y + 10, x + 8, y + 21, body);
        g.fill(x + 5, y + 10, x + 8, y + 14, lit); // el derecho, encendido
        g.fill(x + 4, y + 10, x + 5, y + 14, line);
        g.fill(x + 1, y + 14, x + 8, y + 15, line);
        if (off) for (int i = 0; i < 9; i++) g.fill(x + i, y + 20 - i, x + i + 1, y + 22 - i, 0xFFE0483C);
    }

    /** Lo que mueve la rueda: un punto por cada Mau de su tipo, dos flechitas y, recién cambiada, su nombre encima. */
    private static void drawWheel(GuiGraphics g, Font font, INenCapability cap, MauTechnique mau, int color, int x, int y, int dx, int h) {
        if (MauUnlocks.owned(cap).size() > 1) for (int i = 0; i < 3; i++) { // la rueda hace algo
            g.fill(dx + 2 - i, y + i, dx + 3 + i, y + i + 1, color);
            g.fill(dx + 2 - i, y + h - 1 - i, dx + 3 + i, y + h - i, color);
        }
        int row = 4;
        for (MauTechnique m : MauRegistry.of(mau.type())) {
            g.fill(dx + 1, y + row, dx + 4, y + row + 3, m == mau ? color : MauUnlocks.has(cap, m) ? 0xFF8A8698 : 0xFF2A2834);
            row += 4;
        }
        if (!MauWheel.isFresh()) return;
        int room = font.width(mau.title());
        g.drawString(font, mau.title(), Math.min(x, g.guiWidth() - room - 3), y - 10, color, true);
    }

    // ── insignia de rango ─────────────────────────────────────────────────────

    private void drawRankBadge(GuiGraphics g, Font font, INenCapability cap, NenType type) {
        HunterRank rank = cap.getHunterRank();
        NenTier tier = NenTier.fromLevel(cap.getHunterLevel());
        String stars = "★".repeat(starCount(rank));
        String tierName = tierLabel(tier);
        String text = (stars.isEmpty() ? "" : stars + " ") + tierName;

        int w = font.width(text) + 14;
        int x = 10, y = 8;
        NenUI.panel(g, x, y, w, 14, NenUI.PANEL_BG, NenUI.GOLD_DARK);
        g.drawString(font, "✦", x + 4, y + 3, type.getColor(), true);
        g.drawString(font, text, x + 12, y + 3, 0xFFF0E0B0, true);
    }

    /**
     * Bajo la insignia de rango: lo meditado hoy y lo que falta para otro duelo. Si no hay nada que contar, no sale.
     */
    private void drawTrainingInfo(GuiGraphics g, Font font, INenCapability cap) {
        if (NamelessOverlay.isShown(Minecraft.getInstance())) return;
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> cols = new java.util.ArrayList<>();

        // Meditación: progreso del día o tope diario alcanzado (su "cooldown").
        int medCap = NenConfig.COMMON.meditationDailyXpCap.get();
        int medToday = cap.getMeditationXpToday();
        if (medCap > 0 && medToday >= medCap) {
            lines.add(tr("meditation_top").getString());
            cols.add(0xFF66CC66);
        } else if (medToday > 0) {
            lines.add(tr("meditation", medToday, medCap).getString());
            cols.add(0xFF8FD0FF);
        }

        // Sparring: cooldown entre duelos.
        if (cap.getSparCooldownTicks() > 0) {
            lines.add(tr("spar", (cap.getSparCooldownTicks() + 19) / 20).getString());
            cols.add(0xFF9090A0);
        }

        if (lines.isEmpty()) return;

        int w = 0;
        for (String s : lines) w = Math.max(w, font.width(s));
        int lineH = font.lineHeight + 2;
        int pad = 4;
        int x = 10, y = 26;
        NenUI.panel(g, x, y, w + pad * 2, lines.size() * lineH + 3, NenUI.PANEL_BG, NenUI.GOLD_DARK);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(font, lines.get(i), x + pad, y + 3 + i * lineH, cols.get(i), true);
        }
    }

    private static int starCount(HunterRank rank) {
        return switch (rank) {
            case STAR_1 -> 1;
            case STAR_2 -> 2;
            case STAR_3 -> 3;
            case STAR_4 -> 4;
            case STAR_5 -> 5;
            default -> 0;
        };
    }

    private static String tierLabel(NenTier tier) { return tr("tier." + tier.name().toLowerCase(java.util.Locale.ROOT)).getString(); }

    static net.minecraft.network.chat.MutableComponent tr(String key, Object... args) {
        return net.minecraft.network.chat.Component.translatable("hud.myhunterxh." + key, args);
    }

    // ── utilidades ─────────────────────────────────────────────────────────────

    /** Viñeta de color en los cuatro bordes de la pantalla. */
    public static void edgeVignette(GuiGraphics g, int color, int band) {
        int w = g.guiWidth(), h = g.guiHeight();
        int fade = color & 0x00FFFFFF;
        g.fillGradient(0, 0, w, band, color, fade);
        g.fillGradient(0, h - band, w, h, fade, color);
        g.fillGradient(0, 0, band, h, color, fade); // izq (gradiente vertical, sutil)
        g.fill(0, 0, 6, h, NenUI.withAlpha(color & 0xFFFFFF, NenUI.alphaOf(color) / 2));
        g.fill(w - 6, 0, w, h, NenUI.withAlpha(color & 0xFFFFFF, NenUI.alphaOf(color) / 2));
    }
}
