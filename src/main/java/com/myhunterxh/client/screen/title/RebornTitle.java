package com.myhunterxh.client.screen.title;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ui.NenUI;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Reutiliza las acciones, permisos, avisos y navegación del título de Minecraft y NeoForge. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class RebornTitle extends TitleScreen {
    private static final ResourceLocation TREE = MyHunterXH.id("textures/gui/title/s06.png");
    private float scale;
    private Button play, mute;
    private Volume slider;

    @SubscribeEvent
    public static void opening(ScreenEvent.Opening event) {
        if (event.getNewScreen() != null && event.getNewScreen().getClass() == TitleScreen.class)
            event.setNewScreen(new RebornTitle());
    }

    private int px(int v) { return Math.round(v * scale); }

    @Override protected void init() {
        super.init();
        List<Button> actions = new ArrayList<>();
        scale = Math.min(width / 480f, height / 270f);
        int right = width - 24;
        for (var widget : children()) {
            if (widget instanceof PlainTextButton credits) {
                credits.setPosition(width - credits.getWidth() - 6, height - 12);
            } else if (widget instanceof SpriteIconButton icon) {
                icon.setPosition(right, 4);
                right -= 24;
            } else if (widget instanceof Button b) {
                actions.add(b);
            }
        }
        for (int i = 0; i < actions.size(); i++) {
            var b = actions.get(i);
            boolean half = i >= actions.size() - 2;
            boolean quit = i == actions.size() - 1;
            var text = half ? Component.translatable(quit ? "title.myhunterxh.quit" : "title.myhunterxh.options")
                    : i == 3 ? Component.translatable("title.myhunterxh.mods") : b.getMessage();
            removeWidget(b);
            addRenderableWidget(new Action(b, text, quit ? 112 : 28, half ? 180 : 84 + 24 * i, half ? 80 : 164));
        }

        play = addRenderableWidget(Button.builder(Component.empty(), b -> MenuMusic.togglePause())
                .bounds(px(31), px(229), px(18), px(18)).build());
        mute = addRenderableWidget(Button.builder(Component.empty(), b -> {
            MenuMusic.toggleMute();
            slider.refresh();
        }).bounds(px(101), px(230), px(13), px(16)).build());
        slider = addRenderableWidget(new Volume());
    }

    @Override public void removed() {
        MenuMusic.leave();
        super.removed();
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        Cover.photo(g, TREE, width, height, .26f);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float tick) {
        renderBackground(g, mx, my, tick);
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        Cover.brand(g, 28, 23, true);
        NenUI.screenPanel(g, 28, 226, 164, 24, 0xFFB8860B);
        NenUI.fitText(g, font, MenuMusic.name(), 53, 234, 46, NenUI.GOLD);
        String volume = (MenuMusic.muted() ? 0 : MenuMusic.volume()) + " %";
        g.drawString(font, volume, 188 - font.width(volume), 234, 0xFFFFE9A0, false);
        g.pose().popPose();
        String version = "Minecraft " + net.minecraft.SharedConstants.getCurrentVersion().getName() + " · NeoForge";
        if (width - px(192) > font.width(version) + 10)
            g.drawString(font, version, width - font.width(version) - 6, height - 24, 0xFFE4E4EE);
        play.setMessage(Component.translatable(MenuMusic.paused() ? "title.myhunterxh.play" : "title.myhunterxh.pause"));
        mute.setMessage(Component.translatable(MenuMusic.muted() ? "title.myhunterxh.unmute" : "title.myhunterxh.mute"));
        // También se conservan los controles que hayan añadido otros mods.
        for (var r : renderables) {
            if (r == play || r == mute) continue;
            r.render(g, mx, my, tick);
        }
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        controls(g, play.isMouseOver(mx, my) || play.isFocused(), mute.isMouseOver(mx, my) || mute.isFocused());
        g.pose().popPose();
    }

    private void controls(GuiGraphics g, boolean lit, boolean speaker) {
        NenUI.button(g, font, Component.empty(), 31, 229, 18, 18, true, lit);
        int c = lit ? 0xFFFFD23C : 0xFFFFE9A0;
        if (MenuMusic.paused()) {
            for (int i = 0; i < 7; i++) g.fill(37 + i, 233 + i * 2 / 3, 38 + i, 243 - i * 2 / 3, c);
        } else {
            g.fill(37, 234, 39, 242, c);
            g.fill(41, 234, 43, 242, c);
        }
        c = speaker ? 0xFFFFD23C : 0xFFE4E4EE;
        g.fill(103, 236, 106, 240, c);
        for (int i = 0; i < 3; i++) g.fill(106 + i, 235 - i, 107 + i, 241 + i, c);
        if (MenuMusic.muted()) g.drawString(font, "×", 110, 234, 0xFFEE7564, false);
        else {
            g.fill(111, 236, 112, 240, NenUI.GOLD);
            if (MenuMusic.volume() >= 50) g.fill(113, 234, 114, 242, NenUI.GOLD);
        }
    }

    private final class Action extends Button {
        Action(Button original, Component label, int x, int y, int w) {
            super(px(x), px(y), px(w), px(20), label, ignored -> original.onPress(), DEFAULT_NARRATION);
            active = original.active;
            setTooltip(original.getTooltip());
        }

        @Override public void renderWidget(GuiGraphics g, int mx, int my, float tick) {
            g.pose().pushPose();
            g.pose().translate(getX(), getY(), 0);
            g.pose().scale(scale, scale, 1);
            NenUI.button(g, font, getMessage(), 0, 0, Math.round(getWidth() / scale), 20, active, isHoveredOrFocused());
            g.pose().popPose();
        }
    }

    private final class Volume extends AbstractSliderButton {
        Volume() {
            super(px(116) - 4, px(228), px(44) + 8, px(20), Component.empty(), MenuMusic.volume() / 100.0);
            updateMessage();
        }
        void refresh() {
            value = MenuMusic.volume() / 100.0;
            updateMessage();
        }
        @Override protected void updateMessage() {
            setMessage(Component.translatable("title.myhunterxh.volume").append(" " + Math.round(100 * value) + "%"));
        }
        @Override protected void applyValue() { MenuMusic.volume((int)Math.round(100 * value)); }
        @Override public void renderWidget(GuiGraphics g, int mx, int my, float tick) {
            g.pose().pushPose();
            g.pose().scale(scale, scale, 1);
            int x = 116 + (int)Math.round(44 * value);
            g.fill(116, 236, 160, 240, 0xFF2C2838);
            g.fill(116, 236, x, 240, MenuMusic.muted() ? NenUI.GOLD_DARK : NenUI.GOLD);
            g.fill(x - 2, 233, x + 2, 243, isHoveredOrFocused() ? 0xFFFFD23C : 0xFFFFF0BD);
            g.pose().popPose();
        }
    }
}
