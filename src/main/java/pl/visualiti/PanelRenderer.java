package pl.visualiti;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/** Rysuje prostokatny panel z nickiem ostatnio uderzonego celu (HUD oraz okno edycji). */
public final class PanelRenderer {
    private static final int HANDLE = 10;

    private PanelRenderer() {}

    /** Prostokat panelu po przycieciu do okna (x, y, w, h). */
    public static int[] bounds(DrawContext ctx) {
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        int w = Math.min(PanelConfig.w, sw);
        int h = Math.min(PanelConfig.h, sh);
        int x = Math.max(0, Math.min(PanelConfig.x, sw - w));
        int y = Math.max(0, Math.min(PanelConfig.y, sh - h));
        return new int[] {x, y, w, h};
    }

    public static boolean overHandle(int[] b, double mx, double my) {
        return mx >= b[0] + b[2] - HANDLE && mx <= b[0] + b[2]
                && my >= b[1] + b[3] - HANDLE && my <= b[1] + b[3];
    }

    public static boolean inside(int[] b, double mx, double my) {
        return mx >= b[0] && mx <= b[0] + b[2] && my >= b[1] && my <= b[1] + b[3];
    }

    public static void draw(DrawContext ctx, TextRenderer font, boolean editing) {
        int[] b = bounds(ctx);
        int x = b[0], y = b[1], w = b[2], h = b[3];
        boolean focus = VisualitiState.isFocus();

        int border = focus ? 0xFF4CAF50 : (editing ? 0xFFFFC107 : 0xFF8A8F98);
        ctx.fill(x, y, x + w, y + h, 0xB0101418);
        ctx.fill(x, y, x + w, y + 1, border);
        ctx.fill(x, y + h - 1, x + w, y + h, border);
        ctx.fill(x, y, x + 1, y + h, border);
        ctx.fill(x + w - 1, y, x + w, y + h, border);

        float scale = Math.max(0.6f, Math.min(4.0f, Math.min(w / 170f, h / 52f)));
        float maxWidth = (w - 10) / scale;

        MatrixStack m = ctx.getMatrices();
        m.push();
        try {
            m.translate(x, y, 0);
            m.scale(scale, scale, 1.0f);
            ctx.drawTextWithShadow(font, "Ostatni cel:", 5, 5, 0xFFAAAAAA);
            String name = VisualitiState.hasTarget() ? VisualitiState.targetName() : "—";
            ctx.drawTextWithShadow(font, fit(font, name, maxWidth), 5, 17, 0xFFFFFFFF);
            String status = focus ? "Fokus: WŁĄCZONY [X]" : "Fokus: wyłączony [X]";
            ctx.drawTextWithShadow(font, fit(font, status, maxWidth), 5, 34, focus ? 0xFF66E07A : 0xFF8A8F98);
        } finally {
            m.pop();
        }

        if (editing) {
            ctx.fill(x + w - HANDLE, y + h - HANDLE, x + w, y + h, 0xFFFFC107);
        }
    }

    private static String fit(TextRenderer font, String text, float maxWidth) {
        if (font.getWidth(text) <= maxWidth) return text;
        String t = text;
        while (t.length() > 1 && font.getWidth(t + "...") > maxWidth) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "...";
    }
}
