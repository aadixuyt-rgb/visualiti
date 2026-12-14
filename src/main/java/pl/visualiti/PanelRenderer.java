package pl.visualiti;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Rysuje prostokatny panel z nickiem ostatnio uderzonego celu (HUD oraz okno edycji). */
public final class PanelRenderer {
    private static final Logger LOG = LoggerFactory.getLogger("visualiti");
    private static final int HANDLE = 10;

    /** Po pierwszym bledzie rysowania modelu wylaczamy go, zeby nie psuc kazdej klatki. */
    private static boolean modelBroken;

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
        draw(ctx, font, editing, Float.NaN, Float.NaN);
    }

    /** lookX/lookY: dokad "patrzy" model (np. kursor myszy); NaN = prosto przed siebie. */
    public static void draw(DrawContext ctx, TextRenderer font, boolean editing, float lookX, float lookY) {
        int[] b = bounds(ctx);
        int x = b[0], y = b[1], w = b[2], h = b[3];
        boolean focus = VisualitiState.isFocus();

        int border = focus ? 0xFF4CAF50 : (editing ? 0xFFFFC107 : 0xFF8A8F98);
        ctx.fill(x, y, x + w, y + h, 0xB0101418);
        ctx.fill(x, y, x + w, y + 1, border);
        ctx.fill(x, y + h - 1, x + w, y + h, border);
        ctx.fill(x, y, x + 1, y + h, border);
        ctx.fill(x + w - 1, y, x + w, y + h, border);

        // Miejsce na model po prawej stronie (kwadrat o boku ~ wysokosc panelu).
        int modelSide = Math.max(0, Math.min(h - 8, w / 3));
        LivingEntity living = modelSide >= 24 ? VisualitiState.targetEntity() : null;
        int textRight = living != null && !modelBroken ? modelSide + 4 : 0;

        float scale = Math.max(0.6f, Math.min(4.0f, Math.min(w / 170f, h / 52f)));
        float maxWidth = (w - 10 - textRight) / scale;

        MatrixStack m = ctx.getMatrices();
        m.push();
        try {
            m.translate(x, y, 0);
            m.scale(scale, scale, 1.0f);
            ctx.drawTextWithShadow(font, "Ostatni cel:", 5, 5, 0xFFAAAAAA);
            String name = VisualitiState.hasTarget() ? VisualitiState.targetName() : "—";
            ctx.drawTextWithShadow(font, fit(font, name, maxWidth), 5, 17, 0xFFFFFFFF);
            String key = VisualitiClient.focusKeyName();
            String status = focus ? "Fokus: WŁĄCZONY [" + key + "]" : "Fokus: wyłączony [" + key + "]";
            ctx.drawTextWithShadow(font, fit(font, status, maxWidth), 5, 34, focus ? 0xFF66E07A : 0xFF8A8F98);
        } finally {
            m.pop();
        }

        if (living != null && !modelBroken) {
            drawModel(ctx, living, x + w - modelSide - 4, y + 4, x + w - 4, y + h - 4, lookX, lookY);
        }

        if (editing) {
            ctx.fill(x + w - HANDLE, y + h - HANDLE, x + w, y + h, 0xFFFFC107);
        }
    }

    /** Rysuje pelny model celu (skin, helm, napiersnik, spodnie, buty, trzymane przedmioty). */
    private static void drawModel(DrawContext ctx, LivingEntity entity, int x1, int y1, int x2, int y2,
                                  float lookX, float lookY) {
        try {
            float cx = (x1 + x2) / 2f;
            float cy = (y1 + y2) / 2f;
            float mx = Float.isNaN(lookX) ? cx : lookX;
            float my = Float.isNaN(lookY) ? cy - 20f : lookY;
            int size = Math.max(8, (int) ((y2 - y1) / 2.1f));
            InventoryScreen.drawEntity(ctx, x1, y1, x2, y2, size, 0.0625f, mx, my, entity);
        } catch (Throwable t) {
            modelBroken = true;
            LOG.warn("Nie mozna narysowac modelu celu - wylaczam podglad", t);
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
