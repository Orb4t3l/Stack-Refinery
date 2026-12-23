package com.orbital.stackrefinery.client;

import com.orbital.stackrefinery.StackRefinery;
import com.orbital.stackrefinery.network.ConsolidatePacket;
import com.orbital.stackrefinery.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class ConsolidateButton extends Button {

    public static final int SIZE = 12;
    private static final int TEXTURE_SIZE = 20;
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(StackRefinery.MODID, "textures/gui/consolidate_button.png");

    public ConsolidateButton(int x, int y) {
        super(x, y, SIZE, SIZE, Component.translatable("gui.stackrefinery.consolidate.tooltip"),
                button -> ModNetwork.CHANNEL.sendToServer(new ConsolidatePacket()), DEFAULT_NARRATION);
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (isHovered()) {
            graphics.fill(getX() - 1, getY() - 1, getX() + width + 1, getY() + height + 1, 0xFFFFFFFF);
        }
        graphics.blit(TEXTURE, getX(), getY(), width, height, 0, 0,
                TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
    }
}
