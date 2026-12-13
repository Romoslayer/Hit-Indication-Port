package com.rosymaple.hitindication.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/**
 * Draws a texture with the GUI's textured pipeline. Minecraft 26.4 version: {@code blit} takes a
 * {@link GuiPipeline} instead of 26.2/26.3's {@code RenderPipelines.GUI_TEXTURED}.
 */
final class GuiBlit {
    private GuiBlit() {
    }

    static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v,
                     int width, int height, int textureWidth, int textureHeight, int color) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight, color);
    }
}
