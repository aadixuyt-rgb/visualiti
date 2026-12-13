package pl.visualiti;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;

import java.util.UUID;

/**
 * Stan moda: ostatnio uderzony cel (gracz, zwierze, cokolwiek) oraz tryb fokusu.
 * Gdy fokus jest wlaczony, ukryte jest wszystko poza celem i soba.
 */
public final class VisualitiState {
    private static UUID targetUuid;
    private static String targetName = "";
    private static boolean focus;

    private VisualitiState() {}

    public static boolean hasTarget() {
        return targetUuid != null;
    }

    public static String targetName() {
        return targetName;
    }

    public static boolean isFocus() {
        return focus;
    }

    /** Wolane przy uderzeniu. Podczas fokusu cel sie nie zmienia. */
    public static void onAttack(Entity target) {
        if (focus || target == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || target == mc.player) return;
        targetUuid = target.getUuid();
        String name = target.getName().getString();
        targetName = name.isEmpty() ? "?" : name;
    }

    /** Czy ta encje ma byc ukryta (render + celowanie)? */
    public static boolean shouldHide(Entity entity) {
        if (!focus || targetUuid == null || entity == null) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || entity == mc.player || entity == mc.player.getVehicle()) return false;
        return !targetUuid.equals(entity.getUuid());
    }

    public static void toggleFocus(MinecraftClient mc) {
        if (!focus) {
            if (targetUuid == null) {
                message(mc, "§cNajpierw uderz jakiś cel");
                return;
            }
            focus = true;
            message(mc, "§aFokus włączony: §f" + targetName);
        } else {
            focus = false;
            message(mc, "§cFokus wyłączony");
        }
    }

    public static void resetFocus() {
        focus = false;
    }

    private static void message(MinecraftClient mc, String text) {
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§8[§2Visualiti§8] " + text), true);
        }
    }
}
