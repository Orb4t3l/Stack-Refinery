package com.orbital.stackrefinery.events;

import com.orbital.stackrefinery.Config;
import com.orbital.stackrefinery.StackRefinery;
import com.orbital.stackrefinery.client.ConsolidateButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StackRefinery.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!Config.SHOW_BUTTON.get()) return;
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        if (!(screen.getMenu() instanceof ChestMenu)) return;

        int x = screen.getGuiLeft() + screen.getXSize() - ConsolidateButton.SIZE - 7;
        int y = screen.getGuiTop() + 4;
        event.addListener(new ConsolidateButton(x, y));
    }
}
