package com.orbital.stackrefinery.client;

import com.orbital.stackrefinery.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;

public class ConfigScreen extends Screen {

    private static final int WIDTH = 200;
    private static final int HEIGHT = 20;
    private static final int SPACING = 24;

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("config.stackrefinery.title"));
        this.parent = parent;
    }

    public static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
    }

    @Override
    protected void init() {
        int x = (width - WIDTH) / 2;
        int y = 40;
        boolean canEditWorld = minecraft.level == null || minecraft.hasSingleplayerServer();

        addRenderableWidget(new IntSlider(x, y, "config.stackrefinery.radius", Config.RADIUS, 1, 64))
                .active = canEditWorld;
        addRenderableWidget(toggle(x, y + SPACING, "config.stackrefinery.barrels", Config.INCLUDE_BARRELS))
                .active = canEditWorld;
        addRenderableWidget(toggle(x, y + SPACING * 2, "config.stackrefinery.animations", Config.ANIMATIONS))
                .active = canEditWorld;
        addRenderableWidget(new IntSlider(x, y + SPACING * 3, "config.stackrefinery.speed", Config.SPEED, 2, 20))
                .active = canEditWorld;
        addRenderableWidget(toggle(x, y + SPACING * 4, "config.stackrefinery.button", Config.SHOW_BUTTON));

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(x, y + SPACING * 6, WIDTH, HEIGHT)
                .build());
    }

    private CycleButton<Boolean> toggle(int x, int y, String key, ForgeConfigSpec.BooleanValue value) {
        return CycleButton.onOffBuilder(value.get())
                .create(x, y, WIDTH, HEIGHT, Component.translatable(key), (button, enabled) -> {
                    value.set(enabled);
                    value.save();
                });
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private static class IntSlider extends AbstractSliderButton {

        private final String key;
        private final ForgeConfigSpec.IntValue setting;
        private final int min;
        private final int max;

        private IntSlider(int x, int y, String key, ForgeConfigSpec.IntValue setting, int min, int max) {
            super(x, y, WIDTH, HEIGHT, Component.empty(), (double) (setting.get() - min) / (max - min));
            this.key = key;
            this.setting = setting;
            this.min = min;
            this.max = max;
            updateMessage();
        }

        private int current() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(key, current()));
        }

        @Override
        protected void applyValue() {
            setting.set(current());
            setting.save();
        }
    }
}
