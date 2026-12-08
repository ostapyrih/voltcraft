package com.ostapyrih.voltcraft.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;

/**
 * Shared base for VoltCraft's dark "industrial slate" machine screens: standard render
 * pass with tooltips, the framed panel box with a header rule, and button-click dispatch.
 */
public abstract class VoltcraftHandledScreen<T extends ScreenHandler> extends HandledScreen<T> {

    private static final int PANEL_FILL_COLOR = 0xFF191D22;
    private static final int PANEL_BORDER_COLOR = 0xFF282E37;

    protected VoltcraftHandledScreen(T handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }

    /** Draws a filled, bordered panel with a header label and a divider under it. */
    protected void renderPanelBox(DrawContext context, int x, int y, int width, int height, String header, int headerColor) {
        context.fill(x, y, x + width, y + height, PANEL_FILL_COLOR);
        context.drawStrokedRectangle(x, y, width, height, PANEL_BORDER_COLOR);
        context.drawText(this.textRenderer, header, x + 6, y + 4, headerColor, false);
        context.fill(x + 4, y + 14, x + width - 4, y + 15, PANEL_BORDER_COLOR);
    }

    /** Sends a button press to the server-side screen handler's {@code onButtonClick}. */
    protected void sendButtonClick(int buttonId) {
        if (this.client != null && this.client.interactionManager != null) {
            this.client.interactionManager.clickButton(this.handler.syncId, buttonId);
        }
    }
}
