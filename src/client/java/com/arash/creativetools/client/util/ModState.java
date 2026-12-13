package com.arash.creativetools.client.util;

import net.minecraft.world.item.ItemStack;

/**
 * Client-side state of the mod. The toggles only ENABLE a feature,
 * they never perform the action themselves.
 */
public final class ModState {
    private ModState() {
    }

    public static boolean copyEnabled = false;
    public static boolean sortEnabled = false;
    public static boolean deleteEnabled = false;

    /** Set while the player holds Ctrl over a source item and drags it. */
    public static ItemStack pendingCopy = null;
    public static int sourceSlotIndex = -1;

    /** Confirmation window for the destructive clear action. */
    public static long clearConfirmUntil = 0L;

    // Geometry of the small button drawn in the top-right corner of the creative screen.
    public static final int BUTTON_W = 22;
    public static final int BUTTON_H = 20;
    public static final int BUTTON_MARGIN = 6;

    // Creative inventory GUI is 195x136. Button sits to the right of the player preview.
    public static int buttonX(int screenWidth) {
        return (screenWidth - 195) / 2 + 112;
    }

    public static int buttonY(int screenHeight) {
        return (screenHeight - 136) / 2 + 12;
    }

    public static boolean isOverButton(int screenWidth, int screenHeight, double mouseX, double mouseY) {
        int x = buttonX(screenWidth);
        int y = buttonY(screenHeight);
        return mouseX >= x && mouseX < x + BUTTON_W && mouseY >= y && mouseY < y + BUTTON_H;
    }

    public static boolean anyEnabled() {
        return copyEnabled || sortEnabled || deleteEnabled;
    }
}
