package com.arash.creativetools.client.gui;

import com.arash.creativetools.client.util.InventoryOps;
import com.arash.creativetools.client.util.ModConfig;
import com.arash.creativetools.client.util.ModState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** Small panel opened by the button in the creative inventory. */
public class ModPanelScreen extends Screen {
    private final Screen parent;
    private boolean deleteArmed = false;

    public ModPanelScreen(Screen parent) {
        super(Component.translatable("screen.creativetools.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = 48;
        int step = 30;

        this.addRenderableWidget(Button.builder(toggleLabel("copy", ModState.copyEnabled), button -> {
            ModState.copyEnabled = !ModState.copyEnabled;
            ModConfig.save();
            this.rebuildWidgets();
        }).bounds(center - 100, top, 200, 22).build());

        this.addRenderableWidget(Button.builder(toggleLabel("sort", ModState.sortEnabled), button -> {
            ModState.sortEnabled = !ModState.sortEnabled;
            ModConfig.save();
            this.rebuildWidgets();
        }).bounds(center - 100, top + step, 130, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("button.creativetools.run_sort"), button -> runSort())
                .bounds(center + 34, top + step, 66, 22).build());

        this.addRenderableWidget(Button.builder(toggleLabel("delete", ModState.deleteEnabled), button -> {
            ModState.deleteEnabled = !ModState.deleteEnabled;
            this.deleteArmed = false;
            ModConfig.save();
            this.rebuildWidgets();
        }).bounds(center - 100, top + step * 2, 130, 22).build());

        this.addRenderableWidget(Button.builder(
                deleteArmed
                        ? Component.translatable("button.creativetools.clear_confirm")
                        : Component.translatable("button.creativetools.clear"),
                button -> runDelete())
                .bounds(center + 34, top + step * 2, 66, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("button.creativetools.close"),
                button -> close())
                .bounds(center - 55, top + step * 4, 110, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.creativetools.hint"), this.width / 2, 35, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void runSort() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative()) {
            return;
        }
        if (!ModState.sortEnabled) {
            return;
        }
        InventoryOps.sortInventory(player);
        player.sendSystemMessage(Component.translatable("message.creativetools.sort_done"));
    }

    private void runDelete() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative() || !ModState.deleteEnabled) {
            return;
        }
        if (!deleteArmed) {
            deleteArmed = true;
            player.sendSystemMessage(Component.translatable("message.creativetools.clear_confirm"));
            this.rebuildWidgets();
            return;
        }
        InventoryOps.clearInventory(player);
        deleteArmed = false;
        player.sendSystemMessage(Component.translatable("message.creativetools.clear_done"));
        this.rebuildWidgets();
    }

    private void close() {
        Minecraft.getInstance().setScreen(this.parent);
    }

    private static Component toggleLabel(String key, boolean enabled) {
        return Component.translatable("button.creativetools." + key + (enabled ? ".on" : ".off"));
    }
}
