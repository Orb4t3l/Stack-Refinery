package com.orbital.stackrefinery;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {

    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.IntValue RADIUS;
    public static final ForgeConfigSpec.BooleanValue INCLUDE_BARRELS;
    public static final ForgeConfigSpec.BooleanValue ANIMATIONS;
    public static final ForgeConfigSpec.IntValue SPEED;
    public static final ForgeConfigSpec.BooleanValue SHOW_BUTTON;

    static {
        ForgeConfigSpec.Builder common = new ForgeConfigSpec.Builder();
        RADIUS = common.defineInRange("radius", 25, 1, 64);
        INCLUDE_BARRELS = common.define("includeBarrels", true);
        ANIMATIONS = common.define("animations", true);
        SPEED = common.defineInRange("animationSpeed", 8, 2, 20);
        COMMON_SPEC = common.build();

        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        SHOW_BUTTON = client.define("showButton", true);
        CLIENT_SPEC = client.build();
    }

    public static int getRadius() {
        return RADIUS.get();
    }

    public static void setRadius(int radius) {
        RADIUS.set(Math.max(1, Math.min(64, radius)));
        RADIUS.save();
    }
}
