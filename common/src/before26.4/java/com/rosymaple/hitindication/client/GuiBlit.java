package com.rosymaple.hitindication.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Draws a texture with the GUI's textured pipeline. Minecraft 26.2 and 26.3 version: the pipeline
 * is {@code RenderPipelines.GUI_TEXTURED}; 26.4 replaced it with {@code GuiPipeline.TEXTURED}.
 */
final class GuiBlit {
    private GuiBlit() {
    }

    static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v,
                     int width, int height, int textureWidth, int textureHeight, int color) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight, color);
    }
}
