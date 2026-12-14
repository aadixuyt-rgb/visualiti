package pl.visualiti;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class VisualitiClient implements ClientModInitializer {
    public static final String CATEGORY = "category.visualiti";

    private static KeyBinding panelKey;
    private static KeyBinding focusKey;

    /** Nazwa aktualnie przypisanego klawisza fokusu (zgodna z ustawieniami gracza). */
    public static String focusKeyName() {
        return focusKey == null ? "X" : focusKey.getBoundKeyLocalizedText().getString();
    }

    /** Nazwa aktualnie przypisanego klawisza okna panelu. */
    public static String panelKeyName() {
        return panelKey == null ? "V" : panelKey.getBoundKeyLocalizedText().getString();
    }

    /** Czy ten klawisz to (aktualnie przypisany) klawisz okna panelu. */
    public static boolean isPanelKey(int keyCode, int scanCode) {
        return panelKey != null && panelKey.matchesKey(keyCode, scanCode);
    }

    @Override
    public void onInitializeClient() {
        PanelConfig.load();

        panelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualiti.panel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));
        focusKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualiti.focus", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                VisualitiState.resetFocus();
                return;
            }
            while (panelKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new PanelScreen());
                }
            }
            while (focusKey.wasPressed()) {
                VisualitiState.toggleFocus(client);
            }
        });

        // Zapamietaj ostatnio uderzony cel. Ukryte (w fokusie) encje nie moga zostac uderzone.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient() || player != MinecraftClient.getInstance().player) {
                return ActionResult.PASS;
            }
            if (VisualitiState.shouldHide(entity)) {
                return ActionResult.FAIL;
            }
            VisualitiState.onAttack(entity);
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || PanelScreen.isOpen()) return;
            PanelRenderer.draw(context, client.textRenderer, false);
        });
    }
}
