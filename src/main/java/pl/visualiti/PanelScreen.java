package pl.visualiti;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Okno otwierane klawiszem V: mozna w nim przesuwac panel i zmieniac jego rozmiar. */
public final class PanelScreen extends Screen {
    private enum Drag { NONE, MOVE, RESIZE }

    private static boolean open;

    private Drag drag = Drag.NONE;
    private int grabX;
    private int grabY;

    public PanelScreen() {
        super(Text.literal("Visualiti"));
    }

    public static boolean isOpen() {
        return open;
    }

    @Override
    protected void init() {
        open = true;
    }

    @Override
    public void removed() {
        open = false;
        PanelConfig.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x66000000);
        PanelRenderer.draw(ctx, this.textRenderer, true, mouseX, mouseY);

        String hint1 = "Przeciągnij panel, aby go przesunąć";
        String hint2 = "Żółty róg (prawy dolny) zmienia rozmiar  •  " + VisualitiClient.panelKeyName() + " lub ESC zamyka";
        ctx.drawTextWithShadow(this.textRenderer, hint1,
                (this.width - this.textRenderer.getWidth(hint1)) / 2, this.height - 34, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, hint2,
                (this.width - this.textRenderer.getWidth(hint2)) / 2, this.height - 22, 0xFFBBBBBB);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int[] b = currentBounds();
            if (PanelRenderer.overHandle(b, mouseX, mouseY)) {
                drag = Drag.RESIZE;
                return true;
            }
            if (PanelRenderer.inside(b, mouseX, mouseY)) {
                drag = Drag.MOVE;
                grabX = (int) mouseX - b[0];
                grabY = (int) mouseY - b[1];
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && drag == Drag.MOVE) {
            PanelConfig.x = clamp((int) mouseX - grabX, 0, Math.max(0, this.width - PanelConfig.w));
            PanelConfig.y = clamp((int) mouseY - grabY, 0, Math.max(0, this.height - PanelConfig.h));
            return true;
        }
        if (button == 0 && drag == Drag.RESIZE) {
            PanelConfig.w = clamp((int) mouseX - PanelConfig.x, PanelConfig.MIN_W, Math.max(PanelConfig.MIN_W, this.width - PanelConfig.x));
            PanelConfig.h = clamp((int) mouseY - PanelConfig.y, PanelConfig.MIN_H, Math.max(PanelConfig.MIN_H, this.height - PanelConfig.y));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && drag != Drag.NONE) {
            drag = Drag.NONE;
            PanelConfig.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (VisualitiClient.isPanelKey(keyCode, scanCode)) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int[] currentBounds() {
        int w = Math.min(PanelConfig.w, this.width);
        int h = Math.min(PanelConfig.h, this.height);
        int x = clamp(PanelConfig.x, 0, Math.max(0, this.width - w));
        int y = clamp(PanelConfig.y, 0, Math.max(0, this.height - h));
        return new int[] {x, y, w, h};
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
