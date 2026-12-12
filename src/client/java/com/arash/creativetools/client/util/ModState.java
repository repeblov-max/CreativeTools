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

    public static int buttonX(int screenWidth) {
        return screenWidth - BUTTON_W - BUTTON_MARGIN;
    }

    public static int buttonY() {
        return BUTTON_MARGIN;
    }

    public static boolean isOverButton(int screenWidth, double mouseX, double mouseY) {
        int x = buttonX(screenWidth);
        int y = buttonY();
        return mouseX >= x && mouseX < x + BUTTON_W && mouseY >= y && mouseY < y + BUTTON_H;
    }

    public static boolean anyEnabled() {
        return copyEnabled || sortEnabled || deleteEnabled;
    }
}
