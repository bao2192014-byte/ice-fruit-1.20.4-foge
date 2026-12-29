package com.example.icefruit;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {
    public static final ForgeConfigSpec SPEC, CLIENT_SPEC;
    public static final ForgeConfigSpec.BooleanValue KEEP_ON_DEATH, LOGIA, REQUIRE_MASTERY, WORLD_EVENT;
    public static final ForgeConfigSpec.DoubleValue LOGIA_MAX_DAMAGE, DAMAGE_MULT, EVENT_CHANCE;
    public static final ForgeConfigSpec.IntValue EVENT_INTERVAL, HUD_X, HUD_Y;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        KEEP_ON_DEATH = b.comment("Keep the fruit power after dying").define("keepOnDeath", true);
        LOGIA = b.comment("Dodge weak unenchanted melee hits").define("logiaReflex", true);
        LOGIA_MAX_DAMAGE = b.comment("Hits dealing this much or more get through")
                .defineInRange("logiaMaxDamage", 5.0, 0, 100);
        REQUIRE_MASTERY = b.define("requireMastery", true);
        DAMAGE_MULT = b.defineInRange("damageMultiplier", 1.0, 0.1, 10.0);
        WORLD_EVENT = b.comment("Fruit can appear near Frozen Peaks / Ice Spikes").define("worldSpawnEvent", true);
        EVENT_INTERVAL = b.comment("Ticks between spawn rolls").defineInRange("eventInterval", 24000, 200, 1_000_000);
        EVENT_CHANCE = b.defineInRange("eventChance", 0.15, 0.0, 1.0);
        SPEC = b.build();

        ForgeConfigSpec.Builder c = new ForgeConfigSpec.Builder();
        HUD_X = c.comment("HUD offset from the right edge").defineInRange("hudOffsetX", 4, 0, 1000);
        HUD_Y = c.comment("HUD vertical offset from centre").defineInRange("hudOffsetY", 0, -500, 500);
        CLIENT_SPEC = c.build();
    }
}
