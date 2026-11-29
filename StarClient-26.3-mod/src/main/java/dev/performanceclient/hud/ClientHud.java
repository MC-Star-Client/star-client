package dev.performanceclient.hud;

import dev.performanceclient.RuntimeController;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Locale;

/**
 * Draws the StarClient overlay: FPS / frametime panel with graph, CPS counter,
 * keystrokes and the custom crosshair. Runs once per frame while in game.
 */
public final class ClientHud implements HudElement {
    private static final int ACCENT = 0xFF4CC2FF;
    private static final int ACCENT_SOFT = 0x554CC2FF;
    private static final int PANEL = 0xC70B1220;
    private static final int TEXT = 0xFFE8F1FA;
    private static final int MUTED = 0xFF8FA3B8;
    private static final int GOOD = 0xFF4ADE80;
    private static final int WARN = 0xFFFACC15;
    private static final int BAD = 0xFFF87171;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (mc.gui.hud.isHidden()) return;

        RuntimeController runtime = RuntimeController.INSTANCE;
        runtime.onHudFrame();

        Font font = mc.font;
        drawFpsPanel(graphics, font, runtime, mc);
        drawCpsPanel(graphics, font, runtime);
        drawKeystrokes(graphics, font, mc, runtime);
        drawCrosshair(graphics, runtime);
        drawBenchmarkStatus(graphics, font, runtime);
    }

    private void drawFpsPanel(GuiGraphicsExtractor g, Font font, RuntimeController runtime, Minecraft mc) {
        String mode = runtime.hudMode();
        if (mode.equals("false")) return;
        boolean full = !mode.equals("simple");

        FrametimeGraph graph = runtime.graph;
        float fps = graph.averageFps();
        if (fps <= 0) fps = mc.getFps();
        String fpsText = String.format(Locale.ROOT, "%.0f", fps);

        int x = 6, y = 6;
        int w = full ? 132 : 78;
        int h = full ? 58 : 26;

        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y, x + 2, y + h, ACCENT);
        g.text(font, "STARCLIENT", x + 7, y + 4, ACCENT);
        g.text(font, fpsText, x + 7, y + 14, TEXT);
        g.text(font, "FPS", x + 7 + font.width(fpsText) + 4, y + 18, MUTED);

        if (!full) return;
        String detail = String.format(Locale.ROOT, "%.1f ms  max %.1f ms", graph.lastMs(), graph.worstMs());
        g.text(font, detail, x + 7, y + 27, MUTED);
        drawGraph(g, x + 7, y + 40, w - 14, 12);
    }

    private void drawGraph(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0x66000000);
        FrametimeGraph graph = RuntimeController.INSTANCE.graph;
        int n = graph.size();
        if (n == 0) return;
        float cap = graph.capacity();
        int barWidth = Math.max(1, (int) Math.ceil(w / cap));
        for (int i = 0; i < n; i++) {
            float ms = graph.sample(i);
            float normalized = Math.min(1f, ms / 33.4f);
            int barHeight = Math.max(1, Math.round(normalized * (h - 1)));
            int bx = x + (int) (i * (w / cap));
            int color = ms <= 16.8f ? GOOD : ms <= 33.4f ? WARN : BAD;
            g.fill(bx, y + h - barHeight, bx + barWidth, y + h, color);
        }
    }

    private void drawCpsPanel(GuiGraphicsExtractor g, Font font, RuntimeController runtime) {
        if (!runtime.cpsOn()) return;
        String text = runtime.cpsText();
        if (text.isEmpty()) return;

        int y = switch (runtime.hudMode()) {
            case "simple" -> 6 + 26 + 6;
            case "false" -> 6;
            default -> 6 + 58 + 6;
        };
        int w = font.width(text) + 16;
        g.fill(6, y, 6 + w, y + 18, PANEL);
        g.fill(6, y, 8, y + 18, ACCENT);
        g.text(font, text, 12, y + 5, TEXT);
    }

    private void drawKeystrokes(GuiGraphicsExtractor g, Font font, Minecraft mc, RuntimeController runtime) {
        if (!runtime.keysOn()) return;

        boolean full = runtime.keysDetailFull();
        int key = 18, gap = 2;
        int rowWidth = key * 3 + gap * 2;
        int x = g.guiWidth() - rowWidth - 8;
        int y = g.guiHeight() - (full ? 96 : 70);

        key(g, font, x + key + gap, y, key, key, "W", mc.options.keyUp.isDown());
        key(g, font, x, y + key + gap, key, key, "A", mc.options.keyLeft.isDown());
        key(g, font, x + key + gap, y + key + gap, key, key, "S", mc.options.keyDown.isDown());
        key(g, font, x + (key + gap) * 2, y + key + gap, key, key, "D", mc.options.keyRight.isDown());

        int barY = y + (key + gap) * 2;
        key(g, font, x, barY, rowWidth, 11, "SPACE", mc.options.keyJump.isDown());
        if (!full) return;

        int half = (rowWidth - gap) / 2;
        key(g, font, x, barY + 13, half, 11, "LMB", mc.options.keyAttack.isDown());
        key(g, font, x + half + gap, barY + 13, half, 11, "RMB", mc.options.keyUse.isDown());
        key(g, font, x, barY + 26, half, 11, "SHIFT", mc.options.keyShift.isDown());
        key(g, font, x + half + gap, barY + 26, half, 11, "SPRINT", mc.options.keySprint.isDown());
    }

    private void key(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h,
                     String label, boolean pressed) {
        if (pressed) {
            g.fill(x, y, x + w, y + h, ACCENT);
        } else {
            g.fill(x, y, x + w, y + h, PANEL);
            g.outline(x, y, x + w, y + h, ACCENT_SOFT);
        }
        int textWidth = font.width(label);
        int tx = x + (w - textWidth) / 2;
        int ty = y + (h - font.lineHeight) / 2 + 1;
        g.text(font, label, tx, ty, pressed ? 0xFF04121C : TEXT);
    }

    private void drawCrosshair(GuiGraphicsExtractor g, RuntimeController runtime) {
        if (!runtime.crosshairOn()) return;
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        int gap = 2, length = 4, color = 0xFFFFFFFF;
        g.fill(cx - gap - length, cy, cx - gap, cy + 1, color);
        g.fill(cx + gap, cy, cx + gap + length, cy + 1, color);
        g.fill(cx, cy - gap - length, cx + 1, cy - gap, color);
        g.fill(cx, cy + gap, cx + 1, cy + gap + length, color);
    }

    private void drawBenchmarkStatus(GuiGraphicsExtractor g, Font font, RuntimeController runtime) {
        String status = runtime.benchmarkHudText();
        if (status.isEmpty()) return;
        int width = font.width(status);
        int x = (g.guiWidth() - width) / 2;
        int y = 5;
        g.fill(x - 7, y - 3, x + width + 7, y + font.lineHeight + 3, 0xD90B1220);
        g.fill(x - 7, y - 3, x + width + 7, y - 1, ACCENT);
        g.text(font, status, x, y, TEXT);
    }
}
