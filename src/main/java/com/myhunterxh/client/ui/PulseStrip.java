package com.myhunterxh.client.ui;

import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.clinic.PulseTrack;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * La tira donde se sigue un pulso con el dedo. El corazón late y suena a la vez, así que también vale sin sonido. Se dibuja lo que ya ha latido, y debajo, dónde se ha
 * tocado. Lo que vale y lo que no lo dice {@link PulseTrack}.
 */
public final class PulseStrip {

    /** Lo que se ve hacia atrás, en milisegundos, y lo que dura un latido encendido. */
    private static final int SEEN = 4200, LIT = 170, HEART = 26;
    private static final int BACK = 0xFF10141A, GRID = 0xFF1D2A2E, WAVE = 0xFF8FE6A0, GOOD = 0xFFFFD23C, MISS = 0xFFFF7A70, BLOOD = 0xFFE0505E, PALE = 0xFF7A3640;
    private static final int[][] SPIKE = {{0, 0}, {1, 2}, {2, -9}, {3, -4}, {4, 6}, {5, 2}, {6, 0}};
    private static final String[] SHAPE = {".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."};

    private record Touch(long at, boolean right) {}

    private final List<Touch> touches = new ArrayList<>();
    private @Nullable PulseTrack track;

    public void start(Pulse pulse) {
        track = new PulseTrack(pulse, Util.getMillis());
        touches.clear();
    }

    public void stop() { track = null; }
    public boolean isOn() { return track != null; }
    /** ¿Ya se sabe cuál es, por seguirlo o por escucharlo? */
    public boolean isKnown() { return track != null && track.isKnown(Util.getMillis()); }

    /** Un toque con el dedo. */
    public void tap() {
        if (track == null) return;
        long now = Util.getMillis();
        touches.add(new Touch(now, track.tap(now)));
        if (touches.size() > 40) touches.removeFirst();
    }

    /** Cada vez que se dibuja: suena lo que toque. */
    private void beat(long now) {
        if (track.update(now) > 0) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 1.15F, 1.2F));
    }

    public void render(GuiGraphics g, int x, int y, int w, int h) {
        long now = Util.getMillis();
        g.fill(x, y, x + w, y + h, BACK);
        for (int gx = x + HEART + 8; gx < x + w; gx += 10) g.fill(gx, y, gx + 1, y + h, GRID);
        int mid = y + h / 2, left = x + HEART, room = w - HEART - 4;
        g.fill(left, mid, x + w - 4, mid + 1, 0xFF2E4A40);
        boolean lit = false;
        if (track != null) {
            beat(now);
            for (int i = track.sounded() - 1; i >= 0 && now - track.at(i) < SEEN; i--) {
                long ago = now - track.at(i);
                lit |= ago < LIT;
                int px = left + room - (int) (room * ago / SEEN) - 6, last = mid;
                for (int s = 0; s < SPIKE.length; s++) {
                    int sx = px + SPIKE[s][0], sy = mid + SPIKE[s][1] * h / 30;
                    if (sx >= left) g.fill(sx, Math.min(last, sy), sx + 1, Math.max(last, sy) + 1, WAVE);
                    last = sy;
                }
            }
            for (Touch t : touches) {
                int px = left + room - (int) (room * (now - t.at) / SEEN) - 4;
                if (px >= left) g.fill(px - 1, y + h - 5, px + 2, y + h - 2, t.right ? GOOD : MISS);
            }
            // Los que lleva seguidos.
            int needs = track.pulse.needs(), got = track.isFollowed() ? needs : Math.min(needs, track.streak());
            for (int i = 0; i < needs; i++) g.fill(left + 2 + i * 5, y + 2, left + 5 + i * 5, y + 5, i < got ? GOOD : 0xFF3A3A44);
        }
        int size = lit ? 3 : 2, hx = x + (HEART - 7 * size) / 2, hy = mid - 3 * size;
        for (int r = 0; r < SHAPE.length; r++) for (int c = 0; c < 7; c++) if (SHAPE[r].charAt(c) == '#') g.fill(hx + c * size, hy + r * size, hx + (c + 1) * size, hy + (r + 1) * size, lit ? BLOOD : PALE);
    }
}
