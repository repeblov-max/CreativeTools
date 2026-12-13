package com.arash.creativetools.client.mixin;

import com.arash.creativetools.client.gui.ModPanelScreen;
import com.arash.creativetools.client.util.InventoryOps;
import com.arash.creativetools.client.util.ModState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draws the small panel button and handles the panel / hotkeys. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeScreenMixin {
    private int screenWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    private int screenHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void drawPanelButton(GuiGraphics graphics, int mouseX, int mouseY, float delta,
                                 CallbackInfo ci) {
        if (!((CreativeModeInventoryScreen) (Object) this).isInventoryOpen()) {
            return;
        }
        int x = ModState.buttonX(screenWidth());
        int y = ModState.buttonY(screenHeight());
        int w = ModState.BUTTON_W;
        int h = ModState.BUTTON_H;

        graphics.fill(x, y, x + w, y + h, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1,
                ModState.anyEnabled() ? 0xFF3C7A3C : 0xFF555555);
        graphics.drawCenteredString(Minecraft.getInstance().font, "CT",
                x + w / 2, y + 4, 0xFFFFFF);

        if (ModState.isOverButton(screenWidth(), screenHeight(), mouseX, mouseY)) {
            graphics.renderTooltip(Minecraft.getInstance().font,
                    Component.translatable("tooltip.creativetools.open"), mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void openPanel(double mouseX, double mouseY, int button,
                           CallbackInfoReturnable<Boolean> cir) {
        if (button == 0 && ((CreativeModeInventoryScreen) (Object) this).isInventoryOpen()
                && ModState.isOverButton(screenWidth(), screenHeight(), mouseX, mouseY)) {
            Minecraft mc = Minecraft.getInstance();
            mc.setScreen(new ModPanelScreen(mc.screen));
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void handleHotkeys(int keyCode, int scanCode, int modifiers,
                               CallbackInfoReturnable<Boolean> cir) {
        var focused = ((AbstractContainerEventHandler) (Object) this).getFocused();
        if (focused instanceof EditBox editBox && editBox.isFocused()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative()) {
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_K && ModState.sortEnabled) {
            InventoryOps.sortInventory(player);
            player.sendSystemMessage(Component.translatable("message.creativetools.sort_done"));
            cir.setReturnValue(true);
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_X && ModState.deleteEnabled) {
            long now = System.currentTimeMillis();
            if (now > ModState.clearConfirmUntil) {
                ModState.clearConfirmUntil = now + 5000L;
                player.sendSystemMessage(Component.translatable("message.creativetools.clear_confirm"));
            } else {
                ModState.clearConfirmUntil = 0L;
                InventoryOps.clearInventory(player);
                player.sendSystemMessage(Component.translatable("message.creativetools.clear_done"));
            }
            cir.setReturnValue(true);
        }
    }
}
