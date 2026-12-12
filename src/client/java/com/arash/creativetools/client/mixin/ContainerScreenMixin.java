package com.arash.creativetools.client.mixin;

import com.arash.creativetools.client.util.InventoryOps;
import com.arash.creativetools.client.util.ModState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Handles Ctrl + click / Ctrl + drag duplication inside the creative inventory. */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin {
    @Shadow
    private Slot findSlot(double x, double y) {
        return null;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onCopyStart(double mouseX, double mouseY, int button,
                             CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof CreativeModeInventoryScreen)) {
            return;
        }
        if (button != 0 || !ModState.copyEnabled || !Screen.hasControlDown()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative()) {
            return;
        }

        Slot slot = findSlot(mouseX, mouseY);
        if (slot == null || slot.getItem().isEmpty() || slot.container != player.getInventory()) {
            return;
        }

        // Remember the stack but leave the original slot untouched: the player now drags it.
        ModState.pendingCopy = slot.getItem().copy();
        ModState.sourceSlotIndex = slot.index;
        cir.setReturnValue(true);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void onCopyFinish(double mouseX, double mouseY, int button,
                              CallbackInfoReturnable<Boolean> cir) {
        ItemStack pending = ModState.pendingCopy;
        if (pending == null) {
            return;
        }
        ModState.pendingCopy = null;

        if (!((Object) this instanceof CreativeModeInventoryScreen) || button != 0) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative()) {
            return;
        }

        Slot target = findSlot(mouseX, mouseY);
        boolean playerSlot = target != null && target.container == player.getInventory();

        int destination;
        if (playerSlot && target.index >= 0 && target.index < 36
                && target.index != ModState.sourceSlotIndex
                && target.getItem().isEmpty()) {
            destination = target.index;
        } else if (playerSlot && target.index == ModState.sourceSlotIndex) {
            // A plain Ctrl+click (no drag) puts the copy into the first free slot.
            destination = InventoryOps.firstFreeSlot(player.getInventory());
            if (destination < 0) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "message.creativetools.no_space"));
                return;
            }
        } else if (playerSlot && !target.getItem().isEmpty()
                && target.index != ModState.sourceSlotIndex) {
            destination = target.index;
        } else {
            return;
        }

        InventoryOps.duplicateInto(player, destination, pending);
        cir.setReturnValue(true);
    }
}
